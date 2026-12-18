package cz.gennario.gennarioframework.utils.items;

import cz.gennario.gennarioframework.utils.CustomItems;
import cz.gennario.gennarioframework.platform.fabric.FabricItem;
import cz.gennario.gennarioframework.utils.Utils;
import cz.gennario.gennarioframework.utils.replacement.ReplacementPackage;
import dev.dejvokep.boostedyaml.block.implementation.Section;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class Items {

    public ItemStack setItem(Section section) {
        return setItem(section, null, new ReplacementPackage());
    }

    public ItemStack setItem(Section section, @Nullable ServerPlayer player) {
        return setItem(section, player, new ReplacementPackage());
    }

    public ItemStack setItem(Section section, @Nullable ServerPlayer player, ReplacementPackage replacements) {
        int amount;
        if (replacements != null) {
            amount = section.contains("amount") ? Integer.parseInt(replacements.replace(player, section.getString("amount"))) : 1;
        } else {
            amount = section.contains("amount") ? section.getInt("amount") : 1;
        }

        String materialString = section.getString("material");
        ItemBuilder item;
        if (materialString.startsWith("<base64>")) {
            String value = replacements.replace(player, materialString.replace("<base64>", ""));
            item = new ItemBuilder(HeadItem.getSkullByTexture(value));
            updateItemMeta(section, item, player, replacements);
        } else if (materialString.startsWith("<nickname>")) {
            String value = replacements.replace(player, materialString.replace("<nickname>", ""));
            item = new ItemBuilder(net.minecraft.world.item.Items.PLAYER_HEAD);
            updateItemMeta(section, item, player, replacements);
            item.setSkullOwner(value);
        } else if (materialString.startsWith("<url>")) {
            String value = replacements.replace(player, materialString.replace("<url>", ""));
            item = new ItemBuilder(HeadItem.getSkullByUrl(value));
            updateItemMeta(section, item, player, replacements);
        } else if (section.contains("head")) {
            String value = replacements.replace(player, section.getString("head"));
            item = new ItemBuilder(net.minecraft.world.item.Items.PLAYER_HEAD);
            updateItemMeta(section, item, player, replacements);
            item.setSkull(value);
        } else if (materialString.matches("<(itemsadder|oraxen|nexo)>.*")) {
            String value = replacements.replace(player, materialString.substring(materialString.indexOf('>') + 1));
            ItemStack custom = CustomItems.find(value);
            if (custom == null) {
                throw new IllegalArgumentException("No mod registers a custom item with id " + value);
            }
            item = new ItemBuilder(custom);
            updateItemMeta(section, item, player, replacements);
        } else {
            item = new ItemBuilder(FabricItem.type(replacements.replace(player, materialString)), amount);
            updateItemMeta(section, item, player, replacements);
        }
        return item.toItemStack();
    }

    public void updateItemMeta(Section section, ItemBuilder item, ServerPlayer player, ReplacementPackage replacements) {
        if (section.contains("durability")) {
            item.setUnbreakable(true);
        }
        if (section.contains("custom-model-data")) {
            item.setCustomModelData(section.getInt("custom-model-data"));
        }
        if (section.contains("unbreakable")) {
            item.setUnbreakable(section.getBoolean("unbreakable"));
        }
        if (section.contains("name")) {
            item.setDisplayName(Utils.colorize(player, replacements.replace(player, section.getString("name"))));
        }
        if (section.contains("itemflags")) {
            for (String itemFlags : section.getStringList("itemflags")) {
                item.addItemFlag(ItemFlag.valueOf(itemFlags));
            }
        }
        if (section.contains("lore")) {
            item.setLoreList(Utils.colorize(player, replacements.replace(player, section.getStringList("lore"))));
        }
        if (section.contains("enchants")) {
            for (String enchants : section.getStringList("enchants")) {
                String[] args = enchants.split(":");
                if (args.length == 2) item.addEnchant(args[0], Integer.parseInt(args[1]));
            }
        }
        if (section.contains("leather-color")) {
            String[] split = section.getString("leather-color").split(";");
            if (split.length == 3) {
                item.setLeatherColor(Integer.parseInt(split[0]) << 16 | Integer.parseInt(split[1]) << 8
                        | Integer.parseInt(split[2]));
            }
        }
    }

}
