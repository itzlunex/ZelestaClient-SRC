package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class GlowSprites {
    public static final Identifier TEXTURE = Identifier.of("client", "textures/visuals/glow_soft.png");
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/glow_strip"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/glow_strip_through"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    public static final RenderLayer DEPTH_LAYER = RenderLayer.of(
        "client_glow_strip", RenderSetup.builder(RENDER_PIPELINE).texture("Sampler0", TEXTURE).expectedBufferSize(131072).build()
    );
    public static final RenderLayer THROUGH_LAYER = RenderLayer.of(
        "client_glow_strip_through", RenderSetup.builder(RENDER_PIPELINE_2).texture("Sampler0", TEXTURE).expectedBufferSize(131072).build()
    );
    public static final float CORE_WHITEN = 0.45F;
    private static final float FLOAT_VALUE = 204.0F;
    private static final int INT_VALUE = 256;
    private static final int INT_VALUE_2 = 420;
    private static final float FLOAT_VALUE_2 = 0.25F;
    private static final float FLOAT_VALUE_3 = 0.025F;
    private static final float FLOAT_VALUE_4 = 0.22F;
    private static final float FLOAT_VALUE_5 = 0.5F;
    private final float[] floatValues = new float[256];
    private final float[] floatValues2 = new float[256];
    private final float[] floatValues3 = new float[256];
    private final float[] floatValues4 = new float[256];
    private final int[] intValues = new int[256];
    private final float[] floatValues5 = new float[256];
    private final float[] floatValues6 = new float[256];
    private final float[] floatValues7 = new float[256];
    private final Vector3f vector3f = new Vector3f();
    private final Vector3f vector3f2 = new Vector3f();
    private int size;
    private boolean flag;
    private boolean flag2;

    public int size() {
        return this.size;
    }

    public GlowSprites clear() {
        this.size = 0;
        this.flag = false;
        return this;
    }

    public void add(float var1, float var2, float var3, float var4, int var5) {
        if (this.size < 256) {
            this.floatValues[this.size] = var1;
            this.floatValues2[this.size] = var2;
            this.floatValues3[this.size] = var3;
            this.floatValues4[this.size] = var4;
            this.intValues[this.size] = var5;
            this.size++;
            this.flag = false;
        }
    }

    public static RenderLayer layer(boolean glowThroughWalls) {
        return glowThroughWalls ? THROUGH_LAYER : DEPTH_LAYER;
    }

    public static int mix(int primaryColor, int primaryColor2, float var2) {
        float clamped = MathHelper.clamp(var2, 0.0F, 1.0F);
        int i = MathHelper.lerp(clamped, primaryColor >>> 24, primaryColor2 >>> 24);
        int j = MathHelper.lerp(clamped, primaryColor >> 16 & 0xFF, primaryColor2 >> 16 & 0xFF);
        int k = MathHelper.lerp(clamped, primaryColor >> 8 & 0xFF, primaryColor2 >> 8 & 0xFF);
        int l = MathHelper.lerp(clamped, primaryColor & 0xFF, primaryColor2 & 0xFF);
        return i << 24 | j << 16 | k << 8 | l;
    }

    public void draw(VertexConsumer buffer, Matrix4f positionMatrix, boolean var3, float var4, float var5, float var6) {
        if (this.size >= 2) {
            if (!this.flag || this.flag2 != var3) {
                this.computeNormals(var3);
            }

            int i = var3 ? this.size : this.size - 1;

            for (int j = 0; j < i; j++) {
                int k = j + 1 == this.size ? 0 : j + 1;
                int l = scaleColor(this.intValues[j], var5, var6);
                int i1 = scaleColor(this.intValues[k], var5, var6);
                if ((l | i1) >>> 24 != 0) {
                    float f = this.floatValues4[j] * var4;
                    float f1 = this.floatValues4[k] * var4;
                    buffer.vertex(
                            positionMatrix,
                            this.floatValues[j] - this.floatValues5[j] * f,
                            this.floatValues2[j] - this.floatValues6[j] * f,
                            this.floatValues3[j] - this.floatValues7[j] * f
                        )
                        .texture(0.5F, 0.0F)
                        .color(l);
                    buffer.vertex(
                            positionMatrix,
                            this.floatValues[k] - this.floatValues5[k] * f1,
                            this.floatValues2[k] - this.floatValues6[k] * f1,
                            this.floatValues3[k] - this.floatValues7[k] * f1
                        )
                        .texture(0.5F, 0.0F)
                        .color(i1);
                    buffer.vertex(
                            positionMatrix,
                            this.floatValues[k] + this.floatValues5[k] * f1,
                            this.floatValues2[k] + this.floatValues6[k] * f1,
                            this.floatValues3[k] + this.floatValues7[k] * f1
                        )
                        .texture(0.5F, 1.0F)
                        .color(i1);
                    buffer.vertex(
                            positionMatrix,
                            this.floatValues[j] + this.floatValues5[j] * f,
                            this.floatValues2[j] + this.floatValues6[j] * f,
                            this.floatValues3[j] + this.floatValues7[j] * f
                        )
                        .texture(0.5F, 1.0F)
                        .color(l);
                }
            }
        }
    }

    public static int withAlpha(int color, float alpha) {
        return color & 16777215 | (int)(MathHelper.clamp(alpha, 0.0F, 1.0F) * 255.0F) << 24;
    }

    public void glow(VertexConsumer buffer, Matrix4f positionMatrix, boolean var3, float bloom, float var5) {
        if (bloom > 0.0F) {
            this.draw(buffer, positionMatrix, var3, 4.6F, 0.17F * bloom, 0.0F);
        }

        this.draw(buffer, positionMatrix, var3, 1.9F, 0.55F, 0.08F);
        if (var5 > 0.0F) {
            this.draw(buffer, positionMatrix, var3, 0.72F, var5, 0.45F);
        }
    }

    public static int vivid(int color) {
        int i = color >> 16 & 0xFF;
        int j = color >> 8 & 0xFF;
        int k = color & 0xFF;
        int l = Math.max(i, Math.max(j, k));
        if (l != 0 && !((float)l >= 204.0F)) {
            float clamped = MathHelper.clamp((float)(l - 8) / 32.0F, 0.0F, 1.0F);
            float f1 = 1.0F + (204.0F / (float)l - 1.0F) * clamped;
            return color & 0xFF000000 | (int)((float)i * f1) << 16 | (int)((float)j * f1) << 8 | (int)((float)k * f1);
        } else {
            return color;
        }
    }

    private static int scaleColor(int color, float var1, float var2) {
        color = vivid(color);
        float f = (float)(color >>> 24) / 255.0F * var1;
        int i = color >> 16 & 0xFF;
        int j = color >> 8 & 0xFF;
        int k = color & 0xFF;
        if (var2 > 0.0F) {
            i += (int)((float)(255 - i) * var2);
            j += (int)((float)(255 - j) * var2);
            k += (int)((float)(255 - k) * var2);
        }

        return (int)(MathHelper.clamp(f, 0.0F, 1.0F) * 255.0F) << 24 | i << 16 | j << 8 | k;
    }

    private static float catmullRom(float var0, float var1, float var2, float var3, float var4) {
        float f = var4 * var4;
        float f1 = f * var4;
        return 0.5F
            * (2.0F * var1 + (var2 - var0) * var4 + (2.0F * var0 - 5.0F * var1 + 4.0F * var2 - var3) * f + (3.0F * var1 - var0 - 3.0F * var2 + var3) * f1);
    }

    public void camera(Camera camera) {
        camera.getRotation().transform(1.0F, 0.0F, 0.0F, this.vector3f);
        camera.getRotation().transform(0.0F, 1.0F, 0.0F, this.vector3f2);
    }

    public void comet(VertexConsumer buffer, Matrix4f positionMatrix, Unnamed_Dcp trail, double x, double y, double z, float var10, int color, float bloom) {
        int trailSize = trail.size();
        float f = (float)(color >>> 24) / 255.0F;
        if (trailSize != 0 && !(f <= 0.004F)) {
            this.clear();

            for (int j = trailSize - 1; j >= 0 && this.size < 256; j--) {
                this.floatValues[this.size] = (float)(trail.x(j) - x);
                this.floatValues2[this.size] = (float)(trail.y(j) - y);
                this.floatValues3[this.size] = (float)(trail.z(j) - z);
                this.floatValues4[this.size] = this.size == 0 ? 0.0F : this.floatValues4[this.size - 1] + this.angleBetween(this.size - 1, this.size);
                this.size++;
            }

            float f8 = this.floatValues4[this.size - 1];
            float f1 = Math.max(var10 * 0.25F, 0.003F);
            int k = Math.min(420, (int)(f8 / f1));
            if (k > 0) {
                f1 = f8 / (float)k;
            }

            int l = scaleColor(color, 0.025F * bloom, 0.0F);
            int i1 = scaleColor(color, 0.22F, 0.1F);
            int j1 = scaleColor(color, 0.5F, 0.45F);
            int k1 = 0;

            for (int l1 = 0; l1 <= k; l1++) {
                float f2 = (float)l1 * f1;
                float f3 = this.floatValues[0];
                float f4 = this.floatValues2[0];
                float f5 = this.floatValues3[0];
                if (this.size > 1) {
                    while (k1 < this.size - 2 && this.floatValues4[k1 + 1] < f2) {
                        k1++;
                    }

                    float f6 = this.floatValues4[k1 + 1] - this.floatValues4[k1];
                    float clamped = f6 > 1.0E-6F ? MathHelper.clamp((f2 - this.floatValues4[k1]) / f6, 0.0F, 1.0F) : 0.0F;
                    int i2 = Math.max(0, k1 - 1);
                    int j2 = Math.min(this.size - 1, k1 + 2);
                    f3 = catmullRom(this.floatValues[i2], this.floatValues[k1], this.floatValues[k1 + 1], this.floatValues[j2], clamped);
                    f4 = catmullRom(this.floatValues2[i2], this.floatValues2[k1], this.floatValues2[k1 + 1], this.floatValues2[j2], clamped);
                    f5 = catmullRom(this.floatValues3[i2], this.floatValues3[k1], this.floatValues3[k1 + 1], this.floatValues3[j2], clamped);
                }

                float f9 = f8 > 1.0E-6F ? 1.0F - f2 / f8 : 1.0F;
                float f10 = var10 * (0.3F + 0.7F * (float)Math.pow((double)f9, 1.3));
                float f11 = f9 * (float)Math.sqrt((double)f9);
                if (!(f11 < 0.004F)) {
                    if (bloom > 0.0F) {
                        this.sprite(buffer, positionMatrix, f3, f4, f5, f10 * 2.2F, scaleAlpha(l, f11));
                    }

                    this.sprite(buffer, positionMatrix, f3, f4, f5, f10, scaleAlpha(i1, f11));
                    this.sprite(buffer, positionMatrix, f3, f4, f5, f10 * 0.45F, scaleAlpha(j1, f11));
                }
            }

            this.clear();
        }
    }

    private static int scaleAlpha(int var0, float var1) {
        return (int)((float)(var0 >>> 24) * var1) << 24 | var0 & 16777215;
    }

    public void sprite(VertexConsumer buffer, Matrix4f positionMatrix, float var3, float var4, float var5, float var6, int color) {
        if (color >>> 24 != 0) {
            color = vivid(color);
            float f = this.vector3f.x * var6;
            float f1 = this.vector3f.y * var6;
            float f2 = this.vector3f.z * var6;
            float f3 = this.vector3f2.x * var6;
            float f4 = this.vector3f2.y * var6;
            float f5 = this.vector3f2.z * var6;
            buffer.vertex(positionMatrix, var3 - f - f3, var4 - f1 - f4, var5 - f2 - f5).texture(0.0F, 1.0F).color(color);
            buffer.vertex(positionMatrix, var3 + f - f3, var4 + f1 - f4, var5 + f2 - f5).texture(1.0F, 1.0F).color(color);
            buffer.vertex(positionMatrix, var3 + f + f3, var4 + f1 + f4, var5 + f2 + f5).texture(1.0F, 0.0F).color(color);
            buffer.vertex(positionMatrix, var3 - f + f3, var4 - f1 + f4, var5 - f2 + f5).texture(0.0F, 0.0F).color(color);
        }
    }

    private float angleBetween(int var1, int size) {
        float f = this.floatValues[size] - this.floatValues[var1];
        float f1 = this.floatValues2[size] - this.floatValues2[var1];
        float f2 = this.floatValues3[size] - this.floatValues3[var1];
        return MathHelper.sqrt(f * f + f1 * f1 + f2 * f2);
    }

    private void computeNormals(boolean var1) {
        float f = 0.0F;
        float f1 = 1.0F;
        float f2 = 0.0F;

        for (int i = 0; i < this.size; i++) {
            int j = var1 ? (i == 0 ? this.size - 1 : i - 1) : Math.max(0, i - 1);
            int k = var1 ? (i + 1 == this.size ? 0 : i + 1) : Math.min(this.size - 1, i + 1);
            float f3 = this.floatValues[k] - this.floatValues[j];
            float f4 = this.floatValues2[k] - this.floatValues2[j];
            float f5 = this.floatValues3[k] - this.floatValues3[j];
            float f6 = this.floatValues[i];
            float f7 = this.floatValues2[i];
            float f8 = this.floatValues3[i];
            float f9 = f4 * f8 - f5 * f7;
            float f10 = f5 * f6 - f3 * f8;
            float f11 = f3 * f7 - f4 * f6;
            float length = MathHelper.sqrt(f9 * f9 + f10 * f10 + f11 * f11);
            if (length > 1.0E-7F) {
                f = f9 / length;
                f1 = f10 / length;
                f2 = f11 / length;
            }

            this.floatValues5[i] = f;
            this.floatValues6[i] = f1;
            this.floatValues7[i] = f2;
        }

        this.flag = true;
        this.flag2 = var1;
    }

    public void orb(VertexConsumer buffer, Matrix4f positionMatrix, float var3, float var4, float var5, float var6, int color, float halfBloom) {
        if (halfBloom > 0.0F) {
            this.sprite(buffer, positionMatrix, var3, var4, var5, var6 * 5.5F, scaleColor(color, 0.28F * halfBloom, 0.0F));
        }

        this.sprite(buffer, positionMatrix, var3, var4, var5, var6 * 2.2F, scaleColor(color, 0.85F, 0.15F));
        this.sprite(buffer, positionMatrix, var3, var4, var5, var6, scaleColor(color, 1.0F, 0.45F));
    }
}
