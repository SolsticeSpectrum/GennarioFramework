package cz.gennario.gennarioframework.utils.placeholder;

import cz.gennario.gennarioframework.platform.fabric.Placeholders;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

public class PolyPlaceholder {

    private final String author;
    private final String identifier;
    private final String version;

    private final List<Placeholder> placeholders;

    public PolyPlaceholder(String author, String identifier, String version) {
        this.author = author;
        this.identifier = identifier;
        this.version = version;

        this.placeholders = new ArrayList<>();
    }

    public PolyPlaceholder appendPlaceholder(Placeholder placeholder) {
        placeholders.add(placeholder);
        return this;
    }

    public String getAuthor() {
        return author;
    }

    public String getIdentifier() {
        return identifier;
    }

    public String getVersion() {
        return version;
    }

    public String onRequest(ServerPlayer player, String params) {
        try {
            for (Placeholder placeholder : placeholders) {
                if (placeholder.matchPlacehodler(params)) {
                    return placeholder.initPlaceholder(player, params);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "§cloading...";
        }
        return "§cerror";
    }

    public void registerPlaceholder() {
        Placeholders.register(this);
    }

    public void unregister() {
        Placeholders.unregister(this);
    }

}
