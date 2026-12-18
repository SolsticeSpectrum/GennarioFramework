package cz.gennario.gennarioframework.gui.components;

import cz.gennario.gennarioframework.gui.GUIComponent;
import cz.gennario.gennarioframework.gui.utils.ClickData;
import lombok.Getter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

@Getter
public class ManipulableComponent extends GUIComponent {

    private ItemStack staticItem, activeItem, cursorItem;
    private Map<ServerPlayer, Boolean> active;

    public ManipulableComponent(ItemStack staticItem) {

        this.staticItem = staticItem;
        this.activeItem = staticItem;
        this.cursorItem = staticItem;

        active = new HashMap<>();
    }

    public ManipulableComponent(ItemStack staticItem, ItemStack activeItem) {

        this.staticItem = staticItem;
        this.activeItem = activeItem;
        this.cursorItem = activeItem;

        active = new HashMap<>();
    }

    public ManipulableComponent(ItemStack staticItem, ItemStack activeItem, ItemStack cursorItem) {

        this.staticItem = staticItem;
        this.activeItem = activeItem;
        this.cursorItem = cursorItem;

        active = new HashMap<>();
    }

    @Override
    public ItemStack initStack(ServerPlayer player) {
        if (isActive(player)) return activeItem;
        return staticItem;
    }

    @Override
    public void onClick(ServerPlayer player, ClickData clickData) {
        if (isActive(player)) {
            setActive(player, false);

            player.containerMenu.setCarried(ItemStack.EMPTY);
            clickData.getGennarioGUI().update(player);
        } else {
            setActive(player, true);

            clickData.getGennarioGUI().update(player);
            player.containerMenu.setCarried(cursorItem);
        }
    }

    public void setActive(ServerPlayer player, boolean active) {
        this.active.put(player, active);
    }

    public boolean isActive(ServerPlayer player) {
        return active.getOrDefault(player, false);
    }
}
