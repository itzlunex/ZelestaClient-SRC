package zelesta.topka.features.module.impl.render.targetesp;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.Random;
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
import org.joml.Vector3f;
import zelesta.topka.features.module.impl.render.TargetEsp;
import zelesta.topka.other.utils.render.ColorUtil;

@Environment(EnvType.CLIENT)
public final class GlowTargetRenderer {
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/visuals/targetesps/glow.png");
    private static final int INT_VALUE = 40;
    private static final int INT_VALUE_2 = 6;
    private static final float FLOAT_VALUE = (float) (Math.PI * 2);
    private static final Vector3f VECTOR3F = new Vector3f(0.35F, 1.0F, 0.25F).normalize();
    private static final RenderPipeline RENDER_PIPELINE = priv_mma("crystal_esp", DepthTestFunction.LEQUAL_DEPTH_TEST);
    private static final RenderPipeline RENDER_PIPELINE_2 = priv_mma("crystal_esp_through", DepthTestFunction.NO_DEPTH_TEST);
    private static final RenderLayer RENDER_LAYER = RenderLayer.of(
        "crystal_esp", RenderSetup.builder(RENDER_PIPELINE).translucent().expectedBufferSize(65536).build()
    );
    private static final RenderLayer RENDER_LAYER_2 = RenderLayer.of(
        "crystal_esp_through", RenderSetup.builder(RENDER_PIPELINE_2).translucent().expectedBufferSize(65536).build()
    );
    private final float[] floatValues = new float[40];
    private final float[] floatValues2 = new float[40];
    private final float[] floatValues3 = new float[40];
    private final float[] floatValues4 = new float[40];
    private final float[] floatValues5 = new float[40];
    private final float[] floatValues6 = new float[40];
    private final float[] floatValues7 = new float[40];
    private final float[] floatValues8 = new float[40];
    private final float[] floatValues9 = new float[120];
    private final Vector3f vector3f = new Vector3f();
    private final Vector3f vector3f2 = new Vector3f();
    private final Vector3f vector3f3 = new Vector3f();
    private final Vector3f vector3f4 = new Vector3f();
    private final Vector3f vector3f5 = new Vector3f();
    private final Vector3f[] vector3fs = new Vector3f[6];
    private final Vector3f vector3f6 = new Vector3f();
    private final Vector3f vector3f7 = new Vector3f();
    private final Vector3f vector3f8 = new Vector3f();
    private LivingEntity livingEntity;
    private int intValue;
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private long longValue;

    public GlowTargetRenderer() {
        for (int i = 0; i < 6; i++) {
            this.vector3fs[i] = new Vector3f();
        }

        for (int j = 0; j < 40; j++) {
            Random random = new Random((long)j * 7919L + 31L);
            this.floatValues[j] = random.nextFloat() * (float) (Math.PI * 2);
            this.floatValues2[j] = 0.05F + random.nextFloat() * 0.9F;
            this.floatValues3[j] = random.nextFloat();
            this.floatValues4[j] = (random.nextFloat() - 0.5F) * 1.4F;
            this.floatValues5[j] = (random.nextFloat() - 0.5F) * 1.2F;
            this.floatValues6[j] = (random.nextBoolean() ? 1.0F : -1.0F) * (0.6F + random.nextFloat() * 1.4F);
            this.floatValues7[j] = 0.75F + random.nextFloat() * 0.5F;
            this.floatValues8[j] = random.nextFloat() * (float) (Math.PI * 2);
        }
    }

    public void clear() {
        this.livingEntity = null;
        this.intValue = 0;
        this.floatValue = 0.0F;
        this.longValue = 0L;
    }

    public void render(
        MatrixStack var1,
        Immediate var2,
        LivingEntity var3,
        int var4,
        float var5,
        float var6,
        float var7,
        boolean var8,
        int var9,
        int var10,
        float var11,
        float var12
    ) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.player != null && var3 != null && !(var11 <= 0.001F)) {
            long i = Util.getMeasuringTimeMs();
            float f = this.longValue == 0L ? 0.016F : MathHelper.clamp((float)(i - this.longValue) / 1000.0F, 0.001F, 0.05F);
            this.longValue = i;
            if (var3 != this.livingEntity) {
                this.livingEntity = var3;
                this.intValue = var3.hurtTime;
                this.floatValue = 0.0F;
            }

            if (var3.hurtTime > this.intValue) {
                this.floatValue = 1.0F;
            }

            this.intValue = var3.hurtTime;
            this.floatValue = this.floatValue * (float)Math.exp((double)(-f * 3.2F));
            this.floatValue2 = (this.floatValue2 + f * var6 * (0.55F + this.floatValue * 2.5F)) % 628.31854F;
            this.floatValue3 = (this.floatValue3 + f * var6) % 3600.0F;
            Camera camera = minecraftclient.gameRenderer.getCamera();
            Vec3d vec3d = camera.getCameraPos();
            Vec3d vec3d1 = var3.getLerpedPos(var12);
            float f1 = Math.max(0.4F, var3.getHeight());
            float f2 = var3.getWidth() * 0.5F + 0.25F * var7;
            float f3 = (float)(vec3d1.x - vec3d.x);
            float f4 = (float)(vec3d1.y - vec3d.y);
            float f5 = (float)(vec3d1.z - vec3d.z);
            int j = MathHelper.clamp(var4, 1, 40);
            float f6 = 0.2F * var5 * MathHelper.clamp((float)Math.sqrt((double)(f1 / 1.8F)), 0.6F, 1.6F);
            Matrix4f matrix4f = var1.peek().getPositionMatrix();
            VertexConsumer vertexconsumer = var2.getBuffer(var8 ? RENDER_LAYER_2 : RENDER_LAYER);

            for (int k = 0; k < j; k++) {
                float f7 = this.floatValue2 + this.floatValues[k];
                float f8 = f2 * (1.0F + this.floatValues3[k] * 0.55F * var7) * (1.0F + this.floatValue * 0.7F * var7);
                float f9 = f1 * this.floatValues2[k] + MathHelper.sin((double)(this.floatValue3 * 1.6F + this.floatValues8[k])) * 0.06F;
                float f10 = MathHelper.cos((double)f7);
                float f11 = MathHelper.sin((double)f7);
                float f12 = f3 + f10 * f8;
                float f13 = f5 + f11 * f8;
                float f14 = f4 + f9;
                this.floatValues9[k * 3] = f12;
                this.floatValues9[k * 3 + 1] = f14;
                this.floatValues9[k * 3 + 2] = f13;
                this.vector3f.set(f10 - f11 * this.floatValues5[k], this.floatValues4[k], f11 + f10 * this.floatValues5[k]).normalize();
                this.vector3f2.set(this.vector3f.y, -this.vector3f.x, 0.0F);
                if (this.vector3f2.lengthSquared() < 1.0E-4F) {
                    this.vector3f2.set(1.0F, 0.0F, 0.0F);
                }

                this.vector3f2.normalize();
                this.vector3f.cross(this.vector3f2, this.vector3f3).normalize();
                float f15 = this.floatValue3 * this.floatValues6[k] * 1.8F + this.floatValues[k];
                float f16 = MathHelper.cos((double)f15);
                float f17 = MathHelper.sin((double)f15);
                float f18 = f6 * (1.0F - this.floatValue * 0.25F);
                float f19 = this.floatValues7[k] * f18;
                float f20 = 0.34F * f18;
                this.vector3f4.set(this.vector3f).mul(f19).add(f12, f14, f13);
                this.vector3f5.set(this.vector3f).mul(-f19 * 0.55F).add(f12, f14, f13);

                for (int l = 0; l < 6; l++) {
                    float f21 = (float)l * (float) (Math.PI * 2) / 6.0F;
                    float f22 = MathHelper.cos((double)f21) * f16 - MathHelper.sin((double)f21) * f17;
                    float f23 = MathHelper.sin((double)f21) * f16 + MathHelper.cos((double)f21) * f17;
                    this.vector3fs[l]
                        .set(this.vector3f2)
                        .mul(f22 * f20)
                        .add(this.vector3f3.x * f23 * f20, this.vector3f3.y * f23 * f20, this.vector3f3.z * f23 * f20)
                        .add(f12, f14, f13);
                }

                float f35 = (float)k / (float)j;
                int i2 = ColorUtil.interpolateColor(var9, var10, f35 * 0.4F);
                int j2 = ColorUtil.interpolateColor(var9, var10, 0.5F + f35 * 0.3F);
                int k2 = ColorUtil.interpolateColor(var9, var10, 0.85F);
                float f24 = var11 * 0.88F;

                for (int i1 = 0; i1 < 6; i1++) {
                    Vector3f vector3fx = this.vector3fs[i1];
                    Vector3f vector3f1 = this.vector3fs[(i1 + 1) % 6];
                    this.priv_nma(vertexconsumer, matrix4f, this.vector3f4, vector3fx, vector3f1, i2, j2, f24);
                    this.priv_nma(vertexconsumer, matrix4f, this.vector3f5, vector3f1, vector3fx, k2, j2, f24);
                }
            }

            float f25 = (float)Math.cos(Math.toRadians((double)camera.getYaw()));
            float f26 = (float)Math.sin(Math.toRadians((double)camera.getYaw()));
            float f27 = (float)Math.toRadians((double)camera.getPitch());
            float f28 = -f26 * (float)Math.sin((double)f27);
            float f29 = (float)Math.cos((double)f27);
            float f30 = f25 * (float)Math.sin((double)f27);
            VertexConsumer vertexconsumer1 = var2.getBuffer(TargetEsp.ROMB_ESP.apply(IDENTIFIER));

            for (int j1 = 0; j1 < j; j1++) {
                float f31 = this.floatValues9[j1 * 3];
                float f32 = this.floatValues9[j1 * 3 + 1];
                float f33 = this.floatValues9[j1 * 3 + 2];
                float f34 = 0.75F + 0.25F * MathHelper.sin((double)(this.floatValue3 * 4.0F + this.floatValues8[j1] * 3.0F));
                int k1 = ColorUtil.replAlpha(ColorUtil.interpolateColor(var9, var10, (float)j1 / (float)j), var11 * 0.32F * f34);
                int l1 = ColorUtil.replAlpha(ColorUtil.interpolateColor(-1, var9, 0.35F), var11 * 0.5F * f34);
                priv_aama(vertexconsumer1, matrix4f, f31, f32, f33, f6 * 1.7F, f25, f26, f28, f29, f30, k1);
                priv_aama(vertexconsumer1, matrix4f, f31, f32, f33, f6 * 0.45F, f25, f26, f28, f29, f30, l1);
            }
        }
    }

    private void priv_nma(VertexConsumer var1, Matrix4f var2, Vector3f var3, Vector3f var4, Vector3f var5, int var6, int var7, float var8) {
        var4.sub(var3, this.vector3f6);
        var5.sub(var3, this.vector3f7);
        this.vector3f6.cross(this.vector3f7, this.vector3f8);
        if (!(this.vector3f8.lengthSquared() < 1.0E-10F)) {
            this.vector3f8.normalize();
            float f = -(var3.x + var4.x + var5.x) / 3.0F;
            float f1 = -(var3.y + var4.y + var5.y) / 3.0F;
            float f2 = -(var3.z + var4.z + var5.z) / 3.0F;
            float f3 = (float)Math.sqrt((double)(f * f + f1 * f1 + f2 * f2));
            float f4 = f3 > 1.0E-4F ? Math.abs(this.vector3f8.x * f + this.vector3f8.y * f1 + this.vector3f8.z * f2) / f3 : 1.0F;
            float f5 = 0.5F + 0.5F * Math.abs(this.vector3f8.dot(VECTOR3F));
            float f6 = (1.0F - f4) * (1.0F - f4) * 0.75F;
            float f7 = (float)Math.pow((double)Math.abs(this.vector3f8.dot(VECTOR3F)), 12.0) * 0.6F;
            int i = priv_yma(var6, f5, f6 + f7, var8);
            int j = priv_yma(var7, f5 * 0.9F, f6, var8 * 0.92F);
            var1.vertex(var2, var3.x, var3.y, var3.z).color(i);
            var1.vertex(var2, var4.x, var4.y, var4.z).color(j);
            var1.vertex(var2, var5.x, var5.y, var5.z).color(j);
        }
    }

    private static RenderPipeline priv_mma(String var0, DepthTestFunction var1) {
        return RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
                .withLocation(Identifier.of("client", var0))
                .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.TRIANGLES)
                .withCull(false)
                .withDepthTestFunction(var1)
                .withDepthWrite(false)
                .withBlend(BlendFunction.TRANSLUCENT)
                .build()
        );
    }

    private static void priv_aama(
        VertexConsumer var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, int var11
    ) {
        var0.vertex(var1, var2 - var6 * var5 - var8 * var5, var3 - var9 * var5, var4 - var7 * var5 - var10 * var5)
            .texture(0.0F, 0.0F)
            .color(var11);
        var0.vertex(var1, var2 - var6 * var5 + var8 * var5, var3 + var9 * var5, var4 - var7 * var5 + var10 * var5)
            .texture(0.0F, 1.0F)
            .color(var11);
        var0.vertex(var1, var2 + var6 * var5 + var8 * var5, var3 + var9 * var5, var4 + var7 * var5 + var10 * var5)
            .texture(1.0F, 1.0F)
            .color(var11);
        var0.vertex(var1, var2 + var6 * var5 - var8 * var5, var3 - var9 * var5, var4 + var7 * var5 - var10 * var5)
            .texture(1.0F, 0.0F)
            .color(var11);
    }

    private static int priv_yma(int var0, float var1, float var2, float var3) {
        float f = (float)(var0 >> 16 & 0xFF) / 255.0F * var1 + var2;
        float f1 = (float)(var0 >> 8 & 0xFF) / 255.0F * var1 + var2;
        float f2 = (float)(var0 & 0xFF) / 255.0F * var1 + var2;
        int i = (int)(MathHelper.clamp(f, 0.0F, 1.0F) * 255.0F);
        int j = (int)(MathHelper.clamp(f1, 0.0F, 1.0F) * 255.0F);
        int k = (int)(MathHelper.clamp(f2, 0.0F, 1.0F) * 255.0F);
        int l = (int)(MathHelper.clamp(var3, 0.0F, 1.0F) * 255.0F);
        return l << 24 | i << 16 | j << 8 | k;
    }
}
