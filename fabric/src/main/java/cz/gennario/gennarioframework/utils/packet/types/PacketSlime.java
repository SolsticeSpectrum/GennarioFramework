package cz.gennario.gennarioframework.utils.packet.types;

import cz.gennario.gennarioframework.utils.packet.entity.PacketEntity;
import cz.gennario.gennarioframework.platform.Pos;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.server.level.ServerPlayer;

public class PacketSlime extends PacketEntity {

    private int size;

    public PacketSlime(int size, Pos location) {
        super();

        this.size = size;

        setLocation(location);
        setEntityType(EntityTypes.SLIME);
        setInvisible(true);
    }

    public void spawn(ServerPlayer player) {
        this.spawnEntity(player);
        updateSlimeSize(player, size);
        updateRotation(player);
    }

}
