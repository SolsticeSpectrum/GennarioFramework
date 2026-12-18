package cz.gennario.gennarioframework.utils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

// fabric has no itemsadder, oraxen or nexo: custom items are the ones polymer and other mods register
public final class CustomItems {

    private CustomItems() {
    }

    // "namespace:id", or a bare id looked up in every namespace but minecraft
    public static ItemStack find(String id) {
        String wanted = id.toLowerCase();
        for (Item item : items()) {
            Identifier key = BuiltInRegistries.ITEM.getKey(item);
            if (wanted.contains(":") ? key.toString().equals(wanted) : key.getPath().equals(wanted)) {
                return new ItemStack(item);
            }
        }
        return null;
    }

    public static boolean isCustom(ItemStack item) {
        return !item.isEmpty() && !BuiltInRegistries.ITEM.getKey(item.getItem()).getNamespace().equals("minecraft");
    }

    public static List<Item> items() {
        return BuiltInRegistries.ITEM.stream()
                .filter(item -> !BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("minecraft"))
                .toList();
    }
}
