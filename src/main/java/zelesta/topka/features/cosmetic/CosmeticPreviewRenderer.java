package zelesta.topka.features.cosmetic;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.RenderSystem.ShapeIndexBuffer;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryUtil;
import zelesta.topka.other.utils.render.Batch2D;

@Environment(EnvType.CLIENT)
public final class CosmeticPreviewRenderer implements Batch2D.Owner {
    public static final CosmeticPreviewRenderer INSTANCE = new CosmeticPreviewRenderer();
    private static final float FLOAT_VALUE = 2.0F;
    private static final int INT_VALUE = 24;
    private static final int INT_VALUE_2 = 96;
    private static final int INT_VALUE_3 = 80;
    private static final int INT_VALUE_4 = 2048;
    public static final RenderPipeline TEXTURED = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(CosmeticResources.id("pipeline/cosmetic_preview"))
            .withVertexShader(Identifier.of("client", "core/cosmetic_preview"))
            .withFragmentShader(Identifier.of("client", "core/cosmetic_preview"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withUniform("PreviewData", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(true)
            .withCull(false)
            .build()
    );
    public static final RenderPipeline STARFIELD = priv_vbw("cape_starfield");
    public static final RenderPipeline HOLY = priv_vbw("cape_holy");
    private final List<CosmeticPreviewRenderer.Data_na> list = new ArrayList<>();
    private final List<AbstractTexture> list2 = new ArrayList<>();
    private final Matrix4f matrix4f = new Matrix4f();
    private ByteBuffer byteBuffer = MemoryUtil.memAlloc(196608);
    private final ByteBuffer byteBuffer2 = MemoryUtil.memAlloc(80);
    private GpuBuffer gpuBuffer;
    private GpuBuffer gpuBuffer2;
    private RenderPipeline renderPipeline;
    private Identifier identifier;
    private int intValue;
    private int intValue2;

    public void quad(RenderPipeline var1, Identifier var2, float[] var3, int var4) {
        if (var1 != this.renderPipeline || var2 != null && !var2.equals(this.identifier)) {
            this.priv_obw();
            this.renderPipeline = var1;
            this.identifier = var2;
            this.intValue = this.intValue2;
        }

        if (this.byteBuffer.remaining() < 96) {
            this.byteBuffer = MemoryUtil.memRealloc(this.byteBuffer, this.byteBuffer.capacity() * 2);
        }

        for (int i = 0; i < 4; i++) {
            int j = i * 5;
            this.byteBuffer
                .putFloat(var3[j])
                .putFloat(var3[j + 1])
                .putFloat(var3[j + 2])
                .putFloat(var3[j + 3])
                .putFloat(var3[j + 4])
                .put((byte)(var4 >> 16))
                .put((byte)(var4 >> 8))
                .put((byte)var4)
                .put((byte)(var4 >>> 24));
        }

        this.intValue2++;
    }

    @Override
    public int batchLayer() {
        return 2;
    }

    @Override
    public void drawBatch(RenderPass var1) {
        ShapeIndexBuffer shapeindexbuffer = RenderSystem.getSequentialBuffer(DrawMode.QUADS);
        GpuBuffer gpubuffer = shapeindexbuffer.getIndexBuffer(this.intValue2 * 6);

        for (int i = 0; i < this.list.size(); i++) {
            CosmeticPreviewRenderer.Data_na cosmeticpreviewrenderer$data_na = this.list.get(i);
            var1.setPipeline(cosmeticpreviewrenderer$data_na.pipeline());
            var1.setVertexBuffer(0, this.gpuBuffer);
            var1.setIndexBuffer(gpubuffer, shapeindexbuffer.getIndexType());
            var1.setUniform("PreviewData", this.gpuBuffer2);
            AbstractTexture abstracttexture = this.list2.get(i);
            if (abstracttexture != null) {
                GpuTextureView gputextureview = abstracttexture.getGlTextureView();
                if (gputextureview != null && !gputextureview.isClosed()) {
                    var1.bindTexture("Sampler0", gputextureview, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
                    var1.drawIndexed(0, cosmeticpreviewrenderer$data_na.firstQuad() * 6, cosmeticpreviewrenderer$data_na.quadCount() * 6, 1);
                }
            }
        }
    }

    private CosmeticPreviewRenderer() {
    }

    public void submit() {
        this.priv_obw();
        if (!this.list.isEmpty()) {
            if (Batch2D.isEnabled()) {
                Batch2D.register(this);
            } else {
                Batch2D.flushPending();
                Batch2D.drawImmediate(this);
            }
        }
    }

    @Override
    public void uploadBatch(CommandEncoder var1) {
        int i = this.intValue2 * 96;
        if (this.gpuBuffer == null || this.gpuBuffer.size() < (long)i) {
            if (this.gpuBuffer != null) {
                this.gpuBuffer.close();
            }

            this.gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "zelesta:cosmetic_preview_vertices", 40, (long)this.byteBuffer.capacity());
        }

        if (this.gpuBuffer2 == null) {
            this.gpuBuffer2 = RenderSystem.getDevice().createBuffer(() -> "zelesta:cosmetic_preview_uniform", 136, 80L);
        }

        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        var1.clearDepthTexture(minecraftclient.getFramebuffer().getDepthAttachment(), 1.0);
        this.list2.clear();

        for (CosmeticPreviewRenderer.Data_na cosmeticpreviewrenderer$data_na : this.list) {
            this.list2
                .add(
                    cosmeticpreviewrenderer$data_na.texture() == null
                        ? null
                        : minecraftclient.getTextureManager().getTexture(cosmeticpreviewrenderer$data_na.texture())
                );
        }

        this.matrix4f
            .setOrtho(
                0.0F,
                (float)minecraftclient.getWindow().getFramebufferWidth() / 2.0F,
                (float)minecraftclient.getWindow().getFramebufferHeight() / 2.0F,
                0.0F,
                -1000.0F,
                1000.0F
            );
        this.byteBuffer2.clear();
        this.matrix4f.get(this.byteBuffer2);
        this.byteBuffer2.position(64);
        this.byteBuffer2.putFloat(1.0F).putFloat(0.0F).putFloat(0.0F).putFloat(0.0F);
        this.byteBuffer2.flip();
        var1.writeToBuffer(this.gpuBuffer2.slice(0L, 80L), this.byteBuffer2);
        ByteBuffer bytebuffer = this.byteBuffer.duplicate();
        bytebuffer.flip();
        var1.writeToBuffer(this.gpuBuffer.slice(0L, (long)i), bytebuffer);
    }

    @Override
    public void discardBatch() {
        this.list.clear();
        this.list2.clear();
        this.byteBuffer.clear();
        this.intValue2 = 0;
        this.renderPipeline = null;
        this.identifier = null;
        this.intValue = 0;
    }

    private static RenderPipeline priv_vbw(String var0) {
        return RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET, RenderPipelines.GLOBALS_SNIPPET})
                .withLocation(CosmeticResources.id("pipeline/preview_" + var0))
                .withVertexShader(CosmeticResources.id("core/preview_cape"))
                .withFragmentShader(CosmeticResources.id("core/" + var0))
                .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                .withUniform("PreviewData", UniformType.UNIFORM_BUFFER)
                .withBlend(BlendFunction.TRANSLUCENT)
                .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                .withDepthWrite(true)
                .withCull(false)
                .build()
        );
    }

    private void priv_obw() {
        if (this.renderPipeline != null && this.intValue2 > this.intValue) {
            this.list.add(new CosmeticPreviewRenderer.Data_na(this.renderPipeline, this.identifier, this.intValue, this.intValue2 - this.intValue));
        }

        this.renderPipeline = null;
        this.identifier = null;
        this.intValue = this.intValue2;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_na(RenderPipeline pipeline, Identifier texture, int firstQuad, int quadCount) {
    }
}
