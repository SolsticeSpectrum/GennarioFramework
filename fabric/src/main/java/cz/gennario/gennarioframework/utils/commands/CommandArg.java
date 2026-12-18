package cz.gennario.gennarioframework.utils.commands;

import cz.gennario.gennarioframework.platform.Pos;
import cz.gennario.gennarioframework.platform.fabric.FabricItem;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import cz.gennario.gennarioframework.utils.LocationUtils;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

/**
 * @deprecated Use {@link cz.gennario.gennarioframework.commands.context.CommandContext} instead.
 */
@Deprecated
public class CommandArg {

    private final CommandAPI api;
    private final String arg;

    public CommandArg(CommandAPI api, String arg) {
        this.arg = arg;
        this.api = api;
    }

    public boolean isInt() {
        try {
            int i = Integer.parseInt(arg);
            return true;
        } catch (Exception ignored) {
        }
        return false;
    }

    public boolean isDouble() {
        try {
            double i = Double.parseDouble(arg);
            return true;
        } catch (Exception ignored) {
        }
        return false;
    }

    public boolean isFloat() {
        try {
            float i = Float.parseFloat(arg);
            return true;
        } catch (Exception ignored) {
        }
        return false;
    }

    public boolean isLong() {
        try {
            long i = Long.parseLong(arg);
            return true;
        } catch (Exception ignored) {
        }
        return false;
    }

    public boolean isPlayer() {
        return getAsPlayer() != null;
    }

    public boolean isOfflinePlayer() {
        // online, or has played here before
        return getAsPlayer() != null
                || ModPlugin.getServer().getPlayerList().loadPlayerData(getAsOfflinePlayer()).isPresent();
    }

    public boolean isEntity() {
        return getAsEntity() != null;
    }

    public boolean isMaterial() {
        try {
            getAsMaterial();
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }


    public String getAsString() {
        return arg;
    }

    public int getAsInt() {
        return Integer.parseInt(arg);
    }

    public double getAsDouble() {
        return Double.parseDouble(arg);
    }

    public float getAsFloat() {
        return Float.parseFloat(arg);
    }

    public long getAsLong() {
        return Long.parseLong(arg);
    }

    public ServerPlayer getAsPlayer() {
        return ModPlugin.getServer().getPlayerList().getPlayerByName(arg);
    }

    public NameAndId getAsOfflinePlayer() {
        ServerPlayer online = getAsPlayer();
        if (online != null) return online.nameAndId();
        return ModPlugin.getServer().services().nameToIdCache().get(arg)
                .orElseGet(() -> new NameAndId(UUIDUtil.createOfflinePlayerUUID(arg), arg));
    }

    public EntityType<?> getAsEntity() {
        Identifier id = Identifier.tryParse(arg.toLowerCase());
        return id != null && BuiltInRegistries.ENTITY_TYPE.containsKey(id) ? BuiltInRegistries.ENTITY_TYPE.getValue(id) : null;
    }

    public Item getAsMaterial() {
        return FabricItem.type(arg);
    }

    public Pos getAsLocation() {
        return LocationUtils.getLocation(arg);
    }

}
