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
public class CircleProgressPipeline extends BatchedPipeline {
    private static final Identifier IDENTIFIER = Identifier.of("client", "pipeline/circle_progress");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "core/circle_progress");
    private static final Identifier IDENTIFIER_3 = Identifier.of("client", "core/circle_progress");
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(IDENTIFIER)
            .withVertexShader(IDENTIFIER_2)
            .withFragmentShader(IDENTIFIER_3)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("CircleData", UniformType.UNIFORM_BUFFER)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final int INT_VALUE = 64;
    private static final int INT_VALUE_2 = 64;
    private static final int INT_VALUE_3 = 32;

    @Override
    public int batchLayer() {
        return 0;
    }

    public CircleProgressPipeline() {
        super("circle_progress", RENDER_PIPELINE, "CircleData", 64, 64, 32);
    }

    public void draw(float var1, float var2, float var3, float var4, float var5, int var6) {
        if (!(var3 <= 0.0F) && !(var4 <= 0.0F)) {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            if (minecraftclient.getFramebuffer() != null) {
                ByteBuffer bytebuffer = this.beginItem();
                float f = var4 * 0.75F + 1.0F;
                float f1 = (var3 + f) * 2.0F;
                float f2 = var1 - f1 / 2.0F;
                float f3 = var2 - f1 / 2.0F;
                bytebuffer.putFloat(f2);
                bytebuffer.putFloat(f3);
                bytebuffer.putFloat(f1);
                bytebuffer.putFloat(f1);
                bytebuffer.putFloat(var3 + f);
                bytebuffer.putFloat(var3);
                bytebuffer.putFloat(var4);
                bytebuffer.putFloat(Math.max(0.0F, Math.min(1.0F, var5)));
                bytebuffer.putFloat((float)(var6 >> 16 & 0xFF) / 255.0F);
                bytebuffer.putFloat((float)(var6 >> 8 & 0xFF) / 255.0F);
                bytebuffer.putFloat((float)(var6 & 0xFF) / 255.0F);
                bytebuffer.putFloat((float)(var6 >> 24 & 0xFF) / 255.0F);
                bytebuffer.putFloat(0.0F);
                bytebuffer.putFloat(0.0F);
                bytebuffer.putFloat(0.0F);
                bytebuffer.putFloat(0.0F);
                this.endItem();
            }
        }
    }
}
