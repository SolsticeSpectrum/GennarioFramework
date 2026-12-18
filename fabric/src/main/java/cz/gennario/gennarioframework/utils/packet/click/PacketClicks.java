package cz.gennario.gennarioframework.utils.packet.click;

import cz.gennario.gennarioframework.utils.packet.PacketUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

// clicks on packet entities, fed by the mixin
public final class PacketClicks {

    private static final long RIGHT_CLICK_DEDUP_MS = 50L;
    private static final Map<String, Long> LAST_RIGHT_CLICK = new ConcurrentHashMap<>();

    private PacketClicks() {
    }

    public static void attack(ServerPlayer player, int entityId) {
        PacketClickResponse response = PacketUtils.entityClickMap.get(entityId);
        if (response == null) return;
        PacketClickType type = player.isShiftKeyDown() ? PacketClickType.SHIFT_LEFT : PacketClickType.LEFT;
        response.onClick(List.of(type), player);
    }

    public static void interact(ServerPlayer player, int entityId, InteractionHand hand, boolean secondary) {
        PacketClickResponse response = PacketUtils.entityClickMap.get(entityId);
        if (response == null || hand == InteractionHand.OFF_HAND) return;

        UUID uuid = player.getUUID();
        long now = System.currentTimeMillis();
        Long last = LAST_RIGHT_CLICK.get(uuid + ":" + entityId);
        if (last != null && now - last < RIGHT_CLICK_DEDUP_MS) return;
        LAST_RIGHT_CLICK.put(uuid + ":" + entityId, now);

        PacketClickType type = secondary ? PacketClickType.SHIFT_RIGHT : PacketClickType.RIGHT;
        response.onClick(List.of(type), player);
    }

}
