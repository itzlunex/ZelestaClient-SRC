package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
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
public final class JumpDecalPipeline {
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[0])
            .withLocation(Identifier.of("client", "pipeline/jump_decal"))
            .withVertexShader(Identifier.of("client", "core/jump_decal"))
            .withFragmentShader(Identifier.of("client", "core/jump_decal"))
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("JumpDecal", UniformType.UNIFORM_BUFFER)
            .withSampler("Scene")
            .withSampler("DepthSampler")
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    public static final int MAX_DECALS = 24;
    public static final int FLOAT_COUNT = 408;
    private static final int INT_VALUE = 1632;
    private GpuBuffer gpuBuffer;
    private GpuBuffer gpuBuffer2;
    private GpuTexture gpuTexture;
    private GpuTextureView gpuTextureView;
    private GpuTexture gpuTexture2;
    private GpuTextureView gpuTextureView2;
    private ByteBuffer byteBuffer;
    private int intValue = -1;
    private int intValue2 = -1;
    private boolean flag;

    private void priv_ssb(int var1, int var2) {
        if (this.gpuTexture == null || this.intValue != var1 || this.intValue2 != var2) {
            this.priv_xsb();
            this.gpuTexture = RenderSystem.getDevice().createTexture(() -> "client:jump_decal_scene", 13, TextureFormat.RGBA8, var1, var2, 1, 1);
            this.gpuTextureView = RenderSystem.getDevice().createTextureView(this.gpuTexture);
            this.gpuTexture2 = RenderSystem.getDevice().createTexture(() -> "client:jump_decal_depth", 13, TextureFormat.DEPTH32, var1, var2, 1, 1);
            this.gpuTextureView2 = RenderSystem.getDevice().createTextureView(this.gpuTexture2);
            this.intValue = var1;
            this.intValue2 = var2;
        }
    }

    private void priv_rsb(Framebuffer var1, float[] var2) {
        this.priv_zsb();
        this.priv_ssb(var1.textureWidth, var1.textureHeight);
        CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
        commandencoder.copyTextureToTexture(var1.getColorAttachment(), this.gpuTexture, 0, 0, 0, 0, 0, var1.textureWidth, var1.textureHeight);
        commandencoder.copyTextureToTexture(var1.getDepthAttachment(), this.gpuTexture2, 0, 0, 0, 0, 0, var1.textureWidth, var1.textureHeight);
        this.byteBuffer.clear();

        for (int i = 0; i < 408; i++) {
            this.byteBuffer.putFloat(i < var2.length ? var2[i] : 0.0F);
        }

        this.byteBuffer.flip();
        commandencoder.writeToBuffer(this.gpuBuffer.slice(0L, (long)this.byteBuffer.remaining()), this.byteBuffer);
        GpuSampler gpusampler1 = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
        GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
        RenderPass renderpass = commandencoder.createRenderPass(() -> "client:jump_decal", var1.getColorAttachmentView(), OptionalInt.empty());

        try {
            renderpass.setPipeline(RENDER_PIPELINE);
            renderpass.setVertexBuffer(0, this.gpuBuffer2);
            renderpass.bindTexture("Scene", this.gpuTextureView, gpusampler1);
            renderpass.bindTexture("DepthSampler", this.gpuTextureView2, gpusampler);
            renderpass.setUniform("JumpDecal", this.gpuBuffer);
            renderpass.draw(0, 6);
        } catch (Throwable var10) {
            if (renderpass != null) {
                try {
                    renderpass.close();
                } catch (Throwable var9) {
                    var10.addSuppressed(var9);
                }
            }

            throw var10;
        }

        if (renderpass != null) {
            renderpass.close();
        }
    }

    private void priv_zsb() {
        if (this.byteBuffer == null) {
            this.byteBuffer = MemoryUtil.memAlloc(1632);
            this.gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:jump_decal_uniform", 136, 1632L);
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
            bytebuffer.putInt(0).flip();
            this.gpuBuffer2 = RenderSystem.getDevice().createBuffer(() -> "client:jump_decal_dummy_vertex", 32, bytebuffer);
            MemoryUtil.memFree(bytebuffer);
        }
    }

    private void priv_xsb() {
        if (this.gpuTextureView != null) {
            this.gpuTextureView.close();
            this.gpuTextureView = null;
        }

        if (this.gpuTexture != null) {
            this.gpuTexture.close();
            this.gpuTexture = null;
        }

        if (this.gpuTextureView2 != null) {
            this.gpuTextureView2.close();
            this.gpuTextureView2 = null;
        }

        if (this.gpuTexture2 != null) {
            this.gpuTexture2.close();
            this.gpuTexture2 = null;
        }

        this.intValue = -1;
        this.intValue2 = -1;
    }

    public void reset() {
        this.close();
        this.flag = false;
    }

    public void apply(Framebuffer var1, float[] var2) {
        if (!this.flag
            && var1 != null
            && var1.getColorAttachment() != null
            && var1.getColorAttachmentView() != null
            && var1.getDepthAttachment() != null
            && var1.textureWidth > 0
            && var1.textureHeight > 0) {
            try {
                this.priv_rsb(var1, var2);
            } catch (Throwable var4) {
                this.flag = true;
                this.close();
            }
        }
    }

    public void close() {
        this.priv_xsb();
        if (this.gpuBuffer != null) {
            this.gpuBuffer.close();
            this.gpuBuffer = null;
        }

        if (this.gpuBuffer2 != null) {
            this.gpuBuffer2.close();
            this.gpuBuffer2 = null;
        }

        if (this.byteBuffer != null) {
            MemoryUtil.memFree(this.byteBuffer);
            this.byteBuffer = null;
        }
    }
}
