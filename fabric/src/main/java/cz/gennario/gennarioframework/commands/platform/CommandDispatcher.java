package cz.gennario.gennarioframework.commands.platform;

import cz.gennario.gennarioframework.platform.fabric.TextFormat;
import net.minecraft.commands.CommandSourceStack;

import cz.gennario.gennarioframework.commands.GennarioCommand;
import cz.gennario.gennarioframework.commands.GennarioSubCommand;
import cz.gennario.gennarioframework.commands.context.CommandContext;
import cz.gennario.gennarioframework.commands.tabcomplete.TabContext;

import java.util.List;
import java.util.Map;

public class CommandDispatcher extends BaseDispatcher<CommandSourceStack> {

    public CommandDispatcher(GennarioCommand command) {
        super(command);
    }

    public boolean dispatch(CommandSourceStack sender, String label, String[] args) {
        return run(sender, label, args);
    }

    public List<String> tabComplete(CommandSourceStack sender, String[] args) {
        return complete(sender, args);
    }

    @Override
    protected void send(CommandSourceStack sender, String message) {
        sender.sendSystemMessage(TextFormat.component(message));
    }

    @Override
    protected boolean isPlayer(CommandSourceStack sender) {
        return sender.getPlayer() != null;
    }

    // the server console and functions, not entities
    @Override
    protected boolean isConsole(CommandSourceStack sender) {
        return sender.getEntity() == null;
    }

    @Override
    protected boolean allowed(GennarioCommand command, CommandSourceStack sender) {
        return command.hasPermission(sender);
    }

    @Override
    protected boolean allowed(GennarioSubCommand sub, CommandSourceStack sender) {
        return sub.hasPermission(sender);
    }

    @Override
    protected boolean onCooldown(GennarioCommand command, CommandSourceStack sender) {
        return command.isOnCooldown(sender);
    }

    @Override
    protected boolean onCooldown(GennarioSubCommand sub, CommandSourceStack sender) {
        return sub.isOnCooldown(sender);
    }

    @Override
    protected long remaining(GennarioCommand command, CommandSourceStack sender) {
        return command.getRemainingCooldown(sender);
    }

    @Override
    protected long remaining(GennarioSubCommand sub, CommandSourceStack sender) {
        return sub.getRemainingCooldown(sender);
    }

    @Override
    protected void cool(GennarioCommand command, CommandSourceStack sender) {
        command.applyCooldown(sender);
    }

    @Override
    protected CommandContext context(CommandSourceStack sender, String label, String[] args, GennarioCommand root,
                                     Map<String, Object> parsed) {
        return new CommandContext(sender, label, args, root, parsed);
    }

    @Override
    protected TabContext tabContext(CommandSourceStack sender, String[] args, int index, Map<String, Object> previous) {
        return new TabContext(sender, args, index, previous);
    }

    @Override
    protected void handleError(GennarioCommand owner, CommandSourceStack sender, Exception e) {
        owner.getErrorHandler().accept(sender, e);
    }

    @Override
    protected void handleWrongSender(CommandSourceStack sender, String label) {
        command.getWrongSenderHandler().accept(sender, label);
    }

    @Override
    protected void handleDenied(CommandSourceStack sender, String label) {
        command.getNoPermissionHandler().accept(sender, label);
    }

}
