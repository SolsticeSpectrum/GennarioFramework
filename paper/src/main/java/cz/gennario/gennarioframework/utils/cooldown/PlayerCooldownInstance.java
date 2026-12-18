package cz.gennario.gennarioframework.utils.cooldown;

import org.bukkit.entity.Player;

public class PlayerCooldownInstance extends BaseCooldownInstance {

    private final Player player;

    public PlayerCooldownInstance(Player player) {
        this.player = player;
    }

}
