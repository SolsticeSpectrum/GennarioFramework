package cz.gennario.gennarioframework.commands.platform;

import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import cz.gennario.gennarioframework.commands.GennarioCommand;
import cz.gennario.gennarioframework.commands.GennarioSubCommand;
import cz.gennario.gennarioframework.commands.context.CommandContext;
import cz.gennario.gennarioframework.commands.tabcomplete.TabContext;

import java.util.List;
import java.util.Map;

public class CommandDispatcher extends BaseDispatcher<CommandSender> {

    public CommandDispatcher(GennarioCommand command) {
        super(command);
    }

    public boolean dispatch(CommandSender sender, String label, String[] args) {
        return run(sender, label, args);
    }

    public List<String> tabComplete(CommandSender sender, String[] args) {
        return complete(sender, args);
    }

    @Override
    protected void send(CommandSender sender, String message) {
        sender.sendMessage(message);
    }

    @Override
    protected boolean isPlayer(CommandSender sender) {
        return sender instanceof Player;
    }

    @Override
    protected boolean isConsole(CommandSender sender) {
        return sender instanceof ConsoleCommandSender;
    }

    @Override
    protected boolean allowed(GennarioCommand command, CommandSender sender) {
        return command.hasPermission(sender);
    }

    @Override
    protected boolean allowed(GennarioSubCommand sub, CommandSender sender) {
        return sub.hasPermission(sender);
    }

    @Override
    protected boolean onCooldown(GennarioCommand command, CommandSender sender) {
        return command.isOnCooldown(sender);
    }

    @Override
    protected boolean onCooldown(GennarioSubCommand sub, CommandSender sender) {
        return sub.isOnCooldown(sender);
    }

    @Override
    protected long remaining(GennarioCommand command, CommandSender sender) {
        return command.getRemainingCooldown(sender);
    }

    @Override
    protected long remaining(GennarioSubCommand sub, CommandSender sender) {
        return sub.getRemainingCooldown(sender);
    }

    @Override
    protected void cool(GennarioCommand command, CommandSender sender) {
        command.applyCooldown(sender);
    }

    @Override
    protected CommandContext context(CommandSender sender, String label, String[] args, GennarioCommand root,
                                     Map<String, Object> parsed) {
        return new CommandContext(sender, label, args, root, parsed);
    }

    @Override
    protected TabContext tabContext(CommandSender sender, String[] args, int index, Map<String, Object> previous) {
        return new TabContext(sender, args, index, previous);
    }

    @Override
    protected void handleError(GennarioCommand owner, CommandSender sender, Exception e) {
        owner.getErrorHandler().accept(sender, e);
    }

    @Override
    protected void handleWrongSender(CommandSender sender, String label) {
        command.getWrongSenderHandler().accept(sender, label);
    }

    @Override
    protected void handleDenied(CommandSender sender, String label) {
        command.getNoPermissionHandler().accept(sender, label);
    }

}
