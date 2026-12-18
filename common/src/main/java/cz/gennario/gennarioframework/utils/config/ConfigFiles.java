package cz.gennario.gennarioframework.utils.config;

import dev.dejvokep.boostedyaml.YamlDocument;
import dev.dejvokep.boostedyaml.settings.dumper.DumperSettings;
import dev.dejvokep.boostedyaml.settings.general.GeneralSettings;
import dev.dejvokep.boostedyaml.settings.loader.LoaderSettings;
import dev.dejvokep.boostedyaml.settings.updater.UpdaterSettings;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

// what Config.load and loadIfNotExist do on both platforms
public final class ConfigFiles {

    private ConfigFiles() {
    }

    public static YamlDocument load(File file, InputStream resource, boolean update,
                                    LoaderSettings.Builder loader, UpdaterSettings.Builder updater) throws IOException {
        if (!update) return YamlDocument.create(file, resource);
        return YamlDocument.create(file, resource, GeneralSettings.DEFAULT, loader.build(),
                DumperSettings.DEFAULT, updater.build());
    }

    public static YamlDocument loadIfNotExist(File file, InputStream resource, boolean update,
                                              LoaderSettings.Builder loader, UpdaterSettings.Builder updater) throws IOException {
        if (!file.exists()) return load(file, resource, update, loader, updater);
        if (!update) return YamlDocument.create(file);
        return YamlDocument.create(file, GeneralSettings.DEFAULT, loader.build(), DumperSettings.DEFAULT, updater.build());
    }

}
