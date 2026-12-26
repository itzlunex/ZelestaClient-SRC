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
    private volatile int maxBoxes = 3000;
    private volatile int blockX;
    private volatile int blockY;
    private volatile int blockZ;
    private volatile boolean flag3;
    private volatile int intValue5;
    private CaveWorker.Data_mr dataMr2;
    private SeedGround world;
    private Long seed2;
    private CaveWorker.Seed none = CaveWorker.Seed.NONE;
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
    private final GroundWorkers groundWorkers = new GroundWorkers(this::wakeWorker);
    private final LongOpenHashSet longOpenHashSet2 = new LongOpenHashSet();
    private boolean flag4;
    private boolean flag5;
    private boolean flag6;
    private boolean flag7;
    private long lastTime;
    private long lastTime2;
    private long longValue4;
    private List<DugRooms.Cave> caves2 = List.of();
    private List<TunnelStretches.Tunnel> tunnels2 = List.of();
    private List<TunnelFinder.Room> rooms2 = List.of();
    private int cx2;
    private int cz2;
    private final CaveLabels[] caveLabelss = new CaveLabels[9];
    private boolean whole2;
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
        public CaveLabels seed(int cx, int cz) {
            return (CaveLabels)CaveWorker.this.long2ObjectOpenHashMap.get(ChunkPos.toLong(cx, cz));
        }

        @Override
        public CaveLabels server(int var1, int var2) {
            return (CaveLabels)CaveWorker.this.long2ObjectOpenHashMap2.get(ChunkPos.toLong(var1, var2));
        }
    };

    @Override
    public void run() {
        while (!this.flag2) {
            boolean processNext;
            try {
                processNext = this.processNext();
            } catch (Throwable throwable) {
                processNext = false;
                String text = throwable.toString();
                if (!text.equals(this.text)) {
                    this.text = text;
                    CaveLog.LOGGER.error("Cave Analyzer failed", throwable);
                }
            }

            if (!processNext) {
                synchronized (this.field) {
                    try {
                        if (!this.flag) {
                            this.field.wait(!this.flag6 && !this.flag5 ? 250L : 60L);
                        }
                    } catch (InterruptedException interruptedException) {
                        return;
                    }

                    this.flag = false;
                }
            }
        }
    }

    public CaveWorker.Data_ms result() {
        CaveWorker.Data_ms data = this.dataMs;
        if (data != null) {
            this.dataMs = null;
        }

        return data;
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
        this.wakeWorker();
    }

    public void tick(int var1, int maxBoxes) {
        this.intValue5 = var1;
        this.maxBoxes = maxBoxes;
    }

    public String describe() {
        CaveWorker.Data_mr data = this.dataMr2;
        return String.format(
            Locale.ROOT,
            "seed %s, caves from the %s, %d seed grounds (%.1f ms each), %d server grounds, %d cells (%d to do), dig %.1f ms x %d, show %.1f ms x %d, range %s, %d caves, %d tunnels, %d rooms",
            this.none,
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
            data == null ? "-" : data.range,
            this.caves2.size(),
            this.tunnels2.size(),
            this.rooms2.size()
        );
    }

    public void eye(int blockX, int blockY, int blockZ) {
        if (blockX >> 2 != this.blockX >> 2 || blockY >> 2 != this.blockY >> 2 || blockZ >> 2 != this.blockZ >> 2) {
            this.flag3 = true;
        }

        this.blockX = blockX;
        this.blockY = blockY;
        this.blockZ = blockZ;
        if (this.flag3) {
            this.wakeWorker();
        }
    }

    private void requestGround(CaveWorker.Data_mr data, boolean var2, boolean compared) {
        int i = Math.max(var2 ? data.range + 1 : 0, !compared || !data.tunnels && !data.rooms ? 0 : 8);
        if (this.intValue6 != i) {
            this.intValue6 = i;
            this.intValues2 = spiralOffsets(i);
            this.intValue7 = 0;
        }

        while (this.intValue7 < this.intValues2.length && this.longOpenHashSet2.size() < GroundWorkers.AHEAD) {
            int j = this.intValues2[this.intValue7];
            int cx = data.cx + (j >> 16);
            int cz = data.cz + (short)j;
            long i1 = ChunkPos.toLong(cx, cz);
            this.intValue7++;
            if (!this.long2ObjectOpenHashMap.containsKey(i1) && this.longOpenHashSet2.add(i1)) {
                this.groundWorkers.make(this.world, cx, cz);
            }
        }
    }

    private boolean generateNext(CaveWorker.Data_mr data, boolean var2) {
        Long2ObjectOpenHashMap long2ObjectOpenHashMap = var2 ? this.long2ObjectOpenHashMap : this.long2ObjectOpenHashMap2;
        long now = System.nanoTime();
        boolean flagx = false;
        LongIterator longIterator = this.longOpenHashSet.iterator();

        while (longIterator.hasNext()) {
            long j = longIterator.nextLong();
            int packedX = ChunkPos.getPackedX(j);
            int packedZ = ChunkPos.getPackedZ(j);
            boolean flag1 = true;

            for (int i1 = 0; i1 < 9; i1++) {
                this.caveLabelss[i1] = (CaveLabels)long2ObjectOpenHashMap.get(ChunkPos.toLong(packedX + i1 % 3 - 1, packedZ + i1 / 3 - 1));
                flag1 &= this.caveLabelss[i1] != null;
            }

            if (this.caveLabelss[4] != null && (!var2 || flag1)) {
                ChunkLayers chunkLayers = this.innerLt.make(this.caveLabelss);
                ChunkLayers chunkLayers2 = (ChunkLayers)this.long2ObjectOpenHashMap3.put(j, chunkLayers);
                chunkLayers.born = chunkLayers2 != null ? chunkLayers2.born : Integer.MIN_VALUE;
                longIterator.remove();
                this.flag7 = true;
                this.flag6 = true;
                if (System.nanoTime() - now > 12000000L) {
                    flagx = true;
                    break;
                }
            }
        }

        this.cellNanos = this.cellNanos + (System.nanoTime() - now);
        return flagx;
    }

    private void findTunnels(CaveWorker.Data_mr data, boolean compared) {
        long now = System.nanoTime();
        this.flag5 = false;
        if (this.openSpace == null) {
            this.openSpace = new OpenSpace(8);
        }

        this.openSpace.load(this.callbackRl, data.cx, data.cz, compared);
        this.cx2 = data.cx;
        this.cz2 = data.cz;
        boolean flagx = data.rooms && compared && this.whole2;
        List list = !data.tunnels && !flagx ? List.of() : this.tunnelStretches.find(this.openSpace, data.narrow, data.shortest);
        this.tunnels2 = data.tunnels ? list : List.of();
        this.rooms2 = flagx ? this.tunnelFinder.find(this.openSpace, list) : List.of();
        this.flag6 = true;
        this.digNanos = this.digNanos + (System.nanoTime() - now);
        this.digCount++;
    }

    private void findRooms(CaveWorker.Data_mr data, boolean var2) {
        long now = System.nanoTime();
        this.flag6 = false;
        DugRooms dugRooms = null;
        if (var2) {
            if (this.dugRooms == null || this.dugRooms.radius() != data.range + 1) {
                this.dugRooms = new DugRooms(data.range + 1);
                this.flag7 = true;
            }

            if (this.flag7) {
                this.flag7 = false;
                this.caves2 = this.dugRooms.look(this.long2ObjectOpenHashMap3, data.cx, data.cz);
            }

            if (data.behind) {
                this.dugRooms.markHome(this.blockX, this.blockY, this.blockZ);
            } else {
                this.dugRooms.clearHome();
            }

            dugRooms = this.dugRooms;
        } else {
            this.caves2 = List.of();
        }

        ArrayList list = new ArrayList();

        for (TunnelStretches.Tunnel tunnel : this.tunnels2) {
            list.add(tunnel.light());
        }

        for (TunnelFinder.Room room : this.rooms2) {
            list.add(room.light());
        }

        int base = this.openSpace == null ? -64 : this.openSpace.base;
        LightFlags lights = this.innerNo.write(dugRooms, data.cx, data.cz, list, this.cx2 - 8 << 4, this.cz2 - 8 << 4, base, this.maxBoxes);
        int wanted = (2 * data.range + 1) * (2 * data.range + 1);
        this.dataMs = new CaveWorker.Data_ms(lights, this.caves2, this.tunnels2, this.rooms2, this.none, wanted - this.longOpenHashSet.size(), wanted, this.whole2);
        this.showNanos = this.showNanos + (System.nanoTime() - now);
        this.shows++;
    }

    private boolean hasPendingChunks(CaveWorker.Data_mr data) {
        for (int i = -8; i <= 8; i++) {
            for (int j = -8; j <= 8; j++) {
                long k = ChunkPos.toLong(data.cx + j, data.cz + i);
                if (this.long2ObjectOpenHashMap2.containsKey(k) && !this.long2ObjectOpenHashMap.containsKey(k)) {
                    return false;
                }
            }
        }

        return true;
    }

    private long workInterval(boolean var1) {
        return !var1 && this.longOpenHashSet2.isEmpty() ? Math.max(80000000L, 3L * this.longValue4) : Math.max(300000000L, 6L * this.longValue4);
    }

    private static void removeOutside(Long2ObjectOpenHashMap<?> long2ObjectOpenHashMap, CaveWorker.Data_mr data, int var2) {
        long2ObjectOpenHashMap.keySet().removeIf(var2xx -> chunkDistance(var2xx, data) > var2);
    }

    private void queueMissingChunks(CaveWorker.Data_mr data) {
        for (int i = -data.range; i <= data.range; i++) {
            for (int j = -data.range; j <= data.range; j++) {
                long k = ChunkPos.toLong(data.cx + j, data.cz + i);
                if (!this.long2ObjectOpenHashMap3.containsKey(k)) {
                    this.longOpenHashSet.add(k);
                }
            }
        }
    }

    private void pruneChunks(CaveWorker.Data_mr data) {
        removeOutside(this.long2ObjectOpenHashMap, data, Math.max(data.range, 8) + 4);
        removeOutside(this.long2ObjectOpenHashMap3, data, data.range + 3);
        removeOutside(this.long2ObjectOpenHashMap2, data, this.flag4 ? 14 : Math.max(14, data.range + 3));
        LongIterator longIterator = this.longOpenHashSet.iterator();

        while (longIterator.hasNext()) {
            if (chunkDistance(longIterator.nextLong(), data) > data.range) {
                longIterator.remove();
            }
        }
    }

    private static int chunkDistance(long var0, CaveWorker.Data_mr data) {
        return Math.max(Math.abs(ChunkPos.getPackedX(var0) - data.cx), Math.abs(ChunkPos.getPackedZ(var0) - data.cz));
    }

    private void invalidateAround(CaveWorker.Data_mr data, int var2, int var3) {
        for (int i = 0; i < 9; i++) {
            long j = ChunkPos.toLong(var2 + i % 3 - 1, var3 + i / 3 - 1);
            if (chunkDistance(j, data) <= data.range) {
                this.longOpenHashSet.add(j);
            }
        }
    }

    private static int[] spiralOffsets(int var0) {
        ArrayList<int[]> list = new ArrayList<>();

        for (int i = -var0; i <= var0; i++) {
            for (int j = -var0; j <= var0; j++) {
                list.add(new int[]{j * j + i * i, j << 16 | i & 65535});
            }
        }

        list.sort((var0x, var1x) -> Integer.compare(var0x[0], var1x[0]));
        return list.stream().mapToInt(var0x -> var0x[1]).toArray();
    }

    private void wakeWorker() {
        synchronized (this.field) {
            this.flag = true;
            this.field.notifyAll();
        }
    }

    private void switchRequest(CaveWorker.Data_mr data) {
        CaveWorker.Data_mr data2 = this.dataMr2;
        this.dataMr2 = data;
        this.intValue7 = 0;
        boolean flagx = data2 == null
            || !Objects.equals(data2.seed, data.seed)
            || data2.trust != data.trust && this.none != CaveWorker.Seed.FITS;
        if (flagx) {
            if (data.seed == null) {
                this.world = null;
                this.seed2 = null;
            } else if (!data.seed.equals(this.seed2)) {
                this.seed2 = data.seed;
                this.world = SeedGround.of(data.seed);
                this.long2ObjectOpenHashMap.clear();
                this.groundWorkers.forget();
                this.longOpenHashSet2.clear();
                this.reset();
            }

            this.none = data.seed == null ? CaveWorker.Seed.NONE : CaveWorker.Seed.ASKING;
            this.flag5 = true;
            this.lastTime = System.nanoTime();
        }

        if (data2 == null || data2.cx != data.cx || data2.cz != data.cz || data2.range != data.range) {
            this.pruneChunks(data);
            this.queueMissingChunks(data);
            this.flag7 = true;
            if (data2 == null || Math.max(Math.abs(this.cx2 - data.cx), Math.abs(this.cz2 - data.cz)) >= 2) {
                this.flag5 = true;
            }
        }

        this.flag5 = this.flag5
            | (
                data2 != null
                    && (
                        data2.tunnels != data.tunnels
                            || data2.narrow != data.narrow
                            || data2.rooms != data.rooms
                            || data2.shortest != data.shortest
                    )
            );
        this.flag6 = true;
    }

    private boolean processNext() {
        CaveWorker.Data_mr data = this.dataMr;
        if (data == null) {
            return false;
        } else {
            if (data != this.dataMr2) {
                this.switchRequest(data);
            }

            if (this.flag3) {
                this.flag3 = false;
                this.flag6 = true;
            }

            boolean flagx = this.collectGround(data);
            BlockKinds.Take take = this.concurrentLinkedQueue.poll();
            if (take != null) {
                this.readChunk(take);
                return true;
            } else {
                if (this.intValues != null && this.none != CaveWorker.Seed.NONE) {
                    this.checkSeed(data.trust);
                }

                boolean compared = this.none == CaveWorker.Seed.FITS && this.world != null;
                boolean flag2x = this.world != null && (data.always() || data.fromSeed && compared);
                if (flag2x != this.flag4) {
                    this.flag4 = flag2x;
                    this.reset();
                }

                boolean flag3x = data.light && (flag2x || !data.fromSeed || this.none != CaveWorker.Seed.ASKING);
                if (flag2x && flag3x || compared && (data.tunnels || data.rooms)) {
                    this.requestGround(data, flag2x && flag3x, compared);
                }

                if (flag3x && !this.longOpenHashSet.isEmpty()) {
                    flagx |= this.generateNext(data, flag2x);
                }

                long now = System.nanoTime();
                if (this.flag5
                    && (data.tunnels || data.rooms && compared)
                    && this.none != CaveWorker.Seed.ASKING
                    && now - this.lastTime > (compared ? 600000000L : 2000000000L)) {
                    boolean whole = !compared || this.hasPendingChunks(data);
                    if (whole || now - this.lastTime > 4000000000L) {
                        this.whole2 = whole;
                        this.findTunnels(data, compared);
                        this.lastTime = System.nanoTime();
                    }
                }

                if (this.flag6 && (this.lastTime2 == 0L || now - this.lastTime2 > this.workInterval(flagx))) {
                    this.findRooms(data, flag3x);
                    this.lastTime2 = System.nanoTime();
                    this.longValue4 = this.lastTime2 - now;
                }

                return flagx || !this.concurrentLinkedQueue.isEmpty();
            }
        }
    }

    private void reset() {
        this.long2ObjectOpenHashMap3.clear();
        this.longOpenHashSet.clear();
        this.caves2 = List.of();
        this.flag7 = true;
        this.flag6 = true;
        if (this.dataMr2 != null) {
            this.queueMissingChunks(this.dataMr2);
        }
    }

    private boolean collectGround(CaveWorker.Data_mr data) {
        boolean flagx = false;

        for (GroundWorkers.Data_lu data2 = this.groundWorkers.next();
            data2 != null;
            data2 = this.groundWorkers.next()
        ) {
            if (data2.world() == this.world) {
                long i = ChunkPos.toLong(data2.cx(), data2.cz());
                this.longOpenHashSet2.remove(i);
                this.groundNanos = this.groundNanos + data2.nanos();
                this.grounds++;
                this.long2ObjectOpenHashMap
                    .put(
                        i,
                        data2.ground() != null
                            ? data2.ground()
                            : new CaveLabels(data2.cx(), data2.cz(), -64, false)
                    );
                flagx = true;
                if (Math.max(Math.abs(data2.cx() - data.cx), Math.abs(data2.cz() - data.cz)) <= 8
                    && this.long2ObjectOpenHashMap2.containsKey(i)) {
                    this.flag5 = true;
                }
            }
        }

        return flagx;
    }

    private void readChunk(BlockKinds.Take take) {
        long i = ChunkPos.toLong(take.cx(), take.cz());
        CaveLabels caveLabels = (CaveLabels)this.long2ObjectOpenHashMap2.get(i);
        CaveLabels caveLabels2 = this.innerPz.read(take, caveLabels);
        this.long2ObjectOpenHashMap2.put(i, caveLabels2);
        this.flag5 = true;
        CaveWorker.Data_mr data = this.dataMr2;
        if (data != null && !this.flag4) {
            this.invalidateAround(data, take.cx(), take.cz());
        }
    }

    private void checkSeed(CaveWorker.Trust trust) {
        int[] aint = this.intValues;
        this.intValues = null;
        if (aint != null && this.world != null) {
            int i = aint.length / 3;
            int j = 0;

            for (int k = 0; k < i; k++) {
                j += Math.abs(this.world.surface(aint[k * 3], aint[k * 3 + 1]) - aint[k * 3 + 2]) <= 1 ? 1 : 0;
            }

            CaveWorker.Seed none = (double)j >= (double)i * (trust == CaveWorker.Trust.KNOWN ? 0.25 : 0.5)
                ? CaveWorker.Seed.FITS
                : CaveWorker.Seed.WRONG;
            if (none != this.none) {
                this.none = none;
                CaveLog.LOGGER
                    .info(
                        "Cave Analyzer: the seed's ground matches {} of {} places, so here the world is {} it made",
                        new Object[]{j, i, this.none == CaveWorker.Seed.FITS ? "as" : "not as"}
                    );
                this.intValue7 = 0;
                this.flag5 = true;
                this.flag6 = true;
            }
        }
    }

    public void give(BlockKinds.Take take) {
        this.concurrentLinkedQueue.add(take);
        this.wakeWorker();
    }

    public void ask(CaveWorker.Data_mr data) {
        this.dataMr = data;
        this.wakeWorker();
    }

    public void samples(int[] var1) {
        this.intValues = var1;
        this.wakeWorker();
    }

    public void look(int var1, int var2, int var3) {
        for (int i = var3 - 8; i <= var3 + 8; i++) {
            StringBuilder builder = new StringBuilder();

            for (int j = var1 - 40; j <= var1 + 40; j++) {
                CaveLabels caveLabels = (CaveLabels)this.long2ObjectOpenHashMap2.get(ChunkPos.toLong(j >> 4, i >> 4));
                CaveLabels caveLabels2 = (CaveLabels)this.long2ObjectOpenHashMap.get(ChunkPos.toLong(j >> 4, i >> 4));
                int k = (i & 15) << 4 | j & 15;
                int l = var2 - (caveLabels == null ? -64 : caveLabels.base);
                if (caveLabels != null && caveLabels2 != null) {
                    boolean flagx = (caveLabels.any(k, l >> 6) >>> l & 1L) != 0L;
                    boolean flag1 = (caveLabels2.any(k, l >> 6) >>> l & 1L) != 0L;
                    boolean flag2x = l < Math.min(caveLabels.cover[k], caveLabels2.cover[k]);
                    builder.append((char)(flagx && flag1 ? '.' : (flagx ? (flag2x ? 'O' : 'o') : (flag1 ? 'x' : (flag2x ? '#' : '-')))));
                } else {
                    builder.append((char)(caveLabels == null ? '?' : '!'));
                }
            }

            CaveLog.LOGGER.info("Cave Analyzer: {}", builder);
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
