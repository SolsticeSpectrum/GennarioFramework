package cz.gennario.gennarioframework.mixin;

import cz.gennario.gennarioframework.utils.MinigameEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class MinigameCommandMixin {

    @Shadow
    public ServerPlayer player;

    @Inject(method = {"performUnsignedChatCommand", "performSignedChatCommand"}, at = @At("HEAD"), cancellable = true)
    private void gennario$command(CallbackInfo ci) {
        if (MinigameEvents.blocked(player, MinigameEvents.EventType.BLOCK_COMMAND)) ci.cancel();
    }

}
