package zelesta.topka.features.module.impl.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.block.BlockState;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.Registries;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.math.BlockPos.Mutable;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BlockListSetting;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.other.ChatUtil;
import zelesta.topka.other.utils.other.CooldownTimer;
import zelesta.topka.other.utils.render.BoxPipeline;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "Block ESP",
    desc = "Highlights chosen blocks",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class BlockESP extends Module {
    public final BlockListSetting blocks = new BlockListSetting(this, "Blocks");
    public final NumberSetting range;
    public final ModeSetting colorMode;
    public final ColorSetting color;
    public final NumberSetting rainbowSpeed;
    public final BooleanSetting fill;
    public final NumberSetting fillAlpha;
    public final BooleanSetting outline;
    public final NumberSetting outlineAlpha;
    public final BooleanSetting notify;
    private volatile List<BlockPos> list10;
    private final Set<BlockPos> set10;
    private final AtomicBoolean atomicBoolean;
    private final CooldownTimer cooldownTimer24;
    private final BufferAllocator bufferAllocator10;

    public BlockESP() {
        this.blocks.addId("minecraft:diamond_ore");
        this.blocks.addId("minecraft:deepslate_diamond_ore");
        this.blocks.addId("minecraft:ancient_debris");
        this.blocks.addId("minecraft:spawner");
        this.blocks.addId("minecraft:chest");
        this.range = new NumberSetting(this, "Range", 32.0F, 8.0F, 128.0F, 4.0F);
        this.colorMode = new ModeSetting(this, "Color Mode", "Theme", "Block Color", "Custom", "Rainbow");
        this.color = new ColorSetting(this, "Color", -16711732).setVisible(() -> this.colorMode.is("Custom"));
        this.rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
        this.fill = new BooleanSetting(this, "Fill", true);
        this.fillAlpha = new NumberSetting(this, "Fill alpha", 0.35F, 0.05F, 1.0F, 0.05F).setVisible(this.fill::getValue);
        this.outline = new BooleanSetting(this, "Outline", true);
        this.outlineAlpha = new NumberSetting(this, "Outline alpha", 0.85F, 0.1F, 1.0F, 0.05F).setVisible(this.outline::getValue);
        this.notify = new BooleanSetting(this, "Chat Notify", false);
        this.list10 = List.of();
        this.set10 = ConcurrentHashMap.newKeySet();
        this.atomicBoolean = new AtomicBoolean(false);
        this.cooldownTimer24 = new CooldownTimer();
        this.bufferAllocator10 = new BufferAllocator(32768);
    }

    public static BlockESP get() {
        return Modules.get(BlockESP.class);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.list10 = List.of();
        this.set10.clear();
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (mc.player != null && !this.list10.isEmpty()) {
            int alpha = (int)(this.fillAlpha.getValue() * 255.0F);
            int alpha2 = (int)(this.outlineAlpha.getValue() * 255.0F);
            List list = this.list10;
            ArrayList list2 = new ArrayList(list.size());
            int[] aint = new int[list.size()];

            for (int k = 0; k < list.size(); k++) {
                BlockPos pos = (BlockPos)list.get(k);
                aint[k] = this.colorFor(pos);
                list2.add(new Box(pos));
            }

            BoxPipeline.draw(
                renderEvent, this.bufferAllocator10, list2, var1x -> aint[var1x], this.fill.getValue(), this.outline.getValue(), true, 0.35F, 1.5F, alpha, alpha2, true
            );
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null && this.cooldownTimer24.finished(400.0) && this.atomicBoolean.compareAndSet(false, true)) {
            Set blocks = this.blocks.resolveBlocks();
            if (blocks.isEmpty()) {
                this.list10 = List.of();
                this.atomicBoolean.set(false);
            } else {
                BlockPos blockPos = mc.player.getBlockPos();
                int range = Math.round(this.range.getValue());
                double d0 = (double)range * (double)range;
                int j = (range >> 4) + 1;
                int k = blockPos.getX() >> 4;
                int l = blockPos.getZ() >> 4;
                ClientWorld world = mc.world;
                CompletableFuture.runAsync(() -> {
                    try {
                        ArrayList list = new ArrayList();
                        Mutable mutable = new Mutable();
                        int ix = Math.max(world.getBottomY(), blockPos.getY() - range);
                        int jx = Math.min(world.getTopYInclusive(), blockPos.getY() + range);
                        if (ix > jx) {
                            this.list10 = List.of();
                            return;
                        }

                        for (int kx = k - j; kx <= k + j; kx++) {
                            for (int lx = l - j; lx <= l + j; lx++) {
                                if (world.isChunkLoaded(kx, lx)) {
                                    WorldChunk worldChunk = world.getChunkManager().getWorldChunk(kx, lx, false);
                                    if (worldChunk != null) {
                                        int i1 = kx << 4;
                                        int j1 = lx << 4;
                                        boolean[] matchingSections = findMatchingSections(worldChunk, blocks, ix, jx);

                                        for (int k1 = 0; k1 < 16; k1++) {
                                            for (int l1 = 0; l1 < 16; l1++) {
                                                int i2 = i1 + k1;
                                                int j2 = j1 + l1;
                                                double d0x = (double)i2 + 0.5 - (double)blockPos.getX();
                                                double d1 = (double)j2 + 0.5 - (double)blockPos.getZ();
                                                if (!(d0x * d0x + d1 * d1 > d0)) {
                                                    for (int k2 = ix; k2 <= jx; k2++) {
                                                        if (!matchingSections[(k2 >> 4) - (ix >> 4)]) {
                                                            k2 |= 15;
                                                        } else {
                                                            BlockState blockState = worldChunk.getBlockState(mutable.set(i2, k2, j2));
                                                            if (blocks.contains(blockState.getBlock())) {
                                                                BlockPos pos = mutable.toImmutable();
                                                                list.add(pos);
                                                                if (this.notify.getValue() && this.set10.add(pos)) {
                                                                    String s = blockState.getBlock().getName().getString();
                                                                    ChatUtil.addChatMessage("Found " + s + " at " + i2 + ", " + k2 + ", " + j2);
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (mc.world == world) {
                            this.list10 = list;
                        }
                    } catch (Exception exception) {
                        return;
                    } finally {
                        this.atomicBoolean.set(false);
                        this.cooldownTimer24.reset();
                    }
                });
            }
        }
    }

    @Override
    public void onDisable() {
        this.list10 = List.of();
        this.set10.clear();
        this.atomicBoolean.set(false);
    }

    @Override
    public void onEnable() {
        this.list10 = List.of();
        this.set10.clear();
        this.atomicBoolean.set(false);
    }

    private static boolean[] findMatchingSections(WorldChunk worldChunk, Set<Block> blocks, int var2, int var3) {
        boolean[] aboolean = new boolean[(var3 >> 4) - (var2 >> 4) + 1];

        for (int i = 0; i < aboolean.length; i++) {
            ChunkSection section = worldChunk.getSection(worldChunk.sectionCoordToIndex((var2 >> 4) + i));
            aboolean[i] = section.hasAny(state -> blocks.contains(state.getBlock()));
        }

        return aboolean;
    }

    private int colorFor(BlockPos pos) {
        String colorMode = this.colorMode.getValue();

        return switch (colorMode) {
            case "Theme" -> GlassTheme.getVisualColor();
            case "Custom" -> this.color.getValue();
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            default -> {
                if (mc.world != null) {
                    Block block = mc.world.getBlockState(pos).getBlock();
                    String id = Registries.BLOCK.getId(block).toString();
                    yield this.blocks.swatchColor(id);
                } else {
                    yield GlassTheme.getVisualColor();
                }
            }
        };
    }
}
