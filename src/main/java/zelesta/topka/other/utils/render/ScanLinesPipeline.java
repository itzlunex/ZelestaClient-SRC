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
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class ScanLinesPipeline {
    private static final Identifier IDENTIFIER = Identifier.of("client", "pipeline/scanlines");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "core/scanlines");
    private static final Identifier IDENTIFIER_3 = Identifier.of("client", "core/scanlines");
    private static final Vector3f VECTOR3F = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static final Vector4f VECTOR4F = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final float FLOAT_VALUE = 2.0F;
    private static final int INT_VALUE = 64;
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(IDENTIFIER)
            .withVertexShader(IDENTIFIER_2)
            .withFragmentShader(IDENTIFIER_3)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("ScanLinesData", UniformType.UNIFORM_BUFFER)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private GpuBuffer gpuBuffer;
    private GpuBuffer gpuBuffer2;
    private ByteBuffer byteBuffer;
    private boolean flag;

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

    public void draw(float var1, float var2, float var3, int var4, float var5, float var6, float var7, float var8, float var9) {
        if (!(var3 <= 0.01F) && !(var1 <= 0.0F) && !(var2 <= 0.0F) && !(var5 <= 0.0F)) {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            if (minecraftclient.getFramebuffer() != null) {
                this.priv_bbsj();
                Batch2D.flushPending();
                float f = (float)(System.currentTimeMillis() % (long)Math.max(1.0F, var8)) / Math.max(1.0F, var8);
                this.byteBuffer.clear();
                this.byteBuffer.putFloat((float)minecraftclient.getWindow().getFramebufferWidth() / 2.0F);
                this.byteBuffer.putFloat((float)minecraftclient.getWindow().getFramebufferHeight() / 2.0F);
                this.byteBuffer.putFloat(var1);
                this.byteBuffer.putFloat(var2);
                this.byteBuffer.putFloat(var5);
                this.byteBuffer.putFloat(var6);
                this.byteBuffer.putFloat(var7);
                this.byteBuffer.putFloat(var9);
                this.byteBuffer.putFloat((float)(var4 >> 16 & 0xFF) / 255.0F);
                this.byteBuffer.putFloat((float)(var4 >> 8 & 0xFF) / 255.0F);
                this.byteBuffer.putFloat((float)(var4 & 0xFF) / 255.0F);
                this.byteBuffer.putFloat(Math.max(0.0F, Math.min(1.0F, var3)));
                this.byteBuffer.putFloat(f);
                this.byteBuffer.putFloat(0.0F);
                this.byteBuffer.putFloat(0.0F);
                this.byteBuffer.putFloat(0.0F);
                this.byteBuffer.flip();
                this.priv_ask(minecraftclient);
            }
        }
    }

    private void priv_bbsj() {
        if (!this.flag) {
            this.byteBuffer = MemoryUtil.memAlloc(64);
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
            bytebuffer.putInt(0);
            bytebuffer.flip();
            this.gpuBuffer2 = RenderSystem.getDevice().createBuffer(() -> "client:scanlines_dummy_vertex", 32, bytebuffer);
            MemoryUtil.memFree(bytebuffer);
            this.flag = true;
        }
    }

    private void priv_ask(MinecraftClient var1) {
        int i = this.byteBuffer.remaining();
        if (this.gpuBuffer == null || this.gpuBuffer.size() < (long)i) {
            if (this.gpuBuffer != null) {
                this.gpuBuffer.close();
            }

            this.gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:scanlines_uniform", 136, (long)i);
        }

        CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
        commandencoder.writeToBuffer(this.gpuBuffer.slice(), this.byteBuffer);
        GpuBufferSlice gpubufferslice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
        RenderPass renderpass = commandencoder.createRenderPass(
            () -> "client:scanlines_pass", var1.getFramebuffer().getColorAttachmentView(), OptionalInt.empty(), var1.getFramebuffer().getDepthAttachmentView(), OptionalDouble.empty()
        );

        try {
            RenderStateGuard.apply(renderpass);
            renderpass.setPipeline(RENDER_PIPELINE);
            renderpass.setVertexBuffer(0, this.gpuBuffer2);
            RenderSystem.bindDefaultUniforms(renderpass);
            renderpass.setUniform("DynamicTransforms", gpubufferslice);
            renderpass.setUniform("ScanLinesData", this.gpuBuffer);
            renderpass.draw(0, 6);
        } catch (Throwable var9) {
            if (renderpass != null) {
                try {
                    renderpass.close();
                } catch (Throwable var8) {
                    var9.addSuppressed(var8);
                }
            }

            throw var9;
        }

        if (renderpass != null) {
            renderpass.close();
        }
    }
}
