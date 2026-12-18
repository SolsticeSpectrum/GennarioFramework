package cz.gennario.gennarioframework.utils;

import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import cz.gennario.gennarioframework.platform.fabric.TextFormat;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

// vanilla components take the place of bungee's TextComponent
public class TextComponentUtils {

    public static MutableComponent create(String message) {
        return TextFormat.component(message);
    }

    public void setHover(MutableComponent component, String hover) {
        component.withStyle(style -> style.withHoverEvent(new HoverEvent.ShowText(TextFormat.component(hover))));
    }

    public void setClick(MutableComponent component, ClickEvent click) {
        component.withStyle(style -> style.withClickEvent(click));
    }

    public static void send(ServerPlayer p, MutableComponent... components) {
        p.sendSystemMessage(join(components));
    }

    public static void broadcast(MutableComponent... components) {
        if (ModPlugin.getServer() == null) return;
        ModPlugin.getServer().getPlayerList().broadcastSystemMessage(join(components), false);
    }

    private static MutableComponent join(MutableComponent[] components) {
        MutableComponent message = TextFormat.component("");
        for (MutableComponent component : components) message.append(component);
        return message;
    }

}
