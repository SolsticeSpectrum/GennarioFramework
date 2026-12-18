import cz.gennario.libs.YamlDocument;
import cz.gennario.libs.block.implementation.Section;
import com.google.gson.JsonParser;
import cz.gennario.gennarioframework.utils.BezierCurveUtil;
import cz.gennario.gennarioframework.utils.ItemSerializer;
import cz.gennario.gennarioframework.utils.LocationUtils;
import cz.gennario.gennarioframework.utils.MathUtils;
import cz.gennario.gennarioframework.utils.items.Items;
import cz.gennario.gennarioframework.utils.replacement.ReplacementPackage;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

public final class PaperProbe extends JavaPlugin {

    @Override
    public void onEnable() {
        // waits for the bot, then runs one sweep call per tick
        Bukkit.getScheduler().runTaskTimer(this, new Runnable() {
            private Sweep sweep;
            private int ticks, beat;

            @Override
            public void run() {
                if (++beat % 100 == 0) {
                    System.err.println("beat " + beat + " online " + Bukkit.getOnlinePlayers().size());
                }
                try {
                    if (Bukkit.getPlayerExact("A") == null || ++ticks < 40) return;
                    if (sweep == null) {
                        probe();
                        sweep = new Sweep(adapter(), new File(Bukkit.getPluginManager().getPlugin("GennarioFramework")
                                .getClass().getProtectionDomain().getCodeSource().getLocation().toURI()));
                    } else if (!sweep.step()) {
                        Files.write(Path.of(System.getProperty("probe.out") + ".api"), sweep.out);
                        Bukkit.shutdown();
                        Bukkit.getScheduler().cancelTasks(PaperProbe.this);
                    }
                } catch (Exception e) {
                    getLogger().log(java.util.logging.Level.SEVERE, "probe failed", e);
                    Bukkit.shutdown();
                }
            }
        }, 1, 1);
    }

    private Sweep.Platform adapter() throws IOException {
        YamlDocument yaml = YamlDocument.create(new File(System.getProperty("probe.cases")));
        return new Sweep.Platform() {
            @Override
            public Object make(Class<?> type, int variant) {
                Player player = Bukkit.getPlayerExact("A");
                if (type == Player.class) return player;
                if (type == OfflinePlayer.class) return player;
                if (type == CommandSender.class) return variant == 0 ? player : Bukkit.getConsoleSender();
                if (type == Entity.class || type == LivingEntity.class) return player;
                if (type == World.class) return Bukkit.getWorld("world");
                if (type == Location.class) return at(variant * 3, -60, 2);
                if (type == Vector.class) return new Vector(variant, 1, 2);
                if (type == ItemStack.class) return new ItemStack(variant == 0 ? Material.STONE : Material.DIAMOND_SWORD);
                if (type == Material.class) return variant == 0 ? Material.STONE : Material.DIAMOND_SWORD;
                if (type == EntityType.class) return variant == 0 ? EntityType.PIG : EntityType.ZOMBIE;
                if (type == JavaPlugin.class || type == Plugin.class) return PaperProbe.this;
                if (type == Component.class) return Component.text("probe");
                if (type == Section.class) return yaml.getSection(variant == 0 ? "items.simple" : "items.full");
                if (type == YamlDocument.class) return yaml;
                if (type == ClickEvent.class) return ClickEvent.runCommand("/probe");
                return Sweep.MISSING;
            }

            @Override
            public String canon(Object value) {
                if (value instanceof Location l) return fmt(List.of(l));
                if (value instanceof ItemStack item) return json(item);
                if (value instanceof Player player) return player.getName();
                if (value instanceof Component component) return PlainTextComponentSerializer.plainText().serialize(component);
                if (value instanceof World world) return world.getName();
                if (value instanceof Material material) return material.getKey().toString();
                if (value instanceof Vector v) return String.format("%.5f %.5f %.5f", v.getX(), v.getY(), v.getZ());
                return null;
            }
        };
    }

    private void probe() throws IOException {
        YamlDocument yaml = YamlDocument.create(new File(System.getProperty("probe.cases")));
        Shared s = new Shared();
        s.run(yaml.getStringList("colors"));

        Location a = at(0, 64, 0), b = at(5.5, 70, -3.25), c = at(-2, 60, 8);
        s.put("drawLine", () -> fmt(MathUtils.drawLine(a, b, 0.5)));
        s.put("drawLine same", () -> fmt(MathUtils.drawLine(a, a, 0.5)));
        for (String direction : new String[]{"x", "y", "z", "X", "north"}) {
            for (String type : new String[]{"normal", "half", "", "FULL"}) {
                s.put("drawCircle " + direction + " " + type, () -> fmt(MathUtils.drawCircle(b, 8, 2.5, direction, type)));
            }
        }
        s.put("calculateArc", () -> fmt(MathUtils.calculateArc(a, b, 12, 2)));
        s.put("calculatePath", () -> fmt(MathUtils.calculatePath(at(0, 70, 0), 64, 0.08, 0.6)));
        s.put("bezierDisplay", () -> fmt(BezierCurveUtil.bezierCurveDisplay(a, b, 1.5, 10)));
        s.put("bezierDisplay2", () -> fmt(BezierCurveUtil.bezierCurveDisplay2(a, b, 1.5, 10)));
        s.put("bezierUpper", () -> fmt(BezierCurveUtil.bezierCurveDisplay(7, a, b, c)));
        s.put("bezierPoint", () -> fmt(List.of(BezierCurveUtil.bezierPoint(0.3f, a, b, c))));
        s.put("bezierCurve", () -> fmt(BezierCurveUtil.bezierCurve(5, a, b, c)));
        for (String text : yaml.getStringList("locations")) {
            Location p = LocationUtils.getLocation(text);
            s.put("location " + text, () -> fmt(List.of(p)));
            s.put("toString " + text, () -> LocationUtils.locationToString(p));
            s.put("toString flags " + text, () -> LocationUtils.locationToString(p, true, false));
            s.put("toStringCenter " + text, () -> LocationUtils.locationToStringCenter(p));
            s.put("toStringCenter flags " + text, () -> LocationUtils.locationToStringCenter(p, false, true));
        }

        Section items = yaml.getSection("items");
        for (Object key : items.getKeys()) {
            Section section = items.getSection(String.valueOf(key));
            ReplacementPackage replacements = new ReplacementPackage().append("%mat%", "EMERALD").append("%count%", "3");
            s.put("item " + key, () -> json(new Items().setItem(section, null, replacements)));
            s.put("item serialized " + key, () -> ItemSerializer.itemStackToString(new Items().setItem(section, null, replacements)));
            s.put("item roundtrip " + key, () -> json(ItemSerializer.stringToItemStack(
                    ItemSerializer.itemStackToString(new Items().setItem(section, null, replacements)))));
        }
        Files.write(Path.of(System.getProperty("probe.out")), s.out);
    }

    private static Location at(double x, double y, double z) {
        return new Location(Bukkit.getWorld("world"), x, y, z);
    }

    private static String fmt(List<Location> points) {
        return points.stream().map(p -> p == null ? "null" : String.format("%s %.6f %.6f %.6f %.3f %.3f",
                p.getWorld() == null ? null : p.getWorld().getName(), p.getX(), p.getY(), p.getZ(), p.getYaw(), p.getPitch()))
                .collect(Collectors.joining("; "));
    }

    @SuppressWarnings("deprecation")
    private static String json(ItemStack item) {
        if (item == null) return "null";
        if (item.getType().isAir()) return "empty";
        return Shared.canon(JsonParser.parseString(Bukkit.getUnsafe().serializeItemAsJson(item).toString()));
    }

}
