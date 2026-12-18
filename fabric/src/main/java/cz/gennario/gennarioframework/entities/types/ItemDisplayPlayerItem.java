package cz.gennario.gennarioframework.entities.types;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public abstract class ItemDisplayPlayerItem {

    public abstract ItemStack getItemStack(ServerPlayer player);

}
