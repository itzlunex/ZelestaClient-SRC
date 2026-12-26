package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "GroundTiles",
    desc = "Glowing floor tiles",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class GroundTiles extends Module {
    public final NumberSetting length = new NumberSetting(this, "Length", 1500.0F, 500.0F, 4000.0F, 50.0F);
    public final NumberSetting groundOpacity = new NumberSetting(this, "Opacity", 0.55F, 0.1F, 1.0F, 0.05F);
    public final NumberSetting groundGlow = new NumberSetting(this, "Edge glow", 0.8F, 0.0F, 1.0F, 0.05F);
    public final NumberSetting groundGlowHeight = new NumberSetting(this, "Edge height", 0.35F, 0.05F, 1.0F, 0.05F);
    public final ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom");
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final ColorSetting trailColor = new ColorSetting(this, "Color", -49088).setVisible(() -> this.colorMode.is("Custom"));
    private static final double DOUBLE_VALUE = 9.0E-4;
    private static final int INT_VALUE = 2;
    private static final int INT_VALUE_2 = 5;
    private static final long LONG_VALUE = 300L;
    private static final float FLOAT_VALUE = 220.0F;
    private static final float FLOAT_VALUE_2 = 0.6F;
    private static final double DOUBLE_VALUE_2 = 0.02;
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/ground_tiles_fill"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withDepthBias(-2.0F, -20.0F)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/ground_tiles_glow"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withDepthBias(-1.0F, -6.0F)
            .withBlend(BlendFunction.LIGHTNING)
            .build()
    );
    private static final RenderLayer RENDER_LAYER = RenderLayer.of(
        "client_ground_tiles_fill", RenderSetup.builder(RENDER_PIPELINE).translucent().expectedBufferSize(16384).build()
    );
    private static final RenderLayer RENDER_LAYER_2 = RenderLayer.of(
        "client_ground_tiles_glow", RenderSetup.builder(RENDER_PIPELINE_2).translucent().expectedBufferSize(16384).build()
    );
    private final Map<Long, Long> map = new LinkedHashMap<>();
    private final Map<Long, Long> map2 = new HashMap<>();
    private final Mutable mutable = new Mutable();
    private long longValue = Long.MIN_VALUE;
    private Vec3d vec3d;
    private int intValue;
    private final BufferAllocator bufferAllocator = new BufferAllocator(65536);
    private final Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);

    public static GroundTiles get() {
        return Modules.get(GroundTiles.class);
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.world != null) {
            long i = System.currentTimeMillis();
            long j = this.length.getValue().longValue();
            this.priv_iik(i);
            if (++this.intValue >= 5) {
                this.intValue = 0;

                for (long k : this.map.keySet()) {
                    if (!this.map2.containsKey(k) && !this.priv_vik(this.mutable.set(k))) {
                        this.map2.put(k, i);
                    }
                }
            }

            this.map.entrySet().removeIf(var4x -> i - var4x.getValue() > j);
            this.map2.entrySet().removeIf(var3 -> {
                boolean flag = i - var3.getValue() > 300L;
                if (flag) {
                    this.map.remove(var3.getKey());
                }

                return flag || !this.map.containsKey(var3.getKey());
            });
        } else {
            this.priv_eik();
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_eik();
    }

    private static int priv_pik(int var0, float var1) {
        return ColorUtil.overCol(var0, ColorUtil.multDark(var0, 0.6F), priv_lik(MathHelper.clamp(var1, 0.0F, 1.0F)));
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (mc.player != null && mc.world != null && !this.map.isEmpty()) {
            long i = System.currentTimeMillis();
            float f = (float)this.length.getValue().longValue();
            Vec3d vec3dx = mc.gameRenderer.getCamera().getCameraPos();
            Matrix4f matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
            int j = this.priv_gik();
            VertexConsumer vertexconsumer = this.immediate.getBuffer(RENDER_LAYER);

            for (Entry entry : this.map.entrySet()) {
                long k = i - (Long)entry.getValue();
                float f1 = this.priv_fik((Long)entry.getKey(), k, f, i) * this.groundOpacity.getValue();
                if (!(f1 <= 0.001F)) {
                    int l = ColorUtil.replAlpha(priv_pik(j, (float)k / f), (int)(f1 * 255.0F));
                    BlockPos blockpos = BlockPos.fromLong((Long)entry.getKey());
                    float f2 = (float)((double)blockpos.getX() - vec3dx.x);
                    float f3 = (float)((double)blockpos.getZ() - vec3dx.z);
                    double d0 = Math.sqrt(
                        priv_mik((double)blockpos.getX() + 0.5 - vec3dx.x)
                            + priv_mik((double)blockpos.getY() + 0.5 - vec3dx.y)
                            + priv_mik((double)blockpos.getZ() + 0.5 - vec3dx.z)
                    );
                    float f5 = (float)((double)blockpos.getY() + 1.0 + 0.02 - vec3dx.y + MathHelper.clamp(d0 * 0.004, 0.0, 0.6));
                    vertexconsumer.vertex(matrix4f, f2, f5, f3).color(l);
                    vertexconsumer.vertex(matrix4f, f2, f5, f3 + 1.0F).color(l);
                    vertexconsumer.vertex(matrix4f, f2 + 1.0F, f5, f3 + 1.0F).color(l);
                    vertexconsumer.vertex(matrix4f, f2 + 1.0F, f5, f3).color(l);
                }
            }

            float f10 = this.groundGlow.getValue();
            if (f10 > 0.001F) {
                float f11 = this.groundGlowHeight.getValue();
                VertexConsumer vertexconsumer1 = this.immediate.getBuffer(RENDER_LAYER_2);

                for (Entry entry1 : this.map.entrySet()) {
                    long i1 = i - (Long)entry1.getValue();
                    float f12 = this.priv_fik((Long)entry1.getKey(), i1, f, i) * f10;
                    if (!(f12 <= 0.001F)) {
                        int j1 = ColorUtil.replAlpha(priv_pik(j, (float)i1 / f), (int)(f12 * 255.0F));
                        BlockPos blockpos1 = BlockPos.fromLong((Long)entry1.getKey());
                        float f4 = (float)((double)blockpos1.getX() - vec3dx.x);
                        float f13 = f4 + 1.0F;
                        float f6 = (float)((double)blockpos1.getZ() - vec3dx.z);
                        float f7 = f6 + 1.0F;
                        float f8 = (float)((double)blockpos1.getY() + 1.001 - vec3dx.y);
                        float f9 = f8 + f11;
                        if (!this.map.containsKey(blockpos1.north().asLong())) {
                            priv_wik(vertexconsumer1, matrix4f, f4, f6, f13, f6, f8, f9, j1);
                        }

                        if (!this.map.containsKey(blockpos1.south().asLong())) {
                            priv_wik(vertexconsumer1, matrix4f, f13, f7, f4, f7, f8, f9, j1);
                        }

                        if (!this.map.containsKey(blockpos1.west().asLong())) {
                            priv_wik(vertexconsumer1, matrix4f, f4, f7, f4, f6, f8, f9, j1);
                        }

                        if (!this.map.containsKey(blockpos1.east().asLong())) {
                            priv_wik(vertexconsumer1, matrix4f, f13, f6, f13, f7, f8, f9, j1);
                        }
                    }
                }
            }

            this.immediate.draw();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_eik();
    }

    private float priv_fik(long var1, long var3, float var5, long var6) {
        if (var3 >= 0L && !((float)var3 > var5)) {
            float f = 1.0F - (float)var3 / var5;
            float f1 = MathHelper.clamp((float)var3 / 220.0F, 0.0F, 1.0F);
            return f1 * priv_lik(f) * this.priv_oik(var1, var6);
        } else {
            return 0.0F;
        }
    }

    private void priv_iik(long var1) {
        Vec3d vec3dx = mc.player.getEntityPos();
        if (this.vec3d != null) {
            double d0 = vec3dx.x - this.vec3d.x;
            double d1 = vec3dx.z - this.vec3d.z;
            if (d0 * d0 + d1 * d1 < 9.0E-4) {
                return;
            }
        }

        this.vec3d = vec3dx;
        BlockPos blockpos = this.priv_uik();
        if (blockpos == null) {
            this.longValue = Long.MIN_VALUE;
        } else {
            long i = blockpos.asLong();
            if (i != this.longValue) {
                this.longValue = i;
                this.map.put(i, var1);
                this.map2.remove(i);
            }
        }
    }

    private static double priv_mik(double var0) {
        return var0 * var0;
    }

    private static void priv_wik(VertexConsumer var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8) {
        int i = var8 & 16777215;
        var0.vertex(var1, var2, var6, var3).color(var8);
        var0.vertex(var1, var4, var6, var5).color(var8);
        var0.vertex(var1, var4, var7, var5).color(i);
        var0.vertex(var1, var2, var7, var3).color(i);
    }

    private boolean priv_vik(BlockPos var1) {
        BlockState blockstate = mc.world.getBlockState(var1);
        return !blockstate.isAir() && Block.isShapeFullCube(blockstate.getCollisionShape(mc.world, var1));
    }

    private BlockPos priv_uik() {
        this.mutable
            .set(
                MathHelper.floor(mc.player.getX()),
                MathHelper.floor(mc.player.getY()) - 1,
                MathHelper.floor(mc.player.getZ())
            );

        for (int i = 0; i <= 2; i++) {
            if (this.priv_vik(this.mutable)) {
                return this.mutable.toImmutable();
            }

            this.mutable.move(Direction.DOWN);
        }

        return null;
    }

    private static float priv_lik(float var0) {
        return var0 * var0 * (3.0F - 2.0F * var0);
    }

    private int priv_gik() {
        String s = this.colorMode.getValue();

        return switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.trailColor.getValue();
            default -> GlassTheme.getVisualColor();
        };
    }

    private float priv_oik(long var1, long var3) {
        Long olong = this.map2.get(var1);
        return olong == null ? 1.0F : MathHelper.clamp(1.0F - (float)(var3 - olong) / 300.0F, 0.0F, 1.0F);
    }

    private void priv_eik() {
        this.map.clear();
        this.map2.clear();
        this.longValue = Long.MIN_VALUE;
        this.vec3d = null;
    }
}
