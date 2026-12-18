package cz.gennario.gennarioframework.utilcommands;

import cz.gennario.gennarioframework.commands.GennarioCommand;
import cz.gennario.gennarioframework.platform.Pos;
import cz.gennario.gennarioframework.platform.fabric.FabricViewer;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import cz.gennario.gennarioframework.platform.fabric.Worlds;
import cz.gennario.gennarioframework.utils.LocationUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.level.ServerPlayer;

public class LocationCommand {

    public LocationCommand(ModPlugin plugin) {
        // Main command: /stringifyLocation
        GennarioCommand.create("stringifyLocation", plugin)
                .description("Get your current location or location with center")
                .permission("gennarioframework.location")
                .playerOnly()
                .executes(ctx -> {
                    ServerPlayer player = ctx.player();
                    send(player, LocationUtils.locationToString(pos(player)));
                })
                // Subcommand: /stringifyLocation center
                .subCommand("center")
                .description("Get your location with centered coordinates")
                .permission("gennarioframework.location.center")
                .playerOnly()
                .executes(ctx -> {
                    ServerPlayer player = ctx.player();
                    send(player, LocationUtils.locationToStringCenter(pos(player)));
                })
                .done()
                .register();
    }

    private static Pos pos(ServerPlayer player) {
        return Worlds.pos(player, player.position());
    }

    private static void send(ServerPlayer player, String location) {
        Component message = Component.literal("GennarioFramework ").withStyle(ChatFormatting.LIGHT_PURPLE)
                .withStyle(style -> style
                        .withHoverEvent(new HoverEvent.ShowText(Component.literal(location).withStyle(ChatFormatting.YELLOW)))
                        .withClickEvent(new ClickEvent.CopyToClipboard(location)))
                .append(Component.literal("- ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal("Location: ").withStyle(ChatFormatting.WHITE))
                .append(Component.literal(location).withStyle(ChatFormatting.YELLOW))
                .append(Component.literal(" ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal("(Click to copy)").withStyle(ChatFormatting.GRAY));
        player.sendSystemMessage(message);
        new FabricViewer(player).playSound(pos(player), "minecraft:entity.experience_orb.pickup", 1, 1);
    }
}
