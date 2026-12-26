package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class BlurPipeline implements Batch2D.Owner {
    private static final Identifier BLUR = Identifier.of("client", "pipeline/blur");
    private static final Identifier BLUR_2 = Identifier.of("client", "core/blur");
    private static final Identifier BLUR_3 = Identifier.of("client", "core/blur");
    private static final float FLOAT_VALUE = 2.0F;
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(BLUR)
            .withVertexShader(BLUR_2)
            .withFragmentShader(BLUR_3)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("BlurData", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final int INT_VALUE = 128;
    private static final int INT_VALUE_2 = 64;
    private GpuBuffer[] gpuBuffers;
    private int intValue = 0;
    private GpuBuffer buffer;
    private ByteBuffer byteBuffer;
    private boolean flag = false;
    private final ArrayList<GpuBuffer> arrayList = new ArrayList<>();

    @Override
    public int batchLayer() {
        return -1;
    }

    public void drawBlur(float var1, float var2, float var3, float var4, float alpha, float[] var6, int rectColor) {
        this.drawBlur(var1, var2, var3, var4, alpha, var6, rectColor, 0.0F, 0.0F, 0.0F, 0.0F);
    }

    @Override
    public void drawBatch(RenderPass renderPass) {
        if (!this.arrayList.isEmpty()) {
            if (!BlurredViewCache.isReady()) {
                this.arrayList.clear();
            } else {
                GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
                renderPass.setPipeline(RENDER_PIPELINE);
                renderPass.setVertexBuffer(0, this.buffer);
                renderPass.bindTexture("Sampler0", BlurredViewCache.getBlurredView(), gpuSampler);

                for (GpuBuffer gpuBuffer : this.arrayList) {
                    renderPass.setUniform("BlurData", gpuBuffer);
                    renderPass.draw(0, 6);
                }

                this.arrayList.clear();
            }
        }
    }

    public void flush() {
        if (!this.arrayList.isEmpty()) {
            Batch2D.drawImmediate(this);
        }
    }

    public void close() {
        this.arrayList.clear();
        if (this.gpuBuffers != null) {
            for (GpuBuffer gpuBuffer : this.gpuBuffers) {
                if (gpuBuffer != null) {
                    gpuBuffer.close();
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

    public void drawGlassBlur(
        float var1, float var2, float var3, float var4, float alpha, float[] var6, int rectColor, float var8, float var9, float var10, float var11
    ) {
        this.drawBlur(var1, var2, var3, var4, alpha, var6, rectColor, var8, var9, var10, var11);
    }

    @Override
    public void uploadBatch(CommandEncoder commandEncoder) {
    }

    @Override
    public void discardBatch() {
        this.arrayList.clear();
    }

    private void ensureInitialized() {
        if (!this.flag) {
            this.byteBuffer = MemoryUtil.memAlloc(128);
            ByteBuffer buffer = MemoryUtil.memAlloc(4);
            buffer.putInt(0);
            buffer.flip();
            this.buffer = RenderSystem.getDevice().createBuffer(() -> "client:blur_vertex", 32, buffer);
            MemoryUtil.memFree(buffer);
            this.gpuBuffers = new GpuBuffer[64];
            this.flag = true;
        }
    }

    private int framebufferWidth() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client != null && client.getWindow() != null
            ? (int)Math.ceil((double)client.getWindow().getFramebufferWidth() / 2.0)
            : 960;
    }

    private void writeUniforms(
        float var1,
        float var2,
        float var3,
        float var4,
        float framebufferWidth,
        float framebufferHeight,
        int cachedWidth,
        int cachedHeight,
        float var9,
        float var10,
        float[] var11,
        int rectColor,
        float var13,
        float var14,
        float var15,
        float var16
    ) {
        this.byteBuffer.clear();
        this.byteBuffer.putFloat(var1);
        this.byteBuffer.putFloat(var2);
        this.byteBuffer.putFloat(var3);
        this.byteBuffer.putFloat(var4);
        this.byteBuffer.putFloat(framebufferWidth);
        this.byteBuffer.putFloat(framebufferHeight);
        this.byteBuffer.putFloat(var9);
        this.byteBuffer.putFloat(var10);
        this.byteBuffer.putFloat((float)cachedWidth);
        this.byteBuffer.putFloat((float)cachedHeight);
        this.byteBuffer.putFloat(0.0F);
        this.byteBuffer.putFloat(0.0F);
        this.byteBuffer.putFloat(var11[0]);
        this.byteBuffer.putFloat(var11[1]);
        this.byteBuffer.putFloat(var11[2]);
        this.byteBuffer.putFloat(var11[3]);
        float f = (float)(rectColor >> 24 & 0xFF) / 255.0F;
        float f1 = (float)(rectColor >> 16 & 0xFF) / 255.0F;
        float f2 = (float)(rectColor >> 8 & 0xFF) / 255.0F;
        float f3 = (float)(rectColor & 0xFF) / 255.0F;
        this.byteBuffer.putFloat(f1);
        this.byteBuffer.putFloat(f2);
        this.byteBuffer.putFloat(f3);
        this.byteBuffer.putFloat(f);
        this.byteBuffer.putFloat(Math.max(0.0F, var13));
        this.byteBuffer.putFloat(Math.max(0.0F, var14));
        this.byteBuffer.putFloat(Math.max(0.0F, var15));
        this.byteBuffer.putFloat(Math.max(0.0F, var16));
        this.byteBuffer.flip();
    }

    private void drawBlur(float var1, float var2, float var3, float var4, float alpha, float[] var6, int rectColor, float var8, float var9, float var10, float var11) {
        BlurredViewCache.ensure();
        if (BlurredViewCache.isReady()) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.getFramebuffer() != null) {
                this.ensureInitialized();
                int cachedWidth = BlurredViewCache.getCachedWidth();
                int cachedHeight = BlurredViewCache.getCachedHeight();
                int framebufferWidth = this.framebufferWidth();
                int framebufferHeight = this.framebufferHeight();
                this.writeUniforms(var1, var2, var3, var4, (float)framebufferWidth, (float)framebufferHeight, cachedWidth, cachedHeight, 2.0F, alpha, var6, rectColor, var8, var9, var10, var11);
                GpuBuffer gpuBuffer = this.nextUniformBuffer();
                RenderSystem.getDevice().createCommandEncoder().writeToBuffer(gpuBuffer.slice(0L, (long)this.byteBuffer.remaining()), this.byteBuffer);
                this.arrayList.add(gpuBuffer);
                if (Batch2D.isEnabled()) {
                    Batch2D.register(this);
                    if (this.arrayList.size() >= 64) {
                        Batch2D.drawImmediate(this);
                    }
                } else {
                    Batch2D.flushPending();
                    Batch2D.drawImmediate(this);
                }
            }
        }
    }

    private GpuBuffer nextUniformBuffer() {
        GpuBuffer gpuBuffer = this.gpuBuffers[this.intValue];
        if (gpuBuffer == null) {
            int i = this.intValue;
            gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:blur_uniform_" + i, 136, 128L);
            this.gpuBuffers[this.intValue] = gpuBuffer;
        }

        this.intValue = (this.intValue + 1) % 64;
        return gpuBuffer;
    }

    private int framebufferHeight() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client != null && client.getWindow() != null
            ? (int)Math.ceil((double)client.getWindow().getFramebufferHeight() / 2.0)
            : 540;
    }

    public boolean hasPending() {
        return !this.arrayList.isEmpty();
    }
}
