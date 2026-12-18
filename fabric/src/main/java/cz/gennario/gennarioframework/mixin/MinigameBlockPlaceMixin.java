package cz.gennario.gennarioframework.mixin;

import cz.gennario.gennarioframework.utils.MinigameEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class MinigameBlockPlaceMixin {

    @Inject(method = "place", at = @At("HEAD"), cancellable = true)
    private void gennario$place(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (context.getPlayer() != null && !context.getLevel().isClientSide()
                && MinigameEvents.blocked(context.getPlayer(), MinigameEvents.EventType.BLOCK_PLACE)) {
            context.getPlayer().containerMenu.sendAllDataToRemote();
            cir.setReturnValue(InteractionResult.FAIL);
        }
    }

}
