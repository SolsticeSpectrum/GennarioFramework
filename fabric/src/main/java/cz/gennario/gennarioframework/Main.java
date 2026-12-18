package cz.gennario.gennarioframework;

import cz.gennario.gennarioframework.utilcommands.DMFormatCommand;
import cz.gennario.gennarioframework.utils.packet.PacketUtils;
import cz.gennario.gennarioframework.utilcommands.LocationCommand;
import cz.gennario.gennarioframework.mysql.SQLAutoSaveTask;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import cz.gennario.gennarioframework.platform.fabric.Scheduler;
import cz.gennario.gennarioframework.utils.ColorFormat;
import cz.gennario.gennarioframework.utils.PluginUpdater;
import cz.gennario.gennarioframework.utils.config.Config;
import cz.gennario.gennarioframework.utils.cooldown.CooldownUtil;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

import java.io.IOException;

public final class Main extends ModPlugin implements ModInitializer {

    private static Main instance;

    private Config configFile;
    // never assigned, as on paper
    private CooldownUtil cooldown;
    private PluginUpdater pluginUpdater;
    private ColorFormat colorFormat = ColorFormat.MINIMESSAGE;

    public Main() {
        super("gennarioframework");
    }

    @Override
    public void onInitialize() {
        instance = this;
        SQLAutoSaveTask.setScheduler((task, period) ->
                Scheduler.repeatAsync(task, period / 50, period / 50));
        pluginUpdater = new PluginUpdater(0, this, PluginUpdater.Checker.POLYMART);

        Config config = new Config(this, "", "config", getResource("config.yml"));
        config.setUpdate(true);
        try {
            config.load();
            configFile = config;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        colorFormat = ColorFormat.valueOf(configFile.getYamlDocument().getString("color-format"));
        pluginUpdater.sendLoadMessage();
        PacketUtils.init();
        new LocationCommand(this);
        // the command api registers into the running server's dispatcher
        ServerLifecycleEvents.SERVER_STARTED.register(server -> new DMFormatCommand(this));
    }

    public static Main getInstance() {
        return instance;
    }

    public Config getConfigFile() {
        return configFile;
    }

    public CooldownUtil getCooldown() {
        return cooldown;
    }

    public PluginUpdater getPluginUpdater() {
        return pluginUpdater;
    }

    public ColorFormat getColorFormat() {
        return colorFormat;
    }

}
