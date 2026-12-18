package cz.gennario.gennarioframework.commands.platform;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import cz.gennario.gennarioframework.commands.GennarioCommand;
import cz.gennario.gennarioframework.commands.GennarioSubCommand;
import cz.gennario.gennarioframework.commands.argument.*;
import cz.gennario.gennarioframework.commands.tabcomplete.TabContext;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

public class BrigadierCommandPlatform implements CommandPlatform {

    // datapack reloads build a new command tree, registered commands go into each one
    private static final Set<BrigadierCommandPlatform> REGISTERED = new CopyOnWriteArraySet<>();

    static {
        CommandRegistrationCallback.EVENT.register((brigadier, registries, environment) ->
                REGISTERED.forEach(platform -> platform.addTo(brigadier.getRoot())));
    }

    private final GennarioCommand command;
    private final CommandDispatcher dispatcher;

    public BrigadierCommandPlatform(GennarioCommand command) {
        this.command = command;
        this.dispatcher = new CommandDispatcher(command);
    }

    @Override
    public void register() {
        REGISTERED.add(this);
        MinecraftServer server = ModPlugin.getServer();
        if (server == null || server.getCommands() == null) return;
        addTo(server.getCommands().getDispatcher().getRoot());
        updateCommandTreeForPlayers(server);
    }

    @Override
    public void unregister() {
        if (!REGISTERED.remove(this)) return;
        MinecraftServer server = ModPlugin.getServer();
        if (server == null) return;
        RootCommandNode<CommandSourceStack> root = server.getCommands().getDispatcher().getRoot();
        removeChild(root, command.getName());
        command.getAliases().forEach(alias -> removeChild(root, alias));
        updateCommandTreeForPlayers(server);
    }

    private void addTo(RootCommandNode<CommandSourceStack> root) {
        LiteralArgumentBuilder<CommandSourceStack> builder = Commands.literal(command.getName());

        if (!command.getPermissions().isEmpty()) {
            builder.requires(source -> command.hasPermission(source));
        }

        builder.executes(ctx -> {
            dispatcher.dispatch(ctx.getSource(), command.getName(), new String[0]);
            return com.mojang.brigadier.Command.SINGLE_SUCCESS;
        });

        for (GennarioSubCommand sub : command.getSubCommands()) {
            builder.then(buildSubCommand(sub, new ArrayList<>()));
        }

        if (!command.getArguments().isEmpty()) {
            builder.then(buildArgumentChain(command.getArguments(), 0, new ArrayList<>()));
        }

        root.addChild(builder.build());

        CommandNode<CommandSourceStack> mainNode = root.getChild(command.getName());
        for (String alias : command.getAliases()) {
            LiteralArgumentBuilder<CommandSourceStack> aliasBuilder = Commands.literal(alias).redirect(mainNode);
            if (!command.getPermissions().isEmpty()) {
                aliasBuilder.requires(source -> command.hasPermission(source));
            }
            root.addChild(aliasBuilder.build());
        }
    }

    private void removeChild(RootCommandNode<?> root, String name) {
        try {
            for (String fieldName : new String[]{"children", "literals", "arguments"}) {
                Field field = CommandNode.class.getDeclaredField(fieldName);
                field.setAccessible(true);
                ((Map<?, ?>) field.get(root)).remove(name);
            }
        } catch (ReflectiveOperationException e) {
            command.getPlugin().getLogger().warning("[GennarioCommands] Failed to remove command node '" + name + "': " + e.getMessage());
        }
    }

    private void updateCommandTreeForPlayers(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            server.getCommands().sendCommands(player);
        }
    }

    private LiteralArgumentBuilder<CommandSourceStack> buildSubCommand(GennarioSubCommand sub, List<String> parentPath) {
        LiteralArgumentBuilder<CommandSourceStack> literal = Commands.literal(sub.getName());

        if (!sub.getPermissions().isEmpty()) {
            literal.requires(source -> sub.hasPermission(source));
        }

        List<String> fullPath = new ArrayList<>(parentPath);
        fullPath.add(sub.getName());

        literal.executes(ctx -> {
            dispatcher.dispatch(ctx.getSource(), command.getName(), fullPath.toArray(new String[0]));
            return com.mojang.brigadier.Command.SINGLE_SUCCESS;
        });

        for (GennarioSubCommand nested : sub.getSubCommands()) {
            literal.then(buildSubCommand(nested, fullPath));
        }

        if (!sub.getArguments().isEmpty()) {
            literal.then(buildArgumentChain(sub.getArguments(), 0, fullPath));
        }

        return literal;
    }

    private RequiredArgumentBuilder<CommandSourceStack, ?> buildArgumentChain(
            List<Argument<?>> args, int index, List<String> prefixArgs) {
        Argument<?> arg = args.get(index);
        RequiredArgumentBuilder<CommandSourceStack, ?> builder = Commands.argument(arg.getName(), toBrigadierType(arg));

        builder.suggests((ctx, suggestionsBuilder) -> {
            String remaining = suggestionsBuilder.getRemaining().toLowerCase();
            Map<String, Object> previousArgs = new LinkedHashMap<>();
            for (int i = 0; i < index; i++) {
                try {
                    Object val = ctx.getArgument(args.get(i).getName(), Object.class);
                    previousArgs.put(args.get(i).getName(), String.valueOf(val));
                } catch (Exception ignored) {
                }
            }
            TabContext tabCtx = new TabContext(ctx.getSource(), new String[0], index, previousArgs);
            for (String completion : arg.getCompletions(tabCtx)) {
                if (completion.toLowerCase().startsWith(remaining)) {
                    suggestionsBuilder.suggest(completion);
                }
            }
            return suggestionsBuilder.buildFuture();
        });

        boolean last = index + 1 >= args.size();
        if (!last) builder.then(buildArgumentChain(args, index + 1, prefixArgs));

        if (last || !args.get(index + 1).isRequired()) {
            builder.executes(ctx -> {
                String[] rawArgs = collectRawArgs(ctx, args, index, prefixArgs);
                dispatcher.dispatch(ctx.getSource(), command.getName(), rawArgs);
                return com.mojang.brigadier.Command.SINGLE_SUCCESS;
            });
        }

        return builder;
    }

    private String[] collectRawArgs(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx,
                                    List<Argument<?>> args, int lastIndex, List<String> prefixArgs) {
        List<String> result = new ArrayList<>(prefixArgs);
        for (int i = 0; i <= lastIndex; i++) {
            try {
                Object val = ctx.getArgument(args.get(i).getName(), Object.class);
                result.add(String.valueOf(val));
            } catch (Exception ignored) {
            }
        }
        return result.toArray(new String[0]);
    }

    private ArgumentType<?> toBrigadierType(Argument<?> arg) {
        if (arg instanceof IntegerArgument intArg) {
            return IntegerArgumentType.integer(intArg.getMin(), intArg.getMax());
        } else if (arg instanceof DoubleArgument dblArg) {
            return DoubleArgumentType.doubleArg(dblArg.getMin(), dblArg.getMax());
        } else if (arg instanceof FloatArgument fltArg) {
            return FloatArgumentType.floatArg(fltArg.getMin(), fltArg.getMax());
        } else if (arg instanceof LongArgument) {
            return LongArgumentType.longArg();
        } else if (arg instanceof GreedyStringArgument) {
            return StringArgumentType.greedyString();
        }
        return StringArgumentType.word();
    }

}
