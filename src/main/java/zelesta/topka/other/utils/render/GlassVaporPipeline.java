package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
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
public final class GlassVaporPipeline {
    private static final BlendFunction BLEND_FUNCTION = new BlendFunction(
        SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA
    );
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[0])
            .withLocation(Identifier.of("client", "pipeline/glass_vapor"))
            .withVertexShader(Identifier.of("client", "core/glass_vapor"))
            .withFragmentShader(Identifier.of("client", "core/glass_vapor"))
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("Vapor", UniformType.UNIFORM_BUFFER)
            .withSampler("Scene")
            .withSampler("DepthSampler")
            .withBlend(BLEND_FUNCTION)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final int INT_VALUE = 3856;
    private static final int INT_VALUE_2 = 15424;
    private GpuBuffer buffer;
    private GpuBuffer buffer2;
    private GpuTexture texture;
    private GpuTextureView textureView;
    private GpuTexture texture2;
    private GpuTextureView textureView2;
    private ByteBuffer byteBuffer;
    private int textureWidth = -1;
    private int textureHeight = -1;
    private boolean flag;

    public void reset() {
        this.close();
        this.flag = false;
    }

    public void apply(Framebuffer framebuffer, float[] var2) {
        if (!this.flag
            && framebuffer != null
            && framebuffer.getColorAttachment() != null
            && framebuffer.getColorAttachmentView() != null
            && framebuffer.getDepthAttachment() != null
            && framebuffer.textureWidth > 0
            && framebuffer.textureHeight > 0) {
            try {
                this.render(framebuffer, var2);
            } catch (Throwable throwable) {
                this.flag = true;
                this.close();
            }
        }
    }

    public void close() {
        this.closeTexture();
        if (this.buffer != null) {
            this.buffer.close();
            this.buffer = null;
        }

        if (this.buffer2 != null) {
            this.buffer2.close();
            this.buffer2 = null;
        }

        if (this.byteBuffer != null) {
            MemoryUtil.memFree(this.byteBuffer);
            this.byteBuffer = null;
        }
    }

    private void ensureBuffers() {
        if (this.byteBuffer == null) {
            this.byteBuffer = MemoryUtil.memAlloc(15424);
            this.buffer = RenderSystem.getDevice().createBuffer(() -> "client:glass_vapor_uniform", 136, 15424L);
            ByteBuffer buffer = MemoryUtil.memAlloc(4);
            buffer.putInt(0).flip();
            this.buffer2 = RenderSystem.getDevice().createBuffer(() -> "client:glass_vapor_dummy_vertex", 32, buffer);
            MemoryUtil.memFree(buffer);
        }
    }

    private void ensureTexture(int textureWidth, int textureHeight) {
        if (this.texture == null || this.textureWidth != textureWidth || this.textureHeight != textureHeight) {
            this.closeTexture();
            this.texture = RenderSystem.getDevice().createTexture(() -> "client:glass_vapor_scene", 13, TextureFormat.RGBA8, textureWidth, textureHeight, 1, 1);
            this.textureView = RenderSystem.getDevice().createTextureView(this.texture);
            this.texture2 = RenderSystem.getDevice().createTexture(() -> "client:glass_vapor_depth", 13, TextureFormat.DEPTH32, textureWidth, textureHeight, 1, 1);
            this.textureView2 = RenderSystem.getDevice().createTextureView(this.texture2);
            this.textureWidth = textureWidth;
            this.textureHeight = textureHeight;
        }
    }

    private void closeTexture() {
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

        this.textureWidth = -1;
        this.textureHeight = -1;
    }

    private void render(Framebuffer framebuffer, float[] var2) {
        this.ensureBuffers();
        this.ensureTexture(framebuffer.textureWidth, framebuffer.textureHeight);
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        commandEncoder.copyTextureToTexture(framebuffer.getColorAttachment(), this.texture, 0, 0, 0, 0, 0, framebuffer.textureWidth, framebuffer.textureHeight);
        commandEncoder.copyTextureToTexture(framebuffer.getDepthAttachment(), this.texture2, 0, 0, 0, 0, 0, framebuffer.textureWidth, framebuffer.textureHeight);
        this.byteBuffer.clear();

        for (int i = 0; i < 3856; i++) {
            this.byteBuffer.putFloat(i < var2.length ? var2[i] : 0.0F);
        }

        this.byteBuffer.flip();
        commandEncoder.writeToBuffer(this.buffer.slice(0L, (long)this.byteBuffer.remaining()), this.byteBuffer);
        GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
        GpuSampler gpuSampler2 = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
        RenderPass renderPass = commandEncoder.createRenderPass(() -> "client:glass_vapor", framebuffer.getColorAttachmentView(), OptionalInt.empty());

        try {
            renderPass.setPipeline(RENDER_PIPELINE);
            renderPass.setVertexBuffer(0, this.buffer2);
            renderPass.bindTexture("Scene", this.textureView, gpuSampler);
            renderPass.bindTexture("DepthSampler", this.textureView2, gpuSampler2);
            renderPass.setUniform("Vapor", this.buffer);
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
