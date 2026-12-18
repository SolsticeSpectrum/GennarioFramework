package cz.gennario.gennarioframework.commands.context;

import cz.gennario.gennarioframework.commands.GennarioCommand;
import cz.gennario.gennarioframework.platform.fabric.TextFormat;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import lombok.Getter;

import java.util.Map;

@Getter
public class CommandContext extends BaseContext {

    private final CommandSourceStack sender;

    public CommandContext(CommandSourceStack sender, String label, String[] rawArgs,
                          GennarioCommand command, Map<String, Object> parsedArgs) {
        super(label, rawArgs, command, parsedArgs);
        this.sender = sender;
    }

    public ServerPlayer player() {
        return sender.getPlayer();
    }

    public boolean isPlayer() {
        return sender.getPlayer() != null;
    }

    public void reply(String message) {
        sender.sendSystemMessage(TextFormat.component(cz.gennario.gennarioframework.utils.Utils.colorize(message)));
    }

}
