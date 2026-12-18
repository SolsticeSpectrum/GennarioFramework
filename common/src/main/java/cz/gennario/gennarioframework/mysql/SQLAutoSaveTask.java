package cz.gennario.gennarioframework.mysql;

import lombok.Data;

import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.ObjLongConsumer;

@Data
public abstract class SQLAutoSaveTask {

    // runs a task every n milliseconds, the platform can plug in its own scheduler
    private static ObjLongConsumer<Runnable> scheduler = (task, period) -> Executors
            .newSingleThreadScheduledExecutor(Thread.ofPlatform().daemon().factory())
            .scheduleAtFixedRate(task, period, period, TimeUnit.MILLISECONDS);

    protected SQLTable table;
    private boolean running;

    public SQLAutoSaveTask(SQLTable table, long delay, TimeUnit timeUnit) {
        this.table = table;
        this.running = true;
        scheduler.accept(() -> {
            if (running) {
                onAutoSaveRun();
            }
        }, timeUnit.toMillis(delay));
    }

    public static void setScheduler(ObjLongConsumer<Runnable> scheduler) {
        SQLAutoSaveTask.scheduler = scheduler;
    }

    public abstract void onAutoSaveRun();

}
