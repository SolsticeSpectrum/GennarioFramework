package cz.gennario.gennarioframework.gui.components;

import cz.gennario.gennarioframework.gui.GUIComponent;
import cz.gennario.gennarioframework.gui.utils.ClickData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class SimpleComponent extends GUIComponent {

    private ItemStack item;

    public SimpleComponent(ItemStack item) {
        this.item = item;
    }

    @Override
    public ItemStack initStack(ServerPlayer player) {
        return item;
    }

    @Override
    public void onClick(ServerPlayer player, ClickData clickData) {

    }
}
