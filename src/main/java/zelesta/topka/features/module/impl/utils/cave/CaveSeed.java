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
    private static final ExecutorService EXECUTOR_SERVICE = Executors.newFixedThreadPool(2, var0 -> {
        int i = ATOMIC_INTEGER.incrementAndGet();
        Thread thread = new Thread(var0, "Zelesta cave seed ground " + i);
        thread.setDaemon(true);
        thread.setPriority(2);
        return thread;
    });
    private static CaveSeed caveSeed;
    public final long seed;
    private final Map<Long, CaveLabels> map = new ConcurrentHashMap<>();
    private final Map<Long, Boolean> map2 = new ConcurrentHashMap<>();
    private final AtomicInteger atomicInteger = new AtomicInteger();

    private CaveSeed(long var1) {
        this.seed = var1;
    }

    public static synchronized CaveSeed of(long var0) {
        if (caveSeed == null || caveSeed.seed != var0) {
            caveSeed = new CaveSeed(var0);
        }

        return caveSeed;
    }

    public byte at(int var1, int var2, int var3) {
        if (var2 >= -64 && var2 < 64) {
            CaveLabels cavelabels = this.map.get(priv_lnf(var1 >> 4, var3 >> 4));
            if (cavelabels == null) {
                return 4;
            } else {
                int i = var1 & 15;
                int j = var2 - -64;
                int k = var3 & 15;
                return (byte)(
                    CaveLabels.get(cavelabels.air, i, j, k)
                        ? 0
                        : (CaveLabels.get(cavelabels.water, i, j, k) ? 2 : (CaveLabels.get(cavelabels.lava, i, j, k) ? 3 : 1))
                );
            }
        } else {
            return 4;
        }
    }

    public static synchronized void release() {
        caveSeed = null;
    }

    public boolean has(int var1, int var2) {
        return this.map.containsKey(priv_lnf(var1, var2));
    }

    public CaveSeed.Chunk chunk(int var1, int var2) {
        CaveLabels cavelabels = this.map.get(priv_lnf(var1, var2));
        return cavelabels == null ? null : new CaveSeed.Chunk(cavelabels);
    }

    public boolean want(int var1, int var2) {
        long i = priv_lnf(var1, var2);
        if (this.map.containsKey(i)) {
            return true;
        } else {
            if (this.map2.putIfAbsent(i, Boolean.TRUE) == null) {
                this.atomicInteger.incrementAndGet();
                EXECUTOR_SERVICE.execute(() -> {
                    try {
                        this.map.put(i, SeedGround.of(this.seed).ground(var1, var2));
                    } catch (RuntimeException var9) {
                        CaveLog.LOGGER.warn("CaveSeed ground of chunk {} {} failed", new Object[]{var1, var2, var9});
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

    private static long priv_lnf(int var0, int var1) {
        return (long)var0 << 32 | (long)var1 & 4294967295L;
    }

    public int waiting() {
        return this.atomicInteger.get();
    }

    @Environment(EnvType.CLIENT)
    public static final class Chunk {
        private final CaveLabels caveLabels;

        private Chunk(CaveLabels var1) {
            this.caveLabels = var1;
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
