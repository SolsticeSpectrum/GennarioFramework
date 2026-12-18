package cz.gennario.gennarioframework.platform.fabric;

import cz.gennario.gennarioframework.platform.*;
import cz.gennario.gennarioframework.utils.centermessage.CenterMessage;
import dev.dejvokep.boostedyaml.block.implementation.Section;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.UnaryOperator;
import java.util.logging.Level;
import java.util.logging.Logger;

// runs everything on the server thread, one instance per running server
public class FabricPlatform implements Platform {

    private static class ScheduledTask implements Task {
        private final Runnable runnable;
        private final long period;
        private long wait;
        private volatile boolean cancelled;

        ScheduledTask(Runnable runnable, long delay, long period) {
            this.runnable = runnable;
            this.wait = delay;
            this.period = period;
        }

        @Override
        public void cancel() {
            cancelled = true;
        }
    }

    // fabric events cannot be unregistered, so one listener serves the current instance
    private static FabricPlatform current;

    static {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (current != null && current.server == server) current.tick();
        });
    }

    private final MinecraftServer server;
    private final ModContainer mod;
    private final File dataFolder;
    private final Logger logger;
    private final List<ScheduledTask> tasks = new CopyOnWriteArrayList<>();

    public FabricPlatform(MinecraftServer server, ModContainer mod, File dataFolder) {
        this.server = server;
        this.mod = mod;
        this.dataFolder = dataFolder;
        this.logger = Logger.getLogger(mod.getMetadata().getName());
        current = this;
    }

    public MinecraftServer server() {
        return server;
    }

    public void shutdown() {
        tasks.clear();
        if (current == this) current = null;
    }

    private void tick() {
        for (ScheduledTask task : new ArrayList<>(tasks)) {
            if (task.cancelled) {
                tasks.remove(task);
                continue;
            }
            if (task.wait-- > 0) continue;
            if (task.period > 0) task.wait = task.period - 1;
            else tasks.remove(task);
            try {
                task.runnable.run();
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Scheduled task failed", e);
            }
        }
    }

    @Override
    public File dataFolder() {
        return dataFolder;
    }

    @Override
    public InputStream resource(String path) {
        return mod.findPath(path).map(file -> {
            try {
                return Files.newInputStream(file);
            } catch (IOException e) {
                throw new IllegalStateException("Cannot read " + path, e);
            }
        }).orElse(null);
    }

    @Override
    public Logger logger() {
        return logger;
    }

    @Override
    public String minecraftVersion() {
        return SharedConstants.getCurrentVersion().id();
    }

    @Override
    public Collection<Viewer> players() {
        return server.getPlayerList().getPlayers().stream().<Viewer>map(FabricViewer::new).toList();
    }

    @Override
    public Collection<Viewer> players(String world) {
        ServerLevel level = Worlds.level(server, world);
        return level == null ? List.of() : level.players().stream().<Viewer>map(FabricViewer::new).toList();
    }

    @Override
    public Viewer player(String name) {
        ServerPlayer player = server.getPlayerList().getPlayer(name);
        return player == null ? null : new FabricViewer(player);
    }

    @Override
    public boolean isSolid(Pos pos) {
        ServerLevel level = Worlds.level(server, pos.world());
        return level != null && level.getBlockState(BlockPos.containing(pos.x(), pos.y(), pos.z())).isSolid();
    }

    @Override
    public ItemDisplayEntity itemDisplay(Pos pos) {
        return new FabricItemDisplay(server, pos);
    }

    @Override
    public TextDisplayEntity textDisplay(Pos pos) {
        return new FabricTextDisplay(server, pos);
    }

    @Override
    public ArmorStandEntity armorStand(Pos pos) {
        return new FabricArmorStand(server, pos);
    }

    @Override
    public InteractionEntity interaction(Pos pos, float width, float height, int viewDistance) {
        return new FabricInteraction(this, pos, width, height, viewDistance);
    }

    @Override
    public Item item(Section section, Viewer viewer, UnaryOperator<String> replacer) {
        return new FabricItem(FabricItems.create(server, section, viewer, replacer));
    }

    @Override
    public Item item(String material) {
        return new FabricItem(new ItemStack(FabricItem.type(material)));
    }

    @Override
    public String colorize(Viewer viewer, String text) {
        if (viewer != null) text = text.replace("%player%", viewer.name());
        text = TextFormat.colorize(text);
        if (text.startsWith("<center>")) {
            text = CenterMessage.getCenteredMessage(text.substring("<center>".length()));
        }
        return text;
    }

    @Override
    public void console(String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
    }

    @Override
    public void run(Runnable runnable) {
        nextTick(runnable);
    }

    @Override
    public void runFor(Viewer viewer, Runnable runnable) {
        nextTick(runnable);
    }

    // next tick even on the server thread, like the bukkit scheduler
    private void nextTick(Runnable runnable) {
        tasks.add(new ScheduledTask(runnable, 0, 0));
    }

    @Override
    public Task repeat(Runnable runnable, long delay, long period) {
        ScheduledTask task = new ScheduledTask(runnable, delay, period);
        tasks.add(task);
        return task;
    }

    @Override
    public Task repeatAsync(Runnable runnable, long delay, long period) {
        return repeat(runnable, delay, period);
    }

}
