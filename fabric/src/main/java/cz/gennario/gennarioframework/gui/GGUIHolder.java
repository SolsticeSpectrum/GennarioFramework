package cz.gennario.gennarioframework.gui;

import cz.gennario.gennarioframework.gui.containers.GUIPagedContainer;
import cz.gennario.gennarioframework.gui.containers.GUIScrollContainer;
import cz.gennario.gennarioframework.gui.containers.GUITabsContainer;
import cz.gennario.gennarioframework.gui.utils.InventoryBackgrounding;
import cz.gennario.gennarioframework.utils.Utils;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import cz.gennario.gennarioframework.platform.fabric.TextFormat;
import lombok.Data;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class GGUIHolder {

    private GennarioGUI gui;

    private ServerPlayer player;
    private SimpleContainer inventory;

    private Component title;

    private Map<ServerPlayer, Map<Integer, GUIComponent>> clickEventsCache;

    private InventoryBackgrounding inventoryBackgrounding;

    public GGUIHolder(ServerPlayer player, GennarioGUI gui) {
        this.gui = gui;
        this.player = player;
        this.title = gui.getTitle();

        this.inventory = new SimpleContainer(gui.size());
        this.clickEventsCache = new HashMap<>();
    }

    public void loadContainer(int startSlot, GUIContainer container, boolean reinit) {
        if (reinit) {
            container = gui.init(player, gui.getContainer().clone());
        }

        List<Integer> slots = calcSlots(startSlot, container);

        container.getComponents().forEach((slot, component) -> {
            if (component != null) {
                setItem(slots.get(slot), component);
                if (component.getBackgroundData() != null) {
                    inventoryBackgrounding.append(slots.get(slot), component.getBackgroundData());
                }
            }
        });

        container.getContainers().forEach((slot, guiContainer) -> {
            if (guiContainer instanceof GUIPagedContainer pagedContainer) {
                loadContainer(slots.get(slot), pagedContainer);
            } else if (guiContainer instanceof GUITabsContainer tabsContainer) {
                loadContainer(slots.get(slot), tabsContainer);
            } else if (guiContainer instanceof GUIScrollContainer scrollContainer) {
                loadContainer(slots.get(slot), scrollContainer);
            } else {
                loadContainer(slots.get(slot), guiContainer, false);
            }
        });

    }

    public void loadContainer(int slot, GUIPagedContainer container) {
        List<Integer> slots = calcSlots(slot, container);

        container.loadItems(player);
        container.getComponents().forEach((integer, guiComponent) -> {
            if (integer >= slots.size()) {
                System.out.println("Item slot is out of range! (slot: " + integer + ", slots: " + slots.size() + ")");
            } else {
                setItem(slots.get(integer), guiComponent);
                if (guiComponent.getBackgroundData() != null) {
                    inventoryBackgrounding.append(slots.get(integer), guiComponent.getBackgroundData());
                }
            }
        });
    }

    public void loadContainer(int slot, GUITabsContainer container) {
        if (container.getCurrentTab(player) == null) {
            container.setCurrentTab(player, container.getDefaultTab());
            if (container.getCurrentTab(player) == null) {
                ModPlugin.getServer().getPlayerList().broadcastSystemMessage(TextFormat.component((new ArrayList<>(container.getTabs().values()).get(0) == null) + " ? null"), false);
                System.out.println("Current tab is null! (player: " + player.getScoreboardName() + ") (tab container size: " + container.getTabs().size() + ")");
            }
        }
        loadContainer(slot, container.getCurrentTab(player), false);
    }

    public void loadContainer(int slot, GUIScrollContainer container) {
        List<Integer> slots = calcSlots(slot, container);

        List<GUIComponent> lines = container.getCurrentLines(player);
        container.getComponents().clear();
        for (GUIComponent line : lines) {
            container.appendComponent(line);
        }
        container.getComponents().forEach((integer, guiComponent) -> {
            if (integer >= slots.size()) {
                System.out.println("Item slot is out of range! (slot: " + integer + ", slots: " + slots.size() + ")");
            } else {
                setItem(slots.get(integer), guiComponent);
                if (guiComponent.getBackgroundData() != null) {
                    inventoryBackgrounding.append(slots.get(integer), guiComponent.getBackgroundData());
                }
            }
        });
    }

    public List<Integer> calcSlots(int slot, GUIContainer container) {
        List<Integer> slots = new ArrayList<>();
        int utilitySlot = slot;
        int column = 0;
        for (int i = 0; i < container.getWidth() * container.getRows(); i++) {
            slots.add(utilitySlot);
            if (column + 1 >= container.getWidth()) {
                column = 0;
                utilitySlot += 10 - container.getWidth();
            } else {
                column++;
                utilitySlot++;
            }
        }
        return slots;
    }

    public void setItem(int slot, GUIComponent component) {
        if (component == null) return;
        ItemStack item = component.initStack(player);
        if (item == null) return;
        if (item.isEmpty()) return;
        inventory.setItem(slot, item.copy());
        addClickEventCache(player, slot, component);
    }

    public SimpleContainer getInventory() {
        return inventory;
    }

    public GennarioGUI getGui() {
        return gui;
    }

    public ServerPlayer getPlayer() {
        return player;
    }

    public Map<ServerPlayer, Map<Integer, GUIComponent>> getClickEventsCache() {
        return clickEventsCache;
    }

    public void clearClickEventsCache(ServerPlayer player) {
        clickEventsCache.remove(player);
    }

    public void addClickEventCache(ServerPlayer player, Integer slot, GUIComponent value) {
        Map<Integer, GUIComponent> orDefault = clickEventsCache.getOrDefault(player, new HashMap<>());
        orDefault.put(slot, value);
        clickEventsCache.put(player, orDefault);
    }

    public void removeClickEventCache(ServerPlayer player, Integer slot) {
        Map<Integer, GUIComponent> orDefault = clickEventsCache.getOrDefault(player, new HashMap<>());
        orDefault.remove(slot);
        clickEventsCache.put(player, orDefault);
    }

    public GUIComponent getClickEventCache(ServerPlayer player, Integer slot) {
        Map<Integer, GUIComponent> orDefault = clickEventsCache.getOrDefault(player, new HashMap<>());
        return orDefault.get(slot);
    }

    public boolean clickEventCacheContains(ServerPlayer player, Integer slot) {
        return clickEventsCache.getOrDefault(player, new HashMap<>()).containsKey(slot);
    }
}
