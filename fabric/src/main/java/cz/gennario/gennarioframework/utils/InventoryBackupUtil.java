package cz.gennario.gennarioframework.utils;

import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import cz.gennario.gennarioframework.utils.config.Config;
import dev.dejvokep.boostedyaml.YamlDocument;
import dev.dejvokep.boostedyaml.block.implementation.Section;
import lombok.Data;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Saves a player's inventory to a file while they are in a minigame.
 */
@Data
public class InventoryBackupUtil {
    private static final Map<UUID, ItemStack[]> inventoryCache = new HashMap<>();
    private final Config configFile;
    private final YamlDocument config;

    public InventoryBackupUtil(ModPlugin plugin, String fileName) {
        this.configFile = new Config(plugin, "", fileName, plugin.getResource(fileName + ".yml"));
        try {
            configFile.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        this.config = configFile.getYamlDocument();

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> restoreInventory(handler.player));
    }

    public void saveInventory(ServerPlayer player) {
        UUID uuid = player.getUUID();
        Inventory inventory = player.getInventory();
        ItemStack[] contents = new ItemStack[inventory.getContainerSize()];
        for (int i = 0; i < contents.length; i++) {
            ItemStack item = inventory.getItem(i);
            contents[i] = item.copy();
            if (!item.isEmpty()) {
                config.set("inventories." + uuid + "." + i, ItemSerializer.itemStackToString(item));
            }
        }
        inventoryCache.put(uuid, contents);

        saveConfig();
        inventory.clearContent();
    }

    public void restoreInventory(ServerPlayer player) {
        UUID uuid = player.getUUID();
        ItemStack[] contents = inventoryCache.remove(uuid);
        if (contents != null) {
            for (int i = 0; i < contents.length; i++) {
                player.getInventory().setItem(i, contents[i]);
            }
        } else if (config.contains("inventories." + uuid)) {
            Section section = config.getSection("inventories." + uuid);
            for (String slot : section.getRoutesAsStrings(false)) {
                player.getInventory().setItem(Integer.parseInt(slot), ItemSerializer.stringToItemStack(section.getString(slot)));
            }
        } else {
            return;
        }
        config.remove("inventories." + uuid);
        saveConfig();
    }

    public void removePlayerFromCache(ServerPlayer player) {
        inventoryCache.remove(player.getUUID());
    }

    public void clearCache() {
        inventoryCache.clear();
    }

    private void saveConfig() {
        try {
            configFile.getYamlDocument().save();
        } catch (IOException e) {
            ModPlugin.getServer().sendSystemMessage(net.minecraft.network.chat.Component.literal("[MyPlugin] Could not save inventory file!"));
        }
    }
}
