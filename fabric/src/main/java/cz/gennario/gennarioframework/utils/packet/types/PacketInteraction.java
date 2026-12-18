package cz.gennario.gennarioframework.utils.packet.types;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import cz.gennario.gennarioframework.utils.packet.PacketUtils;
import cz.gennario.gennarioframework.utils.packet.entity.PacketEntity;
import lombok.Getter;
import lombok.Setter;
import cz.gennario.gennarioframework.platform.Pos;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

@Setter
@Getter
public class PacketInteraction extends PacketEntity {

    private float width;
    private float height;
    private boolean responsive;

    public PacketInteraction() {
        super();

        this.width = 1.0f;
        this.height = 1.0f;
        this.responsive = false;

        setShowName(false);
    }

    public PacketInteraction(Pos location) {
        this();
        setLocation(location);
    }

    public PacketInteraction(Pos location, float width, float height) {
        this();
        setLocation(location);
        this.width = width;
        this.height = height;
    }

    public void spawn(ServerPlayer player) {
        sendSpawn(player, EntityTypes.INTERACTION);
        updateInteraction(player);
    }

    public void updateInteraction(ServerPlayer player) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        super.updateEntity(player, metadata);

        PacketUtils.addMetadata(metadata, 8, EntityDataSerializers.FLOAT, width);
        PacketUtils.addMetadata(metadata, 9, EntityDataSerializers.FLOAT, height);
        PacketUtils.addMetadata(metadata, 10, EntityDataSerializers.BOOLEAN, responsive);

        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
    }

    public PacketInteraction updateWidth(ServerPlayer player) {
        return updateWidth(player, width);
    }

    public PacketInteraction updateWidth(ServerPlayer player, float width) {
        this.width = width;
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.addMetadata(metadata, 8, EntityDataSerializers.FLOAT, width);
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketInteraction updateHeight(ServerPlayer player) {
        return updateHeight(player, height);
    }

    public PacketInteraction updateHeight(ServerPlayer player, float height) {
        this.height = height;
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.addMetadata(metadata, 9, EntityDataSerializers.FLOAT, height);
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketInteraction updateResponsive(ServerPlayer player) {
        return updateResponsive(player, responsive);
    }

    public PacketInteraction updateResponsive(ServerPlayer player, boolean responsive) {
        this.responsive = responsive;
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.addMetadata(metadata, 10, EntityDataSerializers.BOOLEAN, responsive);
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketInteraction updateSize(ServerPlayer player, float width, float height) {
        this.width = width;
        this.height = height;
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.addMetadata(metadata, 8, EntityDataSerializers.FLOAT, width);
        PacketUtils.addMetadata(metadata, 9, EntityDataSerializers.FLOAT, height);
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketInteraction setWidth(float width) {
        this.width = width;
        return this;
    }

    public PacketInteraction setHeight(float height) {
        this.height = height;
        return this;
    }

    public PacketInteraction setResponsive(boolean responsive) {
        this.responsive = responsive;
        return this;
    }

    public PacketInteraction setSize(float width, float height) {
        this.width = width;
        this.height = height;
        return this;
    }
}
