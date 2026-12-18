package cz.gennario.gennarioframework.platform.fabric;

import cz.gennario.gennarioframework.platform.*;
import cz.gennario.gennarioframework.utils.Utils;
import cz.gennario.gennarioframework.utils.items.Items;
import cz.gennario.gennarioframework.utils.replacement.ReplacementPackage;
import dev.dejvokep.boostedyaml.block.implementation.Section;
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

    private final MinecraftServer server;
    private final ModContainer mod;
    private final File dataFolder;
    private final Logger logger;
    private final List<Task> tasks = new CopyOnWriteArrayList<>();

    public FabricPlatform(MinecraftServer server, ModContainer mod, File dataFolder) {
        this.server = server;
        this.mod = mod;
        this.dataFolder = dataFolder;
        this.logger = Logger.getLogger(mod.getMetadata().getName());
    }

    public MinecraftServer server() {
        return server;
    }

    public void shutdown() {
        tasks.forEach(Task::cancel);
        tasks.clear();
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
        ReplacementPackage replacements = new ReplacementPackage().append((player, text) -> replacer.apply(text));
        ServerPlayer player = viewer == null ? null : server.getPlayerList().getPlayer(viewer.id());
        return new FabricItem(new Items().setItem(section, player, replacements));
    }

    @Override
    public Item item(String material) {
        return new FabricItem(new ItemStack(FabricItem.type(material)));
    }

    @Override
    public String colorize(Viewer viewer, String text) {
        return Utils.colorize(viewer == null ? null : server.getPlayerList().getPlayer(viewer.id()), text);
    }

    @Override
    public void console(String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
    }

    @Override
    public void run(Runnable runnable) {
        Scheduler.run(runnable);
    }

    @Override
    public void runFor(Viewer viewer, Runnable runnable) {
        Scheduler.run(runnable);
    }

    @Override
    public Task repeat(Runnable runnable, long delay, long period) {
        Task task = Scheduler.repeat(runnable, delay, period);
        tasks.add(task);
        return task;
    }

    @Override
    public Task repeatAsync(Runnable runnable, long delay, long period) {
        return repeat(runnable, delay, period);
    }

}
