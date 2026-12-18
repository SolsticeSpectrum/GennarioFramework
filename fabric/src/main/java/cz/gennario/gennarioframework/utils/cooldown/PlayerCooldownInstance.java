package cz.gennario.gennarioframework.utils.cooldown;

import net.minecraft.server.level.ServerPlayer;

public class PlayerCooldownInstance extends BaseCooldownInstance {

    private final ServerPlayer player;

    public PlayerCooldownInstance(ServerPlayer player) {
        this.player = player;
    }

}
