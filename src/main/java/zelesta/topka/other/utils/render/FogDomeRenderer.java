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
        priv_drk("pipeline/fog_dome", "core/shader_sky_quad", DepthTestFunction.NO_DEPTH_TEST)
    );
    private static final RenderPipeline RENDER_PIPELINE_2 = priv_drk("pipeline/fog_dome_far", "core/shader_sky_far_quad", DepthTestFunction.LEQUAL_DEPTH_TEST);
    private static final Vector4f VECTOR4F = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final Vector3f VECTOR3F = new Vector3f();
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static ByteBuffer byteBuffer;
    private static GpuBuffer gpuBuffer;
    private static GpuBuffer gpuBuffer2;

    private static RenderPipeline priv_drk(String var0, String var1, DepthTestFunction var2) {
        return RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(Identifier.of("client", var0))
            .withVertexShader(Identifier.of("client", var1))
            .withFragmentShader(Identifier.of("client", "core/fog_dome"))
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("FogDomeData", UniformType.UNIFORM_BUFFER)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(var2)
            .withDepthWrite(false)
            .withCull(false)
            .build();
    }

    private static void priv_qrk() {
        if (gpuBuffer == null) {
            byteBuffer = MemoryUtil.memAlloc(64);
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
            bytebuffer.putInt(0).flip();
            gpuBuffer2 = RenderSystem.getDevice().createBuffer(() -> "client:fog_dome_dummy_vertex", 32, bytebuffer);
            MemoryUtil.memFree(bytebuffer);
            gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:fog_dome_uniform", 136, 64L);
        }
    }

    private FogDomeRenderer() {
    }

    public static void render(boolean var0) {
        CustomFog customfog = CustomFog.get();
        if (customfog != null && customfog.overridesColor() && customfog.affectSky.getValue()) {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            Framebuffer framebuffer = minecraftclient.getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachmentView() != null) {
                priv_qrk();
                Camera camera = minecraftclient.gameRenderer.getCamera();
                Vector4f vector4f = customfog.lastFogColor();
                byteBuffer.clear();
                byteBuffer.putFloat((float)framebuffer.textureWidth)
                    .putFloat((float)framebuffer.textureHeight)
                    .putFloat((float)Math.toRadians((double)(-camera.getYaw())))
                    .putFloat((float)Math.toRadians((double)camera.getPitch()));
                byteBuffer.putFloat(((Integer)minecraftclient.options.getFov().getValue()).floatValue())
                    .putFloat(customfog.domeZenith())
                    .putFloat(0.0F)
                    .putFloat(0.0F);
                byteBuffer.putFloat(vector4f.x).putFloat(vector4f.y).putFloat(vector4f.z).putFloat(0.0F);
                byteBuffer.putFloat(1.0F).putFloat(0.0F).putFloat(0.0F).putFloat(0.0F);
                byteBuffer.flip();
                CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
                commandencoder.writeToBuffer(gpuBuffer.slice(), byteBuffer);
                GpuBufferSlice gpubufferslice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
                RenderPass renderpass = commandencoder.createRenderPass(
                    () -> "client:fog_dome", framebuffer.getColorAttachmentView(), OptionalInt.empty(), framebuffer.getDepthAttachmentView(), OptionalDouble.empty()
                );

                try {
                    renderpass.setPipeline(var0 ? RENDER_PIPELINE_2 : RENDER_PIPELINE);
                    renderpass.setVertexBuffer(0, gpuBuffer2);
                    RenderSystem.bindDefaultUniforms(renderpass);
                    renderpass.setUniform("DynamicTransforms", gpubufferslice);
                    renderpass.setUniform("FogDomeData", gpuBuffer);
                    renderpass.draw(0, 6);
                } catch (Throwable var12) {
                    if (renderpass != null) {
                        try {
                            renderpass.close();
                        } catch (Throwable var11) {
                            var12.addSuppressed(var11);
                        }
                    }

                    throw var12;
                }

                if (renderpass != null) {
                    renderpass.close();
                }
            }
        }
    }
}
