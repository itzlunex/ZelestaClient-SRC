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
    private static final Identifier IDENTIFIER = Identifier.of("client", "pipeline/mask_diff");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "core/mask_diff");
    private static final Identifier IDENTIFIER_3 = Identifier.of("client", "core/mask_diff");
    private static final BlendFunction BLEND_FUNCTION = new BlendFunction(SourceFactor.ONE, DestFactor.ZERO, SourceFactor.ONE, DestFactor.ZERO);
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(IDENTIFIER)
            .withVertexShader(IDENTIFIER_2)
            .withFragmentShader(IDENTIFIER_3)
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
    private GpuBuffer gpuBuffer;
    private GpuBuffer gpuBuffer2;
    private ByteBuffer byteBuffer;
    private boolean flag2 = false;

    private void priv_tsf(int var1, int var2, int var3, boolean var4, float var5) {
        this.byteBuffer.clear();
        this.byteBuffer.putFloat((float)var1);
        this.byteBuffer.putFloat((float)var2);
        this.byteBuffer.putFloat(this.flag ? 1.0F : 0.0F);
        this.byteBuffer.putFloat(var4 ? 1.0F : 0.0F);
        this.byteBuffer.putFloat((float)(var3 >> 16 & 0xFF) / 255.0F);
        this.byteBuffer.putFloat((float)(var3 >> 8 & 0xFF) / 255.0F);
        this.byteBuffer.putFloat((float)(var3 & 0xFF) / 255.0F);
        this.byteBuffer.putFloat(var5);
        this.byteBuffer.flip();
    }

    private void priv_bsf() {
        if (!this.flag2) {
            this.byteBuffer = MemoryUtil.memAlloc(32);
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
            bytebuffer.putInt(0);
            bytebuffer.flip();
            this.gpuBuffer2 = RenderSystem.getDevice().createBuffer(() -> "minecraft:mask_diff_dummy_vertex", 32, bytebuffer);
            MemoryUtil.memFree(bytebuffer);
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

        this.flag2 = false;
    }

    public void createMask(GpuTextureView var1, GpuTextureView var2, GpuTextureView var3, GpuTextureView var4, GpuTextureView var5, int var6, int var7) {
        this.createMask(var1, var2, var3, var4, var5, var6, var7, 0, false, 0.0F);
    }

    public void createMask(
        GpuTextureView var1,
        GpuTextureView var2,
        GpuTextureView var3,
        GpuTextureView var4,
        GpuTextureView var5,
        int var6,
        int var7,
        int var8,
        boolean var9,
        float var10
    ) {
        this.priv_bsf();
        CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
        GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
        GpuSampler gpusampler1 = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
        this.priv_tsf(var6, var7, var8, var9, var10);
        int i = this.byteBuffer.remaining();
        if (this.gpuBuffer == null || this.gpuBuffer.size() < (long)i) {
            if (this.gpuBuffer != null) {
                this.gpuBuffer.close();
            }

            this.gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "minecraft:mask_diff_uniform", 136, (long)i);
        }

        commandencoder.writeToBuffer(this.gpuBuffer.slice(), this.byteBuffer);
        GpuBufferSlice gpubufferslice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
        RenderPass renderpass = commandencoder.createRenderPass(() -> "minecraft:mask_diff_pass", var1, OptionalInt.of(0));

        try {
            renderpass.setPipeline(RENDER_PIPELINE);
            renderpass.setVertexBuffer(0, this.gpuBuffer2);
            renderpass.bindTexture("BeforeSampler", var2, gpusampler);
            renderpass.bindTexture("AfterSampler", var3, gpusampler);
            renderpass.bindTexture("DepthBeforeSampler", var4, gpusampler1);
            renderpass.bindTexture("DepthAfterSampler", var5, gpusampler1);
            RenderSystem.bindDefaultUniforms(renderpass);
            renderpass.setUniform("DynamicTransforms", gpubufferslice);
            renderpass.setUniform("MaskData", this.gpuBuffer);
            renderpass.draw(0, 6);
        } catch (Throwable var20) {
            if (renderpass != null) {
                try {
                    renderpass.close();
                } catch (Throwable var19) {
                    var20.addSuppressed(var19);
                }
            }

            throw var20;
        }

        if (renderpass != null) {
            renderpass.close();
        }
    }
}
