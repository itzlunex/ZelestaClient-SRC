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
    private static final Identifier KAWASE_DOWN = Identifier.of("client", "pipeline/kawase_down");
    private static final Identifier KAWASE_DOWN_2 = Identifier.of("client", "core/kawase_down");
    private static final Identifier KAWASE_DOWN_3 = Identifier.of("client", "core/kawase_down");
    private static final Identifier KAWASE_UP = Identifier.of("client", "pipeline/kawase_up");
    private static final Identifier KAWASE_UP_2 = Identifier.of("client", "core/kawase_up");
    private static final Identifier KAWASE_UP_3 = Identifier.of("client", "core/kawase_up");
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(KAWASE_DOWN)
            .withVertexShader(KAWASE_DOWN_2)
            .withFragmentShader(KAWASE_DOWN_3)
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
            .withLocation(KAWASE_UP)
            .withVertexShader(KAWASE_UP_2)
            .withFragmentShader(KAWASE_UP_3)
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
    private GpuBuffer buffer;
    private ByteBuffer byteBuffer;
    private GpuTexture[] gpuTextures;
    private GpuTextureView[] gpuTextureViews;
    private GpuTexture[] gpuTextures2;
    private GpuTextureView[] gpuTextureViews2;
    private int[] intValues;
    private int[] intValues2;
    private int[] intValues3;
    private int[] intValues4;
    private GpuTexture texture;
    private GpuTextureView textureView;
    private int textureWidth = 0;
    private int textureHeight = 0;
    private boolean flag = false;

    private void closeTextures() {
        if (this.textureView != null) {
            this.textureView.close();
            this.textureView = null;
        }

        if (this.texture != null) {
            this.texture.close();
            this.texture = null;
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

    private void writeUniforms(CommandEncoder commandEncoder, GpuBuffer gpuBuffer, int textureWidth, int textureHeight, float blurRadius) {
        this.byteBuffer.clear();
        this.byteBuffer.putFloat((float)textureWidth);
        this.byteBuffer.putFloat((float)textureHeight);
        this.byteBuffer.putFloat(blurRadius);
        this.byteBuffer.putFloat(0.0F);
        this.byteBuffer.flip();
        commandEncoder.writeToBuffer(gpuBuffer.slice(), this.byteBuffer);
    }

    private void ensureInitialized() {
        if (!this.flag) {
            this.byteBuffer = MemoryUtil.memAlloc(16);
            ByteBuffer buffer = MemoryUtil.memAlloc(4);
            buffer.putInt(0);
            buffer.flip();
            this.buffer = RenderSystem.getDevice().createBuffer(() -> "minecraft:kawase_dummy_vertex", 32, buffer);
            MemoryUtil.memFree(buffer);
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

    private void ensureTextures(int textureWidth, int textureHeight) {
        if (textureWidth != this.textureWidth || textureHeight != this.textureHeight) {
            this.closeTextures();
            this.texture = RenderSystem.getDevice().createTexture(() -> "minecraft:kawase_final", 13, TextureFormat.RGBA8, textureWidth, textureHeight, 1, 1);
            this.textureView = RenderSystem.getDevice().createTextureView(this.texture);
            int textureWidth2 = textureWidth;
            int textureHeight2 = textureHeight;

            for (int k = 0; k < 8; k++) {
                textureWidth2 = Math.max(1, textureWidth2 / 2);
                textureHeight2 = Math.max(1, textureHeight2 / 2);
                int l = k;
                this.intValues[k] = textureWidth2;
                this.intValues2[k] = textureHeight2;
                this.intValues3[k] = textureWidth2;
                this.intValues4[k] = textureHeight2;
                this.gpuTextures[k] = RenderSystem.getDevice().createTexture(() -> "minecraft:kawase_down_" + l, 13, TextureFormat.RGBA8, textureWidth2, textureHeight2, 1, 1);
                this.gpuTextureViews[k] = RenderSystem.getDevice().createTextureView(this.gpuTextures[k]);
                this.gpuTextures2[k] = RenderSystem.getDevice().createTexture(() -> "minecraft:kawase_up_" + l, 13, TextureFormat.RGBA8, textureWidth2, textureHeight2, 1, 1);
                this.gpuTextureViews2[k] = RenderSystem.getDevice().createTextureView(this.gpuTextures2[k]);
            }

            this.textureWidth = textureWidth;
            this.textureHeight = textureHeight;
        }
    }

    public void close() {
        this.closeTextures();
        if (this.gpuBuffers != null) {
            for (GpuBuffer gpuBuffer : this.gpuBuffers) {
                if (gpuBuffer != null) {
                    gpuBuffer.close();
                }
            }

            this.gpuBuffers = null;
        }

        if (this.buffer != null) {
            this.buffer.close();
            this.buffer = null;
        }

        if (this.byteBuffer != null) {
            MemoryUtil.memFree(this.byteBuffer);
            this.byteBuffer = null;
        }

        this.flag = false;
    }

    public GpuTextureView blur(GpuTexture texture, GpuTextureView gpuTextureView, int textureWidth, int textureHeight, int blurIterations, float blurRadius) {
        if (texture == null || gpuTextureView == null) {
            return null;
        } else if (!texture.isClosed() && !gpuTextureView.isClosed()) {
            this.ensureInitialized();
            this.ensureTextures(textureWidth, textureHeight);
            blurIterations = Math.min(Math.max(blurIterations, 1), 8);
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
            GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
            GpuTextureView gpuTextureView2 = gpuTextureView;
            int textureWidth2 = textureWidth;
            int textureHeight2 = textureHeight;
            int k = 0;

            for (int passIdx2 = 0; passIdx2 < blurIterations; passIdx2++) {
                GpuBuffer gpuBuffer = this.gpuBuffers[k++];
                this.writeUniforms(commandEncoder, gpuBuffer, textureWidth2, textureHeight2, blurRadius);
                final int passIdx = passIdx2;
                RenderPass renderPass = commandEncoder.createRenderPass(() -> "minecraft:kawase_down_" + passIdx, this.gpuTextureViews[passIdx2], OptionalInt.empty());

                try {
                    renderPass.setPipeline(RENDER_PIPELINE);
                    renderPass.setVertexBuffer(0, this.buffer);
                    renderPass.bindTexture("Sampler0", gpuTextureView2, gpuSampler);
                    RenderSystem.bindDefaultUniforms(renderPass);
                    renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
                    renderPass.setUniform("KawaseData", gpuBuffer);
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

                gpuTextureView2 = this.gpuTextureViews[passIdx2];
                textureWidth2 = this.intValues[passIdx2];
                textureHeight2 = this.intValues2[passIdx2];
            }

            for (int j1 = blurIterations - 1; j1 >= 0; j1--) {
                GpuBuffer gpuBuffer = this.gpuBuffers[k++];
                this.writeUniforms(commandEncoder, gpuBuffer, textureWidth2, textureHeight2, blurRadius);
                int i1 = j1;
                RenderPass renderPass = commandEncoder.createRenderPass(() -> "minecraft:kawase_up_" + i1, this.gpuTextureViews2[i1], OptionalInt.empty());

                try {
                    renderPass.setPipeline(RENDER_PIPELINE_2);
                    renderPass.setVertexBuffer(0, this.buffer);
                    renderPass.bindTexture("Sampler0", gpuTextureView2, gpuSampler);
                    RenderSystem.bindDefaultUniforms(renderPass);
                    renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
                    renderPass.setUniform("KawaseData", gpuBuffer);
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

                gpuTextureView2 = this.gpuTextureViews2[j1];
                textureWidth2 = this.intValues3[j1];
                textureHeight2 = this.intValues4[j1];
            }

            GpuBuffer gpuBuffer = this.gpuBuffers[k];
            this.writeUniforms(commandEncoder, gpuBuffer, textureWidth2, textureHeight2, blurRadius);
            RenderPass renderPass = commandEncoder.createRenderPass(() -> "minecraft:kawase_final", this.textureView, OptionalInt.empty());

            try {
                renderPass.setPipeline(RENDER_PIPELINE_2);
                renderPass.setVertexBuffer(0, this.buffer);
                renderPass.bindTexture("Sampler0", gpuTextureView2, gpuSampler);
                RenderSystem.bindDefaultUniforms(renderPass);
                renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
                renderPass.setUniform("KawaseData", gpuBuffer);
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

            return this.textureView;
        } else {
            return null;
        }
    }
}
