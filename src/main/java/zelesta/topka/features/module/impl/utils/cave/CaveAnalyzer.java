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
    private static ClientWorld clientWorld;
    private static CaveWorker.Data_mr dataMr;
    private static int intValue;
    private static String text = "";
    private static Long longValue;
    private static long longValue2;
    private static CaveWorker.Trust trust = CaveWorker.Trust.CHECK;
    private static boolean flag;
    private static boolean flag2;
    private static int intValue2;
    private static int intValue3;
    private static int intValue4;
    private static int intValue5;
    private static List<DugRooms.Cave> caves = List.of();
    private static List<TunnelStretches.Tunnel> tunnels = List.of();
    private static List<TunnelFinder.Room> rooms = List.of();
    private static LightFlags lightFlags = LightFlags.empty();
    private static CaveWorker.Seed seed = CaveWorker.Seed.NONE;
    private static boolean flag3;
    private static int intValue6;
    private static BlockPos lastFinding;

    private CaveAnalyzer() {
    }

    public static String kind(TunnelStretches.Tunnel var0) {
        return var0.climb() > 6.0 ? "Sloping" : (var0.slant() > 5.0 ? "Slanting" : "Straight");
    }

    public static void stop() {
        if (caveWorker != null) {
            caveWorker.stop();
            caveWorker = null;
        }

        dataMr = null;
        clientWorld = null;
        LONG2_INT_LINKED_OPEN_HASH_MAP.clear();
        LONG_OPEN_HASH_SET.clear();
        priv_aane();
        text = "";
        longValue = null;
        trust = CaveWorker.Trust.CHECK;
        caves = List.of();
        tunnels = List.of();
        rooms = List.of();
        lightFlags = LightFlags.empty();
        seed = CaveWorker.Seed.NONE;
        flag3 = false;
        LIST.clear();
        lastFinding = null;
        CaveLights.forget();
        SeedGround.release();
        CaveSeed.release();
    }

    public static void tick(zelesta.topka.features.module.impl.utils.CaveAnalyzer var0) {
        intValue++;
        ClientWorld clientworld = mc.world;
        if (clientworld != null && mc.player != null) {
            if (clientworld != clientWorld) {
                stop();
                clientWorld = clientworld;
                flag2 = false;
                caveWorker = new CaveWorker();
                caveWorker.start();
            }

            caveWorker.tick(intValue, var0.maxBoxes.getValue().intValue());
            boolean flagx = clientworld.getRegistryKey() == World.OVERWORLD;
            priv_yne(var0, clientworld, flagx);
            int i = mc.player.getChunkPos().x;
            int j = mc.player.getChunkPos().z;
            int k = var0.range.getValue().intValue();
            boolean flag1 = var0.light.getValue() || !var0.labels.is("Off");
            boolean flag2x = var0.source.is("Seed");
            CaveWorker.Data_mr caveworker$data_mr = new CaveWorker.Data_mr(
                i,
                j,
                k,
                longValue,
                trust,
                flag2x,
                flagx && flag1,
                var0.tunnels.getValue(),
                var0.narrow.getValue(),
                var0.rooms.getValue(),
                (double)var0.shortest.getValue().floatValue(),
                var0.behind.getValue()
            );
            if (!caveworker$data_mr.equals(dataMr)) {
                dataMr = caveworker$data_mr;
                caveWorker.ask(caveworker$data_mr);
            }

            caveWorker.eye(mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ());
            boolean flag3x = flag2x && longValue != null && (trust != CaveWorker.Trust.CHECK || seed != CaveWorker.Seed.WRONG);
            priv_nne(clientworld, i, j, flag3x ? 8 : Math.max(8, k + 1));
            CaveWorker.Data_ms caveworker$data_ms = caveWorker.result();
            if (caveworker$data_ms != null) {
                priv_bnf(var0, caveworker$data_ms);
            }

            if (var0.alerts.getValue() && flag3 && intValue % 10 == 0) {
                priv_tnf(var0);
            }
        } else if (caveWorker != null) {
            stop();
        }
    }

    public static BlockPos lastFinding() {
        return lastFinding;
    }

    public static void chunkLoaded(WorldChunk var0) {
        if (caveWorker != null) {
            LONG2_INT_LINKED_OPEN_HASH_MAP.put(var0.getPos().toLong(), intValue + 2);
        }
    }

    public static void blockChanged(BlockPos var0) {
        if (caveWorker != null && clientWorld != null && var0.getY() < clientWorld.getBottomY() + 128) {
            long i = ChunkPos.toLong(var0.getX() >> 4, var0.getZ() >> 4);
            if (!LONG2_INT_LINKED_OPEN_HASH_MAP.containsKey(i)) {
                LONG2_INT_LINKED_OPEN_HASH_MAP.put(i, intValue + 12);
            }
        }
    }

    public static void chunkUnloaded(WorldChunk var0) {
        long i = var0.getPos().toLong();
        LONG2_INT_LINKED_OPEN_HASH_MAP.remove(i);
        LONG_OPEN_HASH_SET.remove(i);
    }

    public static void draw(RenderEvent var0, BufferAllocator var1, zelesta.topka.features.module.impl.utils.CaveAnalyzer var2) {
        LightFlags lightflags = lightFlags;
        if (caveWorker != null && lightflags.count != 0 && mc.world != null) {
            boolean flagx = var2.light.getValue();
            if (flagx || lightflags.dugCount != 0) {
                Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
                Matrix4f matrix4f = var0.getMatrixStack().peek().getPositionMatrix();
                boolean flag1 = var2.colours.is("Depth");
                int[] aint = AccentNames.of(var2.colours.getValue());
                float f = var2.strength.getValue();
                float f1 = var2.size.getValue();
                int i = var2.dug.getValue() & 16777215;
                int j = var2.below.getValue().intValue();
                int k = Math.min(var2.above.getValue().intValue(), j - 4);
                int[] aint1 = new int[4];
                Immediate immediate = VertexConsumerProvider.immediate(var1);
                VertexConsumer vertexconsumer = immediate.getBuffer(EntityEsp.BOX_FILL_LAYER);

                for (int l = 0; l < lightflags.count; l++) {
                    boolean flag2x = lightflags.kind[l] == 1;
                    if (flag2x || flagx && !(lightflags.y[l] > (double)j) && !(lightflags.y[l] < (double)k)) {
                        int i1 = priv_knf(lightflags, l, aint, flag1, i, j, k);
                        int j1 = flag2x ? Math.min(255, (int)(f * 150.0F)) : Math.min(255, (int)(f * (22.0F + (float)(78 * lightflags.weight[l]) / 255.0F)));
                        Arrays.fill(aint1, i1);
                        double d0 = (double)lightflags.edge[l] * (flag2x ? 0.5 : (double)f1 * 0.5);
                        EntityEsp.drawBoxFill(
                            vertexconsumer,
                            matrix4f,
                            lightflags.x[l] - d0 - vec3d.x,
                            lightflags.y[l] - d0 - vec3d.y,
                            lightflags.z[l] - d0 - vec3d.z,
                            lightflags.x[l] + d0 - vec3d.x,
                            lightflags.y[l] + d0 - vec3d.y,
                            lightflags.z[l] + d0 - vec3d.z,
                            aint1,
                            j1
                        );
                    }
                }

                if (lightflags.dugCount > 0) {
                    VertexConsumer vertexconsumer1 = immediate.getBuffer(EntityEsp.BOX_LINE_LAYER);
                    Arrays.fill(aint1, 0xFF000000 | i);

                    for (int k1 = 0; k1 < lightflags.dugCount; k1++) {
                        double d1 = (double)lightflags.edge[k1] * 0.5;
                        EntityEsp.drawBoxOutline(
                            vertexconsumer1,
                            matrix4f,
                            lightflags.x[k1] - d1 - vec3d.x,
                            lightflags.y[k1] - d1 - vec3d.y,
                            lightflags.z[k1] - d1 - vec3d.z,
                            lightflags.x[k1] + d1 - vec3d.x,
                            lightflags.y[k1] + d1 - vec3d.y,
                            lightflags.z[k1] + d1 - vec3d.z,
                            aint1,
                            Math.min(255, (int)(f * 210.0F)),
                            10.0,
                            0.01
                        );
                    }
                }

                immediate.draw();
            }
        }
    }

    public static List<TunnelStretches.Tunnel> tunnels() {
        return tunnels;
    }

    public static List<TunnelFinder.Room> rooms() {
        return rooms;
    }

    public static double[] near(TunnelStretches.Tunnel var0, Vec3d var1) {
        double[] adouble = null;
        double d0 = Double.MAX_VALUE;

        for (int i = 1; i < var0.x().length; i++) {
            double d1 = var0.x()[i - 1];
            double d2 = var0.y()[i - 1] + 1.5;
            double d3 = var0.z()[i - 1];
            double d4 = var0.x()[i] - d1;
            double d5 = var0.y()[i] + 1.5 - d2;
            double d6 = var0.z()[i] - d3;
            double d7 = d4 * d4 + d5 * d5 + d6 * d6;
            double d8 = d7 < 1.0E-6
                ? 0.0
                : Math.clamp(((var1.x - d1) * d4 + (var1.y - d2) * d5 + (var1.z - d3) * d6) / d7, 0.0, 1.0);
            double d9 = d1 + d4 * d8;
            double d10 = d2 + d5 * d8;
            double d11 = d3 + d6 * d8;
            double d12 = (d9 - var1.x) * (d9 - var1.x)
                + (d10 - var1.y) * (d10 - var1.y)
                + (d11 - var1.z) * (d11 - var1.z);
            if (d12 < d0) {
                d0 = d12;
                adouble = new double[]{d9, d10, d11};
            }
        }

        return adouble;
    }

    private static void priv_aane() {
        flag = false;
        intValue5 = 0;
        intValue2 = intValue;
        LONG_OPEN_HASH_SET_2.clear();
    }

    private static void priv_yne(zelesta.topka.features.module.impl.utils.CaveAnalyzer var0, ClientWorld var1, boolean var2) {
        if (!var2) {
            longValue = null;
            trust = CaveWorker.Trust.CHECK;
        } else {
            String s = var0.seed.getValue().trim();
            if (!s.equals(text)) {
                text = s;
                longValue = priv_bbne(s);
                longValue2 = longValue == null ? 0L : BiomeAccess.hashSeed(longValue);
                flag2 = false;
                priv_aane();
            }

            if (longValue != null) {
                boolean flagx = longValue2 == ((BiomeAccessAccessor)var1.getBiomeAccess()).zelesta$getSeed();
                boolean flag1 = s.equals("6608149111735331168");
                CaveWorker.Trust caveworker$trust = !flagx && (!flag1 || !FinderReport.onDonut())
                    ? (flag1 ? CaveWorker.Trust.CHECK : CaveWorker.Trust.TYPED)
                    : CaveWorker.Trust.KNOWN;
                if (caveworker$trust != trust) {
                    trust = caveworker$trust;
                    priv_aane();
                }

                if (flag) {
                    int i = mc.player.getChunkPos().x;
                    int j = mc.player.getChunkPos().z;
                    if (seed == CaveWorker.Seed.WRONG && Math.max(Math.abs(i - intValue3), Math.abs(j - intValue4)) >= 10) {
                        priv_aane();
                    }
                } else {
                    priv_anf(var1);
                }
            }
        }
    }

    private static void priv_tnf(zelesta.topka.features.module.impl.utils.CaveAnalyzer var0) {
        if (intValue - intValue6 >= 80) {
            Vec3d vec3d = mc.player.getEntityPos();
            int i = 0;
            TunnelStretches.Tunnel tunnelstretches$tunnel = null;
            TunnelFinder.Room tunnelfinder$room = null;
            double d0 = 0.0;

            for (TunnelStretches.Tunnel tunnelstretches$tunnel1 : tunnels) {
                double[] adouble = near(tunnelstretches$tunnel1, vec3d);
                if (adouble != null && priv_cnf(tunnelstretches$tunnel1, adouble, vec3d)) {
                    i++;
                    if (tunnelstretches$tunnel == null || tunnelstretches$tunnel1.length() > tunnelstretches$tunnel.length()) {
                        tunnelstretches$tunnel = tunnelstretches$tunnel1;
                        d0 = vec3d.distanceTo(new Vec3d(adouble[0], adouble[1], adouble[2]));
                    }
                }
            }

            for (TunnelFinder.Room tunnelfinder$room1 : rooms) {
                double d1 = vec3d.distanceTo(new Vec3d(tunnelfinder$room1.x(), tunnelfinder$room1.y(), tunnelfinder$room1.z()));
                if (tunnelfinder$room1.blocks() >= 80 && !priv_jnf(tunnelfinder$room1.x(), tunnelfinder$room1.y(), tunnelfinder$room1.z(), 10.0)) {
                    priv_hnf(tunnelfinder$room1.x(), tunnelfinder$room1.y(), tunnelfinder$room1.z());
                    if (d1 >= 8.0 && tunnelstretches$tunnel == null && tunnelfinder$room == null) {
                        tunnelfinder$room = tunnelfinder$room1;
                        d0 = d1;
                    }
                }
            }

            String s1;
            String s2;
            BlockPos blockpos;
            if (tunnelstretches$tunnel != null) {
                s1 = i > 1 ? "Tunnels found" : (tunnelstretches$tunnel.drill() ? "Drill tunnel found" : "Narrow tunnel found");
                s2 = String.format(
                    Locale.ROOT,
                    "%s, %d blocks long, %d blocks away",
                    kind(tunnelstretches$tunnel),
                    Math.round(tunnelstretches$tunnel.length()),
                    Math.round(d0)
                );
                blockpos = BlockPos.ofFloored(
                    tunnelstretches$tunnel.middle(tunnelstretches$tunnel.x()),
                    tunnelstretches$tunnel.middle(tunnelstretches$tunnel.y()),
                    tunnelstretches$tunnel.middle(tunnelstretches$tunnel.z())
                );
            } else {
                if (tunnelfinder$room == null) {
                    return;
                }

                s1 = "Dug room found";
                s2 = String.format(Locale.ROOT, "%d x %d, %d blocks away", tunnelfinder$room.width(), tunnelfinder$room.depth(), Math.round(d0));
                blockpos = BlockPos.ofFloored(tunnelfinder$room.x(), tunnelfinder$room.y(), tunnelfinder$room.z());
            }

            intValue6 = intValue;
            lastFinding = blockpos;
            FinderReport.announce("Cave Analyzer", s1 + ": " + s2, var0.toast.getValue());
            if (var0.sound.getValue()) {
                mc.player.playSound((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), 0.7F, 1.2F);
            }

            if (var0.log.getValue()) {
                String s = FinderReport.coordinates(blockpos);
                FinderReport.log("caves.txt", s1 + ", " + s2 + " at " + s);
            }
        }
    }

    private static void priv_nne(ClientWorld var0, int var1, int var2, int var3) {
        if (intValue % 20 == 0) {
            int i = Math.max(var3, 12);
            LONG_OPEN_HASH_SET.removeIf(var3x -> priv_mne(var3x, var1, var2) > i);

            for (int j = -var3; j <= var3; j++) {
                for (int k = -var3; k <= var3; k++) {
                    long l = ChunkPos.toLong(var1 + k, var2 + j);
                    if (!LONG_OPEN_HASH_SET.contains(l)
                        && !LONG2_INT_LINKED_OPEN_HASH_MAP.containsKey(l)
                        && var0.getChunkManager().getChunk(var1 + k, var2 + j, ChunkStatus.FULL, false) != null) {
                        LONG2_INT_LINKED_OPEN_HASH_MAP.put(l, intValue);
                    }
                }
            }
        }

        if (!LONG2_INT_LINKED_OPEN_HASH_MAP.isEmpty()) {
            long j1 = System.nanoTime();
            ObjectBidirectionalIterator objectbidirectionaliterator = LONG2_INT_LINKED_OPEN_HASH_MAP.long2IntEntrySet().fastIterator();

            while (objectbidirectionaliterator.hasNext()) {
                Entry entry = (Entry)objectbidirectionaliterator.next();
                if (entry.getIntValue() - intValue <= 0) {
                    long i1 = entry.getLongKey();
                    objectbidirectionaliterator.remove();
                    if (priv_mne(i1, var1, var2) <= var3) {
                        WorldChunk worldchunk = var0.getChunkManager()
                            .getChunk(ChunkPos.getPackedX(i1), ChunkPos.getPackedZ(i1), ChunkStatus.FULL, false);
                        if (worldchunk instanceof WorldChunk && !worldchunk.isEmpty()) {
                            LONG_OPEN_HASH_SET.add(i1);
                            caveWorker.give(BlockKinds.take(worldchunk));
                        }

                        if (System.nanoTime() - j1 > 700000L) {
                            return;
                        }
                    }
                }
            }
        }
    }

    private static int priv_mne(long var0, int var2, int var3) {
        return Math.max(Math.abs(ChunkPos.getPackedX(var0) - var2), Math.abs(ChunkPos.getPackedZ(var0) - var3));
    }

    private static Long priv_bbne(String var0) {
        if (var0.isEmpty()) {
            return null;
        } else {
            try {
                return Long.parseLong(var0);
            } catch (NumberFormatException var2) {
                return (long)var0.hashCode();
            }
        }
    }

    private static void priv_bnf(zelesta.topka.features.module.impl.utils.CaveAnalyzer var0, CaveWorker.Data_ms var1) {
        lightFlags = var1.lights();
        caves = var1.caves();
        tunnels = var1.tunnels();
        rooms = var1.rooms();
        flag3 = var1.whole();
        if (var1.seed() == CaveWorker.Seed.WRONG && seed != CaveWorker.Seed.WRONG && !flag2) {
            flag2 = true;
            if (var0.source.is("Seed") && trust != CaveWorker.Trust.KNOWN) {
                FinderReport.announce(
                    "Cave Analyzer",
                    trust == CaveWorker.Trust.CHECK
                        ? "This seed is not this world's. Caves come from loaded chunks."
                        : "The ground here does not match your seed. Caves may be off.",
                    var0.toast.getValue()
                );
            }
        }

        seed = var1.seed();
    }

    public static List<CaveSeed.Dug> dug() {
        ArrayList arraylist = new ArrayList(tunnels.size() + rooms.size());

        for (TunnelStretches.Tunnel tunnelstretches$tunnel : tunnels) {
            arraylist.add(
                new CaveSeed.Dug(
                    true,
                    tunnelstretches$tunnel.drill(),
                    false,
                    tunnelstretches$tunnel.x(),
                    tunnelstretches$tunnel.y(),
                    tunnelstretches$tunnel.z(),
                    tunnelstretches$tunnel.length()
                )
            );
        }

        for (TunnelFinder.Room tunnelfinder$room : rooms) {
            boolean flagx = Math.max(tunnelfinder$room.width(), tunnelfinder$room.depth()) <= 3 && tunnelfinder$room.height() >= 8;
            arraylist.add(
                new CaveSeed.Dug(
                    false,
                    false,
                    flagx,
                    new double[]{tunnelfinder$room.x()},
                    new double[]{tunnelfinder$room.y()},
                    new double[]{tunnelfinder$room.z()},
                    (double)tunnelfinder$room.blocks()
                )
            );
        }

        return arraylist;
    }

    public static List<DugRooms.Cave> caves() {
        return caves;
    }

    private static void priv_anf(ClientWorld var0) {
        int i = mc.player.getChunkPos().x;
        int j = mc.player.getChunkPos().z;
        int k = 0;

        for (int l = 0; l <= 6 && k < 2 && intValue5 < 64; l++) {
            int i1 = 2 * l + 1;

            for (int j1 = 0; j1 < i1 * i1 && k < 2 && intValue5 < 64; j1++) {
                int k1 = j1 % i1 - l;
                int l1 = j1 / i1 - l;
                if (Math.max(Math.abs(k1), Math.abs(l1)) == l && !LONG_OPEN_HASH_SET_2.contains(ChunkPos.toLong(i + k1, j + l1))) {
                    WorldChunk worldchunk1 = var0.getChunkManager().getChunk(i + k1, j + l1, ChunkStatus.FULL, false);
                    if (worldchunk1 instanceof WorldChunk) {
                        WorldChunk worldchunk = worldchunk1;
                        if (!worldchunk1.isEmpty()) {
                            LONG_OPEN_HASH_SET_2.add(worldchunk1.getPos().toLong());
                            k++;

                            for (int l2 = 0; l2 < 2 && intValue5 < 64; l2++) {
                                int i2 = l2 * 8 + 4;
                                int j2 = l2 * 7 + 3;
                                int k2 = BlockKinds.surface(worldchunk, i2, j2);
                                if (k2 != Integer.MIN_VALUE) {
                                    INT_VALUES[intValue5 * 3] = (worldchunk.getPos().x << 4) + i2;
                                    INT_VALUES[intValue5 * 3 + 1] = (worldchunk.getPos().z << 4) + j2;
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
            intValue3 = i;
            intValue4 = j;
            caveWorker.samples(Arrays.copyOf(INT_VALUES, intValue5 * 3));
        }
    }

    private static void priv_hnf(double var0, double var2, double var4) {
        if (!priv_jnf(var0, var2, var4, 4.0)) {
            LIST.add(new double[]{var0, var2, var4});
            if (LIST.size() > 4000) {
                LIST.subList(0, 1000).clear();
            }
        }
    }

    public static Long seedHere() {
        return caveWorker != null && (trust != CaveWorker.Trust.CHECK || seed == CaveWorker.Seed.FITS) ? longValue : null;
    }

    private static boolean priv_cnf(TunnelStretches.Tunnel var0, double[] var1, Vec3d var2) {
        int i = var0.x().length - 1;
        int j = 0;
        double[] adouble = new double[]{
            var0.x()[0], var0.y()[0], var0.z()[0], var0.x()[i], var0.y()[i], var0.z()[i], var0.middle(var0.x()), var0.middle(var0.y()), var0.middle(var0.z())
        };

        for (int b0 = 0; b0 < 9; b0 += 3) {
            j += priv_jnf(adouble[b0], adouble[b0 + 1], adouble[b0 + 2], 12.0) ? 1 : 0;
        }

        for (double d2 = 0.0; d2 <= 1.0; d2 += 8.0 / Math.max(8.0, var0.length())) {
            double d0 = d2 * (double)i;
            int k = Math.min(i - 1, (int)d0);
            double d1 = d0 - (double)k;
            priv_hnf(
                var0.x()[k] + (var0.x()[k + 1] - var0.x()[k]) * d1,
                var0.y()[k] + (var0.y()[k + 1] - var0.y()[k]) * d1,
                var0.z()[k] + (var0.z()[k + 1] - var0.z()[k]) * d1
            );
        }

        return j == 0 && var2.distanceTo(new Vec3d(var1[0], var1[1], var1[2])) > 4.5;
    }

    private static boolean priv_jnf(double var0, double var2, double var4, double var6) {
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

    private static int priv_knf(LightFlags var0, int var1, int[] var2, boolean var3, int var4, int var5, int var6) {
        return switch (var0.kind[var1]) {
            case 1 -> 0xFF000000 | var4;
            case 2 -> -11696661;
            case 3 -> -38098;
            default -> {
                int i = var3 ? Math.clamp((long)((int)(((double)var5 - var0.y[var1]) / Math.max(1.0, (double)(var5 - var6)) * 15.0)), 0, 15) : var0.level[var1];
                yield 0xFF000000 | var2[i];
            }
        };
    }
}
