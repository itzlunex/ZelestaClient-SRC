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
    private static final Identifier IDENTIFIER = Identifier.of("client", "core/shader_esp_glow");
    private static final BlendFunction BLEND_FUNCTION = new BlendFunction(
        SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA
    );
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/shader_esp_down"))
            .withVertexShader(IDENTIFIER)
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
            .withVertexShader(IDENTIFIER)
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
            .withVertexShader(IDENTIFIER)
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
            .withVertexShader(IDENTIFIER)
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
    private GpuTexture gpuTexture;
    private GpuTextureView gpuTextureView;
    private final int[] intValues = new int[5];
    private final int[] intValues2 = new int[5];
    private final GpuBuffer[] gpuBuffers = new GpuBuffer[10];
    private final float[] floatValues = new float[30];
    private GpuBuffer gpuBuffer;
    private GpuBuffer gpuBuffer2;
    private ByteBuffer byteBuffer;
    private ByteBuffer byteBuffer2;
    private boolean flag = false;
    private int intValue = 0;
    private int intValue2 = 0;

    public void close() {
        this.priv_gsl();

        for (int i = 0; i < this.gpuBuffers.length; i++) {
            if (this.gpuBuffers[i] != null) {
                this.gpuBuffers[i].close();
                this.gpuBuffers[i] = null;
            }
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

        if (this.byteBuffer2 != null) {
            MemoryUtil.memFree(this.byteBuffer2);
            this.byteBuffer2 = null;
        }

        this.flag = false;
        this.intValue = 0;
        this.intValue2 = 0;
    }

    public void render(GpuTextureView var1, GpuTextureView var2, int var3, int var4, ShaderEspOutlinePipeline.Params var5) {
        this.priv_usl();
        this.priv_vsl(var3, var4);
        float f = priv_lsl(var5.glowRadius, 0.0F, 1.0F);
        int i = Math.max(1, Math.min(5, 1 + Math.round(f * 4.0F)));
        float f1 = 0.5F + f * 3.5F;
        CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
        GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
        GpuBufferSlice gpubufferslice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
        if (var5.softenMask) {
            this.priv_osl();
            RenderPass renderpass = commandencoder.createRenderPass(() -> "minecraft:shader_esp_soften", this.gpuTextureView, OptionalInt.empty());

            try {
                renderpass.setPipeline(RENDER_PIPELINE_3);
                renderpass.setVertexBuffer(0, this.gpuBuffer2);
                renderpass.bindTexture("Sampler0", var1, gpusampler);
                RenderSystem.bindDefaultUniforms(renderpass);
                renderpass.setUniform("DynamicTransforms", gpubufferslice);
                renderpass.draw(0, 6);
            } catch (Throwable var30) {
                if (renderpass != null) {
                    try {
                        renderpass.close();
                    } catch (Throwable var26) {
                        var30.addSuppressed(var26);
                    }
                }

                throw var30;
            }

            if (renderpass != null) {
                renderpass.close();
            }
        }

        GpuTextureView gputextureview2 = var5.softenMask ? this.gpuTextureView : var1;
        GpuTextureView gputextureview = gputextureview2;
        int j = var3;
        int k = var4;

        for (int l = 0; l < i; l++) {
            GpuBuffer gpubuffer = this.priv_fsl(commandencoder, l, 0.5F / (float)j, 0.5F / (float)k, 1.0F);
            GpuTextureView gputextureview1 = gputextureview;
            int i1 = l;
            RenderPass renderpass1 = commandencoder.createRenderPass(() -> "minecraft:shader_esp_down_" + i1, this.gpuTextureViews[i1], OptionalInt.of(0));

            try {
                renderpass1.setPipeline(RENDER_PIPELINE);
                renderpass1.setVertexBuffer(0, this.gpuBuffer2);
                renderpass1.bindTexture("Sampler0", gputextureview1, gpusampler);
                RenderSystem.bindDefaultUniforms(renderpass1);
                renderpass1.setUniform("DynamicTransforms", gpubufferslice);
                renderpass1.setUniform("EspKawaseData", gpubuffer);
                renderpass1.draw(0, 6);
            } catch (Throwable var29) {
                if (renderpass1 != null) {
                    try {
                        renderpass1.close();
                    } catch (Throwable var25) {
                        var29.addSuppressed(var25);
                    }
                }

                throw var29;
            }

            if (renderpass1 != null) {
                renderpass1.close();
            }

            gputextureview = this.gpuTextureViews[l];
            j = this.intValues[l];
            k = this.intValues2[l];
        }

        for (int j1 = i - 1; j1 > 0; j1--) {
            GpuBuffer gpubuffer1 = this.priv_fsl(commandencoder, 5 + j1, 0.5F / (float)this.intValues[j1], 0.5F / (float)this.intValues2[j1], f1);
            int k1 = j1;
            RenderPass renderpass3 = commandencoder.createRenderPass(
                () -> "minecraft:shader_esp_up_" + (k1 - 1), this.gpuTextureViews[k1 - 1], OptionalInt.of(0)
            );

            try {
                renderpass3.setPipeline(RENDER_PIPELINE_2);
                renderpass3.setVertexBuffer(0, this.gpuBuffer2);
                renderpass3.bindTexture("Sampler0", this.gpuTextureViews[k1], gpusampler);
                RenderSystem.bindDefaultUniforms(renderpass3);
                renderpass3.setUniform("DynamicTransforms", gpubufferslice);
                renderpass3.setUniform("EspKawaseData", gpubuffer1);
                renderpass3.draw(0, 6);
            } catch (Throwable var28) {
                if (renderpass3 != null) {
                    try {
                        renderpass3.close();
                    } catch (Throwable var24) {
                        var28.addSuppressed(var24);
                    }
                }

                throw var28;
            }

            if (renderpass3 != null) {
                renderpass3.close();
            }
        }

        this.priv_psl(commandencoder, var3, var4, var5);
        RenderPass renderpass2 = commandencoder.createRenderPass(() -> "minecraft:shader_esp_combine", var2, OptionalInt.empty());

        try {
            renderpass2.setPipeline(RENDER_PIPELINE_4);
            renderpass2.setVertexBuffer(0, this.gpuBuffer2);
            renderpass2.bindTexture("maskTexture", gputextureview2, gpusampler);
            renderpass2.bindTexture("glowTexture", this.gpuTextureViews[0], gpusampler);
            renderpass2.bindTexture("patternTexture", var5.patternView != null ? var5.patternView : gputextureview2, gpusampler);
            RenderSystem.bindDefaultUniforms(renderpass2);
            renderpass2.setUniform("DynamicTransforms", gpubufferslice);
            renderpass2.setUniform("EspData", this.gpuBuffer);
            renderpass2.draw(0, 6);
        } catch (Throwable var27) {
            if (renderpass2 != null) {
                try {
                    renderpass2.close();
                } catch (Throwable var23) {
                    var27.addSuppressed(var23);
                }
            }

            throw var27;
        }

        if (renderpass2 != null) {
            renderpass2.close();
        }
    }

    private static float priv_lsl(float var0, float var1, float var2) {
        return var0 < var1 ? var1 : Math.min(var0, var2);
    }

    private static float priv_msl(float var0) {
        long i = Math.max(1L, (long)(var0 * 1000.0F));
        return (float)(System.currentTimeMillis() % i) / (float)i;
    }

    private void priv_psl(CommandEncoder var1, int var2, int var3, ShaderEspOutlinePipeline.Params var4) {
        this.byteBuffer2.clear();
        this.priv_wsl(var4.color);
        this.byteBuffer2.putFloat(priv_lsl(var4.opacity, 0.0F, 1.0F));
        this.priv_wsl(var4.friendColor);
        this.byteBuffer2.putFloat(var4.sourceColor ? (var4.solidColor ? 3.0F : 2.0F) : (var4.friendEnabled ? 1.0F : 0.0F));
        this.byteBuffer2.putFloat(1.0F / (float)var2);
        this.byteBuffer2.putFloat(1.0F / (float)var3);
        this.byteBuffer2.putFloat((float)Math.max(0, Math.min(5, var4.outlineWidth)));
        this.byteBuffer2.putFloat((float)var4.outlineMode);
        this.byteBuffer2.putFloat(Math.max(0.0F, var4.glowStrength));
        this.byteBuffer2.putFloat(Math.max(0.05F, var4.glowFalloff));
        this.byteBuffer2.putFloat(Math.max(0.0F, var4.fillOpacity));
        this.byteBuffer2.putFloat(Math.max(0.0F, var4.innerGlow));
        this.byteBuffer2.putFloat(Math.max(0.0F, var4.outlineStrength));
        this.byteBuffer2.putFloat(priv_lsl(var4.outlineWhite, 0.0F, 1.0F));
        this.byteBuffer2.putFloat(var4.glowEnabled ? 1.0F : 0.0F);
        this.byteBuffer2.putFloat(var4.fillEnabled ? 1.0F : 0.0F);
        this.byteBuffer2.putFloat(priv_msl(var4.shimmerPeriodSec));
        this.byteBuffer2.putFloat(var4.shimmerEnabled ? 1.0F : 0.0F);
        this.byteBuffer2.putFloat(Math.max(0.005F, var4.shimmerWidth));
        this.byteBuffer2.putFloat(Math.max(0.0F, var4.shimmerBrightness));
        this.byteBuffer2.putFloat(var4.pulseEnabled ? priv_lsl(var4.pulseAmount, 0.0F, 1.0F) : 0.0F);
        this.byteBuffer2.putFloat(priv_msl(1.0F / Math.max(0.05F, var4.pulseSpeed)));
        this.byteBuffer2.putFloat(Math.max(0.0F, var4.saturation));
        this.byteBuffer2.putFloat(var4.outlineEnabled ? 1.0F : 0.0F);
        this.byteBuffer2.putFloat(var4.patternView != null ? 1.0F : 0.0F);
        this.byteBuffer2.putFloat(var4.maskFromAlpha ? 1.0F : 0.0F);
        this.byteBuffer2.putFloat(priv_lsl(var4.insideFade, 0.0F, 1.0F));
        this.byteBuffer2.putFloat(0.0F);
        this.byteBuffer2.flip();
        var1.writeToBuffer(this.gpuBuffer.slice(), this.byteBuffer2);
    }

    private void priv_gsl() {
        if (this.gpuTextureView != null) {
            this.gpuTextureView.close();
            this.gpuTextureView = null;
        }

        if (this.gpuTexture != null) {
            this.gpuTexture.close();
            this.gpuTexture = null;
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

    private void priv_osl() {
        if (this.gpuTexture == null) {
            this.gpuTexture = RenderSystem.getDevice()
                .createTexture(() -> "minecraft:shader_esp_soften", 12, TextureFormat.RGBA8, this.intValue, this.intValue2, 1, 1);
            this.gpuTextureView = RenderSystem.getDevice().createTextureView(this.gpuTexture);
        }
    }

    private GpuBuffer priv_fsl(CommandEncoder var1, int var2, float var3, float var4, float var5) {
        GpuBuffer gpubuffer = this.gpuBuffers[var2];
        int i = var2 * 3;
        if (gpubuffer != null && this.floatValues[i] == var3 && this.floatValues[i + 1] == var4 && this.floatValues[i + 2] == var5) {
            return gpubuffer;
        } else {
            if (gpubuffer == null) {
                gpubuffer = RenderSystem.getDevice().createBuffer(() -> "minecraft:shader_esp_kawase_ubo_" + var2, 136, 16L);
                this.gpuBuffers[var2] = gpubuffer;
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
            var1.writeToBuffer(gpubuffer.slice(), this.byteBuffer);
            return gpubuffer;
        }
    }

    private void priv_wsl(int var1) {
        this.byteBuffer2.putFloat((float)(var1 >> 16 & 0xFF) / 255.0F);
        this.byteBuffer2.putFloat((float)(var1 >> 8 & 0xFF) / 255.0F);
        this.byteBuffer2.putFloat((float)(var1 & 0xFF) / 255.0F);
    }

    private void priv_usl() {
        if (!this.flag) {
            this.byteBuffer = MemoryUtil.memAlloc(16);
            this.byteBuffer2 = MemoryUtil.memAlloc(128);
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
            bytebuffer.putInt(0);
            bytebuffer.flip();
            this.gpuBuffer2 = RenderSystem.getDevice().createBuffer(() -> "minecraft:shader_esp_dummy_vertex", 32, bytebuffer);
            MemoryUtil.memFree(bytebuffer);
            this.gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "minecraft:shader_esp_ubo", 136, 128L);
            this.flag = true;
        }
    }

    private void priv_vsl(int var1, int var2) {
        if (var1 != this.intValue || var2 != this.intValue2 || this.gpuTextures[0] == null) {
            this.priv_gsl();
            int i = var1;
            int j = var2;

            for (int k = 0; k < 5; k++) {
                i = Math.max(1, i / 2);
                j = Math.max(1, j / 2);
                this.intValues[k] = i;
                this.intValues2[k] = j;
                int l = k;
                this.gpuTextures[k] = RenderSystem.getDevice().createTexture(() -> "minecraft:shader_esp_mip_" + l, 12, TextureFormat.RGBA8, i, j, 1, 1);
                this.gpuTextureViews[k] = RenderSystem.getDevice().createTextureView(this.gpuTextures[k]);
            }

            this.intValue = var1;
            this.intValue2 = var2;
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
