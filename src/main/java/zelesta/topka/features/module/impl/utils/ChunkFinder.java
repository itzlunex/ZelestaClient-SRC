package zelesta.topka.features.module.impl.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.Load;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.Unload;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.block.BambooBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.CocoaBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.block.KelpBlock;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.block.CaveVinesHeadBlock;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.math.BlockPos.Mutable;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ButtonSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.api.settings.impl.StringSetting;
import zelesta.topka.features.module.impl.player.basefinder.FinderReport;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.BlockChangeEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.render.BoxPipeline;

@ModuleInfo(
    name = "Chunk Finder",
    desc = "Marks player chunks",
    category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public final class ChunkFinder extends Module {
    private static final int INT_VALUE = 2;
    private static final int INT_VALUE_2 = 10000;
    private static final int INT_VALUE_3 = 192;
    private static final int INT_VALUE_4 = 8192;
    private static final long LONG_VALUE = 30000L;
    private final ModeSetting mode = new ModeSetting(this, "Mode", "Combined", "Base Chunks", "Live Activity", "Newly Loaded")
        .alias("Sus Chunks", "Base Chunks")
        .alias("New Chunks", "Newly Loaded");
    private final NumberSetting scanRadiusChunks = new NumberSetting(this, "Scan Radius (chunks)", 6.0F, 2.0F, 16.0F, 1.0F);
    private final BooleanSetting playerBlocks = new BooleanSetting(this, "Player Blocks", true);
    private final BooleanSetting lightAnomalies = new BooleanSetting(this, "Light Anomalies", true);
    private final BooleanSetting growthClusters = new BooleanSetting(this, "Growth Clusters", true);
    private final NumberSetting grownPlants = new NumberSetting(this, "Grown Plants", 6.0F, 2.0F, 30.0F, 1.0F).setVisible(this.growthClusters::getValue);
    private final NumberSetting activityThreshold = new NumberSetting(this, "Activity Threshold", 6.0F, 3.0F, 30.0F, 1.0F);
    private final NumberSetting maxAnomalyY = new NumberSetting(this, "Max Anomaly Y", 30.0F, -60.0F, 100.0F, 5.0F);
    private final StringSetting keywords = new StringSetting(this, "Keywords", "владелец,owner,base,baza,clan,region");
    private final BooleanSetting anyNamedStand = new BooleanSetting(this, "Any named stand", false);
    private final BooleanSetting notifications = new BooleanSetting(this, "Notifications", true);
    private final BooleanSetting soundAlert = new BooleanSetting(this, "Sound Alert", true);
    private final BooleanSetting logToFile = new BooleanSetting(this, "Log to File", true);
    private final ColorSetting baseColor = new ColorSetting(this, "Base Color", -42645);
    private final ColorSetting susColor = new ColorSetting(this, "Sus Color", -20892);
    private final ColorSetting newChunkColor = new ColorSetting(this, "New Chunk Color", -13509130);
    private final BufferAllocator bufferAllocator = new BufferAllocator(65536);
    private final Set<ChunkPos> set = new LinkedHashSet<>();
    private final Set<ChunkPos> set2 = new LinkedHashSet<>();
    private final Map<ChunkPos, ChunkFinder.Data_kt> map = new LinkedHashMap<>();
    private final Map<ChunkPos, ChunkFinder.Data_kt> map2 = new LinkedHashMap<>();
    private final Map<ChunkPos, ChunkFinder.Data_kt> map3 = new LinkedHashMap<>();
    private final Map<ChunkPos, Map<Long, Long>> map4 = new HashMap<>();
    private final Map<ChunkPos, Long> map5 = new HashMap<>();
    private final Mutable mutable = new Mutable();
    private BlockPos blockPos;
    private ChunkFinder.Data_kt dataKt;
    private long longValue;
    private long longValue2;
    private boolean flag;

    public ChunkFinder() {
        new ButtonSetting(this, "Test Chunk", this::priv_rmq);
        new ButtonSetting(this, "Save last waypoint", () -> FinderReport.saveWaypoint("Chunk finding", this.blockPos, this.baseColor.getValue()));
        new ButtonSetting(this, "Open suschunks.txt", () -> FinderReport.openLog("suschunks.txt"));
        new ButtonSetting(this, "Clear Findings", this::priv_xmq);
        ClientChunkEvents.CHUNK_LOAD.register((Load)(var1, var2) -> {
            if (this.isEnabled() && var1 == mc.world && mc.player != null) {
                ChunkPos chunkpos = var2.getPos();
                boolean flagx = this.set2.add(chunkpos);
                if (this.set2.size() > 8192) {
                    this.set2.remove(this.set2.iterator().next());
                }

                if (this.priv_mmp(chunkpos)) {
                    if (this.priv_dmq()) {
                        this.set.add(chunkpos);
                    }

                    if (this.flag && flagx && this.mode.is("Newly Loaded")) {
                        BlockPos blockpos = new BlockPos(chunkpos.getStartX() + 8, mc.player.getBlockY(), chunkpos.getStartZ() + 8);
                        priv_kmq(this.map3, chunkpos, new ChunkFinder.Data_kt(blockpos, "Loaded during this session", System.currentTimeMillis() + 45000L));
                    }
                }
            }
        });
        ClientChunkEvents.CHUNK_UNLOAD.register((Unload)(var1, var2) -> {
            if (var1 == mc.world) {
                ChunkPos chunkpos = var2.getPos();
                this.set.remove(chunkpos);
                this.map5.remove(chunkpos);
                this.map.remove(chunkpos);
                this.map2.remove(chunkpos);
                this.map3.remove(chunkpos);
                this.map4.remove(chunkpos);
            }
        });
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.world != null && mc.player != null) {
            long i = System.currentTimeMillis();
            if (!this.flag) {
                this.priv_nmp(true);
                this.flag = true;
            }

            this.map2.values().removeIf(var2x -> var2x.until <= i);
            this.map3.values().removeIf(var2x -> var2x.until <= i);
            if (!this.priv_dmq()) {
                this.set.clear();
            }

            if (i >= this.longValue) {
                this.longValue = i + 2500L;
                this.map4.values().forEach(var2x -> var2x.values().removeIf(var2xx -> i - var2xx > 10000L));
                this.map4.values().removeIf(Map::isEmpty);
                if (this.priv_dmq()) {
                    this.priv_nmp(false);
                }
            }

            for (int j = 0; j < 2 && !this.set.isEmpty(); j++) {
                Iterator iterator = this.set.iterator();
                ChunkPos chunkpos = (ChunkPos)iterator.next();
                iterator.remove();
                if (this.priv_mmp(chunkpos)) {
                    WorldChunk worldchunk = mc.world.getChunkManager().getWorldChunk(chunkpos.x, chunkpos.z);
                    if (worldchunk != null) {
                        this.map5.put(chunkpos, i);
                        ChunkFinder.Data_kt chunkfinder$data_kt = this.priv_ymp(worldchunk);
                        if (chunkfinder$data_kt == null) {
                            this.map.remove(chunkpos);
                        } else {
                            boolean flagx = !this.map.containsKey(chunkpos);
                            priv_kmq(this.map, chunkpos, chunkfinder$data_kt);
                            if (flagx) {
                                this.priv_hmq(chunkfinder$data_kt, i);
                            }
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    public void onBlockChange(BlockChangeEvent var1) {
        if (mc.world != null
            && mc.player != null
            && this.priv_qmq()
            && (priv_amq(var1.before) || priv_amq(var1.after) || this.growthClusters.getValue() && (priv_jmq(var1.before) || priv_jmq(var1.after)))) {
            ChunkPos chunkpos = new ChunkPos(var1.pos);
            if (this.priv_mmp(chunkpos)) {
                long i = System.currentTimeMillis();
                Map<Long, Long> mapx = this.map4.computeIfAbsent(chunkpos, var0 -> new HashMap<>());
                mapx.values().removeIf(var2x -> i - var2x > 10000L);
                mapx.put(var1.pos.asLong(), i);
                if (mapx.size() >= this.activityThreshold.getValue().intValue()) {
                    BlockPos blockpos = var1.pos.toImmutable();
                    int j = mapx.size();
                    ChunkFinder.Data_kt chunkfinder$data_kt = new ChunkFinder.Data_kt(blockpos, j + " nearby block changes", i + 30000L);
                    boolean flagx = !this.map2.containsKey(chunkpos);
                    priv_kmq(this.map2, chunkpos, chunkfinder$data_kt);
                    if (flagx) {
                        this.priv_hmq(chunkfinder$data_kt, i);
                    }

                    mapx.clear();
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_xmq();
    }

    private ChunkFinder.Data_kt priv_ymp(WorldChunk var1) {
        ChunkPos chunkpos = var1.getPos();
        BlockPos blockpos = this.priv_aamp(chunkpos);
        if (blockpos != null) {
            return new ChunkFinder.Data_kt(blockpos, "Named armor stand", Long.MAX_VALUE);
        } else {
            boolean flagx = this.playerBlocks.getValue();
            boolean flag1 = this.lightAnomalies.getValue();
            boolean flag2 = this.growthClusters.getValue();
            if (!flagx && !flag1 && !flag2) {
                return null;
            } else {
                ChunkSection[] achunksection = var1.getSectionArray();
                Mutable mutablex = new Mutable();
                int i = 0;
                int j = 0;
                int k = 0;
                int l = 0;
                BlockPos blockpos1 = null;
                BlockPos blockpos2 = null;
                int i1 = this.maxAnomalyY.getValue().intValue();

                for (int j1 = 0; j1 < achunksection.length; j1++) {
                    ChunkSection chunksection = achunksection[j1];
                    if (chunksection != null && !chunksection.isEmpty() && chunksection.hasAny(ChunkFinder::priv_bbmp)) {
                        int k1 = var1.getBottomY() + (j1 << 4);

                        for (int l1 = 0; l1 < 16; l1++) {
                            for (int i2 = 0; i2 < 16; i2++) {
                                for (int j2 = 0; j2 < 16; j2++) {
                                    BlockState blockstate = chunksection.getBlockState(j2, l1, i2);
                                    int k2 = k1 + l1;
                                    mutablex.set(chunkpos.getStartX() + j2, k2, chunkpos.getStartZ() + i2);
                                    if (flagx && k2 <= i1 && priv_amq(blockstate)) {
                                        if (blockstate.isIn(BlockTags.BEDS)
                                            || blockstate.isOf(Blocks.BEACON)
                                            || blockstate.isOf(Blocks.ENCHANTING_TABLE)
                                            || blockstate.isOf(Blocks.RESPAWN_ANCHOR)) {
                                            BlockPos blockpos3 = mutablex.toImmutable();
                                            String s = blockstate.getBlock().getName().getString();
                                            return new ChunkFinder.Data_kt(blockpos3, "Placed " + s, Long.MAX_VALUE);
                                        }

                                        if (blockpos1 == null) {
                                            blockpos1 = mutablex.toImmutable();
                                        }

                                        i++;
                                    }

                                    if (flag1 && k2 <= i1 && priv_bmq(blockstate)) {
                                        if (blockpos1 == null) {
                                            blockpos1 = mutablex.toImmutable();
                                        }

                                        j++;
                                    }

                                    if (flag2 && blockstate.isOf(Blocks.AMETHYST_CLUSTER)) {
                                        if (blockpos2 == null) {
                                            blockpos2 = mutablex.toImmutable();
                                        }

                                        l++;
                                    } else if (flag2 && priv_tmq(blockstate) && this.priv_cmq(var1, blockstate, mutablex)) {
                                        if (blockpos2 == null) {
                                            blockpos2 = mutablex.toImmutable();
                                        }

                                        k++;
                                    }
                                }
                            }
                        }
                    }
                }

                if (i < 4 && (i < 2 || j < 3)) {
                    return k < this.grownPlants.getValue().intValue() && l < 12
                        ? null
                        : new ChunkFinder.Data_kt(blockpos2, "Growth concentration (" + k + " fully grown plants, " + l + " amethyst clusters)", Long.MAX_VALUE);
                } else {
                    return new ChunkFinder.Data_kt(blockpos1, i + " built blocks, " + j + " lights below Y " + i1, Long.MAX_VALUE);
                }
            }
        }
    }

    private static boolean priv_bmq(BlockState var0) {
        return var0.isOf(Blocks.REDSTONE_LAMP)
            || var0.isOf(Blocks.LANTERN)
            || var0.isOf(Blocks.SOUL_LANTERN)
            || var0.isOf(Blocks.SEA_LANTERN)
            || var0.isOf(Blocks.SHROOMLIGHT)
            || var0.isOf(Blocks.TORCH)
            || var0.isOf(Blocks.WALL_TORCH);
    }

    private static boolean priv_tmq(BlockState var0) {
        return var0.isOf(Blocks.KELP)
            || var0.isOf(Blocks.CAVE_VINES)
            || var0.isOf(Blocks.VINE)
            || var0.isOf(Blocks.BAMBOO)
            || var0.isOf(Blocks.COCOA);
    }

    public List<BlockPos> clueSpots() {
        ArrayList arraylist = new ArrayList();

        for (ChunkFinder.Data_kt chunkfinder$data_kt : this.map.values()) {
            arraylist.add(chunkfinder$data_kt.pos());
        }

        for (ChunkFinder.Data_kt chunkfinder$data_kt1 : this.map2.values()) {
            arraylist.add(chunkfinder$data_kt1.pos());
        }

        return arraylist;
    }

    private boolean priv_cmq(WorldChunk var1, BlockState var2, BlockPos var3) {
        if (var2.isOf(Blocks.KELP)) {
            int k = (Integer)var2.get(KelpBlock.AGE);
            if (k == 25) {
                return true;
            } else {
                BlockState blockstate1 = var1.getBlockState(this.mutable.set(var3).move(0, 1, 0));
                return !blockstate1.isOf(Blocks.WATER) && !blockstate1.isIn(BlockTags.ICE);
            }
        } else if (var2.isOf(Blocks.CAVE_VINES)) {
            return (Integer)var2.get(CaveVinesHeadBlock.AGE) == 25;
        } else if (var2.isOf(Blocks.COCOA)) {
            return (Integer)var2.get(CocoaBlock.AGE) == 2;
        } else if (var2.isOf(Blocks.VINE)) {
            BlockState blockstate = var1.getBlockState(this.mutable.set(var3).move(0, -1, 0));
            if (!blockstate.isOf(Blocks.VINE) && !blockstate.isAir()) {
                int j = 1;

                while (j < 7 && var1.getBlockState(this.mutable.set(var3).move(0, j, 0)).isOf(Blocks.VINE)) {
                    j++;
                }

                return j == 7;
            } else {
                return false;
            }
        } else if ((Integer)var2.get(BambooBlock.STAGE) == 1
            && !var1.getBlockState(this.mutable.set(var3).move(0, 1, 0)).isOf(Blocks.BAMBOO)) {
            int i = 1;

            while (i <= 17 && var1.getBlockState(this.mutable.set(var3).move(0, -i, 0)).isOf(Blocks.BAMBOO)) {
                i++;
            }

            return i >= 12 && i <= 16;
        } else {
            return false;
        }
    }

    private void priv_nmp(boolean var1) {
        ChunkPos chunkpos = mc.player.getChunkPos();
        int i = Math.min(this.scanRadiusChunks.getValue().intValue(), (Integer)mc.options.getViewDistance().getValue());

        for (int j = -i; j <= i; j++) {
            for (int k = -i; k <= i; k++) {
                int l = chunkpos.x + j;
                int i1 = chunkpos.z + k;
                if (mc.world.getChunkManager().getWorldChunk(l, i1) != null) {
                    ChunkPos chunkpos1 = new ChunkPos(l, i1);
                    if (var1) {
                        this.set2.add(chunkpos1);
                    }

                    Long olong = this.map5.get(chunkpos1);
                    if (this.priv_dmq() && (olong == null || System.currentTimeMillis() - olong > 30000L)) {
                        this.set.add(chunkpos1);
                    }
                }
            }
        }
    }

    private static void priv_kmq(Map<ChunkPos, ChunkFinder.Data_kt> var0, ChunkPos var1, ChunkFinder.Data_kt var2) {
        var0.put(var1, var2);
        if (var0.size() > 192) {
            var0.remove(var0.keySet().iterator().next());
        }
    }

    private boolean priv_dmq() {
        return this.mode.is("Combined") || this.mode.is("Base Chunks");
    }

    private boolean priv_mmp(ChunkPos var1) {
        if (mc.player == null) {
            return false;
        } else {
            ChunkPos chunkpos = mc.player.getChunkPos();
            return Math.max(Math.abs(chunkpos.x - var1.x), Math.abs(chunkpos.z - var1.z))
                <= this.scanRadiusChunks.getValue().intValue();
        }
    }

    private boolean priv_qmq() {
        return this.mode.is("Combined") || this.mode.is("Live Activity");
    }

    private static boolean priv_amq(BlockState var0) {
        return var0.isIn(BlockTags.BEDS)
            || var0.isOf(Blocks.BEACON)
            || var0.isOf(Blocks.ENCHANTING_TABLE)
            || var0.isOf(Blocks.RESPAWN_ANCHOR)
            || var0.isOf(Blocks.ANVIL)
            || var0.isOf(Blocks.STICKY_PISTON)
            || var0.isOf(Blocks.PISTON)
            || var0.isOf(Blocks.OBSERVER)
            || var0.isOf(Blocks.POLISHED_DEEPSLATE)
            || var0.isOf(Blocks.DEEPSLATE_TILES)
            || var0.isOf(Blocks.DEEPSLATE_BRICKS)
            || var0.isOf(Blocks.SMOOTH_STONE)
            || var0.isOf(Blocks.GLASS);
    }

    private void priv_rmq() {
        if (mc.player != null && this.isEnabled()) {
            BlockPos blockpos = BlockPos.ofFloored(mc.player.getEntityPos().add(mc.player.getRotationVec(1.0F).multiply(12.0)));
            this.dataKt = new ChunkFinder.Data_kt(blockpos.withY(mc.player.getBlockY()), "Test", System.currentTimeMillis() + 15000L);
        }
    }

    private void priv_hmq(ChunkFinder.Data_kt var1, long var2) {
        this.blockPos = var1.pos;
        String s3 = var1.reason;
        String s2 = FinderReport.coordinates(var1.pos);
        String s = s3 + " at " + s2;
        if (var2 >= this.longValue2) {
            this.longValue2 = var2 + 1200L;
            FinderReport.announce("Chunk Finder", s, this.notifications.getValue());
            if (this.soundAlert.getValue()) {
                mc.player.playSound((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), 0.6F, 1.4F);
            }
        }

        if (this.logToFile.getValue()) {
            FinderReport.log("suschunks.txt", s);
        }
    }

    private static boolean priv_jmq(BlockState var0) {
        return var0.isIn(BlockTags.CROPS)
            || var0.isOf(Blocks.AMETHYST_CLUSTER)
            || var0.isOf(Blocks.NETHER_WART)
            || var0.isOf(Blocks.PUMPKIN_STEM)
            || var0.isOf(Blocks.MELON_STEM);
    }

    private BlockPos priv_aamp(ChunkPos var1) {
        if (!this.playerBlocks.getValue()) {
            return null;
        } else {
            Box box = new Box(
                (double)var1.getStartX(),
                (double)mc.world.getBottomY(),
                (double)var1.getStartZ(),
                (double)(var1.getStartX() + 16),
                (double)(mc.world.getBottomY() + mc.world.getHeight()),
                (double)(var1.getStartZ() + 16)
            );
            String[] astring = this.keywords.getValue().toLowerCase(Locale.ROOT).split(",");

            for (ArmorStandEntity armorstandentity : mc.world.getEntitiesByClass(ArmorStandEntity.class, box, Entity::hasCustomName)) {
                if (this.anyNamedStand.getValue()) {
                    return armorstandentity.getBlockPos();
                }

                String s = armorstandentity.getName().getString().toLowerCase(Locale.ROOT);

                for (String s1 : astring) {
                    if (!s1.isBlank() && s.contains(s1.trim())) {
                        return armorstandentity.getBlockPos();
                    }
                }
            }

            return null;
        }
    }

    private void priv_xmq() {
        this.set.clear();
        this.set2.clear();
        this.map.clear();
        this.map2.clear();
        this.map3.clear();
        this.map4.clear();
        this.map5.clear();
        this.blockPos = null;
        this.dataKt = null;
        this.longValue = 0L;
        this.longValue2 = 0L;
        this.flag = false;
    }

    private static boolean priv_bbmp(BlockState var0) {
        return var0.getRenderType() == BlockRenderType.MODEL
            && (priv_amq(var0) || priv_bmq(var0) || var0.isOf(Blocks.AMETHYST_CLUSTER) || priv_tmq(var0));
    }

    @Subscribe
    public void onRender3D(RenderEvent var1) {
        if (mc.world != null && mc.player != null) {
            if (this.priv_dmq()) {
                this.priv_zmq(var1, this.map, this.baseColor.getValue());
            }

            if (this.priv_qmq()) {
                this.priv_zmq(var1, this.map2, this.susColor.getValue());
            }

            if (this.mode.is("Newly Loaded")) {
                this.priv_zmq(var1, this.map3, this.newChunkColor.getValue());
            }

            if (this.dataKt != null && this.dataKt.until > System.currentTimeMillis()) {
                BoxPipeline.draw(
                    var1,
                    this.bufferAllocator,
                    priv_smq(new ChunkPos(this.dataKt.pos), this.dataKt),
                    this.newChunkColor.getValue(),
                    true,
                    true,
                    false,
                    0.0F,
                    0.0F,
                    60,
                    245
                );
            }
        }
    }

    private static Box priv_smq(ChunkPos var0, ChunkFinder.Data_kt var1) {
        double d0 = (double)var1.pos.getY() + 0.08;
        return new Box(
            (double)var0.getStartX(), d0, (double)var0.getStartZ(), (double)(var0.getStartX() + 16), d0 + 0.12, (double)(var0.getStartZ() + 16)
        );
    }

    private void priv_zmq(RenderEvent var1, Map<ChunkPos, ChunkFinder.Data_kt> var2, int var3) {
        ArrayList arraylist = new ArrayList();
        var2.forEach((var2x, var3x) -> {
            if (this.priv_mmp(var2x)) {
                arraylist.add(priv_smq(var2x, var3x));
            }
        });
        BoxPipeline.draw(var1, this.bufferAllocator, arraylist, var3, true, true, false, 0.0F, 0.0F, 40, 200);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_xmq();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_kt(BlockPos pos, String reason, long until) {
    }
}
