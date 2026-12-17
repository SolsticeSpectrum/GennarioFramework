package cz.gennario.gennarioframework.fabric;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

import java.util.Optional;
import java.util.regex.Pattern;

// converts between legacy § strings, used by the configs, and components
public final class TextFormat {

    private static final Pattern HEX = Pattern.compile("[{<]#([A-Fa-f0-9]{6})[}>]");

    private TextFormat() {
    }

    // turns & codes and <#rrggbb> into § codes
    public static String legacy(String text) {
        String s = HEX.matcher(text).replaceAll("§#$1");
        return s.replaceAll("&(?=[0-9a-fk-orA-FK-OR#x])", "§");
    }

    public static MutableComponent component(String text) {
        String s = legacy(text);
        MutableComponent result = Component.empty();
        Style style = Style.EMPTY;
        StringBuilder part = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c != '§' || i + 1 >= s.length()) {
                part.append(c);
                continue;
            }
            append(result, part, style);
            char code = Character.toLowerCase(s.charAt(++i));
            if (code == '#' && i + 6 < s.length()) {
                style = color(Integer.parseInt(s.substring(i + 1, i + 7), 16));
                i += 6;
            } else if (code == 'x' && i + 12 < s.length()) {
                // bukkit style §x§r§r§g§g§b§b
                String hex = s.substring(i + 1, i + 13).replace("§", "");
                style = color(Integer.parseInt(hex, 16));
                i += 12;
            } else {
                ChatFormatting format = ChatFormatting.getByCode(code);
                if (format != null) {
                    style = "0123456789abcdefr".indexOf(code) >= 0
                            ? Style.EMPTY.applyFormat(format)
                            : style.applyFormat(format);
                }
            }
        }
        append(result, part, style);
        return result;
    }

    private static Style color(int rgb) {
        return Style.EMPTY.withColor(TextColor.fromRgb(rgb));
    }

    private static void append(MutableComponent to, StringBuilder part, Style style) {
        if (part.isEmpty()) return;
        to.append(Component.literal(part.toString()).setStyle(style));
        part.setLength(0);
    }

    public static String toLegacy(Component component) {
        StringBuilder out = new StringBuilder();
        component.visit((style, text) -> {
            if (style.getColor() != null) {
                out.append("§#").append(String.format("%06x", style.getColor().getValue()));
            }
            if (style.isBold()) out.append("§l");
            if (style.isItalic()) out.append("§o");
            if (style.isUnderlined()) out.append("§n");
            if (style.isStrikethrough()) out.append("§m");
            out.append(text);
            return Optional.empty();
        }, Style.EMPTY);
        return out.toString();
    }

}
