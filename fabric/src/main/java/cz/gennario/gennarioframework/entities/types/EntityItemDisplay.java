package cz.gennario.gennarioframework.entities.types;

import cz.gennario.gennarioframework.entities.PacketEntity;
import cz.gennario.gennarioframework.utils.packet.click.PacketClickResponse;
import cz.gennario.gennarioframework.utils.packet.types.display.types.PacketItemDisplay;
import lombok.Getter;
import lombok.Setter;
import cz.gennario.gennarioframework.platform.Pos;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class EntityItemDisplay extends PacketEntity {

    private PacketItemDisplay packetItemDisplay;
    private ItemDisplayPlayerItem itemDisplayPlayerItem;
    private List<ServerPlayer> hiddenPlayers = new ArrayList<>();

    public EntityItemDisplay(EntityVisiblity entityVisiblity, ItemDisplayPlayerItem itemDisplayPlayerItem) {
        super(-1, EntityType.ITEM_DISPLAY, entityVisiblity, false, 0, 40);
        this.itemDisplayPlayerItem = itemDisplayPlayerItem;
        packetItemDisplay = new PacketItemDisplay();
        setId(packetItemDisplay.getEntityId());
    }

    @Override
    public void spawn(ServerPlayer player) {
        if(getPacketVisiblityCondition() != null) {
            if (!getPacketVisiblityCondition().canSee(player)) {
                if (new ArrayList<>(hiddenPlayers).contains(player)) {
                    destroy(player);
                }
                return;
            }
        }

        if(new ArrayList<>(hiddenPlayers).contains(player)) {
            if(new ArrayList<>(getSpawnedPlayers()).contains(player)) {
                destroy(player);
            }
            return;
        }

        packetItemDisplay.setItemStack(itemDisplayPlayerItem.getItemStack(player));
        packetItemDisplay.spawn(player);

        if(getPacketEntitySpawnOverwrite() != null) {
            getPacketEntitySpawnOverwrite().spawnOverwrite(player);
        }

        addSpawnedPlayer(player);
    }

    @Override
    public void destroy(ServerPlayer player) {
        packetItemDisplay.delete(player);

        removeSpawnedPlayer(player);
    }

    @Override
    public void teleport(Pos location) {
        packetItemDisplay.setLocation(location);
        for (ServerPlayer player : new ArrayList<>(getSpawnedPlayers())) {
            packetItemDisplay.teleport(player, location);
        }
    }

    @Override
    public void teleport(ServerPlayer player, Pos location) {
        packetItemDisplay.teleportWithoutOverwrite(player, location);
    }

    @Override
    public void update(ServerPlayer player) {
        packetItemDisplay.setItemStack(itemDisplayPlayerItem.getItemStack(player));
        packetItemDisplay.update(player);
    }

    @Override
    public Pos getLocation() {
        return packetItemDisplay.getLocation();
    }

    public void updateItemStack(ServerPlayer player) {
        packetItemDisplay.setItemStack(itemDisplayPlayerItem.getItemStack(player));
    }

    public void updateScale(double scale, ServerPlayer... player) {
        packetItemDisplay.setScale(scale);
        for (ServerPlayer p : player) {
            packetItemDisplay.updateScale(p);
        }
    }

    public void updateItemStack(ServerPlayer... players) {
        for (ServerPlayer player : players) {
            packetItemDisplay.setItemStack(itemDisplayPlayerItem.getItemStack(player));
        }
    }

    public void registerEvent(PacketClickResponse packetClickResponse) {
        packetItemDisplay.addClickEvent(packetClickResponse);
    }

    public void hidePlayer(ServerPlayer player) {
        hiddenPlayers.add(player);
        packetItemDisplay.delete(player);
    }

    public void showPlayer(ServerPlayer player) {
        hiddenPlayers.remove(player);
        packetItemDisplay.spawn(player);
    }
}
