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
    private static final RenderPipeline RENDER_PIPELINE = priv_arl("fog_mask")
        .withUniform("FogPost", UniformType.UNIFORM_BUFFER)
        .withUniform("FogStep", UniformType.UNIFORM_BUFFER)
        .withSampler("Scene")
        .withSampler("DepthSampler")
        .build();
    private static final RenderPipeline RENDER_PIPELINE_2 = priv_arl("fog_gauss").withUniform("FogStep", UniformType.UNIFORM_BUFFER).withSampler("Source").build();
    private static final RenderPipeline RENDER_PIPELINE_3 = priv_arl("fog_composite")
        .withUniform("FogPost", UniformType.UNIFORM_BUFFER)
        .withSampler("Scene")
        .withSampler("DepthSampler")
        .withSampler("LightSampler")
        .withSampler("HeavySampler")
        .build();
    private final GpuBuffer[] gpuBuffers = new GpuBuffer[8];
    private GpuBuffer gpuBuffer;
    private GpuBuffer gpuBuffer2;
    private ByteBuffer byteBuffer;
    private ByteBuffer byteBuffer2;
    private GpuTexture gpuTexture;
    private GpuTextureView gpuTextureView;
    private GpuTexture gpuTexture2;
    private GpuTextureView gpuTextureView2;
    private final GpuTexture[] gpuTextures = new GpuTexture[4];
    private final GpuTextureView[] gpuTextureViews = new GpuTextureView[4];
    private int intValue = -1;
    private int intValue2 = -1;
    private int intValue3;
    private boolean flag;

    private void priv_hrl(int var1, int var2) {
        if (this.gpuTexture == null || this.intValue != var1 || this.intValue2 != var2) {
            this.priv_drl();
            byte b0 = 13;
            this.gpuTexture = RenderSystem.getDevice().createTexture(() -> "client:fog_post_scene", b0, TextureFormat.RGBA8, var1, var2, 1, 1);
            this.gpuTextureView = RenderSystem.getDevice().createTextureView(this.gpuTexture);
            this.gpuTexture2 = RenderSystem.getDevice().createTexture(() -> "client:fog_post_depth", b0, TextureFormat.DEPTH32, var1, var2, 1, 1);
            this.gpuTextureView2 = RenderSystem.getDevice().createTextureView(this.gpuTexture2);
            byte b1 = 12;

            for (int i = 0; i < 4; i++) {
                int j = i < 2 ? 2 : 4;
                int k = i;
                this.gpuTextures[i] = RenderSystem.getDevice()
                    .createTexture(() -> "client:fog_post_level_" + k, b1, TextureFormat.RGBA8, Math.max(1, var1 / j), Math.max(1, var2 / j), 1, 1);
                this.gpuTextureViews[i] = RenderSystem.getDevice().createTextureView(this.gpuTextures[i]);
            }

            this.intValue = var1;
            this.intValue2 = var2;
        }
    }

    private void priv_brl(Framebuffer var1, float[] var2, float var3) {
        int i = var1.textureWidth;
        int j = var1.textureHeight;
        this.priv_jrl();
        this.priv_hrl(i, j);
        CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
        commandencoder.copyTextureToTexture(var1.getColorAttachment(), this.gpuTexture, 0, 0, 0, 0, 0, i, j);
        commandencoder.copyTextureToTexture(var1.getDepthAttachment(), this.gpuTexture2, 0, 0, 0, 0, 0, i, j);
        this.byteBuffer.clear();

        for (int k = 0; k < 44; k++) {
            this.byteBuffer.putFloat(k < var2.length ? var2[k] : 0.0F);
        }

        this.byteBuffer.flip();
        commandencoder.writeToBuffer(this.gpuBuffer.slice(), this.byteBuffer);
        int l1 = Math.max(1, i / 2);
        int l = Math.max(1, j / 2);
        int i1 = Math.max(1, i / 4);
        int j1 = Math.max(1, j / 4);
        float f = Math.clamp(var3 * 0.35F, 0.5F, 7.0F);
        int k1 = var3 >= 14.0F ? 2 : (var3 >= 8.0F ? 1 : 0);
        GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
        GpuSampler gpusampler1 = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
        this.intValue3 = 0;
        GpuBuffer gpubuffer = this.priv_crl(commandencoder, f / (float)l1, 0.0F);
        RenderPass renderpass = commandencoder.createRenderPass(() -> "client:fog_mask", this.gpuTextureViews[0], OptionalInt.empty());

        try {
            renderpass.setPipeline(RENDER_PIPELINE);
            renderpass.setVertexBuffer(0, this.gpuBuffer2);
            renderpass.bindTexture("Scene", this.gpuTextureView, gpusampler);
            renderpass.bindTexture("DepthSampler", this.gpuTextureView2, gpusampler1);
            renderpass.setUniform("FogPost", this.gpuBuffer);
            renderpass.setUniform("FogStep", gpubuffer);
            renderpass.draw(0, 6);
        } catch (Throwable var22) {
            if (renderpass != null) {
                try {
                    renderpass.close();
                } catch (Throwable var20) {
                    var22.addSuppressed(var20);
                }
            }

            throw var22;
        }

        if (renderpass != null) {
            renderpass.close();
        }

        this.priv_trl(commandencoder, gpusampler, 0, 1, 0.0F, f / (float)l);
        this.priv_trl(commandencoder, gpusampler, 1, 2, f / (float)i1, 0.0F);
        this.priv_trl(commandencoder, gpusampler, 2, 3, 0.0F, f / (float)j1);

        for (int i2 = 0; i2 < k1; i2++) {
            this.priv_trl(commandencoder, gpusampler, 3, 2, f / (float)i1, 0.0F);
            this.priv_trl(commandencoder, gpusampler, 2, 3, 0.0F, f / (float)j1);
        }

        renderpass = commandencoder.createRenderPass(() -> "client:fog_composite", var1.getColorAttachmentView(), OptionalInt.empty());

        try {
            renderpass.setPipeline(RENDER_PIPELINE_3);
            renderpass.setVertexBuffer(0, this.gpuBuffer2);
            renderpass.bindTexture("Scene", this.gpuTextureView, gpusampler1);
            renderpass.bindTexture("DepthSampler", this.gpuTextureView2, gpusampler1);
            renderpass.bindTexture("LightSampler", this.gpuTextureViews[1], gpusampler);
            renderpass.bindTexture("HeavySampler", this.gpuTextureViews[3], gpusampler);
            renderpass.setUniform("FogPost", this.gpuBuffer);
            renderpass.draw(0, 6);
        } catch (Throwable var21) {
            if (renderpass != null) {
                try {
                    renderpass.close();
                } catch (Throwable var19) {
                    var21.addSuppressed(var19);
                }
            }

            throw var21;
        }

        if (renderpass != null) {
            renderpass.close();
        }
    }

    private void priv_jrl() {
        if (this.byteBuffer == null) {
            this.byteBuffer = MemoryUtil.memAlloc(176);
            this.byteBuffer2 = MemoryUtil.memAlloc(16);
            this.gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:fog_post_uniform", 136, 176L);

            for (int i = 0; i < 8; i++) {
                this.gpuBuffers[i] = RenderSystem.getDevice().createBuffer(() -> "client:fog_step_uniform", 136, 16L);
            }

            ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
            bytebuffer.putInt(0).flip();
            this.gpuBuffer2 = RenderSystem.getDevice().createBuffer(() -> "client:fog_post_dummy_vertex", 32, bytebuffer);
            MemoryUtil.memFree(bytebuffer);
        }
    }

    private static Builder priv_arl(String var0) {
        return RenderPipeline.builder(new Snippet[0])
            .withLocation(Identifier.of("client", "pipeline/" + var0))
            .withVertexShader(Identifier.of("client", "core/fog_blur"))
            .withFragmentShader(Identifier.of("client", "core/" + var0))
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false);
    }

    private GpuBuffer priv_crl(CommandEncoder var1, float var2, float var3) {
        GpuBuffer gpubuffer = this.gpuBuffers[this.intValue3++];
        this.byteBuffer2.clear();
        this.byteBuffer2.putFloat(var2).putFloat(var3).putFloat(0.0F).putFloat(0.0F);
        this.byteBuffer2.flip();
        var1.writeToBuffer(gpubuffer.slice(), this.byteBuffer2);
        return gpubuffer;
    }

    private void priv_krl() {
        this.priv_drl();
        if (this.gpuBuffer != null) {
            this.gpuBuffer.close();
            this.gpuBuffer = null;
        }

        for (int i = 0; i < 8; i++) {
            if (this.gpuBuffers[i] != null) {
                this.gpuBuffers[i].close();
                this.gpuBuffers[i] = null;
            }
        }

        if (this.gpuBuffer2 != null) {
            this.gpuBuffer2.close();
            this.gpuBuffer2 = null;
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

    private void priv_trl(CommandEncoder var1, GpuSampler var2, int var3, int var4, float var5, float var6) {
        GpuBuffer gpubuffer = this.priv_crl(var1, var5, var6);
        RenderPass renderpass = var1.createRenderPass(() -> "client:fog_gauss", this.gpuTextureViews[var4], OptionalInt.empty());

        try {
            renderpass.setPipeline(RENDER_PIPELINE_2);
            renderpass.setVertexBuffer(0, this.gpuBuffer2);
            renderpass.bindTexture("Source", this.gpuTextureViews[var3], var2);
            renderpass.setUniform("FogStep", gpubuffer);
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

    private void priv_drl() {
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

        this.intValue = -1;
        this.intValue2 = -1;
    }

    public void reset() {
        this.priv_krl();
        this.flag = false;
    }

    public void apply(Framebuffer var1, float[] var2, float var3) {
        if (!this.flag
            && var1 != null
            && var1.getColorAttachment() != null
            && var1.getColorAttachmentView() != null
            && var1.getDepthAttachment() != null
            && var1.textureWidth > 0
            && var1.textureHeight > 0) {
            try {
                this.priv_brl(var1, var2, var3);
            } catch (Throwable var5) {
                this.flag = true;
                this.priv_krl();
            }
        }
    }

    static {
        RenderPipelines.register(RENDER_PIPELINE);
        RenderPipelines.register(RENDER_PIPELINE_2);
        RenderPipelines.register(RENDER_PIPELINE_3);
    }
}
