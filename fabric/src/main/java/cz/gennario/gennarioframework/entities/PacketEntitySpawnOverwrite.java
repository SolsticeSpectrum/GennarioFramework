package cz.gennario.gennarioframework.entities;

import net.minecraft.server.level.ServerPlayer;

public interface PacketEntitySpawnOverwrite {
    void spawnOverwrite(ServerPlayer player);
}
