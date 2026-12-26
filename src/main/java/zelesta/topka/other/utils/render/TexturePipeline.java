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
    private static final Identifier IDENTIFIER = Identifier.of("client", "pipeline/texture");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "core/texture");
    private static final Identifier IDENTIFIER_3 = Identifier.of("client", "core/texture");
    private static final float FLOAT_VALUE = 2.0F;
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(IDENTIFIER)
            .withVertexShader(IDENTIFIER_2)
            .withFragmentShader(IDENTIFIER_3)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("TextureData", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/texture_glow"))
            .withVertexShader(IDENTIFIER_2)
            .withFragmentShader(IDENTIFIER_3)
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
    private GpuBuffer gpuBuffer;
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
    public void drawBatch(RenderPass var1) {
        this.drawSegment(var1, this.arrayList.size() - this.intValue2);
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

        for (GpuTextureView gputextureview : this.map.values()) {
            if (!gputextureview.isClosed()) {
                gputextureview.close();
            }
        }

        this.map.clear();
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

    public void drawGlowTexture(
        Identifier var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        int[] var10,
        float[] var11,
        float var12,
        float var13
    ) {
        this.priv_usp(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, RENDER_PIPELINE_2, FilterMode.LINEAR);
    }

    public void drawTexture(
        Identifier var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        int[] var10,
        float[] var11,
        float var12,
        float var13
    ) {
        this.drawTexture(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, FilterMode.LINEAR);
    }

    public void drawTexture(
        Identifier var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        int[] var10,
        float[] var11,
        float var12,
        float var13,
        FilterMode var14
    ) {
        this.priv_vsp(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, RENDER_PIPELINE, var14, false);
    }

    public void drawTexture(
        Identifier var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        int[] var10,
        float[] var11,
        float var12
    ) {
        this.drawTexture(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, 0.0F, FilterMode.LINEAR);
    }

    public void drawTexture(
        Identifier var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        int[] var10,
        float[] var11,
        float var12,
        float var13,
        FilterMode var14,
        boolean var15
    ) {
        this.priv_vsp(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, RENDER_PIPELINE, var14, var15);
    }

    @Override
    public boolean segmentsFull() {
        return this.arrayList.size() >= 63;
    }

    @Override
    public void drawSegment(RenderPass var1, int var2) {
        RenderPipeline renderpipeline = null;

        for (int i = this.intValue2 + var2; this.intValue2 < i; this.intValue2++) {
            TexturePipeline.Data_hx texturepipeline$data_hx = this.arrayList.get(this.intValue2);
            if (!texturepipeline$data_hx.view().isClosed()) {
                if (texturepipeline$data_hx.pipeline() != renderpipeline) {
                    var1.setPipeline(texturepipeline$data_hx.pipeline());
                    var1.setVertexBuffer(0, this.gpuBuffer);
                    renderpipeline = texturepipeline$data_hx.pipeline();
                }

                GpuSampler gpusampler = RenderSystem.getSamplerCache().get(texturepipeline$data_hx.filterMode(), texturepipeline$data_hx.mipmaps());
                var1.bindTexture("Sampler0", texturepipeline$data_hx.view(), gpusampler);
                var1.setUniform("TextureData", texturepipeline$data_hx.uniformBuffer());
                var1.draw(0, 6);
            }
        }
    }

    @Override
    public void uploadBatch(CommandEncoder var1) {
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

    private void priv_esp() {
        if (!this.flag) {
            this.byteBuffer = MemoryUtil.memAlloc(8208);
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
            bytebuffer.putInt(0);
            bytebuffer.flip();
            this.gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "minecraft:texture_dummy_vertex", 32, bytebuffer);
            MemoryUtil.memFree(bytebuffer);
            this.gpuBuffers = new GpuBuffer[64];
            this.flag = true;
        }
    }

    private GpuBuffer priv_isp() {
        GpuBuffer gpubuffer = this.gpuBuffers[this.intValue];
        if (gpubuffer == null) {
            int i = this.intValue;
            gpubuffer = RenderSystem.getDevice().createBuffer(() -> "minecraft:texture_uniform_" + i, 136, 8208L);
            this.gpuBuffers[this.intValue] = gpubuffer;
        }

        this.intValue = (this.intValue + 1) % 64;
        return gpubuffer;
    }

    private void priv_vsp(
        Identifier var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        int[] var10,
        float[] var11,
        float var12,
        float var13,
        RenderPipeline var14,
        FilterMode var15,
        boolean var16
    ) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.getFramebuffer() != null) {
            AbstractTexture abstracttexture = minecraftclient.getTextureManager().getTexture(var1);
            if (abstracttexture != null) {
                GpuTexture gputexture;
                GpuTextureView gputextureview;
                try {
                    gputexture = abstracttexture.getGlTexture();
                    gputextureview = abstracttexture.getGlTextureView();
                } catch (IllegalStateException var26) {
                    return;
                }

                if (gputexture != null && !gputexture.isClosed()) {
                    this.priv_esp();
                    float f = (float)minecraftclient.getWindow().getFramebufferWidth() / 2.0F;
                    float f1 = (float)minecraftclient.getWindow().getFramebufferHeight() / 2.0F;
                    this.priv_osp(var2, var3, var4, var5, var6, var7, var8, var9, f, f1, 2.0F, var10, var11, var12, var13);
                    GpuBuffer gpubuffer = this.priv_isp();
                    RenderSystem.getDevice().createCommandEncoder().writeToBuffer(gpubuffer.slice(0L, (long)this.byteBuffer.remaining()), this.byteBuffer);
                    boolean flagx = var16 && gputexture.getMipLevels() > 1;
                    GpuTextureView gputextureview1 = gputextureview != null && !gputextureview.isClosed() ? gputextureview : this.priv_gsp(gputexture);
                    if (gputextureview1 != null && !gputextureview1.isClosed()) {
                        this.arrayList.add(new TexturePipeline.Data_hx(var14, gputextureview1, gpubuffer, var15, flagx));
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

    private void priv_osp(
        float var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        float var11,
        int[] var12,
        float[] var13,
        float var14,
        float var15
    ) {
        this.byteBuffer.clear();
        this.byteBuffer.putFloat(var9);
        this.byteBuffer.putFloat(var10);
        this.byteBuffer.putFloat(var14);
        this.byteBuffer.putFloat(var11);
        this.byteBuffer.putFloat(var1);
        this.byteBuffer.putFloat(var2);
        this.byteBuffer.putFloat(var3);
        this.byteBuffer.putFloat(var4);
        this.byteBuffer.putFloat(var5);
        this.byteBuffer.putFloat(var6);
        this.byteBuffer.putFloat(var7);
        this.byteBuffer.putFloat(var8);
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

    private GpuTextureView priv_gsp(GpuTexture var1) {
        GpuTextureView gputextureview = this.map.get(var1);
        if (gputextureview == null || gputextureview.isClosed()) {
            this.map.entrySet().removeIf(var0 -> {
                if (!var0.getKey().isClosed() && !var0.getValue().isClosed()) {
                    return false;
                } else {
                    if (!var0.getValue().isClosed()) {
                        var0.getValue().close();
                    }

                    return true;
                }
            });
            gputextureview = RenderSystem.getDevice().createTextureView(var1);
            this.map.put(var1, gputextureview);
        }

        return gputextureview;
    }

    private void priv_usp(
        Identifier var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        int[] var10,
        float[] var11,
        float var12,
        float var13,
        RenderPipeline var14,
        FilterMode var15
    ) {
        this.priv_vsp(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, var15, false);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_hx(RenderPipeline pipeline, GpuTextureView view, GpuBuffer uniformBuffer, FilterMode filterMode, boolean mipmaps) {
    }
}
