package cz.gennario.gennarioframework.platform.fabric;

import cz.gennario.gennarioframework.platform.Pos;
import cz.gennario.gennarioframework.platform.TextDisplayEntity;
import cz.gennario.gennarioframework.platform.Viewer;
import eu.pb4.polymer.virtualentity.api.elements.TextDisplayElement;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Display;
import org.joml.Vector3f;

import java.util.List;

public class FabricTextDisplay extends FabricEntity<TextDisplayElement> implements TextDisplayEntity {

    private String text = "";
    private float scale = 1;
    private boolean defaultBackground;

    public FabricTextDisplay(MinecraftServer server, Pos pos) {
        super(server, pos);
    }

    @Override
    protected TextDisplayElement createElement() {
        TextDisplayElement element = new TextDisplayElement(TextFormat.component(text));
        element.setScale(new Vector3f(scale));
        element.setDefaultBackground(defaultBackground);
        element.setBackground(0); // what the paper side sends
        element.setBillboardMode(Display.BillboardConstraints.FIXED);
        return element;
    }

    @Override
    public void text(String text) {
        this.text = text;
    }

    @Override
    public void updateText(Viewer viewer, List<String> lines) {
        updateElement(viewer, element -> element.setText(TextFormat.component(String.join("\n", lines))));
    }

    @Override
    public void scale(float scale) {
        this.scale = scale;
    }

    @Override
    public void defaultBackground() {
        this.defaultBackground = true;
    }

    @Override
    public void fixedBillboard() {
    }

}
