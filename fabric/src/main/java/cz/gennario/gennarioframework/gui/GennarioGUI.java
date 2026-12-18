package cz.gennario.gennarioframework.gui;

import cz.gennario.gennarioframework.gui.containers.GUIPagedContainer;
import cz.gennario.gennarioframework.gui.utils.ClickData;
import cz.gennario.gennarioframework.gui.utils.InventoryBackgrounding;
import cz.gennario.gennarioframework.platform.Task;
import cz.gennario.gennarioframework.platform.fabric.Scheduler;
import cz.gennario.gennarioframework.platform.fabric.TextFormat;
import cz.gennario.gennarioframework.utils.Utils;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public abstract class GennarioGUI {

    private static final List<MenuType<?>> CHESTS = List.of(MenuType.GENERIC_9x1, MenuType.GENERIC_9x2,
            MenuType.GENERIC_9x3, MenuType.GENERIC_9x4, MenuType.GENERIC_9x5, MenuType.GENERIC_9x6);

    private Map<ServerPlayer, GGUIHolder> holders;
    private GUIContainer container;
    private final MenuType<?> menuType;
    private Component title;
    private int rows;
    private GUISettings settings;
    private String backgroundingData;
    @Setter
    private boolean allowUpdateTitle;
    private boolean unregistered = false;
    private Task autoUpdateTask;

    public GennarioGUI(String title, int rows) {
        this(Component.literal(title), rows);
    }

    public GennarioGUI(Component title, int rows) {
        this(CHESTS.get(rows - 1), title, rows, rows, 9);
    }

    public GennarioGUI(MenuType<?> menuType, Component title) {
        this(menuType, title, 0, 1, slots(menuType));
    }

    public GennarioGUI(MenuType<?> menuType, Component title, int rows) {
        this(menuType, title, rows, rows, slots(menuType));
    }

    private GennarioGUI(MenuType<?> menuType, Component title, int rows, int containerRows, int width) {
        this.holders = new HashMap<>();
        this.menuType = menuType;
        this.title = title;
        this.rows = rows;
        this.container = new GUIContainer(containerRows, width);
        this.settings = new GUISettings();
    }

    // bukkit's InventoryType.getDefaultSize()
    static int slots(MenuType<?> type) {
        int chest = CHESTS.indexOf(type);
        if (chest >= 0) return (chest + 1) * 9;
        if (type == MenuType.HOPPER || type == MenuType.BREWING_STAND) return 5;
        if (type == MenuType.GENERIC_3x3 || type == MenuType.CRAFTER_3x3) return 9;
        if (type == MenuType.SHULKER_BOX) return 27;
        if (type == MenuType.CRAFTING) return 10;
        if (type == MenuType.ENCHANTMENT || type == MenuType.BEACON) return type == MenuType.BEACON ? 1 : 2;
        if (type == MenuType.FURNACE || type == MenuType.BLAST_FURNACE || type == MenuType.SMOKER
                || type == MenuType.ANVIL || type == MenuType.GRINDSTONE || type == MenuType.MERCHANT
                || type == MenuType.CARTOGRAPHY_TABLE) return 3;
        if (type == MenuType.LOOM || type == MenuType.SMITHING) return 4;
        if (type == MenuType.STONECUTTER) return 2;
        if (type == MenuType.LECTERN) return 1;
        throw new IllegalArgumentException("Unsupported menu type " + type);
    }

    int size() {
        return CHESTS.contains(menuType) ? rows * 9 : slots(menuType);
    }

    public abstract GUIContainer init(ServerPlayer player, GUIContainer container);

    public abstract void onOpen(ServerPlayer player);

    public abstract void onClose(ServerPlayer player);

    public void open(ServerPlayer player) {
        if (holders.containsKey(player)) {
            update(player, true);
            return;
        }

        GGUIHolder holder = new GGUIHolder(player, this);
        if (backgroundingData != null) {
            String[] split = backgroundingData.split(":---:");
            holder.setInventoryBackgrounding(new InventoryBackgrounding(rows, split[0], split[1]));
        }
        holder.clearClickEventsCache(player);
        load(() -> {
            holder.loadContainer(0, container.clone(), true);
            show(player, holder);
            // put after showing, so the first open calls no onOpen, like on paper
            holders.put(player, holder);
        });
    }

    public void update(ServerPlayer player) {
        update(player, true);
    }

    public void update(ServerPlayer player, boolean clear) {
        if (!holders.containsKey(player)) return;
        GGUIHolder holder = holders.get(player);
        if (holder.getInventoryBackgrounding() != null) holder.getInventoryBackgrounding().clear();
        holder.clearClickEventsCache(player);

        if (!clear) {
            container.getContainers().forEach((integer, guiContainer) -> {
                if (guiContainer instanceof GUIPagedContainer) {
                    for (Integer slot : guiContainer.getSlots()) {
                        holder.getInventory().setItem(slot, ItemStack.EMPTY);
                    }
                }
            });
        } else {
            holder.getInventory().clearContent();
        }

        load(() -> {
            holder.loadContainer(0, container.clone(), false);
            show(player, holder);
        });
    }

    // the async open method only means a tick of delay here, items are built on the server thread
    private void load(Runnable runnable) {
        if (settings.getOpenMethod() == GUISettings.OpenMethod.ASYNC) {
            Scheduler.run(runnable);
        } else {
            runnable.run();
        }
    }

    private void show(ServerPlayer player, GGUIHolder holder) {
        if (player.hasDisconnected()) return;
        Component shown = holder.getTitle();
        if (holder.getInventoryBackgrounding() != null) {
            shown = TextFormat.component(holder.getInventoryBackgrounding().generateBackground());
        }
        player.openMenu(new SimpleMenuProvider(
                (id, inventory, viewer) -> new GUIMenu(menuType, id, inventory, holder.getInventory(), this), shown));
        if (holders.containsKey(player)) onOpen(player);
    }

    public void updatePlayerTitle(ServerPlayer player, Component title) {
        GGUIHolder gguiHolder = holders.get(player);
        gguiHolder.setTitle(title);
        update(player);
    }

    public void allowBackgrounding(String prebackground, String title) {
        backgroundingData = prebackground + ":---:" + title;
    }

    public void autoUpdate(int time) {
        if (unregistered) return;
        if (autoUpdateTask != null) autoUpdateTask.cancel();
        autoUpdateTask = Scheduler.repeat(() -> {
            if (unregistered) return;
            for (ServerPlayer player : List.copyOf(holders.keySet())) {
                if (isViewing(player, holders.get(player))) {
                    update(player, false);
                }
            }
        }, time, time);
    }

    public void unregister() {
        if (unregistered) return;
        unregistered = true;
        if (autoUpdateTask != null) autoUpdateTask.cancel();
        for (Map.Entry<ServerPlayer, GGUIHolder> entry : new HashMap<>(holders).entrySet()) {
            ServerPlayer player = entry.getKey();
            GGUIHolder holder = entry.getValue();
            if (holder.getInventoryBackgrounding() != null) holder.getInventoryBackgrounding().clear();
            holder.clearClickEventsCache(player);
            if (!player.hasDisconnected() && isViewing(player, holder)) {
                Scheduler.run(player::closeContainer);
            }
        }
        holders.clear();
        settings.getCloseAllowed().clear();
    }

    private boolean isViewing(ServerPlayer player, GGUIHolder holder) {
        return player.containerMenu instanceof GUIMenu menu && menu.slots.get(0).container == holder.getInventory();
    }

    void click(ServerPlayer player, int slot, ClickData.ClickType type) {
        GGUIHolder holder = holders.get(player);
        if (unregistered || holder == null) return;
        ItemStack item = holder.getInventory().getItem(slot);
        if (!item.isEmpty() && holder.clickEventCacheContains(player, slot)) {
            holder.getClickEventCache(player, slot).onClick(player, new ClickData(this, player, slot, item, type));
        }
    }

    void closed(ServerPlayer player, SimpleContainer inventory) {
        GGUIHolder holder = holders.get(player);
        if (unregistered || holder == null || holder.getInventory() != inventory) return;
        onClose(player);
        if (settings.isPreventClose()) {
            if (settings.getCloseAllowed().contains(player)) {
                settings.getCloseAllowed().remove(player);
            } else {
                Scheduler.later(() -> open(player), settings.getReopenDelay());
            }
        }
    }

    public GUISettings getSettings() {
        return settings;
    }

}
