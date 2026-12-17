package cz.gennario.gennarioframework.platform.paper;

import cz.gennario.gennarioframework.entities.PacketEntity;
import cz.gennario.gennarioframework.entities.PacketEntityUtils;
import cz.gennario.gennarioframework.entities.types.EntityInteraction;
import cz.gennario.gennarioframework.platform.InteractionEntity;
import cz.gennario.gennarioframework.platform.Pos;
import cz.gennario.gennarioframework.utils.packet.click.PacketClickType;

public class PaperInteraction implements InteractionEntity {

    private final PacketEntityUtils entities;
    private final EntityInteraction interaction;

    PaperInteraction(PacketEntityUtils entities, Pos pos, float width, float height, int viewDistance) {
        this.entities = entities;
        this.interaction = (EntityInteraction) entities.createEntity(PacketEntity.EntityType.INTERACTION,
                PaperPlatform.location(pos), PacketEntity.EntityVisiblity.PUBLIC);
        interaction.setViewDistance(viewDistance);
        interaction.setWidth(width);
        interaction.setHeight(height);
        interaction.setResponsive(true);
        interaction.getPacketInteraction().setInvisible(false);
    }

    @Override
    public void onClick(ClickHandler handler) {
        interaction.addClickEvent((types, player) -> {
            if (types.contains(PacketClickType.LEFT)) {
                handler.click(new PaperViewer(player), true);
            } else if (types.contains(PacketClickType.RIGHT)) {
                handler.click(new PaperViewer(player), false);
            }
        });
    }

    @Override
    public void destroy() {
        entities.removeEntity(interaction);
    }

}
