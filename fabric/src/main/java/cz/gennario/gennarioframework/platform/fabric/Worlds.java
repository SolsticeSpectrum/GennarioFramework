package cz.gennario.gennarioframework.platform.fabric;

import java.util.Locale;
import cz.gennario.gennarioframework.platform.Pos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

// configs use bukkit world names, so the three vanilla dimensions keep them
public final class Worlds {

    private Worlds() {
    }

    public static ServerLevel level(MinecraftServer server, String name) {
        ResourceKey<Level> key = switch (name) {
            case "world" -> Level.OVERWORLD;
            case "world_nether" -> Level.NETHER;
            case "world_the_end" -> Level.END;
            default -> {
                // bukkit world names are case insensitive, identifiers only take lower case
                Identifier id = Identifier.tryParse(name.toLowerCase(Locale.ROOT));
                yield id == null ? null : ResourceKey.create(Registries.DIMENSION, id);
            }
        };
        return key == null ? null : server.getLevel(key);
    }

    public static String name(Level level) {
        if (level.dimension() == Level.OVERWORLD) return "world";
        if (level.dimension() == Level.NETHER) return "world_nether";
        if (level.dimension() == Level.END) return "world_the_end";
        Identifier id = level.dimension().identifier();
        // worlds made by the world manager keep their bare bukkit name
        return id.getNamespace().equals(Identifier.DEFAULT_NAMESPACE) ? id.getPath() : id.toString();
    }

    public static Pos pos(Entity entity, Vec3 at) {
        return new Pos(name(entity.level()), at.x, at.y, at.z, entity.getYRot(), entity.getXRot());
    }

    public static Vec3 vec(Pos pos) {
        return new Vec3(pos.x(), pos.y(), pos.z());
    }

}
