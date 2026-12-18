package cz.gennario.gennarioframework.mixin;

import cz.gennario.gennarioframework.platform.fabric.Visibility;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
public abstract class TrackedEntityMixin implements Visibility.Tracked {

    @Shadow
    @Final
    private Entity entity;

    @Shadow
    public abstract void removePlayer(ServerPlayer player);

    @Shadow
    public abstract void updatePlayer(ServerPlayer player);

    @Inject(method = "updatePlayer", at = @At("HEAD"), cancellable = true)
    private void gennario$hidden(ServerPlayer viewer, CallbackInfo ci) {
        if (entity instanceof ServerPlayer target && Visibility.isHidden(viewer, target.getUUID())) ci.cancel();
    }

    @Override
    public void gennario$remove(ServerPlayer viewer) {
        removePlayer(viewer);
    }

    @Override
    public void gennario$update(ServerPlayer viewer) {
        updatePlayer(viewer);
    }

}
