package cz.gennario.gennarioframework.utils;

import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class ItemsAdderUtils {

    private ItemsAdderUtils() {
    }

    // registry items exist from startup
    public static boolean areItemsLoaded() {
        return true;
    }

    public static List<ItemStack> getItems() {
        return CustomItems.items().stream().map(ItemStack::new).toList();
    }
}
