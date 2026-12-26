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
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(priv_hsz("wet_world_trace").build());
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(priv_hsz("wet_world").withSampler("Reflection").build());
    private static final GpuBuffer[] GPU_BUFFERS = new GpuBuffer[4];
    private static int intValue;
    private static GpuBuffer gpuBuffer;
    private static ByteBuffer byteBuffer;
    private static GpuTexture gpuTexture;
    private static GpuTextureView gpuTextureView;
    private static GpuTexture gpuTexture2;
    private static GpuTextureView gpuTextureView2;
    private static int intValue2;
    private static int intValue3;
    private static int intValue4;

    private WetWorldRenderer() {
    }

    public static void render(WetWorldRenderer.Inner_mw var0) {
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        if (framebuffer != null
            && framebuffer.getColorAttachment() != null
            && framebuffer.getColorAttachmentView() != null
            && framebuffer.getDepthAttachmentView() != null
            && framebuffer.textureWidth > 0
            && framebuffer.textureHeight > 0) {
            priv_zsz();
            priv_xsz(framebuffer.textureWidth, framebuffer.textureHeight, var0.quality.intValue);
            priv_dsz(var0);
            GpuBuffer gpubuffer = priv_ssz();
            CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
            commandencoder.copyTextureToTexture(framebuffer.getColorAttachment(), gpuTexture, 0, 0, 0, 0, 0, intValue2, intValue3);
            commandencoder.writeToBuffer(gpubuffer.slice(), byteBuffer);
            GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
            GpuSampler gpusampler1 = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
            RenderPass renderpass = commandencoder.createRenderPass(() -> "client:wet_world_trace", gpuTextureView2, OptionalInt.empty());

            try {
                priv_ksz(renderpass, RENDER_PIPELINE, gpubuffer, framebuffer.getDepthAttachmentView(), gpusampler, gpusampler1);
            } catch (Throwable var12) {
                if (renderpass != null) {
                    try {
                        renderpass.close();
                    } catch (Throwable var10) {
                        var12.addSuppressed(var10);
                    }
                }

                throw var12;
            }

            if (renderpass != null) {
                renderpass.close();
            }

            renderpass = commandencoder.createRenderPass(() -> "client:wet_world", framebuffer.getColorAttachmentView(), OptionalInt.empty());

            try {
                renderpass.bindTexture("Reflection", gpuTextureView2, gpusampler1);
                priv_ksz(renderpass, RENDER_PIPELINE_2, gpubuffer, framebuffer.getDepthAttachmentView(), gpusampler, gpusampler1);
            } catch (Throwable var11) {
                if (renderpass != null) {
                    try {
                        renderpass.close();
                    } catch (Throwable var9) {
                        var11.addSuppressed(var9);
                    }
                }

                throw var11;
            }

            if (renderpass != null) {
                renderpass.close();
            }
        }
    }

    private static void priv_ksz(RenderPass var0, RenderPipeline var1, GpuBuffer var2, GpuTextureView var3, GpuSampler var4, GpuSampler var5) {
        var0.setPipeline(var1);
        var0.setVertexBuffer(0, gpuBuffer);
        var0.bindTexture("Scene", gpuTextureView, var4);
        var0.bindTexture("DepthSampler", var3, var5);
        var0.setUniform("WetWorld", var2);
        var0.draw(0, 6);
    }

    private static Builder priv_hsz(String var0) {
        return RenderPipeline.builder(new Snippet[0])
            .withLocation(Identifier.of("client", "pipeline/" + var0))
            .withVertexShader(Identifier.of("client", "core/fog_blur"))
            .withFragmentShader(Identifier.of("client", "core/" + var0))
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("WetWorld", UniformType.UNIFORM_BUFFER)
            .withSampler("Scene")
            .withSampler("DepthSampler")
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false);
    }

    private static void priv_xsz(int var0, int var1, int var2) {
        if (gpuTexture == null || intValue2 != var0 || intValue3 != var1 || intValue4 != var2) {
            releaseTextures();
            gpuTexture = RenderSystem.getDevice().createTexture(() -> "client:wet_world_scene", 5, TextureFormat.RGBA8, var0, var1, 1, 1);
            gpuTextureView = RenderSystem.getDevice().createTextureView(gpuTexture);
            gpuTexture2 = RenderSystem.getDevice()
                .createTexture(() -> "client:wet_world_reflection", 12, TextureFormat.RGBA8, Math.max(1, var0 / var2), Math.max(1, var1 / var2), 1, 1);
            gpuTextureView2 = RenderSystem.getDevice().createTextureView(gpuTexture2);
            intValue2 = var0;
            intValue3 = var1;
            intValue4 = var2;
        }
    }

    private static GpuBuffer priv_ssz() {
        intValue = (intValue + 1) % 4;
        return GPU_BUFFERS[intValue];
    }

    private static void priv_dsz(WetWorldRenderer.Inner_mw var0) {
        byteBuffer.clear();
        priv_qsz(var0.inverseProjection);
        priv_qsz(var0.projection);
        priv_qsz(var0.viewRotation);
        priv_rsz(var0.camera);
        byteBuffer.putFloat((float)intValue2).putFloat((float)intValue3).putFloat((float)gpuTexture2.getWidth(0)).putFloat((float)gpuTexture2.getHeight(0));
        priv_rsz(var0.surface);
        byteBuffer.putFloat((float)var0.quality.intValue2)
            .putFloat((float)var0.quality.intValue3)
            .putFloat(var0.quality.flag ? 1.0F : 0.0F)
            .putFloat(var0.ripples ? 1.0F : 0.0F);
        priv_rsz(var0.fog);
        priv_rsz(var0.horizon);
        priv_rsz(var0.zenith);
        priv_rsz(var0.sunDirection);
        priv_rsz(var0.sunColor);
        byteBuffer.flip();
    }

    private static void priv_qsz(Matrix4f var0) {
        var0.get(byteBuffer.position(), byteBuffer);
        byteBuffer.position(byteBuffer.position() + 64);
    }

    private static void priv_zsz() {
        if (byteBuffer == null) {
            byteBuffer = MemoryUtil.memAlloc(336);
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
            bytebuffer.putInt(0).flip();
            gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:wet_world_dummy_vertex", 32, bytebuffer);
            MemoryUtil.memFree(bytebuffer);

            for (int i = 0; i < 4; i++) {
                GPU_BUFFERS[i] = RenderSystem.getDevice().createBuffer(() -> "client:wet_world_uniform", 136, 336L);
            }
        }
    }

    private static void priv_rsz(Vector4f var0) {
        byteBuffer.putFloat(var0.x).putFloat(var0.y).putFloat(var0.z).putFloat(var0.w);
    }

    public static void releaseTextures() {
        if (gpuTexture != null) {
            gpuTextureView.close();
            gpuTexture.close();
            gpuTextureView2.close();
            gpuTexture2.close();
            gpuTextureView = null;
            gpuTexture = null;
            gpuTextureView2 = null;
            gpuTexture2 = null;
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
        public WetWorldRenderer.Quality quality = WetWorldRenderer.Quality.HIGH;
        public boolean ripples;
    }

    @Environment(EnvType.CLIENT)
    public static enum Quality {
        LOW(3, 26, 3, false),
        MEDIUM(2, 38, 4, false),
        HIGH(2, 64, 4, true),
        ULTRA(1, 96, 5, true);

        private final int intValue;
        private final int intValue2;
        private final int intValue3;
        private final boolean flag;

        private Quality(int var3, int var4, int var5, boolean var6) {
            this.intValue = var3;
            this.intValue2 = var4;
            this.intValue3 = var5;
            this.flag = var6;
        }
    }
}
