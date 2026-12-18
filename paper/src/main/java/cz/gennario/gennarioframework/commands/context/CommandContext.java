package cz.gennario.gennarioframework.commands.context;

import cz.gennario.gennarioframework.commands.GennarioCommand;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import lombok.Getter;

import java.util.Map;

@Getter
public class CommandContext extends BaseContext {

    private final CommandSender sender;

    public CommandContext(CommandSender sender, String label, String[] rawArgs,
                          GennarioCommand command, Map<String, Object> parsedArgs) {
        super(label, rawArgs, command, parsedArgs);
        this.sender = sender;
    }

    public Player player() {
        return sender instanceof Player ? (Player) sender : null;
    }

    public boolean isPlayer() {
        return sender instanceof Player;
    }

    public void reply(String message) {
        sender.sendMessage(cz.gennario.gennarioframework.utils.Utils.colorize(message));
    }

}
