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
public class RoundedProgressPipeline extends BatchedPipeline {
    private static final Identifier ROUNDED_PROGRESS = Identifier.of("client", "pipeline/rounded_progress");
    private static final Identifier ROUNDED_PROGRESS_2 = Identifier.of("client", "core/rounded_progress");
    private static final Identifier ROUNDED_PROGRESS_3 = Identifier.of("client", "core/rounded_progress");
    private static final RenderPipeline RENDER_PIPELINE_4 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(ROUNDED_PROGRESS)
            .withVertexShader(ROUNDED_PROGRESS_2)
            .withFragmentShader(ROUNDED_PROGRESS_3)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("ProgressData", UniformType.UNIFORM_BUFFER)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final int INT_VALUE_11 = 64;
    private static final int INT_VALUE_12 = 64;
    private static final int INT_VALUE_13 = 32;

    @Override
    public int batchLayer() {
        return 0;
    }

    public RoundedProgressPipeline() {
        super("rounded_progress", RENDER_PIPELINE_4, "ProgressData", 64, 64, 32);
    }

    public void draw(float var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8, int var9) {
        if (!(var3 <= 0.0F) && !(var4 <= 0.0F)) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.getFramebuffer() != null) {
                ByteBuffer beginItem = this.beginItem();
                beginItem.putFloat(var1);
                beginItem.putFloat(var2);
                beginItem.putFloat(var3);
                beginItem.putFloat(var4);
                beginItem.putFloat(var5);
                beginItem.putFloat(var6);
                beginItem.putFloat(Math.max(0.0F, Math.min(1.0F, var7)));
                beginItem.putFloat(0.0F);
                beginItem.putFloat((float)(var8 >> 16 & 0xFF) / 255.0F);
                beginItem.putFloat((float)(var8 >> 8 & 0xFF) / 255.0F);
                beginItem.putFloat((float)(var8 & 0xFF) / 255.0F);
                beginItem.putFloat((float)(var8 >> 24 & 0xFF) / 255.0F);
                beginItem.putFloat((float)(var9 >> 16 & 0xFF) / 255.0F);
                beginItem.putFloat((float)(var9 >> 8 & 0xFF) / 255.0F);
                beginItem.putFloat((float)(var9 & 0xFF) / 255.0F);
                beginItem.putFloat((float)(var9 >> 24 & 0xFF) / 255.0F);
                this.endItem();
            }
        }
    }
}
