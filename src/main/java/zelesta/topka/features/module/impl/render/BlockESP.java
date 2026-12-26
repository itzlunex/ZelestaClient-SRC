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
    private volatile List<BlockPos> list;
    private final Set<BlockPos> set;
    private final AtomicBoolean atomicBoolean;
    private final CooldownTimer cooldownTimer;
    private final BufferAllocator bufferAllocator;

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
        this.list = List.of();
        this.set = ConcurrentHashMap.newKeySet();
        this.atomicBoolean = new AtomicBoolean(false);
        this.cooldownTimer = new CooldownTimer();
        this.bufferAllocator = new BufferAllocator(32768);
    }

    public static BlockESP get() {
        return Modules.get(BlockESP.class);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.list = List.of();
        this.set.clear();
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (mc.player != null && !this.list.isEmpty()) {
            int i = (int)(this.fillAlpha.getValue() * 255.0F);
            int j = (int)(this.outlineAlpha.getValue() * 255.0F);
            List listx = this.list;
            ArrayList arraylist = new ArrayList(listx.size());
            int[] aint = new int[listx.size()];

            for (int k = 0; k < listx.size(); k++) {
                BlockPos blockpos = (BlockPos)listx.get(k);
                aint[k] = this.priv_uhn(blockpos);
                arraylist.add(new Box(blockpos));
            }

            BoxPipeline.draw(
                var1, this.bufferAllocator, arraylist, var1x -> aint[var1x], this.fill.getValue(), this.outline.getValue(), true, 0.35F, 1.5F, i, j, true
            );
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null && this.cooldownTimer.finished(400.0) && this.atomicBoolean.compareAndSet(false, true)) {
            Set setx = this.blocks.resolveBlocks();
            if (setx.isEmpty()) {
                this.list = List.of();
                this.atomicBoolean.set(false);
            } else {
                BlockPos blockpos = mc.player.getBlockPos();
                int i = Math.round(this.range.getValue());
                double d0 = (double)i * (double)i;
                int j = (i >> 4) + 1;
                int k = blockpos.getX() >> 4;
                int l = blockpos.getZ() >> 4;
                ClientWorld clientworld = mc.world;
                CompletableFuture.runAsync(() -> {
                    try {
                        ArrayList arraylist = new ArrayList();
                        Mutable mutable = new Mutable();
                        int ix = Math.max(clientworld.getBottomY(), blockpos.getY() - i);
                        int jx = Math.min(clientworld.getTopYInclusive(), blockpos.getY() + i);
                        if (ix > jx) {
                            this.list = List.of();
                            return;
                        }

                        for (int kx = k - j; kx <= k + j; kx++) {
                            for (int lx = l - j; lx <= l + j; lx++) {
                                if (clientworld.isChunkLoaded(kx, lx)) {
                                    WorldChunk worldchunk = clientworld.getChunkManager().getWorldChunk(kx, lx, false);
                                    if (worldchunk != null) {
                                        int i1 = kx << 4;
                                        int j1 = lx << 4;
                                        boolean[] aboolean = priv_ihn(worldchunk, setx, ix, jx);

                                        for (int k1 = 0; k1 < 16; k1++) {
                                            for (int l1 = 0; l1 < 16; l1++) {
                                                int i2 = i1 + k1;
                                                int j2 = j1 + l1;
                                                double d0x = (double)i2 + 0.5 - (double)blockpos.getX();
                                                double d1 = (double)j2 + 0.5 - (double)blockpos.getZ();
                                                if (!(d0x * d0x + d1 * d1 > d0)) {
                                                    for (int k2 = ix; k2 <= jx; k2++) {
                                                        if (!aboolean[(k2 >> 4) - (ix >> 4)]) {
                                                            k2 |= 15;
                                                        } else {
                                                            BlockState blockstate = worldchunk.getBlockState(mutable.set(i2, k2, j2));
                                                            if (setx.contains(blockstate.getBlock())) {
                                                                BlockPos blockposx = mutable.toImmutable();
                                                                arraylist.add(blockposx);
                                                                if (this.notify.getValue() && this.set.add(blockposx)) {
                                                                    String s = blockstate.getBlock().getName().getString();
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

                        if (mc.world == clientworld) {
                            this.list = arraylist;
                        }
                    } catch (Exception var35) {
                        return;
                    } finally {
                        this.atomicBoolean.set(false);
                        this.cooldownTimer.reset();
                    }
                });
            }
        }
    }

    @Override
    public void onDisable() {
        this.list = List.of();
        this.set.clear();
        this.atomicBoolean.set(false);
    }

    @Override
    public void onEnable() {
        this.list = List.of();
        this.set.clear();
        this.atomicBoolean.set(false);
    }

    private static boolean[] priv_ihn(WorldChunk var0, Set<Block> var1, int var2, int var3) {
        boolean[] aboolean = new boolean[(var3 >> 4) - (var2 >> 4) + 1];

        for (int i = 0; i < aboolean.length; i++) {
            ChunkSection chunksection = var0.getSection(var0.sectionCoordToIndex((var2 >> 4) + i));
            aboolean[i] = chunksection.hasAny(var1xx -> var1.contains(var1xx.getBlock()));
        }

        return aboolean;
    }

    private int priv_uhn(BlockPos var1) {
        String s = this.colorMode.getValue();

        return switch (s) {
            case "Theme" -> GlassTheme.getVisualColor();
            case "Custom" -> this.color.getValue();
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            default -> {
                if (mc.world != null) {
                    Block block = mc.world.getBlockState(var1).getBlock();
                    String s1 = Registries.BLOCK.getId(block).toString();
                    yield this.blocks.swatchColor(s1);
                } else {
                    yield GlassTheme.getVisualColor();
                }
            }
        };
    }
}
