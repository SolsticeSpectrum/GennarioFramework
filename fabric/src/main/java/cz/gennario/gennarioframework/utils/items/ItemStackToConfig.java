package cz.gennario.gennarioframework.utils.items;

import dev.dejvokep.boostedyaml.block.implementation.Section;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ResolvableProfile;

import java.util.List;

public class ItemStackToConfig {

    public ItemStackToConfig(ItemStack itemStack, Section section) {
        if (itemStack == null || section == null) {
            return;
        }

        ItemBuilder item = new ItemBuilder(itemStack);
        // bukkit material names
        section.set("material", BuiltInRegistries.ITEM.getKey(itemStack.getItem()).getPath().toUpperCase());
        section.set("amount", itemStack.getCount());

        ResolvableProfile profile = itemStack.get(DataComponents.PROFILE);
        if (profile != null) {
            var textures = profile.partialProfile().properties().get("textures");
            if (!textures.isEmpty()) {
                section.set("material", "<base64>" + textures.iterator().next().value());
            } else if (profile.name().isPresent()) {
                section.set("material", "<nickname>" + profile.name().get());
            }
        }
        if (itemStack.has(DataComponents.CUSTOM_MODEL_DATA)) {
            section.set("custom-model-data", item.getCustomModelData());
        }
        section.set("unbreakable", item.isUnbreakable());
        if (itemStack.has(DataComponents.CUSTOM_NAME)) {
            section.set("name", item.getName());
        }
        var lore = itemStack.get(DataComponents.LORE);
        if (lore != null && !lore.lines().isEmpty()) {
            section.set("lore", lore.lines().stream()
                    .map(cz.gennario.gennarioframework.platform.fabric.TextFormat::toLegacy).toList());
        }
        if (!item.getItemFlags().isEmpty()) {
            section.set("itemflags", item.getItemFlags().stream().map(ItemFlag::name).toList());
        }
        List<String> enchants = item.getEnchants().entrySet().stream()
                .map(e -> e.getKey().unwrapKey().orElseThrow().identifier().getPath().toUpperCase() + ":" + e.getValue())
                .toList();
        if (!enchants.isEmpty()) {
            section.set("enchants", enchants);
        }
        DyedItemColor color = itemStack.get(DataComponents.DYED_COLOR);
        if (color != null) {
            int rgb = color.rgb();
            section.set("leather-color", (rgb >> 16 & 255) + ";" + (rgb >> 8 & 255) + ";" + (rgb & 255));
        }
    }

}
