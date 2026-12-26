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
    private static final Identifier GLASS_OUTLINE_DOWN = Identifier.of("client", "pipeline/glass_outline_down");
    private static final Identifier GLASS_OUTLINE = Identifier.of("client", "core/glass_outline");
    private static final Identifier GLASS_OUTLINE_DOWN_2 = Identifier.of("client", "core/glass_outline_down");
    private static final Identifier GLASS_OUTLINE_UP = Identifier.of("client", "pipeline/glass_outline_up");
    private static final Identifier GLASS_OUTLINE_2 = Identifier.of("client", "core/glass_outline");
    private static final Identifier GLASS_OUTLINE_UP_2 = Identifier.of("client", "core/glass_outline_up");
    private static final Identifier GLASS_OUTLINE_COMBINE = Identifier.of("client", "pipeline/glass_outline_combine");
    private static final Identifier GLASS_OUTLINE_3 = Identifier.of("client", "core/glass_outline");
    private static final Identifier GLASS_OUTLINE_COMBINE_2 = Identifier.of("client", "core/glass_outline_combine");
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(GLASS_OUTLINE_DOWN)
            .withVertexShader(GLASS_OUTLINE)
            .withFragmentShader(GLASS_OUTLINE_DOWN_2)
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
            .withLocation(GLASS_OUTLINE_UP)
            .withVertexShader(GLASS_OUTLINE_2)
            .withFragmentShader(GLASS_OUTLINE_UP_2)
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
            .withLocation(GLASS_OUTLINE_COMBINE)
            .withVertexShader(GLASS_OUTLINE_3)
            .withFragmentShader(GLASS_OUTLINE_COMBINE_2)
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
    private GpuBuffer buffer;
    private GpuBuffer buffer2;
    private GpuBuffer buffer3;
    private ByteBuffer byteBuffer;
    private ByteBuffer byteBuffer2;
    private boolean flag = false;
    private int textureWidth = 0;
    private int textureHeight = 0;
    private boolean shimmerEnabled = true;
    private float shimmerWidth = 0.04F;
    private float shimmerPeriodSec = 5.0F;
    private final float[] floatValues = new float[32];
    private int intValue3 = 0;

    public void close() {
        this.closeTextures();
        if (this.buffer != null) {
            this.buffer.close();
            this.buffer = null;
        }

        if (this.buffer2 != null) {
            this.buffer2.close();
            this.buffer2 = null;
        }

        if (this.buffer3 != null) {
            this.buffer3.close();
            this.buffer3 = null;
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

    private void ensureInitialized() {
        if (!this.flag) {
            this.byteBuffer = MemoryUtil.memAlloc(16);
            this.byteBuffer2 = MemoryUtil.memAlloc(208);
            ByteBuffer buffer = MemoryUtil.memAlloc(4);
            buffer.putInt(0);
            buffer.flip();
            this.buffer3 = RenderSystem.getDevice().createBuffer(() -> "minecraft:glass_outline_dummy_vertex", 32, buffer);
            MemoryUtil.memFree(buffer);
            this.buffer = RenderSystem.getDevice().createBuffer(() -> "minecraft:glass_outline_kawase_ubo", 136, 16L);
            this.buffer2 = RenderSystem.getDevice().createBuffer(() -> "minecraft:glass_outline_combine_ubo", 136, 208L);
            this.flag = true;
        }
    }

    private void closeTextures() {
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

    private void ensureTextures(int textureWidth, int textureHeight) {
        if (textureWidth != this.textureWidth || textureHeight != this.textureHeight || this.gpuTextures[0] == null) {
            this.closeTextures();
            int textureWidth2 = textureWidth;
            int textureHeight2 = textureHeight;

            for (int i = 0; i < 3; i++) {
                textureWidth2 = Math.max(1, textureWidth2 / 2);
                textureHeight2 = Math.max(1, textureHeight2 / 2);
                this.intValues[i] = textureWidth2;
                this.intValues2[i] = textureHeight2;
                int n7 = i;
                this.gpuTextures[i] = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_outline_mip_" + n7, 12, TextureFormat.RGBA8, textureWidth2, textureHeight2, 1, 1);
                this.gpuTextureViews[i] = RenderSystem.getDevice().createTextureView(this.gpuTextures[i]);
            }

            this.textureWidth = textureWidth;
            this.textureHeight = textureHeight;
        }
    }

    private void writeOutlineUniforms(CommandEncoder commandEncoder, int textureWidth, int textureHeight, int outlineFillColor, int outlineFillColor2, int outlineWidth, int outlineGlowMode, float f, boolean bl, float f2) {
        this.byteBuffer2.clear();
        this.putColor(outlineFillColor);
        this.putColor(outlineFillColor2);
        this.byteBuffer2.putFloat(1.0F / (float)textureWidth);
        this.byteBuffer2.putFloat(1.0F / (float)textureHeight);
        this.byteBuffer2.putFloat((float)outlineWidth);
        this.byteBuffer2.putFloat((float)this.intValue3);
        this.byteBuffer2.putFloat((float)outlineGlowMode);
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
        commandEncoder.writeToBuffer(this.buffer2.slice(), this.byteBuffer2);
    }

    private void writeBlurUniforms(CommandEncoder commandEncoder, float f, float f2, float f3) {
        this.byteBuffer.clear();
        this.byteBuffer.putFloat(f);
        this.byteBuffer.putFloat(f2);
        this.byteBuffer.putFloat(f3);
        this.byteBuffer.putFloat(0.0F);
        this.byteBuffer.flip();
        commandEncoder.writeToBuffer(this.buffer.slice(), this.byteBuffer);
    }

    public void renderOutline(
        GpuTextureView textureView, GpuTextureView colorAttachmentView, int textureWidth, int textureHeight, float outlineGlowStrength, int outlineWidth, int outlineGlowMode, int outlineColor, int outlineFillColor, GpuTextureView textureView2, boolean outlineUseItemColor
    ) {
        this.ensureInitialized();
        this.ensureTextures(textureWidth, textureHeight);
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
        GpuTextureView textureView3 = textureView;
        int textureWidth2 = textureWidth;
        int textureHeight2 = textureHeight;

        for (int passIdx2 = 0; passIdx2 < 3; passIdx2++) {
            this.writeBlurUniforms(commandEncoder, 0.5F / (float)textureWidth2, 0.5F / (float)textureHeight2, 1.0F);
            GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
            GpuTextureView textureView4 = textureView3;
            final int passIdx = passIdx2;
            RenderPass renderPass = commandEncoder.createRenderPass(() -> "minecraft:glass_outline_down_" + passIdx, this.gpuTextureViews[passIdx2], OptionalInt.of(0));

            try {
                renderPass.setPipeline(RENDER_PIPELINE);
                renderPass.setVertexBuffer(0, this.buffer3);
                renderPass.bindTexture("Sampler0", textureView4, gpuSampler);
                RenderSystem.bindDefaultUniforms(renderPass);
                renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
                renderPass.setUniform("KawaseOutlineData", this.buffer);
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

            textureView3 = this.gpuTextureViews[passIdx2];
            textureWidth2 = this.intValues[passIdx2];
            textureHeight2 = this.intValues2[passIdx2];
        }

        for (int l = 2; l > 0; l--) {
            float f = Math.max(0.5F, outlineGlowStrength / 4.0F);
            float f1 = Math.min(f, 4.0F);
            this.writeBlurUniforms(commandEncoder, 0.5F / (float)this.intValues[l], 0.5F / (float)this.intValues2[l], f1);
            GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
            int j1 = l;
            RenderPass renderPass = commandEncoder.createRenderPass(
                () -> "minecraft:glass_outline_up_" + (j1 - 1), this.gpuTextureViews[j1 - 1], OptionalInt.of(0)
            );

            try {
                renderPass.setPipeline(RENDER_PIPELINE_2);
                renderPass.setVertexBuffer(0, this.buffer3);
                renderPass.bindTexture("Sampler0", this.gpuTextureViews[j1], gpuSampler);
                RenderSystem.bindDefaultUniforms(renderPass);
                renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
                renderPass.setUniform("KawaseOutlineData", this.buffer);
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

        long i1 = (long)(this.shimmerPeriodSec * 1000.0F);
        float f2 = (float)(System.currentTimeMillis() % i1) / (float)i1;
        float f3 = Math.max(8.0F, outlineGlowStrength + (float)outlineWidth + 6.0F);
        this.writeOutlineUniforms(commandEncoder, textureWidth, textureHeight, outlineColor, outlineFillColor, outlineWidth, outlineGlowMode, f2, outlineUseItemColor, f3);
        GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
        RenderPass renderPass = commandEncoder.createRenderPass(() -> "minecraft:glass_outline_combine", colorAttachmentView, OptionalInt.empty());

        try {
            renderPass.setPipeline(RENDER_PIPELINE_3);
            renderPass.setVertexBuffer(0, this.buffer3);
            renderPass.bindTexture("maskTexture", textureView, gpuSampler);
            renderPass.bindTexture("glowTexture", this.gpuTextureViews[0], gpuSampler);
            renderPass.bindTexture("sceneTexture", textureView2, gpuSampler);
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
            renderPass.setUniform("OutlineData", this.buffer2);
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

    public void renderOutline(GpuTextureView textureView, GpuTextureView colorAttachmentView, int textureWidth, int textureHeight, float outlineGlowStrength, int outlineWidth, int outlineGlowMode, int outlineColor, int outlineFillColor) {
        this.renderOutline(textureView, colorAttachmentView, textureWidth, textureHeight, outlineGlowStrength, outlineWidth, outlineGlowMode, outlineColor, outlineFillColor, textureView, false);
    }

    private void putColor(int outlineFillColor) {
        this.byteBuffer2.putFloat((float)(outlineFillColor >> 16 & 0xFF) / 255.0F);
        this.byteBuffer2.putFloat((float)(outlineFillColor >> 8 & 0xFF) / 255.0F);
        this.byteBuffer2.putFloat((float)(outlineFillColor & 0xFF) / 255.0F);
        this.byteBuffer2.putFloat((float)(outlineFillColor >> 24 & 0xFF) / 255.0F);
    }

    public void setFriendRects(float[] var1, int var2) {
        this.intValue3 = Math.min(var2, 8);
        System.arraycopy(var1, 0, this.floatValues, 0, this.intValue3 * 4);
    }

    public void setShimmerPeriodSec(float shimmerPeriodSec) {
        this.shimmerPeriodSec = Math.max(0.5F, shimmerPeriodSec);
    }

    public void setShimmerEnabled(boolean shimmerEnabled) {
        this.shimmerEnabled = shimmerEnabled;
    }

    public void setShimmerWidth(float shimmerWidth) {
        this.shimmerWidth = Math.max(0.005F, shimmerWidth);
    }
}
