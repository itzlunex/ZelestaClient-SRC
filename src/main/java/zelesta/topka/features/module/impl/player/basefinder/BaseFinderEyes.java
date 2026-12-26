package zelesta.topka.features.module.impl.player.basefinder;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.PalettedContainer;
import net.minecraft.client.world.ClientWorld;
import zelesta.topka.features.module.impl.utils.cave.BlockTypes;
import zelesta.topka.features.module.impl.utils.cave.ChunkSet;

@Environment(EnvType.CLIENT)
public final class BaseFinderEyes {
    private static final double DOUBLE_VALUE = 26.0;
    private static final double DOUBLE_VALUE_2 = 60.0;
    private static final int INT_VALUE = 130;
    private static final ExecutorService EXECUTOR_SERVICE = Executors.newSingleThreadExecutor(var0 -> {
        Thread thread = new Thread(var0, "Zelesta base finder eyes");
        thread.setDaemon(true);
        thread.setPriority(3);
        return thread;
    });
    public final SpawnerScan spawners = new SpawnerScan();
    private final Map<Long, BaseSites.With> map = new HashMap<>();
    private final Map<Long, Boolean> map2 = new ConcurrentHashMap<>();
    private final ConcurrentLinkedQueue<List<ChunkSet.Data_ri>> concurrentLinkedQueue = new ConcurrentLinkedQueue<>();
    private volatile boolean flag;
    private volatile int completed;
    private volatile List<BaseSites.Site> sites = List.of();
    private volatile double radius = 26.0;
    private final double[] doubleValues = new double[32];
    private final double[] doubleValues2 = new double[32];
    private volatile int intValue;
    private volatile boolean flag2;
    private int intValue2 = -64;
    private int intValue3;
    private int intValue4;

    public double radius() {
        return this.radius;
    }

    public double ground() {
        return (double)this.map2.size() / 16.0;
    }

    public void stop() {
        this.flag2 = true;
    }

    public List<BaseSites.Site> sites() {
        return this.sites;
    }

    public int completed() {
        return this.completed;
    }

    public boolean drain(ChunkSet var1) {
        boolean flagx = false;

        List<ChunkSet.Data_ri> list;
        while ((list = this.concurrentLinkedQueue.poll()) != null) {
            flagx = true;

            for (ChunkSet.Data_ri chunkset$data_ri : list) {
                var1.add(chunkset$data_ri);
            }
        }

        return flagx;
    }

    public boolean hidden() {
        return this.radius < 45.0;
    }

    public String describe() {
        StringBuilder stringbuilder = new StringBuilder();

        for (BaseSites.Site basesites$site : this.sites.subList(0, Math.min(4, this.sites.size()))) {
            stringbuilder.append(
                String.format(
                    Locale.ROOT,
                    " [%.0f %.0f %.0f score %.1f %s]",
                    basesites$site.x(),
                    basesites$site.y(),
                    basesites$site.z(),
                    basesites$site.score(),
                    basesites$site.words()
                )
            );
        }

        return String.format(
            Locale.ROOT, "radius %.1f, %.1f chunks looked at, sites%s", this.radius, this.ground(), stringbuilder.isEmpty() ? " none" : stringbuilder
        );
    }

    private List<BaseFinderEyes.Data_pl> priv_aagw(ClientWorld var1) {
        HashMap hashmap = new HashMap();
        List<SpawnerScan.All> list = this.spawners.all(SpawnerScan.Kind.OWN);
        list.addAll(this.spawners.all(SpawnerScan.Kind.DOUBT));

        for (SpawnerScan.All spawnerscan$all : list) {
            for (int i = 0; i < 27 && hashmap.size() < 130 && spawnerscan$all.y() >= -16; i++) {
                int j = (spawnerscan$all.x() >> 4) + i % 3 - 1;
                int k = (spawnerscan$all.y() >> 4) + i / 9 - 1;
                int l = (spawnerscan$all.z() >> 4) + i / 3 % 3 - 1;
                long i1 = BaseSites.key(j, k, l);
                WorldChunk worldchunk = k >= 0 && k <= var1.getTopSectionCoord() && !hashmap.containsKey(i1) ? var1.getChunkManager().getWorldChunk(j, l, false) : null;
                if (worldchunk != null && !worldchunk.isEmpty()) {
                    hashmap.put(i1, new BaseFinderEyes.Data_pl(j, k, l, worldchunk.getSection(worldchunk.sectionCoordToIndex(k)).getBlockStateContainer().copy()));
                }
            }
        }

        return List.copyOf(hashmap.values());
    }

    public double sure() {
        return this.hidden() ? 21.0 : 1000000.0;
    }

    private void priv_bbgw(List<BaseFinderEyes.Data_qx> var1, List<BaseFinderEyes.Data_pl> var2, Vec3d var3, ChunkRect var4, BaseSites.Callback_ra var5) {
        BlockTypes blocktypes = BlockTypes.get();
        BaseKind[] abasekind = BaseKind.values();
        int i = BaseKind.SPAWNER.ordinal();

        for (BaseFinderEyes.Data_pl basefindereyes$data_pl : var2) {
            BaseSites.With basesites$with = new BaseSites.With();

            for (int j = 0; j < 4096; j++) {
                int k = j & 15;
                int l = j >> 4 & 15;
                int i1 = j >> 8;
                byte b0 = blocktypes.evidence[Block.getRawIdFromState((BlockState)basefindereyes$data_pl.states.get(k, i1, l))];
                if (b0 == i) {
                    this.spawners.bare((basefindereyes$data_pl.sx << 4) + k, (basefindereyes$data_pl.sy << 4) + i1, (basefindereyes$data_pl.sz << 4) + l, var4);
                } else if (b0 != 0) {
                    basesites$with.add(
                        abasekind[b0], (basefindereyes$data_pl.sx << 4) + k, (basefindereyes$data_pl.sy << 4) + i1, (basefindereyes$data_pl.sz << 4) + l
                    );
                }
            }

            this.map.put(BaseSites.key(basefindereyes$data_pl.sx, basefindereyes$data_pl.sy, basefindereyes$data_pl.sz), basesites$with);
        }

        byte[] abyte = new byte[64];
        double d4 = this.sure();
        ArrayList arraylist = new ArrayList();

        for (int j4 = 0; j4 < this.doubleValues2.length; j4++) {
            this.doubleValues2[j4] = this.doubleValues2[j4] * 0.8;
            this.doubleValues[j4] = this.doubleValues[j4] * 0.8;
        }

        for (BaseFinderEyes.Data_qx basefindereyes$data_qx : var1) {
            for (int k4 = 0; k4 < 4; k4++) {
                PalettedContainer palettedcontainer = basefindereyes$data_qx.sections[k4];
                long j1 = 0L;
                BaseSites.With basesites$with1 = new BaseSites.With();
                int k1 = basefindereyes$data_qx.cx << 4;
                int l1 = -64 + k4 * 16;
                int i2 = basefindereyes$data_qx.cz << 4;

                for (int j2 = 0; j2 < 4; j2++) {
                    for (int k2 = 0; k2 < 4; k2++) {
                        for (int l2 = 0; l2 < 4; l2++) {
                            double d0 = (double)(k1 + l2 * 4 + 2) - var3.x;
                            double d1 = (double)(l1 + j2 * 4 + 2) - var3.y;
                            double d2 = (double)(i2 + k2 * 4 + 2) - var3.z;
                            double d3 = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
                            boolean flagx = false;
                            boolean flag1 = palettedcontainer == null;
                            boolean flag2x = palettedcontainer != null;
                            if (palettedcontainer != null) {
                                for (int i3 = 0; i3 < 64; i3++) {
                                    int j3 = l2 * 4 + (i3 & 3);
                                    int k3 = k2 * 4 + (i3 >> 2 & 3);
                                    int l3 = j2 * 4 + (i3 >> 4);
                                    int i4 = Block.getRawIdFromState((BlockState)palettedcontainer.get(j3, l3, k3));
                                    byte b1 = blocktypes.space[i4];
                                    abyte[i3] = b1;
                                    flag1 |= b1 == 0;
                                    flag2x &= b1 == 1 && blocktypes.evidence[i4] == 0;
                                    if (i4 != 0) {
                                        flagx |= b1 != 0 || blocktypes.evidence[i4] != 0;
                                        if (blocktypes.evidence[i4] == i) {
                                            this.spawners.bare(k1 + j3, l1 + l3, i2 + k3, var4);
                                        } else if (blocktypes.evidence[i4] != 0) {
                                            basesites$with1.add(abasekind[blocktypes.evidence[i4]], k1 + j3, l1 + l3, i2 + k3);
                                        }
                                    }
                                }
                            }

                            int i5 = (int)(d3 / 2.0);
                            if (i5 < this.doubleValues2.length) {
                                this.doubleValues2[i5]++;
                                this.doubleValues[i5] = this.doubleValues[i5] + (flagx ? 1.0 : 0.0);
                            }

                            if (l1 >= this.intValue2
                                && (d3 <= Math.min(21.0, this.radius) || flagx && !flag2x || this.intValue == -1 && flagx && d3 <= this.radius - 3.0)) {
                                j1 |= ChunkSet.bit(l2, j2, k2);
                            }
                        }
                    }
                }

                long l4 = BaseSites.key(basefindereyes$data_qx.cx, l1 >> 4, basefindereyes$data_qx.cz);
                if (j1 != 0L) {
                    arraylist.add(new ChunkSet.Data_ri(basefindereyes$data_qx.cx, l1 >> 4, basefindereyes$data_qx.cz, j1));
                }

                BaseSites.With basesites$with2 = this.map.get(l4);
                if (basesites$with1.empty() || basesites$with2 != null && !(basesites$with1.weight() >= basesites$with2.weight() * 0.98)) {
                    if (basesites$with2 != null
                        && basesites$with2.weight() > 0.0
                        && basesites$with1.weight() < basesites$with2.weight() * 0.5
                        && Math.hypot((double)(k1 + 8) - var3.x, (double)(i2 + 8) - var3.z) < 10.0
                        && Math.abs((double)(l1 + 8) - var3.y) < 10.0) {
                        this.map.put(l4, basesites$with1);
                    }
                } else {
                    this.map.put(l4, basesites$with1);
                }
            }
        }

        if (var3.y < 12.0) {
            this.priv_agx();
        }

        this.sites = BaseSites.sites(this.spawners.with(this.map), var5);
        if (!this.flag2 && !arraylist.isEmpty()) {
            this.concurrentLinkedQueue.add(arraylist);
        }

        this.completed++;
    }

    private void priv_agx() {
        double[] adouble = furthest(this.doubleValues2, this.doubleValues, 6.0, 0.6);
        double d0 = adouble[0];
        if (!(d0 < 0.0)) {
            int i = this.intValue;
            if (adouble[1] > 0.0) {
                this.intValue = -1;
            }

            if (i != this.intValue && this.intValue4++ < 8) {
                PrintStream printstream = System.out;
                long j = Math.round(adouble[1]);
                printstream.println("[zelesta] Auto Base Finder: the server sends air for what it hides, from " + j + " blocks on");
            }

            double d1 = Math.max(14.0, Math.min(60.0, d0));
            this.radius = this.radius + (d1 - this.radius) * 0.35;
        }
    }

    public static double[] furthest(double[] var0, double[] var1, double var2, double var4) {
        double d0 = -1.0;
        double d1 = -1.0;
        double d2 = 0.0;

        for (int i = 5; i < var0.length - 1; i++) {
            double d3 = var0[i - 1] + var0[i] + var0[i + 1];
            double d4 = var1[i - 1] + var1[i] + var1[i + 1];
            d2 += var0[i];
            if (!(d3 < var2)) {
                if (d4 / d3 < var4) {
                    d1 = (double)i * 2.0 + 1.0;
                    break;
                }

                d0 = (double)i * 2.0 + 1.0;
            }
        }

        return new double[]{d0, d1, d2};
    }

    public void look(ClientWorld var1, Vec3d var2, ChunkRect var3, BaseSites.Callback_ra var4) {
        if (!this.flag && !this.flag2) {
            int i = (int)Math.floor(var2.x) >> 4;
            int j = (int)Math.floor(var2.z) >> 4;
            this.intValue2 = var1.getBottomY();
            this.spawners.look(var1, var2, this.sure(), var3);
            List list = var4 == null && this.intValue3++ % 3 == 0 ? this.priv_aagw(var1) : List.of();
            boolean flagx = var2.y <= 40.0;
            if (flagx || !list.isEmpty() || !this.sites.isEmpty()) {
                int k = Math.min(4, -this.intValue2 / 16);
                ArrayList arraylist = new ArrayList();

                for (int l = -3; flagx && l <= 3; l++) {
                    for (int i1 = -3; i1 <= 3; i1++) {
                        WorldChunk worldchunk = var1.getChunkManager().getWorldChunk(i + l, j + i1, false);
                        if (worldchunk != null && !worldchunk.isEmpty()) {
                            PalettedContainer[] apalettedcontainer = new PalettedContainer[4];
                            boolean flag1 = false;

                            for (int j1 = 0; j1 < k; j1++) {
                                ChunkSection chunksection = worldchunk.getSection(worldchunk.getSectionIndex(this.intValue2 + j1 * 16));
                                if (!chunksection.isEmpty()) {
                                    apalettedcontainer[j1 + 4 - k] = chunksection.getBlockStateContainer().copy();
                                    flag1 = true;
                                }
                            }

                            if (flag1 || Math.max(Math.abs(l), Math.abs(i1)) <= 1) {
                                arraylist.add(new BaseFinderEyes.Data_qx(i + l, j + i1, apalettedcontainer));
                            }
                        }
                    }
                }

                this.flag = true;
                EXECUTOR_SERVICE.execute(() -> {
                    try {
                        this.priv_bbgw(arraylist, list, var2, var3, var4);
                    } catch (RuntimeException var12x) {
                        PrintStream printstream = System.err;
                        String s = String.valueOf(var12x);
                        printstream.println("[zelesta] Auto Base Finder could not read the ground: " + s);
                    } finally {
                        this.flag = false;
                    }
                });
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_pl(int sx, int sy, int sz, PalettedContainer<BlockState> states) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_qx(int cx, int cz, PalettedContainer<BlockState>[] sections) {
    }
}
