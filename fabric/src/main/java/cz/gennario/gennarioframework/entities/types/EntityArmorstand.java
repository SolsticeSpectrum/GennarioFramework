package cz.gennario.gennarioframework.entities.types;

import cz.gennario.gennarioframework.entities.PacketEntity;
import cz.gennario.gennarioframework.utils.packet.click.PacketClickResponse;
import cz.gennario.gennarioframework.utils.packet.equipment.PacketEquipmentEntry;
import cz.gennario.gennarioframework.utils.packet.equipment.PacketEquipmentSlot;
import cz.gennario.gennarioframework.utils.packet.types.PacketArmorStand;
import lombok.Getter;
import cz.gennario.gennarioframework.platform.Pos;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

@Getter
public class EntityArmorstand extends PacketEntity {

    private PacketArmorStand packetArmorStand;

    private List<EquipmentDef> equipment;
    private List<ServerPlayer> hiddenPlayers = new ArrayList<>();

    public EntityArmorstand(Pos location, EntityVisiblity entityVisiblity, EquipmentDef... equipment) {
        super(-1, EntityType.ITEM_DISPLAY, entityVisiblity, false, 0, 40);
        this.equipment = new ArrayList<>(List.of(equipment));
        packetArmorStand = new PacketArmorStand();
        packetArmorStand.setLocation(location);
        setId(packetArmorStand.getEntityId());
    }

    @Override
    public void spawn(ServerPlayer player) {
        if (getPacketVisiblityCondition() != null) {
            if (!getPacketVisiblityCondition().canSee(player)) {
                if (new ArrayList<>(hiddenPlayers).contains(player)) {
                    destroy(player);
                }
                return;
            }
        }

        if (new ArrayList<>(hiddenPlayers).contains(player)) {
            destroy(player);
            return;
        }

        packetArmorStand.setEquipment(resolveEquipment(player));
        packetArmorStand.spawn(player);

        if (getPacketEntitySpawnOverwrite() != null) {
            getPacketEntitySpawnOverwrite().spawnOverwrite(player);
        }

        addSpawnedPlayer(player);
    }

    @Override
    public void destroy(ServerPlayer player) {
        packetArmorStand.delete(player);
        removeSpawnedPlayer(player);
    }

    @Override
    public void teleport(Pos location) {
        packetArmorStand.setLocation(location);
        for (ServerPlayer player : getSpawnedPlayers()) {
            packetArmorStand.teleport(player, location);
        }
    }

    @Override
    public void teleport(ServerPlayer player, Pos location) {
        packetArmorStand.teleport(player, location);
    }

    @Override
    public void update(ServerPlayer player) {
        packetArmorStand.setEquipment(resolveEquipment(player));
        packetArmorStand.spawn(player);
    }

    @Override
    public Pos getLocation() {
        return packetArmorStand.getLocation();
    }

    public void updateItemStack(ServerPlayer player) {
        packetArmorStand.setEquipment(resolveEquipment(player));
        packetArmorStand.updateEquipment(player);
    }

    public void addEquipment(PacketEquipmentSlot slot, ItemDisplayPlayerItem item) {
        equipment.add(new EquipmentDef(slot, item));
    }

    public void updateItemStack(ServerPlayer... players) {
        for (ServerPlayer player : players) {
            updateItemStack(player);
        }
    }

    public void registerEvent(PacketClickResponse packetClickResponse) {
        packetArmorStand.addClickEvent(packetClickResponse);
    }

    public void hidePlayer(ServerPlayer player) {
        hiddenPlayers.add(player);
        packetArmorStand.delete(player);
    }

    public void showPlayer(ServerPlayer player) {
        hiddenPlayers.remove(player);
        packetArmorStand.spawn(player);
    }

    private List<PacketEquipmentEntry> resolveEquipment(ServerPlayer player) {
        List<PacketEquipmentEntry> result = new ArrayList<>();
        for (EquipmentDef def : equipment) {
            result.add(new PacketEquipmentEntry(def.slot(), def.item().getItemStack(player)));
        }
        return result;
    }

    public record EquipmentDef(PacketEquipmentSlot slot, ItemDisplayPlayerItem item) {}
}
