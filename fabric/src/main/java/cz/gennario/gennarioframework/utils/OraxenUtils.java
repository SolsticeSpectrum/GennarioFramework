package cz.gennario.gennarioframework.utils;

import cz.gennario.gennarioframework.utils.items.ItemBuilder;
import net.minecraft.world.item.ItemStack;

import java.util.Collection;

public final class OraxenUtils {

    private OraxenUtils() {
    }

    public static ItemStack getItem(String id) {
        return CustomItems.find(id);
    }

    public static boolean isAnItem(String itemId) {
        return CustomItems.find(itemId) != null;
    }

    public static boolean isAnItem(ItemStack item) {
        return CustomItems.isCustom(item);
    }

    public static Collection<ItemBuilder> getItems() {
        return ItemsAdderUtils.getItems().stream().map(ItemBuilder::new).toList();
    }
}
