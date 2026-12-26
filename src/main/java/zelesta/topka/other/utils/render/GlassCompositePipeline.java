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
public class GlassCompositePipeline {
    private static final Identifier GLASS_COMPOSITE = Identifier.of("client", "pipeline/glass_composite");
    private static final Identifier GLASS_COMPOSITE_2 = Identifier.of("client", "core/glass_composite");
    private static final Identifier GLASS_COMPOSITE_3 = Identifier.of("client", "core/glass_composite");
    private static final BlendFunction BLEND_FUNCTION = new BlendFunction(SourceFactor.ONE, DestFactor.ZERO, SourceFactor.ONE, DestFactor.ZERO);
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(GLASS_COMPOSITE)
            .withVertexShader(GLASS_COMPOSITE_2)
            .withFragmentShader(GLASS_COMPOSITE_3)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("GlassData", UniformType.UNIFORM_BUFFER)
            .withSampler("SceneSampler")
            .withSampler("BlurSampler")
            .withSampler("MaskSampler")
            .withBlend(BLEND_FUNCTION)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final Vector4f VECTOR4F = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final Vector3f VECTOR3F = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static final int INT_VALUE = 80;
    private GpuBuffer buffer;
    private GpuBuffer buffer2;
    private ByteBuffer byteBuffer;
    private boolean flag = false;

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

    public void composite(
        GpuTextureView colorAttachmentView,
        GpuTextureView textureView,
        GpuTextureView textureView2,
        GpuTextureView textureView3,
        int textureWidth,
        int textureHeight,
        float saturation,
        boolean reflect,
        int tintColor,
        float tintIntensity,
        float var11,
        float edgeSoftness,
        float iceIntensity,
        float frostScale,
        float crackIntensity,
        float smokeAmount,
        float smokeScale,
        float smokeSpeed,
        float smokeReach
    ) {
        this.ensureInitialized();
        this.writeUniforms(textureWidth, textureHeight, saturation, reflect, tintColor, tintIntensity, var11, edgeSoftness, iceIntensity, frostScale, crackIntensity, smokeAmount, smokeScale, smokeSpeed, smokeReach);
        int i = this.byteBuffer.remaining();
        if (this.buffer == null || this.buffer.size() < (long)i) {
            if (this.buffer != null) {
                this.buffer.close();
            }

            this.buffer = RenderSystem.getDevice().createBuffer(() -> "minecraft:glass_composite_uniform", 136, (long)i);
        }

        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        commandEncoder.writeToBuffer(this.buffer.slice(), this.byteBuffer);
        GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
        GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
        RenderPass renderPass = commandEncoder.createRenderPass(() -> "minecraft:glass_composite_pass", colorAttachmentView, OptionalInt.empty());

        try {
            renderPass.setPipeline(RENDER_PIPELINE);
            renderPass.setVertexBuffer(0, this.buffer2);
            renderPass.bindTexture("SceneSampler", textureView, gpuSampler);
            renderPass.bindTexture("BlurSampler", textureView2, gpuSampler);
            renderPass.bindTexture("MaskSampler", textureView3, gpuSampler);
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
            renderPass.setUniform("GlassData", this.buffer);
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

    private void ensureInitialized() {
        if (!this.flag) {
            this.byteBuffer = MemoryUtil.memAlloc(80);
            ByteBuffer buffer = MemoryUtil.memAlloc(4);
            buffer.putInt(0);
            buffer.flip();
            this.buffer2 = RenderSystem.getDevice().createBuffer(() -> "minecraft:glass_composite_dummy_vertex", 32, buffer);
            MemoryUtil.memFree(buffer);
            this.flag = true;
        }
    }

    private void writeUniforms(
        int textureWidth,
        int textureHeight,
        float saturation,
        boolean reflect,
        int tintColor,
        float tintIntensity,
        float var7,
        float edgeSoftness,
        float iceIntensity,
        float frostScale,
        float crackIntensity,
        float smokeAmount,
        float smokeScale,
        float smokeSpeed,
        float smokeReach
    ) {
        this.byteBuffer.clear();
        this.byteBuffer.putFloat((float)textureWidth);
        this.byteBuffer.putFloat((float)textureHeight);
        this.byteBuffer.putFloat(saturation);
        this.byteBuffer.putFloat(reflect ? 1.0F : 0.0F);
        float f = (float)(tintColor >> 24 & 0xFF) / 255.0F;
        float f1 = (float)(tintColor >> 16 & 0xFF) / 255.0F;
        float f2 = (float)(tintColor >> 8 & 0xFF) / 255.0F;
        float f3 = (float)(tintColor & 0xFF) / 255.0F;
        this.byteBuffer.putFloat(f1);
        this.byteBuffer.putFloat(f2);
        this.byteBuffer.putFloat(f3);
        this.byteBuffer.putFloat(f);
        this.byteBuffer.putFloat(tintIntensity);
        this.byteBuffer.putFloat(var7);
        this.byteBuffer.putFloat(edgeSoftness);
        this.byteBuffer.putFloat(0.0F);
        float f4 = (float)(System.currentTimeMillis() % 100000L) / 1000.0F;
        this.byteBuffer.putFloat(f4);
        this.byteBuffer.putFloat(iceIntensity);
        this.byteBuffer.putFloat(frostScale);
        this.byteBuffer.putFloat(crackIntensity);
        this.byteBuffer.putFloat(smokeAmount);
        this.byteBuffer.putFloat(smokeScale);
        this.byteBuffer.putFloat(smokeSpeed);
        this.byteBuffer.putFloat(smokeReach);
        this.byteBuffer.flip();
    }
}
