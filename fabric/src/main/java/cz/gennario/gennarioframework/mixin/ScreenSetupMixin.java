package cz.gennario.gennarioframework.mixin;

import cz.gennario.gennarioframework.test.ResolutionSetupUtil;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// scrolling and left clicking the air have no fabric callback
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ScreenSetupMixin {

    @Shadow
    public ServerPlayer player;

    @Inject(method = "handleSetCarriedItem", at = @At("HEAD"), cancellable = true)
    private void gennario$scroll(ServerboundSetCarriedItemPacket packet, CallbackInfo ci) {
        if (player.level().getServer().isSameThread() && ResolutionSetupUtil.scroll(player, packet.getSlot())) ci.cancel();
    }

    @Inject(method = "handlePunch", at = @At("HEAD"))
    private void gennario$punch(ServerboundPunchPacket packet, CallbackInfo ci) {
        if (player.level().getServer().isSameThread()) ResolutionSetupUtil.leftClick(player);
    }

}
