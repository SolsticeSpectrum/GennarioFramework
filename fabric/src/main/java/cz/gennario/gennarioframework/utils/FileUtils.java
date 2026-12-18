package cz.gennario.gennarioframework.utils;

import cz.gennario.gennarioframework.platform.fabric.ModPlugin;

import java.io.File;

public final class FileUtils {

    public static void createDirectory(ModPlugin instance, String path) {
        new File(instance.getDataFolder(), path).mkdirs();
    }

    public static void createFile(ModPlugin instance, String path) {
        File file = new File(instance.getDataFolder(), path);
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static void deleteFile(ModPlugin instance, String path) {
        File file = new File(instance.getDataFolder(), path);
        if (file.exists()) {
            file.delete();
        }
    }

    public static void deleteDirectory(ModPlugin instance, String path) {
        File file = new File(instance.getDataFolder(), path);
        if (file.exists()) {
            file.delete();
        }
    }

}
