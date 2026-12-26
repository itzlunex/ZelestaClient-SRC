package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;
import zelesta.topka.features.module.impl.render.CustomFog;

@Environment(EnvType.CLIENT)
public final class FogDomeRenderer {
    private static final int INT_VALUE = 64;
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        createPipeline("pipeline/fog_dome", "core/shader_sky_quad", DepthTestFunction.NO_DEPTH_TEST)
    );
    private static final RenderPipeline PIPELINE = createPipeline("pipeline/fog_dome_far", "core/shader_sky_far_quad", DepthTestFunction.LEQUAL_DEPTH_TEST);
    private static final Vector4f VECTOR4F = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final Vector3f VECTOR3F = new Vector3f();
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static ByteBuffer byteBuffer;
    private static GpuBuffer buffer;
    private static GpuBuffer buffer2;

    private static RenderPipeline createPipeline(String text, String text2, DepthTestFunction noDepthTest) {
        return RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(Identifier.of("client", text))
            .withVertexShader(Identifier.of("client", text2))
            .withFragmentShader(Identifier.of("client", "core/fog_dome"))
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("FogDomeData", UniformType.UNIFORM_BUFFER)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(noDepthTest)
            .withDepthWrite(false)
            .withCull(false)
            .build();
    }

    private static void ensureBuffers() {
        if (buffer == null) {
            byteBuffer = MemoryUtil.memAlloc(64);
            ByteBuffer buffer3 = MemoryUtil.memAlloc(4);
            buffer3.putInt(0).flip();
            buffer2 = RenderSystem.getDevice().createBuffer(() -> "client:fog_dome_dummy_vertex", 32, buffer3);
            MemoryUtil.memFree(buffer3);
            buffer = RenderSystem.getDevice().createBuffer(() -> "client:fog_dome_uniform", 136, 64L);
        }
    }

    private FogDomeRenderer() {
    }

    public static void render(boolean var0) {
        CustomFog customFog = CustomFog.get();
        if (customFog != null && customFog.overridesColor() && customFog.affectSky.getValue()) {
            MinecraftClient client = MinecraftClient.getInstance();
            Framebuffer framebuffer = client.getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachmentView() != null) {
                ensureBuffers();
                Camera camera = client.gameRenderer.getCamera();
                Vector4f lastFogColor = customFog.lastFogColor();
                byteBuffer.clear();
                byteBuffer.putFloat((float)framebuffer.textureWidth)
                    .putFloat((float)framebuffer.textureHeight)
                    .putFloat((float)Math.toRadians((double)(-camera.getYaw())))
                    .putFloat((float)Math.toRadians((double)camera.getPitch()));
                byteBuffer.putFloat(((Integer)client.options.getFov().getValue()).floatValue())
                    .putFloat(customFog.domeZenith())
                    .putFloat(0.0F)
                    .putFloat(0.0F);
                byteBuffer.putFloat(lastFogColor.x).putFloat(lastFogColor.y).putFloat(lastFogColor.z).putFloat(0.0F);
                byteBuffer.putFloat(1.0F).putFloat(0.0F).putFloat(0.0F).putFloat(0.0F);
                byteBuffer.flip();
                CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                commandEncoder.writeToBuffer(buffer.slice(), byteBuffer);
                GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
                RenderPass renderPass = commandEncoder.createRenderPass(
                    () -> "client:fog_dome", framebuffer.getColorAttachmentView(), OptionalInt.empty(), framebuffer.getDepthAttachmentView(), OptionalDouble.empty()
                );

                try {
                    renderPass.setPipeline(var0 ? PIPELINE : RENDER_PIPELINE);
                    renderPass.setVertexBuffer(0, buffer2);
                    RenderSystem.bindDefaultUniforms(renderPass);
                    renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
                    renderPass.setUniform("FogDomeData", buffer);
                    renderPass.draw(0, 6);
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
            }
        }
    }
}
