package cz.gennario.gennarioframework.utils;

import cz.gennario.gennarioframework.utils.replacement.ReplacementPackage;
import cz.gennario.gennarioframework.platform.Pos;
import cz.gennario.gennarioframework.platform.fabric.FabricViewer;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import cz.gennario.gennarioframework.platform.fabric.TextFormat;
import cz.gennario.gennarioframework.platform.fabric.Worlds;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ActionUtils {

    public static void runActions(ServerPlayer player, ReplacementPackage replacement, String... actions) {
        for (String action : actions) {
            runAction(action, player, replacement);
        }
    }

    public static void runActions(ServerPlayer player, String... actions) {
        for (String action : actions) {
            runAction(action, player, new ReplacementPackage());
        }
    }

    public static void runActions(ServerPlayer player, List<String> actions) {
        for (String action : actions) {
            runAction(action, player, new ReplacementPackage());
        }
    }

    public static void runAction(String action, ServerPlayer player, ReplacementPackage replacement) {
        String regex = "^([^()]+)\\(([^)]+)\\)$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(action);

        if (matcher.matches()) {
            String actionType = matcher.group(1).toLowerCase();
            String actionValue = Utils.colorize(player, replacement.replace(player, matcher.group(2)));

            MinecraftServer server = ModPlugin.getServer();
            switch (actionType) {
                case "message":
                    player.sendSystemMessage(TextFormat.component(actionValue));
                    break;
                case "broadcast":
                    server.getPlayerList().broadcastSystemMessage(TextFormat.component(actionValue), false);
                    break;
                case "console":
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), actionValue);
                    break;
                case "player":
                    server.getCommands().performPrefixedCommand(player.createCommandSourceStack(), actionValue);
                    break;
                case "player-op":
                    server.getCommands().performPrefixedCommand(
                            player.createCommandSourceStack().withPermission(LevelBasedPermissionSet.OWNER), actionValue);
                    break;
                case "sound":
                    String[] splitted = actionValue.split("//");
                    if (splitted.length <= 3) {
                        float volume = splitted.length > 1 ? Float.parseFloat(splitted[1]) : 100;
                        float pitch = splitted.length > 2 ? Float.parseFloat(splitted[2]) : 1;
                        new FabricViewer(player).playSound(new Pos(Worlds.name(player.level()), player.getX(), player.getY(), player.getZ(), 0, 0),
                                splitted[0], volume, pitch);
                    }
                    break;
                case "title":
                    splitted = actionValue.split("//");
                    if (splitted.length <= 5) {
                        int fadeIn = splitted.length > 2 ? Integer.parseInt(splitted[2]) : 10;
                        int stay = splitted.length > 3 ? Integer.parseInt(splitted[3]) : 70;
                        int fadeOut = splitted.length > 4 ? Integer.parseInt(splitted[4]) : 20;
                        String subtitle = splitted.length > 1 ? Utils.colorize(player, splitted[1]) : "";
                        player.connection.send(new ClientboundSetTitlesAnimationPacket(fadeIn, stay, fadeOut));
                        player.connection.send(new ClientboundSetSubtitleTextPacket(TextFormat.component(subtitle)));
                        player.connection.send(new ClientboundSetTitleTextPacket(
                                TextFormat.component(Utils.colorize(player, splitted[0]))));
                    }
                    break;
            }
        }
    }

}
