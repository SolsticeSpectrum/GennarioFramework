package cz.gennario.gennarioframework.platform.paper;

import cz.gennario.gennarioframework.platform.Item;
import cz.gennario.gennarioframework.platform.Pos;
import cz.gennario.gennarioframework.platform.Viewer;
import de.tr7zw.nbtapi.NBTItem;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.UUID;

public record PaperViewer(Player player) implements Viewer {

    public static Player of(Viewer viewer) {
        return ((PaperViewer) viewer).player;
    }

    @Override
    public UUID id() {
        return player.getUniqueId();
    }

    @Override
    public String name() {
        return player.getName();
    }

    @Override
    public boolean isOnline() {
        return player.isOnline();
    }

    @Override
    public boolean isSneaking() {
        return player.isSneaking();
    }

    @Override
    public Pos pos() {
        return PaperPlatform.pos(player.getLocation());
    }

    @Override
    public Pos eyePos() {
        return PaperPlatform.pos(player.getEyeLocation());
    }

    @Override
    public void sendMessage(String message) {
        player.sendMessage(message);
    }

    @Override
    public void sendItemHover(String message, Item item) {
        player.sendMessage(Component.text(message).hoverEvent(((PaperItem) item).stack().asHoverEvent()));
    }

    @Override
    public void playSound(Pos at, String sound, float volume, float pitch) {
        player.playSound(PaperPlatform.location(at), sound, volume, pitch);
    }

    @Override
    public void setVelocity(double x, double y, double z) {
        player.setVelocity(new Vector(x, y, z));
    }

    @Override
    public void performCommand(String command) {
        player.performCommand(command);
    }

    @Override
    public int heldAmount() {
        ItemStack held = player.getInventory().getItemInMainHand();
        return held.getType() == Material.AIR ? 0 : held.getAmount();
    }

    @Override
    public String heldTag(String key) {
        ItemStack held = player.getInventory().getItemInMainHand();
        if (held.getType() == Material.AIR) return null;
        NBTItem nbt = new NBTItem(held);
        return nbt.hasTag(key) ? nbt.getString(key) : null;
    }

    @Override
    public void takeHeld(int amount) {
        ItemStack held = player.getInventory().getItemInMainHand();
        held.setAmount(held.getAmount() - amount);
        if (held.getAmount() <= 0) {
            player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
        }
    }

    @Override
    public void give(Item item) {
        player.getInventory().addItem(((PaperItem) item).stack());
    }

    // equal by uuid so a rejoined player still matches
    @Override
    public boolean equals(Object o) {
        return o instanceof PaperViewer other && other.id().equals(id());
    }

    @Override
    public int hashCode() {
        return id().hashCode();
    }

}
