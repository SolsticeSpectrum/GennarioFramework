package cz.gennario.gennarioframework.platform.fabric;

import cz.gennario.gennarioframework.platform.InteractionEntity;
import cz.gennario.gennarioframework.platform.Pos;
import cz.gennario.gennarioframework.platform.Task;
import eu.pb4.polymer.virtualentity.api.ElementHolder;
import eu.pb4.polymer.virtualentity.api.attachment.ManualAttachment;
import eu.pb4.polymer.virtualentity.api.elements.InteractionElement;
import eu.pb4.polymer.virtualentity.api.elements.VirtualElement;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

public class FabricInteraction implements InteractionEntity {

    private final ElementHolder holder = new ElementHolder();
    private final Task visibility;
    private ClickHandler handler = (viewer, left) -> {
    };

    FabricInteraction(FabricPlatform platform, Pos pos, float width, float height, int viewDistance) {
        InteractionElement element = new InteractionElement(new VirtualElement.InteractionHandler() {
            @Override
            public void interact(ServerPlayer player, InteractionHand hand, Vec3 at, boolean secondary) {
                if (hand == InteractionHand.MAIN_HAND) handler.click(new FabricViewer(player), false);
            }

            @Override
            public void attack(ServerPlayer player) {
                handler.click(new FabricViewer(player), true);
            }
        });
        element.setSize(width, height);
        element.setResponse(true);
        holder.addElement(element);

        Vec3 at = Worlds.vec(pos);
        visibility = platform.repeat(() -> {
            // worlds may not be loaded yet when the wheel is built
            ServerLevel level = Worlds.level(platform.server(), pos.world());
            if (level == null) return;
            if (holder.getAttachment() == null) {
                new ManualAttachment(holder, level, () -> at);
                holder.tick();
            }
            for (ServerPlayer player : platform.server().getPlayerList().getPlayers()) {
                // height is ignored, as on paper
                boolean near = player.level() == level
                        && Math.hypot(player.getX() - at.x, player.getZ() - at.z) <= viewDistance;
                boolean watching = holder.getWatchingPlayers().contains(player.connection);
                if (near && !watching) holder.startWatching(player);
                else if (!near && watching) holder.stopWatching(player);
            }
        }, 0, 1);
    }

    @Override
    public void onClick(ClickHandler handler) {
        this.handler = handler;
    }

    @Override
    public void destroy() {
        visibility.cancel();
        holder.destroy();
    }

}
