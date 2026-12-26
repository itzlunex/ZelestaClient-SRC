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
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class KawaseBlurDown {
    private static final Identifier IDENTIFIER = Identifier.of("client", "pipeline/kawase_down");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "core/kawase_down");
    private static final Identifier IDENTIFIER_3 = Identifier.of("client", "core/kawase_down");
    private static final Identifier IDENTIFIER_4 = Identifier.of("client", "pipeline/kawase_up");
    private static final Identifier IDENTIFIER_5 = Identifier.of("client", "core/kawase_up");
    private static final Identifier IDENTIFIER_6 = Identifier.of("client", "core/kawase_up");
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(IDENTIFIER)
            .withVertexShader(IDENTIFIER_2)
            .withFragmentShader(IDENTIFIER_3)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("KawaseData", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(IDENTIFIER_4)
            .withVertexShader(IDENTIFIER_5)
            .withFragmentShader(IDENTIFIER_6)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("KawaseData", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final Vector4f VECTOR4F = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final Vector3f VECTOR3F = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static final int INT_VALUE = 8;
    private static final int INT_VALUE_2 = 17;
    private static final int INT_VALUE_3 = 16;
    private GpuBuffer[] gpuBuffers;
    private GpuBuffer gpuBuffer;
    private ByteBuffer byteBuffer;
    private GpuTexture[] gpuTextures;
    private GpuTextureView[] gpuTextureViews;
    private GpuTexture[] gpuTextures2;
    private GpuTextureView[] gpuTextureViews2;
    private int[] intValues;
    private int[] intValues2;
    private int[] intValues3;
    private int[] intValues4;
    private GpuTexture gpuTexture;
    private GpuTextureView gpuTextureView;
    private int intValue = 0;
    private int intValue2 = 0;
    private boolean flag = false;

    private void priv_osc() {
        if (this.gpuTextureView != null) {
            this.gpuTextureView.close();
            this.gpuTextureView = null;
        }

        if (this.gpuTexture != null) {
            this.gpuTexture.close();
            this.gpuTexture = null;
        }

        if (this.gpuTextureViews != null) {
            for (int i = 0; i < 8; i++) {
                if (this.gpuTextureViews[i] != null) {
                    this.gpuTextureViews[i].close();
                    this.gpuTextureViews[i] = null;
                }

                if (this.gpuTextures[i] != null) {
                    this.gpuTextures[i].close();
                    this.gpuTextures[i] = null;
                }

                if (this.gpuTextureViews2[i] != null) {
                    this.gpuTextureViews2[i].close();
                    this.gpuTextureViews2[i] = null;
                }

                if (this.gpuTextures2[i] != null) {
                    this.gpuTextures2[i].close();
                    this.gpuTextures2[i] = null;
                }
            }
        }
    }

    private void priv_gsc(CommandEncoder var1, GpuBuffer var2, int var3, int var4, float var5) {
        this.byteBuffer.clear();
        this.byteBuffer.putFloat((float)var3);
        this.byteBuffer.putFloat((float)var4);
        this.byteBuffer.putFloat(var5);
        this.byteBuffer.putFloat(0.0F);
        this.byteBuffer.flip();
        var1.writeToBuffer(var2.slice(), this.byteBuffer);
    }

    private void priv_usc() {
        if (!this.flag) {
            this.byteBuffer = MemoryUtil.memAlloc(16);
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
            bytebuffer.putInt(0);
            bytebuffer.flip();
            this.gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "minecraft:kawase_dummy_vertex", 32, bytebuffer);
            MemoryUtil.memFree(bytebuffer);
            this.gpuBuffers = new GpuBuffer[17];

            for (int i = 0; i < 17; i++) {
                int j = i;
                this.gpuBuffers[i] = RenderSystem.getDevice().createBuffer(() -> "minecraft:kawase_uniform_" + j, 136, 16L);
            }

            this.gpuTextures = new GpuTexture[8];
            this.gpuTextureViews = new GpuTextureView[8];
            this.gpuTextures2 = new GpuTexture[8];
            this.gpuTextureViews2 = new GpuTextureView[8];
            this.intValues = new int[8];
            this.intValues2 = new int[8];
            this.intValues3 = new int[8];
            this.intValues4 = new int[8];
            this.flag = true;
        }
    }

    private void priv_vsc(int var1, int var2) {
        if (var1 != this.intValue || var2 != this.intValue2) {
            this.priv_osc();
            this.gpuTexture = RenderSystem.getDevice().createTexture(() -> "minecraft:kawase_final", 13, TextureFormat.RGBA8, var1, var2, 1, 1);
            this.gpuTextureView = RenderSystem.getDevice().createTextureView(this.gpuTexture);
            int i = var1;
            int j = var2;

            for (int k = 0; k < 8; k++) {
                i = Math.max(1, i / 2);
                j = Math.max(1, j / 2);
                int l = k;
                this.intValues[k] = i;
                this.intValues2[k] = j;
                this.intValues3[k] = i;
                this.intValues4[k] = j;
                this.gpuTextures[k] = RenderSystem.getDevice().createTexture(() -> "minecraft:kawase_down_" + l, 13, TextureFormat.RGBA8, i, j, 1, 1);
                this.gpuTextureViews[k] = RenderSystem.getDevice().createTextureView(this.gpuTextures[k]);
                this.gpuTextures2[k] = RenderSystem.getDevice().createTexture(() -> "minecraft:kawase_up_" + l, 13, TextureFormat.RGBA8, i, j, 1, 1);
                this.gpuTextureViews2[k] = RenderSystem.getDevice().createTextureView(this.gpuTextures2[k]);
            }

            this.intValue = var1;
            this.intValue2 = var2;
        }
    }

    public void close() {
        this.priv_osc();
        if (this.gpuBuffers != null) {
            for (GpuBuffer gpubuffer : this.gpuBuffers) {
                if (gpubuffer != null) {
                    gpubuffer.close();
                }
            }

            this.gpuBuffers = null;
        }

        if (this.gpuBuffer != null) {
            this.gpuBuffer.close();
            this.gpuBuffer = null;
        }

        if (this.byteBuffer != null) {
            MemoryUtil.memFree(this.byteBuffer);
            this.byteBuffer = null;
        }

        this.flag = false;
    }

    public GpuTextureView blur(GpuTexture var1, GpuTextureView var2, int var3, int var4, int var5, float var6) {
        if (var1 == null || var2 == null) {
            return null;
        } else if (!var1.isClosed() && !var2.isClosed()) {
            this.priv_usc();
            this.priv_vsc(var3, var4);
            var5 = Math.min(Math.max(var5, 1), 8);
            CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
            GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
            GpuBufferSlice gpubufferslice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
            GpuTextureView gputextureview = var2;
            int i = var3;
            int j = var4;
            int k = 0;

            for (int l = 0; l < var5; l++) {
                GpuBuffer gpubuffer = this.gpuBuffers[k++];
                this.priv_gsc(commandencoder, gpubuffer, i, j, var6);
                final int passIdx = l;
                RenderPass renderpass = commandencoder.createRenderPass(() -> "minecraft:kawase_down_" + passIdx, this.gpuTextureViews[l], OptionalInt.empty());

                try {
                    renderpass.setPipeline(RENDER_PIPELINE);
                    renderpass.setVertexBuffer(0, this.gpuBuffer);
                    renderpass.bindTexture("Sampler0", gputextureview, gpusampler);
                    RenderSystem.bindDefaultUniforms(renderpass);
                    renderpass.setUniform("DynamicTransforms", gpubufferslice);
                    renderpass.setUniform("KawaseData", gpubuffer);
                    renderpass.draw(0, 6);
                } catch (Throwable var25) {
                    if (renderpass != null) {
                        try {
                            renderpass.close();
                        } catch (Throwable var22) {
                            var25.addSuppressed(var22);
                        }
                    }

                    throw var25;
                }

                if (renderpass != null) {
                    renderpass.close();
                }

                gputextureview = this.gpuTextureViews[l];
                i = this.intValues[l];
                j = this.intValues2[l];
            }

            for (int j1 = var5 - 1; j1 >= 0; j1--) {
                GpuBuffer gpubuffer2 = this.gpuBuffers[k++];
                this.priv_gsc(commandencoder, gpubuffer2, i, j, var6);
                int i1 = j1;
                RenderPass renderpass2 = commandencoder.createRenderPass(() -> "minecraft:kawase_up_" + i1, this.gpuTextureViews2[i1], OptionalInt.empty());

                try {
                    renderpass2.setPipeline(RENDER_PIPELINE_2);
                    renderpass2.setVertexBuffer(0, this.gpuBuffer);
                    renderpass2.bindTexture("Sampler0", gputextureview, gpusampler);
                    RenderSystem.bindDefaultUniforms(renderpass2);
                    renderpass2.setUniform("DynamicTransforms", gpubufferslice);
                    renderpass2.setUniform("KawaseData", gpubuffer2);
                    renderpass2.draw(0, 6);
                } catch (Throwable var24) {
                    if (renderpass2 != null) {
                        try {
                            renderpass2.close();
                        } catch (Throwable var21) {
                            var24.addSuppressed(var21);
                        }
                    }

                    throw var24;
                }

                if (renderpass2 != null) {
                    renderpass2.close();
                }

                gputextureview = this.gpuTextureViews2[j1];
                i = this.intValues3[j1];
                j = this.intValues4[j1];
            }

            GpuBuffer gpubuffer1 = this.gpuBuffers[k];
            this.priv_gsc(commandencoder, gpubuffer1, i, j, var6);
            RenderPass renderpass1 = commandencoder.createRenderPass(() -> "minecraft:kawase_final", this.gpuTextureView, OptionalInt.empty());

            try {
                renderpass1.setPipeline(RENDER_PIPELINE_2);
                renderpass1.setVertexBuffer(0, this.gpuBuffer);
                renderpass1.bindTexture("Sampler0", gputextureview, gpusampler);
                RenderSystem.bindDefaultUniforms(renderpass1);
                renderpass1.setUniform("DynamicTransforms", gpubufferslice);
                renderpass1.setUniform("KawaseData", gpubuffer1);
                renderpass1.draw(0, 6);
            } catch (Throwable var23) {
                if (renderpass1 != null) {
                    try {
                        renderpass1.close();
                    } catch (Throwable var20) {
                        var23.addSuppressed(var20);
                    }
                }

                throw var23;
            }

            if (renderpass1 != null) {
                renderpass1.close();
            }

            return this.gpuTextureView;
        } else {
            return null;
        }
    }
}
