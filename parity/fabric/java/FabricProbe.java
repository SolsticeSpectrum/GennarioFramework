import dev.dejvokep.boostedyaml.YamlDocument;
import dev.dejvokep.boostedyaml.block.implementation.Section;
import com.mojang.serialization.JsonOps;
import cz.gennario.gennarioframework.platform.Pos;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import cz.gennario.gennarioframework.platform.fabric.Worlds;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import cz.gennario.gennarioframework.utils.BezierCurveUtil;
import cz.gennario.gennarioframework.utils.ItemSerializer;
import cz.gennario.gennarioframework.utils.LocationUtils;
import cz.gennario.gennarioframework.utils.MathUtils;
import cz.gennario.gennarioframework.utils.items.Items;
import cz.gennario.gennarioframework.utils.replacement.ReplacementPackage;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

public final class FabricProbe implements ModInitializer {

    private static MinecraftServer server;
    private int ticks;

    private Sweep sweep;
    private Features features;

    @Override
    public void onInitialize() {
        // waits for the bot, then runs one sweep call per tick
        ServerTickEvents.END_SERVER_TICK.register(running -> {
            server = running;
            try {
                if (running.getPlayerList().getPlayerByName("A") == null || ++ticks < 40) return;
                // FEATURES runs the behaviour checks in place of the sweep, they want a second player
                if (Boolean.getBoolean("probe.features")) {
                    if (running.getPlayerList().getPlayerByName("B") == null) return;
                    if (features == null) features = new Features(running);
                    if (ticks > 0 && !features.step()) {
                        ticks = Integer.MIN_VALUE;
                        running.halt(false);
                    }
                    return;
                }
                if (sweep == null) {
                    probe();
                    sweep = new Sweep(adapter(), FabricLoader.getInstance().getModContainer("gennarioframework")
                            .orElseThrow().getOrigin().getPaths().getFirst().toFile());
                } else if (ticks > 0 && !sweep.step()) {
                    Files.write(Path.of(System.getProperty("probe.out") + ".api"), sweep.out);
                    ticks = Integer.MIN_VALUE;
                    running.halt(false);
                }
            } catch (Exception e) {
                ticks = Integer.MIN_VALUE;
                e.printStackTrace();
                running.halt(false);
            }
        });
    }

    private Sweep.Platform adapter() throws IOException {
        YamlDocument yaml = YamlDocument.create(new File(System.getProperty("probe.cases")));
        ModPlugin plugin = new ModPlugin("gennarioprobe");
        return new Sweep.Platform() {
            @Override
            public Object make(Class<?> type, int variant) {
                ServerPlayer player = server.getPlayerList().getPlayerByName("A");
                if (type == ServerPlayer.class || type == Player.class) return player;
                if (type == net.minecraft.core.particles.ParticleOptions.class) return net.minecraft.core.particles.ParticleTypes.FLAME;
                if (type == net.minecraft.network.chat.Component.class) return net.minecraft.network.chat.Component.literal("probe");
                if (type == NameAndId.class) return player.nameAndId();
                if (type == CommandSourceStack.class) return variant == 0 ? player.createCommandSourceStack() : server.createCommandSourceStack();
                if (type == Entity.class || type == LivingEntity.class) return player;
                if (type == ServerLevel.class || type == Level.class) return server.overworld();
                if (type == Pos.class) return at(variant * 3, -60, 2);
                if (type == Vec3.class) return new Vec3(variant, 1, 2);
                if (type == ItemStack.class) return new ItemStack(variant == 0 ? net.minecraft.world.item.Items.STONE : net.minecraft.world.item.Items.DIAMOND_SWORD);
                if (type == Item.class) return variant == 0 ? net.minecraft.world.item.Items.STONE : net.minecraft.world.item.Items.DIAMOND_SWORD;
                if (type == EntityType.class) return variant == 0 ? EntityTypes.PIG : EntityTypes.ZOMBIE;
                if (type == ModPlugin.class) return plugin;
                if (type == Component.class || type == MutableComponent.class) return Component.literal("probe");
                if (type == Section.class) return yaml.getSection(variant == 0 ? "items.simple" : "items.full");
                if (type == YamlDocument.class) return yaml;
                if (type == ClickEvent.class) return new ClickEvent.RunCommand("/probe");
                return Sweep.MISSING;
            }

            @Override
            public String canon(Object value) {
                if (value instanceof Pos p) return fmt(List.of(p));
                if (value instanceof ItemStack item) return json(item);
                if (value instanceof ServerPlayer player) return player.getScoreboardName();
                if (value instanceof Component component) return component.getString();
                if (value instanceof ServerLevel level) return Worlds.name(level);
                if (value instanceof Item item) return BuiltInRegistries.ITEM.getKey(item).toString();
                if (value instanceof Vec3 v) return String.format("%.5f %.5f %.5f", v.x, v.y, v.z);
                return null;
            }
        };
    }

    private void probe() throws IOException {
        YamlDocument yaml = YamlDocument.create(new File(System.getProperty("probe.cases")));
        Shared s = new Shared();
        s.run(yaml.getStringList("colors"));

        Pos a = at(0, 64, 0), b = at(5.5, 70, -3.25), c = at(-2, 60, 8);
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
            Pos p = LocationUtils.getLocation(text);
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

    private static Pos at(double x, double y, double z) {
        return new Pos("world", x, y, z, 0, 0);
    }

    private static String fmt(List<Pos> points) {
        return points.stream().map(p -> p == null ? "null" : String.format("%s %.6f %.6f %.6f %.3f %.3f",
                p.world(), p.x(), p.y(), p.z(), p.yaw(), p.pitch()))
                .collect(Collectors.joining("; "));
    }

    private static String json(ItemStack item) {
        if (item == null) return "null";
        if (item.isEmpty()) return "empty";
        return Shared.canon(ItemStack.CODEC
                .encodeStart(server.registryAccess().createSerializationContext(JsonOps.INSTANCE), item).getOrThrow());
    }

}
