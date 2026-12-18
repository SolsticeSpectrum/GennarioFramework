package cz.gennario.gennarioframework.utils.placeholder;

import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import net.minecraft.server.level.ServerPlayer;

public class SegmentInstance extends SegmentValue {

    public SegmentInstance(PlaceholderSegment.SegmentType type, Object value) {
        super(type, value);
    }

    public ServerPlayer getAsPlayer() {
        return ModPlugin.getServer() == null ? null : ModPlugin.getServer().getPlayerList().getPlayer(getAsString());
    }

}
