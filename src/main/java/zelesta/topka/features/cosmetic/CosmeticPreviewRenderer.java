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
    public static final RenderPipeline STARFIELD = createPreviewPipeline("cape_starfield");
    public static final RenderPipeline HOLY = createPreviewPipeline("cape_holy");
    private final List<CosmeticPreviewRenderer.Data_na> list = new ArrayList<>();
    private final List<AbstractTexture> list2 = new ArrayList<>();
    private final Matrix4f matrix4f = new Matrix4f();
    private ByteBuffer byteBuffer = MemoryUtil.memAlloc(196608);
    private final ByteBuffer byteBuffer2 = MemoryUtil.memAlloc(80);
    private GpuBuffer buffer;
    private GpuBuffer buffer2;
    private RenderPipeline pipeline2;
    private Identifier texture2;
    private int firstQuad2;
    private int firstQuad3;

    public void quad(RenderPipeline pipeline, Identifier texture, float[] var3, int var4) {
        if (pipeline != this.pipeline2 || texture != null && !texture.equals(this.texture2)) {
            this.finishDraw();
            this.pipeline2 = pipeline;
            this.texture2 = texture;
            this.firstQuad2 = this.firstQuad3;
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

        this.firstQuad3++;
    }

    @Override
    public int batchLayer() {
        return 2;
    }

    @Override
    public void drawBatch(RenderPass renderPass) {
        ShapeIndexBuffer sequentialBuffer = RenderSystem.getSequentialBuffer(DrawMode.QUADS);
        GpuBuffer indexBuffer = sequentialBuffer.getIndexBuffer(this.firstQuad3 * 6);

        for (int i = 0; i < this.list.size(); i++) {
            CosmeticPreviewRenderer.Data_na data = this.list.get(i);
            renderPass.setPipeline(data.pipeline());
            renderPass.setVertexBuffer(0, this.buffer);
            renderPass.setIndexBuffer(indexBuffer, sequentialBuffer.getIndexType());
            renderPass.setUniform("PreviewData", this.buffer2);
            AbstractTexture abstractTexture = this.list2.get(i);
            if (abstractTexture != null) {
                GpuTextureView glTextureView = abstractTexture.getGlTextureView();
                if (glTextureView != null && !glTextureView.isClosed()) {
                    renderPass.bindTexture("Sampler0", glTextureView, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
                    renderPass.drawIndexed(0, data.firstQuad() * 6, data.quadCount() * 6, 1);
                }
            }
        }
    }

    private CosmeticPreviewRenderer() {
    }

    public void submit() {
        this.finishDraw();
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
    public void uploadBatch(CommandEncoder commandEncoder) {
        int i = this.firstQuad3 * 96;
        if (this.buffer == null || this.buffer.size() < (long)i) {
            if (this.buffer != null) {
                this.buffer.close();
            }

            this.buffer = RenderSystem.getDevice().createBuffer(() -> "zelesta:cosmetic_preview_vertices", 40, (long)this.byteBuffer.capacity());
        }

        if (this.buffer2 == null) {
            this.buffer2 = RenderSystem.getDevice().createBuffer(() -> "zelesta:cosmetic_preview_uniform", 136, 80L);
        }

        MinecraftClient client = MinecraftClient.getInstance();
        commandEncoder.clearDepthTexture(client.getFramebuffer().getDepthAttachment(), 1.0);
        this.list2.clear();

        for (CosmeticPreviewRenderer.Data_na data : this.list) {
            this.list2
                .add(
                    data.texture() == null
                        ? null
                        : client.getTextureManager().getTexture(data.texture())
                );
        }

        this.matrix4f
            .setOrtho(
                0.0F,
                (float)client.getWindow().getFramebufferWidth() / 2.0F,
                (float)client.getWindow().getFramebufferHeight() / 2.0F,
                0.0F,
                -1000.0F,
                1000.0F
            );
        this.byteBuffer2.clear();
        this.matrix4f.get(this.byteBuffer2);
        this.byteBuffer2.position(64);
        this.byteBuffer2.putFloat(1.0F).putFloat(0.0F).putFloat(0.0F).putFloat(0.0F);
        this.byteBuffer2.flip();
        commandEncoder.writeToBuffer(this.buffer2.slice(0L, 80L), this.byteBuffer2);
        ByteBuffer buffer = this.byteBuffer.duplicate();
        buffer.flip();
        commandEncoder.writeToBuffer(this.buffer.slice(0L, (long)i), buffer);
    }

    @Override
    public void discardBatch() {
        this.list.clear();
        this.list2.clear();
        this.byteBuffer.clear();
        this.firstQuad3 = 0;
        this.pipeline2 = null;
        this.texture2 = null;
        this.firstQuad2 = 0;
    }

    private static RenderPipeline createPreviewPipeline(String text) {
        return RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET, RenderPipelines.GLOBALS_SNIPPET})
                .withLocation(CosmeticResources.id("pipeline/preview_" + text))
                .withVertexShader(CosmeticResources.id("core/preview_cape"))
                .withFragmentShader(CosmeticResources.id("core/" + text))
                .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                .withUniform("PreviewData", UniformType.UNIFORM_BUFFER)
                .withBlend(BlendFunction.TRANSLUCENT)
                .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                .withDepthWrite(true)
                .withCull(false)
                .build()
        );
    }

    private void finishDraw() {
        if (this.pipeline2 != null && this.firstQuad3 > this.firstQuad2) {
            this.list.add(new CosmeticPreviewRenderer.Data_na(this.pipeline2, this.texture2, this.firstQuad2, this.firstQuad3 - this.firstQuad2));
        }

        this.pipeline2 = null;
        this.texture2 = null;
        this.firstQuad2 = this.firstQuad3;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_na(RenderPipeline pipeline, Identifier texture, int firstQuad, int quadCount) {
    }
}
