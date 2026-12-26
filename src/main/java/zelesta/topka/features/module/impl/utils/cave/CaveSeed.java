package zelesta.topka.features.module.impl.utils.cave;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class CaveSeed {
    public static final byte AIR = 0;
    public static final byte ROCK = 1;
    public static final byte WATER = 2;
    public static final byte LAVA = 3;
    public static final byte UNKNOWN = 4;
    public static final int BASE = -64;
    public static final int TOP = 64;
    private static final int INT_VALUE = 2500;
    private static final AtomicInteger ATOMIC_INTEGER = new AtomicInteger();
    private static final ExecutorService EXECUTOR_SERVICE = Executors.newFixedThreadPool(2, action -> {
        int i = ATOMIC_INTEGER.incrementAndGet();
        Thread thread = new Thread(action, "Zelesta cave seed ground " + i);
        thread.setDaemon(true);
        thread.setPriority(2);
        return thread;
    });
    private static CaveSeed caveSeed;
    public final long seed;
    private final Map<Long, CaveLabels> map = new ConcurrentHashMap<>();
    private final Map<Long, Boolean> map2 = new ConcurrentHashMap<>();
    private final AtomicInteger atomicInteger = new AtomicInteger();

    private CaveSeed(long seed) {
        this.seed = seed;
    }

    public static synchronized CaveSeed of(long seed) {
        if (caveSeed == null || caveSeed.seed != seed) {
            caveSeed = new CaveSeed(seed);
        }

        return caveSeed;
    }

    public byte at(int var1, int var2, int var3) {
        if (var2 >= -64 && var2 < 64) {
            CaveLabels caveLabels = this.map.get(chunkKey(var1 >> 4, var3 >> 4));
            if (caveLabels == null) {
                return 4;
            } else {
                int i = var1 & 15;
                int j = var2 - -64;
                int k = var3 & 15;
                return (byte)(
                    CaveLabels.get(caveLabels.air, i, j, k)
                        ? 0
                        : (CaveLabels.get(caveLabels.water, i, j, k) ? 2 : (CaveLabels.get(caveLabels.lava, i, j, k) ? 3 : 1))
                );
            }
        } else {
            return 4;
        }
    }

    public static synchronized void release() {
        caveSeed = null;
    }

    public boolean has(int cx, int cz) {
        return this.map.containsKey(chunkKey(cx, cz));
    }

    public CaveSeed.Chunk chunk(int cx, int cz) {
        CaveLabels caveLabels = this.map.get(chunkKey(cx, cz));
        return caveLabels == null ? null : new CaveSeed.Chunk(caveLabels);
    }

    public boolean want(int cx, int cz) {
        long i = chunkKey(cx, cz);
        if (this.map.containsKey(i)) {
            return true;
        } else {
            if (this.map2.putIfAbsent(i, Boolean.TRUE) == null) {
                this.atomicInteger.incrementAndGet();
                EXECUTOR_SERVICE.execute(() -> {
                    try {
                        this.map.put(i, SeedGround.of(this.seed).ground(cx, cz));
                    } catch (RuntimeException runtimeException) {
                        CaveLog.LOGGER.warn("CaveSeed ground of chunk {} {} failed", new Object[]{cx, cz, runtimeException});
                    } finally {
                        this.atomicInteger.decrementAndGet();
                    }
                });
            }

            return false;
        }
    }

    public int want(int var1, int var2, int var3) {
        int i = 0;

        for (int j = 0; j <= var3; j++) {
            for (int k = -j; k <= j; k++) {
                for (int l = -j; l <= j; l++) {
                    if (Math.max(Math.abs(k), Math.abs(l)) == j && !this.want(var1 + k, var2 + l)) {
                        i++;
                    }
                }
            }
        }

        if (this.map.size() > 2500) {
            this.map.keySet().removeIf(var3xx -> Math.abs((int)(var3xx >> 32) - var1) > var3 + 10 || Math.abs((int)var3xx.longValue() - var2) > var3 + 10);
            this.map2.keySet().retainAll(this.map.keySet());
        }

        return i;
    }

    public static List<CaveSeed.Dug> dug() {
        return CaveAnalyzer.dug();
    }

    public int surface(int var1, int var2) {
        return SeedGround.of(this.seed).surface(var1, var2);
    }

    public static Long seedHere() {
        return CaveAnalyzer.seedHere();
    }

    private static long chunkKey(int cx, int cz) {
        return (long)cx << 32 | (long)cz & 4294967295L;
    }

    public int waiting() {
        return this.atomicInteger.get();
    }

    @Environment(EnvType.CLIENT)
    public static final class Chunk {
        private final CaveLabels caveLabels;

        private Chunk(CaveLabels caveLabels) {
            this.caveLabels = caveLabels;
        }

        public byte at(int var1, int var2, int var3) {
            if (var2 >= -64 && var2 < 64) {
                int i = var2 - -64;
                return (byte)(
                    CaveLabels.get(this.caveLabels.air, var1, i, var3)
                        ? 0
                        : (CaveLabels.get(this.caveLabels.water, var1, i, var3) ? 2 : (CaveLabels.get(this.caveLabels.lava, var1, i, var3) ? 3 : 1))
                );
            } else {
                return 4;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Dug(boolean tunnel, boolean drill, boolean shaft, double[] x, double[] y, double[] z, double blocks) {
    }
}
