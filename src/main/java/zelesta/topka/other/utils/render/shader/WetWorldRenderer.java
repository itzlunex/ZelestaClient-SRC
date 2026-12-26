package zelesta.topka.other.utils.render.shader;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public final class WetWorldRenderer {
    private static final int INT_VALUE = 64;
    private static final int INT_VALUE_2 = 16;
    private static final int INT_VALUE_3 = 336;
    private static final int INT_VALUE_4 = 4;
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(pipelineBuilder("wet_world_trace").build());
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(pipelineBuilder("wet_world").withSampler("Reflection").build());
    private static final GpuBuffer[] GPU_BUFFERS = new GpuBuffer[4];
    private static int intValue;
    private static GpuBuffer buffer;
    private static ByteBuffer byteBuffer;
    private static GpuTexture texture;
    private static GpuTextureView textureView;
    private static GpuTexture texture2;
    private static GpuTextureView textureView2;
    private static int textureWidth;
    private static int textureHeight;
    private static int intValue4;

    private WetWorldRenderer() {
    }

    public static void render(WetWorldRenderer.Inner_mw inner) {
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        if (framebuffer != null
            && framebuffer.getColorAttachment() != null
            && framebuffer.getColorAttachmentView() != null
            && framebuffer.getDepthAttachmentView() != null
            && framebuffer.textureWidth > 0
            && framebuffer.textureHeight > 0) {
            ensureBuffers();
            ensureTexture(framebuffer.textureWidth, framebuffer.textureHeight, inner.high.intValue2);
            writeUniforms(inner);
            GpuBuffer gpuBuffer = nextUniformBuffer();
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            commandEncoder.copyTextureToTexture(framebuffer.getColorAttachment(), texture, 0, 0, 0, 0, 0, textureWidth, textureHeight);
            commandEncoder.writeToBuffer(gpuBuffer.slice(), byteBuffer);
            GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
            GpuSampler gpuSampler2 = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
            RenderPass renderPass = commandEncoder.createRenderPass(() -> "client:wet_world_trace", textureView2, OptionalInt.empty());

            try {
                drawPass(renderPass, RENDER_PIPELINE, gpuBuffer, framebuffer.getDepthAttachmentView(), gpuSampler, gpuSampler2);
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

            renderPass = commandEncoder.createRenderPass(() -> "client:wet_world", framebuffer.getColorAttachmentView(), OptionalInt.empty());

            try {
                renderPass.bindTexture("Reflection", textureView2, gpuSampler2);
                drawPass(renderPass, RENDER_PIPELINE_2, gpuBuffer, framebuffer.getDepthAttachmentView(), gpuSampler, gpuSampler2);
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

    private static void drawPass(RenderPass renderPass, RenderPipeline renderPipeline, GpuBuffer gpuBuffer, GpuTextureView depthAttachmentView, GpuSampler gpuSampler, GpuSampler gpuSampler2) {
        renderPass.setPipeline(renderPipeline);
        renderPass.setVertexBuffer(0, buffer);
        renderPass.bindTexture("Scene", textureView, gpuSampler);
        renderPass.bindTexture("DepthSampler", depthAttachmentView, gpuSampler2);
        renderPass.setUniform("WetWorld", gpuBuffer);
        renderPass.draw(0, 6);
    }

    private static Builder pipelineBuilder(String text) {
        return RenderPipeline.builder(new Snippet[0])
            .withLocation(Identifier.of("client", "pipeline/" + text))
            .withVertexShader(Identifier.of("client", "core/fog_blur"))
            .withFragmentShader(Identifier.of("client", "core/" + text))
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("WetWorld", UniformType.UNIFORM_BUFFER)
            .withSampler("Scene")
            .withSampler("DepthSampler")
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false);
    }

    private static void ensureTexture(int textureWidth2, int textureHeight2, int var2) {
        if (texture == null || textureWidth != textureWidth2 || textureHeight != textureHeight2 || intValue4 != var2) {
            releaseTextures();
            texture = RenderSystem.getDevice().createTexture(() -> "client:wet_world_scene", 5, TextureFormat.RGBA8, textureWidth2, textureHeight2, 1, 1);
            textureView = RenderSystem.getDevice().createTextureView(texture);
            texture2 = RenderSystem.getDevice()
                .createTexture(() -> "client:wet_world_reflection", 12, TextureFormat.RGBA8, Math.max(1, textureWidth2 / var2), Math.max(1, textureHeight2 / var2), 1, 1);
            textureView2 = RenderSystem.getDevice().createTextureView(texture2);
            textureWidth = textureWidth2;
            textureHeight = textureHeight2;
            intValue4 = var2;
        }
    }

    private static GpuBuffer nextUniformBuffer() {
        intValue = (intValue + 1) % 4;
        return GPU_BUFFERS[intValue];
    }

    private static void writeUniforms(WetWorldRenderer.Inner_mw inner) {
        byteBuffer.clear();
        putMatrix(inner.inverseProjection);
        putMatrix(inner.projection);
        putMatrix(inner.viewRotation);
        putVector(inner.camera);
        byteBuffer.putFloat((float)textureWidth).putFloat((float)textureHeight).putFloat((float)texture2.getWidth(0)).putFloat((float)texture2.getHeight(0));
        putVector(inner.surface);
        byteBuffer.putFloat((float)inner.high.intValue3)
            .putFloat((float)inner.high.intValue5)
            .putFloat(inner.high.flag ? 1.0F : 0.0F)
            .putFloat(inner.ripples ? 1.0F : 0.0F);
        putVector(inner.fog);
        putVector(inner.horizon);
        putVector(inner.zenith);
        putVector(inner.sunDirection);
        putVector(inner.sunColor);
        byteBuffer.flip();
    }

    private static void putMatrix(Matrix4f matrix) {
        matrix.get(byteBuffer.position(), byteBuffer);
        byteBuffer.position(byteBuffer.position() + 64);
    }

    private static void ensureBuffers() {
        if (byteBuffer == null) {
            byteBuffer = MemoryUtil.memAlloc(336);
            ByteBuffer buffer2 = MemoryUtil.memAlloc(4);
            buffer2.putInt(0).flip();
            buffer = RenderSystem.getDevice().createBuffer(() -> "client:wet_world_dummy_vertex", 32, buffer2);
            MemoryUtil.memFree(buffer2);

            for (int i = 0; i < 4; i++) {
                GPU_BUFFERS[i] = RenderSystem.getDevice().createBuffer(() -> "client:wet_world_uniform", 136, 336L);
            }
        }
    }

    private static void putVector(Vector4f vector4f) {
        byteBuffer.putFloat(vector4f.x).putFloat(vector4f.y).putFloat(vector4f.z).putFloat(vector4f.w);
    }

    public static void releaseTextures() {
        if (texture != null) {
            textureView.close();
            texture.close();
            textureView2.close();
            texture2.close();
            textureView = null;
            texture = null;
            textureView2 = null;
            texture2 = null;
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_mw {
        public final Matrix4f projection = new Matrix4f();
        public final Matrix4f inverseProjection = new Matrix4f();
        public final Matrix4f viewRotation = new Matrix4f();
        public final Vector4f camera = new Vector4f();
        public final Vector4f surface = new Vector4f();
        public final Vector4f fog = new Vector4f();
        public final Vector4f horizon = new Vector4f();
        public final Vector4f zenith = new Vector4f();
        public final Vector4f sunDirection = new Vector4f();
        public final Vector4f sunColor = new Vector4f();
        public WetWorldRenderer.Quality high = WetWorldRenderer.Quality.HIGH;
        public boolean ripples;
    }

    @Environment(EnvType.CLIENT)
    public static enum Quality {
        LOW(3, 26, 3, false),
        MEDIUM(2, 38, 4, false),
        HIGH(2, 64, 4, true),
        ULTRA(1, 96, 5, true);

        private final int intValue2;
        private final int intValue3;
        private final int intValue5;
        private final boolean flag;

        private Quality(int var3, int var4, int var5, boolean var6) {
            this.intValue2 = var3;
            this.intValue3 = var4;
            this.intValue5 = var5;
            this.flag = var6;
        }
    }
}
