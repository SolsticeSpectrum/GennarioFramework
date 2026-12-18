package cz.gennario.gennarioframework.utils.cooldown;

import net.minecraft.server.level.ServerPlayer;


import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public final class CooldownUtil {

    private Map<UUID, PlayerCooldownInstance> playerCooldowns;

    public CooldownUtil() {
        playerCooldowns = new HashMap<>();
    }

    public void addCooldown(ServerPlayer player, String key, int time, TimeUnit timeUnit) {
        if (!playerCooldowns.containsKey(player.getUUID())) {
            playerCooldowns.put(player.getUUID(), new PlayerCooldownInstance(player));
        }

        playerCooldowns.get(player.getUUID()).addCooldown(key, time, timeUnit);
    }

    public boolean isOnCooldown(ServerPlayer player, String key) {
        if (!playerCooldowns.containsKey(player.getUUID())) {
            return false;
        }

        return playerCooldowns.get(player.getUUID()).isOnCooldown(key);
    }

    public long getCooldownTime(ServerPlayer player, String key, TimeUnit timeUnit) {
        if (!playerCooldowns.containsKey(player.getUUID())) {
            return 0;
        }

        return playerCooldowns.get(player.getUUID()).getCooldownTime(key, timeUnit);
    }

}
