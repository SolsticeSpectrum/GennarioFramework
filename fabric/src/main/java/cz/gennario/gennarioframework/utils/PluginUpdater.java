package cz.gennario.gennarioframework.utils;

import com.google.gson.JsonParser;
import cz.gennario.gennarioframework.Main;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import lombok.Getter;
import lombok.Setter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

@Getter
@Setter
public class PluginUpdater {

    public enum Checker {
        POLYMART,
        SPIGOTMC
    }

    private int resourceId;
    private ModPlugin plugin;
    private Checker checker;

    private Map<String, String> data;
    private List<String> dataList;

    private String pluginVersion, sitesVersion;

    public PluginUpdater(int resourceId, ModPlugin plugin, Checker checker) {
        this.resourceId = resourceId;
        this.plugin = plugin;
        this.checker = checker;
        this.data = new HashMap<>();
        this.dataList = new ArrayList<>();
        try {
            checkVersions();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendLoadMessage() {
        pluginVersion = plugin.getVersion();

        Logger logger = Main.getInstance().getLogger();
        logger.log(Level.INFO, "-----------------------------------------------------------------------------------------");
        logger.log(Level.INFO, "Loading plugin " + plugin.getName() + " v." + pluginVersion);
        logger.log(Level.INFO, "-----------------------------------------------------------------------------------------");
        logger.log(Level.INFO, "");
        data.forEach((key, value) -> logger.log(Level.INFO, " " + key + ": " + value));
        dataList.forEach(line -> logger.log(Level.INFO, line));
        logger.log(Level.INFO, "");
        logger.log(Level.INFO, "This plugin is running on " + pluginVersion + "...");
        if (sitesVersion != null) {
            logger.log(Level.INFO, "Current plugin version on polymart is " + sitesVersion + "...");
            logger.log(Level.INFO, Objects.equals(pluginVersion, sitesVersion)
                    ? "So your plugin is on the latest version..."
                    : "So your plugin is outdated. Please update the plugin...");
        }
        logger.log(Level.INFO, "");
        logger.log(Level.INFO, "Thanks for choosing Gennario's Development...");
        logger.log(Level.INFO, "-----------------------------------------------------------------------------------------");
    }

    public void sendErrorOnLoadMessage(String message) {
        Logger logger = Main.getInstance().getLogger();
        logger.log(Level.WARNING, "An error occurred while loading " + plugin.getName() + " v." + plugin.getVersion()
                + ": " + message);
    }

    public void checkVersions() throws IOException {
        if (resourceId == 0) return;
        String url = "https://api.polymart.org/v1/getResourceInfoSimple/?resource_id=" + resourceId + "&key=version";
        if (checker == Checker.SPIGOTMC) {
            url = "https://api.spigotmc.org/simple/0.2/index.php?action=getResource&id=" + resourceId;
        }
        URLConnection con = URI.create(url).toURL().openConnection();
        this.sitesVersion = new BufferedReader(new InputStreamReader(con.getInputStream())).readLine();
        if (checker == Checker.SPIGOTMC) {
            sitesVersion = JsonParser.parseString(sitesVersion).getAsJsonObject().get("current_version").getAsString();
        }
    }

}
