package cz.gennario.gennarioframework.utils.packet.types.display.types;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import cz.gennario.gennarioframework.utils.packet.PacketUtils;
import cz.gennario.gennarioframework.utils.packet.types.display.PacketDisplay;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

@Setter
@Getter
public class PacketBlockDisplay extends PacketDisplay {

    protected BlockState saveBlockData;

    private BlockState blockData;
    private Block blockMaterial;

    public PacketBlockDisplay() {
        super();
    }

    public void spawn(ServerPlayer player) {
        List<SynchedEntityData.DataValue<?>> metadata = getDisplay(player, EntityTypes.BLOCK_DISPLAY);
        update(player, metadata);
    }

    public void update(ServerPlayer player) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        update(player, metadata);
    }

    private void update(ServerPlayer player, List<SynchedEntityData.DataValue<?>> metadata) {
        BlockState bd = blockData != null ? blockData : (blockMaterial != null ? blockMaterial.defaultBlockState() : null);
        if (bd != null) PacketUtils.addMetadata(metadata, 23+versionOverwrite(player), EntityDataSerializers.BLOCK_STATE,
                bd);

        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
    }

    public void hideDisplay(ServerPlayer player) {
        this.saveBlockData = blockData;
        updateBlockMaterial(player, Blocks.AIR);
    }

    public void showDisplay(ServerPlayer player) {
        updateBlockData(player, saveBlockData);
    }

    public PacketBlockDisplay updateBlockData(ServerPlayer player) {
        return updateBlockData(player, blockData);
    }

    public PacketBlockDisplay updateBlockData(ServerPlayer player, BlockState blockData) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        if (blockData != null) PacketUtils.addMetadata(metadata, 23+versionOverwrite(player), EntityDataSerializers.BLOCK_STATE,
                blockData);
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketBlockDisplay updateBlockMaterial(ServerPlayer player) {
        return updateBlockData(player, blockMaterial.defaultBlockState());
    }

    public PacketBlockDisplay updateBlockMaterial(ServerPlayer player, Block material) {
        return updateBlockData(player, material.defaultBlockState());
    }

    public PacketBlockDisplay setBlockData(BlockState blockData) {
        this.blockData = blockData;
        return this;
    }

    public PacketBlockDisplay setBlockMaterial(Block blockMaterial) {
        this.blockMaterial = blockMaterial;
        this.blockData = blockMaterial.defaultBlockState();
        return this;
    }

    public int versionOverwrite() {
        return PacketUtils.getDisplayMetadataOffset();
    }
}
