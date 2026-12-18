package cz.gennario.gennarioframework.commands.argument;

import cz.gennario.gennarioframework.commands.tabcomplete.TabContext;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import net.minecraft.server.level.ServerPlayer;

import java.util.Arrays;
import java.util.List;

public class PlayerArgument extends Argument<ServerPlayer> {

    public PlayerArgument(String name) {
        super(name, ServerPlayer.class);
    }

    @Override
    public ServerPlayer parse(String input) throws ArgumentParseException {
        ServerPlayer player = ModPlugin.getServer().getPlayerList().getPlayerByName(input);
        if (player == null) {
            throw new ArgumentParseException(input, "online player name");
        }
        return player;
    }

    @Override
    public String getTypeName() {
        return "player";
    }

    @Override
    protected List<String> getDefaultCompletions(TabContext context) {
        return Arrays.asList(ModPlugin.getServer().getPlayerNames());
    }

}
