package cz.gennario.gennarioframework.utils.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import cz.gennario.gennarioframework.platform.Pos;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import cz.gennario.gennarioframework.platform.fabric.Permissions;
import cz.gennario.gennarioframework.platform.fabric.TextFormat;
import cz.gennario.gennarioframework.platform.fabric.Worlds;
import cz.gennario.gennarioframework.utils.LocationUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import cz.gennario.gennarioframework.utils.Utils;
import cz.gennario.gennarioframework.utils.replacement.ReplacementPackage;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Arrays;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

/**
 * @deprecated Use {@link cz.gennario.gennarioframework.commands.GennarioCommand} instead.
 * This class will be removed in a future version.
 */
@Deprecated
@Getter
public class CommandAPI {

    private final ModPlugin plugin;
    private final String name;
    private final List<SubCommand> subCommands;
    private String description;
    private List<String> permission;
    private List<String> aliases;
    private boolean help;
    private CommandResponse emptyCommandResponse;

    private CommandSettings commandSettings;
    private List<String> names = new ArrayList<>();

    public CommandAPI(ModPlugin plugin, String name) {
        this.commandSettings = new CommandSettings();

        this.plugin = plugin;
        this.name = name;

        this.description = "Default description";
        this.aliases = new ArrayList<>();

        this.help = false;

        this.subCommands = new ArrayList<>();
    }

    public CommandAPI setDescription(String description) {
        this.description = description;
        return this;
    }

    public CommandAPI setAliases(List<String> aliases) {
        this.aliases = aliases;
        return this;
    }

    public CommandAPI setAliases(String... aliases) {
        this.aliases = Arrays.asList(aliases);
        return this;
    }

    public CommandAPI addAlias(String alias) {
        aliases.add(alias);
        return this;
    }

    public CommandAPI setEmptyCommandResponse(CommandResponse emptyCommandResponse) {
        this.emptyCommandResponse = emptyCommandResponse;
        return this;
    }

    public SubCommand addCommand(String command) {
        SubCommand subCommand = new SubCommand(command);
        subCommands.add(subCommand);
        return subCommand;
    }

    public CommandAPI setHelp(boolean help) {
        this.help = help;
        return this;
    }

    public CommandAPI setPermission(List<String> permission) {
        this.permission = permission;
        return this;
    }

    public CommandAPI setPermission(String... permission) {
        this.permission = Arrays.asList(permission);
        return this;
    }

    public void buildCommand() {
        try {
            if (help) {
                SubCommand subCommand1 = addCommand("help")
                        .setDescription("Cmd for plugin help message")
                        .setUsage("help [page]")
                        .setAliases("?")
                        .setSubCommandArgs(new SubCommandArg("page", SubCommandArg.CommandArgType.OPTIONAL, SubCommandArg.CommandArgValue.INT))
                        .setResponse((sender, label, commandArgs) -> {
                            for (SubCommand subCommand : subCommands) {
                                send(sender, "§8- §7/" + label + " " + subCommand.getUsage() + " §8- §f" + subCommand.getDescription());
                            }
                        });
                if (permission != null && !permission.isEmpty()) {
                    subCommand1.setPermission(permission);
                }
            }
            MinecraftServer server = ModPlugin.getServer();
            if (server == null) throw new IllegalStateException("Build commands once the server is started");
            names = new ArrayList<>(List.of(name));
            names.addAll(aliases);
            Executor executor = (sender, label, args) -> {
                if (args.length == 0) {
                    if (permission != null && !permission.isEmpty()) {
                        boolean hasPermission = false;
                        for (String s1 : permission) {
                            if (Permissions.has(sender, s1)) {
                                hasPermission = true;
                            }
                        }
                        if (!hasPermission) {
                            send(sender, Utils.colorize(commandSettings.getNoPermission()));
                            return;
                        }
                    }
                    if (help && emptyCommandResponse == null) {
                        String replace = new ReplacementPackage()
                                .append("%label%", label)
                                .append("%help%", "help [page]")
                                .replace(Utils.colorize(commandSettings.getUsage()));
                        send(sender, replace);

                        return;
                    } else if (emptyCommandResponse != null) {
                        emptyCommandResponse.cmd(sender, label, null);
                    }
                } else {
                    String s = args[0];
                    for (SubCommand command : subCommands) {
                        if (command.getCommand().equalsIgnoreCase(s) || hasAlias(command, s)) {
                            if (sender.getEntity() == null && !command.isAllowConsoleSender()) {
                                send(sender, Utils.colorize(commandSettings.getDisabledConsole()));
                                return;
                            }
                            if (command.getPermission() != null) {
                                boolean hasPermission = false;
                                for (String s1 : command.getPermission()) {
                                    if (Permissions.has(sender, s1)) {
                                        hasPermission = true;
                                    }
                                }
                                if (!hasPermission) {
                                    send(sender, Utils.colorize(commandSettings.getNoPermission()));
                                    return;
                                }
                            }
                            List<CommandArg> commandArgs = new ArrayList<>();
                            int c = 0;
                            for (String arg : args) {
                                if (c == 0) {
                                    c++;
                                    continue;
                                }
                                commandArgs.add(new CommandArg(this, arg));
                                c++;
                            }
                            int i = 0;
                            int required = 0;
                            for (SubCommandArg commandArg : command.getSubCommandArgs()) {
                                if (i + 1 > commandArgs.size()) {
                                    if (commandArg.getType().equals(SubCommandArg.CommandArgType.REQUIRED)) {
                                        required++;
                                    }
                                    break;
                                } else {
                                    if (commandArg.getType().equals(SubCommandArg.CommandArgType.REQUIRED)) {
                                        required++;
                                    }
                                    boolean correctType = true;
                                    switch (commandArg.getValue()) {
                                        case INT:
                                            if (!commandArgs.get(i).isInt()) correctType = false;
                                            break;
                                        case LONG:
                                            if (!commandArgs.get(i).isLong()) correctType = false;
                                            break;
                                        case FLOAT:
                                            if (!commandArgs.get(i).isFloat()) correctType = false;
                                            break;
                                        case DOUBLE:
                                            if (!commandArgs.get(i).isDouble()) correctType = false;
                                            break;
                                        case ENTITY:
                                            if (!commandArgs.get(i).isEntity()) correctType = false;
                                            break;
                                        case PLAYER:
                                            if (!commandArgs.get(i).isPlayer()) correctType = false;
                                            break;
                                        case OFFLINE_PLAYER:
                                            if (!commandArgs.get(i).isOfflinePlayer()) correctType = false;
                                            break;
                                        case MATERIAL:
                                            if (!commandArgs.get(i).isMaterial()) correctType = false;
                                            break;
                                    }
                                    if (!correctType) {
                                        String replace = new ReplacementPackage()
                                                .append("%value%", commandArg.getName())
                                                .replace(Utils.colorize(commandSettings.getWrongUsage()));
                                        send(sender, replace);

                                        return;
                                    }

                                    i++;
                                }
                            }

                            if (required > commandArgs.size() || (commandArgs.isEmpty() && required != 0) || commandArgs.size() > command.getSubCommandArgs().size()) {
                                String replace = new ReplacementPackage()
                                        .append("%label%", label)
                                        .append("%help%", command.getUsage())
                                        .replace(Utils.colorize(commandSettings.getUsage()));
                                send(sender, replace);

                                return;
                            }

                            command.getResponse().cmd(sender, label, commandArgs.toArray(new CommandArg[0]));

                        }
                    }
                }
                return;
            };
            Completer completer = (sender, args) -> {
                List<String> list = new ArrayList<>();

                if (args.length == 1) {
                    for (SubCommand subCommand : subCommands) {
                        list.add(subCommand.getCommand());
                    }
                } else {
                    for (SubCommand subCommand : subCommands) {
                        if (subCommand.getCommand().equalsIgnoreCase(args[0]) || hasAlias(subCommand, args[0])) {
                            int count = args.length - 2;
                            if ((subCommand.getSubCommandArgs().size() - 1) >= count) {
                                boolean permission = false;
                                if (subCommand.getPermission() == null) {
                                    permission = true;
                                }else {
                                    for (String s : subCommand.getPermission()) {
                                        if (Permissions.has(sender, s)) {
                                            permission = true;
                                        }
                                    }
                                }
                                if (!permission) {
                                    return List.of();
                                }
                                SubCommandArg subCommandArg = subCommand.getSubCommandArgs().get(count);
                                switch (subCommandArg.getValue()) {
                                    case STRING:
                                    case INT:
                                    case LONG:
                                    case FLOAT:
                                    case DOUBLE:
                                        if (!subCommandArg.getCustomTabCompleteArgs().getTabCompleteArgs().isEmpty()) {
                                            return subCommandArg.getCustomTabCompleteArgs().getTabCompleteArgs();
                                        }
                                        list.add("[<" + subCommand.getSubCommandArgs().get(count).getName() + ">]");
                                        return list;
                                    case MATERIAL:
                                        if (!subCommandArg.getCustomTabCompleteArgs().getTabCompleteArgs().isEmpty()) {
                                            return subCommandArg.getCustomTabCompleteArgs().getTabCompleteArgs();
                                        }
                                        for (Identifier material : BuiltInRegistries.ITEM.keySet()) {
                                            list.add(material.getPath().toUpperCase());
                                        }
                                        return list;
                                    case ENTITY:
                                        if (!subCommandArg.getCustomTabCompleteArgs().getTabCompleteArgs().isEmpty()) {
                                            return subCommandArg.getCustomTabCompleteArgs().getTabCompleteArgs();
                                        }
                                        for (Identifier entityType : BuiltInRegistries.ENTITY_TYPE.keySet()) {
                                            list.add(entityType.getPath().toUpperCase());
                                        }
                                        return list;
                                    case PLAYER:
                                    case OFFLINE_PLAYER:
                                        for (ServerPlayer entityType : ModPlugin.getServer().getPlayerList().getPlayers()) {
                                            list.add(entityType.getScoreboardName());
                                        }
                                        return list;
                                    case LOCATION:
                                        if (sender.getPlayer() != null) {
                                            BlockPos at = sender.getPlayer().blockPosition();
                                            list.add(LocationUtils.locationToString(new Pos(Worlds.name(sender.getLevel()), at.getX(), at.getY(), at.getZ(), 0, 0)));
                                        }
                                        return list;
                                }
                            }
                        }
                    }
                }

                return list;
            };
            for (String label : names) {
                server.getCommands().getDispatcher().register(node(label, executor, completer));
            }
            syncCommands();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void unloadCommand() {
        try {
            RootCommandNode<CommandSourceStack> root = ModPlugin.getServer().getCommands().getDispatcher().getRoot();
            for (String field : new String[]{"children", "literals", "arguments"}) {
                Field map = CommandNode.class.getDeclaredField(field);
                map.setAccessible(true);
                names.forEach(((Map<?, ?>) map.get(root))::remove);
            }
            syncCommands();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void send(CommandSourceStack sender, String message) {
        sender.sendSystemMessage(TextFormat.component(message));
    }

    private boolean hasAlias(SubCommand command, String value) {
        if (command.getAliases() == null || value == null) return false;
        for (String alias : command.getAliases()) {
            if (alias != null && alias.equalsIgnoreCase(value)) {
                return true;
            }
        }
        return false;
    }

    private void syncCommands() {
        MinecraftServer server = ModPlugin.getServer();
        server.getPlayerList().getPlayers().forEach(server.getCommands()::sendCommands);
    }

    private interface Executor {
        void run(CommandSourceStack sender, String label, String[] args);
    }

    private interface Completer {
        List<String> complete(CommandSourceStack sender, String[] args);
    }

    private LiteralArgumentBuilder<CommandSourceStack> node(String label, Executor executor, Completer completer) {
        return Commands.literal(label)
                .executes(context -> {
                    executor.run(context.getSource(), label, new String[0]);
                    return 1;
                })
                .then(Commands.argument("args", StringArgumentType.greedyString())
                        .suggests((context, builder) -> {
                            String[] args = builder.getRemaining().split(" ", -1);
                            SuggestionsBuilder last = builder.createOffset(
                                    builder.getStart() + builder.getRemaining().lastIndexOf(' ') + 1);
                            completer.complete(context.getSource(), args).forEach(last::suggest);
                            return last.buildFuture();
                        })
                        .executes(context -> {
                            executor.run(context.getSource(), label,
                                    StringArgumentType.getString(context, "args").split(" "));
                            return 1;
                        }));
    }

}
