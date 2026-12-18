package cz.gennario.gennarioframework.utils.language;

import cz.gennario.gennarioframework.utils.config.Config;
import lombok.Getter;
import lombok.Setter;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;

import java.io.IOException;

@Getter
@Setter
public class Language {

    private final ModPlugin plugin;

    private String name;
    private Config config;

    public Language(ModPlugin plugin, String name) {
        this.plugin = plugin;
        this.name = name;

        config = new Config(plugin, "languages", name, plugin.getResource("languages/" + name + ".yml"));
        config.setUpdate(true);
        try {
            config.load();
        } catch (IOException e) {
        }

    }

}
