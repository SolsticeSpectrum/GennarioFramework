package cz.gennario.gennarioframework.platform.paper;

import cz.gennario.gennarioframework.platform.ArmorStandEntity;
import cz.gennario.gennarioframework.platform.Item;
import cz.gennario.gennarioframework.platform.Pos;
import cz.gennario.gennarioframework.platform.Viewer;
import cz.gennario.gennarioframework.utils.packet.equipment.PacketEquipmentEntry;
import cz.gennario.gennarioframework.utils.packet.equipment.PacketEquipmentSlot;
import cz.gennario.gennarioframework.utils.packet.types.PacketArmorStand;
import org.bukkit.util.EulerAngle;

public class PaperArmorStand implements ArmorStandEntity {

    private final PacketArmorStand stand = new PacketArmorStand();
    private Pos pos;

    public PaperArmorStand(Pos pos) {
        stand.setArms(true);
        stand.setBaseplate(false);
        stand.setGravity(false);
        stand.setInvisible(true);
        pos(pos);
    }

    @Override
    public void spawn(Viewer viewer) {
        stand.spawn(PaperViewer.of(viewer));
    }

    @Override
    public void remove(Viewer viewer) {
        stand.delete(PaperViewer.of(viewer));
    }

    @Override
    public Pos pos() {
        return pos;
    }

    @Override
    public void pos(Pos pos) {
        this.pos = pos;
        stand.setLocation(PaperPlatform.location(pos));
    }

    @Override
    public void move(Viewer viewer, Pos pos) {
        stand.teleport(PaperViewer.of(viewer), PaperPlatform.location(pos));
    }

    @Override
    public void handItem(Item item) {
        stand.getEquipment().add(new PacketEquipmentEntry(PacketEquipmentSlot.MAINHAND, PaperItem.of(item)));
    }

    @Override
    public void rightArm(double x, double y, double z) {
        stand.setRightArmRotation(new EulerAngle(x, y, z));
    }

    @Override
    public double rightArmZ() {
        return stand.getRightArmRotation().getZ();
    }

    @Override
    public void updateRightArm(Viewer viewer) {
        stand.updateRightArmRotation(PaperViewer.of(viewer));
    }

    @Override
    public void updateRightArm(Viewer viewer, double x, double y, double z) {
        stand.updateRightArmRotation(PaperViewer.of(viewer), x, y, z);
    }

}
