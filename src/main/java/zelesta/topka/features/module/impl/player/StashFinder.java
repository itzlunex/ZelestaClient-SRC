package zelesta.topka.features.module.impl.player;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.client.util.BufferAllocator;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ButtonSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.player.basefinder.FinderReport;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.other.ChatUtil;
import zelesta.topka.other.utils.render.BoxPipeline;

@ModuleInfo(
    name = "Stash Finder",
    desc = "Finds chest stashes",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public final class StashFinder extends Module {
    private static final int INT_VALUE = 12;
    private static final int INT_VALUE_2 = 8;
    private static final int INT_VALUE_3 = 16384;
    private final BooleanSetting storageClusters = new BooleanSetting(this, "Storage Clusters", true);
    private final NumberSetting minContainers = new NumberSetting(this, "Min Containers", 5.0F, 1.0F, 30.0F, 1.0F);
    private final NumberSetting intervalSec = new NumberSetting(this, "Interval (sec)", 5.0F, 1.0F, 60.0F, 1.0F);
    private final NumberSetting scanRadiusChunks = new NumberSetting(this, "Scan Radius (chunks)", 6.0F, 2.0F, 16.0F, 1.0F);
    private final BooleanSetting deepVaultHunter = new BooleanSetting(this, "Deep Vault Hunter", false);
    private final NumberSetting vaultMaxY = new NumberSetting(this, "Vault Max Y", 10.0F, -60.0F, 60.0F, 5.0F).setVisible(this.deepVaultHunter::getValue);
    private final BooleanSetting notifications = new BooleanSetting(this, "Notifications", true);
    private final BooleanSetting soundAlert = new BooleanSetting(this, "Sound Alert", true);
    private final BooleanSetting txt = new BooleanSetting(this, "Log to stashes.txt", true);
    private final ModeSetting espMode = new ModeSetting(this, "ESP Mode", "Chunk Box", "Storage Outline", "Both");
    private final ModeSetting colorMode = new ModeSetting(this, "Color mode", "Theme", "Gold", "Custom");
    private final ColorSetting customColor = new ColorSetting(this, "Custom color", -10496).setVisible(() -> this.colorMode.is("Custom"));
    private final BufferAllocator bufferAllocator = new BufferAllocator(65536);
    private final ArrayDeque<ChunkPos> arrayDeque = new ArrayDeque<>();
    private final Map<Long, Map<BlockPos, StashFinder.Mode_lc>> map = new LinkedHashMap<>();
    private final Set<BlockPos> set = new LinkedHashSet<>();
    private List<StashFinder.Data_jj> list = List.of();
    private BlockPos blockPos;
    private BlockPos blockPos2;
    private long longValue;
    private long longValue2;
    private boolean flag;

    public StashFinder() {
        new ButtonSetting(this, "Scan now", this::priv_dgt);
        new ButtonSetting(this, "Test Marker", this::priv_sgt);
        new ButtonSetting(this, "Save last waypoint", () -> FinderReport.saveWaypoint("Stash", this.blockPos, this.priv_xgt()));
        new ButtonSetting(this, "Open stashes.txt", () -> FinderReport.openLog("stashes.txt"));
        new ButtonSetting(this, "Clear found", this::priv_egt);
    }

    private void priv_rgt() {
        this.flag = false;
        this.longValue2 = System.currentTimeMillis() + (long)(this.intervalSec.getValue() * 1000.0F);
        ArrayList arraylist = new ArrayList();

        for (Entry entry : this.map.entrySet()) {
            ChunkPos chunkpos = new ChunkPos((Long)entry.getKey());
            if (mc.world.getChunkManager().getWorldChunk(chunkpos.x, chunkpos.z) == null) {
                ((Map)entry.getValue()).clear();
            }
        }

        for (Map mapx : this.map.values()) {
            while (!mapx.isEmpty()) {
                Entry entry1 = (Entry)mapx.entrySet().iterator().next();
                BlockPos blockpos = (BlockPos)entry1.getKey();
                StashFinder.Mode_lc stashfinder$mode_lc = (StashFinder.Mode_lc)entry1.getValue();
                mapx.remove(blockpos);
                StashFinder.Data_jj stashfinder$data_jj = this.priv_zgt(blockpos, stashfinder$mode_lc);
                if (this.storageClusters.getValue() && stashfinder$data_jj.commonStorage >= this.minContainers.getValue().intValue()
                    || stashfinder$data_jj.vault) {
                    arraylist.add(stashfinder$data_jj);
                }
            }
        }

        this.map.clear();
        this.list = List.copyOf(arraylist);
        int j = 0;

        for (StashFinder.Data_jj stashfinder$data_jj1 : this.list) {
            boolean flagx = stashfinder$data_jj1.blocks.stream().anyMatch(this.set::contains);
            this.set.addAll(stashfinder$data_jj1.blocks);
            if (!flagx) {
                this.blockPos = stashfinder$data_jj1.pos;
                String s3 = stashfinder$data_jj1.details;
                String s1 = FinderReport.coordinates(stashfinder$data_jj1.pos);
                String s2 = s3 + " at " + s1;
                if (j++ < 3) {
                    FinderReport.announce("Stash Finder", s2, this.notifications.getValue());
                }

                if (this.txt.getValue()) {
                    FinderReport.log("stashes.txt", s2);
                }
            }
        }

        while (this.set.size() > 16384) {
            this.set.remove(this.set.iterator().next());
        }

        if (j > 3) {
            int i = j - 3;
            ChatUtil.addChatMessage("[Stash Finder] " + i + " additional groups marked.");
        }

        if (j > 0 && this.soundAlert.getValue()) {
            mc.player.playSound((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), 0.8F, 1.4F);
        }
    }

    private void priv_egt() {
        this.arrayDeque.clear();
        this.map.clear();
        this.set.clear();
        this.list = List.of();
        this.blockPos = null;
        this.blockPos2 = null;
        this.longValue2 = 0L;
        this.flag = false;
    }

    private int priv_xgt() {
        String s = this.colorMode.getValue();

        return switch (s) {
            case "Gold" -> -10496;
            case "Custom" -> this.customColor.getValue();
            default -> GlassTheme.getVisualColor();
        };
    }

    private void priv_qgt() {
        this.arrayDeque.clear();
        this.map.clear();
        ChunkPos chunkpos = mc.player.getChunkPos();
        int i = Math.min(this.scanRadiusChunks.getValue().intValue(), (Integer)mc.options.getViewDistance().getValue());

        for (int j = -i; j <= i; j++) {
            for (int k = -i; k <= i; k++) {
                this.arrayDeque.addLast(new ChunkPos(chunkpos.x + j, chunkpos.z + k));
            }
        }

        this.flag = true;
    }

    private void priv_dgt() {
        if (this.isEnabled() && mc.player != null && mc.world != null) {
            this.priv_qgt();
        } else {
            ChatUtil.addChatMessage("Enable Stash Finder in a world to scan.");
        }
    }

    private StashFinder.Data_jj priv_zgt(BlockPos var1, StashFinder.Mode_lc var2) {
        ArrayDeque arraydeque = new ArrayDeque();
        EnumMap<StashFinder.Mode_lc, Integer> enummap = new EnumMap<>(StashFinder.Mode_lc.class);
        ArrayList<BlockPos> arraylist = new ArrayList<>();
        Box box = new Box(var1);
        arraydeque.add(var1);
        arraylist.add(var1);
        enummap.put(var2, 1);

        while (!arraydeque.isEmpty()) {
            BlockPos blockpos = (BlockPos)arraydeque.removeFirst();

            for (int i = blockpos.getX() - 8 >> 4; i <= blockpos.getX() + 8 >> 4; i++) {
                for (int j = blockpos.getZ() - 8 >> 4; j <= blockpos.getZ() + 8 >> 4; j++) {
                    Map mapx = this.map.get(ChunkPos.toLong(i, j));
                    if (mapx != null) {
                        Iterator iterator = mapx.entrySet().iterator();

                        while (iterator.hasNext()) {
                            Entry entry = (Entry)iterator.next();
                            BlockPos blockpos1 = (BlockPos)entry.getKey();
                            if (blockpos1.isWithinDistance(blockpos, 8.01)) {
                                enummap.merge((StashFinder.Mode_lc)entry.getValue(), Integer.valueOf(1), Integer::sum);
                                box = box.union(new Box(blockpos1));
                                arraylist.add(blockpos1);
                                arraydeque.addLast(blockpos1);
                                iterator.remove();
                            }
                        }
                    }
                }
            }
        }

        int k = arraylist.size() - enummap.getOrDefault(StashFinder.Mode_lc.ENDER_CHEST, Integer.valueOf(0));
        boolean flagx = this.deepVaultHunter.getValue()
            && arraylist.stream()
                .anyMatch(
                    var1x -> (float)var1x.getY() <= this.vaultMaxY.getValue()
                            && (mc.world.getBlockEntity(var1x) instanceof ShulkerBoxBlockEntity || mc.world.getBlockEntity(var1x) instanceof EnderChestBlockEntity)
                );
        StringJoiner stringjoiner = new StringJoiner(", ", flagx ? "Deep vault (" : "Storage cluster (", ")");
        enummap.forEach((var1x, var2x) -> {
            String s = var2x == 1 ? var1x.text : var1x.text2;
            stringjoiner.add(var2x + " " + s);
        });
        Vec3d vec3d = box.getCenter();
        BlockPos blockpos2 = arraylist.stream()
            .min(Comparator.comparingDouble(var1x -> var1x.getSquaredDistance(vec3d.x, vec3d.y, vec3d.z)))
            .orElse(var1);
        return new StashFinder.Data_jj(blockpos2, box.expand(0.06), List.copyOf(arraylist), k, flagx, stringjoiner.toString());
    }

    private void priv_sgt() {
        if (mc.player != null && this.isEnabled()) {
            this.blockPos2 = BlockPos.ofFloored(mc.player.getEyePos().add(mc.player.getRotationVec(1.0F).multiply(5.0)));
            this.longValue = System.currentTimeMillis() + 12000L;
        }
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.world != null) {
            if (!this.flag && System.currentTimeMillis() >= this.longValue2) {
                this.priv_qgt();
            }

            if (this.flag) {
                for (int i = 0; i < 12 && !this.arrayDeque.isEmpty(); i++) {
                    ChunkPos chunkpos = this.arrayDeque.removeFirst();
                    WorldChunk worldchunk = mc.world.getChunkManager().getWorldChunk(chunkpos.x, chunkpos.z);
                    if (worldchunk != null) {
                        for (BlockEntity blockentity : worldchunk.getBlockEntities().values()) {
                            StashFinder.Mode_lc stashfinder$mode_lc = StashFinder.Mode_lc.of(blockentity);
                            if (stashfinder$mode_lc != null) {
                                BlockPos blockpos = blockentity.getPos().toImmutable();
                                this.map.computeIfAbsent(chunkpos.toLong(), var0 -> new LinkedHashMap<>()).put(blockpos, stashfinder$mode_lc);
                            }
                        }
                    }
                }

                if (this.arrayDeque.isEmpty()) {
                    this.priv_rgt();
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_egt();
    }

    @Subscribe
    public void onRender3D(RenderEvent var1) {
        if (mc.world != null && mc.player != null) {
            ArrayList arraylist = new ArrayList();
            ArrayList arraylist1 = new ArrayList();
            boolean flagx = !this.espMode.is("Storage Outline");
            boolean flag1 = !this.espMode.is("Chunk Box");

            for (StashFinder.Data_jj stashfinder$data_jj : this.list) {
                if (flagx && stashfinder$data_jj.pos.isWithinDistance(mc.player.getBlockPos(), 192.0)) {
                    arraylist.add(stashfinder$data_jj.bounds);
                }

                if (flag1) {
                    for (BlockPos blockpos : stashfinder$data_jj.blocks) {
                        if (blockpos.isWithinDistance(mc.player.getBlockPos(), 96.0)) {
                            arraylist1.add(new Box(blockpos).expand(0.015));
                        }
                    }
                }
            }

            if (this.blockPos2 != null && System.currentTimeMillis() < this.longValue) {
                arraylist.add(new Box(this.blockPos2).expand(0.08));
            }

            int i = this.priv_xgt();
            BoxPipeline.draw(var1, this.bufferAllocator, arraylist, i, true, true, false, 0.0F, 0.0F, 32, 215);
            BoxPipeline.draw(var1, this.bufferAllocator, arraylist1, i, false, true, false, 0.0F, 0.0F, 0, 205);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_egt();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_jj(BlockPos pos, Box bounds, List<BlockPos> blocks, int commonStorage, boolean vault, String details) {
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_lc {
        CHEST("chest", "chests"),
        BARREL("barrel", "barrels"),
        SHULKER("shulker", "shulkers"),
        HOPPER("hopper", "hoppers"),
        FURNACE("furnace", "furnaces"),
        ENDER_CHEST("ender chest", "ender chests");

        private final String text;
        private final String text2;

        private Mode_lc(String var3, String var4) {
            this.text = var3;
            this.text2 = var4;
        }

        public static StashFinder.Mode_lc of(BlockEntity var0) {
            Objects.requireNonNull(var0);

            return switch (var0) {
                case ChestBlockEntity chestblockentity -> CHEST;
                case BarrelBlockEntity barrelblockentity -> BARREL;
                case ShulkerBoxBlockEntity shulkerboxblockentity -> SHULKER;
                case HopperBlockEntity hopperblockentity -> HOPPER;
                case AbstractFurnaceBlockEntity abstractfurnaceblockentity -> FURNACE;
                case EnderChestBlockEntity enderchestblockentity -> ENDER_CHEST;
                default -> null;
            };
        }
    }
}
