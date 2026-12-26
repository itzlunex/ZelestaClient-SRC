package zelesta.topka.features.module.impl.utils;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.client.util.BufferAllocator;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ButtonSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.player.basefinder.FinderReport;
import zelesta.topka.features.module.impl.player.basefinder.NaturalBlocks;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.render.BoxPipeline;

@ModuleInfo(
    name = "Spawner Radar",
    desc = "Marks loaded spawners",
    category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public final class SpawnerRadar extends Module {
    private final NumberSetting radarRangeChunks = new NumberSetting(this, "Radar Range (chunks)", 8.0F, 2.0F, 16.0F, 1.0F);
    private final BooleanSetting hideNatural = new BooleanSetting(this, "Hide Natural", true);
    private final BooleanSetting spawnerSoundAlert = new BooleanSetting(this, "Spawner Sound Alert", true);
    private final BooleanSetting notifications = new BooleanSetting(this, "Notifications", true);
    private final BooleanSetting logToFile = new BooleanSetting(this, "Log to File", true);
    private final ColorSetting spawnerColor = new ColorSetting(this, "Spawner Color", -29873);
    private final BufferAllocator bufferAllocator = new BufferAllocator(32768);
    private final ArrayDeque<ChunkPos> arrayDeque = new ArrayDeque<>();
    private final Set<BlockPos> set = new LinkedHashSet<>();
    private final Set<BlockPos> set2 = new LinkedHashSet<>();
    private BlockPos blockPos;
    private long longValue;
    private long longValue2;

    public SpawnerRadar() {
        new ButtonSetting(this, "Save last waypoint", () -> FinderReport.saveWaypoint("Spawner", this.blockPos, this.spawnerColor.getValue()));
        new ButtonSetting(this, "Open spawners.txt", () -> FinderReport.openLog("spawners.txt"));
        new ButtonSetting(this, "Clear Findings", this::priv_smy);
    }

    private void priv_smy() {
        this.arrayDeque.clear();
        this.set.clear();
        this.set2.clear();
        this.blockPos = null;
        this.longValue = 0L;
        this.longValue2 = 0L;
    }

    private String priv_zmy(MobSpawnerBlockEntity var1) {
        return var1.toInitialChunkDataNbt(mc.world.getRegistryManager())
            .getCompoundOrEmpty("SpawnData")
            .getCompoundOrEmpty("entity")
            .getString("id", "")
            .replace("minecraft:", "");
    }

    private String priv_rmy(MobSpawnerBlockEntity var1, BlockPos var2) {
        try {
            Entity entity = var1.getLogic().getRenderedEntity(mc.world, var2);
            if (entity != null) {
                String s1 = entity.getName().getString();
                return s1 + " spawner";
            }
        } catch (RuntimeException var8) {
        }

        String s3 = this.priv_zmy(var1);
        if (s3.isEmpty()) {
            return "Spawner";
        } else {
            String s = s3.replace('_', ' ');
            char c1 = Character.toUpperCase(s.charAt(0));
            String s2 = s.substring(1);
            return c1 + s2 + " spawner";
        }
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.world != null && mc.player != null) {
            long i = System.currentTimeMillis();
            if (this.arrayDeque.isEmpty() && i >= this.longValue) {
                this.longValue = i + 2500L;
                this.set.removeIf(var0 -> !(mc.world.getBlockEntity(var0) instanceof MobSpawnerBlockEntity));
                ChunkPos chunkpos = mc.player.getChunkPos();
                int j = Math.min(this.radarRangeChunks.getValue().intValue(), (Integer)mc.options.getViewDistance().getValue());

                for (int k = -j; k <= j; k++) {
                    for (int l = -j; l <= j; l++) {
                        this.arrayDeque.addLast(new ChunkPos(chunkpos.x + k, chunkpos.z + l));
                    }
                }
            }

            for (int i1 = 0; i1 < 12 && !this.arrayDeque.isEmpty(); i1++) {
                ChunkPos chunkpos1 = this.arrayDeque.removeFirst();
                WorldChunk worldchunk = mc.world.getChunkManager().getWorldChunk(chunkpos1.x, chunkpos1.z);
                if (worldchunk != null) {
                    for (Entry entry : worldchunk.getBlockEntities().entrySet()) {
                        Object val = entry.getValue();
                        if (val instanceof MobSpawnerBlockEntity mobspawnerblockentity) {
                            BlockPos blockpos = ((BlockPos)entry.getKey()).toImmutable();
                            if (!this.set.contains(blockpos) && !this.set2.contains(blockpos)) {
                                if (this.hideNatural.getValue()) {
                                    if (!NaturalBlocks.loadedAround(mc.world, blockpos)) {
                                        continue;
                                    }

                                    if (NaturalBlocks.natural(mc.world, this.priv_zmy(mobspawnerblockentity), blockpos)) {
                                        this.set2.add(blockpos);
                                        continue;
                                    }
                                }

                                this.set.add(blockpos);
                                String s = this.priv_rmy(mobspawnerblockentity, blockpos);
                                this.blockPos = blockpos;
                                String s1 = s + " at " + FinderReport.coordinates(blockpos);
                                if (i >= this.longValue2) {
                                    this.longValue2 = i + 850L;
                                    FinderReport.announce("Spawner Radar", s1, this.notifications.getValue());
                                    if (this.spawnerSoundAlert.getValue()) {
                                        mc.player.playSound((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), 0.7F, 0.85F);
                                    }
                                }

                                if (this.logToFile.getValue()) {
                                    FinderReport.log("spawners.txt", s1);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_smy();
    }

    @Subscribe
    public void onRender3D(RenderEvent var1) {
        if (mc.world != null && mc.player != null) {
            ArrayList arraylist = new ArrayList();

            for (BlockPos blockpos : this.set) {
                if (blockpos.isWithinDistance(mc.player.getBlockPos(), (double)(this.radarRangeChunks.getValue() * 16.0F + 16.0F))) {
                    arraylist.add(new Box(blockpos).expand(0.035));
                }
            }

            BoxPipeline.draw(var1, this.bufferAllocator, arraylist, this.spawnerColor.getValue(), true, true, false, 0.0F, 0.0F, 45, 220);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_smy();
    }
}
