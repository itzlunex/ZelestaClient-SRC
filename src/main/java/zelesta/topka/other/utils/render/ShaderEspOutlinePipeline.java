package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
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
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class ShaderEspOutlinePipeline {
    private static final int INT_VALUE = 5;
    private static final int INT_VALUE_2 = 128;
    private static final Identifier SHADER_ESP_GLOW = Identifier.of("client", "core/shader_esp_glow");
    private static final BlendFunction BLEND_FUNCTION = new BlendFunction(
        SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA
    );
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/shader_esp_down"))
            .withVertexShader(SHADER_ESP_GLOW)
            .withFragmentShader(Identifier.of("client", "core/shader_esp_down"))
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("EspKawaseData", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withBlend(BlendFunction.LIGHTNING)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/shader_esp_up"))
            .withVertexShader(SHADER_ESP_GLOW)
            .withFragmentShader(Identifier.of("client", "core/shader_esp_up"))
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("EspKawaseData", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withBlend(BlendFunction.LIGHTNING)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_3 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/shader_esp_soften"))
            .withVertexShader(SHADER_ESP_GLOW)
            .withFragmentShader(Identifier.of("client", "core/shader_esp_soften"))
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withSampler("Sampler0")
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_4 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/shader_esp_combine"))
            .withVertexShader(SHADER_ESP_GLOW)
            .withFragmentShader(Identifier.of("client", "core/shader_esp_styled_combine"))
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("EspData", UniformType.UNIFORM_BUFFER)
            .withSampler("maskTexture")
            .withSampler("glowTexture")
            .withSampler("patternTexture")
            .withBlend(BLEND_FUNCTION)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final Vector4f VECTOR4F = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final Vector3f VECTOR3F = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private final GpuTexture[] gpuTextures = new GpuTexture[5];
    private final GpuTextureView[] gpuTextureViews = new GpuTextureView[5];
    private GpuTexture texture;
    private GpuTextureView textureView;
    private final int[] intValues = new int[5];
    private final int[] intValues2 = new int[5];
    private final GpuBuffer[] gpuBuffers = new GpuBuffer[10];
    private final float[] floatValues = new float[30];
    private GpuBuffer buffer;
    private GpuBuffer buffer2;
    private ByteBuffer byteBuffer;
    private ByteBuffer byteBuffer2;
    private boolean flag = false;
    private int textureWidth = 0;
    private int textureHeight = 0;

    public void close() {
        this.closeTextures();

        for (int i = 0; i < this.gpuBuffers.length; i++) {
            if (this.gpuBuffers[i] != null) {
                this.gpuBuffers[i].close();
                this.gpuBuffers[i] = null;
            }
        }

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

        if (this.byteBuffer2 != null) {
            MemoryUtil.memFree(this.byteBuffer2);
            this.byteBuffer2 = null;
        }

        this.flag = false;
        this.textureWidth = 0;
        this.textureHeight = 0;
    }

    public void render(GpuTextureView textureView, GpuTextureView colorAttachmentView, int textureWidth, int textureHeight, ShaderEspOutlinePipeline.Params params) {
        this.ensureInitialized();
        this.ensureTextures(textureWidth, textureHeight);
        float f = clampRange(params.glowRadius, 0.0F, 1.0F);
        int i = Math.max(1, Math.min(5, 1 + Math.round(f * 4.0F)));
        float f1 = 0.5F + f * 3.5F;
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
        GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
        if (params.softenMask) {
            this.ensureSoftenTexture();
            RenderPass renderPass = commandEncoder.createRenderPass(() -> "minecraft:shader_esp_soften", this.textureView, OptionalInt.empty());

            try {
                renderPass.setPipeline(RENDER_PIPELINE_3);
                renderPass.setVertexBuffer(0, this.buffer2);
                renderPass.bindTexture("Sampler0", textureView, gpuSampler);
                RenderSystem.bindDefaultUniforms(renderPass);
                renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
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

        GpuTextureView textureView2 = params.softenMask ? this.textureView : textureView;
        GpuTextureView textureView3 = textureView2;
        int textureWidth2 = textureWidth;
        int textureHeight2 = textureHeight;

        for (int l = 0; l < i; l++) {
            GpuBuffer gpuBuffer = this.blurUniforms(commandEncoder, l, 0.5F / (float)textureWidth2, 0.5F / (float)textureHeight2, 1.0F);
            GpuTextureView textureView4 = textureView3;
            int i1 = l;
            RenderPass renderPass = commandEncoder.createRenderPass(() -> "minecraft:shader_esp_down_" + i1, this.gpuTextureViews[i1], OptionalInt.of(0));

            try {
                renderPass.setPipeline(RENDER_PIPELINE);
                renderPass.setVertexBuffer(0, this.buffer2);
                renderPass.bindTexture("Sampler0", textureView4, gpuSampler);
                RenderSystem.bindDefaultUniforms(renderPass);
                renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
                renderPass.setUniform("EspKawaseData", gpuBuffer);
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

            textureView3 = this.gpuTextureViews[l];
            textureWidth2 = this.intValues[l];
            textureHeight2 = this.intValues2[l];
        }

        for (int j1 = i - 1; j1 > 0; j1--) {
            GpuBuffer gpuBuffer = this.blurUniforms(commandEncoder, 5 + j1, 0.5F / (float)this.intValues[j1], 0.5F / (float)this.intValues2[j1], f1);
            int k1 = j1;
            RenderPass renderPass = commandEncoder.createRenderPass(
                () -> "minecraft:shader_esp_up_" + (k1 - 1), this.gpuTextureViews[k1 - 1], OptionalInt.of(0)
            );

            try {
                renderPass.setPipeline(RENDER_PIPELINE_2);
                renderPass.setVertexBuffer(0, this.buffer2);
                renderPass.bindTexture("Sampler0", this.gpuTextureViews[k1], gpuSampler);
                RenderSystem.bindDefaultUniforms(renderPass);
                renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
                renderPass.setUniform("EspKawaseData", gpuBuffer);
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

        this.writeOutlineUniforms(commandEncoder, textureWidth, textureHeight, params);
        RenderPass renderPass = commandEncoder.createRenderPass(() -> "minecraft:shader_esp_combine", colorAttachmentView, OptionalInt.empty());

        try {
            renderPass.setPipeline(RENDER_PIPELINE_4);
            renderPass.setVertexBuffer(0, this.buffer2);
            renderPass.bindTexture("maskTexture", textureView2, gpuSampler);
            renderPass.bindTexture("glowTexture", this.gpuTextureViews[0], gpuSampler);
            renderPass.bindTexture("patternTexture", params.patternView != null ? params.patternView : textureView2, gpuSampler);
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
            renderPass.setUniform("EspData", this.buffer);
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

    private static float clampRange(float var0, float var1, float var2) {
        return var0 < var1 ? var1 : Math.min(var0, var2);
    }

    private static float shimmerPhase(float shimmerPeriodSec) {
        long i = Math.max(1L, (long)(shimmerPeriodSec * 1000.0F));
        return (float)(System.currentTimeMillis() % i) / (float)i;
    }

    private void writeOutlineUniforms(CommandEncoder commandEncoder, int textureWidth, int textureHeight, ShaderEspOutlinePipeline.Params params) {
        this.byteBuffer2.clear();
        this.putColor(params.color);
        this.byteBuffer2.putFloat(clampRange(params.opacity, 0.0F, 1.0F));
        this.putColor(params.friendColor);
        this.byteBuffer2.putFloat(params.sourceColor ? (params.solidColor ? 3.0F : 2.0F) : (params.friendEnabled ? 1.0F : 0.0F));
        this.byteBuffer2.putFloat(1.0F / (float)textureWidth);
        this.byteBuffer2.putFloat(1.0F / (float)textureHeight);
        this.byteBuffer2.putFloat((float)Math.max(0, Math.min(5, params.outlineWidth)));
        this.byteBuffer2.putFloat((float)params.outlineMode);
        this.byteBuffer2.putFloat(Math.max(0.0F, params.glowStrength));
        this.byteBuffer2.putFloat(Math.max(0.05F, params.glowFalloff));
        this.byteBuffer2.putFloat(Math.max(0.0F, params.fillOpacity));
        this.byteBuffer2.putFloat(Math.max(0.0F, params.innerGlow));
        this.byteBuffer2.putFloat(Math.max(0.0F, params.outlineStrength));
        this.byteBuffer2.putFloat(clampRange(params.outlineWhite, 0.0F, 1.0F));
        this.byteBuffer2.putFloat(params.glowEnabled ? 1.0F : 0.0F);
        this.byteBuffer2.putFloat(params.fillEnabled ? 1.0F : 0.0F);
        this.byteBuffer2.putFloat(shimmerPhase(params.shimmerPeriodSec));
        this.byteBuffer2.putFloat(params.shimmerEnabled ? 1.0F : 0.0F);
        this.byteBuffer2.putFloat(Math.max(0.005F, params.shimmerWidth));
        this.byteBuffer2.putFloat(Math.max(0.0F, params.shimmerBrightness));
        this.byteBuffer2.putFloat(params.pulseEnabled ? clampRange(params.pulseAmount, 0.0F, 1.0F) : 0.0F);
        this.byteBuffer2.putFloat(shimmerPhase(1.0F / Math.max(0.05F, params.pulseSpeed)));
        this.byteBuffer2.putFloat(Math.max(0.0F, params.saturation));
        this.byteBuffer2.putFloat(params.outlineEnabled ? 1.0F : 0.0F);
        this.byteBuffer2.putFloat(params.patternView != null ? 1.0F : 0.0F);
        this.byteBuffer2.putFloat(params.maskFromAlpha ? 1.0F : 0.0F);
        this.byteBuffer2.putFloat(clampRange(params.insideFade, 0.0F, 1.0F));
        this.byteBuffer2.putFloat(0.0F);
        this.byteBuffer2.flip();
        commandEncoder.writeToBuffer(this.buffer.slice(), this.byteBuffer2);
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

        for (int i = 0; i < 5; i++) {
            if (this.gpuTextureViews[i] != null) {
                this.gpuTextureViews[i].close();
                this.gpuTextureViews[i] = null;
            }

            if (this.gpuTextures[i] != null) {
                this.gpuTextures[i].close();
                this.gpuTextures[i] = null;
            }
        }
    }

    private void ensureSoftenTexture() {
        if (this.texture == null) {
            this.texture = RenderSystem.getDevice()
                .createTexture(() -> "minecraft:shader_esp_soften", 12, TextureFormat.RGBA8, this.textureWidth, this.textureHeight, 1, 1);
            this.textureView = RenderSystem.getDevice().createTextureView(this.texture);
        }
    }

    private GpuBuffer blurUniforms(CommandEncoder commandEncoder, int var2, float var3, float var4, float var5) {
        GpuBuffer gpuBuffer = this.gpuBuffers[var2];
        int i = var2 * 3;
        if (gpuBuffer != null && this.floatValues[i] == var3 && this.floatValues[i + 1] == var4 && this.floatValues[i + 2] == var5) {
            return gpuBuffer;
        } else {
            if (gpuBuffer == null) {
                gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "minecraft:shader_esp_kawase_ubo_" + var2, 136, 16L);
                this.gpuBuffers[var2] = gpuBuffer;
            }

            this.floatValues[i] = var3;
            this.floatValues[i + 1] = var4;
            this.floatValues[i + 2] = var5;
            this.byteBuffer.clear();
            this.byteBuffer.putFloat(var3);
            this.byteBuffer.putFloat(var4);
            this.byteBuffer.putFloat(var5);
            this.byteBuffer.putFloat(0.0F);
            this.byteBuffer.flip();
            commandEncoder.writeToBuffer(gpuBuffer.slice(), this.byteBuffer);
            return gpuBuffer;
        }
    }

    private void putColor(int friendColor) {
        this.byteBuffer2.putFloat((float)(friendColor >> 16 & 0xFF) / 255.0F);
        this.byteBuffer2.putFloat((float)(friendColor >> 8 & 0xFF) / 255.0F);
        this.byteBuffer2.putFloat((float)(friendColor & 0xFF) / 255.0F);
    }

    private void ensureInitialized() {
        if (!this.flag) {
            this.byteBuffer = MemoryUtil.memAlloc(16);
            this.byteBuffer2 = MemoryUtil.memAlloc(128);
            ByteBuffer buffer = MemoryUtil.memAlloc(4);
            buffer.putInt(0);
            buffer.flip();
            this.buffer2 = RenderSystem.getDevice().createBuffer(() -> "minecraft:shader_esp_dummy_vertex", 32, buffer);
            MemoryUtil.memFree(buffer);
            this.buffer = RenderSystem.getDevice().createBuffer(() -> "minecraft:shader_esp_ubo", 136, 128L);
            this.flag = true;
        }
    }

    private void ensureTextures(int textureWidth, int textureHeight) {
        if (textureWidth != this.textureWidth || textureHeight != this.textureHeight || this.gpuTextures[0] == null) {
            this.closeTextures();
            int textureWidth2 = textureWidth;
            int textureHeight2 = textureHeight;

            for (int k = 0; k < 5; k++) {
                textureWidth2 = Math.max(1, textureWidth2 / 2);
                textureHeight2 = Math.max(1, textureHeight2 / 2);
                this.intValues[k] = textureWidth2;
                this.intValues2[k] = textureHeight2;
                int l = k;
                this.gpuTextures[k] = RenderSystem.getDevice().createTexture(() -> "minecraft:shader_esp_mip_" + l, 12, TextureFormat.RGBA8, textureWidth2, textureHeight2, 1, 1);
                this.gpuTextureViews[k] = RenderSystem.getDevice().createTextureView(this.gpuTextures[k]);
            }

            this.textureWidth = textureWidth;
            this.textureHeight = textureHeight;
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class Params {
        public int color = -16711681;
        public int friendColor = -11141291;
        public boolean friendEnabled = true;
        public boolean sourceColor = false;
        public boolean solidColor = false;
        public float insideFade = 0.55F;
        public float opacity = 1.0F;
        public float saturation = 1.0F;
        public boolean glowEnabled = true;
        public float glowRadius = 0.5F;
        public float glowStrength = 1.4F;
        public float glowFalloff = 1.2F;
        public boolean fillEnabled = true;
        public float fillOpacity = 0.35F;
        public float innerGlow = 0.5F;
        public boolean outlineEnabled = true;
        public int outlineWidth = 2;
        public int outlineMode = 0;
        public float outlineStrength = 1.5F;
        public float outlineWhite = 0.5F;
        public boolean pulseEnabled = false;
        public float pulseSpeed = 1.0F;
        public float pulseAmount = 0.3F;
        public boolean shimmerEnabled = true;
        public float shimmerWidth = 0.04F;
        public float shimmerPeriodSec = 5.0F;
        public float shimmerBrightness = 0.8F;
        public GpuTextureView patternView;
        public boolean maskFromAlpha;
        public boolean softenMask;

        public void resetPattern() {
            this.patternView = null;
            this.maskFromAlpha = false;
            this.softenMask = false;
        }
    }
}
