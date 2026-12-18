package cz.gennario.gennarioframework.world;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormats;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardReader;
import com.sk89q.worldedit.fabric.FabricAdapter;
import com.sk89q.worldedit.function.operation.Operation;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.session.ClipboardHolder;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import cz.gennario.gennarioframework.platform.fabric.Scheduler;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import xyz.nucleoid.fantasy.Fantasy;
import xyz.nucleoid.fantasy.RuntimeLevelConfig;
import xyz.nucleoid.fantasy.RuntimeLevelHandle;

import java.io.File;
import java.io.FileInputStream;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public class WorldManagerImpl implements WorldManager {

    private final ModPlugin plugin;
    private final Map<String, RuntimeLevelHandle> loadedWorlds = new ConcurrentHashMap<>();

    public WorldManagerImpl(ModPlugin plugin, Iterable<WorldConfig> permanentConfigs) {
        this.plugin = plugin;
        permanentConfigs.forEach(cfg -> {
            if (cfg.getType() == WorldType.PERMANENT) {
                loadWorldAsync(cfg);
            }
        });
    }

    @Override
    public CompletableFuture<ServerLevel> loadWorldAsync(WorldConfig config) {
        CompletableFuture<ServerLevel> future = new CompletableFuture<>();

        Scheduler.run(() -> {
            try {
                String name = config.getName();
                if (loadedWorlds.containsKey(name)) {
                    future.complete(loadedWorlds.get(name).asLevel());
                    return;
                }

                // like bukkit, both types stay on disk and no generator means normal terrain
                MinecraftServer server = ModPlugin.getServer();
                RuntimeLevelConfig level = new RuntimeLevelConfig()
                        .setDimensionType(server.overworld().dimensionTypeRegistration())
                        .setGenerator(config.getGenerator() != null
                                ? config.getGenerator() : server.overworld().getChunkSource().getGenerator())
                        .setSeed(server.overworld().getSeed())
                        .setMirrorOverworldGameRules(true)
                        .setMirrorOverworldDifficulty(true)
                        .setMirrorOverworldClocks(true);
                RuntimeLevelHandle handle = Fantasy.get(server)
                        .getOrOpenPersistentLevel(Identifier.withDefaultNamespace(name.toLowerCase(Locale.ROOT)), level);
                loadedWorlds.put(name, handle);
                ServerLevel world = handle.asLevel();

                if (config.getGenerator() == null && config.getSchematicPath() != null) {
                    pasteSchematicAsync(world, config.getSchematicPath().toFile(), world.getRespawnData().pos());
                }

                future.complete(world);
            } catch (Exception e) {
                future.completeExceptionally(e);
            }
        });

        return future;
    }

    private void pasteSchematicAsync(ServerLevel world, File schematicFile, BlockPos location) {
        CompletableFuture.runAsync(() -> {
            try (FileInputStream fis = new FileInputStream(schematicFile)) {
                ClipboardReader reader = ClipboardFormats.findByFile(schematicFile).getReader(fis);
                Clipboard clipboard = reader.read();

                // worldedit is not thread safe without fawe, the paste runs on the server thread
                Scheduler.run(() -> {
                    try (EditSession editSession = WorldEdit.getInstance().newEditSession(FabricAdapter.get().fromNativeWorld(world))) {
                        Operation operation = new ClipboardHolder(clipboard)
                                .createPaste(editSession)
                                .to(BlockVector3.at(location.getX(), location.getY(), location.getZ()))
                                .ignoreAirBlocks(true)
                                .build();
                        Operations.completeLegacy(operation);
                    } catch (Exception e) {
                        plugin.getLogger().warning("Failed to paste schematic: " + e.getMessage());
                        e.printStackTrace();
                    }
                });
            } catch (Exception e) {
                plugin.getLogger().warning("Failed to paste schematic: " + e.getMessage());
                        e.printStackTrace();
            }
        });
    }

    @Override
    public CompletableFuture<Void> deleteWorldAsync(String worldName) {
        CompletableFuture<Void> future = new CompletableFuture<>();

        Scheduler.run(() -> {
            RuntimeLevelHandle world = loadedWorlds.remove(worldName);
            if (world != null) {
                world.delete();
            }
            future.complete(null);
        });

        return future;
    }

    @Override
    public void preloadPermanentWorlds() {
        // Permanent worlds already loaded in constructor
    }
}
