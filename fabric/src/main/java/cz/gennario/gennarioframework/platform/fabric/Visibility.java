package cz.gennario.gennarioframework.platform.fabric;

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

// bukkit's hidePlayer: the viewer loses both the entity and the tab list entry
public final class Visibility {

    // implemented on the chunk map's tracked entity by a mixin
    public interface Tracked {
        void gennario$remove(ServerPlayer viewer);

        void gennario$update(ServerPlayer viewer);
    }

    public interface Tracker {
        Tracked gennario$tracked(int entityId);
    }

    private static final Map<UUID, Set<UUID>> HIDDEN = new HashMap<>();

    static {
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> HIDDEN.remove(handler.player.getUUID()));
    }

    private Visibility() {
    }

    public static boolean isHidden(ServerPlayer viewer, UUID target) {
        Set<UUID> hidden = HIDDEN.get(viewer.getUUID());
        return hidden != null && hidden.contains(target);
    }

    public static void hide(ServerPlayer viewer, ServerPlayer target) {
        if (viewer == target) return;
        HIDDEN.computeIfAbsent(viewer.getUUID(), id -> new HashSet<>()).add(target.getUUID());
        Tracked tracked = tracked(target);
        if (tracked != null) tracked.gennario$remove(viewer);
        viewer.connection.send(new ClientboundPlayerInfoRemovePacket(List.of(target.getUUID())));
    }

    public static void show(ServerPlayer viewer, ServerPlayer target) {
        Set<UUID> hidden = HIDDEN.get(viewer.getUUID());
        if (hidden == null || !hidden.remove(target.getUUID())) return;
        viewer.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(target)));
        Tracked tracked = tracked(target);
        if (tracked != null) tracked.gennario$update(viewer);
    }

    private static Tracked tracked(ServerPlayer target) {
        return ((Tracker) target.level().getChunkSource().chunkMap).gennario$tracked(target.getId());
    }
}
