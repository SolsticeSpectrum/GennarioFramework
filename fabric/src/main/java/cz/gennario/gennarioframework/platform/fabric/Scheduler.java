package cz.gennario.gennarioframework.platform.fabric;

import cz.gennario.gennarioframework.platform.Task;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

// bukkit style tick scheduler, everything runs on the server thread
public final class Scheduler {

    private static final class ScheduledTask implements Task {
        private final Runnable runnable;
        private final long period;
        private long wait;
        private volatile boolean cancelled;

        ScheduledTask(Runnable runnable, long delay, long period) {
            this.runnable = runnable;
            this.wait = delay;
            this.period = period;
        }

        @Override
        public void cancel() {
            cancelled = true;
        }
    }

    private static final Logger LOGGER = Logger.getLogger("GennarioFramework");
    private static final List<ScheduledTask> TASKS = new CopyOnWriteArrayList<>();

    static {
        ServerTickEvents.END_SERVER_TICK.register(server -> tick());
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> TASKS.clear());
    }

    private Scheduler() {
    }

    // next tick even on the server thread, like the bukkit scheduler
    public static Task run(Runnable runnable) {
        return add(runnable, 0, 0);
    }

    public static Task later(Runnable runnable, long delay) {
        return add(runnable, delay, 0);
    }

    public static Task repeat(Runnable runnable, long delay, long period) {
        return add(runnable, delay, Math.max(1, period));
    }

    // ponytail: same thread as the rest, move to an executor if a task ever blocks
    public static Task repeatAsync(Runnable runnable, long delay, long period) {
        return repeat(runnable, delay, period);
    }

    private static Task add(Runnable runnable, long delay, long period) {
        ScheduledTask task = new ScheduledTask(runnable, delay, period);
        TASKS.add(task);
        return task;
    }

    private static void tick() {
        for (ScheduledTask task : new ArrayList<>(TASKS)) {
            if (task.cancelled) {
                TASKS.remove(task);
                continue;
            }
            if (task.wait-- > 0) continue;
            if (task.period > 0) task.wait = task.period - 1;
            else TASKS.remove(task);
            try {
                task.runnable.run();
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Scheduled task failed", e);
            }
        }
    }

}
