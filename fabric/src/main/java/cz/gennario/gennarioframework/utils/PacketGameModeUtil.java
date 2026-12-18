package cz.gennario.gennarioframework.utils;

import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import io.netty.buffer.Unpooled;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Action;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

import java.util.EnumSet;

// tells observers a player is in another gamemode without changing it
public final class PacketGameModeUtil {

    public static void setPacketGameModeForEveryone(ServerPlayer manipulated, GameType gameMode) {
        setPacketGameMode(manipulated, gameMode, ModPlugin.getServer().getPlayerList().getPlayers().toArray(new ServerPlayer[0]));
    }

    public static void setPacketGameMode(ServerPlayer manipulated, GameType gameMode, ServerPlayer... players) {
        // the packet only takes real players, so decode one that carries just the gamemode
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), ModPlugin.getServer().registryAccess());
        buf.writeEnumSet(EnumSet.of(Action.UPDATE_GAME_MODE), Action.class);
        buf.writeVarInt(1);
        buf.writeUUID(manipulated.getUUID());
        buf.writeVarInt(gameMode.getId());
        ClientboundPlayerInfoUpdatePacket packet = ClientboundPlayerInfoUpdatePacket.STREAM_CODEC.decode(buf);
        buf.release();

        for (ServerPlayer observer : players) {
            if (observer != manipulated) {
                observer.connection.send(packet);
            }
        }
    }

}
