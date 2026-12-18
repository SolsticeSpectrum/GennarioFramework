package cz.gennario.gennarioframework.mixin;

import cz.gennario.gennarioframework.utils.MinigameEvents;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class MinigamePickupMixin {

    @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
    private void gennario$pickup(Player player, CallbackInfo ci) {
        if (MinigameEvents.blocked(player, MinigameEvents.EventType.BLOCK_PICKUP)) ci.cancel();
    }

}
