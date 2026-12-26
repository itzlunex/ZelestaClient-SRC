package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.RenderSystem.ShapeIndexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.BuiltBuffer.DrawParameters;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

@Environment(EnvType.CLIENT)
public final class LineRenderer {
    private static final Vector4f VECTOR4F = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final Vector3f VECTOR3F = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static final Tessellator TESSELLATOR = new Tessellator(786432);
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.RENDERTYPE_LINES_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/lightning_lines"))
            .withBlend(BlendFunction.ADDITIVE)
            .withCull(false)
            .withDepthWrite(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.RENDERTYPE_LINES_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/lightning_xray"))
            .withBlend(BlendFunction.ADDITIVE)
            .withCull(false)
            .withDepthWrite(false)
            .withDepthTestFunction(DepthTestFunction.GREATER_DEPTH_TEST)
            .build()
    );

    public static void drawLines(BuiltBuffer var0) {
        priv_ysc(var0, RENDER_PIPELINE);
    }

    private static void priv_ysc(BuiltBuffer var0, RenderPipeline var1) {
        BuiltBuffer builtbuffer = var0;

        label70: {
            try {
                DrawParameters drawparameters = var0.getDrawParameters();
                Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
                if (drawparameters.indexCount() != 0 && framebuffer != null) {
                    GpuBufferSlice gpubufferslice = RenderSystem.getDynamicUniforms()
                        .write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
                    GpuBuffer gpubuffer = drawparameters.format().uploadImmediateVertexBuffer(var0.getBuffer());
                    ShapeIndexBuffer shapeindexbuffer = RenderSystem.getSequentialBuffer(drawparameters.mode());
                    GpuBuffer gpubuffer1 = shapeindexbuffer.getIndexBuffer(drawparameters.indexCount());
                    RenderPass renderpass = RenderSystem.getDevice()
                        .createCommandEncoder()
                        .createRenderPass(
                            () -> "client:lightning_esp",
                            framebuffer.getColorAttachmentView(),
                            OptionalInt.empty(),
                            framebuffer.useDepthAttachment ? framebuffer.getDepthAttachmentView() : null,
                            OptionalDouble.empty()
                        );

                    try {
                        renderpass.setPipeline(var1);
                        renderpass.disableScissor();
                        RenderSystem.bindDefaultUniforms(renderpass);
                        renderpass.setUniform("DynamicTransforms", gpubufferslice);
                        renderpass.setVertexBuffer(0, gpubuffer);
                        renderpass.setIndexBuffer(gpubuffer1, shapeindexbuffer.getIndexType());
                        renderpass.drawIndexed(0, 0, drawparameters.indexCount(), 1);
                    } catch (Throwable var14) {
                        if (renderpass != null) {
                            try {
                                renderpass.close();
                            } catch (Throwable var13) {
                                var14.addSuppressed(var13);
                            }
                        }

                        throw var14;
                    }

                    if (renderpass != null) {
                        renderpass.close();
                    }
                    break label70;
                }
            } catch (Throwable var15) {
                if (var0 != null) {
                    try {
                        builtbuffer.close();
                    } catch (Throwable var12) {
                        var15.addSuppressed(var12);
                    }
                }

                throw var15;
            }

            if (var0 != null) {
                var0.close();
            }

            return;
        }

        if (var0 != null) {
            var0.close();
        }
    }

    public static BufferBuilder beginLines() {
        return TESSELLATOR.begin(DrawMode.LINES, VertexFormats.POSITION_COLOR_NORMAL_LINE_WIDTH);
    }

    private LineRenderer() {
    }

    public static void drawXrayLines(BuiltBuffer var0) {
        priv_ysc(var0, RENDER_PIPELINE_2);
    }
}
