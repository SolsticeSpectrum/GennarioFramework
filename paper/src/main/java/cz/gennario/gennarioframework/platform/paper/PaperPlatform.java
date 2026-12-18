package cz.gennario.gennarioframework.platform.paper;

import cz.gennario.gennarioframework.entities.PacketEntityUtils;
import cz.gennario.gennarioframework.platform.*;
import cz.gennario.gennarioframework.utils.Utils;
import cz.gennario.gennarioframework.utils.items.ItemBuilder;
import cz.gennario.gennarioframework.utils.items.Items;
import cz.gennario.gennarioframework.utils.replacement.ReplacementPackage;
import dev.dejvokep.boostedyaml.block.implementation.Section;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.InputStream;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.UnaryOperator;
import java.util.logging.Logger;

public class PaperPlatform implements Platform {

    private static final boolean FOLIA = isFolia();

    private final JavaPlugin plugin;
    private final PacketEntityUtils entities;

    public PaperPlatform(JavaPlugin plugin, PacketEntityUtils entities) {
        this.plugin = plugin;
        this.entities = entities;
    }

    public static Location location(Pos pos) {
        return new Location(Bukkit.getWorld(pos.world()), pos.x(), pos.y(), pos.z(), pos.yaw(), pos.pitch());
    }

    public static Pos pos(Location location) {
        return new Pos(location.getWorld().getName(), location.getX(), location.getY(), location.getZ(),
                location.getYaw(), location.getPitch());
    }

    public static boolean folia() {
        return FOLIA;
    }

    private static boolean isFolia() {
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    @Override
    public File dataFolder() {
        return plugin.getDataFolder();
    }

    @Override
    public InputStream resource(String path) {
        return plugin.getResource(path);
    }

    @Override
    public Logger logger() {
        return plugin.getLogger();
    }

    @Override
    public String minecraftVersion() {
        return Bukkit.getBukkitVersion().split("-")[0];
    }

    @Override
    public Collection<Viewer> players() {
        return Bukkit.getOnlinePlayers().stream().<Viewer>map(PaperViewer::new).toList();
    }

    @Override
    public Collection<Viewer> players(String world) {
        if (Bukkit.getWorld(world) == null) return List.of();
        return Bukkit.getWorld(world).getPlayers().stream().<Viewer>map(PaperViewer::new).toList();
    }

    @Override
    public Viewer player(String name) {
        Player player = Bukkit.getPlayer(name);
        return player == null ? null : new PaperViewer(player);
    }

    @Override
    public boolean isSolid(Pos pos) {
        // block access is region bound on folia
        if (FOLIA) return false;
        try {
            return location(pos).getBlock().isSolid();
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public ItemDisplayEntity itemDisplay(Pos pos) {
        return new PaperItemDisplay(pos);
    }

    @Override
    public TextDisplayEntity textDisplay(Pos pos) {
        return new PaperTextDisplay(pos);
    }

    @Override
    public ArmorStandEntity armorStand(Pos pos) {
        return new PaperArmorStand(pos);
    }

    @Override
    public InteractionEntity interaction(Pos pos, float width, float height, int viewDistance) {
        return new PaperInteraction(entities, pos, width, height, viewDistance);
    }

    @Override
    public Item item(Section section, Viewer viewer, UnaryOperator<String> replacer) {
        ReplacementPackage replacements = new ReplacementPackage().append((player, text) -> replacer.apply(text));
        Player player = viewer == null ? null : PaperViewer.of(viewer);
        return new PaperItem(new Items().setItem(section, player, replacements));
    }

    @Override
    public Item item(String material) {
        return new PaperItem(new ItemBuilder(Material.matchMaterial(material)).toItemStack());
    }

    @Override
    public String colorize(Viewer viewer, String text) {
        return Utils.colorize(viewer == null ? null : PaperViewer.of(viewer), text);
    }

    @Override
    public void console(String command) {
        Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), command);
    }

    @Override
    public void run(Runnable runnable) {
        if (FOLIA) {
            Bukkit.getGlobalRegionScheduler().run(plugin, task -> runnable.run());
        } else {
            Bukkit.getScheduler().runTask(plugin, runnable);
        }
    }

    @Override
    public void runFor(Viewer viewer, Runnable runnable) {
        if (FOLIA) {
            PaperViewer.of(viewer).getScheduler().run(plugin, task -> runnable.run(), null);
        } else {
            Bukkit.getScheduler().runTask(plugin, runnable);
        }
    }

    @Override
    public Task repeat(Runnable runnable, long delay, long period) {
        if (FOLIA) {
            ScheduledTask task = Bukkit.getGlobalRegionScheduler()
                    .runAtFixedRate(plugin, t -> runnable.run(), Math.max(1, delay), period);
            return task::cancel;
        }
        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, runnable, delay, period);
        return task::cancel;
    }

    @Override
    public Task repeatAsync(Runnable runnable, long delay, long period) {
        if (FOLIA) {
            ScheduledTask task = Bukkit.getAsyncScheduler().runAtFixedRate(plugin, t -> runnable.run(),
                    Math.max(1, delay) * 50, period * 50, TimeUnit.MILLISECONDS);
            return task::cancel;
        }
        BukkitTask task = Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, runnable, delay, period);
        return task::cancel;
    }

}
