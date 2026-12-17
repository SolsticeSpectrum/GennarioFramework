package cz.gennario.gennarioframework.platform.paper;

import cz.gennario.gennarioframework.platform.Pos;
import cz.gennario.gennarioframework.platform.TextDisplayEntity;
import cz.gennario.gennarioframework.platform.Viewer;
import cz.gennario.gennarioframework.utils.packet.types.display.types.PacketTextDisplay;
import org.bukkit.entity.Display;

import java.util.List;

public class PaperTextDisplay implements TextDisplayEntity {

    private final PacketTextDisplay display = new PacketTextDisplay();
    private Pos pos;

    public PaperTextDisplay(Pos pos) {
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
    public void text(String text) {
        display.setText(text);
    }

    @Override
    public void updateText(Viewer viewer, List<String> lines) {
        display.updateText(PaperViewer.of(viewer), lines.toArray(new String[0]));
    }

    @Override
    public void scale(float scale) {
        display.setScale(scale);
    }

    @Override
    public void defaultBackground() {
        display.setDefaultBackgroundColor(true);
    }

    @Override
    public void fixedBillboard() {
        display.setBillboard(Display.Billboard.FIXED);
    }

}
