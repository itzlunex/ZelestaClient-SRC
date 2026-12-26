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
public class GlassOutlinePipeline {
    private static final int INT_VALUE = 3;
    private static final Identifier IDENTIFIER = Identifier.of("client", "pipeline/glass_outline_down");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "core/glass_outline");
    private static final Identifier IDENTIFIER_3 = Identifier.of("client", "core/glass_outline_down");
    private static final Identifier IDENTIFIER_4 = Identifier.of("client", "pipeline/glass_outline_up");
    private static final Identifier IDENTIFIER_5 = Identifier.of("client", "core/glass_outline");
    private static final Identifier IDENTIFIER_6 = Identifier.of("client", "core/glass_outline_up");
    private static final Identifier IDENTIFIER_7 = Identifier.of("client", "pipeline/glass_outline_combine");
    private static final Identifier IDENTIFIER_8 = Identifier.of("client", "core/glass_outline");
    private static final Identifier IDENTIFIER_9 = Identifier.of("client", "core/glass_outline_combine");
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(IDENTIFIER)
            .withVertexShader(IDENTIFIER_2)
            .withFragmentShader(IDENTIFIER_3)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("KawaseOutlineData", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withBlend(BlendFunction.LIGHTNING)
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
            .withUniform("KawaseOutlineData", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withBlend(BlendFunction.LIGHTNING)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_3 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(IDENTIFIER_7)
            .withVertexShader(IDENTIFIER_8)
            .withFragmentShader(IDENTIFIER_9)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("OutlineData", UniformType.UNIFORM_BUFFER)
            .withSampler("maskTexture")
            .withSampler("glowTexture")
            .withSampler("sceneTexture")
            .withBlend(BlendFunction.LIGHTNING)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final Vector4f VECTOR4F = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final Vector3f VECTOR3F = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private final GpuTexture[] gpuTextures = new GpuTexture[3];
    private final GpuTextureView[] gpuTextureViews = new GpuTextureView[3];
    private final int[] intValues = new int[3];
    private final int[] intValues2 = new int[3];
    private static final int INT_VALUE_2 = 8;
    private GpuBuffer gpuBuffer;
    private GpuBuffer gpuBuffer2;
    private GpuBuffer gpuBuffer3;
    private ByteBuffer byteBuffer;
    private ByteBuffer byteBuffer2;
    private boolean flag = false;
    private int intValue = 0;
    private int intValue2 = 0;
    private boolean shimmerEnabled = true;
    private float shimmerWidth = 0.04F;
    private float shimmerPeriodSec = 5.0F;
    private final float[] floatValues = new float[32];
    private int intValue3 = 0;

    public void close() {
        this.priv_mrq();
        if (this.gpuBuffer != null) {
            this.gpuBuffer.close();
            this.gpuBuffer = null;
        }

        if (this.gpuBuffer2 != null) {
            this.gpuBuffer2.close();
            this.gpuBuffer2 = null;
        }

        if (this.gpuBuffer3 != null) {
            this.gpuBuffer3.close();
            this.gpuBuffer3 = null;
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

    private void priv_wrq() {
        if (!this.flag) {
            this.byteBuffer = MemoryUtil.memAlloc(16);
            this.byteBuffer2 = MemoryUtil.memAlloc(208);
            ByteBuffer byteBuffer = MemoryUtil.memAlloc(4);
            byteBuffer.putInt(0);
            byteBuffer.flip();
            this.gpuBuffer3 = RenderSystem.getDevice().createBuffer(() -> "minecraft:glass_outline_dummy_vertex", 32, byteBuffer);
            MemoryUtil.memFree(byteBuffer);
            this.gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "minecraft:glass_outline_kawase_ubo", 136, 16L);
            this.gpuBuffer2 = RenderSystem.getDevice().createBuffer(() -> "minecraft:glass_outline_combine_ubo", 136, 208L);
            this.flag = true;
        }
    }

    private void priv_mrq() {
        for (int i = 0; i < 3; i++) {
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

    private void priv_lrq(int n, int n2) {
        if (n != this.intValue || n2 != this.intValue2 || this.gpuTextures[0] == null) {
            this.priv_mrq();
            int n3 = n;
            int n4 = n2;

            for (int i = 0; i < 3; i++) {
                n3 = Math.max(1, n3 / 2);
                n4 = Math.max(1, n4 / 2);
                this.intValues[i] = n3;
                this.intValues2[i] = n4;
                int n7 = i;
                this.gpuTextures[i] = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_outline_mip_" + n7, 12, TextureFormat.RGBA8, n3, n4, 1, 1);
                this.gpuTextureViews[i] = RenderSystem.getDevice().createTextureView(this.gpuTextures[i]);
            }

            this.intValue = n;
            this.intValue2 = n2;
        }
    }

    private void priv_yrq(CommandEncoder commandEncoder, int n, int n2, int n3, int n4, int n5, int n6, float f, boolean bl, float f2) {
        this.byteBuffer2.clear();
        this.priv_aarq(n3);
        this.priv_aarq(n4);
        this.byteBuffer2.putFloat(1.0F / (float)n);
        this.byteBuffer2.putFloat(1.0F / (float)n2);
        this.byteBuffer2.putFloat((float)n5);
        this.byteBuffer2.putFloat((float)this.intValue3);
        this.byteBuffer2.putFloat((float)n6);
        this.byteBuffer2.putFloat(0.0F);
        this.byteBuffer2.putFloat(f);
        this.byteBuffer2.putFloat(this.shimmerEnabled ? 1.0F : 0.0F);
        this.byteBuffer2.putFloat(this.shimmerWidth);
        this.byteBuffer2.putFloat(bl ? 1.0F : 0.0F);
        this.byteBuffer2.putFloat(f2);
        this.byteBuffer2.putFloat(0.0F);

        for (int i = 0; i < 8; i++) {
            int n7 = i * 4;
            if (i < this.intValue3) {
                this.byteBuffer2.putFloat(this.floatValues[n7]);
                this.byteBuffer2.putFloat(this.floatValues[n7 + 1]);
                this.byteBuffer2.putFloat(this.floatValues[n7 + 2]);
                this.byteBuffer2.putFloat(this.floatValues[n7 + 3]);
            } else {
                this.byteBuffer2.putFloat(0.0F);
                this.byteBuffer2.putFloat(0.0F);
                this.byteBuffer2.putFloat(0.0F);
                this.byteBuffer2.putFloat(0.0F);
            }
        }

        this.byteBuffer2.flip();
        commandEncoder.writeToBuffer(this.gpuBuffer2.slice(), this.byteBuffer2);
    }

    private void priv_nrq(CommandEncoder commandEncoder, float f, float f2, float f3) {
        this.byteBuffer.clear();
        this.byteBuffer.putFloat(f);
        this.byteBuffer.putFloat(f2);
        this.byteBuffer.putFloat(f3);
        this.byteBuffer.putFloat(0.0F);
        this.byteBuffer.flip();
        commandEncoder.writeToBuffer(this.gpuBuffer.slice(), this.byteBuffer);
    }

    public void renderOutline(
        GpuTextureView var1, GpuTextureView var2, int var3, int var4, float var5, int var6, int var7, int var8, int var9, GpuTextureView var10, boolean var11
    ) {
        this.priv_wrq();
        this.priv_lrq(var3, var4);
        CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
        GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
        GpuTextureView gputextureview = var1;
        int i = var3;
        int j = var4;

        for (int k = 0; k < 3; k++) {
            this.priv_nrq(commandencoder, 0.5F / (float)i, 0.5F / (float)j, 1.0F);
            GpuBufferSlice gpubufferslice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
            GpuTextureView gputextureview1 = gputextureview;
            final int passIdx = k;
            RenderPass renderpass = commandencoder.createRenderPass(() -> "minecraft:glass_outline_down_" + passIdx, this.gpuTextureViews[k], OptionalInt.of(0));

            try {
                renderpass.setPipeline(RENDER_PIPELINE);
                renderpass.setVertexBuffer(0, this.gpuBuffer3);
                renderpass.bindTexture("Sampler0", gputextureview1, gpusampler);
                RenderSystem.bindDefaultUniforms(renderpass);
                renderpass.setUniform("DynamicTransforms", gpubufferslice);
                renderpass.setUniform("KawaseOutlineData", this.gpuBuffer);
                renderpass.draw(0, 6);
            } catch (Throwable var30) {
                if (renderpass != null) {
                    try {
                        renderpass.close();
                    } catch (Throwable var27) {
                        var30.addSuppressed(var27);
                    }
                }

                throw var30;
            }

            if (renderpass != null) {
                renderpass.close();
            }

            gputextureview = this.gpuTextureViews[k];
            i = this.intValues[k];
            j = this.intValues2[k];
        }

        for (int l = 2; l > 0; l--) {
            float f = Math.max(0.5F, var5 / 4.0F);
            float f1 = Math.min(f, 4.0F);
            this.priv_nrq(commandencoder, 0.5F / (float)this.intValues[l], 0.5F / (float)this.intValues2[l], f1);
            GpuBufferSlice gpubufferslice1 = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
            int j1 = l;
            RenderPass renderpass1 = commandencoder.createRenderPass(
                () -> "minecraft:glass_outline_up_" + (j1 - 1), this.gpuTextureViews[j1 - 1], OptionalInt.of(0)
            );

            try {
                renderpass1.setPipeline(RENDER_PIPELINE_2);
                renderpass1.setVertexBuffer(0, this.gpuBuffer3);
                renderpass1.bindTexture("Sampler0", this.gpuTextureViews[j1], gpusampler);
                RenderSystem.bindDefaultUniforms(renderpass1);
                renderpass1.setUniform("DynamicTransforms", gpubufferslice1);
                renderpass1.setUniform("KawaseOutlineData", this.gpuBuffer);
                renderpass1.draw(0, 6);
            } catch (Throwable var29) {
                if (renderpass1 != null) {
                    try {
                        renderpass1.close();
                    } catch (Throwable var26) {
                        var29.addSuppressed(var26);
                    }
                }

                throw var29;
            }

            if (renderpass1 != null) {
                renderpass1.close();
            }
        }

        long i1 = (long)(this.shimmerPeriodSec * 1000.0F);
        float f2 = (float)(System.currentTimeMillis() % i1) / (float)i1;
        float f3 = Math.max(8.0F, var5 + (float)var6 + 6.0F);
        this.priv_yrq(commandencoder, var3, var4, var8, var9, var6, var7, f2, var11, f3);
        GpuBufferSlice gpubufferslice2 = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
        RenderPass renderpass2 = commandencoder.createRenderPass(() -> "minecraft:glass_outline_combine", var2, OptionalInt.empty());

        try {
            renderpass2.setPipeline(RENDER_PIPELINE_3);
            renderpass2.setVertexBuffer(0, this.gpuBuffer3);
            renderpass2.bindTexture("maskTexture", var1, gpusampler);
            renderpass2.bindTexture("glowTexture", this.gpuTextureViews[0], gpusampler);
            renderpass2.bindTexture("sceneTexture", var10, gpusampler);
            RenderSystem.bindDefaultUniforms(renderpass2);
            renderpass2.setUniform("DynamicTransforms", gpubufferslice2);
            renderpass2.setUniform("OutlineData", this.gpuBuffer2);
            renderpass2.draw(0, 6);
        } catch (Throwable var28) {
            if (renderpass2 != null) {
                try {
                    renderpass2.close();
                } catch (Throwable var25) {
                    var28.addSuppressed(var25);
                }
            }

            throw var28;
        }

        if (renderpass2 != null) {
            renderpass2.close();
        }
    }

    public void renderOutline(GpuTextureView var1, GpuTextureView var2, int var3, int var4, float var5, int var6, int var7, int var8, int var9) {
        this.renderOutline(var1, var2, var3, var4, var5, var6, var7, var8, var9, var1, false);
    }

    private void priv_aarq(int var1) {
        this.byteBuffer2.putFloat((float)(var1 >> 16 & 0xFF) / 255.0F);
        this.byteBuffer2.putFloat((float)(var1 >> 8 & 0xFF) / 255.0F);
        this.byteBuffer2.putFloat((float)(var1 & 0xFF) / 255.0F);
        this.byteBuffer2.putFloat((float)(var1 >> 24 & 0xFF) / 255.0F);
    }

    public void setFriendRects(float[] var1, int var2) {
        this.intValue3 = Math.min(var2, 8);
        System.arraycopy(var1, 0, this.floatValues, 0, this.intValue3 * 4);
    }

    public void setShimmerPeriodSec(float var1) {
        this.shimmerPeriodSec = Math.max(0.5F, var1);
    }

    public void setShimmerEnabled(boolean var1) {
        this.shimmerEnabled = var1;
    }

    public void setShimmerWidth(float var1) {
        this.shimmerWidth = Math.max(0.005F, var1);
    }
}
