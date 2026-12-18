package cz.gennario.gennarioframework.platform.fabric;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.PermissionLevel;

// bukkit permission strings on the fabric permission api, ops have everything by default
public final class Permissions {

    private Permissions() {
    }

    // "plugin.command.sub" is the node plugin:command.sub
    public static boolean has(CommandSourceStack source, String permission) {
        String[] parts = permission.toLowerCase().split("\\.", 2);
        Identifier node = parts.length == 2
                ? Identifier.tryBuild(parts[0], parts[1])
                : Identifier.tryBuild("gennario", parts[0]);
        if (node == null) throw new IllegalArgumentException("Invalid permission: " + permission);
        return source.checkPermission(node, PermissionLevel.GAMEMASTERS);
    }

}
