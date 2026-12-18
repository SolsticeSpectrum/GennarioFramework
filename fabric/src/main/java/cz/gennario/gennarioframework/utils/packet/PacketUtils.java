package cz.gennario.gennarioframework.utils.packet;

import cz.gennario.gennarioframework.utils.packet.backend.PacketBackendMode;
import net.minecraft.SharedConstants;
import cz.gennario.gennarioframework.platform.Pos;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import cz.gennario.gennarioframework.utils.packet.click.PacketClickResponse;
import cz.gennario.gennarioframework.utils.packet.equipment.PacketEquipmentEntry;
import cz.gennario.gennarioframework.utils.packet.equipment.PacketEquipmentSlot;
import com.mojang.datafixers.util.Pair;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.*;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

// client side only entities with vanilla packets, what PacketEvents does on paper
public final class PacketUtils {

    // there is no packet library to pick on fabric, packets are vanilla and clicks come through a mixin.
    // kept so callers see the same api and values as on paper
    public static int MINECRAFT_VERSION = -1;

    public static void init() {
        MINECRAFT_VERSION = Integer.parseInt(SharedConstants.getCurrentVersion().name().split("[.-]")[1]);
    }

    public static void shutdown() {
    }

    public static void configureBackend(PacketBackendMode requestedMode, boolean fallbackEnabled, PacketBackendMode autoPriority) {
    }

    public static PacketBackendMode getActiveBackendMode() {
        return PacketBackendMode.PACKETEVENTS;
    }

    public static boolean isBackendFallbackEnabled() {
        return false;
    }

    public static final Map<Integer, PacketClickResponse> entityClickMap = new HashMap<>();

    public static List<SynchedEntityData.DataValue<?>> createMetadata() {
        return new ArrayList<>();
    }

    public static <T> List<SynchedEntityData.DataValue<?>> addMetadata(List<SynchedEntityData.DataValue<?>> list, int index,
                                                                       EntityDataSerializer<T> type, T value) {
        if (value == null) return list;
        list.add(new SynchedEntityData.DataValue<>(index, type, value));
        return list;
    }

    public static void sendSpawnPacket(ServerPlayer player, EntityType<?> entityType, Pos location, int entityId,
                                       Vec3 velocity, float yaw, float pitch) {
        guarded("spawn", () -> {
            send(player, new ClientboundAddEntityPacket(entityId, UUID.randomUUID(),
                    location.x(), location.y(), location.z(), pitch, yaw, entityType, 0,
                    velocity != null ? velocity : Vec3.ZERO, yaw));
        });
    }

    public static void sendMetadataPacket(ServerPlayer player, int entityId, List<SynchedEntityData.DataValue<?>> metadata) {
        if (metadata == null || metadata.isEmpty()) return;
        guarded("metadata", () -> {
            send(player, new ClientboundSetEntityDataPacket(entityId, metadata));
        });
    }

    public static void sendEquipmentPacket(ServerPlayer player, int entityId, List<PacketEquipmentEntry> entries) {
        if (entries == null || entries.isEmpty()) return;
        guarded("equipment", () -> {
            List<Pair<EquipmentSlot, ItemStack>> equipment = new ArrayList<>();
            for (PacketEquipmentEntry entry : entries) {
                equipment.add(Pair.of(toSlot(entry.slot()), entry.itemStack()));
            }
            send(player, new ClientboundSetEquipmentPacket(entityId, equipment));
        });
    }

    public static void sendDestroyPacket(ServerPlayer player, int entityId) {
        guarded("destroy", () -> {
            send(player, new ClientboundRemoveEntitiesPacket(entityId));
        });
    }

    public static void sendTeleportPacket(ServerPlayer player, int entityId, Pos location) {
        guarded("teleport", () -> {
            PositionMoveRotation to = new PositionMoveRotation(new Vec3(location.x(), location.y(), location.z()),
                    Vec3.ZERO, location.yaw(), location.pitch());
            send(player, new ClientboundTeleportEntityPacket(entityId, to, Set.of(), false));
        });
    }

    public static void sendHeadRotationPacket(ServerPlayer player, int entityId, float yaw) {
        guarded("head rotation", () -> {
            // the constructor wants a real entity
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
            buf.writeVarInt(entityId);
            buf.writeByte(Mth.packDegrees(yaw));
            send(player, ClientboundRotateHeadPacket.STREAM_CODEC.decode(buf));
            buf.release();
        });
    }

    public static void sendBodyRotationPacket(ServerPlayer player, int entityId, Pos location) {
        sendRotationPacket(player, entityId, location.yaw(), location.pitch());
    }

    public static void sendRotationPacket(ServerPlayer player, int entityId, float yaw, float pitch) {
        guarded("rotation", () -> {
            send(player, new ClientboundMoveEntityPacket.Rot(entityId, Mth.packDegrees(yaw), Mth.packDegrees(pitch), false));
        });
    }

    public static void sendVelocityPacket(ServerPlayer player, int entityId, Vec3 velocity) {
        if (velocity == null) return;
        guarded("velocity", () -> {
            send(player, new ClientboundSetEntityMotionPacket(entityId, velocity));
        });
    }

    // random in a high positive range so it never meets a real entity
    public static int generateRandomEntityId() {
        return 1_000_000_000 + ThreadLocalRandom.current().nextInt(1_147_483_647);
    }

    public static void teleportToLocation(ServerPlayer player, Pos location) {
        sendTeleportPacket(player, player.getId(), location);
        sendHeadRotationPacket(player, player.getId(), location.yaw());
    }

    public static void teleportToLocation(ServerPlayer sender, Entity entity, Pos location) {
        sendTeleportPacket(sender, entity.getId(), location);
        sendHeadRotationPacket(sender, entity.getId(), location.yaw());
    }

    public static int convertVelocity(double velocity) {
        return (int) (clamp(velocity, -3.9, 3.9) * 8000);
    }

    public static double clamp(double targetNum, double min, double max) {
        return Math.max(min, Math.min(targetNum, max));
    }

    public static int getDisplayMetadataOffset() {
        return 0;
    }

    public static int getDisplayMetadataOffset(ServerPlayer player) {
        return 0;
    }

    public static int getBlockStateId(BlockState state) {
        return Block.getId(state);
    }

    private static void guarded(String what, Runnable send) {
        try {
            send.run();
        } catch (Exception e) {
            cz.gennario.gennarioframework.Main.getInstance().getLogger().warning("[PacketUtils] Failed to send " + what + " packet: " + e.getMessage());
        }
    }

    private static void send(ServerPlayer player, Packet<?> packet) {
        if (ModPlugin.getServer() != null) player.connection.send(packet);
    }

    private static EquipmentSlot toSlot(PacketEquipmentSlot slot) {
        return switch (slot) {
            case MAINHAND -> EquipmentSlot.MAINHAND;
            case OFFHAND -> EquipmentSlot.OFFHAND;
            case FEET -> EquipmentSlot.FEET;
            case LEGS -> EquipmentSlot.LEGS;
            case CHEST -> EquipmentSlot.CHEST;
            case HEAD -> EquipmentSlot.HEAD;
        };
    }

}
