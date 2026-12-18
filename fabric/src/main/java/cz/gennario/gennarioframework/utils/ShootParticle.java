package cz.gennario.gennarioframework.utils;

import cz.gennario.gennarioframework.platform.Pos;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import cz.gennario.gennarioframework.platform.fabric.Scheduler;
import cz.gennario.gennarioframework.platform.Task;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

// dust colour and size are part of ParticleOptions here, so there is no DustOptions parameter
public final class ShootParticle {

    public static void shootParticle(int pointDistance, int amount, int offset, int size, Pos location, boolean random, ParticleOptions particle) {
        shootParticle(pointDistance, amount, offset, size, location, random, particle,
                ModPlugin.getServer().getPlayerList().getPlayers().toArray(new ServerPlayer[0]));
    }

    public static void shootParticle(int pointDistance, int amount, int offset, int size, Pos location, boolean random, ParticleOptions particle, ServerPlayer... players) {
        Pos start = location.withPitch(0);
        if (random) start = start.withYaw(ThreadLocalRandom.current().nextInt(0, 361));

        List<Pos> locations = BezierCurveUtil.bezierCurveDisplay2(start, start.forward(pointDistance), offset, amount);

        final int[] i = {0};
        final Task[] taskHolder = new Task[1];
        taskHolder[0] = Scheduler.repeat(() -> {
            Pos remove = locations.remove(0);
            for (ServerPlayer player : players) {
                player.level().sendParticles(player, particle, false, false,
                        remove.x(), remove.y(), remove.z(), 1, 0, 0, 0, 0);
            }
            if (i[0] >= pointDistance) {
                if (taskHolder[0] != null) taskHolder[0].cancel();
            }
            i[0]++;
        }, 0, 1);
    }
}
