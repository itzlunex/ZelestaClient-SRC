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

    public MsdfFont(MsdfFont.Inner_bd var1) {
        this.innerBd = var1;
        this.long2FloatOpenHashMap.defaultReturnValue(Float.NaN);
        NativeImage nativeimage = new NativeImage(1024, var1.atlasHeight, false);

        for (int i = 0; i < var1.atlasHeight; i++) {
            for (int j = 0; j < 1024; j++) {
                int k = var1.atlas[i * 1024 + j] & 255;
                nativeimage.setColorArgb(j, i, 0xFF000000 | k << 16 | k << 8 | k);
            }
        }

        this.imageTexture = new ImageTexture("font " + var1.name, nativeimage).filter(true, false);
        MinecraftClient.getInstance().getTextureManager().registerTexture(Identifier.of("zelesta", "font/" + var1.name), this.imageTexture);
    }

    public static int[] defaultCharset() {
        IntArrayList intarraylist = new IntArrayList();

        for (int i = 32; i < 127; i++) {
            intarraylist.add(i);
        }

        for (int j = 160; j <= 255; j++) {
            intarraylist.add(j);
        }

        for (int k = 256; k <= 383; k++) {
            intarraylist.add(k);
        }

        for (int l = 1024; l <= 1119; l++) {
            intarraylist.add(l);
        }

        intarraylist.addElements(
            intarraylist.size(), new int[]{8211, 8212, 8216, 8217, 8220, 8221, 8226, 8230, 8249, 8250, 8470, 8592, 8593, 8594, 8595, 8722, 8734, 10003, 10005}
        );
        return intarraylist.toIntArray();
    }

    public boolean has(int var1) {
        return this.innerBd.glyphs.containsKey(var1);
    }

    public float visibleCenterX(String var1, float var2) {
        float f = 0.0F;
        float f1 = Float.POSITIVE_INFINITY;
        float f2 = Float.NEGATIVE_INFINITY;
        int i = -1;
        int j = 0;

        while (j < var1.length()) {
            int k = var1.codePointAt(j);
            j += Character.charCount(k);
            MsdfFont.Glyph msdffont$glyph = this.priv_day(k);
            if (msdffont$glyph != null) {
                if (i != -1) {
                    f += this.priv_qay(i, k);
                }

                if (msdffont$glyph.inkWidth > 0.0F) {
                    float f3 = f + msdffont$glyph.x + msdffont$glyph.visualCenterX;
                    f1 = Math.min(f1, f3 - msdffont$glyph.inkWidth / 2.0F);
                    f2 = Math.max(f2, f3 + msdffont$glyph.inkWidth / 2.0F);
                }

                f += msdffont$glyph.advance;
                i = k;
            }
        }

        return f1 <= f2 ? (f1 + f2) / 2.0F * (var2 / (float)this.innerBd.glyphSize) : 0.0F;
    }

    public float getTextHeight(float var1) {
        return (this.innerBd.getAscent - this.innerBd.descent + this.innerBd.lineGap) * var1 / (float)this.innerBd.glyphSize;
    }

    public float drawAtBaseline(DrawContext var1, String var2, float var3, float var4, float var5, int var6) {
        return this.priv_cay(var1, var2, var3, var4, var5, 0.0F, var6, var6, null);
    }

    public float drawAnimated(DrawContext var1, String var2, float var3, float var4, float var5, float var6, int var7, MsdfFont.Callback_cq var8) {
        return this.priv_cay(var1, var2, var3, var4 + this.getAscent(var5), var5, var6, var7, var7, var8);
    }

    public float centeredBaseline(float var1, float var2) {
        MsdfFont.Glyph msdffont$glyph = (MsdfFont.Glyph)this.innerBd.glyphs.get(72);
        float f = msdffont$glyph != null && msdffont$glyph.inkWidth > 0.0F ? msdffont$glyph.y + msdffont$glyph.visualCenterY : -this.innerBd.getAscent * 0.35F;
        return var1 - f * (var2 / (float)this.innerBd.glyphSize);
    }

    public float drawGradientAtBaseline(DrawContext var1, String var2, float var3, float var4, float var5, int var6, int var7) {
        return this.priv_cay(var1, var2, var3, var4, var5, 0.0F, var6, var7, null);
    }

    public float getAscent(float var1) {
        return this.innerBd.getAscent * var1 / (float)this.innerBd.glyphSize;
    }

    public boolean canDisplay(String var1) {
        int i = 0;

        while (i < var1.length()) {
            int j = var1.codePointAt(i);
            i += Character.charCount(j);
            if (!this.innerBd.glyphs.containsKey(j)) {
                return false;
            }
        }

        return true;
    }

    private static float priv_ray(float var0) {
        double d0 = (double)MinecraftClient.getInstance().getWindow().getScaleFactor();
        return (float)((double)Math.round((double)var0 * d0) / d0);
    }

    private float priv_cay(DrawContext var1, String var2, float var3, float var4, float var5, float var6, int var7, int var8, MsdfFont.Callback_cq var9) {
        KawaseBlur kawaseblur = HudPipelines.text();
        if (var2.isEmpty()) {
            return this.getWidth(var2, var5, var6);
        } else {
            float f = var5 / (float)this.innerBd.glyphSize;
            float f1 = var7 == var8 ? 1.0F : Math.max(1.0F, this.getWidth(var2, var5, var6));
            int i = var9 == null ? 0 : var2.codePointCount(0, var2.length());
            float f2 = var3;
            int j = -1;
            int k = 0;
            Matrix4f matrix4f = GuiPrimitives.pose(var1);
            BufferBuilder bufferbuilder = GuiPrimitives.beginPhase(kawaseblur);

            for (int l = 0; l < var2.length(); k++) {
                int i1 = var2.codePointAt(l);
                l += Character.charCount(i1);
                MsdfFont.Glyph msdffont$glyph = this.priv_day(i1);
                if (msdffont$glyph != null) {
                    if (j != -1) {
                        f2 += this.priv_qay(j, i1) * f + var6;
                    }

                    if (msdffont$glyph.width > 0.0F) {
                        float f3 = f2 + msdffont$glyph.x * f;
                        float f4 = var4 + msdffont$glyph.y * f;
                        float f5 = f3 + msdffont$glyph.width * f;
                        float f6 = f4 + msdffont$glyph.height * f;
                        if (var9 == null) {
                            int j1 = var7 == var8 ? var7 : HudColors.lerp(var7, var8, Math.clamp((f3 - var3) / f1, 0.0F, 1.0F));
                            int k1 = var7 == var8 ? var7 : HudColors.lerp(var7, var8, Math.clamp((f5 - var3) / f1, 0.0F, 1.0F));
                            bufferbuilder.vertex(matrix4f, f3, f4, 0.0F).texture(msdffont$glyph.u1, msdffont$glyph.v1).color(j1);
                            bufferbuilder.vertex(matrix4f, f3, f6, 0.0F).texture(msdffont$glyph.u1, msdffont$glyph.v2).color(j1);
                            bufferbuilder.vertex(matrix4f, f5, f6, 0.0F).texture(msdffont$glyph.u2, msdffont$glyph.v2).color(k1);
                            bufferbuilder.vertex(matrix4f, f5, f4, 0.0F).texture(msdffont$glyph.u2, msdffont$glyph.v1).color(k1);
                        } else {
                            this.innerDb.clearCurrent(var7);
                            var9.apply(k, i, this.innerDb);
                            if (HudColors.getAlpha(this.innerDb.getColor) > 0 && this.innerDb.scaleFactor > 0.001F) {
                                this.priv_jay(bufferbuilder, matrix4f, msdffont$glyph, f3, f4, f5, f6);
                            }
                        }
                    }

                    f2 += msdffont$glyph.advance * f;
                    j = i1;
                }
            }

            this.priv_kay(var1, kawaseblur, bufferbuilder);
            return f2 - var3;
        }
    }

    private MsdfFont.Glyph priv_day(int var1) {
        MsdfFont.Glyph msdffont$glyph = (MsdfFont.Glyph)this.innerBd.glyphs.get(var1);
        return msdffont$glyph != null ? msdffont$glyph : (MsdfFont.Glyph)this.innerBd.glyphs.get(63);
    }

    private void priv_jay(BufferBuilder var1, Matrix4f var2, MsdfFont.Glyph var3, float var4, float var5, float var6, float var7) {
        float f = (var4 + var6) / 2.0F + this.innerDb.x;
        float f1 = (var5 + var7) / 2.0F + this.innerDb.y;
        float f2 = (var6 - var4) / 2.0F * this.innerDb.scaleFactor;
        float f3 = (var7 - var5) / 2.0F * this.innerDb.scaleFactor;
        float f4 = (float)Math.cos((double)this.innerDb.angle);
        float f5 = (float)Math.sin((double)this.innerDb.angle);
        int i = this.innerDb.getColor;
        priv_hay(var1, var2, f, f1, -f2, -f3, f4, f5).texture(var3.u1, var3.v1).color(i);
        priv_hay(var1, var2, f, f1, -f2, f3, f4, f5).texture(var3.u1, var3.v2).color(i);
        priv_hay(var1, var2, f, f1, f2, f3, f4, f5).texture(var3.u2, var3.v2).color(i);
        priv_hay(var1, var2, f, f1, f2, -f3, f4, f5).texture(var3.u2, var3.v1).color(i);
    }

    private float priv_qay(int var1, int var2) {
        long i = (long)var1 << 32 | (long)var2 & 4294967295L;
        float f = this.long2FloatOpenHashMap.get(i);
        if (Float.isNaN(f)) {
            f = (float)STBTruetype.stbtt_GetCodepointKernAdvance(this.innerBd.info, var1, var2) * this.innerBd.scaleFactor;
            this.long2FloatOpenHashMap.put(i, f);
        }

        return f;
    }

    private void priv_kay(DrawContext var1, KawaseBlur var2, BufferBuilder var3) {
        var2.safeGetUniform("DistPerTexel").setter(128.0F / (float)this.innerBd.margin / 255.0F);
        if (this.imageTexture.getGlTextureView() == null) {
            this.imageTexture.upload();
        }

        var2.setSampler("Sampler0", this.imageTexture);
        GuiPrimitives.add(var1, var2, BlendMode.NORMAL, var3);
    }

    private static VertexConsumer priv_hay(BufferBuilder var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        return var0.vertex(var1, var2 + var4 * var6 - var5 * var7, var3 + var4 * var7 + var5 * var6, 0.0F);
    }

    public void drawIcon(DrawContext var1, int var2, float var3, float var4, float var5, int var6, int var7) {
        KawaseBlur kawaseblur = HudPipelines.text();
        MsdfFont.Glyph msdffont$glyph = (MsdfFont.Glyph)this.innerBd.glyphs.get(var2);
        if (msdffont$glyph != null && !(msdffont$glyph.width <= 0.0F)) {
            float f = var5 / (float)this.innerBd.glyphSize;
            float f1 = var3 - msdffont$glyph.visualCenterX * f;
            float f2 = var4 - msdffont$glyph.visualCenterY * f;
            float f3 = f1 + msdffont$glyph.width * f;
            float f4 = f2 + msdffont$glyph.height * f;
            Matrix4f matrix4f = GuiPrimitives.pose(var1);
            BufferBuilder bufferbuilder = GuiPrimitives.beginPhase(kawaseblur);
            int i = var6 == var7 ? var6 : HudColors.lerp(var6, var7, 0.5F);
            bufferbuilder.vertex(matrix4f, f1, f2, 0.0F).texture(msdffont$glyph.u1, msdffont$glyph.v1).color(var6);
            bufferbuilder.vertex(matrix4f, f1, f4, 0.0F).texture(msdffont$glyph.u1, msdffont$glyph.v2).color(i);
            bufferbuilder.vertex(matrix4f, f3, f4, 0.0F).texture(msdffont$glyph.u2, msdffont$glyph.v2).color(var7);
            bufferbuilder.vertex(matrix4f, f3, f2, 0.0F).texture(msdffont$glyph.u2, msdffont$glyph.v1).color(i);
            this.priv_kay(var1, kawaseblur, bufferbuilder);
        }
    }

    public void drawIcon(DrawContext var1, int var2, float var3, float var4, float var5, int var6) {
        this.drawIcon(var1, var2, var3, var4, var5, var6, var6);
    }

    public float capHeight(float var1) {
        MsdfFont.Glyph msdffont$glyph = (MsdfFont.Glyph)this.innerBd.glyphs.get(72);
        return msdffont$glyph == null
            ? this.innerBd.getAscent * 0.7F * var1 / (float)this.innerBd.glyphSize
            : (-msdffont$glyph.y - (float)this.innerBd.margin) * var1 / (float)this.innerBd.glyphSize;
    }

    public float getWidth(String var1, float var2, float var3) {
        float f = var2 / (float)this.innerBd.glyphSize;
        float f1 = 0.0F;
        int i = -1;
        int j = 0;

        while (j < var1.length()) {
            int k = var1.codePointAt(j);
            j += Character.charCount(k);
            MsdfFont.Glyph msdffont$glyph = this.priv_day(k);
            if (msdffont$glyph != null) {
                if (i != -1) {
                    f1 += this.priv_qay(i, k) * f + var3;
                }

                f1 += msdffont$glyph.advance * f;
                i = k;
            }
        }

        return f1;
    }

    public float getWidth(String var1, float var2) {
        return this.getWidth(var1, var2, 0.0F);
    }

    public float renderPreparedDraws(DrawContext var1, String var2, float var3, float var4, float var5, float var6, int var7) {
        return this.priv_cay(var1, var2, var3, priv_ray(var4 + this.getAscent(var5)), var5, var6, var7, var7, null);
    }

    public float renderPreparedDraws(DrawContext var1, String var2, float var3, float var4, float var5, int var6) {
        return this.renderPreparedDraws(var1, var2, var3, var4, var5, 0.0F, var6);
    }

    public float drawGradient(DrawContext var1, String var2, float var3, float var4, float var5, int var6, int var7) {
        return this.priv_cay(var1, var2, var3, priv_ray(var4 + this.getAscent(var5)), var5, 0.0F, var6, var7, null);
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface Callback_cq {
        void apply(int var1, int var2, MsdfFont.Inner_db var3);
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

        public Inner_bd(String var1, byte[] var2, int[] var3, int var4) {
            this.name = var1;
            this.glyphSize = var4;
            this.margin = var4 / 8;
            this.getData = BufferUtils.createByteBuffer(var2.length).put(var2).flip();
            if (!STBTruetype.stbtt_InitFont(this.info, this.getData)) {
                throw new IllegalStateException("Cannot read font " + var1);
            } else {
                this.scaleFactor = STBTruetype.stbtt_ScaleForPixelHeight(this.info, (float)var4);
                int[] aint = new int[1];
                int[] aint1 = new int[1];
                int[] aint2 = new int[1];
                STBTruetype.stbtt_GetFontVMetrics(this.info, aint, aint1, aint2);
                this.getAscent = (float)aint[0] * this.scaleFactor;
                this.descent = (float)aint1[0] * this.scaleFactor;
                this.lineGap = (float)aint2[0] * this.scaleFactor;
                ArrayList arraylist = new ArrayList();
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

                for (int i : var3) {
                    if (i == 32 || STBTruetype.stbtt_FindGlyphIndex(this.info, i) != 0) {
                        STBTruetype.stbtt_GetCodepointHMetrics(this.info, i, aint7, aint8);
                        ByteBuffer bytebuffer = STBTruetype.stbtt_GetCodepointSDF(
                            this.info, this.scaleFactor, i, this.margin, (byte)-128, 128.0F / (float)this.margin, aint3, aint4, aint5, aint6
                        );
                        if (bytebuffer == null) {
                            arraylist.add(new Data_ds(i, new byte[0], 0, 0, 0, 0, (float)aint7[0] * this.scaleFactor, 0.0F, 0.0F, 0.0F));
                        } else {
                            byte[] abyte = new byte[aint3[0] * aint4[0]];
                            bytebuffer.get(0, abyte);
                            STBTruetype.stbtt_FreeSDF(bytebuffer);
                            int j = aint3[0];
                            int k = aint4[0];
                            int l = j;
                            int i1 = -1;
                            int j1 = k;
                            int k1 = -1;

                            for (int l1 = 0; l1 < k; l1++) {
                                int i2 = l1 * j;

                                for (int j2 = 0; j2 < j; j2++) {
                                    int k2 = abyte[i2 + j2] & 255;
                                    if (k2 >= 128) {
                                        if (j2 < l) {
                                            l = j2;
                                        }

                                        if (j2 > i1) {
                                            i1 = j2;
                                        }

                                        if (l1 < j1) {
                                            j1 = l1;
                                        }

                                        if (l1 > k1) {
                                            k1 = l1;
                                        }
                                    }
                                }
                            }

                            float f = l <= i1 ? (float)(l + i1 + 1) / 2.0F : (float)j / 2.0F;
                            float f1 = j1 <= k1 ? (float)(j1 + k1 + 1) / 2.0F : (float)k / 2.0F;
                            arraylist.add(
                                new Data_ds(i, abyte, j, k, aint5[0], aint6[0], (float)aint7[0] * this.scaleFactor, f, f1, (float)Math.max(0, i1 - l + 1))
                            );
                        }
                    }
                }

                int[][] aint9 = new int[arraylist.size()][];
                int l2 = 1;
                int i3 = 1;
                int j3 = 0;

                for (int k3 = 0; k3 < arraylist.size(); k3++) {
                    Data_ds msdffont$inner_bd$data_ds = (Data_ds)arraylist.get(k3);
                    if (l2 + msdffont$inner_bd$data_ds.width + 1 > 1024) {
                        l2 = 1;
                        i3 += j3 + 1;
                        j3 = 0;
                    }

                    aint9[k3] = new int[]{l2, i3};
                    l2 += msdffont$inner_bd$data_ds.width + 1;
                    j3 = Math.max(j3, msdffont$inner_bd$data_ds.height);
                }

                int b0 = 1;

                while (b0 < i3 + j3 + 1) {
                    b0 <<= 1;
                }

                this.atlasHeight = b0;
                this.atlas = new byte[1024 * this.atlasHeight];

                for (int l3 = 0; l3 < arraylist.size(); l3++) {
                    Data_ds msdffont$inner_bd$data_ds1 = (Data_ds)arraylist.get(l3);
                    int i4 = aint9[l3][0];
                    int j4 = aint9[l3][1];

                    for (int k4 = 0; k4 < msdffont$inner_bd$data_ds1.height; k4++) {
                        System.arraycopy(
                            msdffont$inner_bd$data_ds1.pixels,
                            k4 * msdffont$inner_bd$data_ds1.width,
                            this.atlas,
                            (j4 + k4) * 1024 + i4,
                            msdffont$inner_bd$data_ds1.width
                        );
                    }

                    this.glyphs
                        .put(
                            msdffont$inner_bd$data_ds1.codepoint,
                            new MsdfFont.Glyph(
                                (float)i4 / 1024.0F,
                                (float)j4 / (float)this.atlasHeight,
                                (float)(i4 + msdffont$inner_bd$data_ds1.width) / 1024.0F,
                                (float)(j4 + msdffont$inner_bd$data_ds1.height) / (float)this.atlasHeight,
                                (float)msdffont$inner_bd$data_ds1.x,
                                (float)msdffont$inner_bd$data_ds1.y,
                                (float)msdffont$inner_bd$data_ds1.width,
                                (float)msdffont$inner_bd$data_ds1.height,
                                msdffont$inner_bd$data_ds1.advance,
                                msdffont$inner_bd$data_ds1.visualCenterX,
                                msdffont$inner_bd$data_ds1.visualCenterY,
                                msdffont$inner_bd$data_ds1.inkWidth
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

        public void clearCurrent(int var1) {
            this.x = this.y = this.angle = 0.0F;
            this.scaleFactor = 1.0F;
            this.getColor = var1;
        }
    }
}
