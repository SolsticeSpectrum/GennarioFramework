package cz.gennario.gennarioframework.utils.packet.click;

import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public interface PacketClickResponse {

    void onClick(List<PacketClickType> clickTypes, ServerPlayer player);

}
