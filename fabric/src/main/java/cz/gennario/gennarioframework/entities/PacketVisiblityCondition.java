package cz.gennario.gennarioframework.entities;

import net.minecraft.server.level.ServerPlayer;

public interface PacketVisiblityCondition {
    boolean canSee(ServerPlayer player);
}