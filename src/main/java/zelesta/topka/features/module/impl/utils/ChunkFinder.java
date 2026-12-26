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
    private static final int INT_VALUE_207 = 2;
    private static final int INT_VALUE_208 = 10000;
    private static final int INT_VALUE_209 = 192;
    private static final int INT_VALUE_210 = 8192;
    private static final long LONG_VALUE_67 = 30000L;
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
    private final BufferAllocator bufferAllocator53 = new BufferAllocator(65536);
    private final Set<ChunkPos> set20 = new LinkedHashSet<>();
    private final Set<ChunkPos> set21 = new LinkedHashSet<>();
    private final Map<ChunkPos, ChunkFinder.Data_kt> map44 = new LinkedHashMap<>();
    private final Map<ChunkPos, ChunkFinder.Data_kt> map45 = new LinkedHashMap<>();
    private final Map<ChunkPos, ChunkFinder.Data_kt> map46 = new LinkedHashMap<>();
    private final Map<ChunkPos, Map<Long, Long>> map47 = new HashMap<>();
    private final Map<ChunkPos, Long> map48 = new HashMap<>();
    private final Mutable mutable4 = new Mutable();
    private BlockPos pos5;
    private ChunkFinder.Data_kt dataKt;
    private long longValue38;
    private long longValue39;
    private boolean flag151;

    public ChunkFinder() {
        new ButtonSetting(this, "Test Chunk", this::openReport);
        new ButtonSetting(this, "Save last waypoint", () -> FinderReport.saveWaypoint("Chunk finding", this.pos5, this.baseColor.getValue()));
        new ButtonSetting(this, "Open suschunks.txt", () -> FinderReport.openLog("suschunks.txt"));
        new ButtonSetting(this, "Clear Findings", this::resetState);
        ClientChunkEvents.CHUNK_LOAD.register((Load)(world, worldChunk) -> {
            if (this.isEnabled() && world == mc.world && mc.player != null) {
                ChunkPos pos = worldChunk.getPos();
                boolean flagx = this.set21.add(pos);
                if (this.set21.size() > 8192) {
                    this.set21.remove(this.set21.iterator().next());
                }

                if (this.isInRange(pos)) {
                    if (this.scansBaseChunks()) {
                        this.set20.add(pos);
                    }

                    if (this.flag151 && flagx && this.mode.is("Newly Loaded")) {
                        BlockPos pos2 = new BlockPos(pos.getStartX() + 8, mc.player.getBlockY(), pos.getStartZ() + 8);
                        putLimited(this.map46, pos, new ChunkFinder.Data_kt(pos2, "Loaded during this session", System.currentTimeMillis() + 45000L));
                    }
                }
            }
        });
        ClientChunkEvents.CHUNK_UNLOAD.register((Unload)(world, worldChunk) -> {
            if (world == mc.world) {
                ChunkPos pos = worldChunk.getPos();
                this.set20.remove(pos);
                this.map48.remove(pos);
                this.map44.remove(pos);
                this.map45.remove(pos);
                this.map46.remove(pos);
                this.map47.remove(pos);
            }
        });
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.world != null && mc.player != null) {
            long now = System.currentTimeMillis();
            if (!this.flag151) {
                this.scanChunks(true);
                this.flag151 = true;
            }

            this.map45.values().removeIf(data -> data.until <= now);
            this.map46.values().removeIf(data -> data.until <= now);
            if (!this.scansBaseChunks()) {
                this.set20.clear();
            }

            if (now >= this.longValue38) {
                this.longValue38 = now + 2500L;
                this.map47.values().forEach(map -> map.values().removeIf(var2xx -> now - var2xx > 10000L));
                this.map47.values().removeIf(Map::isEmpty);
                if (this.scansBaseChunks()) {
                    this.scanChunks(false);
                }
            }

            for (int j = 0; j < 2 && !this.set20.isEmpty(); j++) {
                Iterator iterator = this.set20.iterator();
                ChunkPos pos = (ChunkPos)iterator.next();
                iterator.remove();
                if (this.isInRange(pos)) {
                    WorldChunk worldChunk = mc.world.getChunkManager().getWorldChunk(pos.x, pos.z);
                    if (worldChunk != null) {
                        this.map48.put(pos, now);
                        ChunkFinder.Data_kt data = this.inspectChunk(worldChunk);
                        if (data == null) {
                            this.map44.remove(pos);
                        } else {
                            boolean flagx = !this.map44.containsKey(pos);
                            putLimited(this.map44, pos, data);
                            if (flagx) {
                                this.reportFinding(data, now);
                            }
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    public void onBlockChange(BlockChangeEvent blockChangeEvent) {
        if (mc.world != null
            && mc.player != null
            && this.scansLiveActivity()
            && (isBaseBlock(blockChangeEvent.before) || isBaseBlock(blockChangeEvent.after) || this.growthClusters.getValue() && (isGrowthBlock(blockChangeEvent.before) || isGrowthBlock(blockChangeEvent.after)))) {
            ChunkPos pos = new ChunkPos(blockChangeEvent.pos);
            if (this.isInRange(pos)) {
                long now = System.currentTimeMillis();
                Map<Long, Long> ifAbsent = this.map47.computeIfAbsent(pos, chunkPos -> new HashMap<>());
                ifAbsent.values().removeIf(var2x -> now - var2x > 10000L);
                ifAbsent.put(blockChangeEvent.pos.asLong(), now);
                if (ifAbsent.size() >= this.activityThreshold.getValue().intValue()) {
                    BlockPos pos2 = blockChangeEvent.pos.toImmutable();
                    int ifAbsentSize = ifAbsent.size();
                    ChunkFinder.Data_kt data = new ChunkFinder.Data_kt(pos2, ifAbsentSize + " nearby block changes", now + 30000L);
                    boolean flagx = !this.map45.containsKey(pos);
                    putLimited(this.map45, pos, data);
                    if (flagx) {
                        this.reportFinding(data, now);
                    }

                    ifAbsent.clear();
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    private ChunkFinder.Data_kt inspectChunk(WorldChunk worldChunk) {
        ChunkPos pos = worldChunk.getPos();
        BlockPos suspiciousPlayerBlock = this.findSuspiciousPlayerBlock(pos);
        if (suspiciousPlayerBlock != null) {
            return new ChunkFinder.Data_kt(suspiciousPlayerBlock, "Named armor stand", Long.MAX_VALUE);
        } else {
            boolean playerBlocks = this.playerBlocks.getValue();
            boolean lightAnomalies = this.lightAnomalies.getValue();
            boolean growthClusters = this.growthClusters.getValue();
            if (!playerBlocks && !lightAnomalies && !growthClusters) {
                return null;
            } else {
                ChunkSection[] sectionArray = worldChunk.getSectionArray();
                Mutable mutable = new Mutable();
                int i = 0;
                int j = 0;
                int k = 0;
                int l = 0;
                BlockPos pos2 = null;
                BlockPos pos3 = null;
                int maxAnomalyY = this.maxAnomalyY.getValue().intValue();

                for (int j1 = 0; j1 < sectionArray.length; j1++) {
                    ChunkSection chunkSection = sectionArray[j1];
                    if (chunkSection != null && !chunkSection.isEmpty() && chunkSection.hasAny(ChunkFinder::isDecorative)) {
                        int k1 = worldChunk.getBottomY() + (j1 << 4);

                        for (int l1 = 0; l1 < 16; l1++) {
                            for (int i2 = 0; i2 < 16; i2++) {
                                for (int j2 = 0; j2 < 16; j2++) {
                                    BlockState blockState = chunkSection.getBlockState(j2, l1, i2);
                                    int k2 = k1 + l1;
                                    mutable.set(pos.getStartX() + j2, k2, pos.getStartZ() + i2);
                                    if (playerBlocks && k2 <= maxAnomalyY && isBaseBlock(blockState)) {
                                        if (blockState.isIn(BlockTags.BEDS)
                                            || blockState.isOf(Blocks.BEACON)
                                            || blockState.isOf(Blocks.ENCHANTING_TABLE)
                                            || blockState.isOf(Blocks.RESPAWN_ANCHOR)) {
                                            BlockPos pos4 = mutable.toImmutable();
                                            String s = blockState.getBlock().getName().getString();
                                            return new ChunkFinder.Data_kt(pos4, "Placed " + s, Long.MAX_VALUE);
                                        }

                                        if (pos2 == null) {
                                            pos2 = mutable.toImmutable();
                                        }

                                        i++;
                                    }

                                    if (lightAnomalies && k2 <= maxAnomalyY && isLightBlock(blockState)) {
                                        if (pos2 == null) {
                                            pos2 = mutable.toImmutable();
                                        }

                                        j++;
                                    }

                                    if (growthClusters && blockState.isOf(Blocks.AMETHYST_CLUSTER)) {
                                        if (pos3 == null) {
                                            pos3 = mutable.toImmutable();
                                        }

                                        l++;
                                    } else if (growthClusters && isGrowingPlant(blockState) && this.isUnnaturalGrowth(worldChunk, blockState, mutable)) {
                                        if (pos3 == null) {
                                            pos3 = mutable.toImmutable();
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
                        : new ChunkFinder.Data_kt(pos3, "Growth concentration (" + k + " fully grown plants, " + l + " amethyst clusters)", Long.MAX_VALUE);
                } else {
                    return new ChunkFinder.Data_kt(pos2, i + " built blocks, " + j + " lights below Y " + maxAnomalyY, Long.MAX_VALUE);
                }
            }
        }
    }

    private static boolean isLightBlock(BlockState blockState) {
        return blockState.isOf(Blocks.REDSTONE_LAMP)
            || blockState.isOf(Blocks.LANTERN)
            || blockState.isOf(Blocks.SOUL_LANTERN)
            || blockState.isOf(Blocks.SEA_LANTERN)
            || blockState.isOf(Blocks.SHROOMLIGHT)
            || blockState.isOf(Blocks.TORCH)
            || blockState.isOf(Blocks.WALL_TORCH);
    }

    private static boolean isGrowingPlant(BlockState blockState) {
        return blockState.isOf(Blocks.KELP)
            || blockState.isOf(Blocks.CAVE_VINES)
            || blockState.isOf(Blocks.VINE)
            || blockState.isOf(Blocks.BAMBOO)
            || blockState.isOf(Blocks.COCOA);
    }

    public List<BlockPos> clueSpots() {
        ArrayList list = new ArrayList();

        for (ChunkFinder.Data_kt data : this.map44.values()) {
            list.add(data.pos());
        }

        for (ChunkFinder.Data_kt data : this.map45.values()) {
            list.add(data.pos());
        }

        return list;
    }

    private boolean isUnnaturalGrowth(WorldChunk worldChunk, BlockState blockState, BlockPos pos) {
        if (blockState.isOf(Blocks.KELP)) {
            int k = (Integer)blockState.get(KelpBlock.AGE);
            if (k == 25) {
                return true;
            } else {
                BlockState blockState2 = worldChunk.getBlockState(this.mutable4.set(pos).move(0, 1, 0));
                return !blockState2.isOf(Blocks.WATER) && !blockState2.isIn(BlockTags.ICE);
            }
        } else if (blockState.isOf(Blocks.CAVE_VINES)) {
            return (Integer)blockState.get(CaveVinesHeadBlock.AGE) == 25;
        } else if (blockState.isOf(Blocks.COCOA)) {
            return (Integer)blockState.get(CocoaBlock.AGE) == 2;
        } else if (blockState.isOf(Blocks.VINE)) {
            BlockState blockState2 = worldChunk.getBlockState(this.mutable4.set(pos).move(0, -1, 0));
            if (!blockState2.isOf(Blocks.VINE) && !blockState2.isAir()) {
                int j = 1;

                while (j < 7 && worldChunk.getBlockState(this.mutable4.set(pos).move(0, j, 0)).isOf(Blocks.VINE)) {
                    j++;
                }

                return j == 7;
            } else {
                return false;
            }
        } else if ((Integer)blockState.get(BambooBlock.STAGE) == 1
            && !worldChunk.getBlockState(this.mutable4.set(pos).move(0, 1, 0)).isOf(Blocks.BAMBOO)) {
            int i = 1;

            while (i <= 17 && worldChunk.getBlockState(this.mutable4.set(pos).move(0, -i, 0)).isOf(Blocks.BAMBOO)) {
                i++;
            }

            return i >= 12 && i <= 16;
        } else {
            return false;
        }
    }

    private void scanChunks(boolean var1) {
        ChunkPos chunkPos = mc.player.getChunkPos();
        int i = Math.min(this.scanRadiusChunks.getValue().intValue(), (Integer)mc.options.getViewDistance().getValue());

        for (int j = -i; j <= i; j++) {
            for (int k = -i; k <= i; k++) {
                int l = chunkPos.x + j;
                int i1 = chunkPos.z + k;
                if (mc.world.getChunkManager().getWorldChunk(l, i1) != null) {
                    ChunkPos chunkPos2 = new ChunkPos(l, i1);
                    if (var1) {
                        this.set21.add(chunkPos2);
                    }

                    Long olong = this.map48.get(chunkPos2);
                    if (this.scansBaseChunks() && (olong == null || System.currentTimeMillis() - olong > 30000L)) {
                        this.set20.add(chunkPos2);
                    }
                }
            }
        }
    }

    private static void putLimited(Map<ChunkPos, ChunkFinder.Data_kt> map, ChunkPos pos, ChunkFinder.Data_kt data) {
        map.put(pos, data);
        if (map.size() > 192) {
            map.remove(map.keySet().iterator().next());
        }
    }

    private boolean scansBaseChunks() {
        return this.mode.is("Combined") || this.mode.is("Base Chunks");
    }

    private boolean isInRange(ChunkPos pos) {
        if (mc.player == null) {
            return false;
        } else {
            ChunkPos chunkPos = mc.player.getChunkPos();
            return Math.max(Math.abs(chunkPos.x - pos.x), Math.abs(chunkPos.z - pos.z))
                <= this.scanRadiusChunks.getValue().intValue();
        }
    }

    private boolean scansLiveActivity() {
        return this.mode.is("Combined") || this.mode.is("Live Activity");
    }

    private static boolean isBaseBlock(BlockState blockState) {
        return blockState.isIn(BlockTags.BEDS)
            || blockState.isOf(Blocks.BEACON)
            || blockState.isOf(Blocks.ENCHANTING_TABLE)
            || blockState.isOf(Blocks.RESPAWN_ANCHOR)
            || blockState.isOf(Blocks.ANVIL)
            || blockState.isOf(Blocks.STICKY_PISTON)
            || blockState.isOf(Blocks.PISTON)
            || blockState.isOf(Blocks.OBSERVER)
            || blockState.isOf(Blocks.POLISHED_DEEPSLATE)
            || blockState.isOf(Blocks.DEEPSLATE_TILES)
            || blockState.isOf(Blocks.DEEPSLATE_BRICKS)
            || blockState.isOf(Blocks.SMOOTH_STONE)
            || blockState.isOf(Blocks.GLASS);
    }

    private void openReport() {
        if (mc.player != null && this.isEnabled()) {
            BlockPos pos = BlockPos.ofFloored(mc.player.getEntityPos().add(mc.player.getRotationVec(1.0F).multiply(12.0)));
            this.dataKt = new ChunkFinder.Data_kt(pos.withY(mc.player.getBlockY()), "Test", System.currentTimeMillis() + 15000L);
        }
    }

    private void reportFinding(ChunkFinder.Data_kt data, long now) {
        this.pos5 = data.pos;
        String reason = data.reason;
        String s2 = FinderReport.coordinates(data.pos);
        String renderer = reason + " at " + s2;
        if (now >= this.longValue39) {
            this.longValue39 = now + 1200L;
            FinderReport.announce("Chunk Finder", renderer, this.notifications.getValue());
            if (this.soundAlert.getValue()) {
                mc.player.playSound((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), 0.6F, 1.4F);
            }
        }

        if (this.logToFile.getValue()) {
            FinderReport.log("suschunks.txt", renderer);
        }
    }

    private static boolean isGrowthBlock(BlockState before) {
        return before.isIn(BlockTags.CROPS)
            || before.isOf(Blocks.AMETHYST_CLUSTER)
            || before.isOf(Blocks.NETHER_WART)
            || before.isOf(Blocks.PUMPKIN_STEM)
            || before.isOf(Blocks.MELON_STEM);
    }

    private BlockPos findSuspiciousPlayerBlock(ChunkPos pos) {
        if (!this.playerBlocks.getValue()) {
            return null;
        } else {
            Box box = new Box(
                (double)pos.getStartX(),
                (double)mc.world.getBottomY(),
                (double)pos.getStartZ(),
                (double)(pos.getStartX() + 16),
                (double)(mc.world.getBottomY() + mc.world.getHeight()),
                (double)(pos.getStartZ() + 16)
            );
            String[] astring = this.keywords.getValue().toLowerCase(Locale.ROOT).split(",");

            for (ArmorStandEntity armorStandEntity : mc.world.getEntitiesByClass(ArmorStandEntity.class, box, Entity::hasCustomName)) {
                if (this.anyNamedStand.getValue()) {
                    return armorStandEntity.getBlockPos();
                }

                String s = armorStandEntity.getName().getString().toLowerCase(Locale.ROOT);

                for (String s1 : astring) {
                    if (!s1.isBlank() && s.contains(s1.trim())) {
                        return armorStandEntity.getBlockPos();
                    }
                }
            }

            return null;
        }
    }

    private void resetState() {
        this.set20.clear();
        this.set21.clear();
        this.map44.clear();
        this.map45.clear();
        this.map46.clear();
        this.map47.clear();
        this.map48.clear();
        this.pos5 = null;
        this.dataKt = null;
        this.longValue38 = 0L;
        this.longValue39 = 0L;
        this.flag151 = false;
    }

    private static boolean isDecorative(BlockState blockState) {
        return blockState.getRenderType() == BlockRenderType.MODEL
            && (isBaseBlock(blockState) || isLightBlock(blockState) || blockState.isOf(Blocks.AMETHYST_CLUSTER) || isGrowingPlant(blockState));
    }

    @Subscribe
    public void onRender3D(RenderEvent renderEvent) {
        if (mc.world != null && mc.player != null) {
            if (this.scansBaseChunks()) {
                this.renderChunks(renderEvent, this.map44, this.baseColor.getValue());
            }

            if (this.scansLiveActivity()) {
                this.renderChunks(renderEvent, this.map45, this.susColor.getValue());
            }

            if (this.mode.is("Newly Loaded")) {
                this.renderChunks(renderEvent, this.map46, this.newChunkColor.getValue());
            }

            if (this.dataKt != null && this.dataKt.until > System.currentTimeMillis()) {
                BoxPipeline.draw(
                    renderEvent,
                    this.bufferAllocator53,
                    chunkMarker(new ChunkPos(this.dataKt.pos), this.dataKt),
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

    private static Box chunkMarker(ChunkPos pos, ChunkFinder.Data_kt data) {
        double d0 = (double)data.pos.getY() + 0.08;
        return new Box(
            (double)pos.getStartX(), d0, (double)pos.getStartZ(), (double)(pos.getStartX() + 16), d0 + 0.12, (double)(pos.getStartZ() + 16)
        );
    }

    private void renderChunks(RenderEvent renderEvent, Map<ChunkPos, ChunkFinder.Data_kt> map, int var3) {
        ArrayList list = new ArrayList();
        map.forEach((pos, data) -> {
            if (this.isInRange(pos)) {
                list.add(chunkMarker(pos, data));
            }
        });
        BoxPipeline.draw(renderEvent, this.bufferAllocator53, list, var3, true, true, false, 0.0F, 0.0F, 40, 200);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.resetState();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_kt(BlockPos pos, String reason, long until) {
    }
}
