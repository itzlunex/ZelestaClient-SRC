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
    private static final Identifier SCANLINES = Identifier.of("client", "pipeline/scanlines");
    private static final Identifier SCANLINES_2 = Identifier.of("client", "core/scanlines");
    private static final Identifier SCANLINES_3 = Identifier.of("client", "core/scanlines");
    private static final Vector3f VECTOR3F = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static final Vector4f VECTOR4F = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final float FLOAT_VALUE = 2.0F;
    private static final int INT_VALUE = 64;
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(SCANLINES)
            .withVertexShader(SCANLINES_2)
            .withFragmentShader(SCANLINES_3)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("ScanLinesData", UniformType.UNIFORM_BUFFER)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private GpuBuffer buffer;
    private GpuBuffer buffer2;
    private ByteBuffer byteBuffer;
    private boolean flag;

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

    public void draw(float var1, float var2, float var3, int var4, float var5, float var6, float var7, float var8, float var9) {
        if (!(var3 <= 0.01F) && !(var1 <= 0.0F) && !(var2 <= 0.0F) && !(var5 <= 0.0F)) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.getFramebuffer() != null) {
                this.ensureInitialized();
                Batch2D.flushPending();
                float f = (float)(System.currentTimeMillis() % (long)Math.max(1.0F, var8)) / Math.max(1.0F, var8);
                this.byteBuffer.clear();
                this.byteBuffer.putFloat((float)client.getWindow().getFramebufferWidth() / 2.0F);
                this.byteBuffer.putFloat((float)client.getWindow().getFramebufferHeight() / 2.0F);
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
                this.render(client);
            }
        }
    }

    private void ensureInitialized() {
        if (!this.flag) {
            this.byteBuffer = MemoryUtil.memAlloc(64);
            ByteBuffer buffer = MemoryUtil.memAlloc(4);
            buffer.putInt(0);
            buffer.flip();
            this.buffer2 = RenderSystem.getDevice().createBuffer(() -> "client:scanlines_dummy_vertex", 32, buffer);
            MemoryUtil.memFree(buffer);
            this.flag = true;
        }
    }

    private void render(MinecraftClient client) {
        int i = this.byteBuffer.remaining();
        if (this.buffer == null || this.buffer.size() < (long)i) {
            if (this.buffer != null) {
                this.buffer.close();
            }

            this.buffer = RenderSystem.getDevice().createBuffer(() -> "client:scanlines_uniform", 136, (long)i);
        }

        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        commandEncoder.writeToBuffer(this.buffer.slice(), this.byteBuffer);
        GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
        RenderPass renderPass = commandEncoder.createRenderPass(
            () -> "client:scanlines_pass", client.getFramebuffer().getColorAttachmentView(), OptionalInt.empty(), client.getFramebuffer().getDepthAttachmentView(), OptionalDouble.empty()
        );

        try {
            RenderStateGuard.apply(renderPass);
            renderPass.setPipeline(RENDER_PIPELINE);
            renderPass.setVertexBuffer(0, this.buffer2);
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
            renderPass.setUniform("ScanLinesData", this.buffer);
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
