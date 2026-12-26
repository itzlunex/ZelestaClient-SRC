package zelesta.topka.features.module.impl.utils.cave;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.ChunkPos;

@Environment(EnvType.CLIENT)
public final class CaveWorker implements Runnable {
    public static final int DIG_RADIUS = 8;
    private static final long LONG_VALUE = 600000000L;
    private static final long LONG_VALUE_2 = 2000000000L;
    private static final long LONG_VALUE_3 = 300000000L;
    private static final long LONG_VALUE_4 = 4000000000L;
    public static final int KEEP = 14;
    private final Object field = new Object();
    private boolean flag;
    private final ConcurrentLinkedQueue<BlockKinds.Take> concurrentLinkedQueue = new ConcurrentLinkedQueue<>();
    private volatile CaveWorker.Data_mr dataMr;
    private volatile int[] intValues;
    private volatile CaveWorker.Data_ms dataMs;
    private volatile boolean flag2;
    private volatile int intValue = 3000;
    private volatile int intValue2;
    private volatile int intValue3;
    private volatile int intValue4;
    private volatile boolean flag3;
    private volatile int intValue5;
    private CaveWorker.Data_mr dataMr2;
    private SeedGround seedGround;
    private Long longValue;
    private CaveWorker.Seed seed = CaveWorker.Seed.NONE;
    private final Long2ObjectOpenHashMap<CaveLabels> long2ObjectOpenHashMap = new Long2ObjectOpenHashMap();
    private final Long2ObjectOpenHashMap<CaveLabels> long2ObjectOpenHashMap2 = new Long2ObjectOpenHashMap();
    private final Long2ObjectOpenHashMap<ChunkLayers> long2ObjectOpenHashMap3 = new Long2ObjectOpenHashMap();
    private final LongOpenHashSet longOpenHashSet = new LongOpenHashSet();
    private final BlockKinds.Inner_pz innerPz = new BlockKinds.Inner_pz();
    private final ChunkLayers.Inner_lt innerLt = new ChunkLayers.Inner_lt();
    private final LightFlags.Inner_no innerNo = new LightFlags.Inner_no();
    private final TunnelStretches tunnelStretches = new TunnelStretches();
    private final TunnelFinder tunnelFinder = new TunnelFinder();
    private OpenSpace openSpace;
    private DugRooms dugRooms;
    private int[] intValues2 = new int[0];
    private int intValue6 = -1;
    private int intValue7;
    private final GroundWorkers groundWorkers = new GroundWorkers(this::priv_xni);
    private final LongOpenHashSet longOpenHashSet2 = new LongOpenHashSet();
    private boolean flag4;
    private boolean flag5;
    private boolean flag6;
    private boolean flag7;
    private long longValue2;
    private long longValue3;
    private long longValue4;
    private List<DugRooms.Cave> list = List.of();
    private List<TunnelStretches.Tunnel> list2 = List.of();
    private List<TunnelFinder.Room> list3 = List.of();
    private int intValue8;
    private int intValue9;
    private final CaveLabels[] caveLabelss = new CaveLabels[9];
    private boolean flag8;
    private String text;
    public volatile long groundNanos;
    public volatile long cellNanos;
    public volatile long digNanos;
    public volatile long showNanos;
    public volatile int grounds;
    public volatile int digCount;
    public volatile int shows;
    private final OpenSpace.Callback_rl callbackRl = new OpenSpace.Callback_rl() {
        @Override
        public CaveLabels seed(int var1, int var2) {
            return (CaveLabels)CaveWorker.this.long2ObjectOpenHashMap.get(ChunkPos.toLong(var1, var2));
        }

        @Override
        public CaveLabels server(int var1, int var2) {
            return (CaveLabels)CaveWorker.this.long2ObjectOpenHashMap2.get(ChunkPos.toLong(var1, var2));
        }
    };

    @Override
    public void run() {
        while (!this.flag2) {
            boolean flagx;
            try {
                flagx = this.priv_eni();
            } catch (Throwable var7) {
                flagx = false;
                String s = var7.toString();
                if (!s.equals(this.text)) {
                    this.text = s;
                    CaveLog.LOGGER.error("Cave Analyzer failed", var7);
                }
            }

            if (!flagx) {
                synchronized (this.field) {
                    try {
                        if (!this.flag) {
                            this.field.wait(!this.flag6 && !this.flag5 ? 250L : 60L);
                        }
                    } catch (InterruptedException var5) {
                        return;
                    }

                    this.flag = false;
                }
            }
        }
    }

    public CaveWorker.Data_ms result() {
        CaveWorker.Data_ms caveworker$data_ms = this.dataMs;
        if (caveworker$data_ms != null) {
            this.dataMs = null;
        }

        return caveworker$data_ms;
    }

    public void start() {
        Thread thread = new Thread(this, "Zelesta Cave Analyzer");
        thread.setDaemon(true);
        thread.setPriority(1);
        thread.start();
        this.groundWorkers.start();
    }

    public void stop() {
        this.flag2 = true;
        this.groundWorkers.stop();
        this.priv_xni();
    }

    public void tick(int var1, int var2) {
        this.intValue5 = var1;
        this.intValue = var2;
    }

    public String describe() {
        CaveWorker.Data_mr caveworker$data_mr = this.dataMr2;
        return String.format(
            Locale.ROOT,
            "seed %s, caves from the %s, %d seed grounds (%.1f ms each), %d server grounds, %d cells (%d to do), dig %.1f ms x %d, show %.1f ms x %d, range %s, %d caves, %d tunnels, %d rooms",
            this.seed,
            this.flag4 ? "seed" : "loaded chunks",
            this.long2ObjectOpenHashMap.size(),
            this.grounds == 0 ? 0.0 : (double)this.groundNanos / 1000000.0 / (double)this.grounds,
            this.long2ObjectOpenHashMap2.size(),
            this.long2ObjectOpenHashMap3.size(),
            this.longOpenHashSet.size(),
            this.digCount == 0 ? 0.0 : (double)this.digNanos / 1000000.0 / (double)this.digCount,
            this.digCount,
            this.shows == 0 ? 0.0 : (double)this.showNanos / 1000000.0 / (double)this.shows,
            this.shows,
            caveworker$data_mr == null ? "-" : caveworker$data_mr.range,
            this.list.size(),
            this.list2.size(),
            this.list3.size()
        );
    }

    public void eye(int var1, int var2, int var3) {
        if (var1 >> 2 != this.intValue2 >> 2 || var2 >> 2 != this.intValue3 >> 2 || var3 >> 2 != this.intValue4 >> 2) {
            this.flag3 = true;
        }

        this.intValue2 = var1;
        this.intValue3 = var2;
        this.intValue4 = var3;
        if (this.flag3) {
            this.priv_xni();
        }
    }

    private void priv_yni(CaveWorker.Data_mr var1, boolean var2, boolean var3) {
        int i = Math.max(var2 ? var1.range + 1 : 0, !var3 || !var1.tunnels && !var1.rooms ? 0 : 8);
        if (this.intValue6 != i) {
            this.intValue6 = i;
            this.intValues2 = priv_aani(i);
            this.intValue7 = 0;
        }

        while (this.intValue7 < this.intValues2.length && this.longOpenHashSet2.size() < GroundWorkers.AHEAD) {
            int j = this.intValues2[this.intValue7];
            int k = var1.cx + (j >> 16);
            int l = var1.cz + (short)j;
            long i1 = ChunkPos.toLong(k, l);
            this.intValue7++;
            if (!this.long2ObjectOpenHashMap.containsKey(i1) && this.longOpenHashSet2.add(i1)) {
                this.groundWorkers.make(this.seedGround, k, l);
            }
        }
    }

    private boolean priv_bbni(CaveWorker.Data_mr var1, boolean var2) {
        Long2ObjectOpenHashMap long2objectopenhashmap = var2 ? this.long2ObjectOpenHashMap : this.long2ObjectOpenHashMap2;
        long i = System.nanoTime();
        boolean flagx = false;
        LongIterator longiterator = this.longOpenHashSet.iterator();

        while (longiterator.hasNext()) {
            long j = longiterator.nextLong();
            int k = ChunkPos.getPackedX(j);
            int l = ChunkPos.getPackedZ(j);
            boolean flag1 = true;

            for (int i1 = 0; i1 < 9; i1++) {
                this.caveLabelss[i1] = (CaveLabels)long2objectopenhashmap.get(ChunkPos.toLong(k + i1 % 3 - 1, l + i1 / 3 - 1));
                flag1 &= this.caveLabelss[i1] != null;
            }

            if (this.caveLabelss[4] != null && (!var2 || flag1)) {
                ChunkLayers chunklayers1 = this.innerLt.make(this.caveLabelss);
                ChunkLayers chunklayers = (ChunkLayers)this.long2ObjectOpenHashMap3.put(j, chunklayers1);
                chunklayers1.born = chunklayers != null ? chunklayers.born : Integer.MIN_VALUE;
                longiterator.remove();
                this.flag7 = true;
                this.flag6 = true;
                if (System.nanoTime() - i > 12000000L) {
                    flagx = true;
                    break;
                }
            }
        }

        this.cellNanos = this.cellNanos + (System.nanoTime() - i);
        return flagx;
    }

    private void priv_bnj(CaveWorker.Data_mr var1, boolean var2) {
        long i = System.nanoTime();
        this.flag5 = false;
        if (this.openSpace == null) {
            this.openSpace = new OpenSpace(8);
        }

        this.openSpace.load(this.callbackRl, var1.cx, var1.cz, var2);
        this.intValue8 = var1.cx;
        this.intValue9 = var1.cz;
        boolean flagx = var1.rooms && var2 && this.flag8;
        List listx = !var1.tunnels && !flagx ? List.of() : this.tunnelStretches.find(this.openSpace, var1.narrow, var1.shortest);
        this.list2 = var1.tunnels ? listx : List.of();
        this.list3 = flagx ? this.tunnelFinder.find(this.openSpace, listx) : List.of();
        this.flag6 = true;
        this.digNanos = this.digNanos + (System.nanoTime() - i);
        this.digCount++;
    }

    private void priv_tnj(CaveWorker.Data_mr var1, boolean var2) {
        long i = System.nanoTime();
        this.flag6 = false;
        DugRooms dugrooms = null;
        if (var2) {
            if (this.dugRooms == null || this.dugRooms.radius() != var1.range + 1) {
                this.dugRooms = new DugRooms(var1.range + 1);
                this.flag7 = true;
            }

            if (this.flag7) {
                this.flag7 = false;
                this.list = this.dugRooms.look(this.long2ObjectOpenHashMap3, var1.cx, var1.cz);
            }

            if (var1.behind) {
                this.dugRooms.markHome(this.intValue2, this.intValue3, this.intValue4);
            } else {
                this.dugRooms.clearHome();
            }

            dugrooms = this.dugRooms;
        } else {
            this.list = List.of();
        }

        ArrayList arraylist = new ArrayList();

        for (TunnelStretches.Tunnel tunnelstretches$tunnel : this.list2) {
            arraylist.add(tunnelstretches$tunnel.light());
        }

        for (TunnelFinder.Room tunnelfinder$room : this.list3) {
            arraylist.add(tunnelfinder$room.light());
        }

        int k = this.openSpace == null ? -64 : this.openSpace.base;
        LightFlags lightflags = this.innerNo.write(dugrooms, var1.cx, var1.cz, arraylist, this.intValue8 - 8 << 4, this.intValue9 - 8 << 4, k, this.intValue);
        int j = (2 * var1.range + 1) * (2 * var1.range + 1);
        this.dataMs = new CaveWorker.Data_ms(lightflags, this.list, this.list2, this.list3, this.seed, j - this.longOpenHashSet.size(), j, this.flag8);
        this.showNanos = this.showNanos + (System.nanoTime() - i);
        this.shows++;
    }

    private boolean priv_mni(CaveWorker.Data_mr var1) {
        for (int i = -8; i <= 8; i++) {
            for (int j = -8; j <= 8; j++) {
                long k = ChunkPos.toLong(var1.cx + j, var1.cz + i);
                if (this.long2ObjectOpenHashMap2.containsKey(k) && !this.long2ObjectOpenHashMap.containsKey(k)) {
                    return false;
                }
            }
        }

        return true;
    }

    private long priv_ini(boolean var1) {
        return !var1 && this.longOpenHashSet2.isEmpty() ? Math.max(80000000L, 3L * this.longValue4) : Math.max(300000000L, 6L * this.longValue4);
    }

    private static void priv_fni(Long2ObjectOpenHashMap<?> var0, CaveWorker.Data_mr var1, int var2) {
        var0.keySet().removeIf(var2xx -> priv_pni(var2xx, var1) > var2);
    }

    private void priv_oni(CaveWorker.Data_mr var1) {
        for (int i = -var1.range; i <= var1.range; i++) {
            for (int j = -var1.range; j <= var1.range; j++) {
                long k = ChunkPos.toLong(var1.cx + j, var1.cz + i);
                if (!this.long2ObjectOpenHashMap3.containsKey(k)) {
                    this.longOpenHashSet.add(k);
                }
            }
        }
    }

    private void priv_gni(CaveWorker.Data_mr var1) {
        priv_fni(this.long2ObjectOpenHashMap, var1, Math.max(var1.range, 8) + 4);
        priv_fni(this.long2ObjectOpenHashMap3, var1, var1.range + 3);
        priv_fni(this.long2ObjectOpenHashMap2, var1, this.flag4 ? 14 : Math.max(14, var1.range + 3));
        LongIterator longiterator = this.longOpenHashSet.iterator();

        while (longiterator.hasNext()) {
            if (priv_pni(longiterator.nextLong(), var1) > var1.range) {
                longiterator.remove();
            }
        }
    }

    private static int priv_pni(long var0, CaveWorker.Data_mr var2) {
        return Math.max(Math.abs(ChunkPos.getPackedX(var0) - var2.cx), Math.abs(ChunkPos.getPackedZ(var0) - var2.cz));
    }

    private void priv_lni(CaveWorker.Data_mr var1, int var2, int var3) {
        for (int i = 0; i < 9; i++) {
            long j = ChunkPos.toLong(var2 + i % 3 - 1, var3 + i / 3 - 1);
            if (priv_pni(j, var1) <= var1.range) {
                this.longOpenHashSet.add(j);
            }
        }
    }

    private static int[] priv_aani(int var0) {
        ArrayList<int[]> arraylist = new ArrayList<>();

        for (int i = -var0; i <= var0; i++) {
            for (int j = -var0; j <= var0; j++) {
                arraylist.add(new int[]{j * j + i * i, j << 16 | i & 65535});
            }
        }

        arraylist.sort((var0x, var1x) -> Integer.compare(var0x[0], var1x[0]));
        return arraylist.stream().mapToInt(var0x -> var0x[1]).toArray();
    }

    private void priv_xni() {
        synchronized (this.field) {
            this.flag = true;
            this.field.notifyAll();
        }
    }

    private void priv_uni(CaveWorker.Data_mr var1) {
        CaveWorker.Data_mr caveworker$data_mr = this.dataMr2;
        this.dataMr2 = var1;
        this.intValue7 = 0;
        boolean flagx = caveworker$data_mr == null
            || !Objects.equals(caveworker$data_mr.seed, var1.seed)
            || caveworker$data_mr.trust != var1.trust && this.seed != CaveWorker.Seed.FITS;
        if (flagx) {
            if (var1.seed == null) {
                this.seedGround = null;
                this.longValue = null;
            } else if (!var1.seed.equals(this.longValue)) {
                this.longValue = var1.seed;
                this.seedGround = SeedGround.of(var1.seed);
                this.long2ObjectOpenHashMap.clear();
                this.groundWorkers.forget();
                this.longOpenHashSet2.clear();
                this.priv_vni();
            }

            this.seed = var1.seed == null ? CaveWorker.Seed.NONE : CaveWorker.Seed.ASKING;
            this.flag5 = true;
            this.longValue2 = System.nanoTime();
        }

        if (caveworker$data_mr == null || caveworker$data_mr.cx != var1.cx || caveworker$data_mr.cz != var1.cz || caveworker$data_mr.range != var1.range) {
            this.priv_gni(var1);
            this.priv_oni(var1);
            this.flag7 = true;
            if (caveworker$data_mr == null || Math.max(Math.abs(this.intValue8 - var1.cx), Math.abs(this.intValue9 - var1.cz)) >= 2) {
                this.flag5 = true;
            }
        }

        this.flag5 = this.flag5
            | (
                caveworker$data_mr != null
                    && (
                        caveworker$data_mr.tunnels != var1.tunnels
                            || caveworker$data_mr.narrow != var1.narrow
                            || caveworker$data_mr.rooms != var1.rooms
                            || caveworker$data_mr.shortest != var1.shortest
                    )
            );
        this.flag6 = true;
    }

    private boolean priv_eni() {
        CaveWorker.Data_mr caveworker$data_mr = this.dataMr;
        if (caveworker$data_mr == null) {
            return false;
        } else {
            if (caveworker$data_mr != this.dataMr2) {
                this.priv_uni(caveworker$data_mr);
            }

            if (this.flag3) {
                this.flag3 = false;
                this.flag6 = true;
            }

            boolean flagx = this.priv_nni(caveworker$data_mr);
            BlockKinds.Take blockkinds$take = this.concurrentLinkedQueue.poll();
            if (blockkinds$take != null) {
                this.priv_wni(blockkinds$take);
                return true;
            } else {
                if (this.intValues != null && this.seed != CaveWorker.Seed.NONE) {
                    this.priv_anj(caveworker$data_mr.trust);
                }

                boolean flag1 = this.seed == CaveWorker.Seed.FITS && this.seedGround != null;
                boolean flag2x = this.seedGround != null && (caveworker$data_mr.always() || caveworker$data_mr.fromSeed && flag1);
                if (flag2x != this.flag4) {
                    this.flag4 = flag2x;
                    this.priv_vni();
                }

                boolean flag3x = caveworker$data_mr.light && (flag2x || !caveworker$data_mr.fromSeed || this.seed != CaveWorker.Seed.ASKING);
                if (flag2x && flag3x || flag1 && (caveworker$data_mr.tunnels || caveworker$data_mr.rooms)) {
                    this.priv_yni(caveworker$data_mr, flag2x && flag3x, flag1);
                }

                if (flag3x && !this.longOpenHashSet.isEmpty()) {
                    flagx |= this.priv_bbni(caveworker$data_mr, flag2x);
                }

                long i = System.nanoTime();
                if (this.flag5
                    && (caveworker$data_mr.tunnels || caveworker$data_mr.rooms && flag1)
                    && this.seed != CaveWorker.Seed.ASKING
                    && i - this.longValue2 > (flag1 ? 600000000L : 2000000000L)) {
                    boolean flag4x = !flag1 || this.priv_mni(caveworker$data_mr);
                    if (flag4x || i - this.longValue2 > 4000000000L) {
                        this.flag8 = flag4x;
                        this.priv_bnj(caveworker$data_mr, flag1);
                        this.longValue2 = System.nanoTime();
                    }
                }

                if (this.flag6 && (this.longValue3 == 0L || i - this.longValue3 > this.priv_ini(flagx))) {
                    this.priv_tnj(caveworker$data_mr, flag3x);
                    this.longValue3 = System.nanoTime();
                    this.longValue4 = this.longValue3 - i;
                }

                return flagx || !this.concurrentLinkedQueue.isEmpty();
            }
        }
    }

    private void priv_vni() {
        this.long2ObjectOpenHashMap3.clear();
        this.longOpenHashSet.clear();
        this.list = List.of();
        this.flag7 = true;
        this.flag6 = true;
        if (this.dataMr2 != null) {
            this.priv_oni(this.dataMr2);
        }
    }

    private boolean priv_nni(CaveWorker.Data_mr var1) {
        boolean flagx = false;

        for (GroundWorkers.Data_lu groundworkers$data_lu = this.groundWorkers.next();
            groundworkers$data_lu != null;
            groundworkers$data_lu = this.groundWorkers.next()
        ) {
            if (groundworkers$data_lu.world() == this.seedGround) {
                long i = ChunkPos.toLong(groundworkers$data_lu.cx(), groundworkers$data_lu.cz());
                this.longOpenHashSet2.remove(i);
                this.groundNanos = this.groundNanos + groundworkers$data_lu.nanos();
                this.grounds++;
                this.long2ObjectOpenHashMap
                    .put(
                        i,
                        groundworkers$data_lu.ground() != null
                            ? groundworkers$data_lu.ground()
                            : new CaveLabels(groundworkers$data_lu.cx(), groundworkers$data_lu.cz(), -64, false)
                    );
                flagx = true;
                if (Math.max(Math.abs(groundworkers$data_lu.cx() - var1.cx), Math.abs(groundworkers$data_lu.cz() - var1.cz)) <= 8
                    && this.long2ObjectOpenHashMap2.containsKey(i)) {
                    this.flag5 = true;
                }
            }
        }

        return flagx;
    }

    private void priv_wni(BlockKinds.Take var1) {
        long i = ChunkPos.toLong(var1.cx(), var1.cz());
        CaveLabels cavelabels = (CaveLabels)this.long2ObjectOpenHashMap2.get(i);
        CaveLabels cavelabels1 = this.innerPz.read(var1, cavelabels);
        this.long2ObjectOpenHashMap2.put(i, cavelabels1);
        this.flag5 = true;
        CaveWorker.Data_mr caveworker$data_mr = this.dataMr2;
        if (caveworker$data_mr != null && !this.flag4) {
            this.priv_lni(caveworker$data_mr, var1.cx(), var1.cz());
        }
    }

    private void priv_anj(CaveWorker.Trust var1) {
        int[] aint = this.intValues;
        this.intValues = null;
        if (aint != null && this.seedGround != null) {
            int i = aint.length / 3;
            int j = 0;

            for (int k = 0; k < i; k++) {
                j += Math.abs(this.seedGround.surface(aint[k * 3], aint[k * 3 + 1]) - aint[k * 3 + 2]) <= 1 ? 1 : 0;
            }

            CaveWorker.Seed caveworker$seed = (double)j >= (double)i * (var1 == CaveWorker.Trust.KNOWN ? 0.25 : 0.5)
                ? CaveWorker.Seed.FITS
                : CaveWorker.Seed.WRONG;
            if (caveworker$seed != this.seed) {
                this.seed = caveworker$seed;
                CaveLog.LOGGER
                    .info(
                        "Cave Analyzer: the seed's ground matches {} of {} places, so here the world is {} it made",
                        new Object[]{j, i, this.seed == CaveWorker.Seed.FITS ? "as" : "not as"}
                    );
                this.intValue7 = 0;
                this.flag5 = true;
                this.flag6 = true;
            }
        }
    }

    public void give(BlockKinds.Take var1) {
        this.concurrentLinkedQueue.add(var1);
        this.priv_xni();
    }

    public void ask(CaveWorker.Data_mr var1) {
        this.dataMr = var1;
        this.priv_xni();
    }

    public void samples(int[] var1) {
        this.intValues = var1;
        this.priv_xni();
    }

    public void look(int var1, int var2, int var3) {
        for (int i = var3 - 8; i <= var3 + 8; i++) {
            StringBuilder stringbuilder = new StringBuilder();

            for (int j = var1 - 40; j <= var1 + 40; j++) {
                CaveLabels cavelabels = (CaveLabels)this.long2ObjectOpenHashMap2.get(ChunkPos.toLong(j >> 4, i >> 4));
                CaveLabels cavelabels1 = (CaveLabels)this.long2ObjectOpenHashMap.get(ChunkPos.toLong(j >> 4, i >> 4));
                int k = (i & 15) << 4 | j & 15;
                int l = var2 - (cavelabels == null ? -64 : cavelabels.base);
                if (cavelabels != null && cavelabels1 != null) {
                    boolean flagx = (cavelabels.any(k, l >> 6) >>> l & 1L) != 0L;
                    boolean flag1 = (cavelabels1.any(k, l >> 6) >>> l & 1L) != 0L;
                    boolean flag2x = l < Math.min(cavelabels.cover[k], cavelabels1.cover[k]);
                    stringbuilder.append((char)(flagx && flag1 ? '.' : (flagx ? (flag2x ? 'O' : 'o') : (flag1 ? 'x' : (flag2x ? '#' : '-')))));
                } else {
                    stringbuilder.append((char)(cavelabels == null ? '?' : '!'));
                }
            }

            CaveLog.LOGGER.info("Cave Analyzer: {}", stringbuilder);
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Data_mr(
        int cx,
        int cz,
        int range,
        Long seed,
        CaveWorker.Trust trust,
        boolean fromSeed,
        boolean light,
        boolean tunnels,
        boolean narrow,
        boolean rooms,
        double shortest,
        boolean behind
    ) {
        public boolean always() {
            return this.fromSeed && this.seed != null && this.trust != CaveWorker.Trust.CHECK;
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Data_ms(
        LightFlags lights,
        List<DugRooms.Cave> caves,
        List<TunnelStretches.Tunnel> tunnels,
        List<TunnelFinder.Room> rooms,
        CaveWorker.Seed seed,
        int known,
        int wanted,
        boolean whole
    ) {
    }

    @Environment(EnvType.CLIENT)
    public static enum Seed {
        NONE,
        ASKING,
        FITS,
        WRONG;
    }

    @Environment(EnvType.CLIENT)
    public static enum Trust {
        CHECK,
        TYPED,
        KNOWN;
    }
}
