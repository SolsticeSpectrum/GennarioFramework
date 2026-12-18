package cz.gennario.gennarioframework.utils.packet.entity;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import cz.gennario.gennarioframework.utils.Utils;
import cz.gennario.gennarioframework.utils.packet.PacketUtils;
import cz.gennario.gennarioframework.utils.packet.equipment.PacketEquipmentEntry;
import lombok.Getter;
import net.minecraft.network.chat.Component;
import cz.gennario.gennarioframework.platform.fabric.TextFormat;
import cz.gennario.gennarioframework.platform.Pos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.Rotations;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Getter
public abstract class PacketEntityExtender {

    private final int entityId;

    private final EntityType<?> entityType;
    private Pos location;
    private Vec3 vector;

    private final boolean crouching, invisible, glowing, elytraFlying, showName, silent, noGravity;
    private final String name;

    private final List<PacketEquipmentEntry> equipment;

    public PacketEntityExtender() {
        this.entityId = PacketUtils.generateRandomEntityId();
        this.entityType = EntityTypes.PIG;

        this.invisible = false;
        this.crouching = false;
        this.glowing = false;
        this.elytraFlying = false;
        this.showName = false;
        this.noGravity = true;
        this.silent = true;

        this.name = "";

        this.equipment = new ArrayList<>();
    }

    public void spawn(ServerPlayer player) {
        float yaw = location != null ? location.yaw() : 0;
        float pitch = location != null ? location.pitch() : 0;
        PacketUtils.sendSpawnPacket(player, entityType, location, entityId, vector, yaw, pitch);

        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();

        byte flags = 0;
        if (crouching) flags += (byte) 0x02;
        if (invisible) flags += (byte) 0x20;
        if (glowing) flags += (byte) 0x40;
        if (elytraFlying) flags += (byte) 0x80;
        PacketUtils.addMetadata(metadata, 0, EntityDataSerializers.BYTE, flags);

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
        PacketUtils.addMetadata(metadata, 5, EntityDataSerializers.BOOLEAN, noGravity);

        PacketUtils.sendMetadataPacket(player, entityId, metadata);

        if (!equipment.isEmpty()) {
            PacketUtils.sendEquipmentPacket(player, entityId, equipment);
        }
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

    public abstract PacketEntityExtender setEntityType(EntityType<?> entityType);

    public abstract PacketEntityExtender setLocation(Pos location);

    public abstract PacketEntityExtender addEquipment(PacketEquipmentEntry... equipment);

    public abstract PacketEntityExtender addEquipment(PacketEquipmentEntry equipment);

    public abstract PacketEntityExtender setEquipment(List<PacketEquipmentEntry> equipment);

    public abstract PacketEntityExtender setInvisible(boolean invisible);

    public abstract PacketEntityExtender setShowName(boolean showName);

    public abstract PacketEntityExtender setName(String name);

    public abstract PacketEntityExtender setNoGravity(boolean hasNoGravity);

    public abstract PacketEntityExtender setSilent(boolean silent);

    public abstract PacketEntityExtender setCoreLocation(Pos coreLocation);

    public abstract PacketEntityExtender setGlowing(boolean glowing);

    public abstract PacketEntityExtender setHeadRotation(Rotations headRotation);

    public abstract PacketEntityExtender setBodyRotation(Rotations bodyRotation);

    public abstract PacketEntityExtender setLeftArmRotation(Rotations leftArmRotation);

    public abstract PacketEntityExtender setLeftLegRotation(Rotations leftLegRotation);

    public abstract PacketEntityExtender setRightArmRotation(Rotations rightArmRotation);

    public abstract PacketEntityExtender setRightLegRotation(Rotations rightLegRotation);

    public abstract PacketEntityExtender setCrouching(boolean crouching);

    public abstract PacketEntityExtender setElytraFlying(boolean elytraFlying);
}
