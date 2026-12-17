package cz.gennario.gennarioframework.platform.paper;

import cz.gennario.gennarioframework.platform.Item;
import de.tr7zw.nbtapi.NBTItem;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public record PaperItem(ItemStack stack) implements Item {

    public static ItemStack of(Item item) {
        return ((PaperItem) item).stack;
    }

    @Override
    public String displayName() {
        return stack.getItemMeta().getDisplayName();
    }

    @Override
    public List<String> lore() {
        return stack.getItemMeta().getLore();
    }

    @Override
    public int amount() {
        return stack.getAmount();
    }

    @Override
    public Item withAmount(int amount) {
        ItemStack copy = stack.clone();
        copy.setAmount(amount);
        return new PaperItem(copy);
    }

    @Override
    public Item withTag(String key, String value) {
        NBTItem nbt = new NBTItem(stack.clone());
        nbt.setString(key, value);
        return new PaperItem(nbt.getItem());
    }

    @Override
    public Item withModel(String material, int modelData) {
        ItemStack copy = stack.clone();
        copy.setType(Material.matchMaterial(material));
        ItemMeta meta = copy.getItemMeta();
        meta.setCustomModelData(modelData);
        copy.setItemMeta(meta);
        return new PaperItem(copy);
    }

}
