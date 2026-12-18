package cz.gennario.gennarioframework.utils.items;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;

import java.util.List;

// bukkit's item flag names, each hides the tooltip part of these components
public enum ItemFlag {
    HIDE_ENCHANTS(DataComponents.ENCHANTMENTS),
    HIDE_ATTRIBUTES(DataComponents.ATTRIBUTE_MODIFIERS),
    HIDE_UNBREAKABLE(DataComponents.UNBREAKABLE),
    HIDE_DESTROYS(DataComponents.CAN_BREAK),
    HIDE_PLACED_ON(DataComponents.CAN_PLACE_ON),
    HIDE_ADDITIONAL_TOOLTIP(DataComponents.STORED_ENCHANTMENTS, DataComponents.POTION_CONTENTS,
            DataComponents.WRITTEN_BOOK_CONTENT, DataComponents.FIREWORKS, DataComponents.MAP_ID),
    HIDE_DYE(DataComponents.DYED_COLOR),
    HIDE_ARMOR_TRIM(DataComponents.TRIM),
    HIDE_STORED_ENCHANTS(DataComponents.STORED_ENCHANTMENTS);

    private final List<DataComponentType<?>> components;

    ItemFlag(DataComponentType<?>... components) {
        this.components = List.of(components);
    }

    public List<DataComponentType<?>> components() {
        return components;
    }
}
