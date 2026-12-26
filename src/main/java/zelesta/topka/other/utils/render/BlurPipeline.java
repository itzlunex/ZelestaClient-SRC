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
    private static final Identifier IDENTIFIER = Identifier.of("client", "pipeline/blur");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "core/blur");
    private static final Identifier IDENTIFIER_3 = Identifier.of("client", "core/blur");
    private static final float FLOAT_VALUE = 2.0F;
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(IDENTIFIER)
            .withVertexShader(IDENTIFIER_2)
            .withFragmentShader(IDENTIFIER_3)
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
    private GpuBuffer gpuBuffer;
    private ByteBuffer byteBuffer;
    private boolean flag = false;
    private final ArrayList<GpuBuffer> arrayList = new ArrayList<>();

    @Override
    public int batchLayer() {
        return -1;
    }

    public void drawBlur(float var1, float var2, float var3, float var4, float var5, float[] var6, int var7) {
        this.priv_qri(var1, var2, var3, var4, var5, var6, var7, 0.0F, 0.0F, 0.0F, 0.0F);
    }

    @Override
    public void drawBatch(RenderPass var1) {
        if (!this.arrayList.isEmpty()) {
            if (!BlurredViewCache.isReady()) {
                this.arrayList.clear();
            } else {
                GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
                var1.setPipeline(RENDER_PIPELINE);
                var1.setVertexBuffer(0, this.gpuBuffer);
                var1.bindTexture("Sampler0", BlurredViewCache.getBlurredView(), gpusampler);

                for (GpuBuffer gpubuffer : this.arrayList) {
                    var1.setUniform("BlurData", gpubuffer);
                    var1.draw(0, 6);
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
            for (GpuBuffer gpubuffer : this.gpuBuffers) {
                if (gpubuffer != null) {
                    gpubuffer.close();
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

    public void drawGlassBlur(
        float var1, float var2, float var3, float var4, float var5, float[] var6, int var7, float var8, float var9, float var10, float var11
    ) {
        this.priv_qri(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11);
    }

    @Override
    public void uploadBatch(CommandEncoder var1) {
    }

    @Override
    public void discardBatch() {
        this.arrayList.clear();
    }

    private void priv_kri() {
        if (!this.flag) {
            this.byteBuffer = MemoryUtil.memAlloc(128);
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
            bytebuffer.putInt(0);
            bytebuffer.flip();
            this.gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:blur_vertex", 32, bytebuffer);
            MemoryUtil.memFree(bytebuffer);
            this.gpuBuffers = new GpuBuffer[64];
            this.flag = true;
        }
    }

    private int priv_jri() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        return minecraftclient != null && minecraftclient.getWindow() != null
            ? (int)Math.ceil((double)minecraftclient.getWindow().getFramebufferWidth() / 2.0)
            : 960;
    }

    private void priv_rri(
        float var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        int var7,
        int var8,
        float var9,
        float var10,
        float[] var11,
        int var12,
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
        this.byteBuffer.putFloat(var5);
        this.byteBuffer.putFloat(var6);
        this.byteBuffer.putFloat(var9);
        this.byteBuffer.putFloat(var10);
        this.byteBuffer.putFloat((float)var7);
        this.byteBuffer.putFloat((float)var8);
        this.byteBuffer.putFloat(0.0F);
        this.byteBuffer.putFloat(0.0F);
        this.byteBuffer.putFloat(var11[0]);
        this.byteBuffer.putFloat(var11[1]);
        this.byteBuffer.putFloat(var11[2]);
        this.byteBuffer.putFloat(var11[3]);
        float f = (float)(var12 >> 24 & 0xFF) / 255.0F;
        float f1 = (float)(var12 >> 16 & 0xFF) / 255.0F;
        float f2 = (float)(var12 >> 8 & 0xFF) / 255.0F;
        float f3 = (float)(var12 & 0xFF) / 255.0F;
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

    private void priv_qri(float var1, float var2, float var3, float var4, float var5, float[] var6, int var7, float var8, float var9, float var10, float var11) {
        BlurredViewCache.ensure();
        if (BlurredViewCache.isReady()) {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            if (minecraftclient.getFramebuffer() != null) {
                this.priv_kri();
                int i = BlurredViewCache.getCachedWidth();
                int j = BlurredViewCache.getCachedHeight();
                int k = this.priv_jri();
                int l = this.priv_hri();
                this.priv_rri(var1, var2, var3, var4, (float)k, (float)l, i, j, 2.0F, var5, var6, var7, var8, var9, var10, var11);
                GpuBuffer gpubuffer = this.priv_dri();
                RenderSystem.getDevice().createCommandEncoder().writeToBuffer(gpubuffer.slice(0L, (long)this.byteBuffer.remaining()), this.byteBuffer);
                this.arrayList.add(gpubuffer);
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

    private GpuBuffer priv_dri() {
        GpuBuffer gpubuffer = this.gpuBuffers[this.intValue];
        if (gpubuffer == null) {
            int i = this.intValue;
            gpubuffer = RenderSystem.getDevice().createBuffer(() -> "client:blur_uniform_" + i, 136, 128L);
            this.gpuBuffers[this.intValue] = gpubuffer;
        }

        this.intValue = (this.intValue + 1) % 64;
        return gpubuffer;
    }

    private int priv_hri() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        return minecraftclient != null && minecraftclient.getWindow() != null
            ? (int)Math.ceil((double)minecraftclient.getWindow().getFramebufferHeight() / 2.0)
            : 540;
    }

    public boolean hasPending() {
        return !this.arrayList.isEmpty();
    }
}
