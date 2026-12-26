package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public class RectPipeline extends BatchedPipeline {
    private static final Identifier IDENTIFIER = Identifier.of("client", "pipeline/rect");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "core/rect");
    private static final Identifier IDENTIFIER_3 = Identifier.of("client", "core/rect");
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(IDENTIFIER)
            .withVertexShader(IDENTIFIER_2)
            .withFragmentShader(IDENTIFIER_3)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("RectData", UniformType.UNIFORM_BUFFER)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final int INT_VALUE = 64;
    private static final int INT_VALUE_2 = 224;
    private static final int INT_VALUE_3 = 96;
    private final int[] intValues = new int[9];

    public void drawRect(float var1, float var2, float var3, float var4, int[] var5, float[] var6, float var7) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.getFramebuffer() != null) {
            this.priv_bbsh(var5);
            this.priv_bsi(var1, var2, var3, var4, var1, var2, var3, var4, var7, var6[0], var6[1], var6[2], var6[3], 0.0F, 0.0F, 1.0F, 0);
            this.endItem();
        }
    }

    public void drawRect(float var1, float var2, float var3, float var4, int var5, float var6) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.getFramebuffer() != null) {
            for (int i = 0; i < 9; i++) {
                this.intValues[i] = var5;
            }

            this.priv_bsi(var1, var2, var3, var4, var1, var2, var3, var4, 0.0F, var6, var6, var6, var6, 0.0F, 0.0F, 1.0F, 0);
            this.endItem();
        }
    }

    public void drawRect(float var1, float var2, float var3, float var4, int[] var5, float[] var6) {
        this.drawRect(var1, var2, var3, var4, var5, var6, 0.0F);
    }

    @Override
    public int batchLayer() {
        return 0;
    }

    public void drawGlow(float var1, float var2, float var3, float var4, int var5, float var6, float var7, float var8, float var9) {
        if (!(var3 <= 0.0F) && !(var4 <= 0.0F) && !(var7 <= 0.0F) && !(var8 <= 0.0F)) {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            if (minecraftclient.getFramebuffer() != null) {
                for (int i = 0; i < 9; i++) {
                    this.intValues[i] = var5;
                }

                float f = Math.max(0.5F, var7);
                this.priv_bsi(
                    var1 - f, var2 - f, var3 + f * 2.0F, var4 + f * 2.0F, var1, var2, var3, var4, 0.0F, var6, var6, var6, var6, var7, var8, var9, var5
                );
                this.endItem();
            }
        }
    }

    public void drawGlow(float var1, float var2, float var3, float var4, int var5, float[] var6, float var7, float var8, float var9) {
        if (!(var3 <= 0.0F) && !(var4 <= 0.0F) && !(var7 <= 0.0F) && !(var8 <= 0.0F)) {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            if (minecraftclient.getFramebuffer() != null) {
                for (int i = 0; i < 9; i++) {
                    this.intValues[i] = var5;
                }

                float f = Math.max(0.5F, var7);
                this.priv_bsi(
                    var1 - f,
                    var2 - f,
                    var3 + f * 2.0F,
                    var4 + f * 2.0F,
                    var1,
                    var2,
                    var3,
                    var4,
                    0.0F,
                    var6[0],
                    var6[1],
                    var6[2],
                    var6[3],
                    var7,
                    var8,
                    var9,
                    var5
                );
                this.endItem();
            }
        }
    }

    public void drawGlow(float var1, float var2, float var3, float var4, int var5, float[] var6, float var7, float var8) {
        this.drawGlow(var1, var2, var3, var4, var5, var6, var7, var8, 1.0F);
    }

    public RectPipeline() {
        super("rect", RENDER_PIPELINE, "RectData", 64, 224, 96);
    }

    private void priv_bbsh(int[] var1) {
        if (var1.length == 1) {
            for (int i = 0; i < 9; i++) {
                this.intValues[i] = var1[0];
            }
        } else if (var1.length == 4) {
            this.intValues[0] = var1[0];
            this.intValues[1] = this.priv_asi(var1[0], var1[1]);
            this.intValues[2] = var1[1];
            this.intValues[3] = this.priv_asi(var1[0], var1[3]);
            this.intValues[4] = this.priv_asi(var1[0], var1[1], var1[2], var1[3]);
            this.intValues[5] = this.priv_asi(var1[1], var1[2]);
            this.intValues[6] = var1[3];
            this.intValues[7] = this.priv_asi(var1[3], var1[2]);
            this.intValues[8] = var1[2];
        } else if (var1.length >= 9) {
            System.arraycopy(var1, 0, this.intValues, 0, 9);
        } else {
            for (int j = 0; j < 9; j++) {
                this.intValues[j] = var1[j % var1.length];
            }
        }
    }

    private int priv_asi(int... var1) {
        int i = 0;
        int j = 0;
        int k = 0;
        int l = 0;

        for (int i1 : var1) {
            l += i1 >> 24 & 0xFF;
            i += i1 >> 16 & 0xFF;
            j += i1 >> 8 & 0xFF;
            k += i1 & 0xFF;
        }

        int j1 = var1.length;
        return l / j1 << 24 | i / j1 << 16 | j / j1 << 8 | k / j1;
    }

    private void priv_bsi(
        float var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        float var11,
        float var12,
        float var13,
        float var14,
        float var15,
        float var16,
        int var17
    ) {
        ByteBuffer bytebuffer = this.beginItem();
        bytebuffer.putFloat(var1);
        bytebuffer.putFloat(var2);
        bytebuffer.putFloat(var3);
        bytebuffer.putFloat(var4);
        bytebuffer.putFloat(var10);
        bytebuffer.putFloat(var11);
        bytebuffer.putFloat(var12);
        bytebuffer.putFloat(var13);

        for (int i = 0; i < 9; i++) {
            int j = this.intValues[i];
            float f = (float)(j >> 24 & 0xFF) / 255.0F;
            float f1 = (float)(j >> 16 & 0xFF) / 255.0F;
            float f2 = (float)(j >> 8 & 0xFF) / 255.0F;
            float f3 = (float)(j & 0xFF) / 255.0F;
            bytebuffer.putFloat(f1);
            bytebuffer.putFloat(f2);
            bytebuffer.putFloat(f3);
            bytebuffer.putFloat(f);
        }

        bytebuffer.putFloat(var5);
        bytebuffer.putFloat(var6);
        bytebuffer.putFloat(var7);
        bytebuffer.putFloat(var8);
        bytebuffer.putFloat(var14);
        bytebuffer.putFloat(var15);
        bytebuffer.putFloat(Math.max(0.05F, var16));
        bytebuffer.putFloat(var9);
        bytebuffer.putFloat((float)(var17 >> 16 & 0xFF) / 255.0F);
        bytebuffer.putFloat((float)(var17 >> 8 & 0xFF) / 255.0F);
        bytebuffer.putFloat((float)(var17 & 0xFF) / 255.0F);
        bytebuffer.putFloat((float)(var17 >> 24 & 0xFF) / 255.0F);
    }
}
