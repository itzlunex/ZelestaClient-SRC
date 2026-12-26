package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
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
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class GrayscalePipeline {
    private static final Identifier IDENTIFIER = Identifier.of("client", "pipeline/grayscale");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "core/grayscale");
    private static final Identifier IDENTIFIER_3 = Identifier.of("client", "core/grayscale");
    private static final Vector3f VECTOR3F = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static final Vector4f VECTOR4F = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final float FLOAT_VALUE = 2.0F;
    private static final int INT_VALUE = 16;
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(IDENTIFIER)
            .withVertexShader(IDENTIFIER_2)
            .withFragmentShader(IDENTIFIER_3)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("GrayscaleData", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private GpuBuffer gpuBuffer;
    private GpuBuffer gpuBuffer2;
    private GpuTexture gpuTexture;
    private GpuTextureView gpuTextureView;
    private ByteBuffer byteBuffer;
    private int intValue;
    private int intValue2;
    private boolean flag;

    public void close() {
        if (this.gpuTextureView != null) {
            this.gpuTextureView.close();
            this.gpuTextureView = null;
        }

        if (this.gpuTexture != null) {
            this.gpuTexture.close();
            this.gpuTexture = null;
        }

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

        this.intValue = 0;
        this.intValue2 = 0;
        this.flag = false;
    }

    public void draw(float var1) {
        if (!(var1 <= 0.01F)) {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            if (minecraftclient != null && minecraftclient.getFramebuffer() != null && minecraftclient.getFramebuffer().getColorAttachment() != null) {
                this.priv_yrx();
                int i = minecraftclient.getFramebuffer().textureWidth;
                int j = minecraftclient.getFramebuffer().textureHeight;
                if (i > 0 && j > 0) {
                    this.priv_aarx(i, j);
                    Batch2D.flushPending();
                    this.byteBuffer.clear();
                    this.byteBuffer.putFloat((float)minecraftclient.getWindow().getFramebufferWidth() / 2.0F);
                    this.byteBuffer.putFloat((float)minecraftclient.getWindow().getFramebufferHeight() / 2.0F);
                    this.byteBuffer.putFloat(2.0F);
                    this.byteBuffer.putFloat(Math.max(0.0F, Math.min(1.0F, var1)));
                    this.byteBuffer.flip();
                    CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
                    commandencoder.copyTextureToTexture(minecraftclient.getFramebuffer().getColorAttachment(), this.gpuTexture, 0, 0, 0, 0, 0, i, j);
                    commandencoder.writeToBuffer(this.gpuBuffer.slice(), this.byteBuffer);
                    GpuBufferSlice gpubufferslice = RenderSystem.getDynamicUniforms()
                        .write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
                    GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
                    RenderPass renderpass = commandencoder.createRenderPass(
                        () -> "client:grayscale_pass",
                        minecraftclient.getFramebuffer().getColorAttachmentView(),
                        OptionalInt.empty(),
                        minecraftclient.getFramebuffer().getDepthAttachmentView(),
                        OptionalDouble.empty()
                    );

                    try {
                        RenderStateGuard.apply(renderpass);
                        renderpass.setPipeline(RENDER_PIPELINE);
                        renderpass.setVertexBuffer(0, this.gpuBuffer2);
                        renderpass.bindTexture("Sampler0", this.gpuTextureView, gpusampler);
                        RenderSystem.bindDefaultUniforms(renderpass);
                        renderpass.setUniform("DynamicTransforms", gpubufferslice);
                        renderpass.setUniform("GrayscaleData", this.gpuBuffer);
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

    private void priv_aarx(int var1, int var2) {
        if (this.gpuTexture == null || var1 != this.intValue || var2 != this.intValue2) {
            if (this.gpuTextureView != null) {
                this.gpuTextureView.close();
                this.gpuTextureView = null;
            }

            if (this.gpuTexture != null) {
                this.gpuTexture.close();
                this.gpuTexture = null;
            }

            this.gpuTexture = RenderSystem.getDevice().createTexture(() -> "client:grayscale_scene", 5, TextureFormat.RGBA8, var1, var2, 1, 1);
            this.gpuTextureView = RenderSystem.getDevice().createTextureView(this.gpuTexture);
            this.intValue = var1;
            this.intValue2 = var2;
        }
    }

    private void priv_yrx() {
        if (!this.flag) {
            this.byteBuffer = MemoryUtil.memAlloc(16);
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
            bytebuffer.putInt(0);
            bytebuffer.flip();
            this.gpuBuffer2 = RenderSystem.getDevice().createBuffer(() -> "client:grayscale_dummy_vertex", 32, bytebuffer);
            MemoryUtil.memFree(bytebuffer);
            this.gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:grayscale_uniform", 136, 16L);
            this.flag = true;
        }
    }
}
