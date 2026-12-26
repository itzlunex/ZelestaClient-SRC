package zelesta.topka.features.module.impl.utils.cave;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.LinkedBlockingQueue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class GroundWorkers {
    public static final int CREW = Math.clamp((long)(Runtime.getRuntime().availableProcessors() / 4), 1, 3);
    public static final int AHEAD = CREW * 3;
    private final LinkedBlockingQueue<GroundWorkers.Data_ku> linkedBlockingQueue = new LinkedBlockingQueue<>();
    private final ConcurrentLinkedQueue<GroundWorkers.Data_lu> concurrentLinkedQueue = new ConcurrentLinkedQueue<>();
    private final Runnable runnable;
    private final Thread[] threads = new Thread[CREW];
    private volatile boolean flag;
    private volatile boolean flag2;

    public GroundWorkers(Runnable action) {
        this.runnable = action;
    }

    public GroundWorkers.Data_lu next() {
        return this.concurrentLinkedQueue.poll();
    }

    public void make(SeedGround world, int cx, int cz) {
        this.linkedBlockingQueue.add(new GroundWorkers.Data_ku(world, cx, cz));
    }

    public void start() {
        for (int i = 0; i < CREW; i++) {
            Thread[] threads = this.threads;
            Runnable action = this::runWorker;
            int j = i + 1;
            threads[i] = new Thread(action, "Zelesta Cave Analyzer ground " + j);
            this.threads[i].setDaemon(true);
            this.threads[i].setPriority(1);
            this.threads[i].start();
        }
    }

    public void stop() {
        this.flag = true;
        this.linkedBlockingQueue.clear();

        for (Thread thread : this.threads) {
            if (thread != null) {
                thread.interrupt();
            }
        }
    }

    public void forget() {
        this.linkedBlockingQueue.clear();
    }

    private void runWorker() {
        while (!this.flag) {
            GroundWorkers.Data_ku data;
            try {
                data = this.linkedBlockingQueue.take();
            } catch (InterruptedException interruptedException) {
                return;
            }

            long now = System.nanoTime();
            CaveLabels ground = null;

            try {
                ground = data.world.ground(data.cx, data.cz);
            } catch (Throwable throwable) {
                if (!this.flag2) {
                    this.flag2 = true;
                    CaveLog.LOGGER
                        .error("Cave Analyzer could not make the ground of chunk {} {}", new Object[]{data.cx, data.cz, throwable});
                }
            }

            this.concurrentLinkedQueue
                .add(
                    new GroundWorkers.Data_lu(
                        data.world, data.cx, data.cz, ground, System.nanoTime() - now
                    )
                );
            this.runnable.run();
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ku(SeedGround world, int cx, int cz) {
    }

    @Environment(EnvType.CLIENT)
    public static record Data_lu(SeedGround world, int cx, int cz, CaveLabels ground, long nanos) {
    }
}
