package cz.gennario.gennarioframework.gui;

import cz.gennario.gennarioframework.gui.utils.ClickData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

// the server side of an open GennarioGUI, nothing can be taken out of the top inventory
class GUIMenu extends AbstractContainerMenu {

    private final GennarioGUI gui;
    private final SimpleContainer top;

    GUIMenu(MenuType<?> type, int id, Inventory inventory, SimpleContainer top, GennarioGUI gui) {
        super(type, id);
        this.gui = gui;
        this.top = top;
        // the client places the slots, only their order matters here
        for (int i = 0; i < top.getContainerSize(); i++) {
            addSlot(new Slot(top, i, 0, 0));
        }
        addStandardInventorySlots(inventory, 0, 0);
    }

    @Override
    public void clicked(int slot, int button, ContainerInput input, Player player) {
        boolean inTop = slot >= 0 && slot < top.getContainerSize();
        if (!inTop && input != ContainerInput.QUICK_MOVE && input != ContainerInput.QUICK_CRAFT) {
            super.clicked(slot, button, input, player);
            return;
        }
        resetQuickCraft();
        // a drag is not a click
        if (inTop && input != ContainerInput.QUICK_CRAFT) {
            gui.click((ServerPlayer) player, slot, ClickData.ClickType.of(input, button));
        }
        // the client already predicted the move
        if (((ServerPlayer) player).containerMenu == this) sendAllDataToRemote();
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        gui.closed((ServerPlayer) player, top);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

}
