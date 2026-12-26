package zelesta.hud.render.font;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.stb.STBTTFontinfo;
import org.lwjgl.stb.STBTruetype;
import zelesta.hud.render.HudColors;
import zelesta.hud.render.gpu.BlendMode;
import zelesta.hud.render.gpu.HudPipelines;
import zelesta.topka.other.utils.render.GuiPrimitives;
import zelesta.topka.other.utils.render.ImageTexture;
import zelesta.topka.other.utils.render.KawaseBlur;

@Environment(EnvType.CLIENT)
public final class MsdfFont {
    public static final int TEXT_GLYPH_SIZE = 48;
    public static final int ICON_GLYPH_SIZE = 64;
    private static final int INT_VALUE = 1024;
    private static final int INT_VALUE_2 = 1;
    private final MsdfFont.Inner_bd innerBd;
    private final Long2FloatOpenHashMap long2FloatOpenHashMap = new Long2FloatOpenHashMap();
    private final ImageTexture imageTexture;
    private final MsdfFont.Inner_db innerDb = new MsdfFont.Inner_db();

    public MsdfFont(MsdfFont.Inner_bd inner) {
        this.innerBd = inner;
        this.long2FloatOpenHashMap.defaultReturnValue(Float.NaN);
        NativeImage nativeImage = new NativeImage(1024, inner.atlasHeight, false);

        for (int i = 0; i < inner.atlasHeight; i++) {
            for (int j = 0; j < 1024; j++) {
                int k = inner.atlas[i * 1024 + j] & 255;
                nativeImage.setColorArgb(j, i, 0xFF000000 | k << 16 | k << 8 | k);
            }
        }

        this.imageTexture = new ImageTexture("font " + inner.name, nativeImage).filter(true, false);
        MinecraftClient.getInstance().getTextureManager().registerTexture(Identifier.of("zelesta", "font/" + inner.name), this.imageTexture);
    }

    public static int[] defaultCharset() {
        IntArrayList intArrayList = new IntArrayList();

        for (int i = 32; i < 127; i++) {
            intArrayList.add(i);
        }

        for (int j = 160; j <= 255; j++) {
            intArrayList.add(j);
        }

        for (int k = 256; k <= 383; k++) {
            intArrayList.add(k);
        }

        for (int l = 1024; l <= 1119; l++) {
            intArrayList.add(l);
        }

        intArrayList.addElements(
            intArrayList.size(), new int[]{8211, 8212, 8216, 8217, 8220, 8221, 8226, 8230, 8249, 8250, 8470, 8592, 8593, 8594, 8595, 8722, 8734, 10003, 10005}
        );
        return intArrayList.toIntArray();
    }

    public boolean has(int var1) {
        return this.innerBd.glyphs.containsKey(var1);
    }

    public float visibleCenterX(String text, float size) {
        float f = 0.0F;
        float positiveInfinity = Float.POSITIVE_INFINITY;
        float negativeInfinity = Float.NEGATIVE_INFINITY;
        int i = -1;
        int j = 0;

        while (j < text.length()) {
            int k = text.codePointAt(j);
            j += Character.charCount(k);
            MsdfFont.Glyph glyph = this.glyphFor(k);
            if (glyph != null) {
                if (i != -1) {
                    f += this.kerningOf(i, k);
                }

                if (glyph.inkWidth > 0.0F) {
                    float f3 = f + glyph.x + glyph.visualCenterX;
                    positiveInfinity = Math.min(positiveInfinity, f3 - glyph.inkWidth / 2.0F);
                    negativeInfinity = Math.max(negativeInfinity, f3 + glyph.inkWidth / 2.0F);
                }

                f += glyph.advance;
                i = k;
            }
        }

        return positiveInfinity <= negativeInfinity ? (positiveInfinity + negativeInfinity) / 2.0F * (size / (float)this.innerBd.glyphSize) : 0.0F;
    }

    public float getTextHeight(float var1) {
        return (this.innerBd.getAscent - this.innerBd.descent + this.innerBd.lineGap) * var1 / (float)this.innerBd.glyphSize;
    }

    public float drawAtBaseline(DrawContext penalizedPathLength, String text, float x, float var4, float size, int textColor) {
        return this.drawGlyphs(penalizedPathLength, text, x, var4, size, 0.0F, textColor, textColor, null);
    }

    public float drawAnimated(DrawContext penalizedPathLength, String text, float x, float var4, float size, float var6, int from, MsdfFont.Callback_cq callback) {
        return this.drawGlyphs(penalizedPathLength, text, x, var4 + this.getAscent(size), size, var6, from, from, callback);
    }

    public float centeredBaseline(float centerY, float size) {
        MsdfFont.Glyph glyph = (MsdfFont.Glyph)this.innerBd.glyphs.get(72);
        float f = glyph != null && glyph.inkWidth > 0.0F ? glyph.y + glyph.visualCenterY : -this.innerBd.getAscent * 0.35F;
        return centerY - f * (size / (float)this.innerBd.glyphSize);
    }

    public float drawGradientAtBaseline(DrawContext penalizedPathLength, String text, float x, float var4, float size, int from, int to) {
        return this.drawGlyphs(penalizedPathLength, text, x, var4, size, 0.0F, from, to, null);
    }

    public float getAscent(float size) {
        return this.innerBd.getAscent * size / (float)this.innerBd.glyphSize;
    }

    public boolean canDisplay(String text) {
        int i = 0;

        while (i < text.length()) {
            int j = text.codePointAt(i);
            i += Character.charCount(j);
            if (!this.innerBd.glyphs.containsKey(j)) {
                return false;
            }
        }

        return true;
    }

    private static float snapToPixel(float var0) {
        double scaleFactor = (double)MinecraftClient.getInstance().getWindow().getScaleFactor();
        return (float)((double)Math.round((double)var0 * scaleFactor) / scaleFactor);
    }

    private float drawGlyphs(DrawContext penalizedPathLength, String text, float x, float var4, float size, float var6, int from, int to, MsdfFont.Callback_cq callback) {
        KawaseBlur text2 = HudPipelines.text();
        if (text.isEmpty()) {
            return this.getWidth(text, size, var6);
        } else {
            float f = size / (float)this.innerBd.glyphSize;
            float width = from == to ? 1.0F : Math.max(1.0F, this.getWidth(text, size, var6));
            int i = callback == null ? 0 : text.codePointCount(0, text.length());
            float x2 = x;
            int j = -1;
            int k = 0;
            Matrix4f matrix = GuiPrimitives.pose(penalizedPathLength);
            BufferBuilder bufferBuilder = GuiPrimitives.beginPhase(text2);

            for (int l = 0; l < text.length(); k++) {
                int i1 = text.codePointAt(l);
                l += Character.charCount(i1);
                MsdfFont.Glyph glyph = this.glyphFor(i1);
                if (glyph != null) {
                    if (j != -1) {
                        x2 += this.kerningOf(j, i1) * f + var6;
                    }

                    if (glyph.width > 0.0F) {
                        float f3 = x2 + glyph.x * f;
                        float f4 = var4 + glyph.y * f;
                        float f5 = f3 + glyph.width * f;
                        float f6 = f4 + glyph.height * f;
                        if (callback == null) {
                            int j1 = from == to ? from : HudColors.lerp(from, to, Math.clamp((f3 - x) / width, 0.0F, 1.0F));
                            int k1 = from == to ? from : HudColors.lerp(from, to, Math.clamp((f5 - x) / width, 0.0F, 1.0F));
                            bufferBuilder.vertex(matrix, f3, f4, 0.0F).texture(glyph.u1, glyph.v1).color(j1);
                            bufferBuilder.vertex(matrix, f3, f6, 0.0F).texture(glyph.u1, glyph.v2).color(j1);
                            bufferBuilder.vertex(matrix, f5, f6, 0.0F).texture(glyph.u2, glyph.v2).color(k1);
                            bufferBuilder.vertex(matrix, f5, f4, 0.0F).texture(glyph.u2, glyph.v1).color(k1);
                        } else {
                            this.innerDb.clearCurrent(from);
                            callback.apply(k, i, this.innerDb);
                            if (HudColors.getAlpha(this.innerDb.getColor) > 0 && this.innerDb.scaleFactor > 0.001F) {
                                this.putGlyphQuad(bufferBuilder, matrix, glyph, f3, f4, f5, f6);
                            }
                        }
                    }

                    x2 += glyph.advance * f;
                    j = i1;
                }
            }

            this.submitText(penalizedPathLength, text2, bufferBuilder);
            return x2 - x;
        }
    }

    private MsdfFont.Glyph glyphFor(int var1) {
        MsdfFont.Glyph glyph = (MsdfFont.Glyph)this.innerBd.glyphs.get(var1);
        return glyph != null ? glyph : (MsdfFont.Glyph)this.innerBd.glyphs.get(63);
    }

    private void putGlyphQuad(BufferBuilder bufferBuilder, Matrix4f matrix, MsdfFont.Glyph glyph, float var4, float var5, float var6, float var7) {
        float f = (var4 + var6) / 2.0F + this.innerDb.x;
        float f1 = (var5 + var7) / 2.0F + this.innerDb.y;
        float f2 = (var6 - var4) / 2.0F * this.innerDb.scaleFactor;
        float f3 = (var7 - var5) / 2.0F * this.innerDb.scaleFactor;
        float cos = (float)Math.cos((double)this.innerDb.angle);
        float sin = (float)Math.sin((double)this.innerDb.angle);
        int getColor = this.innerDb.getColor;
        rotatedVertex(bufferBuilder, matrix, f, f1, -f2, -f3, cos, sin).texture(glyph.u1, glyph.v1).color(getColor);
        rotatedVertex(bufferBuilder, matrix, f, f1, -f2, f3, cos, sin).texture(glyph.u1, glyph.v2).color(getColor);
        rotatedVertex(bufferBuilder, matrix, f, f1, f2, f3, cos, sin).texture(glyph.u2, glyph.v2).color(getColor);
        rotatedVertex(bufferBuilder, matrix, f, f1, f2, -f3, cos, sin).texture(glyph.u2, glyph.v1).color(getColor);
    }

    private float kerningOf(int var1, int var2) {
        long i = (long)var1 << 32 | (long)var2 & 4294967295L;
        float f = this.long2FloatOpenHashMap.get(i);
        if (Float.isNaN(f)) {
            f = (float)STBTruetype.stbtt_GetCodepointKernAdvance(this.innerBd.info, var1, var2) * this.innerBd.scaleFactor;
            this.long2FloatOpenHashMap.put(i, f);
        }

        return f;
    }

    private void submitText(DrawContext penalizedPathLength, KawaseBlur text, BufferBuilder bufferBuilder) {
        text.safeGetUniform("DistPerTexel").setter(128.0F / (float)this.innerBd.margin / 255.0F);
        if (this.imageTexture.getGlTextureView() == null) {
            this.imageTexture.upload();
        }

        text.setSampler("Sampler0", this.imageTexture);
        GuiPrimitives.add(penalizedPathLength, text, BlendMode.NORMAL, bufferBuilder);
    }

    private static VertexConsumer rotatedVertex(BufferBuilder bufferBuilder, Matrix4f matrix, float var2, float var3, float var4, float var5, float cos, float sin) {
        return bufferBuilder.vertex(matrix, var2 + var4 * cos - var5 * sin, var3 + var4 * sin + var5 * cos, 0.0F);
    }

    public void drawIcon(DrawContext penalizedPathLength, int icon, float x, float y, float size, int from, int to) {
        KawaseBlur text = HudPipelines.text();
        MsdfFont.Glyph glyph = (MsdfFont.Glyph)this.innerBd.glyphs.get(icon);
        if (glyph != null && !(glyph.width <= 0.0F)) {
            float f = size / (float)this.innerBd.glyphSize;
            float f1 = x - glyph.visualCenterX * f;
            float f2 = y - glyph.visualCenterY * f;
            float f3 = f1 + glyph.width * f;
            float f4 = f2 + glyph.height * f;
            Matrix4f matrix = GuiPrimitives.pose(penalizedPathLength);
            BufferBuilder bufferBuilder = GuiPrimitives.beginPhase(text);
            int i = from == to ? from : HudColors.lerp(from, to, 0.5F);
            bufferBuilder.vertex(matrix, f1, f2, 0.0F).texture(glyph.u1, glyph.v1).color(from);
            bufferBuilder.vertex(matrix, f1, f4, 0.0F).texture(glyph.u1, glyph.v2).color(i);
            bufferBuilder.vertex(matrix, f3, f4, 0.0F).texture(glyph.u2, glyph.v2).color(to);
            bufferBuilder.vertex(matrix, f3, f2, 0.0F).texture(glyph.u2, glyph.v1).color(i);
            this.submitText(penalizedPathLength, text, bufferBuilder);
        }
    }

    public void drawIcon(DrawContext penalizedPathLength, int icon, float x, float y, float size, int to) {
        this.drawIcon(penalizedPathLength, icon, x, y, size, to, to);
    }

    public float capHeight(float size) {
        MsdfFont.Glyph glyph = (MsdfFont.Glyph)this.innerBd.glyphs.get(72);
        return glyph == null
            ? this.innerBd.getAscent * 0.7F * size / (float)this.innerBd.glyphSize
            : (-glyph.y - (float)this.innerBd.margin) * size / (float)this.innerBd.glyphSize;
    }

    public float getWidth(String text, float size, float var3) {
        float f = size / (float)this.innerBd.glyphSize;
        float f1 = 0.0F;
        int i = -1;
        int j = 0;

        while (j < text.length()) {
            int k = text.codePointAt(j);
            j += Character.charCount(k);
            MsdfFont.Glyph glyph = this.glyphFor(k);
            if (glyph != null) {
                if (i != -1) {
                    f1 += this.kerningOf(i, k) * f + var3;
                }

                f1 += glyph.advance * f;
                i = k;
            }
        }

        return f1;
    }

    public float getWidth(String text, float size) {
        return this.getWidth(text, size, 0.0F);
    }

    public float renderPreparedDraws(DrawContext penalizedPathLength, String text, float x, float var4, float size, float var6, int to) {
        return this.drawGlyphs(penalizedPathLength, text, x, snapToPixel(var4 + this.getAscent(size)), size, var6, to, to, null);
    }

    public float renderPreparedDraws(DrawContext penalizedPathLength, String text, float x, float var4, float size, int getColor) {
        return this.renderPreparedDraws(penalizedPathLength, text, x, var4, size, 0.0F, getColor);
    }

    public float drawGradient(DrawContext penalizedPathLength, String text, float x, float var4, float size, int from, int to) {
        return this.drawGlyphs(penalizedPathLength, text, x, snapToPixel(var4 + this.getAscent(size)), size, 0.0F, from, to, null);
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface Callback_cq {
        void apply(int var1, int var2, MsdfFont.Inner_db inner);
    }

    @Environment(EnvType.CLIENT)
    private static record Glyph(
        float u1,
        float v1,
        float u2,
        float v2,
        float x,
        float y,
        float width,
        float height,
        float advance,
        float visualCenterX,
        float visualCenterY,
        float inkWidth
    ) {
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_bd {
        public final String name;
        public final int glyphSize;
        public final int margin;
        public final ByteBuffer getData;
        public final STBTTFontinfo info = STBTTFontinfo.create();
        public final float scaleFactor;
        public final float getAscent;
        public final float descent;
        public final float lineGap;
        public final Int2ObjectOpenHashMap<MsdfFont.Glyph> glyphs = new Int2ObjectOpenHashMap();
        public final byte[] atlas;
        public final int atlasHeight;

        public Inner_bd(String name, byte[] allBytes, int[] defaultCharset, int glyphSize) {
            this.name = name;
            this.glyphSize = glyphSize;
            this.margin = glyphSize / 8;
            this.getData = BufferUtils.createByteBuffer(allBytes.length).put(allBytes).flip();
            if (!STBTruetype.stbtt_InitFont(this.info, this.getData)) {
                throw new IllegalStateException("Cannot read font " + name);
            } else {
                this.scaleFactor = STBTruetype.stbtt_ScaleForPixelHeight(this.info, (float)glyphSize);
                int[] aint = new int[1];
                int[] aint1 = new int[1];
                int[] aint2 = new int[1];
                STBTruetype.stbtt_GetFontVMetrics(this.info, aint, aint1, aint2);
                this.getAscent = (float)aint[0] * this.scaleFactor;
                this.descent = (float)aint1[0] * this.scaleFactor;
                this.lineGap = (float)aint2[0] * this.scaleFactor;
                ArrayList list = new ArrayList();
                int[] aint3 = new int[1];
                int[] aint4 = new int[1];
                int[] aint5 = new int[1];
                int[] aint6 = new int[1];
                int[] aint7 = new int[1];
                int[] aint8 = new int[1];

                @Environment(EnvType.CLIENT)
                record Data_ds(
                    int codepoint, byte[] pixels, int width, int height, int x, int y, float advance, float visualCenterX, float visualCenterY, float inkWidth
                ) {
                }

                for (int codepoint : defaultCharset) {
                    if (codepoint == 32 || STBTruetype.stbtt_FindGlyphIndex(this.info, codepoint) != 0) {
                        STBTruetype.stbtt_GetCodepointHMetrics(this.info, codepoint, aint7, aint8);
                        ByteBuffer buffer = STBTruetype.stbtt_GetCodepointSDF(
                            this.info, this.scaleFactor, codepoint, this.margin, (byte)-128, 128.0F / (float)this.margin, aint3, aint4, aint5, aint6
                        );
                        if (buffer == null) {
                            list.add(new Data_ds(codepoint, new byte[0], 0, 0, 0, 0, (float)aint7[0] * this.scaleFactor, 0.0F, 0.0F, 0.0F));
                        } else {
                            byte[] pixels = new byte[aint3[0] * aint4[0]];
                            buffer.get(0, pixels);
                            STBTruetype.stbtt_FreeSDF(buffer);
                            int width = aint3[0];
                            int height = aint4[0];
                            int width2 = width;
                            int width3 = -1;
                            int height2 = height;
                            int height3 = -1;

                            for (int height4 = 0; height4 < height; height4++) {
                                int i2 = height4 * width;

                                for (int width4 = 0; width4 < width; width4++) {
                                    int k2 = pixels[i2 + width4] & 255;
                                    if (k2 >= 128) {
                                        if (width4 < width2) {
                                            width2 = width4;
                                        }

                                        if (width4 > width3) {
                                            width3 = width4;
                                        }

                                        if (height4 < height2) {
                                            height2 = height4;
                                        }

                                        if (height4 > height3) {
                                            height3 = height4;
                                        }
                                    }
                                }
                            }

                            float visualCenterX = width2 <= width3 ? (float)(width2 + width3 + 1) / 2.0F : (float)width / 2.0F;
                            float visualCenterY = height2 <= height3 ? (float)(height2 + height3 + 1) / 2.0F : (float)height / 2.0F;
                            list.add(
                                new Data_ds(codepoint, pixels, width, height, aint5[0], aint6[0], (float)aint7[0] * this.scaleFactor, visualCenterX, visualCenterY, (float)Math.max(0, width3 - width2 + 1))
                            );
                        }
                    }
                }

                int[][] aint9 = new int[list.size()][];
                int l2 = 1;
                int i3 = 1;
                int j3 = 0;

                for (int k3 = 0; k3 < list.size(); k3++) {
                    Data_ds data = (Data_ds)list.get(k3);
                    if (l2 + data.width + 1 > 1024) {
                        l2 = 1;
                        i3 += j3 + 1;
                        j3 = 0;
                    }

                    aint9[k3] = new int[]{l2, i3};
                    l2 += data.width + 1;
                    j3 = Math.max(j3, data.height);
                }

                int atlasHeight = 1;

                while (atlasHeight < i3 + j3 + 1) {
                    atlasHeight <<= 1;
                }

                this.atlasHeight = atlasHeight;
                this.atlas = new byte[1024 * this.atlasHeight];

                for (int l3 = 0; l3 < list.size(); l3++) {
                    Data_ds data = (Data_ds)list.get(l3);
                    int i4 = aint9[l3][0];
                    int j4 = aint9[l3][1];

                    for (int k4 = 0; k4 < data.height; k4++) {
                        System.arraycopy(
                            data.pixels,
                            k4 * data.width,
                            this.atlas,
                            (j4 + k4) * 1024 + i4,
                            data.width
                        );
                    }

                    this.glyphs
                        .put(
                            data.codepoint,
                            new MsdfFont.Glyph(
                                (float)i4 / 1024.0F,
                                (float)j4 / (float)this.atlasHeight,
                                (float)(i4 + data.width) / 1024.0F,
                                (float)(j4 + data.height) / (float)this.atlasHeight,
                                (float)data.x,
                                (float)data.y,
                                (float)data.width,
                                (float)data.height,
                                data.advance,
                                data.visualCenterX,
                                data.visualCenterY,
                                data.inkWidth
                            )
                        );
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_db {
        public float x;
        public float y;
        public float scaleFactor;
        public float angle;
        public int getColor;

        public void clearCurrent(int getColor) {
            this.x = this.y = this.angle = 0.0F;
            this.scaleFactor = 1.0F;
            this.getColor = getColor;
        }
    }
}
