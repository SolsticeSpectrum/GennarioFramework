package cz.gennario.gennarioframework.utils;

import cz.gennario.gennarioframework.utils.centermessage.CenterMessage;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

// the part of Utils.colorize that runs after placeholders, shared by both platforms
public final class TextFormats {

    // paper's legacySection() keeps hex as §x§r§r§g§g§b§b, plain adventure rounds it to the 16 colours
    private static final LegacyComponentSerializer SECTION = LegacyComponentSerializer.builder()
            .hexColors().useUnusualXRepeatedCharacterHexFormat().build();

    private TextFormats() {
    }

    public static String apply(String s, ColorFormat format) {
        s = s.replace("&", "§");
        try {
            if (!s.isEmpty()) {
                switch (format) {
                    case GENNARIO_FORMAT -> s = ColorAPI.formatHexColor(s);
                    case LEGACY -> s = s.replace("&", "§");
                    // minimessage refuses § codes, such text stays as it is
                    case MINIMESSAGE -> s = SECTION.serialize(MiniMessage.miniMessage().deserialize(s));
                }
            }
        } catch (Exception ignored) {
        }
        if (s.startsWith("<center>")) {
            s = CenterMessage.getCenteredMessage(s.replaceFirst("<center>", ""));
        }
        return s;
    }

}
