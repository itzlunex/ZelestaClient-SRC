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
    private static final Identifier OUTLINE = Identifier.of("client", "pipeline/outline");
    private static final Identifier OUTLINE_2 = Identifier.of("client", "core/outline");
    private static final Identifier OUTLINE_3 = Identifier.of("client", "core/outline");
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(OUTLINE)
            .withVertexShader(OUTLINE_2)
            .withFragmentShader(OUTLINE_3)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("OutlineData", UniformType.UNIFORM_BUFFER)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final int INT_VALUE_5 = 64;
    private static final int INT_VALUE_6 = 208;
    private static final int INT_VALUE_7 = 32;

    @Override
    public int batchLayer() {
        return 1;
    }

    public OutlinePipeline() {
        super("outline", RENDER_PIPELINE_2, "OutlineData", 64, 208, 32);
    }

    public void drawOutline(float var1, float var2, float var3, float var4, int[] color, float[] var6, float[] var7, float var8) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getFramebuffer() != null) {
            ByteBuffer beginItem = this.beginItem();
            beginItem.putFloat(var1);
            beginItem.putFloat(var2);
            beginItem.putFloat(var3);
            beginItem.putFloat(var4);
            beginItem.putFloat(var7[0]);
            beginItem.putFloat(var7[1]);
            beginItem.putFloat(var7[2]);
            beginItem.putFloat(var7[3]);

            for (int i = 0; i < 8; i++) {
                int j = i < color.length ? color[i] : color[color.length - 1];
                float f = (float)(j >> 24 & 0xFF) / 255.0F;
                float f1 = (float)(j >> 16 & 0xFF) / 255.0F;
                float f2 = (float)(j >> 8 & 0xFF) / 255.0F;
                float f3 = (float)(j & 0xFF) / 255.0F;
                beginItem.putFloat(f1);
                beginItem.putFloat(f2);
                beginItem.putFloat(f3);
                beginItem.putFloat(f);
            }

            for (int k = 0; k < 8; k++) {
                float f4 = k < var6.length ? var6[k] : var6[var6.length - 1];
                beginItem.putFloat(f4);
            }

            beginItem.putFloat(var8);
            beginItem.putFloat(0.0F);
            beginItem.putFloat(0.0F);
            beginItem.putFloat(0.0F);
            this.endItem();
        }
    }

    public void drawOutline(float var1, float var2, float var3, float var4, float var5, int color, float var7, float var8) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getFramebuffer() != null) {
            ByteBuffer beginItem = this.beginItem();
            beginItem.putFloat(var1);
            beginItem.putFloat(var2);
            beginItem.putFloat(var3);
            beginItem.putFloat(var4);
            beginItem.putFloat(var7);
            beginItem.putFloat(var7);
            beginItem.putFloat(var7);
            beginItem.putFloat(var7);
            float f = (float)(color >> 24 & 0xFF) / 255.0F;
            float f1 = (float)(color >> 16 & 0xFF) / 255.0F;
            float f2 = (float)(color >> 8 & 0xFF) / 255.0F;
            float f3 = (float)(color & 0xFF) / 255.0F;

            for (int i = 0; i < 8; i++) {
                beginItem.putFloat(f1);
                beginItem.putFloat(f2);
                beginItem.putFloat(f3);
                beginItem.putFloat(f);
            }

            for (int j = 0; j < 8; j++) {
                beginItem.putFloat(var5);
            }

            beginItem.putFloat(var8);
            beginItem.putFloat(0.0F);
            beginItem.putFloat(0.0F);
            beginItem.putFloat(0.0F);
            this.endItem();
        }
    }
}
