package cz.gennario.gennarioframework.platform.fabric;

import com.google.common.collect.ImmutableMultimap;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import cz.gennario.gennarioframework.platform.Viewer;
import dev.dejvokep.boostedyaml.block.implementation.Section;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.ResolvableProfile;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.function.UnaryOperator;

// reads the same item sections as utils.items.Items does on paper
final class FabricItems {

    private FabricItems() {
    }

    static ItemStack create(MinecraftServer server, Section section, Viewer viewer, UnaryOperator<String> replacer) {
        String material = section.getString("material", "STONE");
        ItemStack stack;
        if (material.startsWith("<base64>")) {
            stack = head(replacer.apply(material.substring(8)));
        } else if (material.startsWith("<url>")) {
            String json = "{\"textures\":{\"SKIN\":{\"url\":\"" + replacer.apply(material.substring(5)) + "\"}}}";
            stack = head(Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8)));
        } else if (material.startsWith("<nickname>")) {
            stack = skull(replacer.apply(material.substring(10)));
        } else if (section.contains("head")) {
            stack = head(replacer.apply(section.getString("head")));
        } else if (material.startsWith("<")) {
            throw new IllegalArgumentException("Custom item plugins are not available on Fabric: " + material);
        } else {
            stack = new ItemStack(FabricItem.type(replacer.apply(material)));
        }

        if (section.contains("amount")) {
            stack.setCount(Integer.parseInt(replacer.apply(section.getString("amount"))));
        }
        if (section.contains("name")) {
            stack.set(DataComponents.CUSTOM_NAME, text(viewer, replacer.apply(section.getString("name"))));
        }
        if (section.contains("lore")) {
            List<Component> lore = section.getStringList("lore").stream()
                    .map(line -> text(viewer, replacer.apply(line)))
                    .toList();
            stack.set(DataComponents.LORE, new ItemLore(lore));
        }
        if (section.contains("custom-model-data")) {
            float data = section.getInt("custom-model-data");
            stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(data), List.of(), List.of(), List.of()));
        }
        if (section.contains("durability") || section.getBoolean("unbreakable", false)) {
            stack.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
        }
        if (section.contains("enchants")) {
            enchant(server, stack, section.getStringList("enchants"));
        }
        if (section.contains("leather-color")) {
            String[] rgb = section.getString("leather-color").split(";");
            if (rgb.length == 3) {
                int color = Integer.parseInt(rgb[0]) << 16 | Integer.parseInt(rgb[1]) << 8 | Integer.parseInt(rgb[2]);
                stack.set(DataComponents.DYED_COLOR, new DyedItemColor(color));
            }
        }
        return stack;
    }

    // names and lore are not italic unless asked for, like bukkit item meta
    private static Component text(Viewer viewer, String text) {
        if (viewer != null) text = text.replace("%player%", viewer.name());
        return Component.empty().withStyle(style -> style.withItalic(false)).append(TextFormat.component(TextFormat.colorize(text)));
    }

    // format: name:level, bukkit enchantment names
    private static void enchant(MinecraftServer server, ItemStack stack, List<String> enchants) {
        var registry = server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        for (String entry : enchants) {
            String[] args = entry.split(":");
            if (args.length != 2) continue;
            var key = ResourceKey.create(Registries.ENCHANTMENT, Identifier.withDefaultNamespace(args[0].toLowerCase()));
            registry.get(key).ifPresent(enchantment -> stack.enchant(enchantment, Integer.parseInt(args[1])));
        }
    }

    private static ItemStack head(String texture) {
        ItemStack stack = new ItemStack(Items.PLAYER_HEAD);
        PropertyMap properties = new PropertyMap(ImmutableMultimap.of("textures", new Property("textures", texture)));
        GameProfile profile = new GameProfile(UUID.randomUUID(), "", properties);
        stack.set(DataComponents.PROFILE, ResolvableProfile.createResolved(profile));
        return stack;
    }

    private static ItemStack skull(String name) {
        ItemStack stack = new ItemStack(Items.PLAYER_HEAD);
        stack.set(DataComponents.PROFILE, ResolvableProfile.createUnresolved(name));
        return stack;
    }

}
