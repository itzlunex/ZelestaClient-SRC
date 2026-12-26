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
    private static final Identifier IDENTIFIER = Identifier.of("client", "pipeline/glass_composite");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "core/glass_composite");
    private static final Identifier IDENTIFIER_3 = Identifier.of("client", "core/glass_composite");
    private static final BlendFunction BLEND_FUNCTION = new BlendFunction(SourceFactor.ONE, DestFactor.ZERO, SourceFactor.ONE, DestFactor.ZERO);
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(IDENTIFIER)
            .withVertexShader(IDENTIFIER_2)
            .withFragmentShader(IDENTIFIER_3)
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
    private GpuBuffer gpuBuffer;
    private GpuBuffer gpuBuffer2;
    private ByteBuffer byteBuffer;
    private boolean flag = false;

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

    public void composite(
        GpuTextureView var1,
        GpuTextureView var2,
        GpuTextureView var3,
        GpuTextureView var4,
        int var5,
        int var6,
        float var7,
        boolean var8,
        int var9,
        float var10,
        float var11,
        float var12,
        float var13,
        float var14,
        float var15,
        float var16,
        float var17,
        float var18,
        float var19
    ) {
        this.priv_trn();
        this.priv_crn(var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, var15, var16, var17, var18, var19);
        int i = this.byteBuffer.remaining();
        if (this.gpuBuffer == null || this.gpuBuffer.size() < (long)i) {
            if (this.gpuBuffer != null) {
                this.gpuBuffer.close();
            }

            this.gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "minecraft:glass_composite_uniform", 136, (long)i);
        }

        CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
        commandencoder.writeToBuffer(this.gpuBuffer.slice(), this.byteBuffer);
        GpuBufferSlice gpubufferslice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
        GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
        RenderPass renderpass = commandencoder.createRenderPass(() -> "minecraft:glass_composite_pass", var1, OptionalInt.empty());

        try {
            renderpass.setPipeline(RENDER_PIPELINE);
            renderpass.setVertexBuffer(0, this.gpuBuffer2);
            renderpass.bindTexture("SceneSampler", var2, gpusampler);
            renderpass.bindTexture("BlurSampler", var3, gpusampler);
            renderpass.bindTexture("MaskSampler", var4, gpusampler);
            RenderSystem.bindDefaultUniforms(renderpass);
            renderpass.setUniform("DynamicTransforms", gpubufferslice);
            renderpass.setUniform("GlassData", this.gpuBuffer);
            renderpass.draw(0, 6);
        } catch (Throwable var28) {
            if (renderpass != null) {
                try {
                    renderpass.close();
                } catch (Throwable var27) {
                    var28.addSuppressed(var27);
                }
            }

            throw var28;
        }

        if (renderpass != null) {
            renderpass.close();
        }
    }

    private void priv_trn() {
        if (!this.flag) {
            this.byteBuffer = MemoryUtil.memAlloc(80);
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
            bytebuffer.putInt(0);
            bytebuffer.flip();
            this.gpuBuffer2 = RenderSystem.getDevice().createBuffer(() -> "minecraft:glass_composite_dummy_vertex", 32, bytebuffer);
            MemoryUtil.memFree(bytebuffer);
            this.flag = true;
        }
    }

    private void priv_crn(
        int var1,
        int var2,
        float var3,
        boolean var4,
        int var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        float var11,
        float var12,
        float var13,
        float var14,
        float var15
    ) {
        this.byteBuffer.clear();
        this.byteBuffer.putFloat((float)var1);
        this.byteBuffer.putFloat((float)var2);
        this.byteBuffer.putFloat(var3);
        this.byteBuffer.putFloat(var4 ? 1.0F : 0.0F);
        float f = (float)(var5 >> 24 & 0xFF) / 255.0F;
        float f1 = (float)(var5 >> 16 & 0xFF) / 255.0F;
        float f2 = (float)(var5 >> 8 & 0xFF) / 255.0F;
        float f3 = (float)(var5 & 0xFF) / 255.0F;
        this.byteBuffer.putFloat(f1);
        this.byteBuffer.putFloat(f2);
        this.byteBuffer.putFloat(f3);
        this.byteBuffer.putFloat(f);
        this.byteBuffer.putFloat(var6);
        this.byteBuffer.putFloat(var7);
        this.byteBuffer.putFloat(var8);
        this.byteBuffer.putFloat(0.0F);
        float f4 = (float)(System.currentTimeMillis() % 100000L) / 1000.0F;
        this.byteBuffer.putFloat(f4);
        this.byteBuffer.putFloat(var9);
        this.byteBuffer.putFloat(var10);
        this.byteBuffer.putFloat(var11);
        this.byteBuffer.putFloat(var12);
        this.byteBuffer.putFloat(var13);
        this.byteBuffer.putFloat(var14);
        this.byteBuffer.putFloat(var15);
        this.byteBuffer.flip();
    }
}
