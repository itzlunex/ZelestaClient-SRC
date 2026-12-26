package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public abstract class BatchedPipeline implements Batch2D.Owner {
    public static final float FIXED_GUI_SCALE = 2.0F;
    private static final int INT_VALUE = 16;
    private final String text;
    private final RenderPipeline renderPipeline;
    private final String text2;
    private final int intValue;
    private final int intValue2;
    private final int intValue3;
    private GpuBuffer[] gpuBuffers;
    private int intValue4 = 0;
    private GpuBuffer buffer2;
    private ByteBuffer byteBuffer;
    private boolean flag = false;
    private int count2 = 0;
    private int intValue6 = 0;
    private int intValue7 = 0;
    private final ArrayList<BatchedPipeline.Data_kc> arrayList = new ArrayList<>();

    @Override
    public final void dropDrawn() {
        this.arrayList.subList(0, this.intValue6).clear();
        this.intValue7 = this.intValue7 - this.intValue6;
        this.intValue6 = 0;
    }

    @Override
    public final void drawBatch(RenderPass renderPass) {
        this.drawSegment(renderPass, this.arrayList.size() - this.intValue6);
        this.discardBatch();
    }

    @Override
    public final boolean segmented() {
        return true;
    }

    public BatchedPipeline(String text, RenderPipeline renderPipeline, String text2, int var4, int var5, int var6) {
        this.text = text;
        this.renderPipeline = renderPipeline;
        this.text2 = text2;
        this.intValue = var4;
        this.intValue2 = 16 + var4 * var5;
        this.intValue3 = var6;
    }

    public final void flush() {
        if (this.count2 != 0 || !this.arrayList.isEmpty()) {
            Batch2D.drawImmediate(this);
        }
    }

    public void close() {
        this.count2 = 0;
        this.discardBatch();
        if (this.gpuBuffers != null) {
            for (GpuBuffer gpuBuffer : this.gpuBuffers) {
                if (gpuBuffer != null) {
                    gpuBuffer.close();
                }
            }

            this.gpuBuffers = null;
        }

        this.intValue4 = 0;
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

    @Override
    public final boolean segmentsFull() {
        return this.arrayList.size() >= this.intValue3 - 1;
    }

    @Override
    public final void drawSegment(RenderPass pass, int var2) {
        if (var2 > 0) {
            pass.setPipeline(this.renderPipeline);
            pass.setVertexBuffer(0, this.buffer2);

            for (int i = this.intValue6 + var2; this.intValue6 < i; this.intValue6++) {
                BatchedPipeline.Data_kc data = this.arrayList.get(this.intValue6);
                pass.setUniform(this.text2, data.buffer());
                pass.draw(0, data.count() * 6);
            }
        }
    }

    @Override
    public final void uploadBatch(CommandEncoder commandEncoder) {
        this.flushBatch();
    }

    @Override
    public final void discardBatch() {
        this.arrayList.clear();
        this.intValue6 = 0;
        this.intValue7 = 0;
    }

    @Override
    public final int takeSegment() {
        this.flushBatch();
        int i = this.arrayList.size() - this.intValue7;
        this.intValue7 = this.arrayList.size();
        return i;
    }

    private void ensureInitialized() {
        if (!this.flag) {
            this.byteBuffer = MemoryUtil.memAlloc(this.intValue2);
            ByteBuffer buffer = MemoryUtil.memAlloc(4);
            buffer.putInt(0);
            buffer.flip();
            this.buffer2 = RenderSystem.getDevice().createBuffer(() -> "client:" + this.text + "_dummy_vertex", 32, buffer);
            MemoryUtil.memFree(buffer);
            this.gpuBuffers = new GpuBuffer[this.intValue3];
            this.flag = true;
        }
    }

    public final ByteBuffer beginItem() {
        this.ensureInitialized();
        if (this.count2 == 0) {
            this.byteBuffer.clear();
            this.byteBuffer.position(16);
        }

        return this.byteBuffer;
    }

    public final void endItem() {
        this.count2++;
        if (Batch2D.isEnabled()) {
            Batch2D.register(this);
            if (this.count2 >= this.intValue) {
                if (this.arrayList.size() >= this.intValue3 - 1) {
                    Batch2D.flushPending();
                } else {
                    this.flushBatch();
                }
            }
        } else {
            Batch2D.drawImmediate(this);
        }
    }

    private GpuBuffer nextUniformBuffer() {
        GpuBuffer gpuBuffer = this.gpuBuffers[this.intValue4];
        if (gpuBuffer == null) {
            int i = this.intValue4;
            gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:" + this.text + "_uniform_" + i, 136, (long)this.intValue2);
            this.gpuBuffers[this.intValue4] = gpuBuffer;
        }

        this.intValue4 = (this.intValue4 + 1) % this.intValue3;
        return gpuBuffer;
    }

    private void flushBatch() {
        if (this.count2 != 0) {
            MinecraftClient client = MinecraftClient.getInstance();
            float halfFramebufferWidth = (float)client.getWindow().getFramebufferWidth() / 2.0F;
            float halfFramebufferHeight = (float)client.getWindow().getFramebufferHeight() / 2.0F;
            int i = this.byteBuffer.position();
            this.byteBuffer.position(0);
            this.byteBuffer.putFloat(halfFramebufferWidth);
            this.byteBuffer.putFloat(halfFramebufferHeight);
            this.byteBuffer.putFloat(2.0F);
            this.byteBuffer.putFloat(0.0F);
            this.byteBuffer.position(0);
            this.byteBuffer.limit(i);
            GpuBuffer buffer = this.nextUniformBuffer();
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(buffer.slice(0L, (long)this.byteBuffer.remaining()), this.byteBuffer);
            this.byteBuffer.limit(this.byteBuffer.capacity());
            this.arrayList.add(new BatchedPipeline.Data_kc(buffer, this.count2));
            this.count2 = 0;
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_kc(GpuBuffer buffer, int count) {
    }
}
