package zelesta.topka.features.module.impl.render.targetesp;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Util;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.topka.other.utils.render.GlowSprites;

@Environment(EnvType.CLIENT)
public final class GhostsRenderer {
    public static final int MAX_GHOSTS = 6;
    private static final RenderLayer RENDER_LAYER = createRenderLayer("ghost_ring_solid", BlendFunction.TRANSLUCENT, DepthTestFunction.LEQUAL_DEPTH_TEST);
    private static final RenderLayer RENDER_LAYER_2 = createRenderLayer("ghost_ring_solid_through", BlendFunction.TRANSLUCENT, DepthTestFunction.NO_DEPTH_TEST);
    private static final RenderLayer RENDER_LAYER_3 = createRenderLayer("ghost_ring_light", BlendFunction.LIGHTNING, DepthTestFunction.LEQUAL_DEPTH_TEST);
    private static final RenderLayer RENDER_LAYER_4 = createRenderLayer("ghost_ring_light_through", BlendFunction.LIGHTNING, DepthTestFunction.NO_DEPTH_TEST);
    private static final int INT_VALUE = 44;
    private static final float FLOAT_VALUE = 2.1F;
    private static final float FLOAT_VALUE_2 = 2.7F;
    private static final float FLOAT_VALUE_3 = 0.1F;
    private static final float FLOAT_VALUE_4 = 1.05F;
    private static final float FLOAT_VALUE_5 = 62.831856F;
    private static final int INT_VALUE_2 = 3;
    private static final float FLOAT_VALUE_6 = 0.85F;
    private static final double DOUBLE_VALUE = 2.25;
    private final GlowSprites glowSprites = new GlowSprites();
    private final float[][] floatValues = new float[6][44];
    private final float[][] floatValues2 = new float[6][44];
    private final float[][] floatValues3 = new float[6][44];
    private long lastTime;
    private float floatValue;
    private float floatValue2;
    private Vec3d lerpedPos;
    private Vec3d zero = Vec3d.ZERO;

    public void reset() {
        this.lastTime = 0L;
        this.floatValue = 0.0F;
        this.floatValue2 = 0.0F;
        this.lerpedPos = null;
        this.zero = Vec3d.ZERO;
    }

    public void render(
        MatrixStack matrixStack,
        Immediate consumers,
        LivingEntity target,
        boolean var4,
        GhostsRenderer.Mode_sn loop,
        int ghostRingCount,
        float ghostRingRadius,
        float orbitSpeed,
        float ghostTrail,
        float sizeGlowOFF,
        float sizeGlow,
        int primaryColor,
        int primaryColor2,
        float alpha,
        float tickDelta,
        boolean glowThroughWalls
    ) {
        if (!(alpha <= 0.004F) && target != null) {
            long now = Util.getMeasuringTimeMs();
            float clamped = this.lastTime == 0L ? 0.0F : Math.clamp((float)(now - this.lastTime) / 1000.0F, 0.0F, 0.08F);
            this.lastTime = now;
            this.floatValue = (this.floatValue + clamped * orbitSpeed * 2.1F) % (float) (Math.PI * 2);
            this.floatValue2 = (this.floatValue2 + clamped * orbitSpeed * 2.7F) % 62.831856F;
            Vec3d lerpedPos = target.getLerpedPos(tickDelta);
            this.updateVelocity(lerpedPos, clamped);
            Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
            Vec3d vec = lerpedPos.subtract(camera.getCameraPos());
            float height = Math.max(0.4F, target.getHeight());
            float clamped2 = MathHelper.clamp(target.getWidth() / 0.6F, 0.5F, 3.5F);
            float f3 = sizeGlowOFF * MathHelper.clamp(MathHelper.sqrt(height / 1.8F), 0.6F, 1.8F);
            float f4 = 0.74F * ghostRingRadius * clamped2;
            float f5 = Math.min(1.05F * ghostTrail, 3.7699115F);
            int ghostRingCount2 = loop == GhostsRenderer.Mode_sn.WEAVE ? 2 : MathHelper.clamp(ghostRingCount, 1, 6);

            for (int k = 0; k < ghostRingCount2; k++) {
                this.updateTrail(vec, loop, k, (float)k * (float) (Math.PI * 2) / (float)ghostRingCount2, f5, height, f4 * 1.24F, orbitSpeed);
            }

            this.glowSprites.camera(camera);
            Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();

            for (GhostsRenderer.Mode_sm mode : GhostsRenderer.Mode_sm.values()) {
                VertexConsumer buffer = consumers.getBuffer(
                    mode == GhostsRenderer.Mode_sm.LIGHT
                        ? (glowThroughWalls ? RENDER_LAYER_4 : RENDER_LAYER_3)
                        : (glowThroughWalls ? RENDER_LAYER_2 : RENDER_LAYER)
                );
                if (var4) {
                    this.drawHalo(buffer, positionMatrix, mode, vec, height, f4, 0.128F * f3, primaryColor, primaryColor2, alpha, sizeGlow);
                }

                for (int l = 0; l < ghostRingCount2; l++) {
                    int primaryColor3 = GlowSprites.mix(primaryColor, primaryColor2, 0.5F - 0.5F * MathHelper.cos((double)((float)l * (float) (Math.PI * 2) / (float)ghostRingCount2)));
                    this.drawTrail(
                        buffer,
                        positionMatrix,
                        mode,
                        this.floatValues[l],
                        this.floatValues2[l],
                        this.floatValues3[l],
                        0.13F * f3,
                        primaryColor3,
                        alpha,
                        sizeGlow
                    );
                }
            }
        }
    }

    private void drawTrail(
        VertexConsumer buffer, Matrix4f positionMatrix, GhostsRenderer.Mode_sm mode, float[] var4, float[] var5, float[] var6, float var7, int primaryColor, float factor, float sizeGlow
    ) {
        for (int i = 43; i >= 0; i--) {
            int j = Math.max(0, i - 1);
            int k = Math.min(43, i + 1);
            float f = 1.0F / (float)(k - j);
            float f1 = (var4[k] - var4[j]) * f;
            float f2 = (var5[k] - var5[j]) * f;
            float f3 = (var6[k] - var6[j]) * f;
            float f4 = 1.0F - (float)i / 43.0F;
            float f5 = var7 * (0.16F + 0.84F * (float)Math.pow((double)f4, 0.72));
            float f6 = Math.min(1.0F, f4 * 1.7F) * (float)Math.pow((double)f4, 0.35);
            this.drawTrailPoint(buffer, positionMatrix, mode, i, var4[i], var5[i], var6[i], stretchFactor(var4[i], var5[i], var6[i], f1, f2, f3), f5, primaryColor, factor * f6, sizeGlow);
        }
    }

    private void drawTrailPoint(
        VertexConsumer buffer,
        Matrix4f positionMatrix,
        GhostsRenderer.Mode_sm mode,
        int var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        int primaryColor,
        float alpha,
        float sizeGlow
    ) {
        float f = var8 / (0.85F * var9) * alpha;
        boolean flag = var4 % 3 == 0;
        switch (mode) {
            case BODY:
                if (flag) {
                    this.drawCore(buffer, positionMatrix, var5, var6, var7, var9 * 4.6F, primaryColor, 0.0F, 1.86F * sizeGlow * f / 4.6F);
                }

                this.drawCore(buffer, positionMatrix, var5, var6, var7, var9 * 2.6F, primaryColor, 0.0F, 1.9F * f / 2.6F);
                break;
            case CORE:
                this.drawCore(buffer, positionMatrix, var5, var6, var7, var9 * 1.7F, primaryColor, 0.88F, 3.0F * f / 1.7F);
                break;
            case LIGHT:
                if (flag) {
                    this.drawCore(buffer, positionMatrix, var5, var6, var7, var9 * 5.4F, primaryColor, 0.0F, 0.39F * sizeGlow * f / 5.4F);
                }

                this.drawCore(buffer, positionMatrix, var5, var6, var7, var9 * 2.4F, primaryColor, 0.1F, 0.18F * f / 2.4F);
        }
    }

    private void drawCore(VertexConsumer buffer, Matrix4f positionMatrix, float var3, float var4, float var5, float var6, int primaryColor, float var8, float alpha) {
        this.glowSprites.sprite(buffer, positionMatrix, var3, var4, var5, var6, GlowSprites.withAlpha(GlowSprites.mix(primaryColor, -1, var8), alpha));
    }

    private static RenderLayer createRenderLayer(String text, BlendFunction translucent, DepthTestFunction noDepthTest) {
        RenderPipeline renderPipeline = RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
                .withLocation(Identifier.of("client", "pipeline/" + text))
                .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                .withCull(false)
                .withDepthTestFunction(noDepthTest)
                .withDepthWrite(false)
                .withBlend(translucent)
                .build()
        );
        return RenderLayer.of(
            "client_" + text, RenderSetup.builder(renderPipeline).texture("Sampler0", GlowSprites.TEXTURE).expectedBufferSize(131072).build()
        );
    }

    private void updateVelocity(Vec3d lerpedPos, float var2) {
        if (this.lerpedPos == null || lerpedPos.squaredDistanceTo(this.lerpedPos) > 2.25) {
            this.zero = Vec3d.ZERO;
        } else if (var2 > 0.0F) {
            Vec3d vec = lerpedPos.subtract(this.lerpedPos).multiply(1.0 / (double)var2);
            this.zero = this.zero.lerp(vec, 1.0 - Math.exp(-9.0 * (double)var2));
        }

        this.lerpedPos = lerpedPos;
    }

    private void updateTrail(Vec3d vec, GhostsRenderer.Mode_sn loop, int var3, float var4, float var5, float height, float var7, float orbitSpeed) {
        float f = 0.42F - var4 + this.floatValue2 * 0.1F;
        float f1 = var5 / 43.0F / (2.7F * Math.max(0.2F, orbitSpeed));

        for (int i = 0; i < 44; i++) {
            float f2 = this.floatValue2 - var5 * (float)i / 43.0F;
            float f3 = f2 + var4;
            float f4 = var7;

            float f5 = switch (loop) {
                case SPIRAL -> 0.5F + 0.42F * MathHelper.sin((double)(f2 * 0.7F + var4));
                case WEAVE -> {
                    float f6 = var3 == 0 ? 1.0F : -1.0F;
                    f3 = f6 * f2;
                    yield 0.52F + 0.38F * MathHelper.sin((double)(f3 + this.floatValue2 * 0.1F)) * f6;
                }
                default -> {
                    f4 = var7 * (1.0F + 0.07F * MathHelper.sin((double)(f3 * 2.0F + (float)var3 * 2.1F)));
                    yield 0.52F + 0.4F * MathHelper.cos((double)(f3 - f)) + 0.03F * MathHelper.sin((double)(f3 * 2.0F + (float)var3));
                }
            };
            float f7 = Math.min((float)i * f1, 0.35F) * 0.45F;
            this.floatValues[var3][i] = (float)(vec.x + (double)(MathHelper.cos((double)f3) * f4) - this.zero.x * (double)f7);
            this.floatValues2[var3][i] = (float)(vec.y + (double)(height * f5) - this.zero.y * (double)f7);
            this.floatValues3[var3][i] = (float)(vec.z + (double)(MathHelper.sin((double)f3) * f4) - this.zero.z * (double)f7);
        }
    }

    private void drawHalo(
        VertexConsumer buffer,
        Matrix4f positionMatrix,
        GhostsRenderer.Mode_sm mode,
        Vec3d vec,
        float height,
        float var6,
        float var7,
        int primaryColor,
        int primaryColor2,
        float factor,
        float sizeGlow
    ) {
        float f = 0.5F - 0.5F * MathHelper.cos((double)this.floatValue);
        float x = (float)vec.x;
        float f2 = (float)vec.y + MathHelper.lerp(f, Math.min(height * 0.1F, 0.18F), height * 0.95F);
        float z = (float)vec.z;
        int i = MathHelper.ceil((float) (Math.PI * 2) * var6 / (var7 * 0.34F) / 3.0F) * 3;
        float f4 = (float) (Math.PI * 2) * var6 / (float)i;

        for (int j = 0; j < i; j++) {
            float f5 = (float)j * (float) (Math.PI * 2) / (float)i;
            float cos = MathHelper.cos((double)f5);
            float sin = MathHelper.sin((double)f5);
            float f8 = x + cos * var6;
            float f9 = z + sin * var6;
            int primaryColor3 = GlowSprites.mix(primaryColor2, primaryColor, 0.5F + 0.5F * cos);
            this.drawTrailPoint(buffer, positionMatrix, mode, j, f8, f2, f9, stretchFactor(f8, f2, f9, -sin * f4, 0.0F, cos * f4), var7, primaryColor3, factor, sizeGlow);
        }
    }

    private static float stretchFactor(float var0, float var1, float var2, float var3, float var4, float var5) {
        float f = var3 * var3 + var4 * var4 + var5 * var5;
        float f1 = Math.max(1.0E-6F, var0 * var0 + var1 * var1 + var2 * var2);
        float f2 = var3 * var0 + var4 * var1 + var5 * var2;
        float length = MathHelper.sqrt(Math.max(0.0F, f - f2 * f2 / f1));
        return Math.max(length, MathHelper.sqrt(f) * 0.4F);
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_sm {
        BODY,
        CORE,
        LIGHT;
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_sn {
        LOOP,
        SPIRAL,
        WEAVE;
    }
}
