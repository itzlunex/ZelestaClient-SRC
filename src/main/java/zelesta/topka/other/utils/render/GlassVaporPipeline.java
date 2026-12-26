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
                this.priv_oru(var1, var2);
            } catch (Throwable var4) {
                this.flag = true;
                this.close();
            }
        }
    }

    public void close() {
        this.priv_pru();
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

    private void priv_gru() {
        if (this.byteBuffer == null) {
            this.byteBuffer = MemoryUtil.memAlloc(15424);
            this.gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:glass_vapor_uniform", 136, 15424L);
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
            bytebuffer.putInt(0).flip();
            this.gpuBuffer2 = RenderSystem.getDevice().createBuffer(() -> "client:glass_vapor_dummy_vertex", 32, bytebuffer);
            MemoryUtil.memFree(bytebuffer);
        }
    }

    private void priv_fru(int var1, int var2) {
        if (this.gpuTexture == null || this.intValue != var1 || this.intValue2 != var2) {
            this.priv_pru();
            this.gpuTexture = RenderSystem.getDevice().createTexture(() -> "client:glass_vapor_scene", 13, TextureFormat.RGBA8, var1, var2, 1, 1);
            this.gpuTextureView = RenderSystem.getDevice().createTextureView(this.gpuTexture);
            this.gpuTexture2 = RenderSystem.getDevice().createTexture(() -> "client:glass_vapor_depth", 13, TextureFormat.DEPTH32, var1, var2, 1, 1);
            this.gpuTextureView2 = RenderSystem.getDevice().createTextureView(this.gpuTexture2);
            this.intValue = var1;
            this.intValue2 = var2;
        }
    }

    private void priv_pru() {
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

    private void priv_oru(Framebuffer var1, float[] var2) {
        this.priv_gru();
        this.priv_fru(var1.textureWidth, var1.textureHeight);
        CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
        commandencoder.copyTextureToTexture(var1.getColorAttachment(), this.gpuTexture, 0, 0, 0, 0, 0, var1.textureWidth, var1.textureHeight);
        commandencoder.copyTextureToTexture(var1.getDepthAttachment(), this.gpuTexture2, 0, 0, 0, 0, 0, var1.textureWidth, var1.textureHeight);
        this.byteBuffer.clear();

        for (int i = 0; i < 3856; i++) {
            this.byteBuffer.putFloat(i < var2.length ? var2[i] : 0.0F);
        }

        this.byteBuffer.flip();
        commandencoder.writeToBuffer(this.gpuBuffer.slice(0L, (long)this.byteBuffer.remaining()), this.byteBuffer);
        GpuSampler gpusampler1 = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
        GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
        RenderPass renderpass = commandencoder.createRenderPass(() -> "client:glass_vapor", var1.getColorAttachmentView(), OptionalInt.empty());

        try {
            renderpass.setPipeline(RENDER_PIPELINE);
            renderpass.setVertexBuffer(0, this.gpuBuffer2);
            renderpass.bindTexture("Scene", this.gpuTextureView, gpusampler1);
            renderpass.bindTexture("DepthSampler", this.gpuTextureView2, gpusampler);
            renderpass.setUniform("Vapor", this.gpuBuffer);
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
}
