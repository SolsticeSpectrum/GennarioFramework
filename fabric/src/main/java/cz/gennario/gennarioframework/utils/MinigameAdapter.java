package cz.gennario.gennarioframework.utils;

import cz.gennario.gennarioframework.platform.Pos;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import cz.gennario.gennarioframework.platform.fabric.Visibility;
import cz.gennario.gennarioframework.platform.fabric.Worlds;
import lombok.Data;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

/**
 * Keeps track of the players of a minigame and isolates them from everyone else.
 */
@Data
public abstract class MinigameAdapter {

    private final ModPlugin plugin;
    private final InventoryBackupUtil inventoryBackupUtil;

    private final Map<UUID, Pos> previousLocations = new HashMap<>();
    private final Set<UUID> activePlayers = new HashSet<>();

    private final GameMode mode;
    private final Pos[] gameSpawns;

    private MinigameEvents minigameEvents;
    private Cuboid gameZone;

    public enum GameMode {
        SINGLE_GAME, MULTIPLAYER
    }

    public MinigameAdapter(ModPlugin plugin, InventoryBackupUtil inventoryBackupUtil, GameMode mode, Pos... gameSpawns) {
        this.plugin = plugin;
        this.inventoryBackupUtil = inventoryBackupUtil;
        this.mode = mode;
        this.gameSpawns = gameSpawns;
        this.minigameEvents = new MinigameEvents(this);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> joined(handler.player));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            if (isInGame(handler.player)) removePlayer(handler.player);
        });
    }

    public abstract void onPlayerJoin(ServerPlayer player);

    public abstract void onPlayerLeave(ServerPlayer player);

    public void addPlayer(ServerPlayer player) {
        UUID uuid = player.getUUID();
        activePlayers.add(uuid);
        previousLocations.put(uuid, Worlds.pos(player, player.position()));
        inventoryBackupUtil.saveInventory(player);

        player.getInventory().clearContent();
        player.setHealth(player.getMaxHealth());
        player.getFoodData().setFoodLevel(20);
        player.removeAllEffects();
        teleport(player, gameSpawns[gameSpawns.length > 1 ? new Random().nextInt(gameSpawns.length) : 0]);

        for (ServerPlayer other : ModPlugin.getServer().getPlayerList().getPlayers()) {
            if (mode == GameMode.SINGLE_GAME) {
                if (activePlayers.contains(other.getUUID())) {
                    Visibility.hide(other, player);
                    Visibility.hide(player, other);
                } else {
                    Visibility.hide(player, other);
                }
            } else if (mode == GameMode.MULTIPLAYER && !activePlayers.contains(other.getUUID())) {
                Visibility.hide(other, player);
                Visibility.hide(player, other);
            }
        }

        onPlayerJoin(player);
    }

    public void removePlayer(ServerPlayer player) {
        UUID uuid = player.getUUID();
        activePlayers.remove(uuid);
        inventoryBackupUtil.restoreInventory(player);

        for (ServerPlayer other : ModPlugin.getServer().getPlayerList().getPlayers()) {
            if (mode == GameMode.MULTIPLAYER && activePlayers.contains(other.getUUID())) {
                Visibility.show(other, player);
                Visibility.show(player, other);
            } else if (mode == GameMode.SINGLE_GAME) {
                if (activePlayers.contains(other.getUUID())) {
                    Visibility.show(player, other);
                } else {
                    Visibility.show(other, player);
                    Visibility.show(player, other);
                }
            }
        }

        Pos previous = previousLocations.remove(uuid);
        if (previous != null) teleport(player, previous);

        onPlayerLeave(player);
    }

    public boolean isInGame(ServerPlayer player) {
        return activePlayers.contains(player.getUUID());
    }

    public void createGameZone(Pos pos1, Pos pos2) {
        gameZone = new Cuboid(pos1, pos2);
    }

    public boolean gameZoneExists() {
        return gameZone != null;
    }

    public boolean isInsideGameZone(ServerPlayer player) {
        return gameZone.contains(Worlds.pos(player, player.position()));
    }

    public boolean isInsideGameZone(Pos location) {
        return gameZone.contains(location);
    }

    public void blockEvents(MinigameEvents.EventType... eventTypes) {
        minigameEvents.blockEvents(eventTypes);
    }

    private void joined(ServerPlayer joining) {
        for (UUID activeUUID : activePlayers) {
            ServerPlayer active = ModPlugin.getServer().getPlayerList().getPlayer(activeUUID);
            if (active != null) {
                if (mode == GameMode.SINGLE_GAME) {
                    Visibility.hide(active, joining);
                } else if (mode == GameMode.MULTIPLAYER) {
                    Visibility.hide(joining, active);
                    Visibility.hide(active, joining);
                }
            }
        }
    }

    private void teleport(ServerPlayer player, Pos to) {
        player.teleportTo(Worlds.level(ModPlugin.getServer(), to.world()), to.x(), to.y(), to.z(), Set.of(), to.yaw(), to.pitch(), true);
    }
}
