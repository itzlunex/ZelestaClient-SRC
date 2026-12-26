package zelesta.topka.other.utils.render.shader;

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
import java.awt.Color;
import java.nio.ByteBuffer;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public final class ScanWorldRenderer {
    private static final Identifier SCANWORLD_COMPOSITE = Identifier.of("client", "pipeline/scanworld_composite");
    private static final Identifier SCANWORLD_COMPOSITE_2 = Identifier.of("client", "core/scanworld_composite");
    private static final BlendFunction BLEND_FUNCTION = new BlendFunction(SourceFactor.ONE, DestFactor.ONE, SourceFactor.ONE, DestFactor.ONE);
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(SCANWORLD_COMPOSITE)
            .withVertexShader(SCANWORLD_COMPOSITE_2)
            .withFragmentShader(SCANWORLD_COMPOSITE_2)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("ScanData", UniformType.UNIFORM_BUFFER)
            .withSampler("DepthSampler")
            .withBlend(BLEND_FUNCTION)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final Vector4f VECTOR4F = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final Vector3f VECTOR3F = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static final int INT_VALUE = 256;
    private static final int INT_VALUE_2 = 16;
    private GpuBuffer[] gpuBuffers;
    private int intValue;
    private GpuBuffer buffer;
    private ByteBuffer byteBuffer;
    private boolean flag;

    public void close() {
        if (this.gpuBuffers != null) {
            for (int i = 0; i < this.gpuBuffers.length; i++) {
                if (this.gpuBuffers[i] != null) {
                    this.gpuBuffers[i].close();
                    this.gpuBuffers[i] = null;
                }
            }

            this.gpuBuffers = null;
        }

        this.intValue = 0;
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

    public void render(
        GpuTextureView colorAttachmentView,
        GpuTextureView textureView,
        int textureWidth,
        int textureHeight,
        Vec3d cameraPos,
        Vec3d vec,
        Matrix4f matrix,
        Matrix4f matrix2,
        float var9,
        float width,
        float var11,
        Color outerColor,
        Color midColor,
        Color innerColor,
        Color scanlineColor
    ) {
        this.ensureInitialized();
        this.writeUniforms(textureWidth, textureHeight, cameraPos, vec, matrix, matrix2, var9, width, var11, outerColor, midColor, innerColor, scanlineColor);
        GpuBuffer gpuBuffer = this.nextUniformBuffer();
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        commandEncoder.writeToBuffer(gpuBuffer.slice(0L, (long)this.byteBuffer.remaining()), this.byteBuffer);
        GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
        GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
        RenderPass renderPass = commandEncoder.createRenderPass(() -> "client:scanworld_pass", colorAttachmentView, OptionalInt.empty());

        try {
            renderPass.setPipeline(RENDER_PIPELINE);
            renderPass.setVertexBuffer(0, this.buffer);
            renderPass.bindTexture("DepthSampler", textureView, gpuSampler);
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
            renderPass.setUniform("ScanData", gpuBuffer);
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

    private void writeUniforms(
        int textureWidth,
        int textureHeight,
        Vec3d cameraPos,
        Vec3d vec,
        Matrix4f matrix,
        Matrix4f matrix2,
        float var7,
        float width,
        float var9,
        Color outerColor,
        Color midColor,
        Color innerColor,
        Color scanlineColor
    ) {
        this.byteBuffer.clear();
        putMatrix(this.byteBuffer, matrix);
        putMatrix(this.byteBuffer, matrix2);
        this.byteBuffer.putFloat((float)cameraPos.x);
        this.byteBuffer.putFloat((float)cameraPos.y);
        this.byteBuffer.putFloat((float)cameraPos.z);
        this.byteBuffer.putFloat(0.0F);
        this.byteBuffer.putFloat((float)vec.x);
        this.byteBuffer.putFloat((float)vec.y);
        this.byteBuffer.putFloat((float)vec.z);
        this.byteBuffer.putFloat(var7);
        putColor(this.byteBuffer, outerColor);
        putColor(this.byteBuffer, midColor);
        putColor(this.byteBuffer, innerColor);
        putColor(this.byteBuffer, scanlineColor);
        this.byteBuffer.putFloat((float)textureWidth);
        this.byteBuffer.putFloat((float)textureHeight);
        this.byteBuffer.putFloat(width);
        this.byteBuffer.putFloat((float)(System.currentTimeMillis() % 1000000L) / 1000.0F);
        this.byteBuffer.putFloat(var9);
        this.byteBuffer.putFloat(0.0F);
        this.byteBuffer.putFloat(0.0F);
        this.byteBuffer.putFloat(0.0F);
        this.byteBuffer.flip();
    }

    private static void putColor(ByteBuffer buffer, Color color) {
        buffer.putFloat((float)color.getRed() / 255.0F);
        buffer.putFloat((float)color.getGreen() / 255.0F);
        buffer.putFloat((float)color.getBlue() / 255.0F);
        buffer.putFloat((float)color.getAlpha() / 255.0F);
    }

    private static void putMatrix(ByteBuffer buffer, Matrix4f matrix) {
        buffer.putFloat(matrix.m00()).putFloat(matrix.m01()).putFloat(matrix.m02()).putFloat(matrix.m03());
        buffer.putFloat(matrix.m10()).putFloat(matrix.m11()).putFloat(matrix.m12()).putFloat(matrix.m13());
        buffer.putFloat(matrix.m20()).putFloat(matrix.m21()).putFloat(matrix.m22()).putFloat(matrix.m23());
        buffer.putFloat(matrix.m30()).putFloat(matrix.m31()).putFloat(matrix.m32()).putFloat(matrix.m33());
    }

    private void ensureInitialized() {
        if (!this.flag) {
            this.byteBuffer = MemoryUtil.memAlloc(256);
            ByteBuffer buffer = MemoryUtil.memAlloc(4);
            buffer.putInt(0).flip();
            this.buffer = RenderSystem.getDevice().createBuffer(() -> "client:scanworld_dummy_vertex", 32, buffer);
            MemoryUtil.memFree(buffer);
            this.gpuBuffers = new GpuBuffer[16];
            this.flag = true;
        }
    }

    private GpuBuffer nextUniformBuffer() {
        GpuBuffer gpuBuffer = this.gpuBuffers[this.intValue];
        if (gpuBuffer == null) {
            int i = this.intValue;
            gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:scanworld_uniform_" + i, 136, 256L);
            this.gpuBuffers[this.intValue] = gpuBuffer;
        }

        this.intValue = (this.intValue + 1) % 16;
        return gpuBuffer;
    }
}
