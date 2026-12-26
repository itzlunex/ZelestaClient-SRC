package zelesta.topka.features.module.impl.utils.cave;

import it.unimi.dsi.fastutil.longs.Long2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.Long2IntMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.biome.source.BiomeAccess;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.mixins.BiomeAccessAccessor;
import zelesta.topka.features.module.impl.player.basefinder.FinderReport;
import zelesta.topka.features.module.impl.render.EntityEsp;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public final class CaveAnalyzer implements IMinecraft {
    public static final String DONUT_SEED = "6608149111735331168";
    public static final String LOG_NAME = "caves.txt";
    private static final long LONG_VALUE = 700000L;
    private static final int INT_VALUE = 12;
    private static final int INT_VALUE_2 = 64;
    private static final int INT_VALUE_3 = 24;
    private static final int INT_VALUE_4 = 5080555;
    private static final int INT_VALUE_5 = 16739118;
    private static final Long2IntLinkedOpenHashMap LONG2_INT_LINKED_OPEN_HASH_MAP = new Long2IntLinkedOpenHashMap();
    private static final LongOpenHashSet LONG_OPEN_HASH_SET = new LongOpenHashSet();
    private static final LongOpenHashSet LONG_OPEN_HASH_SET_2 = new LongOpenHashSet();
    private static final List<double[]> LIST = new ArrayList<>();
    private static final int[] INT_VALUES = new int[192];
    private static CaveWorker caveWorker;
    private static ClientWorld world;
    private static CaveWorker.Data_mr dataMr;
    private static int intValue;
    private static String text = "";
    private static Long seed;
    private static long longValue2;
    private static CaveWorker.Trust check = CaveWorker.Trust.CHECK;
    private static boolean flag;
    private static boolean flag2;
    private static int intValue2;
    private static int intValue3;
    private static int intValue4;
    private static int intValue5;
    private static List<DugRooms.Cave> caves = List.of();
    private static List<TunnelStretches.Tunnel> tunnels = List.of();
    private static List<TunnelFinder.Room> rooms = List.of();
    private static LightFlags empty = LightFlags.empty();
    private static CaveWorker.Seed none = CaveWorker.Seed.NONE;
    private static boolean flag3;
    private static int intValue6;
    private static BlockPos lastFinding;

    private CaveAnalyzer() {
    }

    public static String kind(TunnelStretches.Tunnel tunnel) {
        return tunnel.climb() > 6.0 ? "Sloping" : (tunnel.slant() > 5.0 ? "Slanting" : "Straight");
    }

    public static void stop() {
        if (caveWorker != null) {
            caveWorker.stop();
            caveWorker = null;
        }

        dataMr = null;
        world = null;
        LONG2_INT_LINKED_OPEN_HASH_MAP.clear();
        LONG_OPEN_HASH_SET.clear();
        resetState();
        text = "";
        seed = null;
        check = CaveWorker.Trust.CHECK;
        caves = List.of();
        tunnels = List.of();
        rooms = List.of();
        empty = LightFlags.empty();
        none = CaveWorker.Seed.NONE;
        flag3 = false;
        LIST.clear();
        lastFinding = null;
        CaveLights.forget();
        SeedGround.release();
        CaveSeed.release();
    }

    public static void tick(zelesta.topka.features.module.impl.utils.CaveAnalyzer caveAnalyzer) {
        intValue++;
        ClientWorld world2 = mc.world;
        if (world2 != null && mc.player != null) {
            if (world2 != world) {
                stop();
                world = world2;
                flag2 = false;
                caveWorker = new CaveWorker();
                caveWorker.start();
            }

            caveWorker.tick(intValue, caveAnalyzer.maxBoxes.getValue().intValue());
            boolean flagx = world2.getRegistryKey() == World.OVERWORLD;
            updateSeed(caveAnalyzer, world2, flagx);
            int x = mc.player.getChunkPos().x;
            int z = mc.player.getChunkPos().z;
            int range = caveAnalyzer.range.getValue().intValue();
            boolean flag1 = caveAnalyzer.light.getValue() || !caveAnalyzer.labels.is("Off");
            boolean fromSeed = caveAnalyzer.source.is("Seed");
            CaveWorker.Data_mr data = new CaveWorker.Data_mr(
                x,
                z,
                range,
                seed,
                check,
                fromSeed,
                flagx && flag1,
                caveAnalyzer.tunnels.getValue(),
                caveAnalyzer.narrow.getValue(),
                caveAnalyzer.rooms.getValue(),
                (double)caveAnalyzer.shortest.getValue().floatValue(),
                caveAnalyzer.behind.getValue()
            );
            if (!data.equals(dataMr)) {
                dataMr = data;
                caveWorker.ask(data);
            }

            caveWorker.eye(mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ());
            boolean flag3x = fromSeed && seed != null && (check != CaveWorker.Trust.CHECK || none != CaveWorker.Seed.WRONG);
            requestChunks(world2, x, z, flag3x ? 8 : Math.max(8, range + 1));
            CaveWorker.Data_ms data2 = caveWorker.result();
            if (data2 != null) {
                applyResult(caveAnalyzer, data2);
            }

            if (caveAnalyzer.alerts.getValue() && flag3 && intValue % 10 == 0) {
                reportFindings(caveAnalyzer);
            }
        } else if (caveWorker != null) {
            stop();
        }
    }

    public static BlockPos lastFinding() {
        return lastFinding;
    }

    public static void chunkLoaded(WorldChunk worldChunk) {
        if (caveWorker != null) {
            LONG2_INT_LINKED_OPEN_HASH_MAP.put(worldChunk.getPos().toLong(), intValue + 2);
        }
    }

    public static void blockChanged(BlockPos pos) {
        if (caveWorker != null && world != null && pos.getY() < world.getBottomY() + 128) {
            long i = ChunkPos.toLong(pos.getX() >> 4, pos.getZ() >> 4);
            if (!LONG2_INT_LINKED_OPEN_HASH_MAP.containsKey(i)) {
                LONG2_INT_LINKED_OPEN_HASH_MAP.put(i, intValue + 12);
            }
        }
    }

    public static void chunkUnloaded(WorldChunk worldChunk) {
        long i = worldChunk.getPos().toLong();
        LONG2_INT_LINKED_OPEN_HASH_MAP.remove(i);
        LONG_OPEN_HASH_SET.remove(i);
    }

    public static void draw(RenderEvent renderEvent, BufferAllocator bufferAllocator, zelesta.topka.features.module.impl.utils.CaveAnalyzer caveAnalyzer) {
        LightFlags empty2 = empty;
        if (caveWorker != null && empty2.count != 0 && mc.world != null) {
            boolean light = caveAnalyzer.light.getValue();
            if (light || empty2.dugCount != 0) {
                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
                boolean flag1 = caveAnalyzer.colours.is("Depth");
                int[] aint = AccentNames.of(caveAnalyzer.colours.getValue());
                float strength = caveAnalyzer.strength.getValue();
                float size = caveAnalyzer.size.getValue();
                int i = caveAnalyzer.dug.getValue() & 16777215;
                int below = caveAnalyzer.below.getValue().intValue();
                int k = Math.min(caveAnalyzer.above.getValue().intValue(), below - 4);
                int[] colors = new int[4];
                Immediate consumers = VertexConsumerProvider.immediate(bufferAllocator);
                VertexConsumer buffer = consumers.getBuffer(EntityEsp.BOX_FILL_LAYER);

                for (int l = 0; l < empty2.count; l++) {
                    boolean flag2x = empty2.kind[l] == 1;
                    if (flag2x || light && !(empty2.y[l] > (double)below) && !(empty2.y[l] < (double)k)) {
                        int i1 = lightColor(empty2, l, aint, flag1, i, below, k);
                        int alpha = flag2x ? Math.min(255, (int)(strength * 150.0F)) : Math.min(255, (int)(strength * (22.0F + (float)(78 * empty2.weight[l]) / 255.0F)));
                        Arrays.fill(colors, i1);
                        double d0 = (double)empty2.edge[l] * (flag2x ? 0.5 : (double)size * 0.5);
                        EntityEsp.drawBoxFill(
                            buffer,
                            positionMatrix,
                            empty2.x[l] - d0 - cameraPos.x,
                            empty2.y[l] - d0 - cameraPos.y,
                            empty2.z[l] - d0 - cameraPos.z,
                            empty2.x[l] + d0 - cameraPos.x,
                            empty2.y[l] + d0 - cameraPos.y,
                            empty2.z[l] + d0 - cameraPos.z,
                            colors,
                            alpha
                        );
                    }
                }

                if (empty2.dugCount > 0) {
                    VertexConsumer buffer2 = consumers.getBuffer(EntityEsp.BOX_LINE_LAYER);
                    Arrays.fill(colors, 0xFF000000 | i);

                    for (int k1 = 0; k1 < empty2.dugCount; k1++) {
                        double d1 = (double)empty2.edge[k1] * 0.5;
                        EntityEsp.drawBoxOutline(
                            buffer2,
                            positionMatrix,
                            empty2.x[k1] - d1 - cameraPos.x,
                            empty2.y[k1] - d1 - cameraPos.y,
                            empty2.z[k1] - d1 - cameraPos.z,
                            empty2.x[k1] + d1 - cameraPos.x,
                            empty2.y[k1] + d1 - cameraPos.y,
                            empty2.z[k1] + d1 - cameraPos.z,
                            colors,
                            Math.min(255, (int)(strength * 210.0F)),
                            10.0,
                            0.01
                        );
                    }
                }

                consumers.draw();
            }
        }
    }

    public static List<TunnelStretches.Tunnel> tunnels() {
        return tunnels;
    }

    public static List<TunnelFinder.Room> rooms() {
        return rooms;
    }

    public static double[] near(TunnelStretches.Tunnel tunnel, Vec3d entityPos) {
        double[] adouble = null;
        double maxValue = Double.MAX_VALUE;

        for (int i = 1; i < tunnel.x().length; i++) {
            double d1 = tunnel.x()[i - 1];
            double d2 = tunnel.y()[i - 1] + 1.5;
            double d3 = tunnel.z()[i - 1];
            double d4 = tunnel.x()[i] - d1;
            double d5 = tunnel.y()[i] + 1.5 - d2;
            double d6 = tunnel.z()[i] - d3;
            double d7 = d4 * d4 + d5 * d5 + d6 * d6;
            double clamped = d7 < 1.0E-6
                ? 0.0
                : Math.clamp(((entityPos.x - d1) * d4 + (entityPos.y - d2) * d5 + (entityPos.z - d3) * d6) / d7, 0.0, 1.0);
            double d9 = d1 + d4 * clamped;
            double d10 = d2 + d5 * clamped;
            double d11 = d3 + d6 * clamped;
            double maxValue2 = (d9 - entityPos.x) * (d9 - entityPos.x)
                + (d10 - entityPos.y) * (d10 - entityPos.y)
                + (d11 - entityPos.z) * (d11 - entityPos.z);
            if (maxValue2 < maxValue) {
                maxValue = maxValue2;
                adouble = new double[]{d9, d10, d11};
            }
        }

        return adouble;
    }

    private static void resetState() {
        flag = false;
        intValue5 = 0;
        intValue2 = intValue;
        LONG_OPEN_HASH_SET_2.clear();
    }

    private static void updateSeed(zelesta.topka.features.module.impl.utils.CaveAnalyzer caveAnalyzer, ClientWorld world, boolean var2) {
        if (!var2) {
            seed = null;
            check = CaveWorker.Trust.CHECK;
        } else {
            String seed2 = caveAnalyzer.seed.getValue().trim();
            if (!seed2.equals(text)) {
                text = seed2;
                seed = parseSeed(seed2);
                longValue2 = seed == null ? 0L : BiomeAccess.hashSeed(seed);
                flag2 = false;
                resetState();
            }

            if (seed != null) {
                boolean flagx = longValue2 == ((BiomeAccessAccessor)world.getBiomeAccess()).zelesta$getSeed();
                boolean flag1 = seed2.equals("6608149111735331168");
                CaveWorker.Trust check2 = !flagx && (!flag1 || !FinderReport.onDonut())
                    ? (flag1 ? CaveWorker.Trust.CHECK : CaveWorker.Trust.TYPED)
                    : CaveWorker.Trust.KNOWN;
                if (check2 != check) {
                    check = check2;
                    resetState();
                }

                if (flag) {
                    int x = mc.player.getChunkPos().x;
                    int z = mc.player.getChunkPos().z;
                    if (none == CaveWorker.Seed.WRONG && Math.max(Math.abs(x - intValue3), Math.abs(z - intValue4)) >= 10) {
                        resetState();
                    }
                } else {
                    scanChunks(world);
                }
            }
        }
    }

    private static void reportFindings(zelesta.topka.features.module.impl.utils.CaveAnalyzer caveAnalyzer) {
        if (intValue - intValue6 >= 80) {
            Vec3d entityPos = mc.player.getEntityPos();
            int i = 0;
            TunnelStretches.Tunnel tunnel = null;
            TunnelFinder.Room room = null;
            double distance = 0.0;

            for (TunnelStretches.Tunnel tunnel2 : tunnels) {
                double[] adouble = near(tunnel2, entityPos);
                if (adouble != null && markTunnelVisited(tunnel2, adouble, entityPos)) {
                    i++;
                    if (tunnel == null || tunnel2.length() > tunnel.length()) {
                        tunnel = tunnel2;
                        distance = entityPos.distanceTo(new Vec3d(adouble[0], adouble[1], adouble[2]));
                    }
                }
            }

            for (TunnelFinder.Room room2 : rooms) {
                double distance2 = entityPos.distanceTo(new Vec3d(room2.x(), room2.y(), room2.z()));
                if (room2.blocks() >= 80 && !isVisitedNear(room2.x(), room2.y(), room2.z(), 10.0)) {
                    markVisited(room2.x(), room2.y(), room2.z());
                    if (distance2 >= 8.0 && tunnel == null && room == null) {
                        room = room2;
                        distance = distance2;
                    }
                }
            }

            String s1;
            String s2;
            BlockPos lastFinding2;
            if (tunnel != null) {
                s1 = i > 1 ? "Tunnels found" : (tunnel.drill() ? "Drill tunnel found" : "Narrow tunnel found");
                s2 = String.format(
                    Locale.ROOT,
                    "%s, %d blocks long, %d blocks away",
                    kind(tunnel),
                    Math.round(tunnel.length()),
                    Math.round(distance)
                );
                lastFinding2 = BlockPos.ofFloored(
                    tunnel.middle(tunnel.x()),
                    tunnel.middle(tunnel.y()),
                    tunnel.middle(tunnel.z())
                );
            } else {
                if (room == null) {
                    return;
                }

                s1 = "Dug room found";
                s2 = String.format(Locale.ROOT, "%d x %d, %d blocks away", room.width(), room.depth(), Math.round(distance));
                lastFinding2 = BlockPos.ofFloored(room.x(), room.y(), room.z());
            }

            intValue6 = intValue;
            lastFinding = lastFinding2;
            FinderReport.announce("Cave Analyzer", s1 + ": " + s2, caveAnalyzer.toast.getValue());
            if (caveAnalyzer.sound.getValue()) {
                mc.player.playSound((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), 0.7F, 1.2F);
            }

            if (caveAnalyzer.log.getValue()) {
                String s = FinderReport.coordinates(lastFinding2);
                FinderReport.log("caves.txt", s1 + ", " + s2 + " at " + s);
            }
        }
    }

    private static void requestChunks(ClientWorld world, int x, int z, int var3) {
        if (intValue % 20 == 0) {
            int i = Math.max(var3, 12);
            LONG_OPEN_HASH_SET.removeIf(longKey -> chunkDistance(longKey, x, z) > i);

            for (int j = -var3; j <= var3; j++) {
                for (int k = -var3; k <= var3; k++) {
                    long l = ChunkPos.toLong(x + k, z + j);
                    if (!LONG_OPEN_HASH_SET.contains(l)
                        && !LONG2_INT_LINKED_OPEN_HASH_MAP.containsKey(l)
                        && world.getChunkManager().getChunk(x + k, z + j, ChunkStatus.FULL, false) != null) {
                        LONG2_INT_LINKED_OPEN_HASH_MAP.put(l, intValue);
                    }
                }
            }
        }

        if (!LONG2_INT_LINKED_OPEN_HASH_MAP.isEmpty()) {
            long now = System.nanoTime();
            ObjectBidirectionalIterator objectBidirectionalIterator = LONG2_INT_LINKED_OPEN_HASH_MAP.long2IntEntrySet().fastIterator();

            while (objectBidirectionalIterator.hasNext()) {
                Entry entry = (Entry)objectBidirectionalIterator.next();
                if (entry.getIntValue() - intValue <= 0) {
                    long longKey = entry.getLongKey();
                    objectBidirectionalIterator.remove();
                    if (chunkDistance(longKey, x, z) <= var3) {
                        WorldChunk chunk = world.getChunkManager()
                            .getChunk(ChunkPos.getPackedX(longKey), ChunkPos.getPackedZ(longKey), ChunkStatus.FULL, false);
                        if (chunk instanceof WorldChunk && !chunk.isEmpty()) {
                            LONG_OPEN_HASH_SET.add(longKey);
                            caveWorker.give(BlockKinds.take(chunk));
                        }

                        if (System.nanoTime() - now > 700000L) {
                            return;
                        }
                    }
                }
            }
        }
    }

    private static int chunkDistance(long longKey, int x, int z) {
        return Math.max(Math.abs(ChunkPos.getPackedX(longKey) - x), Math.abs(ChunkPos.getPackedZ(longKey) - z));
    }

    private static Long parseSeed(String seed) {
        if (seed.isEmpty()) {
            return null;
        } else {
            try {
                return Long.parseLong(seed);
            } catch (NumberFormatException numberFormatException) {
                return (long)seed.hashCode();
            }
        }
    }

    private static void applyResult(zelesta.topka.features.module.impl.utils.CaveAnalyzer caveAnalyzer, CaveWorker.Data_ms data) {
        empty = data.lights();
        caves = data.caves();
        tunnels = data.tunnels();
        rooms = data.rooms();
        flag3 = data.whole();
        if (data.seed() == CaveWorker.Seed.WRONG && none != CaveWorker.Seed.WRONG && !flag2) {
            flag2 = true;
            if (caveAnalyzer.source.is("Seed") && check != CaveWorker.Trust.KNOWN) {
                FinderReport.announce(
                    "Cave Analyzer",
                    check == CaveWorker.Trust.CHECK
                        ? "This seed is not this world's. Caves come from loaded chunks."
                        : "The ground here does not match your seed. Caves may be off.",
                    caveAnalyzer.toast.getValue()
                );
            }
        }

        none = data.seed();
    }

    public static List<CaveSeed.Dug> dug() {
        ArrayList list = new ArrayList(tunnels.size() + rooms.size());

        for (TunnelStretches.Tunnel tunnel : tunnels) {
            list.add(
                new CaveSeed.Dug(
                    true,
                    tunnel.drill(),
                    false,
                    tunnel.x(),
                    tunnel.y(),
                    tunnel.z(),
                    tunnel.length()
                )
            );
        }

        for (TunnelFinder.Room room : rooms) {
            boolean shaft = Math.max(room.width(), room.depth()) <= 3 && room.height() >= 8;
            list.add(
                new CaveSeed.Dug(
                    false,
                    false,
                    shaft,
                    new double[]{room.x()},
                    new double[]{room.y()},
                    new double[]{room.z()},
                    (double)room.blocks()
                )
            );
        }

        return list;
    }

    public static List<DugRooms.Cave> caves() {
        return caves;
    }

    private static void scanChunks(ClientWorld world) {
        int x = mc.player.getChunkPos().x;
        int z = mc.player.getChunkPos().z;
        int k = 0;

        for (int l = 0; l <= 6 && k < 2 && intValue5 < 64; l++) {
            int i1 = 2 * l + 1;

            for (int j1 = 0; j1 < i1 * i1 && k < 2 && intValue5 < 64; j1++) {
                int k1 = j1 % i1 - l;
                int l1 = j1 / i1 - l;
                if (Math.max(Math.abs(k1), Math.abs(l1)) == l && !LONG_OPEN_HASH_SET_2.contains(ChunkPos.toLong(x + k1, z + l1))) {
                    WorldChunk chunk = world.getChunkManager().getChunk(x + k1, z + l1, ChunkStatus.FULL, false);
                    if (chunk instanceof WorldChunk) {
                        WorldChunk chunk2 = chunk;
                        if (!chunk.isEmpty()) {
                            LONG_OPEN_HASH_SET_2.add(chunk.getPos().toLong());
                            k++;

                            for (int l2 = 0; l2 < 2 && intValue5 < 64; l2++) {
                                int i2 = l2 * 8 + 4;
                                int j2 = l2 * 7 + 3;
                                int k2 = BlockKinds.surface(chunk2, i2, j2);
                                if (k2 != Integer.MIN_VALUE) {
                                    INT_VALUES[intValue5 * 3] = (chunk2.getPos().x << 4) + i2;
                                    INT_VALUES[intValue5 * 3 + 1] = (chunk2.getPos().z << 4) + j2;
                                    INT_VALUES[intValue5 * 3 + 2] = k2;
                                    intValue5++;
                                }
                            }
                        }
                    }
                }
            }
        }

        if (intValue5 >= 64 || intValue - intValue2 > 160 && intValue5 >= 24) {
            flag = true;
            intValue3 = x;
            intValue4 = z;
            caveWorker.samples(Arrays.copyOf(INT_VALUES, intValue5 * 3));
        }
    }

    private static void markVisited(double var0, double var2, double var4) {
        if (!isVisitedNear(var0, var2, var4, 4.0)) {
            LIST.add(new double[]{var0, var2, var4});
            if (LIST.size() > 4000) {
                LIST.subList(0, 1000).clear();
            }
        }
    }

    public static Long seedHere() {
        return caveWorker != null && (check != CaveWorker.Trust.CHECK || none == CaveWorker.Seed.FITS) ? seed : null;
    }

    private static boolean markTunnelVisited(TunnelStretches.Tunnel tunnel, double[] var1, Vec3d entityPos) {
        int i = tunnel.x().length - 1;
        int j = 0;
        double[] adouble = new double[]{
            tunnel.x()[0], tunnel.y()[0], tunnel.z()[0], tunnel.x()[i], tunnel.y()[i], tunnel.z()[i], tunnel.middle(tunnel.x()), tunnel.middle(tunnel.y()), tunnel.middle(tunnel.z())
        };

        for (int b0 = 0; b0 < 9; b0 += 3) {
            j += isVisitedNear(adouble[b0], adouble[b0 + 1], adouble[b0 + 2], 12.0) ? 1 : 0;
        }

        for (double d2 = 0.0; d2 <= 1.0; d2 += 8.0 / Math.max(8.0, tunnel.length())) {
            double d0 = d2 * (double)i;
            int k = Math.min(i - 1, (int)d0);
            double d1 = d0 - (double)k;
            markVisited(
                tunnel.x()[k] + (tunnel.x()[k + 1] - tunnel.x()[k]) * d1,
                tunnel.y()[k] + (tunnel.y()[k + 1] - tunnel.y()[k]) * d1,
                tunnel.z()[k] + (tunnel.z()[k + 1] - tunnel.z()[k]) * d1
            );
        }

        return j == 0 && entityPos.distanceTo(new Vec3d(var1[0], var1[1], var1[2])) > 4.5;
    }

    private static boolean isVisitedNear(double var0, double var2, double var4, double var6) {
        for (double[] adouble : LIST) {
            double d0 = adouble[0] - var0;
            double d1 = adouble[1] - var2;
            double d2 = adouble[2] - var4;
            if (d0 * d0 + d1 * d1 + d2 * d2 < var6 * var6) {
                return true;
            }
        }

        return false;
    }

    private static int lightColor(LightFlags empty, int var1, int[] var2, boolean var3, int var4, int below, int var6) {
        return switch (empty.kind[var1]) {
            case 1 -> 0xFF000000 | var4;
            case 2 -> -11696661;
            case 3 -> -38098;
            default -> {
                int i = var3 ? Math.clamp((long)((int)(((double)below - empty.y[var1]) / Math.max(1.0, (double)(below - var6)) * 15.0)), 0, 15) : empty.level[var1];
                yield 0xFF000000 | var2[i];
            }
        };
    }
}
