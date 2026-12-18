package cz.gennario.gennarioframework.platform.fabric;

import com.mojang.datafixers.util.Pair;
import cz.gennario.gennarioframework.platform.ArmorStandEntity;
import cz.gennario.gennarioframework.platform.Item;
import cz.gennario.gennarioframework.platform.Pos;
import cz.gennario.gennarioframework.platform.Viewer;
import eu.pb4.polymer.virtualentity.api.elements.SimpleEntityElement;
import net.minecraft.core.Rotations;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class FabricArmorStand extends FabricEntity<SimpleEntityElement> implements ArmorStandEntity {

    private ItemStack handItem = ItemStack.EMPTY;
    private double x, y, z;

    public FabricArmorStand(MinecraftServer server, Pos pos) {
        super(server, pos);
    }

    @Override
    protected SimpleEntityElement createElement() {
        SimpleEntityElement element = new SimpleEntityElement(EntityTypes.ARMOR_STAND);
        element.setInvisible(true);
        element.setNoGravity(true);
        element.setSilent(true);
        element.getSyncedData().set(ArmorStand.DATA_CLIENT_FLAGS,
                (byte) (ArmorStand.CLIENT_FLAG_SHOW_ARMS | ArmorStand.CLIENT_FLAG_NO_BASEPLATE));
        element.getSyncedData().set(ArmorStand.DATA_RIGHT_ARM_POSE, pose(x, y, z));
        return element;
    }

    private static Rotations pose(double x, double y, double z) {
        return new Rotations((float) Math.toDegrees(x), (float) Math.toDegrees(y), (float) Math.toDegrees(z));
    }

    @Override
    protected void onSpawn(ServerPlayer player, SimpleEntityElement element) {
        player.connection.send(new ClientboundSetEquipmentPacket(element.getEntityId(),
                List.of(Pair.of(EquipmentSlot.MAINHAND, handItem.copy()))));
    }

    @Override
    public void handItem(Item item) {
        this.handItem = FabricItem.of(item);
    }

    @Override
    public void rightArm(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public double rightArmZ() {
        return z;
    }

    @Override
    public void updateRightArm(Viewer viewer) {
        updateRightArm(viewer, x, y, z);
    }

    @Override
    public void updateRightArm(Viewer viewer, double x, double y, double z) {
        updateElement(viewer, element -> element.getSyncedData().set(ArmorStand.DATA_RIGHT_ARM_POSE, pose(x, y, z)));
    }

}
