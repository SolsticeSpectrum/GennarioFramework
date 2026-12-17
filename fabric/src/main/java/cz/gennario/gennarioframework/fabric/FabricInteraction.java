package cz.gennario.gennarioframework.fabric;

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

        ServerLevel level = Worlds.level(platform.server(), pos.world());
        Vec3 at = Worlds.vec(pos);
        if (level != null) {
            new ManualAttachment(holder, level, () -> at);
            holder.tick();
        }

        visibility = platform.repeat(() -> {
            if (level == null) return;
            for (ServerPlayer player : platform.server().getPlayerList().getPlayers()) {
                boolean near = player.level() == level && player.position().distanceTo(at) <= viewDistance;
                boolean watching = holder.getWatchingPlayers().contains(player.connection);
                if (near && !watching) holder.startWatching(player);
                else if (!near && watching) holder.stopWatching(player);
            }
        }, 0, 10);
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
