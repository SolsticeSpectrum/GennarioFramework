package cz.gennario.gennarioframework.utils.packet.types;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import cz.gennario.gennarioframework.utils.packet.PacketUtils;
import cz.gennario.gennarioframework.utils.packet.entity.PacketEntity;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.Rotations;

import java.util.List;

@Setter
@Getter
public class PacketArmorStand extends PacketEntity {

    private boolean small, arms, baseplate, marker;
    private Rotations headRotation, bodyRotation, leftArmRotation, rightArmRotation, leftLegRotation, rightLegRotation;

    public PacketArmorStand() {
        super();

        this.small = false;
        this.arms = true;
        this.baseplate = true;
    }

    public void spawn(ServerPlayer player) {
        sendSpawn(player, EntityTypes.ARMOR_STAND);
        updateArmorStand(player);
    }

    protected void updateArmorStand(ServerPlayer player) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        super.updateEntity(player, metadata);

        byte flags = 0;
        if (small) flags += (byte) 0x01;
        if (arms) flags += (byte) 0x04;
        if (!baseplate) flags += (byte) 0x08;
        if (marker) flags += (byte) 0x10;

        PacketUtils.addMetadata(metadata, 15, EntityDataSerializers.BYTE, flags);

        if (headRotation != null) PacketUtils.addMetadata(metadata, 16, EntityDataSerializers.ROTATIONS, toVec(headRotation));
        if (bodyRotation != null) PacketUtils.addMetadata(metadata, 17, EntityDataSerializers.ROTATIONS, toVec(bodyRotation));
        if (leftArmRotation != null) PacketUtils.addMetadata(metadata, 18, EntityDataSerializers.ROTATIONS, toVec(leftArmRotation));
        if (rightArmRotation != null) PacketUtils.addMetadata(metadata, 19, EntityDataSerializers.ROTATIONS, toVec(rightArmRotation));
        if (leftLegRotation != null) PacketUtils.addMetadata(metadata, 20, EntityDataSerializers.ROTATIONS, toVec(leftLegRotation));
        if (rightLegRotation != null) PacketUtils.addMetadata(metadata, 21, EntityDataSerializers.ROTATIONS, toVec(rightLegRotation));

        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
    }

    public void updateBody(ServerPlayer player) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();

        if (headRotation != null) PacketUtils.addMetadata(metadata, 16, EntityDataSerializers.ROTATIONS, toVec(headRotation));
        if (bodyRotation != null) PacketUtils.addMetadata(metadata, 17, EntityDataSerializers.ROTATIONS, toVec(bodyRotation));
        if (leftArmRotation != null) PacketUtils.addMetadata(metadata, 18, EntityDataSerializers.ROTATIONS, toVec(leftArmRotation));
        if (rightArmRotation != null) PacketUtils.addMetadata(metadata, 19, EntityDataSerializers.ROTATIONS, toVec(rightArmRotation));
        if (leftLegRotation != null) PacketUtils.addMetadata(metadata, 20, EntityDataSerializers.ROTATIONS, toVec(leftLegRotation));
        if (rightLegRotation != null) PacketUtils.addMetadata(metadata, 21, EntityDataSerializers.ROTATIONS, toVec(rightLegRotation));

        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
    }

    public PacketArmorStand updateHeadRotation(ServerPlayer player) {
        if (headRotation == null) return this;
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.addMetadata(metadata, 16, EntityDataSerializers.ROTATIONS, toVec(headRotation));
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketArmorStand updateBodyRotation(ServerPlayer player) {
        if (bodyRotation == null) return this;
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.addMetadata(metadata, 17, EntityDataSerializers.ROTATIONS, toVec(bodyRotation));
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketArmorStand updateLeftArmRotation(ServerPlayer player) {
        if (leftArmRotation == null) return this;
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.addMetadata(metadata, 18, EntityDataSerializers.ROTATIONS, toVec(leftArmRotation));
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketArmorStand updateRightArmRotation(ServerPlayer player) {
        if (rightArmRotation == null) return this;
        return updateRightArmRotation(player, rightArmRotation.x(), rightArmRotation.y(), rightArmRotation.z());
    }

    public PacketArmorStand updateRightArmRotation(ServerPlayer player, double rotationX, double rotationY, double rotationZ) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.addMetadata(metadata, 19, EntityDataSerializers.ROTATIONS,
                new Rotations((float) rotationX, (float) rotationY, (float) rotationZ));
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketArmorStand updateLeftLegRotation(ServerPlayer player) {
        if (leftLegRotation == null) return this;
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.addMetadata(metadata, 20, EntityDataSerializers.ROTATIONS, toVec(leftLegRotation));
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketArmorStand updateRightLegRotation(ServerPlayer player) {
        if (rightLegRotation == null) return this;
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.addMetadata(metadata, 21, EntityDataSerializers.ROTATIONS, toVec(rightLegRotation));
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketArmorStand updateArmorStandFlags(ServerPlayer player, boolean small, boolean arms, boolean baseplate, boolean marker) {
        byte flags = 0;
        if (small) flags += (byte) 0x01;
        if (arms) flags += (byte) 0x04;
        if (!baseplate) flags += (byte) 0x08;
        if (marker) flags += (byte) 0x10;

        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.addMetadata(metadata, 15, EntityDataSerializers.BYTE, flags);
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketArmorStand updateSmall(ServerPlayer player, boolean small) {
        return updateArmorStandFlags(player, small, arms, baseplate, marker);
    }

    public PacketArmorStand updateArms(ServerPlayer player, boolean arms) {
        return updateArmorStandFlags(player, small, arms, baseplate, marker);
    }

    public PacketArmorStand updateBaseplate(ServerPlayer player, boolean baseplate) {
        return updateArmorStandFlags(player, small, arms, baseplate, marker);
    }

    public PacketArmorStand updateMarker(ServerPlayer player, boolean marker) {
        return updateArmorStandFlags(player, small, arms, baseplate, marker);
    }

    public PacketArmorStand setSmall(boolean small) {
        this.small = small;
        return this;
    }

    public PacketArmorStand setArms(boolean arms) {
        this.arms = arms;
        return this;
    }

    public PacketArmorStand setBaseplate(boolean baseplate) {
        this.baseplate = baseplate;
        return this;
    }

    public PacketArmorStand setHeadRotation(Rotations headRotation) {
        this.headRotation = headRotation;
        return this;
    }

    public PacketArmorStand setBodyRotation(Rotations bodyRotation) {
        this.bodyRotation = bodyRotation;
        return this;
    }

    public PacketArmorStand setLeftArmRotation(Rotations leftArmRotation) {
        this.leftArmRotation = leftArmRotation;
        return this;
    }

    public PacketArmorStand setLeftLegRotation(Rotations leftLegRotation) {
        this.leftLegRotation = leftLegRotation;
        return this;
    }

    public PacketArmorStand setRightArmRotation(Rotations rightArmRotation) {
        this.rightArmRotation = rightArmRotation;
        return this;
    }

    public PacketArmorStand setRightLegRotation(Rotations rightLegRotation) {
        this.rightLegRotation = rightLegRotation;
        return this;
    }

    private static Rotations toVec(Rotations angle) {
        return angle;
    }
}
