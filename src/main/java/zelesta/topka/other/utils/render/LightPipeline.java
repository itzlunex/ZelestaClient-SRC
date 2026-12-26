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
    public static final RenderLayer FILL = createRenderLayer("light_fill", BlendFunction.TRANSLUCENT, DepthTestFunction.LEQUAL_DEPTH_TEST);
    public static final RenderLayer GLOW = createRenderLayer("light_glow", ADDITIVE, DepthTestFunction.LEQUAL_DEPTH_TEST);
    public static final RenderLayer FILL_XRAY = createRenderLayer("light_fill_xray", BlendFunction.TRANSLUCENT, DepthTestFunction.NO_DEPTH_TEST);
    public static final RenderLayer GLOW_XRAY = createRenderLayer("light_glow_xray", ADDITIVE, DepthTestFunction.NO_DEPTH_TEST);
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

    public void begin(int count) {
        this.count = 0;
        if (this.x.length < count) {
            this.x = new float[count];
            this.y = new float[count];
            this.z = new float[count];
            this.width = new float[count];
            this.alpha = new float[count];
            this.floatValues = new float[count];
            this.floatValues2 = new float[count];
            this.floatValues3 = new float[count];
        }
    }

    public void add(float deltaX, float deltaY, float deltaZ, float var4, float var5) {
        this.x[this.count] = deltaX;
        this.y[this.count] = deltaY;
        this.z[this.count] = deltaZ;
        this.width[this.count] = var4;
        this.alpha[this.count++] = var5;
    }

    public void draw(VertexConsumer buffer, Matrix4f positionMatrix, float[] coreOffsets, float[] coreAlpha, float var5, int color, float var7) {
        if (this.count >= 2) {
            this.computeNormals();

            for (int i = 0; i < this.count - 1; i++) {
                if (!(this.alpha[i] <= 0.004F) || !(this.alpha[i + 1] <= 0.004F)) {
                    for (int j = 0; j < coreOffsets.length - 1; j++) {
                        this.putVertex(buffer, positionMatrix, i, coreOffsets[j] * var5, color, coreAlpha[j] * var7);
                        this.putVertex(buffer, positionMatrix, i, coreOffsets[j + 1] * var5, color, coreAlpha[j + 1] * var7);
                        this.putVertex(buffer, positionMatrix, i + 1, coreOffsets[j + 1] * var5, color, coreAlpha[j + 1] * var7);
                        this.putVertex(buffer, positionMatrix, i + 1, coreOffsets[j] * var5, color, coreAlpha[j] * var7);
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

    public void drawLight(Immediate consumers, Matrix4f positionMatrix, int currentColor, float var4, boolean throughWalls) {
        this.draw(consumers.getBuffer(throughWalls ? GLOW_XRAY : GLOW), positionMatrix, GLOW_OFFSETS, GLOW_ALPHA, 5.5F, currentColor, 0.42F * var4);
        this.draw(consumers.getBuffer(throughWalls ? FILL_XRAY : FILL), positionMatrix, CORE_OFFSETS, CORE_ALPHA, 1.0F, ColorUtil.overCol(currentColor, -1, 0.35F), var4);
    }

    private void computeNormals() {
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
            float length = MathHelper.sqrt(f6 * f6 + f7 * f7 + f8 * f8);
            if (length < 1.0E-5F) {
                f6 = f;
                f7 = f1;
                f8 = f2;
            } else {
                f6 /= length;
                f7 /= length;
                f8 /= length;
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

    private static RenderLayer createRenderLayer(String text, BlendFunction translucent, DepthTestFunction noDepthTest) {
        RenderPipeline renderPipeline = RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
                .withLocation(Identifier.of("client", "pipeline/" + text))
                .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                .withCull(false)
                .withDepthTestFunction(noDepthTest)
                .withDepthWrite(false)
                .withBlend(translucent)
                .build()
        );
        return RenderLayer.of(text, RenderSetup.builder(renderPipeline).expectedBufferSize(262144).build());
    }

    private void putVertex(VertexConsumer buffer, Matrix4f positionMatrix, int var3, float var4, int currentColor, float var6) {
        float f = var4 * this.width[var3];
        buffer.vertex(
                positionMatrix, this.x[var3] + this.floatValues[var3] * f, this.y[var3] + this.floatValues2[var3] * f, this.z[var3] + this.floatValues3[var3] * f
            )
            .color(ColorUtil.replAlpha(currentColor, toByte(this.alpha[var3] * var6)));
    }
}
