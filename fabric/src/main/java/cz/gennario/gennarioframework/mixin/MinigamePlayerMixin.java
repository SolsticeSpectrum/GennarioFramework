package cz.gennario.gennarioframework.mixin;

import cz.gennario.gennarioframework.platform.Pos;
import cz.gennario.gennarioframework.platform.fabric.Worlds;
import cz.gennario.gennarioframework.utils.MinigameEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class MinigamePlayerMixin {

    // the stack is already out of the inventory here, so it goes back in
    @Inject(method = "drop(Lnet/minecraft/world/item/ItemStack;ZLnet/minecraft/util/Prediction;)Lnet/minecraft/world/entity/item/ItemEntity;",
            at = @At("HEAD"), cancellable = true)
    private void gennario$drop(ItemStack stack, boolean traceItem, Prediction prediction, CallbackInfoReturnable<ItemEntity> cir) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (player.isAlive() && MinigameEvents.blocked(player, MinigameEvents.EventType.BLOCK_DROP)) {
            player.getInventory().add(stack.copy());
            player.containerMenu.sendAllDataToRemote();
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "teleport(Lnet/minecraft/world/level/portal/TeleportTransition;)Lnet/minecraft/server/level/ServerPlayer;",
            at = @At("HEAD"), cancellable = true)
    private void gennario$teleport(TeleportTransition transition, CallbackInfoReturnable<ServerPlayer> cir) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        Vec3 to = transition.position();
        Vec3 from = player.position();
        to = to.add(transition.relatives().contains(Relative.X) ? from.x : 0,
                transition.relatives().contains(Relative.Y) ? from.y : 0,
                transition.relatives().contains(Relative.Z) ? from.z : 0);
        Pos pos = new Pos(Worlds.name(transition.newLevel()), to.x, to.y, to.z, 0, 0);
        if (MinigameEvents.blockedTeleport(player, pos)) cir.setReturnValue(player);
    }

}
