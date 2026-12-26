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

    public GroundWorkers(Runnable var1) {
        this.runnable = var1;
    }

    public GroundWorkers.Data_lu next() {
        return this.concurrentLinkedQueue.poll();
    }

    public void make(SeedGround var1, int var2, int var3) {
        this.linkedBlockingQueue.add(new GroundWorkers.Data_ku(var1, var2, var3));
    }

    public void start() {
        for (int i = 0; i < CREW; i++) {
            Thread[] athread = this.threads;
            Runnable runnablex = this::priv_end;
            int j = i + 1;
            athread[i] = new Thread(runnablex, "Zelesta Cave Analyzer ground " + j);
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

    private void priv_end() {
        while (!this.flag) {
            GroundWorkers.Data_ku groundworkers$data_ku;
            try {
                groundworkers$data_ku = this.linkedBlockingQueue.take();
            } catch (InterruptedException var6) {
                return;
            }

            long i = System.nanoTime();
            CaveLabels cavelabels = null;

            try {
                cavelabels = groundworkers$data_ku.world.ground(groundworkers$data_ku.cx, groundworkers$data_ku.cz);
            } catch (Throwable var7) {
                if (!this.flag2) {
                    this.flag2 = true;
                    CaveLog.LOGGER
                        .error("Cave Analyzer could not make the ground of chunk {} {}", new Object[]{groundworkers$data_ku.cx, groundworkers$data_ku.cz, var7});
                }
            }

            this.concurrentLinkedQueue
                .add(
                    new GroundWorkers.Data_lu(
                        groundworkers$data_ku.world, groundworkers$data_ku.cx, groundworkers$data_ku.cz, cavelabels, System.nanoTime() - i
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
