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

    public static void drawLines(BuiltBuffer builtBuffer) {
        drawBuffer(builtBuffer, RENDER_PIPELINE);
    }

    private static void drawBuffer(BuiltBuffer builtBuffer, RenderPipeline renderPipeline) {
        BuiltBuffer builtBuffer2 = builtBuffer;

        label70: {
            try {
                DrawParameters drawParameters = builtBuffer.getDrawParameters();
                Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
                if (drawParameters.indexCount() != 0 && framebuffer != null) {
                    GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms()
                        .write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
                    GpuBuffer gpuBuffer = drawParameters.format().uploadImmediateVertexBuffer(builtBuffer.getBuffer());
                    ShapeIndexBuffer sequentialBuffer = RenderSystem.getSequentialBuffer(drawParameters.mode());
                    GpuBuffer indexBuffer = sequentialBuffer.getIndexBuffer(drawParameters.indexCount());
                    RenderPass renderPass = RenderSystem.getDevice()
                        .createCommandEncoder()
                        .createRenderPass(
                            () -> "client:lightning_esp",
                            framebuffer.getColorAttachmentView(),
                            OptionalInt.empty(),
                            framebuffer.useDepthAttachment ? framebuffer.getDepthAttachmentView() : null,
                            OptionalDouble.empty()
                        );

                    try {
                        renderPass.setPipeline(renderPipeline);
                        renderPass.disableScissor();
                        RenderSystem.bindDefaultUniforms(renderPass);
                        renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
                        renderPass.setVertexBuffer(0, gpuBuffer);
                        renderPass.setIndexBuffer(indexBuffer, sequentialBuffer.getIndexType());
                        renderPass.drawIndexed(0, 0, drawParameters.indexCount(), 1);
                    } catch (Throwable throwable) {
                        if (renderPass != null) {
                            try {
                                renderPass.close();
                            } catch (Throwable throwable2) {
                                throwable.addSuppressed(throwable2);
                            }
                        }

                        throw throwable;
                    }

                    if (renderPass != null) {
                        renderPass.close();
                    }
                    break label70;
                }
            } catch (Throwable throwable) {
                if (builtBuffer != null) {
                    try {
                        builtBuffer2.close();
                    } catch (Throwable throwable2) {
                        throwable.addSuppressed(throwable2);
                    }
                }

                throw throwable;
            }

            if (builtBuffer != null) {
                builtBuffer.close();
            }

            return;
        }

        if (builtBuffer != null) {
            builtBuffer.close();
        }
    }

    public static BufferBuilder beginLines() {
        return TESSELLATOR.begin(DrawMode.LINES, VertexFormats.POSITION_COLOR_NORMAL_LINE_WIDTH);
    }

    private LineRenderer() {
    }

    public static void drawXrayLines(BuiltBuffer builtBuffer) {
        drawBuffer(builtBuffer, RENDER_PIPELINE_2);
    }
}
