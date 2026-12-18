package cz.gennario.gennarioframework.gui;

import cz.gennario.gennarioframework.gui.utils.ClickData;
import cz.gennario.gennarioframework.gui.utils.InventoryBackgrounding;
import lombok.Data;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

@Data
public abstract class GUIComponent {

    private InventoryBackgrounding.BackgroundData backgroundData;

    public abstract ItemStack initStack(ServerPlayer player);

    public abstract void onClick(ServerPlayer player, ClickData clickData);

}
