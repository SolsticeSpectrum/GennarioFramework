package cz.gennario.gennarioframework.utils.packet.types;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import cz.gennario.gennarioframework.utils.packet.PacketUtils;
import cz.gennario.gennarioframework.utils.packet.entity.PacketEntity;
import lombok.Getter;
import lombok.Setter;
import cz.gennario.gennarioframework.platform.Pos;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.List;

@Setter
@Getter
public class PacketDroppedItem extends PacketEntity {

    private ItemStack item;

    public PacketDroppedItem() {
        super();

        this.item = new ItemStack(Items.STONE);

        setGravity(true);
        setSilent(true);
    }

    public PacketDroppedItem(Pos location) {
        this();
        setLocation(location);
    }

    public PacketDroppedItem(Pos location, ItemStack item) {
        this();
        setLocation(location);
        this.item = item;
    }

    public PacketDroppedItem(Pos location, ItemStack item, Vec3 velocity) {
        this();
        setLocation(location);
        this.item = item;
        setVelocity(velocity);
    }

    public void spawn(ServerPlayer player) {
        sendSpawn(player, EntityTypes.ITEM);
        updateDroppedItem(player);

        if (getVelocity() != null) {
            updateVelocity(player);
        }
    }

    protected void updateDroppedItem(ServerPlayer player) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        super.updateEntity(player, metadata);

        if (item != null) {
            PacketUtils.addMetadata(metadata, 8, EntityDataSerializers.ITEM_STACK,
                    item);
        }

        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
    }

    public PacketDroppedItem updateItem(ServerPlayer player) {
        return updateItem(player, item);
    }

    public PacketDroppedItem updateItem(ServerPlayer player, ItemStack item) {
        this.item = item;
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();

        if (item != null) {
            PacketUtils.addMetadata(metadata, 8, EntityDataSerializers.ITEM_STACK,
                    item);
        }

        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public void spawnWithThrow(ServerPlayer player, Vec3 throwDirection) {
        setVelocity(throwDirection);
        spawn(player);
    }

    public void spawnWithRandomThrow(ServerPlayer player) {
        double randomX = (Math.random() - 0.5) * 0.4;
        double randomY = Math.random() * 0.2 + 0.1;
        double randomZ = (Math.random() - 0.5) * 0.4;
        spawnWithThrow(player, new Vec3(randomX, randomY, randomZ));
    }

    @Override
    public PacketDroppedItem updateVelocity(ServerPlayer player) {
        super.updateVelocity(player);
        return this;
    }

    @Override
    public PacketDroppedItem updateVelocity(ServerPlayer player, Vec3 vector) {
        super.updateVelocity(player, vector);
        return this;
    }

    public PacketDroppedItem setItem(ItemStack item) {
        this.item = item;
        return this;
    }

    public PacketDroppedItem setItemMaterial(Item material) {
        this.item = new ItemStack(material);
        return this;
    }

    public PacketDroppedItem setItemMaterial(Item material, int amount) {
        this.item = new ItemStack(material, amount);
        return this;
    }

    @Override
    public PacketDroppedItem setLocation(Pos location) {
        super.setLocation(location);
        return this;
    }

    @Override
    public PacketDroppedItem setVelocity(Vec3 velocity) {
        super.setVelocity(velocity);
        return this;
    }

    @Override
    public PacketDroppedItem setGravity(boolean gravity) {
        super.setGravity(gravity);
        return this;
    }

    @Override
    public PacketDroppedItem setGlowing(boolean glowing) {
        super.setGlowing(glowing);
        return this;
    }

    @Override
    public PacketDroppedItem setInvisible(boolean invisible) {
        super.setInvisible(invisible);
        return this;
    }

    @Override
    public PacketDroppedItem setName(String name) {
        super.setName(name);
        return this;
    }

    @Override
    public PacketDroppedItem setShowName(boolean showName) {
        super.setShowName(showName);
        return this;
    }
}
