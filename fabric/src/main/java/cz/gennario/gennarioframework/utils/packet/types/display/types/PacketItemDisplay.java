package cz.gennario.gennarioframework.utils.packet.types.display.types;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import cz.gennario.gennarioframework.utils.packet.PacketUtils;
import cz.gennario.gennarioframework.utils.packet.types.display.PacketDisplay;
import lombok.Getter;
import lombok.Setter;
import cz.gennario.gennarioframework.platform.Pos;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.List;

@Setter
@Getter
public class PacketItemDisplay extends PacketDisplay {

    protected ItemStack saveItemStack;

    private ItemStack itemStack;
    private ItemDisplayContext itemDisplayTransform;

    public PacketItemDisplay() {
        super();
    }

    @Override
    public void teleport(ServerPlayer player, Pos location) {
        super.teleport(player, location);
    }

    @Override
    public void teleportWithoutOverwrite(ServerPlayer player, Pos location) {
        super.teleportWithoutOverwrite(player, location);
    }

    public void spawn(ServerPlayer player) {
        List<SynchedEntityData.DataValue<?>> metadata = getDisplay(player, EntityTypes.ITEM_DISPLAY);
        update(player, metadata);
    }

    public void update(ServerPlayer player) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        update(player, metadata);
    }

    private void update(ServerPlayer player, List<SynchedEntityData.DataValue<?>> metadata) {
        if (itemStack != null) PacketUtils.addMetadata(metadata, 23+versionOverwrite(player), EntityDataSerializers.ITEM_STACK,
                itemStack);
        if (itemDisplayTransform != null) PacketUtils.addMetadata(metadata, 24+versionOverwrite(player), EntityDataSerializers.BYTE,
                getPacketItemDisplayTransform(itemDisplayTransform));

        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
    }

    private byte getPacketItemDisplayTransform(ItemDisplayContext t) {
        return switch (t) {
            case THIRD_PERSON_LEFT_HAND -> 1;
            case THIRD_PERSON_RIGHT_HAND -> 2;
            case FIRST_PERSON_LEFT_HAND -> 3;
            case FIRST_PERSON_RIGHT_HAND -> 4;
            case HEAD -> 5;
            case GUI -> 6;
            case GROUND -> 7;
            case FIXED -> 8;
            default -> 0;
        };
    }

    public void hideDisplay(ServerPlayer player) {
        this.saveItemStack = itemStack;
        updateItemStack(player, ItemStack.EMPTY);
    }

    public void showDisplay(ServerPlayer player) {
        updateItemStack(player, saveItemStack);
    }

    public PacketItemDisplay updateItemStack(ServerPlayer player) {
        return updateItemStack(player, itemStack);
    }

    public PacketItemDisplay updateItemStack(ServerPlayer player, ItemStack itemStack) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        if (itemStack != null) PacketUtils.addMetadata(metadata, 23+versionOverwrite(player), EntityDataSerializers.ITEM_STACK,
                itemStack);
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketItemDisplay updateItemDisplayTransform(ServerPlayer player) {
        return updateItemDisplayTransform(player, itemDisplayTransform);
    }

    public PacketItemDisplay updateItemDisplayTransform(ServerPlayer player, ItemDisplayContext itemDisplayTransform) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        if (itemDisplayTransform != null) PacketUtils.addMetadata(metadata, 24+versionOverwrite(player), EntityDataSerializers.BYTE,
                getPacketItemDisplayTransform(itemDisplayTransform));
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketItemDisplay setItemStack(ItemStack itemStack) {
        this.itemStack = itemStack;
        return this;
    }

    public PacketItemDisplay setItemDisplayTransform(ItemDisplayContext itemDisplayTransform) {
        this.itemDisplayTransform = itemDisplayTransform;
        return this;
    }

    public int versionOverwrite() {
        return PacketUtils.getDisplayMetadataOffset();
    }
}
