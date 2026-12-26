package zelesta.topka.other.utils.render.font;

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
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.system.MemoryUtil;
import zelesta.topka.other.utils.render.Batch2D;
import zelesta.topka.other.utils.render.ColorFormatUtil;

@Environment(EnvType.CLIENT)
public class MsdfPipeline implements Batch2D.Owner {
    private static final Identifier MSDF = Identifier.of("client", "pipeline/msdf");
    private static final Identifier MSDF_2 = Identifier.of("client", "core/msdf");
    private static final float FLOAT_VALUE = 2.0F;
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(MSDF)
            .withVertexShader(MSDF_2)
            .withFragmentShader(MSDF_2)
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withUniform("FontData", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final int[] INT_VALUES = new int[32];
    private static final String TEXT;
    private static final int INT_VALUE = 4096;
    private static final int INT_VALUE_2 = 131072;
    private static final int INT_VALUE_3 = 256;
    private static final Map<String, String> MAP;
    private static final int INT_VALUE_4 = 128;
    private GpuBuffer[] gpuBuffers;
    private int intValue = 0;
    private GpuBuffer buffer2;
    private int intValue2 = 131072;
    private ByteBuffer byteBuffer;
    private ByteBuffer byteBuffer2;
    private boolean flag = false;
    private int intValue3 = 0;
    private int baseVertex2 = 0;
    private int intValue5 = 0;
    private int intValue6 = 0;
    private int intValue7 = 0;
    private FontAtlas atlas = null;
    private float floatValue = 0.0F;
    private int intValue8 = 0;
    private int gradientEnd = 0;
    private final ArrayList<MsdfPipeline.Data_ky> arrayList = new ArrayList<>();
    private static final Map<Integer, Integer> MAP_2;
    private static final int INT_VALUE_5;

    @Override
    public int batchLayer() {
        return 3;
    }

    @Override
    public void dropDrawn() {
        this.arrayList.subList(0, this.intValue6).clear();
        this.intValue7 = this.intValue7 - this.intValue6;
        this.intValue6 = 0;
        if (this.arrayList.isEmpty() && this.intValue3 == 0) {
            this.discardBatch();
        }
    }

    @Override
    public void drawBatch(RenderPass renderPass) {
        this.drawSegment(renderPass, this.arrayList.size() - this.intValue6);
        this.discardBatch();
    }

    @Override
    public boolean segmented() {
        return true;
    }

    public void flush() {
        this.flushBatch();
        if (Batch2D.isEnabled()) {
            if (this.intValue5 == 128) {
                Batch2D.flushPending();
            }
        } else if (!this.arrayList.isEmpty()) {
            Batch2D.drawImmediate(this, true);
        }
    }

    public void close() {
        this.discardBatch();
        if (this.gpuBuffers != null) {
            for (GpuBuffer gpuBuffer : this.gpuBuffers) {
                if (gpuBuffer != null) {
                    gpuBuffer.close();
                }
            }

            this.gpuBuffers = null;
        }

        this.intValue = 0;
        if (this.buffer2 != null) {
            this.buffer2.close();
            this.buffer2 = null;
        }

        if (this.byteBuffer != null) {
            MemoryUtil.memFree(this.byteBuffer);
            this.byteBuffer = null;
        }

        if (this.byteBuffer2 != null) {
            MemoryUtil.memFree(this.byteBuffer2);
            this.byteBuffer2 = null;
        }

        this.flag = false;
    }

    private int formatCodeLength(String text, int var2) {
        long formatCode = this.parseFormatCode(text, var2, 0, 0);
        return formatCode == -1L ? 0 : (int)(formatCode >>> 32);
    }

    @Override
    public boolean segmentsFull() {
        return this.intValue5 >= 127;
    }

    @Override
    public void drawSegment(RenderPass pass, int var2) {
        if (var2 > 0 && this.buffer2 != null) {
            GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
            pass.setPipeline(RENDER_PIPELINE);
            pass.setVertexBuffer(0, this.buffer2);
            ShapeIndexBuffer sequentialBuffer = RenderSystem.getSequentialBuffer(DrawMode.QUADS);

            for (int i = this.intValue6 + var2; this.intValue6 < i; this.intValue6++) {
                MsdfPipeline.Data_ky data = this.arrayList.get(this.intValue6);
                if (!data.view().isClosed()) {
                    pass.bindTexture("Sampler0", data.view(), gpuSampler);
                    pass.setUniform("FontData", data.buffer());
                    pass.setIndexBuffer(sequentialBuffer.getIndexBuffer(data.indexCount()), sequentialBuffer.getIndexType());
                    pass.drawIndexed(data.baseVertex(), 0, data.indexCount(), 1);
                }
            }
        }
    }

    @Override
    public void uploadBatch(CommandEncoder commandEncoder) {
        this.flushBatch();

        for (int i = 0; i < this.arrayList.size(); i++) {
            MsdfPipeline.Data_ky data = this.arrayList.get(i);
            this.byteBuffer2.position(data.uniformOffset()).limit(data.uniformOffset() + 48);
            commandEncoder.writeToBuffer(data.buffer().slice(0L, 48L), this.byteBuffer2);
        }

        this.byteBuffer2.clear();
        int j = this.byteBuffer.position();
        if (j > 0) {
            this.byteBuffer.flip();
            this.ensureIndexBuffer(j);
            commandEncoder.writeToBuffer(this.buffer2.slice(0L, (long)j), this.byteBuffer);
            this.byteBuffer.limit(this.byteBuffer.capacity()).position(j);
        }
    }

    @Override
    public void discardBatch() {
        this.arrayList.clear();
        this.intValue3 = 0;
        this.baseVertex2 = 0;
        this.intValue5 = 0;
        this.intValue6 = 0;
        this.intValue7 = 0;
        this.atlas = null;
        if (this.byteBuffer2 != null) {
            this.byteBuffer2.clear();
        }

        if (this.byteBuffer != null) {
            this.byteBuffer.clear();
        }
    }

    @Override
    public int takeSegment() {
        this.flushBatch();
        int i = this.arrayList.size() - this.intValue7;
        this.intValue7 = this.arrayList.size();
        return i;
    }

    public float getTextHeight(FontAtlas atlas, String text, float size) {
        atlas.ensureLoaded();
        float f = size / atlas.getFontSize();
        int i = 1;

        for (int j = 0; j < text.length(); j++) {
            if (text.charAt(j) == '\n') {
                i++;
            }
        }

        return (float)i * atlas.getLineHeight() * f;
    }

    public void drawText(FontAtlas atlas, String text, float x, float y, float size, int color) {
        this.drawText(atlas, text, x, y, size, color, 0.0F, 0, 0.0F);
    }

    public void drawText(FontAtlas atlas, String text, float x, float y, float size, int color, float var7, int var8, float var9) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getFramebuffer() != null && text != null && !text.isEmpty()) {
            text = this.stripFormatting(text);
            text = ColorFormatUtil.get(text);
            atlas.ensureLoaded();
            if (atlas.getGlyphCount() != 0) {
                this.ensureInitialized();
                if (this.atlas != null && (this.atlas != atlas || this.floatValue != var7 || this.intValue8 != var8)) {
                    this.flush();
                }

                this.atlas = atlas;
                this.floatValue = var7;
                this.intValue8 = var8;
                float f = size / atlas.getFontSize();
                float x2 = x;
                float y2 = y;
                float f3 = (float)Math.toRadians((double)var9);
                float f4 = 0.0F;
                float f5 = 0.0F;
                if (var9 != 0.0F) {
                    f4 = x + this.getTextWidth(atlas, text, size) / 2.0F;
                    f5 = y + this.getTextHeight(atlas, text, size) / 2.0F;
                }

                int formatCode = color;
                int j = 0;

                while (j < text.length()) {
                    long formatCode2 = this.parseFormatCode(text, j, color, formatCode);
                    if (formatCode2 != -1L) {
                        formatCode = (int)formatCode2;
                        j += (int)(formatCode2 >>> 32);
                    } else {
                        int l = text.codePointAt(j);
                        int i1 = Character.charCount(l);
                        if (l == 10) {
                            x2 = x;
                            y2 += atlas.getLineHeight() * f;
                            j += i1;
                        } else {
                            Glyph glyph = atlas.getGlyph(l);
                            if (glyph == null) {
                                Glyph glyph2 = atlas.getGlyph(63);
                                if (glyph2 != null) {
                                    x2 += glyph2.xAdvance * f;
                                } else {
                                    x2 += size * 0.5F;
                                }

                                j += i1;
                            } else {
                                float f9 = x2 + glyph.xOffset * f;
                                float f6 = y2 + glyph.yOffset * f;
                                float f7 = glyph.width * f;
                                float f8 = glyph.height * f;
                                if (glyph.width > 0.0F && glyph.height > 0.0F) {
                                    this.addGlyph(f9, f6, f7, f8, glyph.u0, glyph.v0, glyph.u1, glyph.v1, formatCode, f3, f4, f5, f);
                                }

                                x2 += glyph.xAdvance * f;
                                if (this.intValue3 >= 4096) {
                                    this.flush();
                                    this.atlas = atlas;
                                }

                                j += i1;
                            }
                        }
                    }
                }

                if (!Batch2D.isEnabled()) {
                    this.flush();
                }
            }
        }
    }

    public static boolean displays(FontAtlas font, int var1) {
        return var1 != INT_VALUE_5 && font.hasGlyph(displayCodePoint(var1));
    }

    public void drawTextRotatedAroundPoint(
        FontAtlas atlas, String text, float var3, float var4, float size, int formatCode, float var7, int var8, float var9, float var10, float var11
    ) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getFramebuffer() != null && text != null && !text.isEmpty()) {
            text = this.stripFormatting(text);
            text = ColorFormatUtil.get(text);
            atlas.ensureLoaded();
            if (atlas.getGlyphCount() != 0) {
                this.ensureInitialized();
                if (this.atlas != null && (this.atlas != atlas || this.floatValue != var7 || this.intValue8 != var8)) {
                    this.flush();
                }

                this.atlas = atlas;
                this.floatValue = var7;
                this.intValue8 = var8;
                float f = size / atlas.getFontSize();
                float f1 = var3;
                float f2 = var4;
                float f3 = (float)Math.toRadians((double)var9);
                int formatCode2 = formatCode;
                int j = 0;

                while (j < text.length()) {
                    long formatCode3 = this.parseFormatCode(text, j, formatCode, formatCode2);
                    if (formatCode3 != -1L) {
                        formatCode2 = (int)formatCode3;
                        j += (int)(formatCode3 >>> 32);
                    } else {
                        int l = text.codePointAt(j);
                        int i1 = Character.charCount(l);
                        if (l == 10) {
                            f1 = var3;
                            f2 += atlas.getLineHeight() * f;
                            j += i1;
                        } else {
                            Glyph glyph = atlas.getGlyph(l);
                            if (glyph == null) {
                                Glyph glyph2 = atlas.getGlyph(63);
                                if (glyph2 != null) {
                                    f1 += glyph2.xAdvance * f;
                                } else {
                                    f1 += size * 0.5F;
                                }

                                j += i1;
                            } else {
                                float f7 = f1 + glyph.xOffset * f;
                                float f4 = f2 + glyph.yOffset * f;
                                float f5 = glyph.width * f;
                                float f6 = glyph.height * f;
                                if (glyph.width > 0.0F && glyph.height > 0.0F) {
                                    this.addGlyph(f7, f4, f5, f6, glyph.u0, glyph.v0, glyph.u1, glyph.v1, formatCode2, f3, var10, var11, f);
                                }

                                f1 += glyph.xAdvance * f;
                                if (this.intValue3 >= 4096) {
                                    this.flush();
                                    this.atlas = atlas;
                                }

                                j += i1;
                            }
                        }
                    }
                }

                if (!Batch2D.isEnabled()) {
                    this.flush();
                }
            }
        }
    }

    public void drawTextFadingReverse(FontAtlas atlas, String text, float x, float y, float size, float var6, int color) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getFramebuffer() != null && text != null && !text.isEmpty()) {
            if (this.getTextWidth(atlas, text, size) <= var6) {
                this.drawText(atlas, text, x, y, size, color, 0.0F, 0, 0.0F);
            } else {
                int i = color >> 24 & 0xFF;
                if (i != 0) {
                    int j = color & 16777215;
                    float f = 40.0F;
                    text = this.stripFormatting(text);
                    text = ColorFormatUtil.get(text);
                    atlas.ensureLoaded();
                    if (atlas.getGlyphCount() != 0) {
                        this.ensureInitialized();
                        if (this.atlas != null && (this.atlas != atlas || this.floatValue != 0.0F || this.intValue8 != 0)) {
                            this.flush();
                        }

                        this.atlas = atlas;
                        this.floatValue = 0.0F;
                        this.intValue8 = 0;
                        float f1 = size / atlas.getFontSize();
                        float textWidth = this.getTextWidth(atlas, text, size);
                        float f3 = textWidth - var6;
                        float f4 = 0.0F;
                        float f5 = 0.0F;
                        int k = 0;

                        while (k < text.length()) {
                            int l = this.formatCodeLength(text, k);
                            if (l > 0) {
                                k += l;
                            } else {
                                int i1 = text.codePointAt(k);
                                int j1 = Character.charCount(i1);
                                Glyph glyph = atlas.getGlyph(i1);
                                float f6;
                                if (glyph != null) {
                                    f6 = glyph.xAdvance * f1;
                                } else {
                                    Glyph glyph2 = atlas.getGlyph(63);
                                    f6 = glyph2 != null ? glyph2.xAdvance * f1 : size * 0.5F;
                                }

                                if (f4 < f3) {
                                    f4 += f6;
                                    k += j1;
                                } else {
                                    if (f5 + f6 > var6) {
                                        break;
                                    }

                                    int k1 = i;
                                    if (f5 < f) {
                                        k1 = (int)((float)i * (f5 / f));
                                    }

                                    if (k1 > 0 && glyph != null && glyph.width > 0.0F && glyph.height > 0.0F) {
                                        this.addGlyph(
                                            x + f5 + glyph.xOffset * f1,
                                            y + glyph.yOffset * f1,
                                            glyph.width * f1,
                                            glyph.height * f1,
                                            glyph.u0,
                                            glyph.v0,
                                            glyph.u1,
                                            glyph.v1,
                                            k1 << 24 | j,
                                            0.0F,
                                            0.0F,
                                            0.0F,
                                            f1
                                        );
                                        if (this.intValue3 >= 4096) {
                                            this.flush();
                                            this.atlas = atlas;
                                        }
                                    }

                                    f5 += f6;
                                    k += j1;
                                }
                            }
                        }

                        if (!Batch2D.isEnabled()) {
                            this.flush();
                        }
                    }
                }
            }
        }
    }

    public void drawTextRightAlignFadeLeft(FontAtlas atlas, String text, float var3, float y, float size, float var6, int color) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getFramebuffer() != null && text != null && !text.isEmpty()) {
            float textWidth = this.getTextWidth(atlas, text, size);
            float x = var3 - textWidth;
            if (x >= var6) {
                this.drawText(atlas, text, x, y, size, color, 0.0F, 0, 0.0F);
            } else {
                int i = color >> 24 & 0xFF;
                if (i != 0) {
                    int j = color & 16777215;
                    float f2 = Math.min(32.0F, textWidth * 0.45F);
                    if (f2 < 1.0F) {
                        f2 = 1.0F;
                    }

                    text = this.stripFormatting(text);
                    text = ColorFormatUtil.get(text);
                    atlas.ensureLoaded();
                    if (atlas.getGlyphCount() != 0) {
                        this.ensureInitialized();
                        if (this.atlas != null && (this.atlas != atlas || this.floatValue != 0.0F || this.intValue8 != 0)) {
                            this.flush();
                        }

                        this.atlas = atlas;
                        this.floatValue = 0.0F;
                        this.intValue8 = 0;
                        float f3 = size / atlas.getFontSize();
                        float f4 = 0.0F;
                        int k = 0;

                        while (k < text.length()) {
                            int l = this.formatCodeLength(text, k);
                            if (l > 0) {
                                k += l;
                            } else {
                                int i1 = text.codePointAt(k);
                                int j1 = Character.charCount(i1);
                                Glyph glyph = atlas.getGlyph(i1);
                                float f5;
                                if (glyph != null) {
                                    f5 = glyph.xAdvance * f3;
                                } else {
                                    Glyph glyph2 = atlas.getGlyph(63);
                                    f5 = glyph2 != null ? glyph2.xAdvance * f3 : size * 0.5F;
                                }

                                float f8 = x + f4;
                                float f6 = f8 + f5;
                                int k1 = i;
                                if (f6 <= var6) {
                                    k1 = 0;
                                } else if (f8 < var6 + f2) {
                                    float f7 = (f6 - var6) / f2;
                                    if (f7 < 0.0F) {
                                        f7 = 0.0F;
                                    }

                                    if (f7 > 1.0F) {
                                        f7 = 1.0F;
                                    }

                                    k1 = (int)((float)i * f7);
                                }

                                if (k1 > 0 && glyph != null && glyph.width > 0.0F && glyph.height > 0.0F) {
                                    this.addGlyph(
                                        f8 + glyph.xOffset * f3,
                                        y + glyph.yOffset * f3,
                                        glyph.width * f3,
                                        glyph.height * f3,
                                        glyph.u0,
                                        glyph.v0,
                                        glyph.u1,
                                        glyph.v1,
                                        k1 << 24 | j,
                                        0.0F,
                                        0.0F,
                                        0.0F,
                                        f3
                                    );
                                    if (this.intValue3 >= 4096) {
                                        this.flush();
                                        this.atlas = atlas;
                                    }
                                }

                                f4 += f5;
                                k += j1;
                            }
                        }

                        if (!Batch2D.isEnabled()) {
                            this.flush();
                        }
                    }
                }
            }
        }
    }

    public static int displayCodePoint(int var0) {
        return MAP_2.getOrDefault(var0, var0);
    }

    public float getTextWidth(FontAtlas atlas, String text, float size) {
        atlas.ensureLoaded();
        float f = size / atlas.getFontSize();
        text = this.stripFormatting(text);
        Float f1 = atlas.widthCache.get(text);
        if (f1 != null) {
            return f1 * f;
        } else {
            String text2 = ColorFormatUtil.stripForWidth(text);
            Float f2 = text2.equals(text) ? null : atlas.widthCache.get(text2);
            if (f2 == null) {
                f2 = this.measureText(atlas, text2);
                atlas.widthCache.put(text2, f2);
            }

            atlas.widthCache.put(text, f2);
            return f2 * f;
        }
    }

    public void drawTextFading(FontAtlas atlas, String text, float x, float y, float size, float var6, int color) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getFramebuffer() != null && text != null && !text.isEmpty()) {
            if (this.getTextWidth(atlas, text, size) <= var6) {
                this.drawText(atlas, text, x, y, size, color, 0.0F, 0, 0.0F);
            } else {
                int i = color >> 24 & 0xFF;
                if (i != 0) {
                    int j = color & 16777215;
                    float f = var6 - 40.0F;
                    text = this.stripFormatting(text);
                    text = ColorFormatUtil.get(text);
                    atlas.ensureLoaded();
                    if (atlas.getGlyphCount() != 0) {
                        this.ensureInitialized();
                        if (this.atlas != null && (this.atlas != atlas || this.floatValue != 0.0F || this.intValue8 != 0)) {
                            this.flush();
                        }

                        this.atlas = atlas;
                        this.floatValue = 0.0F;
                        this.intValue8 = 0;
                        float f1 = size / atlas.getFontSize();
                        float f2 = 0.0F;
                        int k = 0;

                        while (k < text.length()) {
                            int l = this.formatCodeLength(text, k);
                            if (l > 0) {
                                k += l;
                            } else {
                                int i1 = text.codePointAt(k);
                                int j1 = Character.charCount(i1);
                                Glyph glyph = atlas.getGlyph(i1);
                                float f3;
                                if (glyph != null) {
                                    f3 = glyph.xAdvance * f1;
                                } else {
                                    Glyph glyph2 = atlas.getGlyph(63);
                                    f3 = glyph2 != null ? glyph2.xAdvance * f1 : size * 0.5F;
                                }

                                if (f2 + f3 > var6) {
                                    break;
                                }

                                int k1 = i;
                                if (f2 > f) {
                                    float f4 = (f2 - f) / (var6 - f);
                                    k1 = (int)((float)i * (1.0F - f4));
                                }

                                if (k1 > 0 && glyph != null && glyph.width > 0.0F && glyph.height > 0.0F) {
                                    this.addGlyph(
                                        x + f2 + glyph.xOffset * f1,
                                        y + glyph.yOffset * f1,
                                        glyph.width * f1,
                                        glyph.height * f1,
                                        glyph.u0,
                                        glyph.v0,
                                        glyph.u1,
                                        glyph.v1,
                                        k1 << 24 | j,
                                        0.0F,
                                        0.0F,
                                        0.0F,
                                        f1
                                    );
                                    if (this.intValue3 >= 4096) {
                                        this.flush();
                                        this.atlas = atlas;
                                    }
                                }

                                f2 += f3;
                                k += j1;
                            }
                        }

                        if (!Batch2D.isEnabled()) {
                            this.flush();
                        }
                    }
                }
            }
        }
    }

    public void setGradientEnd(int gradientEnd) {
        this.gradientEnd = gradientEnd;
    }

    private void ensureIndexBuffer(int var1) {
        if (this.buffer2 == null || this.intValue2 < var1) {
            if (this.buffer2 != null) {
                this.buffer2.close();
            }

            this.intValue2 = Math.max(131072, Integer.highestOneBit(var1 - 1) << 1);
            this.buffer2 = RenderSystem.getDevice().createBuffer(() -> "client:font_quad_vertex", 40, (long)this.intValue2);
        }
    }

    private GpuBuffer nextUniformBuffer() {
        GpuBuffer gpuBuffer = this.gpuBuffers[this.intValue];
        if (gpuBuffer == null) {
            int i = this.intValue;
            gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:font_uniform_" + i, 136, 64L);
            this.gpuBuffers[this.intValue] = gpuBuffer;
        }

        this.intValue = (this.intValue + 1) % 128;
        return gpuBuffer;
    }

    private void addGlyph(
        float var1,
        float var2,
        float var3,
        float var4,
        float u1,
        float v1,
        float u2,
        float v2,
        int formatCode,
        float var10,
        float var11,
        float var12,
        float var13
    ) {
        if (this.intValue3 == 0 && Batch2D.isEnabled()) {
            Batch2D.register(this);
        }

        this.ensureVertexCapacity(96);
        int i = toAbgr(formatCode);
        if (var10 == 0.0F) {
            float f2 = var1 + var3;
            float f3 = var2 + var4;
            int j = this.gradientEnd == 0 ? i : toAbgr(this.gradientEnd & 16777215 | formatCode & 0xFF000000);
            int k = j == i ? i : averageColor(i, j);
            this.putVertex(var1, var2, u1, v1, i);
            this.putVertex(var1, f3, u1, v2, k);
            this.putVertex(f2, f3, u2, v2, j);
            this.putVertex(f2, var2, u2, v1, k);
        } else {
            float cos = (float)Math.cos((double)var10);
            float sin = (float)Math.sin((double)var10);
            float f4 = var1 + var3;
            float f5 = var2 + var4;
            this.putRotatedVertex(var1, var2, var11, var12, cos, sin, u1, v1, i);
            this.putRotatedVertex(var1, f5, var11, var12, cos, sin, u1, v2, i);
            this.putRotatedVertex(f4, f5, var11, var12, cos, sin, u2, v2, i);
            this.putRotatedVertex(f4, var2, var11, var12, cos, sin, u2, v1, i);
        }

        this.intValue3++;
    }

    private int framebufferHeight() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client != null && client.getWindow() != null
            ? (int)Math.ceil((double)client.getWindow().getFramebufferHeight() / 2.0)
            : 540;
    }

    private long parseFormatCode(String text, int var2, int color, int formatCode) {
        char c0 = text.charAt(var2);
        if (c0 != '$' && c0 != 167 && c0 != '&') {
            return -1L;
        } else {
            ColorFormatUtil.ParseTag tag = ColorFormatUtil.parseTag(text, var2, color);
            if (tag != null) {
                return (long)tag.length() << 32 | (long)tag.color() & 4294967295L;
            } else {
                int i = text.codePointAt(var2);
                int j = Character.charCount(i);
                if ((i == 167 || i == 38) && var2 + j < text.length()) {
                    int k = text.codePointAt(var2 + j);
                    if (k == 35 && var2 + j + 6 < text.length()) {
                        int l = 0;
                        boolean flagx = true;

                        for (int i1 = 0; i1 < 6; i1++) {
                            int j1 = Character.digit(text.charAt(var2 + j + 1 + i1), 16);
                            if (j1 < 0) {
                                flagx = false;
                                break;
                            }

                            l = l << 4 | j1;
                        }

                        if (flagx) {
                            int i2 = 0xFF000000 | l;
                            return (long)(j + 7) << 32 | (long)i2 & 4294967295L;
                        }
                    }

                    int index = TEXT.indexOf(Character.toLowerCase((char)k));
                    if (index >= 0) {
                        int l1 = index < 16 ? INT_VALUES[index] : (index == 21 ? color : formatCode);
                        return (long)(j + Character.charCount(k)) << 32 | (long)l1 & 4294967295L;
                    }
                }

                return -1L;
            }
        }
    }

    private static int averageColor(int var0, int var1) {
        int i = 0;

        for (int b0 = 0; b0 < 32; b0 += 8) {
            i |= ((var0 >>> b0 & 0xFF) + (var1 >>> b0 & 0xFF)) / 2 << b0;
        }

        return i;
    }

    private static int toAbgr(int formatCode) {
        return formatCode & -16711936 | formatCode >>> 16 & 0xFF | (formatCode & 0xFF) << 16;
    }

    private void putRotatedVertex(float var1, float var2, float var3, float var4, float cos, float sin, float u1, float v1, int var9) {
        float f = var1 - var3;
        float f1 = var2 - var4;
        float f2 = var3 + f * cos - f1 * sin;
        float f3 = var4 + f * sin + f1 * cos;
        this.putVertex(f2, f3, u1, v1, var9);
    }

    private void ensureVertexCapacity(int var1) {
        if (this.byteBuffer.position() + var1 > this.byteBuffer.capacity()) {
            int i = Math.max(this.byteBuffer.capacity() * 2, this.byteBuffer.position() + var1);
            ByteBuffer buffer = MemoryUtil.memAlloc(i);
            this.byteBuffer.flip();
            buffer.put(this.byteBuffer);
            MemoryUtil.memFree(this.byteBuffer);
            this.byteBuffer = buffer;
        }
    }

    private int framebufferWidth() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client != null && client.getWindow() != null
            ? (int)Math.ceil((double)client.getWindow().getFramebufferWidth() / 2.0)
            : 960;
    }

    private void ensureInitialized() {
        if (!this.flag) {
            this.byteBuffer = MemoryUtil.memAlloc(131072);
            this.byteBuffer2 = MemoryUtil.memAlloc(6144);
            this.buffer2 = RenderSystem.getDevice().createBuffer(() -> "client:font_quad_vertex", 40, (long)this.intValue2);
            this.gpuBuffers = new GpuBuffer[128];
            this.flag = true;
        }
    }

    private void putVertex(float var1, float var2, float u1, float v1, int var5) {
        this.byteBuffer.putFloat(var1);
        this.byteBuffer.putFloat(var2);
        this.byteBuffer.putFloat(0.0F);
        this.byteBuffer.putFloat(u1);
        this.byteBuffer.putFloat(v1);
        this.byteBuffer.putInt(var5);
    }

    private void flushBatch() {
        if (this.intValue3 != 0 && this.atlas != null) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.getFramebuffer() == null) {
                this.intValue3 = 0;
                this.atlas = null;
            } else {
                GpuTextureView textureView = this.atlas.getTextureView();
                if (textureView != null && !textureView.isClosed()) {
                    int i = this.intValue3;
                    int uniformOffset = this.intValue5++ * 48;
                    this.byteBuffer2.position(uniformOffset);
                    this.byteBuffer2.putFloat((float)this.framebufferWidth());
                    this.byteBuffer2.putFloat((float)this.framebufferHeight());
                    this.byteBuffer2.putFloat(2.0F);
                    this.byteBuffer2.putFloat(this.floatValue);
                    this.byteBuffer2.putFloat((float)(this.intValue8 >> 16 & 0xFF) / 255.0F);
                    this.byteBuffer2.putFloat((float)(this.intValue8 >> 8 & 0xFF) / 255.0F);
                    this.byteBuffer2.putFloat((float)(this.intValue8 & 0xFF) / 255.0F);
                    this.byteBuffer2.putFloat((float)(this.intValue8 >> 24 & 0xFF) / 255.0F);
                    this.byteBuffer2.putFloat(this.atlas.getAtlasWidth());
                    this.byteBuffer2.putFloat(this.atlas.getAtlasHeight());
                    this.byteBuffer2.putFloat(this.atlas.getDistanceRange());
                    this.byteBuffer2.putFloat(this.atlas.getFontSize());
                    GpuBuffer buffer = this.nextUniformBuffer();
                    int baseVertex = this.baseVertex2;
                    int indexCount = i * 6;
                    this.baseVertex2 += i * 4;
                    this.arrayList.add(new MsdfPipeline.Data_ky(buffer, textureView, baseVertex, indexCount, uniformOffset));
                    this.intValue3 = 0;
                    this.atlas = null;
                } else {
                    this.intValue3 = 0;
                    this.atlas = null;
                }
            }
        } else {
            this.intValue3 = 0;
            this.atlas = null;
        }
    }

    private String stripFormatting(String text) {
        String s = MAP.get(text);
        if (s != null) {
            return s;
        } else {
            StringBuilder builder = null;
            int i = 0;

            while (i < text.length()) {
                int j = text.codePointAt(i);
                int k = Character.charCount(j);
                if (j == INT_VALUE_5) {
                    if (builder == null) {
                        builder = new StringBuilder(text.substring(0, i));
                    }
                } else {
                    Integer integer = MAP_2.get(j);
                    if (integer != null) {
                        if (builder == null) {
                            builder = new StringBuilder(text.substring(0, i));
                        }

                        builder.appendCodePoint(integer);
                    } else if (builder != null) {
                        builder.appendCodePoint(j);
                    }
                }

                i += k;
            }

            String s1 = builder != null ? builder.toString() : text;
            MAP.put(text, s1);
            return s1;
        }
    }

    private float measureText(FontAtlas atlas, String text) {
        float f = 0.0F;
        float f1 = 0.0F;
        int i = 0;

        while (i < text.length()) {
            int j = this.formatCodeLength(text, i);
            if (j > 0) {
                i += j;
            } else {
                int k = text.codePointAt(i);
                int l = Character.charCount(k);
                if (k == 10) {
                    f1 = Math.max(f1, f);
                    f = 0.0F;
                    i += l;
                } else {
                    Glyph glyph = atlas.getGlyph(k);
                    if (glyph != null) {
                        f += glyph.xAdvance;
                    } else {
                        Glyph glyph2 = atlas.getGlyph(63);
                        if (glyph2 != null) {
                            f += glyph2.xAdvance;
                        } else {
                            f += atlas.getFontSize() * 0.5F;
                        }
                    }

                    i += l;
                }
            }
        }

        return Math.max(f1, f);
    }

    static {
        for (int i = 0; i < 16; i++) {
            int j = (i >> 3 & 1) * 85;
            int k = (i >> 2 & 1) * 170 + j;
            int l = (i >> 1 & 1) * 170 + j;
            int i1 = (i & 1) * 170 + j;
            if (i == 6) {
                k += 85;
            }

            INT_VALUES[i] = 0xFF000000 | k << 16 | l << 8 | i1;
            INT_VALUES[i + 16] = (k & 16579836) >> 2 << 24 | k << 16 | l << 8 | i1;
        }

        TEXT = new String(new char[]{'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f', 'k', 'l', 'm', 'n', 'o', 'r'});
        MAP = new LinkedHashMap<String, String>(257, 0.75F, true) {
            @Override
            public boolean removeEldestEntry(Entry<String, String> entry) {
                return this.size() > 256;
            }
        };
        MAP_2 = new HashMap<>();
        MAP_2.put(7424, 97);
        MAP_2.put(665, 98);
        MAP_2.put(7428, 99);
        MAP_2.put(7429, 100);
        MAP_2.put(7431, 101);
        MAP_2.put(1171, 102);
        MAP_2.put(610, 103);
        MAP_2.put(668, 104);
        MAP_2.put(618, 105);
        MAP_2.put(7434, 106);
        MAP_2.put(7435, 107);
        MAP_2.put(671, 108);
        MAP_2.put(7437, 109);
        MAP_2.put(628, 110);
        MAP_2.put(7439, 111);
        MAP_2.put(7448, 112);
        MAP_2.put(491, 113);
        MAP_2.put(640, 114);
        MAP_2.put(42801, 115);
        MAP_2.put(7451, 116);
        MAP_2.put(7452, 117);
        MAP_2.put(7456, 118);
        MAP_2.put(7457, 119);
        MAP_2.put(655, 121);
        MAP_2.put(7458, 122);
        INT_VALUE_5 = "⚡".codePointAt(0);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ky(GpuBuffer buffer, GpuTextureView view, int baseVertex, int indexCount, int uniformOffset) {
    }
}
