package cz.gennario.gennarioframework.platform.fabric;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.server.MinecraftServer;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.logging.Logger;

// what a JavaPlugin gives the framework on paper: a name, a data folder, resources and a logger
public class ModPlugin {

    private static MinecraftServer server;

    static {
        ServerLifecycleEvents.SERVER_STARTING.register(starting -> server = starting);
        ServerLifecycleEvents.SERVER_STOPPED.register(stopped -> server = null);
    }

    private final ModContainer mod;
    private final File dataFolder;
    private final Logger logger;

    public ModPlugin(String modId) {
        this.mod = FabricLoader.getInstance().getModContainer(modId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown mod " + modId));
        this.dataFolder = FabricLoader.getInstance().getConfigDir().resolve(modId).toFile();
        this.logger = Logger.getLogger(getName());
    }

    // null while no server is running
    public static MinecraftServer getServer() {
        return server;
    }

    public String getName() {
        return mod.getMetadata().getName();
    }

    public String getVersion() {
        return mod.getMetadata().getVersion().getFriendlyString();
    }

    public ModContainer getMod() {
        return mod;
    }

    public File getDataFolder() {
        return dataFolder;
    }

    public InputStream getResource(String path) {
        return mod.findPath(path).map(file -> {
            try {
                return Files.newInputStream(file);
            } catch (IOException e) {
                throw new IllegalStateException("Cannot read " + path, e);
            }
        }).orElse(null);
    }

    public Logger getLogger() {
        return logger;
    }

}
