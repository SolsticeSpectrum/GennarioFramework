package cz.gennario.gennarioframework.test;

import com.mojang.math.Transformation;
import cz.gennario.gennarioframework.mixin.BlockDisplayAccessor;
import cz.gennario.gennarioframework.mixin.DisplayAccessor;
import cz.gennario.gennarioframework.platform.Task;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import cz.gennario.gennarioframework.platform.fabric.Scheduler;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;


import java.util.*;

public class ResolutionSetupUtil {

    private static ModPlugin plugin;
    private static final Map<UUID, PlayerScreenSettings> playerSettings = new HashMap<>();
    private static final Map<UUID, ResolutionSetupSession> activeSessions = new HashMap<>();

    public static void register(ModPlugin main) {
        plugin = main;
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer p = handler.player;
            Scheduler.later(() -> {
                if (online(p) && !hasPlayerSettings(p)) {
                    startResolutionSetup(p);
                }
            }, 20L);
        });
        UseItemCallback.EVENT.register((player, level, hand) -> rightClick(player, hand));
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> rightClick(player, hand));
        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) ->
                player instanceof ServerPlayer p && isInSetup(p) ? InteractionResult.FAIL : InteractionResult.PASS);
    }

    // ===== Inner classes =====
    public static class PlayerScreenSettings {
        public final double width, height, distance;
        public PlayerScreenSettings(double w, double h, double d) {
            width = w; height = h; distance = d;
        }
        public String toString() {
            return String.format("%.1fx%.1f at distance %.1f", width, height, distance);
        }
    }

    public static class ResolutionSetupSession {
        public Display.BlockDisplay setupDisplay;
        public SetupPhase phase = SetupPhase.WIDTH_ADJUSTMENT;
        public double currentWidth = 8.0, currentHeight = 6.0;
        public final double baseDistance = 4.0;
        public Vec3 baseLocation;
        public enum SetupPhase { WIDTH_ADJUSTMENT, HEIGHT_ADJUSTMENT, COMPLETED }
        public ResolutionSetupSession(ServerPlayer player) {
            this.baseLocation = ahead(player, baseDistance);
        }
    }

    public static class ScreenBounds {
        public Vec3 topLeft, topRight, bottomLeft, bottomRight, center, normal;
        public ScreenBounds(Vec3 tl, Vec3 tr, Vec3 bl, Vec3 br) {
            topLeft = tl; topRight = tr; bottomLeft = bl; bottomRight = br;
            center = tl.add(br).scale(0.5);
            normal = tr.subtract(tl).cross(bl.subtract(tl)).normalize();
        }
    }

    // ===== Public API =====

    public static boolean hasPlayerSettings(ServerPlayer player) {
        return playerSettings.containsKey(player.getUUID());
    }

    public static PlayerScreenSettings getPlayerSettings(ServerPlayer player) {
        return playerSettings.get(player.getUUID());
    }

    public static boolean isInSetup(ServerPlayer player) {
        return activeSessions.containsKey(player.getUUID());
    }

    public static void resetPlayerSetup(ServerPlayer player) {
        UUID id = player.getUUID();
        ResolutionSetupSession session = activeSessions.remove(id);
        if (session != null && session.setupDisplay != null && session.setupDisplay.isAlive()) {
            session.setupDisplay.discard();
        }
        playerSettings.remove(id);
        player.sendSystemMessage(Component.literal("§7Screen settings reset. Starting new setup..."));
        Scheduler.later(() -> {
            if (online(player)) startResolutionSetup(player);
        }, 10L);
    }

    public static void startResolutionSetup(ServerPlayer player) {
        UUID id = player.getUUID();
        player.sendSystemMessage(Component.literal("§6=== Screen Resolution Setup ==="));
        player.sendSystemMessage(Component.literal("§eUse §fscroll wheel §eto adjust width"));
        player.sendSystemMessage(Component.literal("§eWhen satisfied, §fleft-click §eto confirm and move to height"));

        ResolutionSetupSession session = new ResolutionSetupSession(player);
        activeSessions.put(id, session);
        createSetupDisplay(player, session);

        final Task[] taskHolder = new Task[1];
        taskHolder[0] = Scheduler.repeat(() -> {
            if (!activeSessions.containsKey(id) || !online(player)) {
                if (taskHolder[0] != null) taskHolder[0].cancel();
            } else {
                updateDisplayPosition(player, session);
            }
        }, 0L, 1L);
    }

    // ===== Interní pomocné metody =====

    private static void createSetupDisplay(ServerPlayer player, ResolutionSetupSession session) {
        session.setupDisplay = spawn(player.level(), calculateDisplayCenter(player, session),
                Blocks.CONCRETE.white(), transformation(session));
    }

    private static void updateDisplayTransformation(Display.BlockDisplay display, ResolutionSetupSession session) {
        transform(display, transformation(session));
    }

    private static Transformation transformation(ResolutionSetupSession session) {
        return new Transformation(
                new Vector3f((float)-session.currentWidth / 2, (float)-session.currentHeight / 2, 0),
                new Quaternionf(),
                new Vector3f((float)session.currentWidth, (float)session.currentHeight, 0.1f),
                new Quaternionf()
        );
    }

    private static Vec3 calculateDisplayCenter(ServerPlayer player, ResolutionSetupSession session) {
        return ahead(player, session.baseDistance);
    }

    private static void updateDisplayPosition(ServerPlayer player, ResolutionSetupSession session) {
        if (session.setupDisplay != null && session.setupDisplay.isAlive()) {
            session.setupDisplay.setPos(calculateDisplayCenter(player, session));
        }
    }

    private static void handleScroll(ServerPlayer player, ResolutionSetupSession session, boolean scrollUp) {
        double step = 0.2;
        if (session.phase == ResolutionSetupSession.SetupPhase.WIDTH_ADJUSTMENT) {
            session.currentWidth = scrollUp
                    ? Math.min(20.0, session.currentWidth + step)
                    : Math.max(1.0, session.currentWidth - step);
            player.sendSystemMessage(Component.literal("§7Width: §f" + String.format("%.1f", session.currentWidth)));
        } else if (session.phase == ResolutionSetupSession.SetupPhase.HEIGHT_ADJUSTMENT) {
            session.currentHeight = scrollUp
                    ? Math.min(15.0, session.currentHeight + step)
                    : Math.max(1.0, session.currentHeight - step);
            player.sendSystemMessage(Component.literal("§7Height: §f" + String.format("%.1f", session.currentHeight)));
        }
        updateDisplayTransformation(session.setupDisplay, session);
    }

    private static void handleLeftClick(ServerPlayer player, ResolutionSetupSession session) {
        if (session.phase == ResolutionSetupSession.SetupPhase.WIDTH_ADJUSTMENT) {
            session.phase = ResolutionSetupSession.SetupPhase.HEIGHT_ADJUSTMENT;
            player.sendSystemMessage(Component.literal("§a✓ Width confirmed: §f" + String.format("%.1f", session.currentWidth)));
            player.sendSystemMessage(Component.literal("§eUse scroll to set height, left-click to finish."));
            setBlock(session.setupDisplay, Blocks.CONCRETE.lime());
        } else {
            finishSetup(player, session);
        }
    }

    private static void handleRightClick(ServerPlayer player, ResolutionSetupSession session) {
        if (session.phase == ResolutionSetupSession.SetupPhase.WIDTH_ADJUSTMENT) {
            session.currentWidth = 8.0;
            player.sendSystemMessage(Component.literal("§7Width reset to default"));
        } else {
            session.currentHeight = 6.0;
            player.sendSystemMessage(Component.literal("§7Height reset to default"));
        }
        updateDisplayTransformation(session.setupDisplay, session);
    }

    private static void finishSetup(ServerPlayer player, ResolutionSetupSession session) {
        UUID id = player.getUUID();
        PlayerScreenSettings settings = new PlayerScreenSettings(session.currentWidth, session.currentHeight, session.baseDistance);
        playerSettings.put(id, settings);
        if (session.setupDisplay != null && session.setupDisplay.isAlive()) {
            session.setupDisplay.discard();
        }
        activeSessions.remove(id);
        session.phase = ResolutionSetupSession.SetupPhase.COMPLETED;
        player.sendSystemMessage(Component.literal("§a✓ Setup completed!"));
        player.sendSystemMessage(Component.literal("§aYour screen settings: §f" + settings.toString()));
        initializePlayerScreen(player, settings);
    }

    private static void initializePlayerScreen(ServerPlayer player, PlayerScreenSettings settings) {
        ScreenBounds bounds = calculateScreenBounds(player, settings);
        player.sendSystemMessage(Component.literal("§6Screen initialized!"));
        createDemoCursor(player, bounds);
    }

    private static ScreenBounds calculateScreenBounds(ServerPlayer player, PlayerScreenSettings settings) {
        Vec3 loc = player.getEyePosition();
        Vec3 dir = player.getLookAngle().normalize();
        Vec3 up = new Vec3(0, 1, 0);
        Vec3 right = dir.cross(up).normalize();
        up = right.cross(dir).normalize();

        Vec3 center = loc.add(dir.scale(settings.distance));
        Vec3 halfW = right.scale(settings.width / 2);
        Vec3 halfH = up.scale(settings.height / 2);

        return new ScreenBounds(
                center.subtract(halfW).add(halfH),
                center.add(halfW).add(halfH),
                center.subtract(halfW).subtract(halfH),
                center.add(halfW).subtract(halfH)
        );
    }

    private static void createDemoCursor(ServerPlayer player, ScreenBounds bounds) {
        Display.BlockDisplay cursor = spawn(player.level(), bounds.center, Blocks.GLOWSTONE, new Transformation(
                new Vector3f(0, 0, 0),
                new Quaternionf(),
                new Vector3f(0.1f, 0.1f, 0.1f),
                new Quaternionf()
        ));

        Scheduler.later(() -> {
            if (cursor.isAlive()) cursor.discard();
        }, 100L);
    }

    // ===== Eventy =====

    public static boolean scroll(ServerPlayer p, int now) {
        ResolutionSetupSession s = activeSessions.get(p.getUUID());
        if (s == null) return false;
        int prev = p.getInventory().getSelectedSlot();
        boolean scrollUp = (now == 0 && prev == 8) || (now > prev && !(now == 8 && prev == 0));
        handleScroll(p, s, scrollUp);
        p.connection.send(new ClientboundSetHeldSlotPacket(prev));
        return true;
    }

    public static void leftClick(ServerPlayer p) {
        ResolutionSetupSession session = activeSessions.get(p.getUUID());
        if (session != null) handleLeftClick(p, session);
    }

    private static InteractionResult rightClick(Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer p) || !isInSetup(p)) return InteractionResult.PASS;
        if (hand == InteractionHand.MAIN_HAND) handleRightClick(p, activeSessions.get(p.getUUID()));
        return InteractionResult.FAIL;
    }

    private static boolean online(ServerPlayer player) {
        return ModPlugin.getServer().getPlayerList().getPlayer(player.getUUID()) != null;
    }

    private static Vec3 ahead(ServerPlayer player, double distance) {
        return player.getEyePosition().add(player.getLookAngle().scale(distance));
    }

    private static Display.BlockDisplay spawn(ServerLevel level, Vec3 at, Block block, Transformation transformation) {
        Display.BlockDisplay display = new Display.BlockDisplay(EntityTypes.BLOCK_DISPLAY, level);
        display.setPos(at);
        setBlock(display, block);
        display.setGlowingTag(true);
        transform(display, transformation);
        level.addFreshEntity(display);
        return display;
    }

    private static void setBlock(Display.BlockDisplay display, Block block) {
        ((BlockDisplayAccessor) display).gennario$setBlockState(block.defaultBlockState());
    }

    private static void transform(Display.BlockDisplay display, Transformation transformation) {
        ((DisplayAccessor) display).gennario$setTransformation(transformation);
    }
}
