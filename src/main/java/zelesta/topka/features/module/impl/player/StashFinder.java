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
    private static final int INT_VALUE_97 = 12;
    private static final int INT_VALUE_98 = 8;
    private static final int INT_VALUE_99 = 16384;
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
    private final BufferAllocator bufferAllocator9 = new BufferAllocator(65536);
    private final ArrayDeque<ChunkPos> arrayDeque5 = new ArrayDeque<>();
    private final Map<Long, Map<BlockPos, StashFinder.Mode_lc>> map19 = new LinkedHashMap<>();
    private final Set<BlockPos> set9 = new LinkedHashSet<>();
    private List<StashFinder.Data_jj> list8 = List.of();
    private BlockPos pos3;
    private BlockPos blockPos9;
    private long longValue17;
    private long longValue18;
    private boolean flag125;

    public StashFinder() {
        new ButtonSetting(this, "Scan now", this::requestScan);
        new ButtonSetting(this, "Test Marker", this::updateScanCenter);
        new ButtonSetting(this, "Save last waypoint", () -> FinderReport.saveWaypoint("Stash", this.pos3, this.currentColor()));
        new ButtonSetting(this, "Open stashes.txt", () -> FinderReport.openLog("stashes.txt"));
        new ButtonSetting(this, "Clear found", this::resetState);
    }

    private void startScan() {
        this.flag125 = false;
        this.longValue18 = System.currentTimeMillis() + (long)(this.intervalSec.getValue() * 1000.0F);
        ArrayList list = new ArrayList();

        for (Entry entry : this.map19.entrySet()) {
            ChunkPos chunkPos = new ChunkPos((Long)entry.getKey());
            if (mc.world.getChunkManager().getWorldChunk(chunkPos.x, chunkPos.z) == null) {
                ((Map)entry.getValue()).clear();
            }
        }

        for (Map map : this.map19.values()) {
            while (!map.isEmpty()) {
                Entry entry = (Entry)map.entrySet().iterator().next();
                BlockPos pos = (BlockPos)entry.getKey();
                StashFinder.Mode_lc mode = (StashFinder.Mode_lc)entry.getValue();
                map.remove(pos);
                StashFinder.Data_jj cluster = this.findCluster(pos, mode);
                if (this.storageClusters.getValue() && cluster.commonStorage >= this.minContainers.getValue().intValue()
                    || cluster.vault) {
                    list.add(cluster);
                }
            }
        }

        this.map19.clear();
        this.list8 = List.copyOf(list);
        int j = 0;

        for (StashFinder.Data_jj data : this.list8) {
            boolean flagx = data.blocks.stream().anyMatch(this.set9::contains);
            this.set9.addAll(data.blocks);
            if (!flagx) {
                this.pos3 = data.pos;
                String details = data.details;
                String s1 = FinderReport.coordinates(data.pos);
                String renderer = details + " at " + s1;
                if (j++ < 3) {
                    FinderReport.announce("Stash Finder", renderer, this.notifications.getValue());
                }

                if (this.txt.getValue()) {
                    FinderReport.log("stashes.txt", renderer);
                }
            }
        }

        while (this.set9.size() > 16384) {
            this.set9.remove(this.set9.iterator().next());
        }

        if (j > 3) {
            int i = j - 3;
            ChatUtil.addChatMessage("[Stash Finder] " + i + " additional groups marked.");
        }

        if (j > 0 && this.soundAlert.getValue()) {
            mc.player.playSound((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), 0.8F, 1.4F);
        }
    }

    private void resetState() {
        this.arrayDeque5.clear();
        this.map19.clear();
        this.set9.clear();
        this.list8 = List.of();
        this.pos3 = null;
        this.blockPos9 = null;
        this.longValue18 = 0L;
        this.flag125 = false;
    }

    private int currentColor() {
        String colorMode = this.colorMode.getValue();

        return switch (colorMode) {
            case "Gold" -> -10496;
            case "Custom" -> this.customColor.getValue();
            default -> GlassTheme.getVisualColor();
        };
    }

    private void queueChunksAround() {
        this.arrayDeque5.clear();
        this.map19.clear();
        ChunkPos chunkPos = mc.player.getChunkPos();
        int i = Math.min(this.scanRadiusChunks.getValue().intValue(), (Integer)mc.options.getViewDistance().getValue());

        for (int j = -i; j <= i; j++) {
            for (int k = -i; k <= i; k++) {
                this.arrayDeque5.addLast(new ChunkPos(chunkPos.x + j, chunkPos.z + k));
            }
        }

        this.flag125 = true;
    }

    private void requestScan() {
        if (this.isEnabled() && mc.player != null && mc.world != null) {
            this.queueChunksAround();
        } else {
            ChatUtil.addChatMessage("Enable Stash Finder in a world to scan.");
        }
    }

    private StashFinder.Data_jj findCluster(BlockPos pos, StashFinder.Mode_lc mode) {
        ArrayDeque arrayDeque = new ArrayDeque();
        EnumMap<StashFinder.Mode_lc, Integer> enumMap = new EnumMap<>(StashFinder.Mode_lc.class);
        ArrayList<BlockPos> list = new ArrayList<>();
        Box box = new Box(pos);
        arrayDeque.add(pos);
        list.add(pos);
        enumMap.put(mode, 1);

        while (!arrayDeque.isEmpty()) {
            BlockPos pos2 = (BlockPos)arrayDeque.removeFirst();

            for (int i = pos2.getX() - 8 >> 4; i <= pos2.getX() + 8 >> 4; i++) {
                for (int j = pos2.getZ() - 8 >> 4; j <= pos2.getZ() + 8 >> 4; j++) {
                    Map map = this.map19.get(ChunkPos.toLong(i, j));
                    if (map != null) {
                        Iterator iterator = map.entrySet().iterator();

                        while (iterator.hasNext()) {
                            Entry entry = (Entry)iterator.next();
                            BlockPos pos3 = (BlockPos)entry.getKey();
                            if (pos3.isWithinDistance(pos2, 8.01)) {
                                enumMap.merge((StashFinder.Mode_lc)entry.getValue(), Integer.valueOf(1), Integer::sum);
                                box = box.union(new Box(pos3));
                                list.add(pos3);
                                arrayDeque.addLast(pos3);
                                iterator.remove();
                            }
                        }
                    }
                }
            }
        }

        int commonStorage = list.size() - enumMap.getOrDefault(StashFinder.Mode_lc.ENDER_CHEST, Integer.valueOf(0));
        boolean vault = this.deepVaultHunter.getValue()
            && list.stream()
                .anyMatch(
                    pos2 -> (float)pos2.getY() <= this.vaultMaxY.getValue()
                            && (mc.world.getBlockEntity(pos2) instanceof ShulkerBoxBlockEntity || mc.world.getBlockEntity(pos2) instanceof EnderChestBlockEntity)
                );
        StringJoiner stringJoiner = new StringJoiner(", ", vault ? "Deep vault (" : "Storage cluster (", ")");
        enumMap.forEach((mode2, var2x) -> {
            String s = var2x == 1 ? mode2.text : mode2.text2;
            stringJoiner.add(var2x + " " + s);
        });
        Vec3d center = box.getCenter();
        BlockPos pos2 = list.stream()
            .min(Comparator.comparingDouble(pos3 -> pos3.getSquaredDistance(center.x, center.y, center.z)))
            .orElse(pos);
        return new StashFinder.Data_jj(pos2, box.expand(0.06), List.copyOf(list), commonStorage, vault, stringJoiner.toString());
    }

    private void updateScanCenter() {
        if (mc.player != null && this.isEnabled()) {
            this.blockPos9 = BlockPos.ofFloored(mc.player.getEyePos().add(mc.player.getRotationVec(1.0F).multiply(5.0)));
            this.longValue17 = System.currentTimeMillis() + 12000L;
        }
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null) {
            if (!this.flag125 && System.currentTimeMillis() >= this.longValue18) {
                this.queueChunksAround();
            }

            if (this.flag125) {
                for (int i = 0; i < 12 && !this.arrayDeque5.isEmpty(); i++) {
                    ChunkPos chunkPos = this.arrayDeque5.removeFirst();
                    WorldChunk worldChunk = mc.world.getChunkManager().getWorldChunk(chunkPos.x, chunkPos.z);
                    if (worldChunk != null) {
                        for (BlockEntity blockEntity : worldChunk.getBlockEntities().values()) {
                            StashFinder.Mode_lc mode = StashFinder.Mode_lc.of(blockEntity);
                            if (mode != null) {
                                BlockPos pos = blockEntity.getPos().toImmutable();
                                this.map19.computeIfAbsent(chunkPos.toLong(), var0 -> new LinkedHashMap<>()).put(pos, mode);
                            }
                        }
                    }
                }

                if (this.arrayDeque5.isEmpty()) {
                    this.startScan();
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    @Subscribe
    public void onRender3D(RenderEvent renderEvent) {
        if (mc.world != null && mc.player != null) {
            ArrayList list = new ArrayList();
            ArrayList list2 = new ArrayList();
            boolean flagx = !this.espMode.is("Storage Outline");
            boolean flag1 = !this.espMode.is("Chunk Box");

            for (StashFinder.Data_jj data : this.list8) {
                if (flagx && data.pos.isWithinDistance(mc.player.getBlockPos(), 192.0)) {
                    list.add(data.bounds);
                }

                if (flag1) {
                    for (BlockPos block : data.blocks) {
                        if (block.isWithinDistance(mc.player.getBlockPos(), 96.0)) {
                            list2.add(new Box(block).expand(0.015));
                        }
                    }
                }
            }

            if (this.blockPos9 != null && System.currentTimeMillis() < this.longValue17) {
                list.add(new Box(this.blockPos9).expand(0.08));
            }

            int currentColor = this.currentColor();
            BoxPipeline.draw(renderEvent, this.bufferAllocator9, list, currentColor, true, true, false, 0.0F, 0.0F, 32, 215);
            BoxPipeline.draw(renderEvent, this.bufferAllocator9, list2, currentColor, false, true, false, 0.0F, 0.0F, 0, 205);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.resetState();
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

        private Mode_lc(String text, String text2) {
            this.text = text;
            this.text2 = text2;
        }

        public static StashFinder.Mode_lc of(BlockEntity blockEntity) {
            Objects.requireNonNull(blockEntity);

            return switch (blockEntity) {
                case ChestBlockEntity chestBlockEntity -> CHEST;
                case BarrelBlockEntity barrelBlockEntity -> BARREL;
                case ShulkerBoxBlockEntity shulkerBoxBlockEntity -> SHULKER;
                case HopperBlockEntity hopperBlockEntity -> HOPPER;
                case AbstractFurnaceBlockEntity abstractFurnaceBlockEntity -> FURNACE;
                case EnderChestBlockEntity enderChestBlockEntity -> ENDER_CHEST;
                default -> null;
            };
        }
    }
}
