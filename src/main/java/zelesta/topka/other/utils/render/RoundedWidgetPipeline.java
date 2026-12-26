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

@Environment(EnvType.CLIENT)
public final class RoundedWidgetPipeline extends BatchedPipeline {
    private static final Identifier IDENTIFIER = Identifier.of("zelesta", "core/rounded_widget");
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/rounded_widget"))
            .withVertexShader(IDENTIFIER)
            .withFragmentShader(IDENTIFIER)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("WidgetData", UniformType.UNIFORM_BUFFER)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );

    public RoundedWidgetPipeline() {
        super("rounded_widget", RENDER_PIPELINE, "WidgetData", 64, 64, 32);
    }

    private static void priv_lsi(ByteBuffer var0, int var1) {
        var0.putFloat((float)(var1 >> 16 & 0xFF) / 255.0F);
        var0.putFloat((float)(var1 >> 8 & 0xFF) / 255.0F);
        var0.putFloat((float)(var1 & 0xFF) / 255.0F);
        var0.putFloat((float)(var1 >>> 24) / 255.0F);
    }

    public void draw(float var1, float var2, float var3, float var4, float var5, int var6, int var7) {
        float f = (float)Math.round(var1 * 2.0F);
        float f1 = (float)Math.round(var2 * 2.0F);
        float f2 = (float)Math.round((var1 + var3) * 2.0F) - f;
        float f3 = (float)Math.round((var2 + var4) * 2.0F) - f1;
        if (!(f2 <= 0.0F) && !(f3 <= 0.0F) && (var6 | var7) >>> 24 != 0) {
            ByteBuffer bytebuffer = this.beginItem();
            bytebuffer.putFloat(f).putFloat(f1).putFloat(f2).putFloat(f3);
            bytebuffer.putFloat(Math.min(var5 * 2.0F, Math.min(f2, f3) * 0.5F));
            bytebuffer.putFloat(0.0F).putFloat(0.0F).putFloat(0.0F);
            priv_lsi(bytebuffer, var6);
            priv_lsi(bytebuffer, var7);
            this.endItem();
        }
    }
}
