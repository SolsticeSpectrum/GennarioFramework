package cz.gennario.gennarioframework.mixin;

import cz.gennario.gennarioframework.utils.packet.click.PacketClicks;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// packet entities don't exist on the server, so their clicks are read off the packets
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class PacketClickMixin {

    @Shadow
    public ServerPlayer player;

    @Inject(method = "handleAttack", at = @At("HEAD"))
    private void gennario$attack(ServerboundAttackPacket packet, CallbackInfo ci) {
        // the first call is on the network thread, the second on the server thread
        if (player.level().getServer().isSameThread()) PacketClicks.attack(player, packet.entityId());
    }

    @Inject(method = "handleInteract", at = @At("HEAD"))
    private void gennario$interact(ServerboundInteractPacket packet, CallbackInfo ci) {
        if (!player.level().getServer().isSameThread()) return;
        PacketClicks.interact(player, packet.entityId(), packet.hand(), packet.usingSecondaryAction());
    }

}
