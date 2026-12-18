package cz.gennario.gennarioframework.utils.packet.entity;

import cz.gennario.gennarioframework.platform.Pos;
import cz.gennario.gennarioframework.platform.fabric.TextFormat;
import cz.gennario.gennarioframework.utils.Utils;
import cz.gennario.gennarioframework.utils.packet.PacketUtils;
import cz.gennario.gennarioframework.utils.packet.click.PacketClickResponse;
import cz.gennario.gennarioframework.utils.packet.equipment.PacketEquipmentEntry;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Setter
@Getter
public class PacketEntity {
    private int entityId;
    private Vec3 velocity;

    private EntityType<?> entityType;
    private boolean crouching, fire, swimming, sprinting, invisible, glowing, elytraFlying, showName, silent, gravity;
    private String name;
    private Pos location;
    private float rotationYaw = -1, rotationPitch = -1;
    private int ticksFrozen, airTicks = 300;

    private List<PacketEquipmentEntry> equipment;
    /** Kept for API compatibility — no longer holds a ProtocolLib PacketContainer. */
    public Object entityPacketContainer;

    public PacketEntity() {
        this.entityId = PacketUtils.generateRandomEntityId();
        this.entityType = EntityTypes.PIG;
        this.invisible = false;
        this.crouching = false;
        this.glowing = false;
        this.elytraFlying = false;
        this.showName = false;
        this.gravity = true;
        this.silent = true;
        this.name = "";
        this.equipment = new ArrayList<>();
    }

    public void spawnEntity(ServerPlayer player) {
        sendSpawn(player, entityType);
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.sendMetadataPacket(player, entityId, updateEntity(player, metadata));
    }

    protected void sendSpawn(ServerPlayer player, EntityType<?> type) {
        float yaw = rotationYaw != -1 ? rotationYaw : (location != null ? location.yaw() : 0);
        float pitch = rotationPitch != -1 ? rotationPitch : (location != null ? location.pitch() : 0);
        PacketUtils.sendSpawnPacket(player, type, location, entityId, velocity, yaw, pitch);
    }

    protected List<SynchedEntityData.DataValue<?>> updateEntity(ServerPlayer player, List<SynchedEntityData.DataValue<?>> metadata) {
        byte flags = 0;
        if (fire) flags += (byte) 0x01;
        if (crouching) flags += (byte) 0x02;
        if (sprinting) flags += (byte) 0x08;
        if (swimming) flags += (byte) 0x10;
        if (invisible) flags += (byte) 0x20;
        if (glowing) flags += (byte) 0x40;
        if (elytraFlying) flags += (byte) 0x80;

        PacketUtils.addMetadata(metadata, 0, EntityDataSerializers.BYTE, flags);
        PacketUtils.addMetadata(metadata, 1, EntityDataSerializers.INT, airTicks);

        if (name != null && !name.isEmpty()) {
            try {
                String colorized = Utils.colorize(player, name);
                Component component = TextFormat.component(colorized);
                PacketUtils.addMetadata(metadata, 2, EntityDataSerializers.OPTIONAL_COMPONENT, Optional.of(component));
            } catch (Exception e) {
                PacketUtils.addMetadata(metadata, 2, EntityDataSerializers.STRING, name);
            }
        }

        PacketUtils.addMetadata(metadata, 3, EntityDataSerializers.BOOLEAN, showName);
        PacketUtils.addMetadata(metadata, 4, EntityDataSerializers.BOOLEAN, silent);
        PacketUtils.addMetadata(metadata, 5, EntityDataSerializers.BOOLEAN, !gravity);
        PacketUtils.addMetadata(metadata, 7, EntityDataSerializers.INT, ticksFrozen);

        for (PacketEquipmentEntry entry : getEquipment()) {
            PacketUtils.sendEquipmentPacket(player, entityId, List.of(entry));
        }

        return metadata;
    }

    public void delete(ServerPlayer player) {
        PacketUtils.sendDestroyPacket(player, entityId);
    }

    public void teleport(ServerPlayer player, Pos location) {
        this.location = location;
        PacketUtils.sendTeleportPacket(player, entityId, location);
        PacketUtils.sendBodyRotationPacket(player, entityId, location);
        PacketUtils.sendHeadRotationPacket(player, entityId, location.yaw());
    }

    public void addClickEvent(PacketClickResponse clickResponse) {
        PacketUtils.entityClickMap.put(entityId, clickResponse);
    }

    // ── UPDATE SPECIFIC THINGS ────────────────────────────────────────────────

    public PacketEntity updateName(ServerPlayer player) {
        return updateName(player, name);
    }

    public PacketEntity updateName(ServerPlayer player, String name) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        if (name != null && !name.isEmpty()) {
            try {
                String colorized = Utils.colorize(player, name);
                Component component = TextFormat.component(colorized);
                PacketUtils.addMetadata(metadata, 2, EntityDataSerializers.OPTIONAL_COMPONENT, Optional.of(component));
            } catch (Exception e) {
                PacketUtils.addMetadata(metadata, 2, EntityDataSerializers.STRING, name);
            }
        }
        PacketUtils.sendMetadataPacket(player, entityId, metadata);
        return this;
    }

    public PacketEntity updateEquipment(ServerPlayer player) {
        return updateEquipment(player, equipment);
    }

    public PacketEntity updateEquipment(ServerPlayer player, List<PacketEquipmentEntry> equipment) {
        if (equipment != null && !equipment.isEmpty()) {
            PacketUtils.sendEquipmentPacket(player, entityId, equipment);
        }
        return this;
    }

    public PacketEntity updateRotation(ServerPlayer player) {
        return updateRotation(player, rotationYaw, rotationPitch);
    }

    public PacketEntity updateRotation(ServerPlayer player, float yaw, float pitch) {
        if (pitch == -1 && yaw == -1) return this;
        PacketUtils.sendRotationPacket(player, entityId,
                yaw != -1 ? yaw : 0,
                pitch != -1 ? pitch : 0);
        return this;
    }

    public PacketEntity updateVelocity(ServerPlayer player) {
        return updateVelocity(player, velocity);
    }

    public PacketEntity updateVelocity(ServerPlayer player, Vec3 vector) {
        if (vector == null) return this;
        PacketUtils.sendVelocityPacket(player, entityId, vector);
        return this;
    }

    public PacketEntity updateEntityFlags(ServerPlayer player) {
        return updateEntityFlags(player, fire, crouching, swimming, sprinting, invisible, glowing, elytraFlying);
    }

    public PacketEntity updateEntityFlags(ServerPlayer player, boolean fire, boolean crouching, boolean swimming,
                                          boolean sprinting, boolean invisible, boolean glowing, boolean elytraFlying) {
        byte flags = 0;
        if (fire) flags += (byte) 0x01;
        if (crouching) flags += (byte) 0x02;
        if (sprinting) flags += (byte) 0x08;
        if (swimming) flags += (byte) 0x10;
        if (invisible) flags += (byte) 0x20;
        if (glowing) flags += (byte) 0x40;
        if (elytraFlying) flags += (byte) 0x80;

        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.addMetadata(metadata, 0, EntityDataSerializers.BYTE, flags);
        PacketUtils.sendMetadataPacket(player, entityId, metadata);
        return this;
    }

    public PacketEntity updateFire(ServerPlayer player, boolean fire) {
        return updateEntityFlags(player, fire, crouching, swimming, sprinting, invisible, glowing, elytraFlying);
    }

    public PacketEntity updateCrouching(ServerPlayer player, boolean crouching) {
        return updateEntityFlags(player, fire, crouching, swimming, sprinting, invisible, glowing, elytraFlying);
    }

    public PacketEntity updateSwimming(ServerPlayer player, boolean swimming) {
        return updateEntityFlags(player, fire, crouching, swimming, sprinting, invisible, glowing, elytraFlying);
    }

    public PacketEntity updateSprinting(ServerPlayer player, boolean sprinting) {
        return updateEntityFlags(player, fire, crouching, swimming, sprinting, invisible, glowing, elytraFlying);
    }

    public PacketEntity updateInvisible(ServerPlayer player, boolean invisible) {
        return updateEntityFlags(player, fire, crouching, swimming, sprinting, invisible, glowing, elytraFlying);
    }

    public PacketEntity updateGlowing(ServerPlayer player, boolean glowing) {
        return updateEntityFlags(player, fire, crouching, swimming, sprinting, invisible, glowing, elytraFlying);
    }

    public PacketEntity updateElytraFlying(ServerPlayer player, boolean elytraFlying) {
        return updateEntityFlags(player, fire, crouching, swimming, sprinting, invisible, glowing, elytraFlying);
    }

    public PacketEntity updateAirTicks(ServerPlayer player) {
        return updateAirTicks(player, airTicks);
    }

    public PacketEntity updateAirTicks(ServerPlayer player, int airTicks) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.addMetadata(metadata, 1, EntityDataSerializers.INT, airTicks);
        PacketUtils.sendMetadataPacket(player, entityId, metadata);
        return this;
    }

    public PacketEntity updateShowName(ServerPlayer player) {
        return updateShowName(player, showName);
    }

    public PacketEntity updateShowName(ServerPlayer player, boolean showName) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.addMetadata(metadata, 3, EntityDataSerializers.BOOLEAN, showName);
        PacketUtils.sendMetadataPacket(player, entityId, metadata);
        return this;
    }

    public PacketEntity updateSilent(ServerPlayer player) {
        return updateSilent(player, silent);
    }

    public PacketEntity updateSilent(ServerPlayer player, boolean silent) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.addMetadata(metadata, 4, EntityDataSerializers.BOOLEAN, silent);
        PacketUtils.sendMetadataPacket(player, entityId, metadata);
        return this;
    }

    public PacketEntity updateNoGravity(ServerPlayer player) {
        return updateNoGravity(player, gravity);
    }

    public PacketEntity updateNoGravity(ServerPlayer player, boolean noGravity) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.addMetadata(metadata, 5, EntityDataSerializers.BOOLEAN, !noGravity);
        PacketUtils.sendMetadataPacket(player, entityId, metadata);
        return this;
    }

    public PacketEntity updateTicksFrozen(ServerPlayer player) {
        return updateTicksFrozen(player, ticksFrozen);
    }

    public PacketEntity updateTicksFrozen(ServerPlayer player, int ticksFrozen) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.addMetadata(metadata, 6, EntityDataSerializers.INT, ticksFrozen);
        PacketUtils.sendMetadataPacket(player, entityId, metadata);
        return this;
    }

    public PacketEntity updateSlimeSize(ServerPlayer player, int size) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.addMetadata(metadata, 16, EntityDataSerializers.INT, size);
        PacketUtils.sendMetadataPacket(player, entityId, metadata);
        return this;
    }

    // ── Equipment setters ─────────────────────────────────────────────────────

    @SafeVarargs
    public final PacketEntity addEquipment(PacketEquipmentEntry... entries) {
        this.equipment.addAll(Arrays.asList(entries));
        return this;
    }

    public PacketEntity addEquipment(PacketEquipmentEntry entry) {
        this.equipment.add(entry);
        return this;
    }

    public PacketEntity setEquipment(List<PacketEquipmentEntry> equipment) {
        this.equipment = equipment;
        return this;
    }

    // ── Fluent setters ────────────────────────────────────────────────────────

    public PacketEntity setInvisible(boolean invisible) {
        this.invisible = invisible;
        return this;
    }

    public PacketEntity setShowName(boolean showName) {
        this.showName = showName;
        return this;
    }

    public PacketEntity setName(String name) {
        this.name = name;
        return this;
    }

    public PacketEntity setGravity(boolean gravity) {
        this.gravity = gravity;
        return this;
    }

    public PacketEntity setSilent(boolean silent) {
        this.silent = silent;
        return this;
    }

    public PacketEntity setLocation(Pos location) {
        this.location = location;
        return this;
    }

    public PacketEntity setGlowing(boolean glowing) {
        this.glowing = glowing;
        return this;
    }

    public PacketEntity setCrouching(boolean crouching) {
        this.crouching = crouching;
        return this;
    }

    public PacketEntity setElytraFlying(boolean elytraFlying) {
        this.elytraFlying = elytraFlying;
        return this;
    }

    public PacketEntity setEntityType(EntityType<?> entityType) {
        this.entityType = entityType;
        return this;
    }

    public PacketEntity setTicksFrozen(int ticksFrozen) {
        this.ticksFrozen = ticksFrozen;
        return this;
    }

    public PacketEntity setVelocity(Vec3 velocity) {
        this.velocity = velocity;
        return this;
    }

    public PacketEntity setRotation(float yaw, float pitch) {
        this.rotationYaw = yaw;
        this.rotationPitch = pitch;
        return this;
    }

    public PacketEntity setRotationYaw(float yaw) {
        this.rotationYaw = yaw;
        return this;
    }

    public PacketEntity setRotationPitch(float pitch) {
        this.rotationPitch = pitch;
        return this;
    }

    public PacketEntity setFire(boolean fire) {
        this.fire = fire;
        return this;
    }

    public PacketEntity setSwimming(boolean swimming) {
        this.swimming = swimming;
        return this;
    }

    public PacketEntity setSprinting(boolean sprinting) {
        this.sprinting = sprinting;
        return this;
    }

    public PacketEntity setAirTicks(int airTicks) {
        this.airTicks = airTicks;
        return this;
    }
}
