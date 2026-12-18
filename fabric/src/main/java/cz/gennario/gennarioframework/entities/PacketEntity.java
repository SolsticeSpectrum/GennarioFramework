package cz.gennario.gennarioframework.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import cz.gennario.gennarioframework.platform.Pos;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
public abstract class PacketEntity {

    public enum EntityType {
        BLOCK_DISPLAY,
        ITEM_DISPLAY,
        ENTITY_DISPLAY,
        TEXT_DISPLAY,
        ARMOR_STAND,
        HOLOGRAM,
        INTERACTION
    }
    public enum EntityVisiblity {
        PUBLIC,
        PRIVATE
    }

    private int id;
    private EntityType entityType;
    private EntityVisiblity entityVisiblity;
    private boolean update;
    private int updateTime;
    private int viewDistance;
    private List<String> visiblityList = new ArrayList<>();
    private List<ServerPlayer> spawnedPlayers = new ArrayList<>();
    private PacketVisiblityCondition packetVisiblityCondition;
    private PacketEntitySpawnOverwrite packetEntitySpawnOverwrite;

    public PacketEntity(int id, EntityType entityType, EntityVisiblity entityVisiblity, boolean update, int updateTime, int viewDistance) {
        this.id = id;
        this.entityType = entityType;
        this.entityVisiblity = entityVisiblity;
        this.update = update;
        this.updateTime = updateTime;
        this.viewDistance = viewDistance;
    }

    public abstract void spawn(ServerPlayer player);
    public abstract void destroy(ServerPlayer player);
    // a respawn replaces the ServerPlayer object, the ticker spawns for the new one
    public void replacePlayer(ServerPlayer old, ServerPlayer player) {
        if (spawnedPlayers.contains(old)) destroy(old);
    }

    public void destroyAll() {
        for (ServerPlayer player : new ArrayList<>(spawnedPlayers)) {
            destroy(player);
        }

    }
    public abstract void teleport(Pos location);
    public abstract void teleport(ServerPlayer player, Pos location);
    public abstract void update(ServerPlayer player);
    public void updateAll() {
        for (ServerPlayer player : new ArrayList<>(spawnedPlayers)) {
            update(player);
        }
    }
    public abstract Pos getLocation();

    public void addVisiblity(String name) {
        visiblityList.add(name);
    }

    public void removeVisiblity(String name) {
        visiblityList.remove(name);
    }

    public void addSpawnedPlayer(ServerPlayer player) {
        if(new ArrayList<>(spawnedPlayers).contains(player))
            return;
        spawnedPlayers.add(player);
    }

    public void removeSpawnedPlayer(ServerPlayer player) {
        if(!new ArrayList<>(spawnedPlayers).contains(player))
            return;
        spawnedPlayers.remove(player);
    }
}
