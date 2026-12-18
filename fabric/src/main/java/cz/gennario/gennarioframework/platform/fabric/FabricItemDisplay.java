package cz.gennario.gennarioframework.platform.fabric;

import cz.gennario.gennarioframework.platform.Item;
import cz.gennario.gennarioframework.platform.ItemDisplayEntity;
import cz.gennario.gennarioframework.platform.Pos;
import cz.gennario.gennarioframework.platform.Viewer;
import eu.pb4.polymer.virtualentity.api.elements.ItemDisplayElement;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Display;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class FabricItemDisplay extends FabricEntity<ItemDisplayElement> implements ItemDisplayEntity {

    private ItemStack item = ItemStack.EMPTY;
    private Transform transform = Transform.FIXED;
    private final Vector3f scale = new Vector3f(1);

    public FabricItemDisplay(MinecraftServer server, Pos pos) {
        super(server, pos);
    }

    @Override
    protected ItemDisplayElement createElement() {
        ItemDisplayElement element = new ItemDisplayElement(item.copy());
        element.setItemDisplayContext(switch (transform) {
            case HEAD -> ItemDisplayContext.HEAD;
            case FIXED -> ItemDisplayContext.FIXED;
            case GUI -> ItemDisplayContext.GUI;
        });
        element.setScale(new Vector3f(scale));
        element.setBillboardMode(Display.BillboardConstraints.FIXED);
        return element;
    }

    @Override
    public void item(Item item) {
        this.item = FabricItem.of(item);
    }

    @Override
    public void updateItem(Viewer viewer, Item item) {
        updateElement(viewer, element -> element.setItem(FabricItem.of(item).copy()));
    }

    @Override
    public void transform(Transform transform) {
        this.transform = transform;
    }

    @Override
    public void scale(float x, float y, float z) {
        scale.set(x, y, z);
    }

    @Override
    public float scaleX() {
        return scale.x;
    }

    @Override
    public void updateScale(Viewer viewer, float value) {
        updateElement(viewer, element -> element.setScale(new Vector3f(value)));
    }

    @Override
    public void fixedBillboard() {
    }

    @Override
    public void updateLeftRotation(Viewer viewer, float radians) {
        updateElement(viewer, element -> element.setLeftRotation(new Quaternionf().rotateZ(radians)));
    }

    @Override
    public void updateRightRotation(Viewer viewer, float radians) {
        updateElement(viewer, element -> element.setRightRotation(new Quaternionf().rotateZ(radians)));
    }

}
