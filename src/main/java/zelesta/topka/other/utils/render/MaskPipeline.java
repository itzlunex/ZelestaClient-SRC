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
public class MaskPipeline {
    private final boolean flag;
    private static final Identifier MASK_DIFF = Identifier.of("client", "pipeline/mask_diff");
    private static final Identifier MASK_DIFF_2 = Identifier.of("client", "core/mask_diff");
    private static final Identifier MASK_DIFF_3 = Identifier.of("client", "core/mask_diff");
    private static final BlendFunction BLEND_FUNCTION = new BlendFunction(SourceFactor.ONE, DestFactor.ZERO, SourceFactor.ONE, DestFactor.ZERO);
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(MASK_DIFF)
            .withVertexShader(MASK_DIFF_2)
            .withFragmentShader(MASK_DIFF_3)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("MaskData", UniformType.UNIFORM_BUFFER)
            .withSampler("BeforeSampler")
            .withSampler("AfterSampler")
            .withSampler("DepthBeforeSampler")
            .withSampler("DepthAfterSampler")
            .withBlend(BLEND_FUNCTION)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final Vector4f VECTOR4F = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final Vector3f VECTOR3F = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static final int INT_VALUE = 32;
    private GpuBuffer buffer;
    private GpuBuffer buffer2;
    private ByteBuffer byteBuffer;
    private boolean flag2 = false;

    private void writeUniforms(int textureWidth, int textureHeight, int color, boolean solidColor, float var5) {
        this.byteBuffer.clear();
        this.byteBuffer.putFloat((float)textureWidth);
        this.byteBuffer.putFloat((float)textureHeight);
        this.byteBuffer.putFloat(this.flag ? 1.0F : 0.0F);
        this.byteBuffer.putFloat(solidColor ? 1.0F : 0.0F);
        this.byteBuffer.putFloat((float)(color >> 16 & 0xFF) / 255.0F);
        this.byteBuffer.putFloat((float)(color >> 8 & 0xFF) / 255.0F);
        this.byteBuffer.putFloat((float)(color & 0xFF) / 255.0F);
        this.byteBuffer.putFloat(var5);
        this.byteBuffer.flip();
    }

    private void ensureInitialized() {
        if (!this.flag2) {
            this.byteBuffer = MemoryUtil.memAlloc(32);
            ByteBuffer buffer = MemoryUtil.memAlloc(4);
            buffer.putInt(0);
            buffer.flip();
            this.buffer2 = RenderSystem.getDevice().createBuffer(() -> "minecraft:mask_diff_dummy_vertex", 32, buffer);
            MemoryUtil.memFree(buffer);
            this.flag2 = true;
        }
    }

    public MaskPipeline() {
        this(false);
    }

    public MaskPipeline(boolean var1) {
        this.flag = var1;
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

        this.flag2 = false;
    }

    public void createMask(GpuTextureView textureView, GpuTextureView textureView2, GpuTextureView textureView3, GpuTextureView textureView4, GpuTextureView textureView5, int textureWidth, int textureHeight) {
        this.createMask(textureView, textureView2, textureView3, textureView4, textureView5, textureWidth, textureHeight, 0, false, 0.0F);
    }

    public void createMask(
        GpuTextureView textureView,
        GpuTextureView textureView2,
        GpuTextureView textureView3,
        GpuTextureView textureView4,
        GpuTextureView textureView5,
        int textureWidth,
        int textureHeight,
        int color,
        boolean solidColor,
        float var10
    ) {
        this.ensureInitialized();
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
        GpuSampler gpuSampler2 = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
        this.writeUniforms(textureWidth, textureHeight, color, solidColor, var10);
        int i = this.byteBuffer.remaining();
        if (this.buffer == null || this.buffer.size() < (long)i) {
            if (this.buffer != null) {
                this.buffer.close();
            }

            this.buffer = RenderSystem.getDevice().createBuffer(() -> "minecraft:mask_diff_uniform", 136, (long)i);
        }

        commandEncoder.writeToBuffer(this.buffer.slice(), this.byteBuffer);
        GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
        RenderPass renderPass = commandEncoder.createRenderPass(() -> "minecraft:mask_diff_pass", textureView, OptionalInt.of(0));

        try {
            renderPass.setPipeline(RENDER_PIPELINE);
            renderPass.setVertexBuffer(0, this.buffer2);
            renderPass.bindTexture("BeforeSampler", textureView2, gpuSampler);
            renderPass.bindTexture("AfterSampler", textureView3, gpuSampler);
            renderPass.bindTexture("DepthBeforeSampler", textureView4, gpuSampler2);
            renderPass.bindTexture("DepthAfterSampler", textureView5, gpuSampler2);
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
            renderPass.setUniform("MaskData", this.buffer);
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
