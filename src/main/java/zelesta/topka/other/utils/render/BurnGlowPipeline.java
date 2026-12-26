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
import com.mojang.blaze3d.textures.GpuTextureView;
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
public class BurnGlowPipeline {
    private static final BlendFunction BLEND_FUNCTION = new BlendFunction(SourceFactor.ONE, DestFactor.ZERO, SourceFactor.ONE, DestFactor.ZERO);
    private static final BlendFunction BLEND_FUNCTION_2 = new BlendFunction(SourceFactor.ONE, DestFactor.ONE, SourceFactor.ZERO, DestFactor.ONE);
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/burn_glow"))
            .withVertexShader(Identifier.of("client", "core/burn_glow"))
            .withFragmentShader(Identifier.of("client", "core/burn_glow"))
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("BurnData", UniformType.UNIFORM_BUFFER)
            .withSampler("HandSampler")
            .withSampler("MaskSampler")
            .withBlend(BLEND_FUNCTION)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/burn_trail"))
            .withVertexShader(Identifier.of("client", "core/burn_trail"))
            .withFragmentShader(Identifier.of("client", "core/burn_trail"))
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("BurnData", UniformType.UNIFORM_BUFFER)
            .withSampler("TrailSampler")
            .withSampler("GlowSampler")
            .withSampler("HandSampler")
            .withSampler("MaskSampler")
            .withBlend(BLEND_FUNCTION)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_3 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/burn_composite"))
            .withVertexShader(Identifier.of("client", "core/burn_composite"))
            .withFragmentShader(Identifier.of("client", "core/burn_composite"))
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("BurnData", UniformType.UNIFORM_BUFFER)
            .withSampler("MaskSampler")
            .withSampler("GlowSampler")
            .withSampler("TrailSampler")
            .withBlend(BLEND_FUNCTION_2)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final Vector4f VECTOR4F = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final Vector3f VECTOR3F = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static final int INT_VALUE = 64;
    private GpuBuffer gpuBuffer;
    private GpuBuffer gpuBuffer2;
    private ByteBuffer byteBuffer;
    private boolean flag = false;

    private void priv_bbri() {
        if (!this.flag) {
            this.byteBuffer = MemoryUtil.memAlloc(64);
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
            bytebuffer.putInt(0);
            bytebuffer.flip();
            this.gpuBuffer2 = RenderSystem.getDevice().createBuffer(() -> "minecraft:burn_dummy_vertex", 32, bytebuffer);
            MemoryUtil.memFree(bytebuffer);
            this.flag = true;
        }
    }

    public void close() {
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

        this.flag = false;
    }

    public void composite(GpuTextureView var1, GpuTextureView var2, GpuTextureView var3, GpuTextureView var4) {
        GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
        CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
        GpuBufferSlice gpubufferslice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
        RenderPass renderpass = commandencoder.createRenderPass(() -> "minecraft:burn_composite_pass", var1, OptionalInt.empty());

        try {
            renderpass.setPipeline(RENDER_PIPELINE_3);
            renderpass.setVertexBuffer(0, this.gpuBuffer2);
            renderpass.bindTexture("MaskSampler", var2, gpusampler);
            renderpass.bindTexture("GlowSampler", var3, gpusampler);
            renderpass.bindTexture("TrailSampler", var4, gpusampler);
            RenderSystem.bindDefaultUniforms(renderpass);
            renderpass.setUniform("DynamicTransforms", gpubufferslice);
            renderpass.setUniform("BurnData", this.gpuBuffer);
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

    public void renderTrail(GpuTextureView var1, GpuTextureView var2, GpuTextureView var3, GpuTextureView var4, GpuTextureView var5) {
        GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
        CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
        GpuBufferSlice gpubufferslice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
        RenderPass renderpass = commandencoder.createRenderPass(() -> "minecraft:burn_trail_pass", var1, OptionalInt.of(0));

        try {
            renderpass.setPipeline(RENDER_PIPELINE_2);
            renderpass.setVertexBuffer(0, this.gpuBuffer2);
            renderpass.bindTexture("TrailSampler", var2, gpusampler);
            renderpass.bindTexture("GlowSampler", var3, gpusampler);
            renderpass.bindTexture("HandSampler", var4, gpusampler);
            renderpass.bindTexture("MaskSampler", var5, gpusampler);
            RenderSystem.bindDefaultUniforms(renderpass);
            renderpass.setUniform("DynamicTransforms", gpubufferslice);
            renderpass.setUniform("BurnData", this.gpuBuffer);
            renderpass.draw(0, 6);
        } catch (Throwable var13) {
            if (renderpass != null) {
                try {
                    renderpass.close();
                } catch (Throwable var12) {
                    var13.addSuppressed(var12);
                }
            }

            throw var13;
        }

        if (renderpass != null) {
            renderpass.close();
        }
    }

    public void updateUniforms(
        int var1,
        int var2,
        boolean var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        float var11,
        int var12,
        float var13
    ) {
        this.priv_bbri();
        this.byteBuffer.clear();
        float f = (float)(System.currentTimeMillis() % 100000L) / 1000.0F;
        this.byteBuffer.putFloat((float)var1);
        this.byteBuffer.putFloat((float)var2);
        this.byteBuffer.putFloat(f);
        this.byteBuffer.putFloat(var3 ? 1.0F : 0.0F);
        this.byteBuffer.putFloat(var4);
        this.byteBuffer.putFloat(var5);
        this.byteBuffer.putFloat(var6);
        this.byteBuffer.putFloat(var7);
        this.byteBuffer.putFloat(var8);
        this.byteBuffer.putFloat(var9);
        this.byteBuffer.putFloat(var10);
        this.byteBuffer.putFloat(var11);
        this.byteBuffer.putFloat((float)(var12 >> 16 & 0xFF) / 255.0F);
        this.byteBuffer.putFloat((float)(var12 >> 8 & 0xFF) / 255.0F);
        this.byteBuffer.putFloat((float)(var12 & 0xFF) / 255.0F);
        this.byteBuffer.putFloat(var13);
        this.byteBuffer.flip();
        int i = this.byteBuffer.remaining();
        if (this.gpuBuffer == null || this.gpuBuffer.size() < (long)i) {
            if (this.gpuBuffer != null) {
                this.gpuBuffer.close();
            }

            this.gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "minecraft:burn_uniform", 136, (long)i);
        }

        CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
        commandencoder.writeToBuffer(this.gpuBuffer.slice(), this.byteBuffer);
    }

    public void renderGlow(GpuTextureView var1, GpuTextureView var2, GpuTextureView var3) {
        GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
        CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
        GpuBufferSlice gpubufferslice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
        RenderPass renderpass = commandencoder.createRenderPass(() -> "minecraft:burn_glow_pass", var1, OptionalInt.of(0));

        try {
            renderpass.setPipeline(RENDER_PIPELINE);
            renderpass.setVertexBuffer(0, this.gpuBuffer2);
            renderpass.bindTexture("HandSampler", var2, gpusampler);
            renderpass.bindTexture("MaskSampler", var3, gpusampler);
            RenderSystem.bindDefaultUniforms(renderpass);
            renderpass.setUniform("DynamicTransforms", gpubufferslice);
            renderpass.setUniform("BurnData", this.gpuBuffer);
            renderpass.draw(0, 6);
        } catch (Throwable var11) {
            if (renderpass != null) {
                try {
                    renderpass.close();
                } catch (Throwable var10) {
                    var11.addSuppressed(var10);
                }
            }

            throw var11;
        }

        if (renderpass != null) {
            renderpass.close();
        }
    }
}
