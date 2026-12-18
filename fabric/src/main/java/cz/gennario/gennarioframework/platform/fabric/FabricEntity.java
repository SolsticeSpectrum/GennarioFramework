package cz.gennario.gennarioframework.platform.fabric;

import cz.gennario.gennarioframework.platform.DisplayEntity;
import cz.gennario.gennarioframework.platform.Pos;
import cz.gennario.gennarioframework.platform.Viewer;
import eu.pb4.polymer.virtualentity.api.ElementHolder;
import eu.pb4.polymer.virtualentity.api.attachment.ManualAttachment;
import eu.pb4.polymer.virtualentity.api.elements.GenericEntityElement;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// every viewer gets its own element, so per player state like rotation stays independent
public abstract class FabricEntity<E extends GenericEntityElement> implements DisplayEntity {

    protected class View {
        final ElementHolder holder = new ElementHolder();
        final E element = createElement();
        Vec3 at;
    }

    private final MinecraftServer server;
    private final Map<UUID, View> views = new HashMap<>();
    private Pos pos;

    protected FabricEntity(MinecraftServer server, Pos pos) {
        this.server = server;
        this.pos = pos;
    }

    // a new element with the shared settings applied
    protected abstract E createElement();

    protected void onSpawn(ServerPlayer player, E element) {
    }

    @Override
    public void spawn(Viewer viewer) {
        remove(viewer);
        ServerLevel level = Worlds.level(server, pos.world());
        if (level == null) return;

        View view = new View();
        view.at = Worlds.vec(pos);
        view.element.setYaw(pos.yaw());
        view.element.setPitch(pos.pitch());
        view.holder.addElement(view.element);
        new ManualAttachment(view.holder, level, () -> view.at);
        view.holder.tick();
        ServerPlayer player = FabricViewer.of(viewer);
        view.holder.startWatching(player);
        onSpawn(player, view.element);
        views.put(viewer.id(), view);
    }

    @Override
    public void remove(Viewer viewer) {
        View view = views.remove(viewer.id());
        if (view != null) view.holder.destroy();
    }

    @Override
    public Pos pos() {
        return pos;
    }

    @Override
    public void pos(Pos pos) {
        this.pos = pos;
    }

    @Override
    public void move(Viewer viewer, Pos pos) {
        update(viewer, view -> {
            view.at = Worlds.vec(pos);
            view.element.setYaw(pos.yaw());
            view.element.setPitch(pos.pitch());
        });
    }

    private void update(Viewer viewer, java.util.function.Consumer<View> change) {
        View view = views.get(viewer.id());
        if (view == null) return;
        change.accept(view);
        view.holder.tick();
    }

    protected void updateElement(Viewer viewer, java.util.function.Consumer<E> change) {
        update(viewer, view -> change.accept(view.element));
    }

}
