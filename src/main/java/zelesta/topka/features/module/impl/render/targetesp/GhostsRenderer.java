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
    private static final RenderLayer RENDER_LAYER = priv_wmb("ghost_ring_solid", BlendFunction.TRANSLUCENT, DepthTestFunction.LEQUAL_DEPTH_TEST);
    private static final RenderLayer RENDER_LAYER_2 = priv_wmb("ghost_ring_solid_through", BlendFunction.TRANSLUCENT, DepthTestFunction.NO_DEPTH_TEST);
    private static final RenderLayer RENDER_LAYER_3 = priv_wmb("ghost_ring_light", BlendFunction.LIGHTNING, DepthTestFunction.LEQUAL_DEPTH_TEST);
    private static final RenderLayer RENDER_LAYER_4 = priv_wmb("ghost_ring_light_through", BlendFunction.LIGHTNING, DepthTestFunction.NO_DEPTH_TEST);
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
    private long longValue;
    private float floatValue;
    private float floatValue2;
    private Vec3d vec3d;
    private Vec3d vec3d2 = Vec3d.ZERO;

    public void reset() {
        this.longValue = 0L;
        this.floatValue = 0.0F;
        this.floatValue2 = 0.0F;
        this.vec3d = null;
        this.vec3d2 = Vec3d.ZERO;
    }

    public void render(
        MatrixStack var1,
        Immediate var2,
        LivingEntity var3,
        boolean var4,
        GhostsRenderer.Mode_sn var5,
        int var6,
        float var7,
        float var8,
        float var9,
        float var10,
        float var11,
        int var12,
        int var13,
        float var14,
        float var15,
        boolean var16
    ) {
        if (!(var14 <= 0.004F) && var3 != null) {
            long i = Util.getMeasuringTimeMs();
            float f = this.longValue == 0L ? 0.0F : Math.clamp((float)(i - this.longValue) / 1000.0F, 0.0F, 0.08F);
            this.longValue = i;
            this.floatValue = (this.floatValue + f * var8 * 2.1F) % (float) (Math.PI * 2);
            this.floatValue2 = (this.floatValue2 + f * var8 * 2.7F) % 62.831856F;
            Vec3d vec3dx = var3.getLerpedPos(var15);
            this.priv_lmb(vec3dx, f);
            Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
            Vec3d vec3d1 = vec3dx.subtract(camera.getCameraPos());
            float f1 = Math.max(0.4F, var3.getHeight());
            float f2 = MathHelper.clamp(var3.getWidth() / 0.6F, 0.5F, 3.5F);
            float f3 = var10 * MathHelper.clamp(MathHelper.sqrt(f1 / 1.8F), 0.6F, 1.8F);
            float f4 = 0.74F * var7 * f2;
            float f5 = Math.min(1.05F * var9, 3.7699115F);
            int j = var5 == GhostsRenderer.Mode_sn.WEAVE ? 2 : MathHelper.clamp(var6, 1, 6);

            for (int k = 0; k < j; k++) {
                this.priv_nmb(vec3d1, var5, k, (float)k * (float) (Math.PI * 2) / (float)j, f5, f1, f4 * 1.24F, var8);
            }

            this.glowSprites.camera(camera);
            Matrix4f matrix4f = var1.peek().getPositionMatrix();

            for (GhostsRenderer.Mode_sm ghostsrenderer$mode_sm : GhostsRenderer.Mode_sm.values()) {
                VertexConsumer vertexconsumer = var2.getBuffer(
                    ghostsrenderer$mode_sm == GhostsRenderer.Mode_sm.LIGHT
                        ? (var16 ? RENDER_LAYER_4 : RENDER_LAYER_3)
                        : (var16 ? RENDER_LAYER_2 : RENDER_LAYER)
                );
                if (var4) {
                    this.priv_mmb(vertexconsumer, matrix4f, ghostsrenderer$mode_sm, vec3d1, f1, f4, 0.128F * f3, var12, var13, var14, var11);
                }

                for (int l = 0; l < j; l++) {
                    int i1 = GlowSprites.mix(var12, var13, 0.5F - 0.5F * MathHelper.cos((double)((float)l * (float) (Math.PI * 2) / (float)j)));
                    this.priv_ymb(
                        vertexconsumer,
                        matrix4f,
                        ghostsrenderer$mode_sm,
                        this.floatValues[l],
                        this.floatValues2[l],
                        this.floatValues3[l],
                        0.13F * f3,
                        i1,
                        var14,
                        var11
                    );
                }
            }
        }
    }

    private void priv_ymb(
        VertexConsumer var1, Matrix4f var2, GhostsRenderer.Mode_sm var3, float[] var4, float[] var5, float[] var6, float var7, int var8, float var9, float var10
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
            this.priv_bbmb(var1, var2, var3, i, var4[i], var5[i], var6[i], priv_aamb(var4[i], var5[i], var6[i], f1, f2, f3), f5, var8, var9 * f6, var10);
        }
    }

    private void priv_bbmb(
        VertexConsumer var1,
        Matrix4f var2,
        GhostsRenderer.Mode_sm var3,
        int var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        int var10,
        float var11,
        float var12
    ) {
        float f = var8 / (0.85F * var9) * var11;
        boolean flag = var4 % 3 == 0;
        switch (var3) {
            case BODY:
                if (flag) {
                    this.priv_amc(var1, var2, var5, var6, var7, var9 * 4.6F, var10, 0.0F, 1.86F * var12 * f / 4.6F);
                }

                this.priv_amc(var1, var2, var5, var6, var7, var9 * 2.6F, var10, 0.0F, 1.9F * f / 2.6F);
                break;
            case CORE:
                this.priv_amc(var1, var2, var5, var6, var7, var9 * 1.7F, var10, 0.88F, 3.0F * f / 1.7F);
                break;
            case LIGHT:
                if (flag) {
                    this.priv_amc(var1, var2, var5, var6, var7, var9 * 5.4F, var10, 0.0F, 0.39F * var12 * f / 5.4F);
                }

                this.priv_amc(var1, var2, var5, var6, var7, var9 * 2.4F, var10, 0.1F, 0.18F * f / 2.4F);
        }
    }

    private void priv_amc(VertexConsumer var1, Matrix4f var2, float var3, float var4, float var5, float var6, int var7, float var8, float var9) {
        this.glowSprites.sprite(var1, var2, var3, var4, var5, var6, GlowSprites.withAlpha(GlowSprites.mix(var7, -1, var8), var9));
    }

    private static RenderLayer priv_wmb(String var0, BlendFunction var1, DepthTestFunction var2) {
        RenderPipeline renderpipeline = RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
                .withLocation(Identifier.of("client", "pipeline/" + var0))
                .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                .withCull(false)
                .withDepthTestFunction(var2)
                .withDepthWrite(false)
                .withBlend(var1)
                .build()
        );
        return RenderLayer.of(
            "client_" + var0, RenderSetup.builder(renderpipeline).texture("Sampler0", GlowSprites.TEXTURE).expectedBufferSize(131072).build()
        );
    }

    private void priv_lmb(Vec3d var1, float var2) {
        if (this.vec3d == null || var1.squaredDistanceTo(this.vec3d) > 2.25) {
            this.vec3d2 = Vec3d.ZERO;
        } else if (var2 > 0.0F) {
            Vec3d vec3dx = var1.subtract(this.vec3d).multiply(1.0 / (double)var2);
            this.vec3d2 = this.vec3d2.lerp(vec3dx, 1.0 - Math.exp(-9.0 * (double)var2));
        }

        this.vec3d = var1;
    }

    private void priv_nmb(Vec3d var1, GhostsRenderer.Mode_sn var2, int var3, float var4, float var5, float var6, float var7, float var8) {
        float f = 0.42F - var4 + this.floatValue2 * 0.1F;
        float f1 = var5 / 43.0F / (2.7F * Math.max(0.2F, var8));

        for (int i = 0; i < 44; i++) {
            float f2 = this.floatValue2 - var5 * (float)i / 43.0F;
            float f3 = f2 + var4;
            float f4 = var7;

            float f5 = switch (var2) {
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
            this.floatValues[var3][i] = (float)(var1.x + (double)(MathHelper.cos((double)f3) * f4) - this.vec3d2.x * (double)f7);
            this.floatValues2[var3][i] = (float)(var1.y + (double)(var6 * f5) - this.vec3d2.y * (double)f7);
            this.floatValues3[var3][i] = (float)(var1.z + (double)(MathHelper.sin((double)f3) * f4) - this.vec3d2.z * (double)f7);
        }
    }

    private void priv_mmb(
        VertexConsumer var1,
        Matrix4f var2,
        GhostsRenderer.Mode_sm var3,
        Vec3d var4,
        float var5,
        float var6,
        float var7,
        int var8,
        int var9,
        float var10,
        float var11
    ) {
        float f = 0.5F - 0.5F * MathHelper.cos((double)this.floatValue);
        float f1 = (float)var4.x;
        float f2 = (float)var4.y + MathHelper.lerp(f, Math.min(var5 * 0.1F, 0.18F), var5 * 0.95F);
        float f3 = (float)var4.z;
        int i = MathHelper.ceil((float) (Math.PI * 2) * var6 / (var7 * 0.34F) / 3.0F) * 3;
        float f4 = (float) (Math.PI * 2) * var6 / (float)i;

        for (int j = 0; j < i; j++) {
            float f5 = (float)j * (float) (Math.PI * 2) / (float)i;
            float f6 = MathHelper.cos((double)f5);
            float f7 = MathHelper.sin((double)f5);
            float f8 = f1 + f6 * var6;
            float f9 = f3 + f7 * var6;
            int k = GlowSprites.mix(var9, var8, 0.5F + 0.5F * f6);
            this.priv_bbmb(var1, var2, var3, j, f8, f2, f9, priv_aamb(f8, f2, f9, -f7 * f4, 0.0F, f6 * f4), var7, k, var10, var11);
        }
    }

    private static float priv_aamb(float var0, float var1, float var2, float var3, float var4, float var5) {
        float f = var3 * var3 + var4 * var4 + var5 * var5;
        float f1 = Math.max(1.0E-6F, var0 * var0 + var1 * var1 + var2 * var2);
        float f2 = var3 * var0 + var4 * var1 + var5 * var2;
        float f3 = MathHelper.sqrt(Math.max(0.0F, f - f2 * f2 / f1));
        return Math.max(f3, MathHelper.sqrt(f) * 0.4F);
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
