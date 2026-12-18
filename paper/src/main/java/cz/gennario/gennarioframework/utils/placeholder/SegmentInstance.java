package cz.gennario.gennarioframework.utils.placeholder;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class SegmentInstance extends SegmentValue {

    public SegmentInstance(PlaceholderSegment.SegmentType type, Object value) {
        super(type, value);
    }

    public Player getAsPlayer() {
        return Bukkit.getPlayer(getAsString());
    }

}
