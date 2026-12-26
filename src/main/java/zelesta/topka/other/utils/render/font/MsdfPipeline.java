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
    private static final Identifier IDENTIFIER = Identifier.of("client", "pipeline/msdf");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "core/msdf");
    private static final float FLOAT_VALUE = 2.0F;
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(IDENTIFIER)
            .withVertexShader(IDENTIFIER_2)
            .withFragmentShader(IDENTIFIER_2)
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
    private GpuBuffer gpuBuffer;
    private int intValue2 = 131072;
    private ByteBuffer byteBuffer;
    private ByteBuffer byteBuffer2;
    private boolean flag = false;
    private int intValue3 = 0;
    private int intValue4 = 0;
    private int intValue5 = 0;
    private int intValue6 = 0;
    private int intValue7 = 0;
    private FontAtlas fontAtlas = null;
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
    public void drawBatch(RenderPass var1) {
        this.drawSegment(var1, this.arrayList.size() - this.intValue6);
        this.discardBatch();
    }

    @Override
    public boolean segmented() {
        return true;
    }

    public void flush() {
        this.priv_qsw();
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

        if (this.byteBuffer2 != null) {
            MemoryUtil.memFree(this.byteBuffer2);
            this.byteBuffer2 = null;
        }

        this.flag = false;
    }

    private int priv_xsw(String var1, int var2) {
        long i = this.priv_ssw(var1, var2, 0, 0);
        return i == -1L ? 0 : (int)(i >>> 32);
    }

    @Override
    public boolean segmentsFull() {
        return this.intValue5 >= 127;
    }

    @Override
    public void drawSegment(RenderPass var1, int var2) {
        if (var2 > 0 && this.gpuBuffer != null) {
            GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
            var1.setPipeline(RENDER_PIPELINE);
            var1.setVertexBuffer(0, this.gpuBuffer);
            ShapeIndexBuffer shapeindexbuffer = RenderSystem.getSequentialBuffer(DrawMode.QUADS);

            for (int i = this.intValue6 + var2; this.intValue6 < i; this.intValue6++) {
                MsdfPipeline.Data_ky msdfpipeline$data_ky = this.arrayList.get(this.intValue6);
                if (!msdfpipeline$data_ky.view().isClosed()) {
                    var1.bindTexture("Sampler0", msdfpipeline$data_ky.view(), gpusampler);
                    var1.setUniform("FontData", msdfpipeline$data_ky.buffer());
                    var1.setIndexBuffer(shapeindexbuffer.getIndexBuffer(msdfpipeline$data_ky.indexCount()), shapeindexbuffer.getIndexType());
                    var1.drawIndexed(msdfpipeline$data_ky.baseVertex(), 0, msdfpipeline$data_ky.indexCount(), 1);
                }
            }
        }
    }

    @Override
    public void uploadBatch(CommandEncoder var1) {
        this.priv_qsw();

        for (int i = 0; i < this.arrayList.size(); i++) {
            MsdfPipeline.Data_ky msdfpipeline$data_ky = this.arrayList.get(i);
            this.byteBuffer2.position(msdfpipeline$data_ky.uniformOffset()).limit(msdfpipeline$data_ky.uniformOffset() + 48);
            var1.writeToBuffer(msdfpipeline$data_ky.buffer().slice(0L, 48L), this.byteBuffer2);
        }

        this.byteBuffer2.clear();
        int j = this.byteBuffer.position();
        if (j > 0) {
            this.byteBuffer.flip();
            this.priv_asw(j);
            var1.writeToBuffer(this.gpuBuffer.slice(0L, (long)j), this.byteBuffer);
            this.byteBuffer.limit(this.byteBuffer.capacity()).position(j);
        }
    }

    @Override
    public void discardBatch() {
        this.arrayList.clear();
        this.intValue3 = 0;
        this.intValue4 = 0;
        this.intValue5 = 0;
        this.intValue6 = 0;
        this.intValue7 = 0;
        this.fontAtlas = null;
        if (this.byteBuffer2 != null) {
            this.byteBuffer2.clear();
        }

        if (this.byteBuffer != null) {
            this.byteBuffer.clear();
        }
    }

    @Override
    public int takeSegment() {
        this.priv_qsw();
        int i = this.arrayList.size() - this.intValue7;
        this.intValue7 = this.arrayList.size();
        return i;
    }

    public float getTextHeight(FontAtlas var1, String var2, float var3) {
        var1.ensureLoaded();
        float f = var3 / var1.getFontSize();
        int i = 1;

        for (int j = 0; j < var2.length(); j++) {
            if (var2.charAt(j) == '\n') {
                i++;
            }
        }

        return (float)i * var1.getLineHeight() * f;
    }

    public void drawText(FontAtlas var1, String var2, float var3, float var4, float var5, int var6) {
        this.drawText(var1, var2, var3, var4, var5, var6, 0.0F, 0, 0.0F);
    }

    public void drawText(FontAtlas var1, String var2, float var3, float var4, float var5, int var6, float var7, int var8, float var9) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.getFramebuffer() != null && var2 != null && !var2.isEmpty()) {
            var2 = this.priv_zsw(var2);
            var2 = ColorFormatUtil.get(var2);
            var1.ensureLoaded();
            if (var1.getGlyphCount() != 0) {
                this.priv_ksw();
                if (this.fontAtlas != null && (this.fontAtlas != var1 || this.floatValue != var7 || this.intValue8 != var8)) {
                    this.flush();
                }

                this.fontAtlas = var1;
                this.floatValue = var7;
                this.intValue8 = var8;
                float f = var5 / var1.getFontSize();
                float f1 = var3;
                float f2 = var4;
                float f3 = (float)Math.toRadians((double)var9);
                float f4 = 0.0F;
                float f5 = 0.0F;
                if (var9 != 0.0F) {
                    f4 = var3 + this.getTextWidth(var1, var2, var5) / 2.0F;
                    f5 = var4 + this.getTextHeight(var1, var2, var5) / 2.0F;
                }

                int i = var6;
                int j = 0;

                while (j < var2.length()) {
                    long k = this.priv_ssw(var2, j, var6, i);
                    if (k != -1L) {
                        i = (int)k;
                        j += (int)(k >>> 32);
                    } else {
                        int l = var2.codePointAt(j);
                        int i1 = Character.charCount(l);
                        if (l == 10) {
                            f1 = var3;
                            f2 += var1.getLineHeight() * f;
                            j += i1;
                        } else {
                            Glyph glyph = var1.getGlyph(l);
                            if (glyph == null) {
                                Glyph glyph1 = var1.getGlyph(63);
                                if (glyph1 != null) {
                                    f1 += glyph1.xAdvance * f;
                                } else {
                                    f1 += var5 * 0.5F;
                                }

                                j += i1;
                            } else {
                                float f9 = f1 + glyph.xOffset * f;
                                float f6 = f2 + glyph.yOffset * f;
                                float f7 = glyph.width * f;
                                float f8 = glyph.height * f;
                                if (glyph.width > 0.0F && glyph.height > 0.0F) {
                                    this.priv_csw(f9, f6, f7, f8, glyph.u0, glyph.v0, glyph.u1, glyph.v1, i, f3, f4, f5, f);
                                }

                                f1 += glyph.xAdvance * f;
                                if (this.intValue3 >= 4096) {
                                    this.flush();
                                    this.fontAtlas = var1;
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

    public static boolean displays(FontAtlas var0, int var1) {
        return var1 != INT_VALUE_5 && var0.hasGlyph(displayCodePoint(var1));
    }

    public void drawTextRotatedAroundPoint(
        FontAtlas var1, String var2, float var3, float var4, float var5, int var6, float var7, int var8, float var9, float var10, float var11
    ) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.getFramebuffer() != null && var2 != null && !var2.isEmpty()) {
            var2 = this.priv_zsw(var2);
            var2 = ColorFormatUtil.get(var2);
            var1.ensureLoaded();
            if (var1.getGlyphCount() != 0) {
                this.priv_ksw();
                if (this.fontAtlas != null && (this.fontAtlas != var1 || this.floatValue != var7 || this.intValue8 != var8)) {
                    this.flush();
                }

                this.fontAtlas = var1;
                this.floatValue = var7;
                this.intValue8 = var8;
                float f = var5 / var1.getFontSize();
                float f1 = var3;
                float f2 = var4;
                float f3 = (float)Math.toRadians((double)var9);
                int i = var6;
                int j = 0;

                while (j < var2.length()) {
                    long k = this.priv_ssw(var2, j, var6, i);
                    if (k != -1L) {
                        i = (int)k;
                        j += (int)(k >>> 32);
                    } else {
                        int l = var2.codePointAt(j);
                        int i1 = Character.charCount(l);
                        if (l == 10) {
                            f1 = var3;
                            f2 += var1.getLineHeight() * f;
                            j += i1;
                        } else {
                            Glyph glyph = var1.getGlyph(l);
                            if (glyph == null) {
                                Glyph glyph1 = var1.getGlyph(63);
                                if (glyph1 != null) {
                                    f1 += glyph1.xAdvance * f;
                                } else {
                                    f1 += var5 * 0.5F;
                                }

                                j += i1;
                            } else {
                                float f7 = f1 + glyph.xOffset * f;
                                float f4 = f2 + glyph.yOffset * f;
                                float f5 = glyph.width * f;
                                float f6 = glyph.height * f;
                                if (glyph.width > 0.0F && glyph.height > 0.0F) {
                                    this.priv_csw(f7, f4, f5, f6, glyph.u0, glyph.v0, glyph.u1, glyph.v1, i, f3, var10, var11, f);
                                }

                                f1 += glyph.xAdvance * f;
                                if (this.intValue3 >= 4096) {
                                    this.flush();
                                    this.fontAtlas = var1;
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

    public void drawTextFadingReverse(FontAtlas var1, String var2, float var3, float var4, float var5, float var6, int var7) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.getFramebuffer() != null && var2 != null && !var2.isEmpty()) {
            if (this.getTextWidth(var1, var2, var5) <= var6) {
                this.drawText(var1, var2, var3, var4, var5, var7, 0.0F, 0, 0.0F);
            } else {
                int i = var7 >> 24 & 0xFF;
                if (i != 0) {
                    int j = var7 & 16777215;
                    float f = 40.0F;
                    var2 = this.priv_zsw(var2);
                    var2 = ColorFormatUtil.get(var2);
                    var1.ensureLoaded();
                    if (var1.getGlyphCount() != 0) {
                        this.priv_ksw();
                        if (this.fontAtlas != null && (this.fontAtlas != var1 || this.floatValue != 0.0F || this.intValue8 != 0)) {
                            this.flush();
                        }

                        this.fontAtlas = var1;
                        this.floatValue = 0.0F;
                        this.intValue8 = 0;
                        float f1 = var5 / var1.getFontSize();
                        float f2 = this.getTextWidth(var1, var2, var5);
                        float f3 = f2 - var6;
                        float f4 = 0.0F;
                        float f5 = 0.0F;
                        int k = 0;

                        while (k < var2.length()) {
                            int l = this.priv_xsw(var2, k);
                            if (l > 0) {
                                k += l;
                            } else {
                                int i1 = var2.codePointAt(k);
                                int j1 = Character.charCount(i1);
                                Glyph glyph = var1.getGlyph(i1);
                                float f6;
                                if (glyph != null) {
                                    f6 = glyph.xAdvance * f1;
                                } else {
                                    Glyph glyph1 = var1.getGlyph(63);
                                    f6 = glyph1 != null ? glyph1.xAdvance * f1 : var5 * 0.5F;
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
                                        this.priv_csw(
                                            var3 + f5 + glyph.xOffset * f1,
                                            var4 + glyph.yOffset * f1,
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
                                            this.fontAtlas = var1;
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

    public void drawTextRightAlignFadeLeft(FontAtlas var1, String var2, float var3, float var4, float var5, float var6, int var7) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.getFramebuffer() != null && var2 != null && !var2.isEmpty()) {
            float f = this.getTextWidth(var1, var2, var5);
            float f1 = var3 - f;
            if (f1 >= var6) {
                this.drawText(var1, var2, f1, var4, var5, var7, 0.0F, 0, 0.0F);
            } else {
                int i = var7 >> 24 & 0xFF;
                if (i != 0) {
                    int j = var7 & 16777215;
                    float f2 = Math.min(32.0F, f * 0.45F);
                    if (f2 < 1.0F) {
                        f2 = 1.0F;
                    }

                    var2 = this.priv_zsw(var2);
                    var2 = ColorFormatUtil.get(var2);
                    var1.ensureLoaded();
                    if (var1.getGlyphCount() != 0) {
                        this.priv_ksw();
                        if (this.fontAtlas != null && (this.fontAtlas != var1 || this.floatValue != 0.0F || this.intValue8 != 0)) {
                            this.flush();
                        }

                        this.fontAtlas = var1;
                        this.floatValue = 0.0F;
                        this.intValue8 = 0;
                        float f3 = var5 / var1.getFontSize();
                        float f4 = 0.0F;
                        int k = 0;

                        while (k < var2.length()) {
                            int l = this.priv_xsw(var2, k);
                            if (l > 0) {
                                k += l;
                            } else {
                                int i1 = var2.codePointAt(k);
                                int j1 = Character.charCount(i1);
                                Glyph glyph = var1.getGlyph(i1);
                                float f5;
                                if (glyph != null) {
                                    f5 = glyph.xAdvance * f3;
                                } else {
                                    Glyph glyph1 = var1.getGlyph(63);
                                    f5 = glyph1 != null ? glyph1.xAdvance * f3 : var5 * 0.5F;
                                }

                                float f8 = f1 + f4;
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
                                    this.priv_csw(
                                        f8 + glyph.xOffset * f3,
                                        var4 + glyph.yOffset * f3,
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
                                        this.fontAtlas = var1;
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

    public float getTextWidth(FontAtlas var1, String var2, float var3) {
        var1.ensureLoaded();
        float f = var3 / var1.getFontSize();
        var2 = this.priv_zsw(var2);
        Float f1 = var1.widthCache.get(var2);
        if (f1 != null) {
            return f1 * f;
        } else {
            String s = ColorFormatUtil.stripForWidth(var2);
            Float f2 = s.equals(var2) ? null : var1.widthCache.get(s);
            if (f2 == null) {
                f2 = this.priv_rsw(var1, s);
                var1.widthCache.put(s, f2);
            }

            var1.widthCache.put(var2, f2);
            return f2 * f;
        }
    }

    public void drawTextFading(FontAtlas var1, String var2, float var3, float var4, float var5, float var6, int var7) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.getFramebuffer() != null && var2 != null && !var2.isEmpty()) {
            if (this.getTextWidth(var1, var2, var5) <= var6) {
                this.drawText(var1, var2, var3, var4, var5, var7, 0.0F, 0, 0.0F);
            } else {
                int i = var7 >> 24 & 0xFF;
                if (i != 0) {
                    int j = var7 & 16777215;
                    float f = var6 - 40.0F;
                    var2 = this.priv_zsw(var2);
                    var2 = ColorFormatUtil.get(var2);
                    var1.ensureLoaded();
                    if (var1.getGlyphCount() != 0) {
                        this.priv_ksw();
                        if (this.fontAtlas != null && (this.fontAtlas != var1 || this.floatValue != 0.0F || this.intValue8 != 0)) {
                            this.flush();
                        }

                        this.fontAtlas = var1;
                        this.floatValue = 0.0F;
                        this.intValue8 = 0;
                        float f1 = var5 / var1.getFontSize();
                        float f2 = 0.0F;
                        int k = 0;

                        while (k < var2.length()) {
                            int l = this.priv_xsw(var2, k);
                            if (l > 0) {
                                k += l;
                            } else {
                                int i1 = var2.codePointAt(k);
                                int j1 = Character.charCount(i1);
                                Glyph glyph = var1.getGlyph(i1);
                                float f3;
                                if (glyph != null) {
                                    f3 = glyph.xAdvance * f1;
                                } else {
                                    Glyph glyph1 = var1.getGlyph(63);
                                    f3 = glyph1 != null ? glyph1.xAdvance * f1 : var5 * 0.5F;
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
                                    this.priv_csw(
                                        var3 + f2 + glyph.xOffset * f1,
                                        var4 + glyph.yOffset * f1,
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
                                        this.fontAtlas = var1;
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

    public void setGradientEnd(int var1) {
        this.gradientEnd = var1;
    }

    private void priv_asw(int var1) {
        if (this.gpuBuffer == null || this.intValue2 < var1) {
            if (this.gpuBuffer != null) {
                this.gpuBuffer.close();
            }

            this.intValue2 = Math.max(131072, Integer.highestOneBit(var1 - 1) << 1);
            this.gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:font_quad_vertex", 40, (long)this.intValue2);
        }
    }

    private GpuBuffer priv_dsw() {
        GpuBuffer gpubuffer = this.gpuBuffers[this.intValue];
        if (gpubuffer == null) {
            int i = this.intValue;
            gpubuffer = RenderSystem.getDevice().createBuffer(() -> "client:font_uniform_" + i, 136, 64L);
            this.gpuBuffers[this.intValue] = gpubuffer;
        }

        this.intValue = (this.intValue + 1) % 128;
        return gpubuffer;
    }

    private void priv_csw(
        float var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        int var9,
        float var10,
        float var11,
        float var12,
        float var13
    ) {
        if (this.intValue3 == 0 && Batch2D.isEnabled()) {
            Batch2D.register(this);
        }

        this.priv_bbsv(96);
        int i = priv_ysv(var9);
        if (var10 == 0.0F) {
            float f2 = var1 + var3;
            float f3 = var2 + var4;
            int j = this.gradientEnd == 0 ? i : priv_ysv(this.gradientEnd & 16777215 | var9 & 0xFF000000);
            int k = j == i ? i : priv_aasv(i, j);
            this.priv_bsw(var1, var2, var5, var6, i);
            this.priv_bsw(var1, f3, var5, var8, k);
            this.priv_bsw(f2, f3, var7, var8, j);
            this.priv_bsw(f2, var2, var7, var6, k);
        } else {
            float f = (float)Math.cos((double)var10);
            float f1 = (float)Math.sin((double)var10);
            float f4 = var1 + var3;
            float f5 = var2 + var4;
            this.priv_tsw(var1, var2, var11, var12, f, f1, var5, var6, i);
            this.priv_tsw(var1, f5, var11, var12, f, f1, var5, var8, i);
            this.priv_tsw(f4, f5, var11, var12, f, f1, var7, var8, i);
            this.priv_tsw(f4, var2, var11, var12, f, f1, var7, var6, i);
        }

        this.intValue3++;
    }

    private int priv_hsw() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        return minecraftclient != null && minecraftclient.getWindow() != null
            ? (int)Math.ceil((double)minecraftclient.getWindow().getFramebufferHeight() / 2.0)
            : 540;
    }

    private long priv_ssw(String var1, int var2, int var3, int var4) {
        char c0 = var1.charAt(var2);
        if (c0 != '$' && c0 != 167 && c0 != '&') {
            return -1L;
        } else {
            ColorFormatUtil.ParseTag colorformatutil$parsetag = ColorFormatUtil.parseTag(var1, var2, var3);
            if (colorformatutil$parsetag != null) {
                return (long)colorformatutil$parsetag.length() << 32 | (long)colorformatutil$parsetag.color() & 4294967295L;
            } else {
                int i = var1.codePointAt(var2);
                int j = Character.charCount(i);
                if ((i == 167 || i == 38) && var2 + j < var1.length()) {
                    int k = var1.codePointAt(var2 + j);
                    if (k == 35 && var2 + j + 6 < var1.length()) {
                        int l = 0;
                        boolean flagx = true;

                        for (int i1 = 0; i1 < 6; i1++) {
                            int j1 = Character.digit(var1.charAt(var2 + j + 1 + i1), 16);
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

                    int k1 = TEXT.indexOf(Character.toLowerCase((char)k));
                    if (k1 >= 0) {
                        int l1 = k1 < 16 ? INT_VALUES[k1] : (k1 == 21 ? var3 : var4);
                        return (long)(j + Character.charCount(k)) << 32 | (long)l1 & 4294967295L;
                    }
                }

                return -1L;
            }
        }
    }

    private static int priv_aasv(int var0, int var1) {
        int i = 0;

        for (int b0 = 0; b0 < 32; b0 += 8) {
            i |= ((var0 >>> b0 & 0xFF) + (var1 >>> b0 & 0xFF)) / 2 << b0;
        }

        return i;
    }

    private static int priv_ysv(int var0) {
        return var0 & -16711936 | var0 >>> 16 & 0xFF | (var0 & 0xFF) << 16;
    }

    private void priv_tsw(float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9) {
        float f = var1 - var3;
        float f1 = var2 - var4;
        float f2 = var3 + f * var5 - f1 * var6;
        float f3 = var4 + f * var6 + f1 * var5;
        this.priv_bsw(f2, f3, var7, var8, var9);
    }

    private void priv_bbsv(int var1) {
        if (this.byteBuffer.position() + var1 > this.byteBuffer.capacity()) {
            int i = Math.max(this.byteBuffer.capacity() * 2, this.byteBuffer.position() + var1);
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(i);
            this.byteBuffer.flip();
            bytebuffer.put(this.byteBuffer);
            MemoryUtil.memFree(this.byteBuffer);
            this.byteBuffer = bytebuffer;
        }
    }

    private int priv_jsw() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        return minecraftclient != null && minecraftclient.getWindow() != null
            ? (int)Math.ceil((double)minecraftclient.getWindow().getFramebufferWidth() / 2.0)
            : 960;
    }

    private void priv_ksw() {
        if (!this.flag) {
            this.byteBuffer = MemoryUtil.memAlloc(131072);
            this.byteBuffer2 = MemoryUtil.memAlloc(6144);
            this.gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:font_quad_vertex", 40, (long)this.intValue2);
            this.gpuBuffers = new GpuBuffer[128];
            this.flag = true;
        }
    }

    private void priv_bsw(float var1, float var2, float var3, float var4, int var5) {
        this.byteBuffer.putFloat(var1);
        this.byteBuffer.putFloat(var2);
        this.byteBuffer.putFloat(0.0F);
        this.byteBuffer.putFloat(var3);
        this.byteBuffer.putFloat(var4);
        this.byteBuffer.putInt(var5);
    }

    private void priv_qsw() {
        if (this.intValue3 != 0 && this.fontAtlas != null) {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            if (minecraftclient.getFramebuffer() == null) {
                this.intValue3 = 0;
                this.fontAtlas = null;
            } else {
                GpuTextureView gputextureview = this.fontAtlas.getTextureView();
                if (gputextureview != null && !gputextureview.isClosed()) {
                    int i = this.intValue3;
                    int j = this.intValue5++ * 48;
                    this.byteBuffer2.position(j);
                    this.byteBuffer2.putFloat((float)this.priv_jsw());
                    this.byteBuffer2.putFloat((float)this.priv_hsw());
                    this.byteBuffer2.putFloat(2.0F);
                    this.byteBuffer2.putFloat(this.floatValue);
                    this.byteBuffer2.putFloat((float)(this.intValue8 >> 16 & 0xFF) / 255.0F);
                    this.byteBuffer2.putFloat((float)(this.intValue8 >> 8 & 0xFF) / 255.0F);
                    this.byteBuffer2.putFloat((float)(this.intValue8 & 0xFF) / 255.0F);
                    this.byteBuffer2.putFloat((float)(this.intValue8 >> 24 & 0xFF) / 255.0F);
                    this.byteBuffer2.putFloat(this.fontAtlas.getAtlasWidth());
                    this.byteBuffer2.putFloat(this.fontAtlas.getAtlasHeight());
                    this.byteBuffer2.putFloat(this.fontAtlas.getDistanceRange());
                    this.byteBuffer2.putFloat(this.fontAtlas.getFontSize());
                    GpuBuffer gpubuffer = this.priv_dsw();
                    int k = this.intValue4;
                    int l = i * 6;
                    this.intValue4 += i * 4;
                    this.arrayList.add(new MsdfPipeline.Data_ky(gpubuffer, gputextureview, k, l, j));
                    this.intValue3 = 0;
                    this.fontAtlas = null;
                } else {
                    this.intValue3 = 0;
                    this.fontAtlas = null;
                }
            }
        } else {
            this.intValue3 = 0;
            this.fontAtlas = null;
        }
    }

    private String priv_zsw(String var1) {
        String s = MAP.get(var1);
        if (s != null) {
            return s;
        } else {
            StringBuilder stringbuilder = null;
            int i = 0;

            while (i < var1.length()) {
                int j = var1.codePointAt(i);
                int k = Character.charCount(j);
                if (j == INT_VALUE_5) {
                    if (stringbuilder == null) {
                        stringbuilder = new StringBuilder(var1.substring(0, i));
                    }
                } else {
                    Integer integer = MAP_2.get(j);
                    if (integer != null) {
                        if (stringbuilder == null) {
                            stringbuilder = new StringBuilder(var1.substring(0, i));
                        }

                        stringbuilder.appendCodePoint(integer);
                    } else if (stringbuilder != null) {
                        stringbuilder.appendCodePoint(j);
                    }
                }

                i += k;
            }

            String s1 = stringbuilder != null ? stringbuilder.toString() : var1;
            MAP.put(var1, s1);
            return s1;
        }
    }

    private float priv_rsw(FontAtlas var1, String var2) {
        float f = 0.0F;
        float f1 = 0.0F;
        int i = 0;

        while (i < var2.length()) {
            int j = this.priv_xsw(var2, i);
            if (j > 0) {
                i += j;
            } else {
                int k = var2.codePointAt(i);
                int l = Character.charCount(k);
                if (k == 10) {
                    f1 = Math.max(f1, f);
                    f = 0.0F;
                    i += l;
                } else {
                    Glyph glyph = var1.getGlyph(k);
                    if (glyph != null) {
                        f += glyph.xAdvance;
                    } else {
                        Glyph glyph1 = var1.getGlyph(63);
                        if (glyph1 != null) {
                            f += glyph1.xAdvance;
                        } else {
                            f += var1.getFontSize() * 0.5F;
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
            public boolean removeEldestEntry(Entry<String, String> var1) {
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
