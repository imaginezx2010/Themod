package dev.thamod.combo;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;

/**
 * Runs an action after a delay shorter than a tick.
 * The timer thread only waits. The action itself always runs on the client thread.
 */
final class ComboScheduler {
    private final ScheduledExecutorService timer = Executors.newSingleThreadScheduledExecutor(task -> {
        Thread thread = new Thread(task, "Tha Mod timer");
        thread.setDaemon(true);
        return thread;
    });

    /** Must be called on the client thread. A delay of zero runs immediately. */
    void after(Minecraft client, int delayMs, Runnable action) {
        if (delayMs <= 0) {
            action.run();
            return;
        }
        timer.schedule(() -> client.execute(action), delayMs, TimeUnit.MILLISECONDS);
    }
}
