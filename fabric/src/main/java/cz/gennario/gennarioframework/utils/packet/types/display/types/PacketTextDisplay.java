package cz.gennario.gennarioframework.utils.packet.types.display.types;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import cz.gennario.gennarioframework.utils.packet.PacketUtils;
import cz.gennario.gennarioframework.utils.packet.types.display.PacketDisplay;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.network.chat.Component;
import cz.gennario.gennarioframework.platform.fabric.TextFormat;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Display;

import java.awt.*;
import java.util.Arrays;
import java.util.List;

@Setter
@Getter
public class PacketTextDisplay extends PacketDisplay {

    protected String saveText;
    protected int saveBackgroundColor;

    private String text;
    private int lineWidth, backgroundColor;
    private byte textOpacity;
    private boolean shadow, seeThrough, defaultBackgroundColor;
    private Display.TextDisplay.Align textAlignment;

    public PacketTextDisplay() {
        super();
    }

    public void spawn(ServerPlayer player) {
        List<SynchedEntityData.DataValue<?>> metadata = getDisplay(player, EntityTypes.TEXT_DISPLAY);
        update(player, metadata);
    }

    private byte getPacketTextAlignment() {
        if (textAlignment == Display.TextDisplay.Align.LEFT) return (byte) 0x08;  // bit 3
        if (textAlignment == Display.TextDisplay.Align.RIGHT) return (byte) 0x10; // bit 4
        return 0x00; // CENTER = no alignment bits set
    }

    private byte buildFlagsByte() {
        byte flags = 0;
        if (shadow) flags |= 0x01;
        if (seeThrough) flags |= 0x02;
        if (defaultBackgroundColor) flags |= 0x04;
        if (textAlignment != null) flags |= getPacketTextAlignment();
        return flags;
    }

    public void update(ServerPlayer player) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        update(player, metadata);
    }

    private void update(ServerPlayer player, List<SynchedEntityData.DataValue<?>> metadata) {
        int o = versionOverwrite(player);

        if (text != null) {
            try {
                Component component = TextFormat.component(text);
                PacketUtils.addMetadata(metadata, 23+o, EntityDataSerializers.COMPONENT, component);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (lineWidth != 0) PacketUtils.addMetadata(metadata, 24+o, EntityDataSerializers.INT, lineWidth);
        PacketUtils.addMetadata(metadata, 25+o, EntityDataSerializers.INT, backgroundColor);
        if (textOpacity != 0) PacketUtils.addMetadata(metadata, 26+o, EntityDataSerializers.BYTE, textOpacity);

        PacketUtils.addMetadata(metadata, 27+o, EntityDataSerializers.BYTE, buildFlagsByte());

        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
    }

    public void hideDisplay(ServerPlayer player) {
        this.saveText = text;
        this.saveBackgroundColor = backgroundColor;
        updateText(player, "");
        updateBackgroundColor(player, 0);
    }

    public void showDisplay(ServerPlayer player) {
        updateText(player, saveText);
        updateBackgroundColor(player, saveBackgroundColor);
    }

    public PacketTextDisplay updateText(ServerPlayer player) {
        return updateText(player, text);
    }

    public PacketTextDisplay updateTextList(ServerPlayer player, List<String> textList) {
        return updateText(player, String.join("\n", textList));
    }

    public PacketTextDisplay updateText(ServerPlayer player, String... lines) {
        return updateTextList(player, Arrays.asList(lines));
    }

    public PacketTextDisplay updateText(ServerPlayer player, String text) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        if (text != null) {
            try {
                Component component = TextFormat.component(text);
                PacketUtils.addMetadata(metadata, 23+versionOverwrite(player), EntityDataSerializers.COMPONENT, component);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketTextDisplay updateLineWidth(ServerPlayer player) {
        return updateLineWidth(player, lineWidth);
    }

    public PacketTextDisplay updateLineWidth(ServerPlayer player, int lineWidth) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        if (lineWidth != 0) PacketUtils.addMetadata(metadata, 24+versionOverwrite(player), EntityDataSerializers.INT, lineWidth);
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketTextDisplay updateBackgroundColor(ServerPlayer player) {
        return updateBackgroundColor(player, backgroundColor);
    }

    public PacketTextDisplay updateBackgroundColor(ServerPlayer player, Color color) {
        return updateBackgroundColor(player, color.getRGB());
    }

    public PacketTextDisplay updateBackgroundColor(ServerPlayer player, int backgroundColor) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        if (backgroundColor != 0) PacketUtils.addMetadata(metadata, 25+versionOverwrite(player), EntityDataSerializers.INT, backgroundColor);
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketTextDisplay updateTextOpacity(ServerPlayer player) {
        return updateTextOpacity(player, textOpacity);
    }

    public PacketTextDisplay updateTextOpacity(ServerPlayer player, byte textOpacity) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        if (textOpacity != 0) PacketUtils.addMetadata(metadata, 26+versionOverwrite(player), EntityDataSerializers.BYTE, textOpacity);
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketTextDisplay updateTextDisplayFlags(ServerPlayer player) {
        return updateTextDisplayFlags(player, shadow, seeThrough, defaultBackgroundColor, textAlignment);
    }

    public PacketTextDisplay updateTextDisplayFlags(ServerPlayer player, boolean shadow, boolean seeThrough, boolean defaultBackgroundColor, Display.TextDisplay.Align textAlignment) {
        this.shadow = shadow;
        this.seeThrough = seeThrough;
        this.defaultBackgroundColor = defaultBackgroundColor;
        this.textAlignment = textAlignment;

        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.addMetadata(metadata, 27+versionOverwrite(player), EntityDataSerializers.BYTE, buildFlagsByte());
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketTextDisplay updateShadow(ServerPlayer player) {
        return updateShadow(player, shadow);
    }

    public PacketTextDisplay updateShadow(ServerPlayer player, boolean shadow) {
        this.shadow = shadow;
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.addMetadata(metadata, 27+versionOverwrite(player), EntityDataSerializers.BYTE, buildFlagsByte());
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketTextDisplay updateSeeThrough(ServerPlayer player) {
        return updateSeeThrough(player, seeThrough);
    }

    public PacketTextDisplay updateSeeThrough(ServerPlayer player, boolean seeThrough) {
        this.seeThrough = seeThrough;
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.addMetadata(metadata, 27+versionOverwrite(player), EntityDataSerializers.BYTE, buildFlagsByte());
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketTextDisplay updateDefaultBackgroundColor(ServerPlayer player) {
        return updateDefaultBackgroundColor(player, defaultBackgroundColor);
    }

    public PacketTextDisplay updateDefaultBackgroundColor(ServerPlayer player, boolean defaultBackgroundColor) {
        this.defaultBackgroundColor = defaultBackgroundColor;
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.addMetadata(metadata, 27+versionOverwrite(player), EntityDataSerializers.BYTE, buildFlagsByte());
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketTextDisplay updateTextAlignment(ServerPlayer player) {
        return updateTextAlignment(player, textAlignment);
    }

    public PacketTextDisplay updateTextAlignment(ServerPlayer player, Display.TextDisplay.Align textAlignment) {
        this.textAlignment = textAlignment;
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.addMetadata(metadata, 27+versionOverwrite(player), EntityDataSerializers.BYTE, buildFlagsByte());
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketTextDisplay setText(String... lines) {
        return setTextList(Arrays.asList(lines));
    }

    public PacketTextDisplay setTextList(List<String> lines) {
        return setText(String.join("\n", lines));
    }

    public PacketTextDisplay setText(String text) {
        this.text = text;
        return this;
    }

    public PacketTextDisplay setLineWidth(int lineWidth) {
        this.lineWidth = lineWidth;
        return this;
    }

    public PacketTextDisplay setBackgroundColor(int backgroundColor) {
        this.backgroundColor = backgroundColor;
        return this;
    }

    public PacketTextDisplay setBackgroundColor(Color color) {
        this.backgroundColor = color.getRGB();
        return this;
    }

    public PacketTextDisplay setBackgroundColor(int red, int green, int blue) {
        return setBackgroundColor(new Color(red, green, blue));
    }

    public PacketTextDisplay setTextOpacity(byte textOpacity) {
        this.textOpacity = textOpacity;
        return this;
    }

    public PacketTextDisplay setShadow(boolean shadow) {
        this.shadow = shadow;
        return this;
    }

    public PacketTextDisplay setSeeThrough(boolean seeThrough) {
        this.seeThrough = seeThrough;
        return this;
    }

    public PacketTextDisplay setDefaultBackgroundColor(boolean defaultBackgroundColor) {
        this.defaultBackgroundColor = defaultBackgroundColor;
        return this;
    }

    public PacketTextDisplay setTextAlignment(Display.TextDisplay.Align textAlignment) {
        this.textAlignment = textAlignment;
        return this;
    }

    public String getTextJson() {
        return text;
    }

    public String getText() {
        return text;
    }

    public List<String> getTextList() {
        if (text == null) return List.of();
        return Arrays.asList(text.split("\n"));
    }

    public int versionOverwrite() {
        return PacketUtils.getDisplayMetadataOffset();
    }
}
