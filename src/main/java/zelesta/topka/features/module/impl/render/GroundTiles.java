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
    private static final double DOUBLE_VALUE_109 = 9.0E-4;
    private static final int INT_VALUE_124 = 2;
    private static final int INT_VALUE_125 = 5;
    private static final long LONG_VALUE_34 = 300L;
    private static final float FLOAT_VALUE_74 = 220.0F;
    private static final float FLOAT_VALUE_75 = 0.6F;
    private static final double DOUBLE_VALUE_110 = 0.02;
    private static final RenderPipeline RENDER_PIPELINE_15 = RenderPipelines.register(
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
    private static final RenderPipeline RENDER_PIPELINE_16 = RenderPipelines.register(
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
    private static final RenderLayer RENDER_LAYER_12 = RenderLayer.of(
        "client_ground_tiles_fill", RenderSetup.builder(RENDER_PIPELINE_15).translucent().expectedBufferSize(16384).build()
    );
    private static final RenderLayer RENDER_LAYER_13 = RenderLayer.of(
        "client_ground_tiles_glow", RenderSetup.builder(RENDER_PIPELINE_16).translucent().expectedBufferSize(16384).build()
    );
    private final Map<Long, Long> map26 = new LinkedHashMap<>();
    private final Map<Long, Long> map27 = new HashMap<>();
    private final Mutable mutable2 = new Mutable();
    private long minValue3 = Long.MIN_VALUE;
    private Vec3d entityPos5;
    private int intValue111;
    private final BufferAllocator bufferAllocator21 = new BufferAllocator(65536);
    private final Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator21);

    public static GroundTiles get() {
        return Modules.get(GroundTiles.class);
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null) {
            long now = System.currentTimeMillis();
            long j = this.length.getValue().longValue();
            this.updateTiles(now);
            if (++this.intValue111 >= 5) {
                this.intValue111 = 0;

                for (long k : this.map26.keySet()) {
                    if (!this.map27.containsKey(k) && !this.isSolidGround(this.mutable2.set(k))) {
                        this.map27.put(k, now);
                    }
                }
            }

            this.map26.entrySet().removeIf(entry -> now - entry.getValue() > j);
            this.map27.entrySet().removeIf(entry -> {
                boolean flag = now - entry.getValue() > 300L;
                if (flag) {
                    this.map26.remove(entry.getKey());
                }

                return flag || !this.map26.containsKey(entry.getKey());
            });
        } else {
            this.clearTiles();
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.clearTiles();
    }

    private static int tileColor(int currentColor, float var1) {
        return ColorUtil.overCol(currentColor, ColorUtil.multDark(currentColor, 0.6F), smoothStep(MathHelper.clamp(var1, 0.0F, 1.0F)));
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null && !this.map26.isEmpty()) {
            long now = System.currentTimeMillis();
            float f = (float)this.length.getValue().longValue();
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
            int currentColor = this.currentColor();
            VertexConsumer buffer = this.immediate.getBuffer(RENDER_LAYER_12);

            for (Entry entry : this.map26.entrySet()) {
                long elapsed = now - (Long)entry.getValue();
                float f1 = this.tileProgress((Long)entry.getKey(), elapsed, f, now) * this.groundOpacity.getValue();
                if (!(f1 <= 0.001F)) {
                    int l = ColorUtil.replAlpha(tileColor(currentColor, (float)elapsed / f), (int)(f1 * 255.0F));
                    BlockPos pos = BlockPos.fromLong((Long)entry.getKey());
                    float deltaX = (float)((double)pos.getX() - cameraPos.x);
                    float deltaZ = (float)((double)pos.getZ() - cameraPos.z);
                    double length = Math.sqrt(
                        square((double)pos.getX() + 0.5 - cameraPos.x)
                            + square((double)pos.getY() + 0.5 - cameraPos.y)
                            + square((double)pos.getZ() + 0.5 - cameraPos.z)
                    );
                    float f5 = (float)((double)pos.getY() + 1.0 + 0.02 - cameraPos.y + MathHelper.clamp(length * 0.004, 0.0, 0.6));
                    buffer.vertex(positionMatrix, deltaX, f5, deltaZ).color(l);
                    buffer.vertex(positionMatrix, deltaX, f5, deltaZ + 1.0F).color(l);
                    buffer.vertex(positionMatrix, deltaX + 1.0F, f5, deltaZ + 1.0F).color(l);
                    buffer.vertex(positionMatrix, deltaX + 1.0F, f5, deltaZ).color(l);
                }
            }

            float groundGlow = this.groundGlow.getValue();
            if (groundGlow > 0.001F) {
                float groundGlowHeight = this.groundGlowHeight.getValue();
                VertexConsumer buffer2 = this.immediate.getBuffer(RENDER_LAYER_13);

                for (Entry entry : this.map26.entrySet()) {
                    long elapsed = now - (Long)entry.getValue();
                    float f12 = this.tileProgress((Long)entry.getKey(), elapsed, f, now) * groundGlow;
                    if (!(f12 <= 0.001F)) {
                        int j1 = ColorUtil.replAlpha(tileColor(currentColor, (float)elapsed / f), (int)(f12 * 255.0F));
                        BlockPos pos = BlockPos.fromLong((Long)entry.getKey());
                        float deltaX = (float)((double)pos.getX() - cameraPos.x);
                        float deltaX2 = deltaX + 1.0F;
                        float deltaZ = (float)((double)pos.getZ() - cameraPos.z);
                        float deltaZ2 = deltaZ + 1.0F;
                        float f8 = (float)((double)pos.getY() + 1.001 - cameraPos.y);
                        float f9 = f8 + groundGlowHeight;
                        if (!this.map26.containsKey(pos.north().asLong())) {
                            putQuad(buffer2, positionMatrix, deltaX, deltaZ, deltaX2, deltaZ, f8, f9, j1);
                        }

                        if (!this.map26.containsKey(pos.south().asLong())) {
                            putQuad(buffer2, positionMatrix, deltaX2, deltaZ2, deltaX, deltaZ2, f8, f9, j1);
                        }

                        if (!this.map26.containsKey(pos.west().asLong())) {
                            putQuad(buffer2, positionMatrix, deltaX, deltaZ2, deltaX, deltaZ, f8, f9, j1);
                        }

                        if (!this.map26.containsKey(pos.east().asLong())) {
                            putQuad(buffer2, positionMatrix, deltaX2, deltaZ, deltaX2, deltaZ2, f8, f9, j1);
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
        this.clearTiles();
    }

    private float tileProgress(long var1, long elapsed, float var5, long now) {
        if (elapsed >= 0L && !((float)elapsed > var5)) {
            float f = 1.0F - (float)elapsed / var5;
            float clamped = MathHelper.clamp((float)elapsed / 220.0F, 0.0F, 1.0F);
            return clamped * smoothStep(f) * this.fadeRemaining(var1, now);
        } else {
            return 0.0F;
        }
    }

    private void updateTiles(long now) {
        Vec3d entityPos = mc.player.getEntityPos();
        if (this.entityPos5 != null) {
            double deltaX = entityPos.x - this.entityPos5.x;
            double deltaZ = entityPos.z - this.entityPos5.z;
            if (deltaX * deltaX + deltaZ * deltaZ < 9.0E-4) {
                return;
            }
        }

        this.entityPos5 = entityPos;
        BlockPos groundBelowPlayer = this.groundBelowPlayer();
        if (groundBelowPlayer == null) {
            this.minValue3 = Long.MIN_VALUE;
        } else {
            long minValue = groundBelowPlayer.asLong();
            if (minValue != this.minValue3) {
                this.minValue3 = minValue;
                this.map26.put(minValue, now);
                this.map27.remove(minValue);
            }
        }
    }

    private static double square(double var0) {
        return var0 * var0;
    }

    private static void putQuad(VertexConsumer buffer, Matrix4f positionMatrix, float deltaX, float deltaZ, float deltaX2, float deltaZ2, float var6, float var7, int var8) {
        int i = var8 & 16777215;
        buffer.vertex(positionMatrix, deltaX, var6, deltaZ).color(var8);
        buffer.vertex(positionMatrix, deltaX2, var6, deltaZ2).color(var8);
        buffer.vertex(positionMatrix, deltaX2, var7, deltaZ2).color(i);
        buffer.vertex(positionMatrix, deltaX, var7, deltaZ).color(i);
    }

    private boolean isSolidGround(BlockPos pos) {
        BlockState blockState = mc.world.getBlockState(pos);
        return !blockState.isAir() && Block.isShapeFullCube(blockState.getCollisionShape(mc.world, pos));
    }

    private BlockPos groundBelowPlayer() {
        this.mutable2
            .set(
                MathHelper.floor(mc.player.getX()),
                MathHelper.floor(mc.player.getY()) - 1,
                MathHelper.floor(mc.player.getZ())
            );

        for (int i = 0; i <= 2; i++) {
            if (this.isSolidGround(this.mutable2)) {
                return this.mutable2.toImmutable();
            }

            this.mutable2.move(Direction.DOWN);
        }

        return null;
    }

    private static float smoothStep(float var0) {
        return var0 * var0 * (3.0F - 2.0F * var0);
    }

    private int currentColor() {
        String colorMode = this.colorMode.getValue();

        return switch (colorMode) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.trailColor.getValue();
            default -> GlassTheme.getVisualColor();
        };
    }

    private float fadeRemaining(long var1, long now) {
        Long olong = this.map27.get(var1);
        return olong == null ? 1.0F : MathHelper.clamp(1.0F - (float)(now - olong) / 300.0F, 0.0F, 1.0F);
    }

    private void clearTiles() {
        this.map26.clear();
        this.map27.clear();
        this.minValue3 = Long.MIN_VALUE;
        this.entityPos5 = null;
    }
}
