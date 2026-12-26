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
    private GpuBuffer gpuBuffer;
    private ByteBuffer byteBuffer;
    private boolean flag = false;
    private int intValue5 = 0;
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
    public final void drawBatch(RenderPass var1) {
        this.drawSegment(var1, this.arrayList.size() - this.intValue6);
        this.discardBatch();
    }

    @Override
    public final boolean segmented() {
        return true;
    }

    public BatchedPipeline(String var1, RenderPipeline var2, String var3, int var4, int var5, int var6) {
        this.text = var1;
        this.renderPipeline = var2;
        this.text2 = var3;
        this.intValue = var4;
        this.intValue2 = 16 + var4 * var5;
        this.intValue3 = var6;
    }

    public final void flush() {
        if (this.intValue5 != 0 || !this.arrayList.isEmpty()) {
            Batch2D.drawImmediate(this);
        }
    }

    public void close() {
        this.intValue5 = 0;
        this.discardBatch();
        if (this.gpuBuffers != null) {
            for (GpuBuffer gpubuffer : this.gpuBuffers) {
                if (gpubuffer != null) {
                    gpubuffer.close();
                }
            }

            this.gpuBuffers = null;
        }

        this.intValue4 = 0;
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

    @Override
    public final boolean segmentsFull() {
        return this.arrayList.size() >= this.intValue3 - 1;
    }

    @Override
    public final void drawSegment(RenderPass var1, int var2) {
        if (var2 > 0) {
            var1.setPipeline(this.renderPipeline);
            var1.setVertexBuffer(0, this.gpuBuffer);

            for (int i = this.intValue6 + var2; this.intValue6 < i; this.intValue6++) {
                BatchedPipeline.Data_kc batchedpipeline$data_kc = this.arrayList.get(this.intValue6);
                var1.setUniform(this.text2, batchedpipeline$data_kc.buffer());
                var1.draw(0, batchedpipeline$data_kc.count() * 6);
            }
        }
    }

    @Override
    public final void uploadBatch(CommandEncoder var1) {
        this.priv_wss();
    }

    @Override
    public final void discardBatch() {
        this.arrayList.clear();
        this.intValue6 = 0;
        this.intValue7 = 0;
    }

    @Override
    public final int takeSegment() {
        this.priv_wss();
        int i = this.arrayList.size() - this.intValue7;
        this.intValue7 = this.arrayList.size();
        return i;
    }

    private void priv_fss() {
        if (!this.flag) {
            this.byteBuffer = MemoryUtil.memAlloc(this.intValue2);
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
            bytebuffer.putInt(0);
            bytebuffer.flip();
            this.gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:" + this.text + "_dummy_vertex", 32, bytebuffer);
            MemoryUtil.memFree(bytebuffer);
            this.gpuBuffers = new GpuBuffer[this.intValue3];
            this.flag = true;
        }
    }

    public final ByteBuffer beginItem() {
        this.priv_fss();
        if (this.intValue5 == 0) {
            this.byteBuffer.clear();
            this.byteBuffer.position(16);
        }

        return this.byteBuffer;
    }

    public final void endItem() {
        this.intValue5++;
        if (Batch2D.isEnabled()) {
            Batch2D.register(this);
            if (this.intValue5 >= this.intValue) {
                if (this.arrayList.size() >= this.intValue3 - 1) {
                    Batch2D.flushPending();
                } else {
                    this.priv_wss();
                }
            }
        } else {
            Batch2D.drawImmediate(this);
        }
    }

    private GpuBuffer priv_pss() {
        GpuBuffer gpubuffer = this.gpuBuffers[this.intValue4];
        if (gpubuffer == null) {
            int i = this.intValue4;
            gpubuffer = RenderSystem.getDevice().createBuffer(() -> "client:" + this.text + "_uniform_" + i, 136, (long)this.intValue2);
            this.gpuBuffers[this.intValue4] = gpubuffer;
        }

        this.intValue4 = (this.intValue4 + 1) % this.intValue3;
        return gpubuffer;
    }

    private void priv_wss() {
        if (this.intValue5 != 0) {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            float f = (float)minecraftclient.getWindow().getFramebufferWidth() / 2.0F;
            float f1 = (float)minecraftclient.getWindow().getFramebufferHeight() / 2.0F;
            int i = this.byteBuffer.position();
            this.byteBuffer.position(0);
            this.byteBuffer.putFloat(f);
            this.byteBuffer.putFloat(f1);
            this.byteBuffer.putFloat(2.0F);
            this.byteBuffer.putFloat(0.0F);
            this.byteBuffer.position(0);
            this.byteBuffer.limit(i);
            GpuBuffer gpubuffer = this.priv_pss();
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(gpubuffer.slice(0L, (long)this.byteBuffer.remaining()), this.byteBuffer);
            this.byteBuffer.limit(this.byteBuffer.capacity());
            this.arrayList.add(new BatchedPipeline.Data_kc(gpubuffer, this.intValue5));
            this.intValue5 = 0;
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_kc(GpuBuffer buffer, int count) {
    }
}
