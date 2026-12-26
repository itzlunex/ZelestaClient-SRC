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
    private GpuBuffer buffer;
    private GpuBuffer buffer2;
    private ByteBuffer byteBuffer;
    private boolean flag = false;

    private void ensureInitialized() {
        if (!this.flag) {
            this.byteBuffer = MemoryUtil.memAlloc(64);
            ByteBuffer buffer = MemoryUtil.memAlloc(4);
            buffer.putInt(0);
            buffer.flip();
            this.buffer2 = RenderSystem.getDevice().createBuffer(() -> "minecraft:burn_dummy_vertex", 32, buffer);
            MemoryUtil.memFree(buffer);
            this.flag = true;
        }
    }

    public void close() {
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

        this.flag = false;
    }

    public void composite(GpuTextureView colorAttachmentView, GpuTextureView textureView, GpuTextureView textureView2, GpuTextureView gpuTextureView) {
        GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
        RenderPass renderPass = commandEncoder.createRenderPass(() -> "minecraft:burn_composite_pass", colorAttachmentView, OptionalInt.empty());

        try {
            renderPass.setPipeline(RENDER_PIPELINE_3);
            renderPass.setVertexBuffer(0, this.buffer2);
            renderPass.bindTexture("MaskSampler", textureView, gpuSampler);
            renderPass.bindTexture("GlowSampler", textureView2, gpuSampler);
            renderPass.bindTexture("TrailSampler", gpuTextureView, gpuSampler);
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
            renderPass.setUniform("BurnData", this.buffer);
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

    public void renderTrail(GpuTextureView gpuTextureView, GpuTextureView gpuTextureView2, GpuTextureView textureView, GpuTextureView textureView2, GpuTextureView textureView3) {
        GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
        RenderPass renderPass = commandEncoder.createRenderPass(() -> "minecraft:burn_trail_pass", gpuTextureView, OptionalInt.of(0));

        try {
            renderPass.setPipeline(RENDER_PIPELINE_2);
            renderPass.setVertexBuffer(0, this.buffer2);
            renderPass.bindTexture("TrailSampler", gpuTextureView2, gpuSampler);
            renderPass.bindTexture("GlowSampler", textureView, gpuSampler);
            renderPass.bindTexture("HandSampler", textureView2, gpuSampler);
            renderPass.bindTexture("MaskSampler", textureView3, gpuSampler);
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
            renderPass.setUniform("BurnData", this.buffer);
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

    public void updateUniforms(
        int textureWidth,
        int textureHeight,
        boolean fireFillMode,
        float fireRadius,
        float fireStrength,
        float fireSpeed,
        float fireColorMix,
        float var8,
        float fireHeight,
        float fireSpeed2,
        float fireTrailStrength,
        int fireColor,
        float fireStrength2
    ) {
        this.ensureInitialized();
        this.byteBuffer.clear();
        float f = (float)(System.currentTimeMillis() % 100000L) / 1000.0F;
        this.byteBuffer.putFloat((float)textureWidth);
        this.byteBuffer.putFloat((float)textureHeight);
        this.byteBuffer.putFloat(f);
        this.byteBuffer.putFloat(fireFillMode ? 1.0F : 0.0F);
        this.byteBuffer.putFloat(fireRadius);
        this.byteBuffer.putFloat(fireStrength);
        this.byteBuffer.putFloat(fireSpeed);
        this.byteBuffer.putFloat(fireColorMix);
        this.byteBuffer.putFloat(var8);
        this.byteBuffer.putFloat(fireHeight);
        this.byteBuffer.putFloat(fireSpeed2);
        this.byteBuffer.putFloat(fireTrailStrength);
        this.byteBuffer.putFloat((float)(fireColor >> 16 & 0xFF) / 255.0F);
        this.byteBuffer.putFloat((float)(fireColor >> 8 & 0xFF) / 255.0F);
        this.byteBuffer.putFloat((float)(fireColor & 0xFF) / 255.0F);
        this.byteBuffer.putFloat(fireStrength2);
        this.byteBuffer.flip();
        int i = this.byteBuffer.remaining();
        if (this.buffer == null || this.buffer.size() < (long)i) {
            if (this.buffer != null) {
                this.buffer.close();
            }

            this.buffer = RenderSystem.getDevice().createBuffer(() -> "minecraft:burn_uniform", 136, (long)i);
        }

        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        commandEncoder.writeToBuffer(this.buffer.slice(), this.byteBuffer);
    }

    public void renderGlow(GpuTextureView textureView, GpuTextureView textureView2, GpuTextureView textureView3) {
        GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
        RenderPass renderPass = commandEncoder.createRenderPass(() -> "minecraft:burn_glow_pass", textureView, OptionalInt.of(0));

        try {
            renderPass.setPipeline(RENDER_PIPELINE);
            renderPass.setVertexBuffer(0, this.buffer2);
            renderPass.bindTexture("HandSampler", textureView2, gpuSampler);
            renderPass.bindTexture("MaskSampler", textureView3, gpuSampler);
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
            renderPass.setUniform("BurnData", this.buffer);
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
}
