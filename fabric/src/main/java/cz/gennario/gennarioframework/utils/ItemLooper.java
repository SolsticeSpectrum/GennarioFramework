package cz.gennario.gennarioframework.utils;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

// a chest to put items in, closing it hands them back and passes them to the callback
public class ItemLooper {

    public interface ItemLooperCallback {
        void onItemLoop(List<ItemStack> items);
    }

    private final SimpleContainer inventory = new SimpleContainer(3 * 9);
    private final ItemLooperCallback callback;
    private boolean done;

    public ItemLooper(ServerPlayer player, ItemLooperCallback callback) {
        this.callback = callback;
        player.openMenu(new SimpleMenuProvider((id, items, viewer) -> new ChestMenu(MenuType.GENERIC_9x3, id, items, inventory, 3) {
            @Override
            public void removed(Player closing) {
                super.removed(closing);
                close((ServerPlayer) closing);
            }
        }, Component.literal("Insert items")));
    }

    public void unregisterListener() {
        done = true;
    }

    private void close(ServerPlayer player) {
        if (done) return;
        List<ItemStack> items = new ArrayList<>();
        for (ItemStack content : inventory) {
            if (!content.isEmpty()) {
                items.add(content);
                player.getInventory().add(content.copy());
            }
        }
        unregisterListener();
        callback.onItemLoop(items);
    }
}
