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
    private static final Identifier IDENTIFIER = Identifier.of("client", "pipeline/scanworld_composite");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "core/scanworld_composite");
    private static final BlendFunction BLEND_FUNCTION = new BlendFunction(SourceFactor.ONE, DestFactor.ONE, SourceFactor.ONE, DestFactor.ONE);
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(IDENTIFIER)
            .withVertexShader(IDENTIFIER_2)
            .withFragmentShader(IDENTIFIER_2)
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
    private GpuBuffer gpuBuffer;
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
        if (this.gpuBuffer != null) {
            this.gpuBuffer.close();
            this.gpuBuffer = null;
        }

        if (this.byteBuffer != null) {
            MemoryUtil.memFree(this.byteBuffer);
            this.byteBuffer = null;
        }

        this.flag = false;
    }

    public void render(
        GpuTextureView var1,
        GpuTextureView var2,
        int var3,
        int var4,
        Vec3d var5,
        Vec3d var6,
        Matrix4f var7,
        Matrix4f var8,
        float var9,
        float var10,
        float var11,
        Color var12,
        Color var13,
        Color var14,
        Color var15
    ) {
        this.priv_hsx();
        this.priv_dsx(var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, var15);
        GpuBuffer gpubuffer = this.priv_ksx();
        CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
        commandencoder.writeToBuffer(gpubuffer.slice(0L, (long)this.byteBuffer.remaining()), this.byteBuffer);
        GpuBufferSlice gpubufferslice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
        GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
        RenderPass renderpass = commandencoder.createRenderPass(() -> "client:scanworld_pass", var1, OptionalInt.empty());

        try {
            renderpass.setPipeline(RENDER_PIPELINE);
            renderpass.setVertexBuffer(0, this.gpuBuffer);
            renderpass.bindTexture("DepthSampler", var2, gpusampler);
            RenderSystem.bindDefaultUniforms(renderpass);
            renderpass.setUniform("DynamicTransforms", gpubufferslice);
            renderpass.setUniform("ScanData", gpubuffer);
            renderpass.draw(0, 6);
        } catch (Throwable var24) {
            if (renderpass != null) {
                try {
                    renderpass.close();
                } catch (Throwable var23) {
                    var24.addSuppressed(var23);
                }
            }

            throw var24;
        }

        if (renderpass != null) {
            renderpass.close();
        }
    }

    private void priv_dsx(
        int var1,
        int var2,
        Vec3d var3,
        Vec3d var4,
        Matrix4f var5,
        Matrix4f var6,
        float var7,
        float var8,
        float var9,
        Color var10,
        Color var11,
        Color var12,
        Color var13
    ) {
        this.byteBuffer.clear();
        priv_rsx(this.byteBuffer, var5);
        priv_rsx(this.byteBuffer, var6);
        this.byteBuffer.putFloat((float)var3.x);
        this.byteBuffer.putFloat((float)var3.y);
        this.byteBuffer.putFloat((float)var3.z);
        this.byteBuffer.putFloat(0.0F);
        this.byteBuffer.putFloat((float)var4.x);
        this.byteBuffer.putFloat((float)var4.y);
        this.byteBuffer.putFloat((float)var4.z);
        this.byteBuffer.putFloat(var7);
        priv_qsx(this.byteBuffer, var10);
        priv_qsx(this.byteBuffer, var11);
        priv_qsx(this.byteBuffer, var12);
        priv_qsx(this.byteBuffer, var13);
        this.byteBuffer.putFloat((float)var1);
        this.byteBuffer.putFloat((float)var2);
        this.byteBuffer.putFloat(var8);
        this.byteBuffer.putFloat((float)(System.currentTimeMillis() % 1000000L) / 1000.0F);
        this.byteBuffer.putFloat(var9);
        this.byteBuffer.putFloat(0.0F);
        this.byteBuffer.putFloat(0.0F);
        this.byteBuffer.putFloat(0.0F);
        this.byteBuffer.flip();
    }

    private static void priv_qsx(ByteBuffer var0, Color var1) {
        var0.putFloat((float)var1.getRed() / 255.0F);
        var0.putFloat((float)var1.getGreen() / 255.0F);
        var0.putFloat((float)var1.getBlue() / 255.0F);
        var0.putFloat((float)var1.getAlpha() / 255.0F);
    }

    private static void priv_rsx(ByteBuffer var0, Matrix4f var1) {
        var0.putFloat(var1.m00()).putFloat(var1.m01()).putFloat(var1.m02()).putFloat(var1.m03());
        var0.putFloat(var1.m10()).putFloat(var1.m11()).putFloat(var1.m12()).putFloat(var1.m13());
        var0.putFloat(var1.m20()).putFloat(var1.m21()).putFloat(var1.m22()).putFloat(var1.m23());
        var0.putFloat(var1.m30()).putFloat(var1.m31()).putFloat(var1.m32()).putFloat(var1.m33());
    }

    private void priv_hsx() {
        if (!this.flag) {
            this.byteBuffer = MemoryUtil.memAlloc(256);
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
            bytebuffer.putInt(0).flip();
            this.gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:scanworld_dummy_vertex", 32, bytebuffer);
            MemoryUtil.memFree(bytebuffer);
            this.gpuBuffers = new GpuBuffer[16];
            this.flag = true;
        }
    }

    private GpuBuffer priv_ksx() {
        GpuBuffer gpubuffer = this.gpuBuffers[this.intValue];
        if (gpubuffer == null) {
            int i = this.intValue;
            gpubuffer = RenderSystem.getDevice().createBuffer(() -> "client:scanworld_uniform_" + i, 136, 256L);
            this.gpuBuffers[this.intValue] = gpubuffer;
        }

        this.intValue = (this.intValue + 1) % 16;
        return gpubuffer;
    }
}
