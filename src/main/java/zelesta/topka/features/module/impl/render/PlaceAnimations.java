package zelesta.topka.features.module.impl.render;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.BlockChangeEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.render.BoxPipeline;

@ModuleInfo(
    name = "Place Animations",
    desc = "Block place animations",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public final class PlaceAnimations extends Module {
    private static final int INT_VALUE = 96;
    private static final Map<Long, BlockState> MAP = new ConcurrentHashMap<>();
    private static final boolean FLAG = !FabricLoader.getInstance().isModLoaded("sodium");
    private final BooleanSetting placement = new BooleanSetting(this, "Placement", true);
    private final BooleanSetting breaking = new BooleanSetting(this, "Breaking", true);
    private final BooleanSetting reducedMotion = new BooleanSetting(this, "Reduced Motion", false);
    private final NumberSetting durationMs = new NumberSetting(this, "Duration (ms)", 200.0F, 100.0F, 400.0F, 10.0F);
    private final BufferAllocator bufferAllocator = new BufferAllocator(65536);
    private final Map<BlockPos, PlaceAnimations.Data_pw> map = new LinkedHashMap<>();

    public static boolean hides(BlockPos var0, BlockState var1) {
        return !MAP.isEmpty() && MAP.get(var0.asLong()) == var1;
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        this.priv_rjg(System.nanoTime());
    }

    @Subscribe
    public void onBlockChange(BlockChangeEvent var1) {
        if (mc.world != null && mc.player != null && var1.pos.isWithinDistance(mc.player.getBlockPos(), 24.0)) {
            this.priv_zjg(var1.pos, true);
            boolean flag = var1.before.isAir() && this.placement.getValue() && priv_qjg(var1.after);
            boolean flag1 = var1.after.isAir() && this.breaking.getValue() && priv_qjg(var1.before);
            if (flag || flag1) {
                BlockPos blockpos = var1.pos.toImmutable();
                boolean flag2 = this.reducedMotion.getValue() || flag && !FLAG;
                BlockState blockstate = flag ? var1.after : var1.before;
                if (this.map.size() >= 96) {
                    this.priv_zjg(this.map.keySet().iterator().next(), true);
                }

                long i = System.nanoTime();
                this.map.put(blockpos, new PlaceAnimations.Data_pw(blockstate, flag, flag2, i, this.durationMs.getValue().longValue() * 1000000L));
                if (flag && !flag2) {
                    MAP.put(blockpos.asLong(), blockstate);
                    priv_xjg(blockpos);
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_sjg(false);
    }

    @Subscribe
    public void onRender3D(RenderEvent var1) {
        if (mc.world != null && !this.map.isEmpty()) {
            long i = System.nanoTime();
            this.priv_rjg(i);
            MatrixStack matrixstack = var1.getMatrixStack();
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            ArrayList arraylist = new ArrayList();

            for (Entry entry : this.map.entrySet()) {
                BlockPos blockpos = (BlockPos)entry.getKey();
                PlaceAnimations.Data_pw placeanimations$data_pw = (PlaceAnimations.Data_pw)entry.getValue();
                float f = MathHelper.clamp((float)(i - placeanimations$data_pw.start) / (float)placeanimations$data_pw.duration, 0.0F, 1.0F);
                float f1 = 1.0F - (1.0F - f) * (1.0F - f) * (1.0F - f);
                if (placeanimations$data_pw.overlay) {
                    float f2 = this.reducedMotion.getValue() ? 0.015F : 0.015F + (1.0F - f1) * 0.18F;
                    arraylist.add(new Box(blockpos).expand((double)f2));
                } else {
                    float f3 = placeanimations$data_pw.placing ? MathHelper.lerp(f1, 0.36F, 1.0F) : MathHelper.lerp(f1, 1.0F, 0.05F);
                    matrixstack.push();
                    matrixstack.translate(
                        (double)blockpos.getX() + 0.5 - vec3d.x,
                        (double)blockpos.getY() + 0.5 - vec3d.y,
                        (double)blockpos.getZ() + 0.5 - vec3d.z
                    );
                    matrixstack.scale(f3, f3, f3);
                    matrixstack.translate(-0.5, -0.5, -0.5);
                    int j = WorldRenderer.getLightmapCoordinates(mc.world, blockpos);
                    mc.getBlockRenderManager().renderBlockAsEntity(placeanimations$data_pw.state, matrixstack, immediate, j, OverlayTexture.DEFAULT_UV);
                    matrixstack.pop();
                }
            }

            immediate.draw();
            BoxPipeline.draw(var1, this.bufferAllocator, arraylist, GlassTheme.getVisualColor(), false, true, false, 0.0F, 0.0F, 0, 155);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_sjg(true);
    }

    private void priv_sjg(boolean var1) {
        if (var1) {
            for (BlockPos blockpos : this.map.keySet()) {
                if (MAP.remove(blockpos.asLong()) != null) {
                    priv_xjg(blockpos);
                }
            }
        }

        MAP.clear();
        this.map.clear();
    }

    private void priv_rjg(long var1) {
        Iterator iterator = this.map.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry)iterator.next();
            PlaceAnimations.Data_pw placeanimations$data_pw = (PlaceAnimations.Data_pw)entry.getValue();
            if (var1 - placeanimations$data_pw.start >= placeanimations$data_pw.duration) {
                iterator.remove();
                if (MAP.remove(((BlockPos)entry.getKey()).asLong()) != null) {
                    priv_xjg((BlockPos)entry.getKey());
                }
            }
        }
    }

    private static void priv_xjg(BlockPos var0) {
        if (mc.world != null) {
            int i = var0.getX();
            int j = var0.getY();
            int k = var0.getZ();
            mc.worldRenderer.scheduleBlockRenders(i, j, k, i, j, k);
        }
    }

    private static boolean priv_qjg(BlockState var0) {
        return var0.getRenderType() == BlockRenderType.MODEL && !var0.hasBlockEntity() && var0.getFluidState().isEmpty();
    }

    private void priv_zjg(BlockPos var1, boolean var2) {
        this.map.remove(var1);
        if (MAP.remove(var1.asLong()) != null && var2) {
            priv_xjg(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_pw(BlockState state, boolean placing, boolean overlay, long start, long duration) {
    }
}
