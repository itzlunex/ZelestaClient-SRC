package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public final class LightPipeline {
    public static final BlendFunction ADDITIVE = new BlendFunction(SourceFactor.SRC_ALPHA, DestFactor.ONE, SourceFactor.ZERO, DestFactor.ONE);
    public static final RenderLayer FILL = priv_mix("light_fill", BlendFunction.TRANSLUCENT, DepthTestFunction.LEQUAL_DEPTH_TEST);
    public static final RenderLayer GLOW = priv_mix("light_glow", ADDITIVE, DepthTestFunction.LEQUAL_DEPTH_TEST);
    public static final RenderLayer FILL_XRAY = priv_mix("light_fill_xray", BlendFunction.TRANSLUCENT, DepthTestFunction.NO_DEPTH_TEST);
    public static final RenderLayer GLOW_XRAY = priv_mix("light_glow_xray", ADDITIVE, DepthTestFunction.NO_DEPTH_TEST);
    public static final float[] GLOW_OFFSETS = new float[]{-1.0F, -0.62F, -0.3F, 0.0F, 0.3F, 0.62F, 1.0F};
    public static final float[] GLOW_ALPHA = new float[]{0.0F, 0.12F, 0.48F, 1.0F, 0.48F, 0.12F, 0.0F};
    public static final float[] CORE_OFFSETS = new float[]{-1.0F, -0.55F, 0.55F, 1.0F};
    public static final float[] CORE_ALPHA = new float[]{0.0F, 1.0F, 1.0F, 0.0F};
    private static final float FLOAT_VALUE = 5.5F;
    private static final float FLOAT_VALUE_2 = 0.42F;
    private static final float FLOAT_VALUE_3 = 0.35F;
    public int count;
    public float[] x = new float[0];
    public float[] y = new float[0];
    public float[] z = new float[0];
    public float[] width = new float[0];
    public float[] alpha = new float[0];
    private float[] floatValues = new float[0];
    private float[] floatValues2 = new float[0];
    private float[] floatValues3 = new float[0];

    public void begin(int var1) {
        this.count = 0;
        if (this.x.length < var1) {
            this.x = new float[var1];
            this.y = new float[var1];
            this.z = new float[var1];
            this.width = new float[var1];
            this.alpha = new float[var1];
            this.floatValues = new float[var1];
            this.floatValues2 = new float[var1];
            this.floatValues3 = new float[var1];
        }
    }

    public void add(float var1, float var2, float var3, float var4, float var5) {
        this.x[this.count] = var1;
        this.y[this.count] = var2;
        this.z[this.count] = var3;
        this.width[this.count] = var4;
        this.alpha[this.count++] = var5;
    }

    public void draw(VertexConsumer var1, Matrix4f var2, float[] var3, float[] var4, float var5, int var6, float var7) {
        if (this.count >= 2) {
            this.priv_lix();

            for (int i = 0; i < this.count - 1; i++) {
                if (!(this.alpha[i] <= 0.004F) || !(this.alpha[i + 1] <= 0.004F)) {
                    for (int j = 0; j < var3.length - 1; j++) {
                        this.priv_wix(var1, var2, i, var3[j] * var5, var6, var4[j] * var7);
                        this.priv_wix(var1, var2, i, var3[j + 1] * var5, var6, var4[j + 1] * var7);
                        this.priv_wix(var1, var2, i + 1, var3[j + 1] * var5, var6, var4[j + 1] * var7);
                        this.priv_wix(var1, var2, i + 1, var3[j] * var5, var6, var4[j] * var7);
                    }
                }
            }
        }
    }

    public static float smoothstep(float var0) {
        var0 = MathHelper.clamp(var0, 0.0F, 1.0F);
        return var0 * var0 * (3.0F - 2.0F * var0);
    }

    public static int toByte(float var0) {
        return Math.round(MathHelper.clamp(var0, 0.0F, 1.0F) * 255.0F);
    }

    public void drawLight(Immediate var1, Matrix4f var2, int var3, float var4, boolean var5) {
        this.draw(var1.getBuffer(var5 ? GLOW_XRAY : GLOW), var2, GLOW_OFFSETS, GLOW_ALPHA, 5.5F, var3, 0.42F * var4);
        this.draw(var1.getBuffer(var5 ? FILL_XRAY : FILL), var2, CORE_OFFSETS, CORE_ALPHA, 1.0F, ColorUtil.overCol(var3, -1, 0.35F), var4);
    }

    private void priv_lix() {
        float f = 0.0F;
        float f1 = 1.0F;
        float f2 = 0.0F;

        for (int i = 0; i < this.count; i++) {
            int j = Math.max(0, i - 1);
            int k = Math.min(this.count - 1, i + 1);
            float f3 = this.x[k] - this.x[j];
            float f4 = this.y[k] - this.y[j];
            float f5 = this.z[k] - this.z[j];
            float f6 = f4 * this.z[i] - f5 * this.y[i];
            float f7 = f5 * this.x[i] - f3 * this.z[i];
            float f8 = f3 * this.y[i] - f4 * this.x[i];
            float f9 = MathHelper.sqrt(f6 * f6 + f7 * f7 + f8 * f8);
            if (f9 < 1.0E-5F) {
                f6 = f;
                f7 = f1;
                f8 = f2;
            } else {
                f6 /= f9;
                f7 /= f9;
                f8 /= f9;
                if (f6 * f + f7 * f1 + f8 * f2 < 0.0F && i > 0) {
                    f6 = -f6;
                    f7 = -f7;
                    f8 = -f8;
                }
            }

            f = f6;
            this.floatValues[i] = f6;
            f1 = f7;
            this.floatValues2[i] = f7;
            f2 = f8;
            this.floatValues3[i] = f8;
        }
    }

    private static RenderLayer priv_mix(String var0, BlendFunction var1, DepthTestFunction var2) {
        RenderPipeline renderpipeline = RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
                .withLocation(Identifier.of("client", "pipeline/" + var0))
                .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                .withCull(false)
                .withDepthTestFunction(var2)
                .withDepthWrite(false)
                .withBlend(var1)
                .build()
        );
        return RenderLayer.of(var0, RenderSetup.builder(renderpipeline).expectedBufferSize(262144).build());
    }

    private void priv_wix(VertexConsumer var1, Matrix4f var2, int var3, float var4, int var5, float var6) {
        float f = var4 * this.width[var3];
        var1.vertex(
                var2, this.x[var3] + this.floatValues[var3] * f, this.y[var3] + this.floatValues2[var3] * f, this.z[var3] + this.floatValues3[var3] * f
            )
            .color(ColorUtil.replAlpha(var5, toByte(this.alpha[var3] * var6)));
    }
}
