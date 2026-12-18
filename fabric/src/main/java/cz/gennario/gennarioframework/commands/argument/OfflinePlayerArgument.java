package cz.gennario.gennarioframework.commands.argument;

import cz.gennario.gennarioframework.commands.tabcomplete.TabContext;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;

import java.util.Arrays;
import java.util.List;

// the profile of any player, bukkit's OfflinePlayer
public class OfflinePlayerArgument extends Argument<NameAndId> {

    public OfflinePlayerArgument(String name) {
        super(name, NameAndId.class);
    }

    @Override
    public NameAndId parse(String input) throws ArgumentParseException {
        if (input == null || input.isEmpty()) {
            throw new ArgumentParseException(input, "player name");
        }
        ServerPlayer online = ModPlugin.getServer().getPlayerList().getPlayerByName(input);
        if (online != null) return online.nameAndId();
        return ModPlugin.getServer().services().nameToIdCache().get(input)
                .orElseGet(() -> new NameAndId(UUIDUtil.createOfflinePlayerUUID(input), input));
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
