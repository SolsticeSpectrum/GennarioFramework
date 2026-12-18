package cz.gennario.gennarioframework.platform.paper;

import cz.gennario.gennarioframework.platform.Item;
import cz.gennario.gennarioframework.platform.ItemDisplayEntity;
import cz.gennario.gennarioframework.platform.Pos;
import cz.gennario.gennarioframework.platform.Viewer;
import cz.gennario.gennarioframework.utils.packet.types.display.types.PacketItemDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class PaperItemDisplay implements ItemDisplayEntity {

    private final PacketItemDisplay display = new PacketItemDisplay();
    private Pos pos;

    public PaperItemDisplay(Pos pos) {
        pos(pos);
    }

    @Override
    public void spawn(Viewer viewer) {
        display.spawn(PaperViewer.of(viewer));
    }

    @Override
    public void remove(Viewer viewer) {
        display.delete(PaperViewer.of(viewer));
    }

    @Override
    public Pos pos() {
        return pos;
    }

    @Override
    public void pos(Pos pos) {
        this.pos = pos;
        display.setLocation(PaperPlatform.location(pos));
    }

    @Override
    public void move(Viewer viewer, Pos pos) {
        display.teleportWithoutOverwrite(PaperViewer.of(viewer), PaperPlatform.location(pos));
    }

    @Override
    public void item(Item item) {
        display.setItemStack(PaperItem.of(item));
    }

    @Override
    public void updateItem(Viewer viewer, Item item) {
        display.updateItemStack(PaperViewer.of(viewer), PaperItem.of(item));
    }

    @Override
    public void transform(Transform transform) {
        display.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.valueOf(transform.name()));
    }

    @Override
    public void scale(float x, float y, float z) {
        display.setScale(new Vector3f(x, y, z));
    }

    @Override
    public float scaleX() {
        return display.getScale().x;
    }

    @Override
    public void updateScale(Viewer viewer, float scale) {
        display.updateScale(PaperViewer.of(viewer), scale);
    }

    @Override
    public void fixedBillboard() {
        display.setBillboard(Display.Billboard.FIXED);
    }

    @Override
    public void updateLeftRotation(Viewer viewer, float radians) {
        display.updateRotationLeft(PaperViewer.of(viewer), new Quaternionf().rotateZ(radians));
    }

    @Override
    public void updateRightRotation(Viewer viewer, float radians) {
        display.updateRotationRight(PaperViewer.of(viewer), new Quaternionf().rotateZ(radians));
    }

}
