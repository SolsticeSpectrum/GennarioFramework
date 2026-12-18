package cz.gennario.gennarioframework.platform.fabric;

import cz.gennario.gennarioframework.platform.Item;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemLore;

import java.util.List;

public record FabricItem(ItemStack stack) implements Item {

    public static ItemStack of(Item item) {
        return ((FabricItem) item).stack;
    }

    // accepts bukkit material names and namespaced ids
    public static net.minecraft.world.item.Item type(String material) {
        Identifier id = Identifier.tryParse(material.toLowerCase());
        if (id == null || !BuiltInRegistries.ITEM.containsKey(id)) {
            throw new IllegalArgumentException("Unknown material: " + material);
        }
        return BuiltInRegistries.ITEM.getValue(id);
    }

    @Override
    public String displayName() {
        return TextFormat.toLegacy(stack.getHoverName());
    }

    @Override
    public List<String> lore() {
        ItemLore lore = stack.get(DataComponents.LORE);
        return lore == null ? null : lore.lines().stream().map(TextFormat::toLegacy).toList();
    }

    @Override
    public int amount() {
        return stack.getCount();
    }

    @Override
    public Item withAmount(int amount) {
        return new FabricItem(stack.copyWithCount(amount));
    }

    @Override
    public Item withTag(String key, String value) {
        ItemStack copy = stack.copy();
        CompoundTag tag = copy.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        tag.putString(key, value);
        copy.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return new FabricItem(copy);
    }

    @Override
    public Item withModel(String material, int modelData) {
        ItemStack copy = stack.transmuteCopy(type(material));
        copy.set(DataComponents.CUSTOM_MODEL_DATA,
                new CustomModelData(List.of((float) modelData), List.of(), List.of(), List.of()));
        return new FabricItem(copy);
    }

}
