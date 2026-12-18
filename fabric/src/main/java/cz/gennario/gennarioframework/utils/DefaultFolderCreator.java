package cz.gennario.gennarioframework.utils;

import cz.gennario.gennarioframework.utils.config.Config;
import lombok.Data;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;

import java.io.IOException;
import java.io.InputStream;
@Data
public class DefaultFolderCreator {

    private Config config;

    public DefaultFolderCreator(ModPlugin plugin, String path, String name, InputStream resource) {
        Config config = new Config(plugin, path, name, resource);
        config.setUpdate(false);
        try {
            config.loadIfNotExist();
        } catch (IOException e) {
            e.printStackTrace();
        }
        this.config = config;
    }

}
