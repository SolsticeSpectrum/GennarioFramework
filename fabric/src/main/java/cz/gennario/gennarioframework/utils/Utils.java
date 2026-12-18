package cz.gennario.gennarioframework.utils;

import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import cz.gennario.gennarioframework.Main;
import cz.gennario.gennarioframework.platform.fabric.Placeholders;
import net.minecraft.SharedConstants;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

public final class Utils {

    public Utils() {
    }

    public static String colorize(String string) {
        return colorize((ServerPlayer) null, string);
    }

    public static String colorize(ServerPlayer player, String string) {
        boolean online = player != null && !player.hasDisconnected();
        if (online) string = string.replace("%player%", player.getGameProfile().name());
        string = Placeholders.apply(online ? player : null, string);
        ColorFormat format = Main.getInstance() == null ? ColorFormat.MINIMESSAGE : Main.getInstance().getColorFormat();
        return TextFormats.apply(string, format);
    }

    public static String[] colorize(ServerPlayer player, String... strings) {
        String[] out = new String[strings.length];
        for (int i = 0; i < strings.length; i++) out[i] = colorize(player, strings[i]);
        return out;
    }

    public static List<String> colorize(ServerPlayer player, List<String> strings) {
        List<String> list = new ArrayList<>();
        for (String string : strings) list.add(colorize(player, string));
        return list;
    }

    public String parsePlaceholderAPI(String string, ServerPlayer player) {
        boolean online = player != null && ModPlugin.getServer().getPlayerList().getPlayer(player.getUUID()) != null;
        return Placeholders.apply(online ? player : null, string);
    }

    public static String getMinecraftVersion() {
        return SharedConstants.getCurrentVersion().id();
    }

    // "1.21.1" is major 21, update 1 and "26.1.2" is major 26, update 1
    private static int[] versionParts() {
        String[] split = getMinecraftVersion().split("[.-]");
        int first = parseIntSafe(split, 0);
        if (first == 1 && split.length > 1) return new int[]{parseIntSafe(split, 1), parseIntSafe(split, 2)};
        return new int[]{first, parseIntSafe(split, 1)};
    }

    private static int parseIntSafe(String[] split, int index) {
        if (index >= split.length) return 0;
        try {
            return Integer.parseInt(split[index]);
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    public static boolean isOldVersion() {
        return versionParts()[0] < 13;
    }

    public static boolean versionIs(int version) {
        return versionParts()[0] == version;
    }

    public static boolean versionIsAfter(int version) {
        return versionParts()[0] > version;
    }

    public static boolean versionIsBefore(int version) {
        return versionParts()[0] < version;
    }

    public static boolean versionIsBeforeOrEqual(int version) {
        return versionParts()[0] <= version;
    }

    public static boolean versionIsBeforeOrEqual(int version, int update) {
        int[] parts = versionParts();
        return parts[0] != version ? parts[0] < version : parts[1] <= update;
    }

    public static boolean versionIsAfterOrEqual(int version) {
        return versionParts()[0] >= version;
    }

    public static boolean versionIsAfterOrEqual(int version, int update) {
        int[] parts = versionParts();
        return parts[0] != version ? parts[0] > version : parts[1] >= update;
    }

    public static boolean valueExist(StringReader reader, String value) {
        return reader.getDataByValue(value) != null;
    }

    public static String getData(StringReader reader, String value) {
        return reader.getDataByValue(value);
    }

}
