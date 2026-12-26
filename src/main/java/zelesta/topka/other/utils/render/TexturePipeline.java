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
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class TexturePipeline implements Batch2D.Owner {
    private static final Identifier TEXTURE = Identifier.of("client", "pipeline/texture");
    private static final Identifier TEXTURE_2 = Identifier.of("client", "core/texture");
    private static final Identifier TEXTURE_3 = Identifier.of("client", "core/texture");
    private static final float FLOAT_VALUE = 2.0F;
    private static final RenderPipeline PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(TEXTURE)
            .withVertexShader(TEXTURE_2)
            .withFragmentShader(TEXTURE_3)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("TextureData", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final RenderPipeline PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/texture_glow"))
            .withVertexShader(TEXTURE_2)
            .withFragmentShader(TEXTURE_3)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("TextureData", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withBlend(BlendFunction.LIGHTNING)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final int INT_VALUE = 8208;
    private static final int INT_VALUE_2 = 64;
    private GpuBuffer[] gpuBuffers;
    private int intValue = 0;
    private GpuBuffer buffer;
    private ByteBuffer byteBuffer;
    private boolean flag = false;
    private final ArrayList<TexturePipeline.Data_hx> arrayList = new ArrayList<>();
    private int intValue2 = 0;
    private int intValue3 = 0;
    private final Map<GpuTexture, GpuTextureView> map = new HashMap<>();

    @Override
    public int batchLayer() {
        return 2;
    }

    @Override
    public void dropDrawn() {
        this.arrayList.subList(0, this.intValue2).clear();
        this.intValue3 = this.intValue3 - this.intValue2;
        this.intValue2 = 0;
    }

    @Override
    public void drawBatch(RenderPass renderPass) {
        this.drawSegment(renderPass, this.arrayList.size() - this.intValue2);
        this.discardBatch();
    }

    @Override
    public boolean segmented() {
        return true;
    }

    public void flush() {
        if (!this.arrayList.isEmpty()) {
            Batch2D.drawImmediate(this);
        }
    }

    public void close() {
        this.discardBatch();

        for (GpuTextureView gpuTextureView : this.map.values()) {
            if (!gpuTextureView.isClosed()) {
                gpuTextureView.close();
            }
        }

        this.map.clear();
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

    public void drawGlowTexture(
        Identifier arrow,
        float var2,
        float var3,
        float var4,
        float var5,
        float u1,
        float v1,
        float u2,
        float v2,
        int[] var10,
        float[] var11,
        float alpha,
        float var13
    ) {
        this.queueTexture(arrow, var2, var3, var4, var5, u1, v1, u2, v2, var10, var11, alpha, var13, PIPELINE_2, FilterMode.LINEAR);
    }

    public void drawTexture(
        Identifier arrow,
        float var2,
        float var3,
        float var4,
        float var5,
        float u1,
        float v1,
        float u2,
        float v2,
        int[] var10,
        float[] var11,
        float alpha,
        float var13
    ) {
        this.drawTexture(arrow, var2, var3, var4, var5, u1, v1, u2, v2, var10, var11, alpha, var13, FilterMode.LINEAR);
    }

    public void drawTexture(
        Identifier arrow,
        float var2,
        float var3,
        float var4,
        float var5,
        float u1,
        float v1,
        float u2,
        float v2,
        int[] var10,
        float[] var11,
        float alpha,
        float var13,
        FilterMode linear
    ) {
        this.drawTexture(arrow, var2, var3, var4, var5, u1, v1, u2, v2, var10, var11, alpha, var13, PIPELINE, linear, false);
    }

    public void drawTexture(
        Identifier arrow,
        float var2,
        float var3,
        float var4,
        float var5,
        float u1,
        float v1,
        float u2,
        float v2,
        int[] var10,
        float[] var11,
        float alpha
    ) {
        this.drawTexture(arrow, var2, var3, var4, var5, u1, v1, u2, v2, var10, var11, alpha, 0.0F, FilterMode.LINEAR);
    }

    public void drawTexture(
        Identifier arrow,
        float var2,
        float var3,
        float var4,
        float var5,
        float u1,
        float v1,
        float u2,
        float v2,
        int[] var10,
        float[] var11,
        float alpha,
        float var13,
        FilterMode linear,
        boolean var15
    ) {
        this.drawTexture(arrow, var2, var3, var4, var5, u1, v1, u2, v2, var10, var11, alpha, var13, PIPELINE, linear, var15);
    }

    @Override
    public boolean segmentsFull() {
        return this.arrayList.size() >= 63;
    }

    @Override
    public void drawSegment(RenderPass pass, int var2) {
        RenderPipeline renderPipeline = null;

        for (int i = this.intValue2 + var2; this.intValue2 < i; this.intValue2++) {
            TexturePipeline.Data_hx data = this.arrayList.get(this.intValue2);
            if (!data.view().isClosed()) {
                if (data.pipeline() != renderPipeline) {
                    pass.setPipeline(data.pipeline());
                    pass.setVertexBuffer(0, this.buffer);
                    renderPipeline = data.pipeline();
                }

                GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(data.filterMode(), data.mipmaps());
                pass.bindTexture("Sampler0", data.view(), gpuSampler);
                pass.setUniform("TextureData", data.uniformBuffer());
                pass.draw(0, 6);
            }
        }
    }

    @Override
    public void uploadBatch(CommandEncoder commandEncoder) {
    }

    @Override
    public void discardBatch() {
        this.arrayList.clear();
        this.intValue2 = 0;
        this.intValue3 = 0;
    }

    @Override
    public int takeSegment() {
        int i = this.arrayList.size() - this.intValue3;
        this.intValue3 = this.arrayList.size();
        return i;
    }

    private void ensureInitialized() {
        if (!this.flag) {
            this.byteBuffer = MemoryUtil.memAlloc(8208);
            ByteBuffer buffer = MemoryUtil.memAlloc(4);
            buffer.putInt(0);
            buffer.flip();
            this.buffer = RenderSystem.getDevice().createBuffer(() -> "minecraft:texture_dummy_vertex", 32, buffer);
            MemoryUtil.memFree(buffer);
            this.gpuBuffers = new GpuBuffer[64];
            this.flag = true;
        }
    }

    private GpuBuffer nextUniformBuffer() {
        GpuBuffer gpuBuffer = this.gpuBuffers[this.intValue];
        if (gpuBuffer == null) {
            int i = this.intValue;
            gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "minecraft:texture_uniform_" + i, 136, 8208L);
            this.gpuBuffers[this.intValue] = gpuBuffer;
        }

        this.intValue = (this.intValue + 1) % 64;
        return gpuBuffer;
    }

    private void drawTexture(
        Identifier arrow,
        float var2,
        float var3,
        float var4,
        float var5,
        float u1,
        float v1,
        float u2,
        float v2,
        int[] var10,
        float[] var11,
        float alpha,
        float var13,
        RenderPipeline pipeline,
        FilterMode filterMode,
        boolean var16
    ) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getFramebuffer() != null) {
            AbstractTexture texture = client.getTextureManager().getTexture(arrow);
            if (texture != null) {
                GpuTexture glTexture;
                GpuTextureView glTextureView;
                try {
                    glTexture = texture.getGlTexture();
                    glTextureView = texture.getGlTextureView();
                } catch (IllegalStateException illegalStateException) {
                    return;
                }

                if (glTexture != null && !glTexture.isClosed()) {
                    this.ensureInitialized();
                    float halfFramebufferWidth = (float)client.getWindow().getFramebufferWidth() / 2.0F;
                    float halfFramebufferHeight = (float)client.getWindow().getFramebufferHeight() / 2.0F;
                    this.writeUniforms(var2, var3, var4, var5, u1, v1, u2, v2, halfFramebufferWidth, halfFramebufferHeight, 2.0F, var10, var11, alpha, var13);
                    GpuBuffer uniformBuffer = this.nextUniformBuffer();
                    RenderSystem.getDevice().createCommandEncoder().writeToBuffer(uniformBuffer.slice(0L, (long)this.byteBuffer.remaining()), this.byteBuffer);
                    boolean mipmaps = var16 && glTexture.getMipLevels() > 1;
                    GpuTextureView view = glTextureView != null && !glTextureView.isClosed() ? glTextureView : this.textureViewFor(glTexture);
                    if (view != null && !view.isClosed()) {
                        this.arrayList.add(new TexturePipeline.Data_hx(pipeline, view, uniformBuffer, filterMode, mipmaps));
                        if (Batch2D.isEnabled()) {
                            Batch2D.register(this);
                            if (this.arrayList.size() >= 64) {
                                Batch2D.flushPending();
                            }
                        } else {
                            Batch2D.flushPending();
                            Batch2D.drawImmediate(this);
                        }
                    }
                }
            }
        }
    }

    private void writeUniforms(
        float var1,
        float var2,
        float var3,
        float var4,
        float u1,
        float v1,
        float u2,
        float v2,
        float halfFramebufferWidth,
        float halfFramebufferHeight,
        float var11,
        int[] var12,
        float[] var13,
        float alpha,
        float var15
    ) {
        this.byteBuffer.clear();
        this.byteBuffer.putFloat(halfFramebufferWidth);
        this.byteBuffer.putFloat(halfFramebufferHeight);
        this.byteBuffer.putFloat(alpha);
        this.byteBuffer.putFloat(var11);
        this.byteBuffer.putFloat(var1);
        this.byteBuffer.putFloat(var2);
        this.byteBuffer.putFloat(var3);
        this.byteBuffer.putFloat(var4);
        this.byteBuffer.putFloat(u1);
        this.byteBuffer.putFloat(v1);
        this.byteBuffer.putFloat(u2);
        this.byteBuffer.putFloat(v2);
        this.byteBuffer.putFloat(var13[0]);
        this.byteBuffer.putFloat(var13[1]);
        this.byteBuffer.putFloat(var13[2]);
        this.byteBuffer.putFloat(var13[3]);
        float f = (float)Math.toRadians((double)var15);
        this.byteBuffer.putFloat(f);
        this.byteBuffer.putFloat(0.0F);
        this.byteBuffer.putFloat(0.0F);
        this.byteBuffer.putFloat(0.0F);

        for (int i = 0; i < 4; i++) {
            int j = i < var12.length ? var12[i] : var12[var12.length - 1];
            float f1 = (float)(j >> 24 & 0xFF) / 255.0F;
            float f2 = (float)(j >> 16 & 0xFF) / 255.0F;
            float f3 = (float)(j >> 8 & 0xFF) / 255.0F;
            float f4 = (float)(j & 0xFF) / 255.0F;
            this.byteBuffer.putFloat(f2);
            this.byteBuffer.putFloat(f3);
            this.byteBuffer.putFloat(f4);
            this.byteBuffer.putFloat(f1);
        }

        this.byteBuffer.flip();
    }

    private GpuTextureView textureViewFor(GpuTexture glTexture) {
        GpuTextureView textureView = this.map.get(glTexture);
        if (textureView == null || textureView.isClosed()) {
            this.map.entrySet().removeIf(entry -> {
                if (!entry.getKey().isClosed() && !entry.getValue().isClosed()) {
                    return false;
                } else {
                    if (!entry.getValue().isClosed()) {
                        entry.getValue().close();
                    }

                    return true;
                }
            });
            textureView = RenderSystem.getDevice().createTextureView(glTexture);
            this.map.put(glTexture, textureView);
        }

        return textureView;
    }

    private void queueTexture(
        Identifier arrow,
        float var2,
        float var3,
        float var4,
        float var5,
        float u1,
        float v1,
        float u2,
        float v2,
        int[] var10,
        float[] var11,
        float alpha,
        float var13,
        RenderPipeline pipeline,
        FilterMode linear
    ) {
        this.drawTexture(arrow, var2, var3, var4, var5, u1, v1, u2, v2, var10, var11, alpha, var13, pipeline, linear, false);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_hx(RenderPipeline pipeline, GpuTextureView view, GpuBuffer uniformBuffer, FilterMode filterMode, boolean mipmaps) {
    }
}
