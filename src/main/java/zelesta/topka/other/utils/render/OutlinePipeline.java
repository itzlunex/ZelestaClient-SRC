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
public class OutlinePipeline extends BatchedPipeline {
    private static final Identifier IDENTIFIER = Identifier.of("client", "pipeline/outline");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "core/outline");
    private static final Identifier IDENTIFIER_3 = Identifier.of("client", "core/outline");
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(IDENTIFIER)
            .withVertexShader(IDENTIFIER_2)
            .withFragmentShader(IDENTIFIER_3)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("OutlineData", UniformType.UNIFORM_BUFFER)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final int INT_VALUE = 64;
    private static final int INT_VALUE_2 = 208;
    private static final int INT_VALUE_3 = 32;

    @Override
    public int batchLayer() {
        return 1;
    }

    public OutlinePipeline() {
        super("outline", RENDER_PIPELINE, "OutlineData", 64, 208, 32);
    }

    public void drawOutline(float var1, float var2, float var3, float var4, int[] var5, float[] var6, float[] var7, float var8) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.getFramebuffer() != null) {
            ByteBuffer bytebuffer = this.beginItem();
            bytebuffer.putFloat(var1);
            bytebuffer.putFloat(var2);
            bytebuffer.putFloat(var3);
            bytebuffer.putFloat(var4);
            bytebuffer.putFloat(var7[0]);
            bytebuffer.putFloat(var7[1]);
            bytebuffer.putFloat(var7[2]);
            bytebuffer.putFloat(var7[3]);

            for (int i = 0; i < 8; i++) {
                int j = i < var5.length ? var5[i] : var5[var5.length - 1];
                float f = (float)(j >> 24 & 0xFF) / 255.0F;
                float f1 = (float)(j >> 16 & 0xFF) / 255.0F;
                float f2 = (float)(j >> 8 & 0xFF) / 255.0F;
                float f3 = (float)(j & 0xFF) / 255.0F;
                bytebuffer.putFloat(f1);
                bytebuffer.putFloat(f2);
                bytebuffer.putFloat(f3);
                bytebuffer.putFloat(f);
            }

            for (int k = 0; k < 8; k++) {
                float f4 = k < var6.length ? var6[k] : var6[var6.length - 1];
                bytebuffer.putFloat(f4);
            }

            bytebuffer.putFloat(var8);
            bytebuffer.putFloat(0.0F);
            bytebuffer.putFloat(0.0F);
            bytebuffer.putFloat(0.0F);
            this.endItem();
        }
    }

    public void drawOutline(float var1, float var2, float var3, float var4, float var5, int var6, float var7, float var8) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.getFramebuffer() != null) {
            ByteBuffer bytebuffer = this.beginItem();
            bytebuffer.putFloat(var1);
            bytebuffer.putFloat(var2);
            bytebuffer.putFloat(var3);
            bytebuffer.putFloat(var4);
            bytebuffer.putFloat(var7);
            bytebuffer.putFloat(var7);
            bytebuffer.putFloat(var7);
            bytebuffer.putFloat(var7);
            float f = (float)(var6 >> 24 & 0xFF) / 255.0F;
            float f1 = (float)(var6 >> 16 & 0xFF) / 255.0F;
            float f2 = (float)(var6 >> 8 & 0xFF) / 255.0F;
            float f3 = (float)(var6 & 0xFF) / 255.0F;

            for (int i = 0; i < 8; i++) {
                bytebuffer.putFloat(f1);
                bytebuffer.putFloat(f2);
                bytebuffer.putFloat(f3);
                bytebuffer.putFloat(f);
            }

            for (int j = 0; j < 8; j++) {
                bytebuffer.putFloat(var5);
            }

            bytebuffer.putFloat(var8);
            bytebuffer.putFloat(0.0F);
            bytebuffer.putFloat(0.0F);
            bytebuffer.putFloat(0.0F);
            this.endItem();
        }
    }
}
