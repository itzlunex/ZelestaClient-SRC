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
    private static final int INT_VALUE_156 = 96;
    private static final Map<Long, BlockState> MAP_3 = new ConcurrentHashMap<>();
    private static final boolean FLAG = !FabricLoader.getInstance().isModLoaded("sodium");
    private final BooleanSetting placement = new BooleanSetting(this, "Placement", true);
    private final BooleanSetting breaking = new BooleanSetting(this, "Breaking", true);
    private final BooleanSetting reducedMotion = new BooleanSetting(this, "Reduced Motion", false);
    private final NumberSetting durationMs = new NumberSetting(this, "Duration (ms)", 200.0F, 100.0F, 400.0F, 10.0F);
    private final BufferAllocator bufferAllocator36 = new BufferAllocator(65536);
    private final Map<BlockPos, PlaceAnimations.Data_pw> map32 = new LinkedHashMap<>();

    public static boolean hides(BlockPos pos, BlockState state) {
        return !MAP_3.isEmpty() && MAP_3.get(pos.asLong()) == state;
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        this.removeExpired(System.nanoTime());
    }

    @Subscribe
    public void onBlockChange(BlockChangeEvent blockChangeEvent) {
        if (mc.world != null && mc.player != null && blockChangeEvent.pos.isWithinDistance(mc.player.getBlockPos(), 24.0)) {
            this.removeAnimation(blockChangeEvent.pos, true);
            boolean placing = blockChangeEvent.before.isAir() && this.placement.getValue() && canAnimate(blockChangeEvent.after);
            boolean flag1 = blockChangeEvent.after.isAir() && this.breaking.getValue() && canAnimate(blockChangeEvent.before);
            if (placing || flag1) {
                BlockPos pos = blockChangeEvent.pos.toImmutable();
                boolean overlay = this.reducedMotion.getValue() || placing && !FLAG;
                BlockState state = placing ? blockChangeEvent.after : blockChangeEvent.before;
                if (this.map32.size() >= 96) {
                    this.removeAnimation(this.map32.keySet().iterator().next(), true);
                }

                long now = System.nanoTime();
                this.map32.put(pos, new PlaceAnimations.Data_pw(state, placing, overlay, now, this.durationMs.getValue().longValue() * 1000000L));
                if (placing && !overlay) {
                    MAP_3.put(pos.asLong(), state);
                    scheduleRebuild(pos);
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.clearAnimations(false);
    }

    @Subscribe
    public void onRender3D(RenderEvent renderEvent) {
        if (mc.world != null && !this.map32.isEmpty()) {
            long now = System.nanoTime();
            this.removeExpired(now);
            MatrixStack matrixStack = renderEvent.getMatrixStack();
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator36);
            ArrayList list = new ArrayList();

            for (Entry entry : this.map32.entrySet()) {
                BlockPos pos = (BlockPos)entry.getKey();
                PlaceAnimations.Data_pw data = (PlaceAnimations.Data_pw)entry.getValue();
                float clamped = MathHelper.clamp((float)(now - data.start) / (float)data.duration, 0.0F, 1.0F);
                float f1 = 1.0F - (1.0F - clamped) * (1.0F - clamped) * (1.0F - clamped);
                if (data.overlay) {
                    float f2 = this.reducedMotion.getValue() ? 0.015F : 0.015F + (1.0F - f1) * 0.18F;
                    list.add(new Box(pos).expand((double)f2));
                } else {
                    float f3 = data.placing ? MathHelper.lerp(f1, 0.36F, 1.0F) : MathHelper.lerp(f1, 1.0F, 0.05F);
                    matrixStack.push();
                    matrixStack.translate(
                        (double)pos.getX() + 0.5 - cameraPos.x,
                        (double)pos.getY() + 0.5 - cameraPos.y,
                        (double)pos.getZ() + 0.5 - cameraPos.z
                    );
                    matrixStack.scale(f3, f3, f3);
                    matrixStack.translate(-0.5, -0.5, -0.5);
                    int lightmapCoordinates = WorldRenderer.getLightmapCoordinates(mc.world, pos);
                    mc.getBlockRenderManager().renderBlockAsEntity(data.state, matrixStack, consumers, lightmapCoordinates, OverlayTexture.DEFAULT_UV);
                    matrixStack.pop();
                }
            }

            consumers.draw();
            BoxPipeline.draw(renderEvent, this.bufferAllocator36, list, GlassTheme.getVisualColor(), false, true, false, 0.0F, 0.0F, 0, 155);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.clearAnimations(true);
    }

    private void clearAnimations(boolean var1) {
        if (var1) {
            for (BlockPos pos : this.map32.keySet()) {
                if (MAP_3.remove(pos.asLong()) != null) {
                    scheduleRebuild(pos);
                }
            }
        }

        MAP_3.clear();
        this.map32.clear();
    }

    private void removeExpired(long now) {
        Iterator iterator = this.map32.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry)iterator.next();
            PlaceAnimations.Data_pw data = (PlaceAnimations.Data_pw)entry.getValue();
            if (now - data.start >= data.duration) {
                iterator.remove();
                if (MAP_3.remove(((BlockPos)entry.getKey()).asLong()) != null) {
                    scheduleRebuild((BlockPos)entry.getKey());
                }
            }
        }
    }

    private static void scheduleRebuild(BlockPos pos) {
        if (mc.world != null) {
            int x = pos.getX();
            int y = pos.getY();
            int z = pos.getZ();
            mc.worldRenderer.scheduleBlockRenders(x, y, z, x, y, z);
        }
    }

    private static boolean canAnimate(BlockState before) {
        return before.getRenderType() == BlockRenderType.MODEL && !before.hasBlockEntity() && before.getFluidState().isEmpty();
    }

    private void removeAnimation(BlockPos pos, boolean var2) {
        this.map32.remove(pos);
        if (MAP_3.remove(pos.asLong()) != null && var2) {
            scheduleRebuild(pos);
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_pw(BlockState state, boolean placing, boolean overlay, long start, long duration) {
    }
}
