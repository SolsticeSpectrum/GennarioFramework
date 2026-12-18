package cz.gennario.gennarioframework.platform.fabric;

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

    // same rule as paper with the framework's default minimessage format:
    // & becomes §, and <#rrggbb> only works in a line without any § code
    public static String colorize(String text) {
        String s = text.replace('&', '§');
        return s.contains("§") ? s : HEX.matcher(s).replaceAll("§#$1");
    }

    // takes colorized text, anything else stays as typed, like bukkit's legacy text
    public static MutableComponent component(String s) {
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

    // a hex colour that has a name is sent by name, as paper does
    private static Style color(int rgb) {
        for (ChatFormatting format : ChatFormatting.values()) {
            // the first 16 are the colours
            if (format.ordinal() < 16 && TextColor.fromLegacyFormat(format).getValue() == rgb) {
                return Style.EMPTY.applyFormat(format);
            }
        }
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
