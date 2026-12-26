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
    private static final ExecutorService EXECUTOR_SERVICE = Executors.newSingleThreadExecutor(action -> {
        Thread thread = new Thread(action, "Zelesta base finder eyes");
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
    private int bottomY = -64;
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

    public boolean drain(ChunkSet chunkSet) {
        boolean flagx = false;

        List<ChunkSet.Data_ri> list;
        while ((list = this.concurrentLinkedQueue.poll()) != null) {
            flagx = true;

            for (ChunkSet.Data_ri data : list) {
                chunkSet.add(data);
            }
        }

        return flagx;
    }

    public boolean hidden() {
        return this.radius < 45.0;
    }

    public String describe() {
        StringBuilder builder = new StringBuilder();

        for (BaseSites.Site site : this.sites.subList(0, Math.min(4, this.sites.size()))) {
            builder.append(
                String.format(
                    Locale.ROOT,
                    " [%.0f %.0f %.0f score %.1f %s]",
                    site.x(),
                    site.y(),
                    site.z(),
                    site.score(),
                    site.words()
                )
            );
        }

        return String.format(
            Locale.ROOT, "radius %.1f, %.1f chunks looked at, sites%s", this.radius, this.ground(), builder.isEmpty() ? " none" : builder
        );
    }

    private List<BaseFinderEyes.Data_pl> blockEntitiesByChunk(ClientWorld world) {
        HashMap map = new HashMap();
        List<SpawnerScan.All> list = this.spawners.all(SpawnerScan.Kind.OWN);
        list.addAll(this.spawners.all(SpawnerScan.Kind.DOUBT));

        for (SpawnerScan.All all : list) {
            for (int i = 0; i < 27 && map.size() < 130 && all.y() >= -16; i++) {
                int sx = (all.x() >> 4) + i % 3 - 1;
                int sy = (all.y() >> 4) + i / 9 - 1;
                int sz = (all.z() >> 4) + i / 3 % 3 - 1;
                long i1 = BaseSites.key(sx, sy, sz);
                WorldChunk worldChunk = sy >= 0 && sy <= world.getTopSectionCoord() && !map.containsKey(i1) ? world.getChunkManager().getWorldChunk(sx, sz, false) : null;
                if (worldChunk != null && !worldChunk.isEmpty()) {
                    map.put(i1, new BaseFinderEyes.Data_pl(sx, sy, sz, worldChunk.getSection(worldChunk.sectionCoordToIndex(sy)).getBlockStateContainer().copy()));
                }
            }
        }

        return List.copyOf(map.values());
    }

    public double sure() {
        return this.hidden() ? 21.0 : 1000000.0;
    }

    private void collectFindings(List<BaseFinderEyes.Data_qx> list, List<BaseFinderEyes.Data_pl> list2, Vec3d entityPos, ChunkRect chunkRect, BaseSites.Callback_ra callback) {
        BlockTypes blockTypes = BlockTypes.get();
        BaseKind[] baseKinds = BaseKind.values();
        int i = BaseKind.SPAWNER.ordinal();

        for (BaseFinderEyes.Data_pl data : list2) {
            BaseSites.With with = new BaseSites.With();

            for (int j = 0; j < 4096; j++) {
                int k = j & 15;
                int l = j >> 4 & 15;
                int i1 = j >> 8;
                byte b0 = blockTypes.evidence[Block.getRawIdFromState((BlockState)data.states.get(k, i1, l))];
                if (b0 == i) {
                    this.spawners.bare((data.sx << 4) + k, (data.sy << 4) + i1, (data.sz << 4) + l, chunkRect);
                } else if (b0 != 0) {
                    with.add(
                        baseKinds[b0], (data.sx << 4) + k, (data.sy << 4) + i1, (data.sz << 4) + l
                    );
                }
            }

            this.map.put(BaseSites.key(data.sx, data.sy, data.sz), with);
        }

        byte[] abyte = new byte[64];
        double sure = this.sure();
        ArrayList list3 = new ArrayList();

        for (int j4 = 0; j4 < this.doubleValues2.length; j4++) {
            this.doubleValues2[j4] = this.doubleValues2[j4] * 0.8;
            this.doubleValues[j4] = this.doubleValues[j4] * 0.8;
        }

        for (BaseFinderEyes.Data_qx data : list) {
            for (int k4 = 0; k4 < 4; k4++) {
                PalettedContainer section = data.sections[k4];
                long cubes = 0L;
                BaseSites.With with = new BaseSites.With();
                int k1 = data.cx << 4;
                int l1 = -64 + k4 * 16;
                int i2 = data.cz << 4;

                for (int j2 = 0; j2 < 4; j2++) {
                    for (int k2 = 0; k2 < 4; k2++) {
                        for (int l2 = 0; l2 < 4; l2++) {
                            double d0 = (double)(k1 + l2 * 4 + 2) - entityPos.x;
                            double d1 = (double)(l1 + j2 * 4 + 2) - entityPos.y;
                            double d2 = (double)(i2 + k2 * 4 + 2) - entityPos.z;
                            double length = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
                            boolean flagx = false;
                            boolean flag1 = section == null;
                            boolean flag2x = section != null;
                            if (section != null) {
                                for (int i3 = 0; i3 < 64; i3++) {
                                    int j3 = l2 * 4 + (i3 & 3);
                                    int k3 = k2 * 4 + (i3 >> 2 & 3);
                                    int l3 = j2 * 4 + (i3 >> 4);
                                    int rawIdFromState = Block.getRawIdFromState((BlockState)section.get(j3, l3, k3));
                                    byte b1 = blockTypes.space[rawIdFromState];
                                    abyte[i3] = b1;
                                    flag1 |= b1 == 0;
                                    flag2x &= b1 == 1 && blockTypes.evidence[rawIdFromState] == 0;
                                    if (rawIdFromState != 0) {
                                        flagx |= b1 != 0 || blockTypes.evidence[rawIdFromState] != 0;
                                        if (blockTypes.evidence[rawIdFromState] == i) {
                                            this.spawners.bare(k1 + j3, l1 + l3, i2 + k3, chunkRect);
                                        } else if (blockTypes.evidence[rawIdFromState] != 0) {
                                            with.add(baseKinds[blockTypes.evidence[rawIdFromState]], k1 + j3, l1 + l3, i2 + k3);
                                        }
                                    }
                                }
                            }

                            int halfLength = (int)(length / 2.0);
                            if (halfLength < this.doubleValues2.length) {
                                this.doubleValues2[halfLength]++;
                                this.doubleValues[halfLength] = this.doubleValues[halfLength] + (flagx ? 1.0 : 0.0);
                            }

                            if (l1 >= this.bottomY
                                && (length <= Math.min(21.0, this.radius) || flagx && !flag2x || this.intValue == -1 && flagx && length <= this.radius - 3.0)) {
                                cubes |= ChunkSet.bit(l2, j2, k2);
                            }
                        }
                    }
                }

                long l4 = BaseSites.key(data.cx, l1 >> 4, data.cz);
                if (cubes != 0L) {
                    list3.add(new ChunkSet.Data_ri(data.cx, l1 >> 4, data.cz, cubes));
                }

                BaseSites.With with2 = this.map.get(l4);
                if (with.empty() || with2 != null && !(with.weight() >= with2.weight() * 0.98)) {
                    if (with2 != null
                        && with2.weight() > 0.0
                        && with.weight() < with2.weight() * 0.5
                        && Math.hypot((double)(k1 + 8) - entityPos.x, (double)(i2 + 8) - entityPos.z) < 10.0
                        && Math.abs((double)(l1 + 8) - entityPos.y) < 10.0) {
                        this.map.put(l4, with);
                    }
                } else {
                    this.map.put(l4, with);
                }
            }
        }

        if (entityPos.y < 12.0) {
            this.updateOrigin();
        }

        this.sites = BaseSites.sites(this.spawners.with(this.map), callback);
        if (!this.flag2 && !list3.isEmpty()) {
            this.concurrentLinkedQueue.add(list3);
        }

        this.completed++;
    }

    private void updateOrigin() {
        double[] adouble = furthest(this.doubleValues2, this.doubleValues, 6.0, 0.6);
        double d0 = adouble[0];
        if (!(d0 < 0.0)) {
            int i = this.intValue;
            if (adouble[1] > 0.0) {
                this.intValue = -1;
            }

            if (i != this.intValue && this.intValue4++ < 8) {
                PrintStream out = System.out;
                long j = Math.round(adouble[1]);
                out.println("[zelesta] Auto Base Finder: the server sends air for what it hides, from " + j + " blocks on");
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

    public void look(ClientWorld world, Vec3d entityPos, ChunkRect chunkRect, BaseSites.Callback_ra callback) {
        if (!this.flag && !this.flag2) {
            int i = (int)Math.floor(entityPos.x) >> 4;
            int j = (int)Math.floor(entityPos.z) >> 4;
            this.bottomY = world.getBottomY();
            this.spawners.look(world, entityPos, this.sure(), chunkRect);
            List list = callback == null && this.intValue3++ % 3 == 0 ? this.blockEntitiesByChunk(world) : List.of();
            boolean flagx = entityPos.y <= 40.0;
            if (flagx || !list.isEmpty() || !this.sites.isEmpty()) {
                int k = Math.min(4, -this.bottomY / 16);
                ArrayList list2 = new ArrayList();

                for (int l = -3; flagx && l <= 3; l++) {
                    for (int i1 = -3; i1 <= 3; i1++) {
                        WorldChunk worldChunk = world.getChunkManager().getWorldChunk(i + l, j + i1, false);
                        if (worldChunk != null && !worldChunk.isEmpty()) {
                            PalettedContainer[] sections = new PalettedContainer[4];
                            boolean flag1 = false;

                            for (int j1 = 0; j1 < k; j1++) {
                                ChunkSection section = worldChunk.getSection(worldChunk.getSectionIndex(this.bottomY + j1 * 16));
                                if (!section.isEmpty()) {
                                    sections[j1 + 4 - k] = section.getBlockStateContainer().copy();
                                    flag1 = true;
                                }
                            }

                            if (flag1 || Math.max(Math.abs(l), Math.abs(i1)) <= 1) {
                                list2.add(new BaseFinderEyes.Data_qx(i + l, j + i1, sections));
                            }
                        }
                    }
                }

                this.flag = true;
                EXECUTOR_SERVICE.execute(() -> {
                    try {
                        this.collectFindings(list2, list, entityPos, chunkRect, callback);
                    } catch (RuntimeException runtimeException) {
                        PrintStream err = System.err;
                        String s = String.valueOf(runtimeException);
                        err.println("[zelesta] Auto Base Finder could not read the ground: " + s);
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
