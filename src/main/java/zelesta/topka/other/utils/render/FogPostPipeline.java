package zelesta.topka.other.utils.render;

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
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public final class FogPostPipeline {
    public static final int FLOATS = 44;
    private static final int INT_VALUE = 8;
    private static final RenderPipeline RENDER_PIPELINE = pipelineBuilder("fog_mask")
        .withUniform("FogPost", UniformType.UNIFORM_BUFFER)
        .withUniform("FogStep", UniformType.UNIFORM_BUFFER)
        .withSampler("Scene")
        .withSampler("DepthSampler")
        .build();
    private static final RenderPipeline RENDER_PIPELINE_2 = pipelineBuilder("fog_gauss").withUniform("FogStep", UniformType.UNIFORM_BUFFER).withSampler("Source").build();
    private static final RenderPipeline RENDER_PIPELINE_3 = pipelineBuilder("fog_composite")
        .withUniform("FogPost", UniformType.UNIFORM_BUFFER)
        .withSampler("Scene")
        .withSampler("DepthSampler")
        .withSampler("LightSampler")
        .withSampler("HeavySampler")
        .build();
    private final GpuBuffer[] gpuBuffers = new GpuBuffer[8];
    private GpuBuffer buffer;
    private GpuBuffer buffer2;
    private ByteBuffer byteBuffer;
    private ByteBuffer byteBuffer2;
    private GpuTexture texture;
    private GpuTextureView textureView;
    private GpuTexture texture2;
    private GpuTextureView textureView2;
    private final GpuTexture[] gpuTextures = new GpuTexture[4];
    private final GpuTextureView[] gpuTextureViews = new GpuTextureView[4];
    private int textureWidth = -1;
    private int textureHeight = -1;
    private int intValue3;
    private boolean flag;

    private void ensureTextures(int textureWidth, int textureHeight) {
        if (this.texture == null || this.textureWidth != textureWidth || this.textureHeight != textureHeight) {
            this.closeTextures();
            byte b0 = 13;
            this.texture = RenderSystem.getDevice().createTexture(() -> "client:fog_post_scene", b0, TextureFormat.RGBA8, textureWidth, textureHeight, 1, 1);
            this.textureView = RenderSystem.getDevice().createTextureView(this.texture);
            this.texture2 = RenderSystem.getDevice().createTexture(() -> "client:fog_post_depth", b0, TextureFormat.DEPTH32, textureWidth, textureHeight, 1, 1);
            this.textureView2 = RenderSystem.getDevice().createTextureView(this.texture2);
            byte b1 = 12;

            for (int i = 0; i < 4; i++) {
                int j = i < 2 ? 2 : 4;
                int k = i;
                this.gpuTextures[i] = RenderSystem.getDevice()
                    .createTexture(() -> "client:fog_post_level_" + k, b1, TextureFormat.RGBA8, Math.max(1, textureWidth / j), Math.max(1, textureHeight / j), 1, 1);
                this.gpuTextureViews[i] = RenderSystem.getDevice().createTextureView(this.gpuTextures[i]);
            }

            this.textureWidth = textureWidth;
            this.textureHeight = textureHeight;
        }
    }

    private void blurFramebuffer(Framebuffer framebuffer, float[] var2, float blurStrength) {
        int textureWidth = framebuffer.textureWidth;
        int textureHeight = framebuffer.textureHeight;
        this.ensureBuffers();
        this.ensureTextures(textureWidth, textureHeight);
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        commandEncoder.copyTextureToTexture(framebuffer.getColorAttachment(), this.texture, 0, 0, 0, 0, 0, textureWidth, textureHeight);
        commandEncoder.copyTextureToTexture(framebuffer.getDepthAttachment(), this.texture2, 0, 0, 0, 0, 0, textureWidth, textureHeight);
        this.byteBuffer.clear();

        for (int k = 0; k < 44; k++) {
            this.byteBuffer.putFloat(k < var2.length ? var2[k] : 0.0F);
        }

        this.byteBuffer.flip();
        commandEncoder.writeToBuffer(this.buffer.slice(), this.byteBuffer);
        int halfTextureWidth = Math.max(1, textureWidth / 2);
        int halfTextureHeight = Math.max(1, textureHeight / 2);
        int i1 = Math.max(1, textureWidth / 4);
        int j1 = Math.max(1, textureHeight / 4);
        float clamped = Math.clamp(blurStrength * 0.35F, 0.5F, 7.0F);
        int k1 = blurStrength >= 14.0F ? 2 : (blurStrength >= 8.0F ? 1 : 0);
        GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
        GpuSampler gpuSampler2 = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
        this.intValue3 = 0;
        GpuBuffer gpuBuffer = this.writeBlurUniforms(commandEncoder, clamped / (float)halfTextureWidth, 0.0F);
        RenderPass renderPass = commandEncoder.createRenderPass(() -> "client:fog_mask", this.gpuTextureViews[0], OptionalInt.empty());

        try {
            renderPass.setPipeline(RENDER_PIPELINE);
            renderPass.setVertexBuffer(0, this.buffer2);
            renderPass.bindTexture("Scene", this.textureView, gpuSampler);
            renderPass.bindTexture("DepthSampler", this.textureView2, gpuSampler2);
            renderPass.setUniform("FogPost", this.buffer);
            renderPass.setUniform("FogStep", gpuBuffer);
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

        this.drawBlurPass(commandEncoder, gpuSampler, 0, 1, 0.0F, clamped / (float)halfTextureHeight);
        this.drawBlurPass(commandEncoder, gpuSampler, 1, 2, clamped / (float)i1, 0.0F);
        this.drawBlurPass(commandEncoder, gpuSampler, 2, 3, 0.0F, clamped / (float)j1);

        for (int i2 = 0; i2 < k1; i2++) {
            this.drawBlurPass(commandEncoder, gpuSampler, 3, 2, clamped / (float)i1, 0.0F);
            this.drawBlurPass(commandEncoder, gpuSampler, 2, 3, 0.0F, clamped / (float)j1);
        }

        renderPass = commandEncoder.createRenderPass(() -> "client:fog_composite", framebuffer.getColorAttachmentView(), OptionalInt.empty());

        try {
            renderPass.setPipeline(RENDER_PIPELINE_3);
            renderPass.setVertexBuffer(0, this.buffer2);
            renderPass.bindTexture("Scene", this.textureView, gpuSampler2);
            renderPass.bindTexture("DepthSampler", this.textureView2, gpuSampler2);
            renderPass.bindTexture("LightSampler", this.gpuTextureViews[1], gpuSampler);
            renderPass.bindTexture("HeavySampler", this.gpuTextureViews[3], gpuSampler);
            renderPass.setUniform("FogPost", this.buffer);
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

    private void ensureBuffers() {
        if (this.byteBuffer == null) {
            this.byteBuffer = MemoryUtil.memAlloc(176);
            this.byteBuffer2 = MemoryUtil.memAlloc(16);
            this.buffer = RenderSystem.getDevice().createBuffer(() -> "client:fog_post_uniform", 136, 176L);

            for (int i = 0; i < 8; i++) {
                this.gpuBuffers[i] = RenderSystem.getDevice().createBuffer(() -> "client:fog_step_uniform", 136, 16L);
            }

            ByteBuffer buffer = MemoryUtil.memAlloc(4);
            buffer.putInt(0).flip();
            this.buffer2 = RenderSystem.getDevice().createBuffer(() -> "client:fog_post_dummy_vertex", 32, buffer);
            MemoryUtil.memFree(buffer);
        }
    }

    private static Builder pipelineBuilder(String text) {
        return RenderPipeline.builder(new Snippet[0])
            .withLocation(Identifier.of("client", "pipeline/" + text))
            .withVertexShader(Identifier.of("client", "core/fog_blur"))
            .withFragmentShader(Identifier.of("client", "core/" + text))
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false);
    }

    private GpuBuffer writeBlurUniforms(CommandEncoder commandEncoder, float var2, float var3) {
        GpuBuffer gpuBuffer = this.gpuBuffers[this.intValue3++];
        this.byteBuffer2.clear();
        this.byteBuffer2.putFloat(var2).putFloat(var3).putFloat(0.0F).putFloat(0.0F);
        this.byteBuffer2.flip();
        commandEncoder.writeToBuffer(gpuBuffer.slice(), this.byteBuffer2);
        return gpuBuffer;
    }

    private void close() {
        this.closeTextures();
        if (this.buffer != null) {
            this.buffer.close();
            this.buffer = null;
        }

        for (int i = 0; i < 8; i++) {
            if (this.gpuBuffers[i] != null) {
                this.gpuBuffers[i].close();
                this.gpuBuffers[i] = null;
            }
        }

        if (this.buffer2 != null) {
            this.buffer2.close();
            this.buffer2 = null;
        }

        if (this.byteBuffer != null) {
            MemoryUtil.memFree(this.byteBuffer);
            this.byteBuffer = null;
        }

        if (this.byteBuffer2 != null) {
            MemoryUtil.memFree(this.byteBuffer2);
            this.byteBuffer2 = null;
        }
    }

    private void drawBlurPass(CommandEncoder commandEncoder, GpuSampler gpuSampler, int var3, int var4, float var5, float var6) {
        GpuBuffer gpuBuffer = this.writeBlurUniforms(commandEncoder, var5, var6);
        RenderPass renderPass = commandEncoder.createRenderPass(() -> "client:fog_gauss", this.gpuTextureViews[var4], OptionalInt.empty());

        try {
            renderPass.setPipeline(RENDER_PIPELINE_2);
            renderPass.setVertexBuffer(0, this.buffer2);
            renderPass.bindTexture("Source", this.gpuTextureViews[var3], gpuSampler);
            renderPass.setUniform("FogStep", gpuBuffer);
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

    private void closeTextures() {
        if (this.textureView != null) {
            this.textureView.close();
            this.textureView = null;
        }

        if (this.texture != null) {
            this.texture.close();
            this.texture = null;
        }

        if (this.textureView2 != null) {
            this.textureView2.close();
            this.textureView2 = null;
        }

        if (this.texture2 != null) {
            this.texture2.close();
            this.texture2 = null;
        }

        for (int i = 0; i < 4; i++) {
            if (this.gpuTextureViews[i] != null) {
                this.gpuTextureViews[i].close();
                this.gpuTextureViews[i] = null;
            }

            if (this.gpuTextures[i] != null) {
                this.gpuTextures[i].close();
                this.gpuTextures[i] = null;
            }
        }

        this.textureWidth = -1;
        this.textureHeight = -1;
    }

    public void reset() {
        this.close();
        this.flag = false;
    }

    public void apply(Framebuffer framebuffer, float[] var2, float blurStrength) {
        if (!this.flag
            && framebuffer != null
            && framebuffer.getColorAttachment() != null
            && framebuffer.getColorAttachmentView() != null
            && framebuffer.getDepthAttachment() != null
            && framebuffer.textureWidth > 0
            && framebuffer.textureHeight > 0) {
            try {
                this.blurFramebuffer(framebuffer, var2, blurStrength);
            } catch (Throwable throwable) {
                this.flag = true;
                this.close();
            }
        }
    }

    static {
        RenderPipelines.register(RENDER_PIPELINE);
        RenderPipelines.register(RENDER_PIPELINE_2);
        RenderPipelines.register(RENDER_PIPELINE_3);
    }
}
