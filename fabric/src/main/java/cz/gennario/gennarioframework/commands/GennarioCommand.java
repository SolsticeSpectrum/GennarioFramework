package cz.gennario.gennarioframework.commands;

import cz.gennario.gennarioframework.commands.argument.Argument;
import cz.gennario.gennarioframework.commands.context.CommandContext;
import cz.gennario.gennarioframework.commands.executor.CommandExecutor;
import cz.gennario.gennarioframework.commands.executor.SenderType;
import cz.gennario.gennarioframework.commands.platform.CommandPlatform;
import lombok.Getter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.commands.CommandSourceStack;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import cz.gennario.gennarioframework.platform.fabric.Permissions;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

/**
 * GennarioCommand - Modern, flexible command framework for Spigot/Paper.
 * Supports unlimited nesting, dynamic tab completions, argument parsing,
 * cooldowns, conditions, middleware, and automatic Brigadier on 1.21.8+.
 *
 * <p>Example usage:</p>
 * <pre>
 * GennarioCommand.create("mycommand", plugin)
 *     .description("My awesome command")
 *     .aliases("mc", "mycmd")
 *     .permission("myplugin.mycommand")
 *     .playerOnly()
 *     .cooldown(3000) // 3 seconds
 *     .condition(ctx -> ctx.sender() instanceof Player)
 *     .executes(ctx -> {
 *         ctx.sender().sendMessage("Hello!");
 *     })
 *     .subCommand("reload")
 *         .permission("myplugin.reload")
 *         .executes(ctx -> ctx.sender().sendMessage("Reloaded!"))
 *         .done()
 *     .subCommand("give")
 *         .argument(Argument.player("target"))
 *         .argument(Argument.integer("amount").min(1).max(64))
 *         .executes(ctx -> {
 *             Player target = ctx.arg("target");
 *             int amount = ctx.arg("amount");
 *         })
 *         .done()
 *     .register();
 * </pre>
 */
@Getter
public class GennarioCommand {

    private final String name;
    private final ModPlugin plugin;

    private String description = "";
    private final List<String> aliases = new ArrayList<>();
    private final List<String> permissions = new ArrayList<>();
    private SenderType senderType = SenderType.ALL;

    private final List<Argument<?>> arguments = new ArrayList<>();
    private final List<GennarioSubCommand> subCommands = new ArrayList<>();

    private CommandExecutor executor;
    private CommandExecutor noArgsExecutor;
    private BiConsumer<CommandSourceStack, String> noPermissionHandler;
    private BiConsumer<CommandSourceStack, String> wrongSenderHandler;
    private BiConsumer<CommandSourceStack, String> cooldownHandler;
    private BiConsumer<CommandSourceStack, Exception> errorHandler;
    private Predicate<CommandContext> condition;

    private long cooldownMs = 0;
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    private boolean autoHelp = false;
    private CommandMessages messages = new CommandMessages();

    private CommandPlatform platform;

    // --- Static factory ---

    public static GennarioCommand create(String name, ModPlugin plugin) {
        return new GennarioCommand(name, plugin);
    }

    private GennarioCommand(String name, ModPlugin plugin) {
        this.name = name;
        this.plugin = plugin;
    }

    // --- Builder methods ---

    public GennarioCommand description(String description) {
        this.description = description;
        return this;
    }

    public GennarioCommand aliases(String... aliases) {
        this.aliases.addAll(Arrays.asList(aliases));
        return this;
    }

    public GennarioCommand permission(String... permissions) {
        this.permissions.addAll(Arrays.asList(permissions));
        return this;
    }

    public GennarioCommand senderType(SenderType senderType) {
        this.senderType = senderType;
        return this;
    }

    public GennarioCommand playerOnly() {
        this.senderType = SenderType.PLAYER;
        return this;
    }

    public GennarioCommand consoleOnly() {
        this.senderType = SenderType.CONSOLE;
        return this;
    }

    public GennarioCommand argument(Argument<?> argument) {
        this.arguments.add(argument);
        return this;
    }

    public GennarioCommand cooldown(long milliseconds) {
        this.cooldownMs = milliseconds;
        return this;
    }

    public GennarioCommand condition(Predicate<CommandContext> condition) {
        this.condition = condition;
        return this;
    }

    public GennarioCommand autoHelp(boolean autoHelp) {
        this.autoHelp = autoHelp;
        return this;
    }

    public GennarioCommand autoHelp() {
        this.autoHelp = true;
        return this;
    }

    public GennarioCommand messages(CommandMessages messages) {
        this.messages = messages;
        return this;
    }

    /**
     * Handler called when the command is executed without any arguments and without subcommands matching.
     */
    public GennarioCommand executesEmpty(CommandExecutor executor) {
        this.noArgsExecutor = executor;
        return this;
    }

    /**
     * Main executor for this command (when arguments match or no subcommand found).
     */
    public GennarioCommand executes(CommandExecutor executor) {
        this.executor = executor;
        return this;
    }

    public GennarioCommand onNoPermission(BiConsumer<CommandSourceStack, String> handler) {
        this.noPermissionHandler = handler;
        return this;
    }

    public GennarioCommand onWrongSender(BiConsumer<CommandSourceStack, String> handler) {
        this.wrongSenderHandler = handler;
        return this;
    }

    public GennarioCommand onCooldown(BiConsumer<CommandSourceStack, String> handler) {
        this.cooldownHandler = handler;
        return this;
    }

    public GennarioCommand onError(BiConsumer<CommandSourceStack, Exception> handler) {
        this.errorHandler = handler;
        return this;
    }

    // --- Sub commands ---

    public GennarioSubCommand subCommand(String name) {
        GennarioSubCommand sub = new GennarioSubCommand(name, this, null);
        this.subCommands.add(sub);
        return sub;
    }

    public GennarioCommand addSubCommand(GennarioSubCommand subCommand) {
        this.subCommands.add(subCommand);
        return this;
    }

    // --- Register ---

    /**
     * Registers the command. Automatically detects if Brigadier should be used (1.21.8+) or legacy Bukkit system.
     */
    public GennarioCommand register() {
        this.platform = new cz.gennario.gennarioframework.commands.platform.BrigadierCommandPlatform(this);
        this.platform.register();
        return this;
    }

    public void unregister() {
        if (this.platform != null) {
            this.platform.unregister();
        }
    }

    // --- Internal helpers ---

    public boolean hasPermission(CommandSourceStack sender) {
        if (permissions.isEmpty()) return true;
        for (String perm : permissions) {
            if (Permissions.has(sender, perm)) return true;
        }
        return false;
    }

    /**
     * Check cooldown for sender. Returns true if on cooldown.
     */
    public boolean isOnCooldown(CommandSourceStack sender) {
        if (cooldownMs <= 0) return false;
        ServerPlayer player = sender.getPlayer();
        if (player == null) return false;
        Long last = cooldowns.get(player.getUUID());
        if (last == null) return false;
        return (System.currentTimeMillis() - last) < cooldownMs;
    }

    public void applyCooldown(CommandSourceStack sender) {
        if (cooldownMs <= 0) return;
        ServerPlayer player = sender.getPlayer();
        if (player != null) {
            cooldowns.put(player.getUUID(), System.currentTimeMillis());
        }
    }

    public long getRemainingCooldown(CommandSourceStack sender) {
        ServerPlayer player = sender.getPlayer();
        if (player == null) return 0;
        Long last = cooldowns.get(player.getUUID());
        if (last == null) return 0;
        return Math.max(0, cooldownMs - (System.currentTimeMillis() - last));
    }
}
