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
    private final BufferAllocator bufferAllocator55 = new BufferAllocator(32768);
    private final ArrayDeque<ChunkPos> arrayDeque7 = new ArrayDeque<>();
    private final Set<BlockPos> set23 = new LinkedHashSet<>();
    private final Set<BlockPos> set24 = new LinkedHashSet<>();
    private BlockPos pos6;
    private long longValue43;
    private long longValue44;

    public SpawnerRadar() {
        new ButtonSetting(this, "Save last waypoint", () -> FinderReport.saveWaypoint("Spawner", this.pos6, this.spawnerColor.getValue()));
        new ButtonSetting(this, "Open spawners.txt", () -> FinderReport.openLog("spawners.txt"));
        new ButtonSetting(this, "Clear Findings", this::resetState);
    }

    private void resetState() {
        this.arrayDeque7.clear();
        this.set23.clear();
        this.set24.clear();
        this.pos6 = null;
        this.longValue43 = 0L;
        this.longValue44 = 0L;
    }

    private String spawnerEntityId(MobSpawnerBlockEntity mobSpawnerBlockEntity) {
        return mobSpawnerBlockEntity.toInitialChunkDataNbt(mc.world.getRegistryManager())
            .getCompoundOrEmpty("SpawnData")
            .getCompoundOrEmpty("entity")
            .getString("id", "")
            .replace("minecraft:", "");
    }

    private String spawnerEntityName(MobSpawnerBlockEntity mobSpawnerBlockEntity, BlockPos pos) {
        try {
            Entity renderedEntity = mobSpawnerBlockEntity.getLogic().getRenderedEntity(mc.world, pos);
            if (renderedEntity != null) {
                String s1 = renderedEntity.getName().getString();
                return s1 + " spawner";
            }
        } catch (RuntimeException runtimeException) {
        }

        String s3 = this.spawnerEntityId(mobSpawnerBlockEntity);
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
    public void onTick(TickEvent tickEvent) {
        if (mc.world != null && mc.player != null) {
            long now = System.currentTimeMillis();
            if (this.arrayDeque7.isEmpty() && now >= this.longValue43) {
                this.longValue43 = now + 2500L;
                this.set23.removeIf(pos -> !(mc.world.getBlockEntity(pos) instanceof MobSpawnerBlockEntity));
                ChunkPos chunkPos = mc.player.getChunkPos();
                int j = Math.min(this.radarRangeChunks.getValue().intValue(), (Integer)mc.options.getViewDistance().getValue());

                for (int k = -j; k <= j; k++) {
                    for (int l = -j; l <= j; l++) {
                        this.arrayDeque7.addLast(new ChunkPos(chunkPos.x + k, chunkPos.z + l));
                    }
                }
            }

            for (int i1 = 0; i1 < 12 && !this.arrayDeque7.isEmpty(); i1++) {
                ChunkPos chunkPos = this.arrayDeque7.removeFirst();
                WorldChunk worldChunk = mc.world.getChunkManager().getWorldChunk(chunkPos.x, chunkPos.z);
                if (worldChunk != null) {
                    for (Entry entry : worldChunk.getBlockEntities().entrySet()) {
                        Object val = entry.getValue();
                        if (val instanceof MobSpawnerBlockEntity mobSpawnerBlockEntity) {
                            BlockPos lastFinding = ((BlockPos)entry.getKey()).toImmutable();
                            if (!this.set23.contains(lastFinding) && !this.set24.contains(lastFinding)) {
                                if (this.hideNatural.getValue()) {
                                    if (!NaturalBlocks.loadedAround(mc.world, lastFinding)) {
                                        continue;
                                    }

                                    if (NaturalBlocks.natural(mc.world, this.spawnerEntityId(mobSpawnerBlockEntity), lastFinding)) {
                                        this.set24.add(lastFinding);
                                        continue;
                                    }
                                }

                                this.set23.add(lastFinding);
                                String s = this.spawnerEntityName(mobSpawnerBlockEntity, lastFinding);
                                this.pos6 = lastFinding;
                                String renderer = s + " at " + FinderReport.coordinates(lastFinding);
                                if (now >= this.longValue44) {
                                    this.longValue44 = now + 850L;
                                    FinderReport.announce("Spawner Radar", renderer, this.notifications.getValue());
                                    if (this.spawnerSoundAlert.getValue()) {
                                        mc.player.playSound((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), 0.7F, 0.85F);
                                    }
                                }

                                if (this.logToFile.getValue()) {
                                    FinderReport.log("spawners.txt", renderer);
                                }
                            }
                        }
                    }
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

            for (BlockPos pos : this.set23) {
                if (pos.isWithinDistance(mc.player.getBlockPos(), (double)(this.radarRangeChunks.getValue() * 16.0F + 16.0F))) {
                    list.add(new Box(pos).expand(0.035));
                }
            }

            BoxPipeline.draw(renderEvent, this.bufferAllocator55, list, this.spawnerColor.getValue(), true, true, false, 0.0F, 0.0F, 45, 220);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.resetState();
    }
}
