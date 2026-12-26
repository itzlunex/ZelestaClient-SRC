package zelesta.hud.hud;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.IntUnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.util.Util;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.client.gui.ScreenRect;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.joml.Vector2f;
import zelesta.hud.module.HudModules;
import zelesta.hud.module.impl.HudSettingsModule;
import zelesta.hud.render.CornerShape;
import zelesta.hud.render.Corners;
import zelesta.hud.render.Gradient;
import zelesta.hud.render.HudColors;
import zelesta.hud.render.HudDraw;
import zelesta.hud.render.Paint;
import zelesta.hud.render.font.FontWeight;
import zelesta.hud.render.font.Fonts;
import zelesta.hud.render.font.MsdfFont;
import zelesta.hud.render.gpu.GaussianBlur;
import zelesta.mixins.DrawContextAccessor;
import zelesta.topka.other.screen.GlassUi;
import zelesta.topka.other.utils.render.GlassBlurRenderer;
import zelesta.topka.other.utils.render.MirageGlassPipeline;
import zelesta.topka.unsorted.Unnamed_Se;

@Environment(EnvType.CLIENT)
public final class PieceStyle {
    public static final int M = 8;
    public static final int G = 6;
    public static final int GAP = 2;
    public static final int PAD = 6;
    public static final int SPACING = 6;
    public static final int SPACING_TIGHT = 4;
    public static final int ROW = 20;
    public static final float R = 8.0F;
    public static final float RI = 6.0F;
    private static final float FLOAT_VALUE = 22.0F;
    public static final float ICON = 12.0F;
    private static final float FLOAT_VALUE_2 = 0.82215F;
    private static final Pattern PATTERN = Pattern.compile("(?U)(\\d+)\\s*$");
    public static final int TILE = -16777216;
    public static final int CHIP = -16711423;
    public static final int OFF = -7631975;
    public static final int TXT = -1250062;
    public static final int BG = -8026227;
    private static final float FLOAT_VALUE_3 = 14.0F;
    private static final float FLOAT_VALUE_4 = 52.0F;
    private static final float FLOAT_VALUE_5 = 320.0F;
    private static final float FLOAT_VALUE_6 = 520.0F;
    private static final float FLOAT_VALUE_7 = 0.70710677F;
    private static final List<PieceStyle.Data_ay> LIST = new ArrayList<>();
    private static HudContext hudContext;
    private static final Map<String, String[]> MAP = new HashMap<>();
    private static final double DOUBLE_VALUE = 0.34;
    private static final double DOUBLE_VALUE_2 = 0.9;
    private static final float FLOAT_VALUE_8 = 0.6F;
    private static final float FLOAT_VALUE_9 = 0.6F;
    private static final Map<String, PieceStyle.Inner_t> MAP_2 = new HashMap<>();
    public static final int SPLIT = 4;
    public static final float MERGED_TEXT_PAD = 1.0F;
    private static final float FLOAT_VALUE_10 = 8.0F;
    private static final RowLayout.Data_ag DATA_AG = new RowLayout.Data_ag(20.0F, 6.0F, 6.0F, 4.0F);
    private static final float FLOAT_VALUE_11 = 0.05F;
    private static final float FLOAT_VALUE_12 = 8.0F;
    private static final float FLOAT_VALUE_13 = 0.12F;
    private static final int INT_VALUE = 6;
    private static final Map<String, PieceStyle.Inner_an> MAP_3 = new HashMap<>();
    private static float floatValue = 10.0F;
    private static float[] floatValues = new float[64];
    private static final int INT_VALUE_2 = 256;
    private static final float[][] FLOAT_VALUES = new float[3][8192];
    private static final int[][] INT_VALUES = new int[3][4096];
    private static final float[] FLOAT_VALUES_2 = new float[257];
    private static final float[] FLOAT_VALUES_3 = new float[257];
    private static final float[] FLOAT_VALUES_4 = new float[257];
    private static final float[] FLOAT_VALUES_5 = new float[257];
    private static final float[] FLOAT_VALUES_6 = new float[257];
    private static int intValue = 0;
    private static final float FLOAT_VALUE_14 = 0.55F;
    private static final float FLOAT_VALUE_15 = 1.3F;

    public static PieceStyle.Cell iconCell(PieceStyle.Icon var0) {
        PieceStyle.Cell piecestyle$cell = new PieceStyle.Cell();
        piecestyle$cell.fill = chipFill();
        piecestyle$cell.w = 20.0F;
        piecestyle$cell.align = 2;
        piecestyle$cell.pad = 0.0F;
        piecestyle$cell.icon = var0;
        piecestyle$cell.iw = var0.effect != null ? 16.0F : (var0.itemStack != null ? 14.0F : 13.0F);
        if (var0.skinTexture != null) {
            piecestyle$cell.iw = 12.0F;
            var0.boxR = 3.0F;
        }

        piecestyle$cell.pinRight = true;
        return piecestyle$cell;
    }

    private PieceStyle() {
    }

    public static Measure el(DrawContext var0, HudContext var1, PieceStyle.Cell var2) {
        float f = var2.h > 0.0F ? var2.h : 20.0F;
        float f1 = var2.pad >= 0.0F ? var2.pad : 6.0F;
        float f2 = var2.padL >= 0.0F ? var2.padL : f1;
        float f3 = var2.padR >= 0.0F ? var2.padR : f1;
        float f4 = var2.fontSize > 0.0F ? var2.fontSize : 15.0F;
        float f5 = var2.secondarySize > 0.0F ? var2.secondarySize : f4;
        float f6 = var2.text != null ? measureText(var1, var2.text, f4, var2.bold) : 0.0F;
        float f7 = var2.text2 != null ? measureText(var1, var2.text2, f5, var2.bold) : 0.0F;
        float f8 = var2.icon != null ? (var2.iw > 0.0F ? var2.iw : 12.0F) : 0.0F;
        float f9 = var2.icon != null && var2.text != null ? (var2.spacing >= 0.0F ? var2.spacing : 6.0F) : 0.0F;
        float f10 = f8 + f9 + f6 + f7;
        float f11 = var2.iconR != null ? (var2.iwR > 0.0F ? var2.iwR : 12.0F) : 0.0F;
        float f12 = var2.w > 0.0F ? var2.w : f2 + f10 + (f11 > 0.0F ? (var2.gapR > 0.0F ? var2.gapR : 10.0F) + f11 : 0.0F) + f3;
        if (var2.minW > 0.0F) {
            f12 = Math.max(f12, var2.minW);
        }

        if (var0 == null) {
            return new Measure(f12, f);
        } else {
            float f13 = var2.y + f / 2.0F;
            float f14 = var1 != null ? var1.getAlpha : 1.0F;
            float f15 = f14 * var2.fillAlpha;
            if (var2.fill != 0 && f15 > 0.004F) {
                float f16 = var2.r > 0.0F ? var2.r : 8.0F;
                boolean flag = isGlass() && (var2.fill == -16777216 || var2.fill == -16711423 || var2.fill == tileFill() || var2.fill == chipFill());
                int i = var2.fill;
                if (flag) {
                    if (var1 != null) {
                        var1.getAlpha = f15;
                        drawHudGlass(var1, var2.x, var2.y, f12, f, f16);
                        var1.getAlpha = f14;
                    }

                    if (i == -16777216) {
                        i = tileFill();
                    } else if (i == -16711423) {
                        i = chipFill();
                    }
                }

                rr(var0, var2.x, var2.y, f12, f, f16, i, f15);
            }

            if (var2.progress >= 0.0F) {
                float f21 = 4.0F;
                float f23 = var2.x + f2;
                float f24 = Math.max(2.0F, f12 - f2 - f3);
                float f17 = f13 - f21 / 2.0F;
                rr(var0, f23, f17, f24, f21, f21 / 2.0F, trackFill(), f14);
                float f18 = f24 * Math.clamp(var2.progress, 0.0F, 1.0F);
                if (f18 > 0.5F) {
                    rr(var0, f23, f17, Math.max(f18, f21), f21, f21 / 2.0F, var2.progressColor != 0 ? var2.progressColor : A(), f14);
                }
            }

            float f22 = var2.align == 2 ? var2.x + f12 / 2.0F - f10 / 2.0F : (var2.align == 1 ? var2.x + f12 - f3 - f10 : var2.x + f2);
            if (var2.icon != null) {
                swapIcon(var0, var1, var2.iconKey, var2.icon, f22, f13, f8);
                f22 += f8 + f9;
            }

            if (var2.text != null) {
                if (var2.snapTextX && var1 != null) {
                    f22 = var1.snapTextX(f22);
                }

                int j = var2.color != 0 ? var2.color : txtColor();
                int k = var2.color2 != 0 ? var2.color2 : offColor();
                MsdfFont msdffont = var1 == null ? null : (var2.bold ? var1.bold : var1.medium);
                if (var2.text2 != null && !var2.text2.isEmpty() && msdffont != null) {
                    float f25 = f4 * 0.82215F;
                    float f19 = f5 * 0.82215F;
                    float f20 = msdffont.centeredBaseline(f13, Math.max(f25, f19));
                    msdffont.drawAtBaseline(var0, var2.text, f22, f20, f25, priv_dr(j, f14));
                    msdffont.drawAtBaseline(var0, var2.text2, f22 + f6, f20, f19, priv_dr(k, f14));
                } else if (var2.align == 2 && var2.icon == null && var2.iconR == null && var2.text2 == null) {
                    txt(var0, var1, var2.text, var2.x + f12 / 2.0F, f13, f4, j, var2.bold, 2);
                } else {
                    txt(var0, var1, var2.text, f22, f13, f4, j, var2.bold, 0);
                    if (var2.text2 != null) {
                        txt(var0, var1, var2.text2, f22 + f6, f13, f5, k, var2.bold, 0);
                    }
                }
            }

            if (var2.iconR != null) {
                swapIcon(var0, var1, var2.iconKey == null ? null : var2.iconKey + ">", var2.iconR, var2.x + f12 - f3 - f11, f13, f11);
            }

            return new Measure(f12, f);
        }
    }

    public static void separator(DrawContext var0, HudContext var1, PieceLayout.Missing var2, float var3, float var4) {
        int i = offColor();
        float f = var1.getAlpha;
        switch (var2) {
            case LINE:
                rr(var0, var3 - 0.25F, var4 - 5.5F, 0.5F, 11.0F, 0.0F, 587202559, f);
                break;
            case DOT:
                rr(var0, var3 - 1.25F, var4 - 1.25F, 2.5F, 2.5F, 1.25F, i, f);
                break;
            case BULLET:
                rr(var0, var3 - 2.25F, var4 - 2.25F, 4.5F, 4.5F, 2.25F, i, f);
                break;
            case PIPE:
                rr(var0, var3 - 0.75F, var4 - 5.5F, 1.5F, 11.0F, 0.75F, i, f);
                break;
            case SLASH:
                priv_sr(var0, var3, var4, 18.0F, 1.5F, 12.0F, i, f);
                break;
            case DASH:
                rr(var0, var3 - 3.0F, var4 - 0.75F, 6.0F, 1.5F, 0.75F, i, f);
        }
    }

    public static int A() {
        return Paint.accent();
    }

    public static void graph(DrawContext var0, float var1, float var2, float var3, float var4, float var5, float var6, float[] var7, float var8) {
        if (var7 != null && var7.length >= 3) {
            float f = 10.0F;

            for (float f1 : var7) {
                if (f1 > f) {
                    f = f1;
                }
            }

            floatValue = floatValue + (f - floatValue) * 0.05F;
            float f17 = Math.max(8.0F, floatValue);
            int i3 = var7.length;
            if (i3 > floatValues.length) {
                floatValues = new float[i3];
            }

            float[] afloat1 = floatValues;

            for (int j3 = 0; j3 < i3; j3++) {
                afloat1[j3] = priv_mr(var7, j3);
            }

            int k3 = A();
            int i = Paint.gradient(k3) ? Paint.gradientEnd() : k3;
            Matrix3x2f matrix3x2f = new Matrix3x2f(var0.getMatrices());
            ScreenRect screenrect = ((DrawContextAccessor)var0).night$scissorStack().peekLast();
            int j = (int)Math.floor((double)var1);
            int k = (int)Math.ceil((double)(var1 + var3));
            int l = (int)Math.floor((double)var2);
            int i1 = (int)Math.ceil((double)(var2 + var4));
            ScreenRect screenrect1 = new ScreenRect(j, l, Math.max(1, k - j), Math.max(1, i1 - l)).transform(matrix3x2f);
            ScreenRect screenrect2 = screenrect != null ? screenrect.intersection(screenrect1) : screenrect1;
            if (screenrect2 != null) {
                float[] afloat = FLOAT_VALUES[intValue];
                int[] aint = INT_VALUES[intValue];
                intValue = (intValue + 1) % 3;
                float f2 = (float)i3 - 2.0F;
                float f3 = MathHelper.clamp(var8, 0.0F, 1.0F);
                float f4 = isLiquidGlass() ? glassRadius(var3, var6) : Math.min(8.0F, Math.min(var3, var6) / 2.0F);

                for (int j1 = 0; j1 <= 256; j1++) {
                    float f5 = (float)j1 / 256.0F;
                    float f6 = f3 + f5 * f2;
                    int k1 = Math.min((int)f6, i3 - 2);
                    float f7 = f6 - (float)k1;
                    float f8 = f7 * f7;
                    float f9 = f8 * f7;
                    float f10 = (2.0F * f9 - 3.0F * f8 + 1.0F) * var7[k1]
                        + (f9 - 2.0F * f8 + f7) * afloat1[k1]
                        + (-2.0F * f9 + 3.0F * f8) * var7[k1 + 1]
                        + (f9 - f8) * afloat1[k1 + 1];
                    float f11 = MathHelper.clamp(f10 / f17, 0.0F, 1.0F);
                    float f12 = priv_lr(f5 * var3, var3, f4);
                    FLOAT_VALUES_2[j1] = var1 + f5 * var3;
                    FLOAT_VALUES_3[j1] = var2 + var4 - (f11 * (var4 - 10.0F) + 5.0F);
                    FLOAT_VALUES_4[j1] = Math.max(FLOAT_VALUES_3[j1], Math.min(var2 + var4, var5 + var6 - f12));
                }

                for (int l3 = 0; l3 <= 256; l3++) {
                    int j4 = Math.max(0, l3 - 1);
                    int l4 = Math.min(256, l3 + 1);
                    float f20 = FLOAT_VALUES_2[l4] - FLOAT_VALUES_2[j4];
                    float f23 = FLOAT_VALUES_3[l4] - FLOAT_VALUES_3[j4];
                    float f25 = Math.max((float)Math.sqrt((double)(f20 * f20 + f23 * f23)), 1.0E-4F);
                    FLOAT_VALUES_5[l3] = -f23 / f25;
                    FLOAT_VALUES_6[l3] = f20 / f25;
                }

                int i4 = 0;

                for (int k4 = 1; k4 <= 256; k4++) {
                    float f18 = FLOAT_VALUES_2[k4 - 1];
                    float f21 = FLOAT_VALUES_3[k4 - 1];
                    float f24 = FLOAT_VALUES_2[k4];
                    float f26 = FLOAT_VALUES_3[k4];
                    float f27 = FLOAT_VALUES_5[k4 - 1];
                    float f28 = FLOAT_VALUES_6[k4 - 1];
                    float f29 = FLOAT_VALUES_5[k4];
                    float f30 = FLOAT_VALUES_6[k4];
                    float f13 = 1.0F;
                    float f14 = 1.0F;
                    float f15 = FLOAT_VALUES_4[k4 - 1];
                    float f16 = FLOAT_VALUES_4[k4];
                    int l1 = i == k3 ? k3 : HudColors.lerp(k3, i, ((float)k4 - 0.5F) / 256.0F);
                    int i2 = l1 & 16777215;
                    int j2 = i2 | 1207959552;
                    int k2 = i4 * 8;
                    int l2 = i4 * 4;
                    afloat[k2] = f18;
                    afloat[k2 + 1] = f21;
                    aint[l2] = priv_wr(j2, f13);
                    afloat[k2 + 2] = f18;
                    afloat[k2 + 3] = f15;
                    aint[l2 + 1] = i2;
                    afloat[k2 + 4] = f24;
                    afloat[k2 + 5] = f16;
                    aint[l2 + 2] = i2;
                    afloat[k2 + 6] = f24;
                    afloat[k2 + 7] = f26;
                    aint[l2 + 3] = priv_wr(j2, f14);
                    i4 = priv_pr(afloat, aint, ++i4, f18, f21, f27, f28, f24, f26, f29, f30, -0.55F, 0.55F, l1, l1, f13, f14);
                    i4 = priv_pr(afloat, aint, i4, f18, f21, f27, f28, f24, f26, f29, f30, 0.55F, 1.3F, l1, i2, f13, f14);
                    i4 = priv_pr(afloat, aint, i4, f18, f21, f27, f28, f24, f26, f29, f30, -1.3F, -0.55F, i2, l1, f13, f14);
                }

                for (int b0 = 0; b0 < i4 * 8; b0 += 2) {
                    float f19 = MathHelper.clamp(afloat[b0 + 1], var5, var5 + var6);
                    float f22 = priv_lr(f19 - var5, var6, f4);
                    afloat[b0] = MathHelper.clamp(afloat[b0], var1 + f22, var1 + var3 - f22);
                    afloat[b0 + 1] = f19;
                }

                var0.state.addSimpleElement(new PieceStyle.Inner_bi(matrix3x2f, afloat, aint, i4, screenrect, screenrect2));
            }
        }
    }

    public static void missing(HudContext var0, PieceLayout var1, float var2, float var3, float var4, float var5) {
        PieceLayout.Separator piecelayout$separator = var1 == null ? PieceLayout.Separator.BAR : var1.missing();
        DrawContext drawcontext = var0.penalizedPathLength;
        float f = var2 + var4 / 2.0F;
        float f1 = var3 + var5 / 2.0F;
        int i = offColor();
        float f2 = var0.getAlpha;
        switch (piecelayout$separator) {
            case BAR:
                rr(drawcontext, f - 5.0F, f1 - 1.0F, 10.0F, 2.0F, 1.0F, i, f2);
                break;
            case DASH:
                rr(drawcontext, f - 2.5F, f1 - 1.0F, 5.0F, 2.0F, 1.0F, i, f2);
                break;
            case CROSS:
                priv_sr(drawcontext, f, f1, 45.0F, 2.0F, 10.0F, i, f2);
                priv_sr(drawcontext, f, f1, -45.0F, 2.0F, 10.0F, i, f2);
                break;
            case DOT:
                rr(drawcontext, f - 2.0F, f1 - 2.0F, 4.0F, 4.0F, 2.0F, i, f2);
        }
    }

    public static boolean isLiquidGlass() {
        HudSettingsModule hudsettingsmodule = HudModules.hud();
        return GlassUi.isTintGlass() || hudsettingsmodule != null && hudsettingsmodule.style() == HudSettingsModule.Style.LIQUID_GLASS;
    }

    public static boolean isMirageGlass() {
        return GlassUi.isMirageGlass();
    }

    public static float txt(DrawContext var0, HudContext var1, String var2, float var3, float var4, float var5, int var6, boolean var7, int var8) {
        if (var2 != null && !var2.isEmpty()) {
            float f = measureText(var1, var2, var5, var7);
            var5 *= 0.82215F;
            float f1 = var8 == 1 ? var3 - f : (var8 == 2 ? var3 - f / 2.0F : var3);
            if (var1 == null) {
                var1 = HudLayout.context();
            }

            if (var1 != null) {
                MsdfFont msdffont = var7 ? (var1.bold != null ? var1.bold : var1.semibold) : (var1.medium != null ? var1.medium : var1.regular);
                if (msdffont != null) {
                    if (var8 == 2) {
                        f1 = var3 - msdffont.visibleCenterX(var2, var5);
                    }

                    int i = priv_dr(var6, var1.getAlpha);
                    float f4 = msdffont.centeredBaseline(var4, var5);
                    if (Paint.gradient(var6)) {
                        msdffont.drawGradientAtBaseline(var0, var2, f1, f4, var5, i, HudColors.fade(Paint.gradientEnd(), var1.getAlpha));
                    } else {
                        msdffont.drawAtBaseline(var0, var2, f1, f4, var5, i);
                    }

                    return f;
                }
            }

            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            if (minecraftclient.textRenderer != null) {
                var0.getMatrices().pushMatrix();
                float f2 = var5 / 9.0F;
                float f3 = var4 - 9.0F * f2 / 2.0F;
                var0.getMatrices().translate(f1, f3);
                var0.getMatrices().scale(f2, f2);
                var0.drawText(minecraftclient.textRenderer, var2, 0, 0, var6, false);
                var0.getMatrices().popMatrix();
            }

            return f;
        } else {
            return 0.0F;
        }
    }

    public static void forget(String var0) {
        String s = var0 + ":";
        MAP_2.keySet().removeIf(var1x -> var1x.startsWith(s));
        MAP_3.remove(var0);
    }

    public static float glassRadius(float var0, float var1) {
        return 8.0F * Math.clamp(Math.min(var0, var1) / 22.0F, 0.0F, 1.0F);
    }

    public static void requestLiquidGlass(
        float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9
    ) {
        GaussianBlur.request(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9);
    }

    private static void priv_or(DrawContext var0, HudContext var1, PieceStyle.Inner_an var2, float var3, float var4) {
        var2.priv_vp();
        if (!var2.map3.isEmpty()) {
            Matrix3x2fStack matrix3x2fstack = var0.getMatrices();
            Iterator iterator = var2.map3.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry)iterator.next();
                float f = Math.clamp(var1.animate("pc:out" + (String)entry.getKey(), 1.0F, 0.0F, 0.28, 1.0), 0.0F, 1.0F);
                if (f <= 0.01F) {
                    iterator.remove();
                } else {
                    PieceStyle.Data_s piecestyle$data_s = (PieceStyle.Data_s)entry.getValue();
                    float f1 = var4 * f * f;
                    matrix3x2fstack.pushMatrix();

                    try {
                        matrix3x2fstack.translate(priv_ur(var1) * 8.0F * (1.0F - f), 0.0F);
                        if (piecestyle$data_s.block() > 0.01F) {
                            priv_fr(var0, var1, var3, piecestyle$data_s.y(), piecestyle$data_s.w(), 20.0F, f1 * piecestyle$data_s.block());
                        }

                        var1.getAlpha = f1;

                        for (PieceStyle.Pane piecestyle$pane : piecestyle$data_s.panes()) {
                            drawHudGlass(var1, piecestyle$pane.x(), piecestyle$data_s.y(), piecestyle$pane.w(), 20.0F, piecestyle$pane.corners());
                        }

                        for (PieceStyle.Cell piecestyle$cell : piecestyle$data_s.cells()) {
                            el(var0, var1, piecestyle$cell);
                        }
                    } finally {
                        var1.getAlpha = var4;
                        matrix3x2fstack.popMatrix();
                    }
                }
            }
        }
    }

    public static void ico(DrawContext var0, HudContext var1, PieceStyle.Icon var2, float var3, float var4, float var5) {
        if (var2 != null) {
            if (var1 == null) {
                var1 = HudLayout.context();
            }

            int i = var2.color != 0 ? var2.color : A();
            float f = var4 - var5 / 2.0F;
            float f1 = var1 != null ? var1.getAlpha : 1.0F;
            if (var2.bg != 0) {
                rr(var0, var3, f, var5, var5, var2.boxR > 0.0F ? var2.boxR : 5.0F, var2.bg, f1);
            }

            if (var2.skinTexture != null && var1 != null) {
                var1.face(var2.skinTexture, var3, f, var5, var2.boxR > 0.0F ? var2.boxR : 4.0F);
            } else if (var2.itemStack != null && var1 != null) {
                var1.item(var2.itemStack, var3 + var2.xOff, f + var2.yOff, var5);
            } else if (var2.effect != null && var1 != null) {
                var1.getAction(var2.effect, var3, f, var5);
            } else if ("ring".equals(var2.name)) {
                ring(var0, var1, var3 + var5 / 2.0F, var4, (float)Math.round(var5 * 0.4F), var5 * 0.14F, var2.progress, i);
            } else if ("face".equals(var2.name)) {
                spr(var0, "face", var3, f, var5 / 8.0F, var2.skin != 0 ? var2.skin : -7710150, var2.hair != 0 ? var2.hair : -14017776);
            } else if (MAP.containsKey(var2.name)) {
                spr(var0, var2.name, var3, f, var5, 1.0F, i, var2.color2);
            } else if (var2.codepoint != 0 && var1 != null) {
                float f2 = var2.is > 0.0F ? var2.is : var5;
                var1.icon(var2.codepoint, var3 + var5 / 2.0F + var2.xOff, var4 + var2.yOff, f2, i);
            }
        }
    }

    public static float styledText(DrawContext var0, Text var1, float var2, float var3, float var4, int var5) {
        return priv_qr(var0, var1, var2, var3, var4, var5, false);
    }

    public static void swapIcon(DrawContext var0, HudContext var1, String var2, PieceStyle.Icon var3, float var4, float var5, float var6) {
        if (var2 != null && var1 != null && var1.element() != null) {
            String s = "icon:" + var2;
            PieceStyle.Inner_t piecestyle$inner_t = MAP_2.computeIfAbsent(var1.element().id() + ":" + var2, var0x -> new PieceStyle.Inner_t());
            Object object = priv_rr(var3);
            if (piecestyle$inner_t.field != null && !piecestyle$inner_t.field.equals(object)) {
                piecestyle$inner_t.icon2 = piecestyle$inner_t.icon;
                var1.spring(s, 0.0, 0.34, 0.9).snap(0.0);
            }

            piecestyle$inner_t.field = object;
            piecestyle$inner_t.icon = var3;
            float f = var1.animate(s, 1.0F, 1.0F, 0.34, 0.9);
            float f1 = Math.clamp(f * 1.8F, 0.0F, 1.0F);
            if (piecestyle$inner_t.icon2 != null) {
                if (f1 >= 0.999F) {
                    piecestyle$inner_t.icon2 = null;
                } else {
                    priv_zr(var0, var1, piecestyle$inner_t.icon2, var4, var5, var6, 1.0F - 0.39999998F * f1, (1.0F - f1) * (1.0F - f1));
                }
            }

            float f2 = Math.clamp(f * 1.5F, 0.0F, 1.0F);
            priv_zr(var0, var1, var3, var4, var5, var6, 0.6F + 0.39999998F * Math.clamp(f, 0.0F, 1.0F), f2);
        } else {
            ico(var0, var1, var3, var4, var5, var6);
        }
    }

    private static Object priv_rr(PieceStyle.Icon var0) {
        if (var0.skinTexture != null) {
            return var0.skinTexture;
        } else if (var0.itemStack != null) {
            return var0.itemStack.getItem();
        } else if (var0.effect != null) {
            return var0.effect;
        } else {
            return var0.name != null ? var0.name : var0.codepoint;
        }
    }

    private static void priv_zr(DrawContext var0, HudContext var1, PieceStyle.Icon var2, float var3, float var4, float var5, float var6, float var7) {
        if (Math.abs(var6 - 1.0F) < 0.001F && var7 >= 0.999F) {
            ico(var0, var1, var2, var3, var4, var5);
        } else if (!(var7 <= 0.004F) && !(var6 <= 0.01F)) {
            float f = var1.getAlpha;
            float f1 = var3 + var5 / 2.0F;
            Matrix3x2fStack matrix3x2fstack = var0.getMatrices();
            matrix3x2fstack.pushMatrix();

            try {
                var1.getAlpha = f * var7;
                matrix3x2fstack.translate(f1, var4);
                matrix3x2fstack.scale(var6, var6);
                matrix3x2fstack.translate(-f1, -var4);
                ico(var0, var1, var2, var3, var4, var5);
            } finally {
                var1.getAlpha = f;
                matrix3x2fstack.popMatrix();
            }
        }
    }

    private static int priv_dr(int var0, float var1) {
        return HudColors.fade(isLiquidGlass() && var0 == -7631975 ? offColor() : var0, var1);
    }

    private static float priv_qr(DrawContext var0, Text var1, float var2, float var3, float var4, int var5, boolean var6) {
        MsdfFont msdffont = Fonts.get(FontWeight.MEDIUM);
        if (msdffont == null) {
            return 0.0F;
        } else {
            float f = var4 * 0.945F;
            float f1 = msdffont.centeredBaseline(var3, f);
            return Unnamed_Se.draw(
                var0,
                msdffont,
                var1,
                var2,
                f1,
                f,
                var5,
                1.0F,
                IntUnaryOperator.identity(),
                var6,
                (var4x, var5x, var6x) -> msdffont.drawAtBaseline(var0, var4x, var5x, f1, f, var6x)
            );
        }
    }

    private static float priv_er(HudContext var0, String var1, boolean var2) {
        float f = var2 ? 1.0F : 0.0F;
        return var0 == null ? f : Math.clamp(var0.animate(var1, f, 0.34, 0.9), 0.0F, 1.0F);
    }

    private static void priv_sr(DrawContext var0, float var1, float var2, float var3, float var4, float var5, int var6, float var7) {
        var0.getMatrices().pushMatrix();
        var0.getMatrices().translate(var1, var2);
        var0.getMatrices().rotate((float)Math.toRadians((double)var3));
        rr(var0, -var4 / 2.0F, -var5 / 2.0F, var4, var5, Math.min(var4, var5) / 2.0F, var6, var7);
        var0.getMatrices().popMatrix();
    }

    private static float priv_xr(HudContext var0, String var1, float var2) {
        return var0 == null ? var2 : var0.animate(var1, var2, 0.34, 0.9);
    }

    private static float priv_ir(float var0) {
        return 1.0F - Math.clamp(var0 / 4.0F, 0.0F, 1.0F);
    }

    private static void priv_fr(DrawContext var0, HudContext var1, float var2, float var3, float var4, float var5, float var6) {
        float f = var1.getAlpha;
        var1.getAlpha = var6;
        drawHudGlass(var1, var2, var3, var4, var5, 8.0F);
        var1.getAlpha = f;
        rr(var0, var2, var3, var4, var5, 8.0F, tileFill(), var6);
    }

    private static float priv_ur(HudContext var0) {
        return var0.alignRight() ? 1.0F : (var0.alignCenter() ? 0.0F : -1.0F);
    }

    private static int[] priv_gr(PieceLayout var0, int var1) {
        if (var0 != null) {
            return var0.columns(var1);
        } else {
            int[] aint = new int[var1];
            int i = 0;

            while (i < var1) {
                aint[i] = i++;
            }

            return aint;
        }
    }

    private static Corners priv_vr(float var0, float var1, float var2, float var3, float var4) {
        return new Corners(
            CornerShape.round(var0 * (1.0F - var1) * (1.0F - var3)),
            CornerShape.round(var0 * (1.0F - var2) * (1.0F - var3)),
            CornerShape.round(var0 * (1.0F - var2) * (1.0F - var4)),
            CornerShape.round(var0 * (1.0F - var1) * (1.0F - var4))
        );
    }

    public static void addMesh(DrawContext var0, float[] var1, int[] var2, int var3, float var4, float var5, float var6, float var7) {
        if (var3 > 0) {
            Matrix3x2f matrix3x2f = new Matrix3x2f(var0.getMatrices());
            ScreenRect screenrect = ((DrawContextAccessor)var0).night$scissorStack().peekLast();
            ScreenRect screenrect1 = new ScreenRect((int)var4, (int)var5, (int)Math.max(1.0F, var6), (int)Math.max(1.0F, var7)).transform(matrix3x2f);
            ScreenRect screenrect2 = screenrect != null ? screenrect.intersection(screenrect1) : screenrect1;
            if (screenrect2 != null) {
                var0.state.addSimpleElement(new PieceStyle.Inner_bi(matrix3x2f, var1, var2, var3, screenrect, screenrect2));
            }
        }
    }

    private static int priv_pr(
        float[] var0,
        int[] var1,
        int var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        float var11,
        float var12,
        int var13,
        int var14,
        float var15,
        float var16
    ) {
        int i = var2 * 8;
        int j = var2 * 4;
        var0[i] = var3 + var5 * var11;
        var0[i + 1] = var4 + var6 * var11;
        var1[j] = priv_wr(var13, var15);
        var0[i + 2] = var3 + var5 * var12;
        var0[i + 3] = var4 + var6 * var12;
        var1[j + 1] = priv_wr(var14, var15);
        var0[i + 4] = var7 + var9 * var12;
        var0[i + 5] = var8 + var10 * var12;
        var1[j + 2] = priv_wr(var14, var16);
        var0[i + 6] = var7 + var9 * var11;
        var0[i + 7] = var8 + var10 * var11;
        var1[j + 3] = priv_wr(var13, var16);
        return var2 + 1;
    }

    private static int priv_wr(int var0, float var1) {
        return var1 >= 1.0F ? var0 : (int)((float)(var0 >>> 24) * var1) << 24 | var0 & 16777215;
    }

    private static float priv_lr(float var0, float var1, float var2) {
        float f = Math.min(var0, var1 - var0);
        if (f >= var2) {
            return 0.0F;
        } else {
            float f1 = var2 - f;
            return var2 - (float)Math.sqrt((double)Math.max(0.0F, var2 * var2 - f1 * f1));
        }
    }

    private static float priv_mr(float[] var0, int var1) {
        int i = var0.length;
        return (var0[Math.min(var1 + 1, i - 1)] - var0[Math.max(var1 - 1, 0)]) * 0.5F;
    }

    public static void ring(DrawContext var0, HudContext var1, float var2, float var3, float var4, float var5, float var6, int var7) {
        if (var1 != null) {
            var1.ring(var2, var3, var4, var5, var6, var7, HudColors.withAlpha(var7, 55));
        } else {
            float f = var4 * 2.0F;
            HudDraw.border(var0, var2 - var4, var3 - var4, f, f, Corners.round(var4), var5, 536870911, 1.0F);
            if (var6 > 0.01F) {
                HudDraw.border(var0, var2 - var4, var3 - var4, f, f, Corners.round(var4), var5, var7, 1.0F);
            }
        }
    }

    public static int shade(int var0, float var1) {
        int i = var0 >> 16 & 0xFF;
        int j = var0 >> 8 & 0xFF;
        int k = var0 & 0xFF;
        int l = var1 < 0.0F ? 0 : 255;
        float f = Math.abs(var1);
        int i1 = Math.round((float)(l - i) * f + (float)i);
        int j1 = Math.round((float)(l - j) * f + (float)j);
        int k1 = Math.round((float)(l - k) * f + (float)k);
        return 0xFF000000 | Math.clamp((long)i1, 0, 255) << 16 | Math.clamp((long)j1, 0, 255) << 8 | Math.clamp((long)k1, 0, 255);
    }

    public static void glint(DrawContext var0, HudContext var1, float var2, float var3, float var4, float var5, Corners var6, float var7) {
        if (var1 != null && !(var4 <= 0.0F) && !(var5 <= 0.0F) && HudModules.hud() != null && HudModules.hud().glint()) {
            Vector2f vector2f = var0.getMatrices().transformPosition(var2, var3, new Vector2f());
            Vector2f vector2f1 = var0.getMatrices().transformPosition(var2 + var4, var3 + var5, new Vector2f());
            float f = Math.min(vector2f.x, vector2f1.x);
            float f1 = Math.min(vector2f.y, vector2f1.y);
            float f2 = Math.abs(vector2f1.x - vector2f.x);
            float f3 = Math.abs(vector2f1.y - vector2f.y);
            float f4 = (float)(-var0.getScaledWindowHeight()) * 0.70710677F - 52.0F;
            float f5 = (float)(var0.getScaledWindowWidth() + var0.getScaledWindowHeight()) * 0.70710677F + 104.0F + 520.0F;
            float f6 = f4 + (float)((double)Util.getMeasuringTimeMs() * 320.0 / 1000.0 % (double)f5);
            float f7 = (f + f2 / 2.0F - f1 - f3 / 2.0F) * 0.70710677F;
            float f8 = Math.max(1.0F, (f2 + f3) * 0.70710677F);
            if (!(Math.abs(f6 - f7) > f8 / 2.0F + 52.0F)) {
                int i = HudColors.lerp(-1, A(), 0.3F);
                Gradient gradient = priv_jr(HudColors.withAlpha(i, 46), f6, f7, f8, 52.0F);
                Gradient gradient1 = priv_jr(HudColors.withAlpha(-1, 110), f6, f7, f8, 14.0F);
                HudDraw.fill(var0, var2, var3, var4, var5, var6, gradient, var7);
                HudDraw.fill(var0, var2, var3, var4, var5, var6, gradient1, var7);
                HudDraw.border(var0, var2, var3, var4, var5, var6, 1.0F, gradient1, var7);
            }
        }
    }

    public static int editorFill() {
        return isGlass() ? 0 : tileFill();
    }

    public static int txtColor() {
        return -1250062;
    }

    public static int knobColor(float var0, int var1) {
        float f = (float)Math.min(var1 >> 16 & 0xFF, Math.min(var1 >> 8 & 0xFF, var1 & 0xFF)) / 255.0F;
        float f1 = Math.clamp((f - 0.7F) / 0.15F, 0.0F, 1.0F) * Math.clamp(var0, 0.0F, 1.0F);
        return HudColors.lerp(-1, -15395042, f1);
    }

    public static int knobColor(float var0) {
        return knobColor(var0, A());
    }

    public static void border(DrawContext var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7, float var8) {
        if (!(var3 <= 0.0F) && !(var4 <= 0.0F) && var7 != 0) {
            HudDraw.border(var0, var1, var2, var3, var4, Corners.round(var5), var6, var7, var8);
        }
    }

    public static void border(DrawContext var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7) {
        border(var0, var1, var2, var3, var4, var5, var6, var7, 1.0F);
    }

    public static boolean isGlass() {
        return GlassUi.isGlass();
    }

    public static int offColor() {
        return isLiquidGlass() ? -3551269 : -7631975;
    }

    public static void endGlintScope(DrawContext var0) {
        HudContext hudcontext = hudContext;
        hudContext = null;
        if (!LIST.isEmpty()) {
            var0.createNewRootLayer();
            Matrix3x2fStack matrix3x2fstack = var0.getMatrices();
            matrix3x2fstack.pushMatrix();

            for (PieceStyle.Data_ay piecestyle$data_ay : LIST) {
                matrix3x2fstack.set(piecestyle$data_ay.matrix());
                glint(
                    var0,
                    hudcontext,
                    piecestyle$data_ay.x(),
                    piecestyle$data_ay.y(),
                    piecestyle$data_ay.w(),
                    piecestyle$data_ay.h(),
                    piecestyle$data_ay.corners(),
                    piecestyle$data_ay.alpha()
                );
            }

            matrix3x2fstack.popMatrix();
            LIST.clear();
        }
    }

    public static void beginGlintScope(HudContext var0) {
        hudContext = var0;
        LIST.clear();
    }

    public static String clipRowName(String var0) {
        int i = 0;
        int j = 0;
        int k = 0;

        while (k < var0.length()) {
            int l = var0.codePointAt(k);
            k += Character.charCount(l);
            if (!Character.isWhitespace(l) && !Character.isSpaceChar(l)) {
                if (!Character.isDigit(l)) {
                    if (++i > 10) {
                        Matcher matcher = PATTERN.matcher(var0).region(k, var0.length());
                        return var0.substring(0, j) + "..." + (matcher.find() ? " " + matcher.group(1) : "");
                    }
                }

                j = k;
            }
        }

        return var0;
    }

    public static void drawHudGlass(HudContext var0, float var1, float var2, float var3, float var4, Corners var5) {
        if (var0 != null && isGlass()) {
            float f = var0.toScreenX(var1);
            float f1 = var0.toScreenY(var2);
            float f2 = var0.toScreenW(var3);
            float f3 = var0.toScreenH(var4);
            float f4 = var0.toScreenH(1.0F);
            float f5 = var5.topLeft().radius() * f4;
            float f6 = var5.topRight().radius() * f4;
            float f7 = var5.bottomRight().radius() * f4;
            float f8 = var5.bottomLeft().radius() * f4;
            if (isLiquidGlass()) {
                requestLiquidGlass(f, f1, f2, f3, f5, f6, f7, f8, var0.getAlpha, 0.0F);
            } else if (isSmokeGlass()) {
                GlassUi.requestSmokeGlass(f, f1, f2, f3, f5, f6, f7, f8, var0.getAlpha);
                smokeSheen(var0, var1, var2, var3, var4, var5);
            } else if (isMirageGlass()) {
                float f9 = Math.max(Math.max(f5, f6), Math.max(f7, f8));
                MirageGlassPipeline.requestPanel(f, f1, f2, f3, f9, var0.getAlpha);
            }
        }
    }

    public static void drawHudGlass(HudContext var0, float var1, float var2, float var3, float var4, float var5) {
        drawHudGlass(var0, var1, var2, var3, var4, var5, 0.0F);
    }

    public static void drawHudGlass(HudContext var0, float var1, float var2, float var3, float var4, float var5, float var6) {
        if (var0 != null && isGlass()) {
            float f = var0.toScreenX(var1);
            float f1 = var0.toScreenY(var2);
            float f2 = var0.toScreenW(var3);
            float f3 = var0.toScreenH(var4);
            float f4 = var5 * (f3 / Math.max(1.0F, var4));
            if (isLiquidGlass()) {
                float f5 = var0.toScreenH(glassRadius(var3, var4));
                requestLiquidGlass(f, f1, f2, f3, f5, f5, f5, f5, var0.getAlpha, var6);
            } else if (isSmokeGlass()) {
                GlassUi.requestSmokeGlass(f, f1, f2, f3, f4, var0.getAlpha, var6);
                smokeSheen(var0, var1, var2, var3, var4, Corners.round(Math.min(var5, Math.min(var3, var4) / 2.0F)));
            } else if (isMirageGlass()) {
                MirageGlassPipeline.requestPanel(f, f1, f2, f3, f4, var0.getAlpha);
            }
        }
    }

    public static void addGraphQuad(
        DrawContext var0,
        float var1,
        float var2,
        int var3,
        float var4,
        float var5,
        int var6,
        float var7,
        float var8,
        int var9,
        float var10,
        float var11,
        int var12
    ) {
        Matrix3x2f matrix3x2f = new Matrix3x2f(var0.getMatrices());
        ScreenRect screenrect = ((DrawContextAccessor)var0).night$scissorStack().peekLast();
        int i = (int)Math.floor((double)Math.min(Math.min(var1, var4), Math.min(var7, var10)));
        int j = (int)Math.ceil((double)Math.max(Math.max(var1, var4), Math.max(var7, var10)));
        int k = (int)Math.floor((double)Math.min(Math.min(var2, var5), Math.min(var8, var11)));
        int l = (int)Math.ceil((double)Math.max(Math.max(var2, var5), Math.max(var8, var11)));
        ScreenRect screenrect1 = new ScreenRect(i, k, Math.max(1, j - i), Math.max(1, l - k)).transform(matrix3x2f);
        ScreenRect screenrect2 = screenrect != null ? screenrect.intersection(screenrect1) : screenrect1;
        if (screenrect2 != null) {
            var0.state
                .addSimpleElement(
                    new PieceStyle.Data_bj(matrix3x2f, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, screenrect, screenrect2)
                );
        }
    }

    public static float styledTitle(DrawContext var0, Text var1, float var2, float var3, float var4, int var5) {
        return priv_qr(var0, var1, var2, var3, var4, var5, true);
    }

    public static Measure panel(DrawContext var0, HudContext var1, float var2, float var3, String var4, int var5, List<List<PieceStyle.Cell>> var6, float var7) {
        return panel(var0, var1, var2, var3, var4, var5, var6, null, var7, null);
    }

    public static Measure panel(
        DrawContext var0, HudContext var1, float var2, float var3, String var4, int var5, List<List<PieceStyle.Cell>> var6, float var7, PieceLayout var8
    ) {
        return panel(var0, var1, var2, var3, var4, var5, var6, null, var7, var8);
    }

    public static Measure panel(
        DrawContext var0,
        HudContext var1,
        float var2,
        float var3,
        String var4,
        int var5,
        List<List<PieceStyle.Cell>> var6,
        List<String> var7,
        float var8,
        PieceLayout var9
    ) {
        float f = 16.0F;
        boolean flag = var9 != null && var9.merged();
        boolean flag1 = var9 != null && var9.rowMerged();
        boolean flag2 = flag || var9 != null && var9.headerMerged();
        boolean flag3 = var9 != null && var9.headerHidden();
        boolean flag4 = var9 != null && var9.headerBottom();
        boolean flag5 = var9 != null && var9.iconRight();
        boolean flag6 = flag && flag1;
        PieceLayout.Missing piecelayout$missing = var9 != null ? var9.separator() : PieceLayout.Missing.NONE;
        float f1 = piecelayout$missing == PieceLayout.Missing.NONE ? 0.0F : 6.0F;
        float f2 = f1 > 0.0F ? f1 + 6.0F : 2.0F;
        int i = var6.size();
        int j = 0;

        for (List list : var6) {
            j = Math.max(j, list.size() - 1);
        }

        if (var9 != null) {
            var9.gaps(j);
        }

        boolean[] aboolean = new boolean[j];
        float[] afloat3 = new float[j];

        for (int k = 0; k < j; k++) {
            aboolean[k] = var9 != null && var9.gapJoined(k);
            afloat3[k] = aboolean[k] ? f2 : 4.0F;
        }

        float[][] afloat4 = new float[i][];
        float[] afloat = new float[i];

        for (int l = 0; l < i; l++) {
            List list1 = var6.get(l);
            afloat4[l] = new float[list1.size()];

            for (int i1 = 0; i1 < list1.size(); i1++) {
                afloat4[l][i1] = el(null, var1, (PieceStyle.Cell)list1.get(i1)).getWidth();
                afloat[l] += afloat4[l][i1];
            }

            for (int j3 = 0; j3 < list1.size() - 1 && j3 < j; j3++) {
                afloat[l] += afloat3[j3];
            }
        }

        if (var9 != null && var7 != null) {
            var9.rows(var7);
        }

        RowLayout rowlayout = RowLayout.of(DATA_AG, var2, var3, afloat, measureText(var1, var4, f, true), var8, flag1, flag6, flag2, flag3, flag4, flag5, f1);
        if (!flag1) {
            for (int i3 = 0; i3 < i; i3++) {
                float f41 = rowlayout.totalW - afloat[i3];
                List list2 = var6.get(i3);

                for (int j1 = 0; j1 < list2.size() && f41 > 0.01F && !((PieceStyle.Cell)list2.get(j1)).fit; j1++) {
                    if (((PieceStyle.Cell)list2.get(j1)).text != null) {
                        afloat4[i3][j1] = afloat4[i3][j1] + f41;
                        ((PieceStyle.Cell)list2.get(j1)).w = afloat4[i3][j1];
                        afloat[i3] += f41;
                        break;
                    }
                }
            }
        }

        if (var0 == null) {
            return new Measure(rowlayout.totalW, rowlayout.totalH);
        } else {
            boolean flag10 = isLiquidGlass();
            int k3 = (flag ? 1 : 0) | (flag1 ? 2 : 0) | (flag2 ? 4 : 0);
            if (var9 != null && var9.lastMergeState != k3) {
                if (var9.lastMergeState != -1 && var1 != null && var1.element() != null) {
                    var1.element().kick(Integer.bitCount(k3) > Integer.bitCount(var9.lastMergeState) ? -9.0 : 9.0);
                }

                var9.lastMergeState = k3;
            }

            float[] afloat5 = new float[j];
            float[] afloat6 = new float[j];

            for (int k1 = 0; k1 < j; k1++) {
                afloat5[k1] = priv_xr(var1, "pc:join" + k1, afloat3[k1]);
                afloat6[k1] = priv_er(var1, "pc:gap" + k1, aboolean[k1]);
            }

            float f42 = priv_xr(var1, "pc:w", rowlayout.totalW);
            float f3 = var1 != null ? var1.getAlpha : 1.0F;
            float f4 = priv_xr(var1, "pc:headerY", rowlayout.headerY);
            float f5 = priv_xr(var1, "pc:rowsY", rowlayout.rowsY);
            float f6 = priv_er(var1, "pc:block", flag6);
            float f7 = priv_er(var1, "pc:headerBlock", flag2);
            float f8 = priv_er(var1, "pc:cells", flag1);
            float f9 = priv_xr(var1, "pc:h", rowlayout.totalH);
            float f10 = 20.0F + priv_xr(var1, "pc:rowGap", rowlayout.rowGap);
            float f11 = i > 0 ? (float)(i - 1) * f10 + 20.0F : 0.0F;
            float f12 = priv_ir(f10 - 20.0F);
            float f13 = !flag3 && i != 0 ? priv_ir(flag4 ? f4 - (f5 + f11) : f5 - (f4 + 20.0F)) : 0.0F;
            if (!flag10) {
                if (f6 > 0.01F) {
                    priv_fr(var0, var1, var2, flag3 ? f5 : Math.min(f4, f5), f42, f9, f3 * f6);
                }

                if (!flag3 && f7 * (1.0F - f6) > 0.01F) {
                    priv_fr(var0, var1, var2, f4, f42, 20.0F, f3 * f7 * (1.0F - f6));
                }
            }

            if (f6 > 0.01F && !flag3 && i > 0 && (isSmokeGlass() || isLiquidGlass())) {
                float f14 = flag4 ? f5 + f11 : f4 + 20.0F;
                rr(var0, var2 + 6.0F, f14, f42 - 12.0F, 0.5F, 0.0F, isLiquidGlass() ? 1157627903 : 419430399, f3 * f6);
            }

            if (!flag3) {
                float f43 = priv_xr(var1, "pc:iconX", rowlayout.iconX);
                float f15 = priv_xr(var1, "pc:titleX", rowlayout.titleX);
                float f16 = flag10 ? 0.0F : 1.0F - f7;
                float f17 = priv_xr(var1, "pc:titleW", rowlayout.titleW);
                if (flag10 && var1 != null) {
                    float f18 = priv_ir(flag5 ? f43 - (f15 + f17) : f15 - (f43 + 20.0F));
                    float f19 = flag4 ? f13 : 0.0F;
                    float f20 = flag4 ? 0.0F : f13;
                    float f21 = glassRadius(20.0F, 20.0F);
                    float f22 = flag5 ? f18 : 0.0F;
                    float f23 = flag5 ? 0.0F : f18;
                    drawHudGlass(var1, f43, f4, 20.0F, 20.0F, priv_vr(f21, f22, f23, f19, f20));
                    drawHudGlass(var1, f15, f4, f17, 20.0F, priv_vr(f21, f23, f22, f19, f20));
                }

                PieceStyle.Cell piecestyle$cell = new PieceStyle.Cell();
                piecestyle$cell.x = f43;
                piecestyle$cell.y = f4;
                piecestyle$cell.w = 20.0F;
                piecestyle$cell.h = 20.0F;
                piecestyle$cell.align = 2;
                piecestyle$cell.fill = -16777216;
                piecestyle$cell.fillAlpha = f16;
                piecestyle$cell.pad = 0.0F;
                piecestyle$cell.icon = PieceStyle.Icon.lucide(var5, 12.0F, A());
                piecestyle$cell.iw = 12.0F;
                piecestyle$cell.iconKey = "pc:hi";
                el(var0, var1, piecestyle$cell);
                PieceStyle.Cell piecestyle$cell1 = new PieceStyle.Cell();
                piecestyle$cell1.x = f15;
                piecestyle$cell1.y = f4;
                piecestyle$cell1.w = f17;
                piecestyle$cell1.h = 20.0F;
                piecestyle$cell1.text = var4;
                piecestyle$cell1.fontSize = f;
                piecestyle$cell1.bold = true;
                piecestyle$cell1.fill = -16777216;
                piecestyle$cell1.fillAlpha = f16;
                piecestyle$cell1.padL = priv_xr(var1, "pc:titleSide", flag2 ? (flag5 ? 5.0F : 3.0F) : 6.0F);
                piecestyle$cell1.padR = flag2 ? 6.0F : 6.0F;
                el(var0, var1, piecestyle$cell1);
                if (var9 != null) {
                    var9.piece(var1, "icon", f43, f4, 20.0F, 20.0F);
                    var9.piece(var1, "title", f15, f4, rowlayout.titleW, 20.0F);
                    if (var9.hasHeaderMerge()) {
                        float f47 = flag5 ? f15 + rowlayout.titleW : f43 + 20.0F;
                        float f48 = Math.max(rowlayout.headerGap, 8.0F);
                        var9.piece(var1, "sep:header", f47 + rowlayout.headerGap / 2.0F - f48 / 2.0F, f4, f48, 20.0F);
                    }
                }
            }

            if (var9 != null && var9.hasHeaderMerge() && flag1 && !flag3 && i > 0) {
                float f44 = flag4 ? f5 + f11 : f4 + 20.0F;
                float f45 = flag4 ? f4 - f44 : f5 - f44;
                float f46 = Math.max(f45, 8.0F);
                var9.piece(var1, "sep:block", var2 + f42 / 4.0F, f44 + f45 / 2.0F - f46 / 2.0F, f42 / 2.0F, f46);
            }

            String s = var9 != null && HudLayout.editing() ? var9.liftedRow : null;
            PieceStyle.Inner_an piecestyle$inner_an = var7 != null && var1 != null && var1.element() != null
                ? MAP_3.computeIfAbsent(var1.element().id(), var0x -> new PieceStyle.Inner_an())
                : null;
            ArrayList arraylist1 = new ArrayList();
            boolean flag11 = var1 != null && var1.element() != null && var1.element().presence.getFloat() < 0.98F;

            for (int l3 = 0; l3 < 2; l3++) {
                for (int i4 = 0; i4 < i; i4++) {
                    List list3 = var6.get(i4);
                    int j4 = list3.size();
                    String s1 = var7 != null && i4 < var7.size() ? var7.get(i4) : String.valueOf(i4);
                    float f49 = priv_er(var1, "pc:lift" + s1, ("row" + s1).equals(s));
                    if (l3 == 1 == f49 > 0.02F) {
                        float f24 = f5 + (float)i4 * f10;
                        float f25 = flag10 ? f5 + priv_xr(var1, "pc:rowIndex" + s1, (float)i4) * f10 : priv_xr(var1, "pc:rowY" + s1, f24);
                        float f26 = f25;
                        float f27 = flag11 ? -0.12F * (float)Math.min(i4, 6) : 0.0F;
                        float f28 = var1 == null ? 1.0F : var1.animate("pc:in" + s1, f27, 1.0F, 0.34, 0.9);
                        float f29 = Math.clamp(f28, 0.0F, 1.0F);
                        f29 *= 2.0F - f29;
                        if (var1 != null) {
                            var1.getAlpha = f3 * f29;
                        }

                        float f30 = var1 != null && var1.element() != null ? priv_ur(var1) * 8.0F * (1.0F - f29) * (1.0F - f12) : 0.0F;
                        boolean flag7 = Math.abs(f30) > 0.01F;
                        if (flag7) {
                            var0.getMatrices().pushMatrix();
                            var0.getMatrices().translate(f30, 0.0F);
                        }

                        boolean flag8 = flag10 && f49 > 0.02F;
                        if (flag8) {
                            float f31 = 1.0F + 0.05F * Math.clamp(f49, 0.0F, 1.0F);
                            var0.getMatrices().pushMatrix();
                            var0.getMatrices().translate(var2 + f42 / 2.0F, f25 + 10.0F);
                            var0.getMatrices().scale(f31, f31);
                            var0.getMatrices().translate(-(var2 + f42 / 2.0F), -(f25 + 10.0F));
                        }

                        float f50 = i4 > 0 ? f12 : (flag4 ? 0.0F : f13);
                        float f32 = i4 < i - 1 ? f12 : (flag4 ? f13 : 0.0F);
                        ArrayList arraylist = piecestyle$inner_an != null && flag10 ? new ArrayList() : null;
                        float f33 = flag10 ? 0.0F : Math.max(f8 * (1.0F - f6), f49 * f8);
                        if (f33 > 0.01F) {
                            priv_fr(var0, var1, var2, f25, f42, 20.0F, f3 * f29 * f33);
                        }

                        int[] aint = priv_gr(var9, j4);
                        float[] afloat1 = new float[j4];
                        float[] afloat2 = new float[j4];
                        float f34 = var2;

                        for (int l1 = 0; l1 < j4; l1++) {
                            int i2 = aint[l1];
                            boolean flag9 = ((PieceStyle.Cell)list3.get(i2)).pinRight && flag1 && j4 > 1 && l1 == j4 - 1;
                            afloat1[l1] = flag9 ? var2 + rowlayout.totalW - afloat4[i4][i2] : f34;
                            afloat2[l1] = priv_xr(var1, "pc:r" + s1 + "c" + i2, afloat1[l1]);
                            if (l1 < j4 - 1) {
                                int j2 = Math.min(l1, j - 1);
                                f34 += afloat4[i4][i2] + afloat3[j2];
                            } else {
                                f34 += afloat4[i4][i2];
                            }
                        }

                        float f51 = flag10 ? 1.0F : 1.0F - f8;
                        float f52 = f3 * f29 * f51;
                        if (!flag10 && f52 > 0.01F && j4 > 1) {
                            int k4 = 0;
                            float f53 = 0.0F;

                            for (int k2 = 0; k2 < j4; k2++) {
                                float f35 = k2 < j4 - 1 ? afloat6[Math.min(k2, j - 1)] : 0.0F;
                                if (f35 > 0.01F) {
                                    f53 = Math.max(f53, f35);
                                } else {
                                    if (k2 > k4) {
                                        int l2 = aint[k2];
                                        priv_fr(var0, var1, afloat2[k4], f26, afloat2[k2] + afloat4[i4][l2] - afloat2[k4], 20.0F, f52 * f53);
                                    }

                                    k4 = k2 + 1;
                                    f53 = 0.0F;
                                }
                            }
                        }

                        for (int l4 = 0; l4 < j4; l4++) {
                            int i5 = aint[l4];
                            PieceStyle.Cell piecestyle$cell2 = (PieceStyle.Cell)list3.get(i5);
                            float f54 = l4 > 0 ? afloat6[Math.min(l4 - 1, j - 1)] : 0.0F;
                            float f55 = l4 < j4 - 1 ? afloat6[Math.min(l4, j - 1)] : 0.0F;
                            if (flag10) {
                                f54 = l4 > 0 ? Math.max(f54, f8) : 0.0F;
                                f55 = l4 < j4 - 1 ? Math.max(f55, f8) : 0.0F;
                            }

                            piecestyle$cell2.x = afloat2[l4];
                            piecestyle$cell2.y = f26;
                            piecestyle$cell2.h = 20.0F;
                            if (piecestyle$cell2.iconKey == null) {
                                piecestyle$cell2.iconKey = "pc:ic" + s1 + ":" + i5;
                            }

                            if (flag10 && var1 != null && priv_hr(piecestyle$cell2.fill)) {
                                float f36 = l4 > 0
                                    ? Math.max(0.0F, afloat2[l4] - afloat2[l4 - 1] - afloat4[i4][aint[l4 - 1]] + 3.0F) * 0.5F * f54
                                    : Math.max(0.0F, afloat2[l4] - var2) * f8;
                                float f37 = l4 + 1 < j4
                                    ? Math.max(0.0F, afloat2[l4 + 1] - afloat2[l4] - afloat4[i4][i5] + 3.0F) * 0.5F * f55
                                    : Math.max(0.0F, var2 + f42 - afloat2[l4] - afloat4[i4][i5]) * f8;
                                Corners corners = priv_vr(glassRadius(afloat4[i4][i5], 20.0F), f54, f55, f50, f32);
                                float f38 = piecestyle$cell2.x - f36;
                                float f39 = afloat4[i4][i5] + f36 + f37;
                                float f40 = var1.getAlpha;
                                var1.getAlpha = f52;
                                drawHudGlass(var1, f38, piecestyle$cell2.y, f39, 20.0F, corners);
                                if (f52 > 0.004F) {
                                    queueGlint(var0, var1, f38, piecestyle$cell2.y, f39, 20.0F, corners);
                                }

                                var1.getAlpha = f40;
                                piecestyle$cell2.fillAlpha = 0.0F;
                                if (arraylist != null) {
                                    arraylist.add(new PieceStyle.Pane(f38, f39, corners));
                                }
                            } else {
                                piecestyle$cell2.fillAlpha = f51 * (1.0F - Math.max(f54, f55));
                            }

                            el(var0, var1, piecestyle$cell2);
                            if (piecestyle$inner_an != null) {
                                PieceStyle.Cell piecestyle$cell3 = piecestyle$cell2.copy();
                                piecestyle$cell3.w = afloat4[i4][i5];
                                piecestyle$cell3.iconKey = null;
                                arraylist1.add(piecestyle$cell3);
                            }

                            if (var9 != null) {
                                var9.piece(var1, "col" + i5, afloat1[l4], f24, afloat4[i4][i5], 20.0F);
                            }

                            if (l4 < j4 - 1) {
                                int j5 = Math.min(l4, j - 1);
                                int k5 = aint[l4 + 1];
                                boolean flag12 = ((PieceStyle.Cell)list3.get(k5)).pinRight && flag1 && l4 == j4 - 2;
                                float f56 = flag12 ? afloat1[l4 + 1] - afloat3[j5] / 2.0F : afloat1[l4] + afloat4[i4][i5] + afloat3[j5] / 2.0F;
                                float f57 = flag12 ? afloat2[l4 + 1] - afloat5[j5] / 2.0F : afloat2[l4] + afloat4[i4][i5] + afloat5[j5] / 2.0F;
                                if (afloat6[j5] > 0.01F && var1 != null) {
                                    float f58 = var1.getAlpha;
                                    var1.getAlpha = f58 * afloat6[j5];
                                    separator(var0, var1, piecelayout$missing, f57, f26 + 10.0F);
                                    var1.getAlpha = f58;
                                }

                                if (var9 != null && var9.hasMerge()) {
                                    var9.piece(var1, "sep:row" + j5, f56 - 4.0F, f24, 8.0F, 20.0F);
                                }
                            }
                        }

                        if (var9 != null && var7 != null && i4 < var7.size()) {
                            var9.piece(var1, "row" + s1, var2, f24, rowlayout.totalW, 20.0F);
                        }

                        if (flag8) {
                            var0.getMatrices().popMatrix();
                        }

                        if (flag7) {
                            var0.getMatrices().popMatrix();
                        }

                        if (piecestyle$inner_an != null) {
                            piecestyle$inner_an.priv_up(
                                s1,
                                new PieceStyle.Data_s(
                                    List.copyOf(arraylist1), (List<PieceStyle.Pane>)(Object)(arraylist == null ? List.of() : arraylist), f26, f42, f33
                                )
                            );
                            arraylist1.clear();
                        }

                        if (var1 != null) {
                            var1.getAlpha = f3;
                        }
                    }
                }
            }

            if (piecestyle$inner_an != null) {
                priv_or(var0, var1, piecestyle$inner_an, var2, f3);
            }

            return new Measure(rowlayout.totalW, rowlayout.totalH);
        }
    }

    public static float measureText(HudContext var0, String var1, float var2, boolean var3) {
        if (var1 != null && !var1.isEmpty()) {
            var2 *= 0.82215F;
            if (var0 == null) {
                var0 = HudLayout.context();
            }

            if (var0 != null) {
                MsdfFont msdffont = var3 ? (var0.bold != null ? var0.bold : var0.semibold) : (var0.medium != null ? var0.medium : var0.regular);
                if (msdffont != null) {
                    return msdffont.getWidth(var1, var2);
                }
            }

            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            return minecraftclient.textRenderer != null
                ? (float)minecraftclient.textRenderer.getWidth(var1) * (var2 / 9.0F)
                : (float)var1.length() * var2 * 0.55F;
        } else {
            return 0.0F;
        }
    }

    public static void editorPanel(DrawContext var0, HudContext var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        if (isGlass() && !(var4 <= 0.0F) && !(var5 <= 0.0F) && !(var7 <= 0.001F)) {
            Vector2f vector2f = var0.getMatrices().transformPosition(var2, var3, new Vector2f());
            Vector2f vector2f1 = var0.getMatrices().transformPosition(var2 + var4, var3 + var5, new Vector2f());
            float f = Math.min(vector2f.x, vector2f1.x);
            float f1 = Math.min(vector2f.y, vector2f1.y);
            float f2 = Math.abs(vector2f1.x - vector2f.x);
            float f3 = Math.abs(vector2f1.y - vector2f.y);
            float f4 = var6 * f3 / var5;
            Corners corners = Corners.round(Math.min(var6, Math.min(var4, var5) / 2.0F));
            float f5 = var1.getAlpha;
            var1.getAlpha = var7;
            if (isLiquidGlass()) {
                requestLiquidGlass(f, f1, f2, f3, f4, f4, f4, f4, var7, 0.0F);
                GaussianBlur.flush();
                GlassBlurRenderer.flush();
            } else if (isSmokeGlass()) {
                GlassUi.requestSmokeGlass(f, f1, f2, f3, f4, var7, 0.0F);
                GlassBlurRenderer.flush();
                smokeSheen(var1, var2, var3, var4, var5, corners);
            } else {
                MirageGlassPipeline.requestPanel(f, f1, f2, f3, f4, var7);
                MirageGlassPipeline.flush();
            }

            var1.getAlpha = f5;
        }
    }

    public static boolean isSmokeGlass() {
        return GlassUi.isSmokeGlass() && !isLiquidGlass();
    }

    public static void rr(DrawContext var0, float var1, float var2, float var3, float var4, float var5, int var6) {
        rr(var0, var1, var2, var3, var4, var5, var6, 1.0F);
    }

    public static void rr(DrawContext var0, float var1, float var2, float var3, float var4, float var5, int var6, float var7) {
        if (!(var3 <= 0.0F) && !(var4 <= 0.0F) && var6 != 0) {
            boolean flag = priv_hr(var6);
            boolean flag1 = isLiquidGlass() && flag;
            if (!flag1) {
                int i = Paint.gradient(var6) ? Paint.gradientEnd() : var6;
                HudDraw.fill(var0, var1, var2, var3, var4, Corners.round(var5), var6, i, i, var6, var7);
            }

            if (hudContext != null && flag) {
                queueGlint(var0, hudContext, var1, var2, var3, var4, Corners.round(flag1 ? glassRadius(var3, var4) : var5), var7);
            }
        }
    }

    public static void smokeSheen(HudContext var0, float var1, float var2, float var3, float var4, Corners var5) {
        Gradient gradient = Gradient.linear(90.0F, HudColors.withAlpha(-1, 13), HudColors.withAlpha(-1, 0), 503316480);
        HudDraw.fill(var0.penalizedPathLength, var1, var2, var3, var4, var5, gradient, var0.getAlpha);
    }

    public static void queueGlint(DrawContext var0, HudContext var1, float var2, float var3, float var4, float var5, Corners var6, float var7) {
        if (hudContext == null) {
            glint(var0, var1, var2, var3, var4, var5, var6, var7);
        } else {
            LIST.add(new PieceStyle.Data_ay(new Matrix3x2f(var0.getMatrices()), var2, var3, var4, var5, var6, var7));
        }
    }

    public static void queueGlint(DrawContext var0, HudContext var1, float var2, float var3, float var4, float var5, Corners var6) {
        queueGlint(var0, var1, var2, var3, var4, var5, var6, var1 == null ? 1.0F : var1.getAlpha);
    }

    public static String clip(String var0, int var1) {
        if (var0.length() <= var1) {
            return var0;
        } else {
            String s = var0.substring(0, var1);
            int i = s.lastIndexOf(32);
            return (i >= var1 / 2 ? s.substring(0, i) : s.trim()) + "...";
        }
    }

    private static Gradient priv_jr(int var0, float var1, float var2, float var3, float var4) {
        int i = var0 & 16777215;
        return Gradient.linear(-45.0F, i, var0, i)
            .withStops((var1 - var4 - var2) / var3 + 0.5F, (var1 - var2) / var3 + 0.5F, (var1 + var4 - var2) / var3 + 0.5F);
    }

    private static boolean priv_hr(int var0) {
        return var0 == -16777216 || var0 == -16711423 || var0 == tileFill() || var0 == chipFill();
    }

    public static int tileFill() {
        if (isLiquidGlass()) {
            return 67043070;
        } else if (isSmokeGlass()) {
            return 83820286;
        } else if (isMirageGlass()) {
            return 0;
        } else {
            return isGlass() ? 570951690 : -16777216;
        }
    }

    public static int chipFill() {
        if (isLiquidGlass()) {
            return 67043070;
        } else if (isSmokeGlass()) {
            return 83820286;
        } else {
            return isGlass() ? 672141330 : -16711423;
        }
    }

    public static int trackFill() {
        return 452984831;
    }

    public static int slotFill() {
        if (isLiquidGlass()) {
            return 0;
        } else if (isMirageGlass()) {
            return 452984831;
        } else {
            return isGlass() ? 705564176 : 234881023;
        }
    }

    private static Map<Character, Integer> priv_kr(String var0, int var1, int var2) {
        HashMap hashmap = new HashMap();
        if ("face".equals(var0)) {
            hashmap.put('h', var2);
            hashmap.put('s', var1);
            hashmap.put('w', -1);
            hashmap.put('e', -13425894);
            hashmap.put('m', shade(var1, -0.25F));
            return hashmap;
        } else {
            hashmap.put('x', var1);
            hashmap.put('d', shade(var1, -0.5F));
            hashmap.put('l', shade(var1, 0.45F));
            hashmap.put('g', var2 != 0 ? var2 : -11542390);
            hashmap.put('h', -7710154);
            hashmap.put('k', -11916774);
            hashmap.put('r', -4700369);
            hashmap.put('e', -2068390);
            hashmap.put('w', -1117962);
            hashmap.put('s', -3552044);
            hashmap.put('o', -13948109);
            hashmap.put('q', -3152914);
            return hashmap;
        }
    }

    public static void spr(DrawContext var0, String var1, float var2, float var3, float var4, int var5, int var6) {
        spr(var0, var1, var2, var3, 16.0F, var4, var5, var6);
    }

    public static void spr(DrawContext var0, String var1, float var2, float var3, float var4, float var5, int var6, int var7) {
        String[] astring = MAP.get(var1);
        if (astring != null && astring.length != 0) {
            Map map = priv_kr(var1, var6, var7);
            int i = Integer.MAX_VALUE;
            int j = -1;
            int k = Integer.MAX_VALUE;
            int l = -1;

            for (int i1 = 0; i1 < astring.length; i1++) {
                String s = astring[i1];

                for (int j1 = 0; j1 < s.length(); j1++) {
                    char c0 = s.charAt(j1);
                    if (map.containsKey(c0)) {
                        if (j1 < i) {
                            i = j1;
                        }

                        if (j1 > j) {
                            j = j1;
                        }

                        if (i1 < k) {
                            k = i1;
                        }

                        if (i1 > l) {
                            l = i1;
                        }
                    }
                }
            }

            if (j >= i && l >= k) {
                int k3 = Math.max(1, Math.round(var5));
                int l3 = (j - i + 1) * k3;
                int i4 = (l - k + 1) * k3;
                int j4 = Math.round(var2 + (var4 - (float)l3) / 2.0F);
                int k1 = Math.round(var3 + (var4 - (float)i4) / 2.0F);

                for (int l1 = k; l1 <= l; l1++) {
                    String s1 = astring[l1];
                    int i2 = k1 + (l1 - k) * k3;
                    int j2 = -1;
                    int k2 = 0;

                    for (int l2 = 0; l2 < s1.length(); l2++) {
                        char c1 = s1.charAt(l2);
                        Integer integer = (Integer)map.get(c1);
                        if (integer != null) {
                            if (j2 == -1) {
                                j2 = l2;
                                k2 = integer;
                            } else if (integer != k2) {
                                int i3 = j4 + (j2 - i) * k3;
                                int j3 = j4 + (l2 - i) * k3;
                                var0.fill(i3, i2, j3, i2 + k3, k2);
                                j2 = l2;
                                k2 = integer;
                            }
                        } else if (j2 != -1) {
                            int i5 = j4 + (j2 - i) * k3;
                            int j5 = j4 + (l2 - i) * k3;
                            var0.fill(i5, i2, j5, i2 + k3, k2);
                            j2 = -1;
                        }
                    }

                    if (j2 != -1) {
                        int k4 = j4 + (j2 - i) * k3;
                        int l4 = j4 + (s1.length() - i) * k3;
                        var0.fill(k4, i2, l4, i2 + k3, k2);
                    }
                }
            }
        }
    }

    static {
        MAP.put(
            "helmet",
            new String[]{
                "................",
                "................",
                "...dddddddddd...",
                "..dlllllxxxxxd..",
                "..dlxxxxxxxxxd..",
                "..dxxxxxxxxxxd..",
                "..dxxxxxxxxxxd..",
                "..dxxd....dxxd..",
                "..dxxd....dxxd..",
                "..dddd....dddd.."
            }
        );
        MAP.put(
            "chest",
            new String[]{
                "................",
                ".dddd......dddd.",
                ".dllxd....dxxxd.",
                ".dlxxddddddxxxd.",
                ".dxxxxlllxxxxxd.",
                "..dxxxxxxxxxxd..",
                "..dxxxxxxxxxxd..",
                "..dxxxxxxxxxxd..",
                "..dxxxxxxxxxxd..",
                "..dxxxxxxxxxxd..",
                "..dddddddddddd.."
            }
        );
        MAP.put(
            "legs",
            new String[]{
                "................",
                "..dddddddddddd..",
                "..dlxxxxxxxxxd..",
                "..dxxxxxxxxxxd..",
                "..dxxxxxxxxxxd..",
                "..dxxxd..dxxxd..",
                "..dxxxd..dxxxd..",
                "..dxxxd..dxxxd..",
                "..dxxxd..dxxxd..",
                "..ddddd..ddddd.."
            }
        );
        MAP.put(
            "boots",
            new String[]{
                "................",
                "................",
                "..dddd....dddd..",
                "..dlxd....dxxd..",
                "..dxxd....dxxd..",
                "..dxxd....dxxd..",
                ".ddxxd....dxxdd.",
                ".dxxxd....dxxxd.",
                ".dddddd..dddddd."
            }
        );
        MAP.put(
            "sword",
            new String[]{
                "............ddd.",
                "...........dlxd.",
                "..........dlxxd.",
                ".........dlxxd..",
                "........dlxxd...",
                ".......dlxxd....",
                "..d...dlxxd.....",
                "..dd.dlxxd......",
                "...ddlxxd.......",
                "....ddxd........",
                "...hhddd........",
                "..hhd...........",
                ".hhd............",
                "hh.............."
            }
        );
        MAP.put(
            "pickaxe",
            new String[]{
                "...dddddddd.....",
                "..dlxxxxxxxdd...",
                ".dlxxdddddxxxd..",
                ".dxd....hkdxxd..",
                "..d....hk..dxd..",
                ".......hk...dd..",
                "......hk........",
                ".....hk.........",
                "....hk..........",
                "...hk...........",
                "..hk............",
                "..k............."
            }
        );
        MAP.put(
            "shield",
            new String[]{
                "..ssssssssssss..",
                "..sxxxxxxxxxxs..",
                "..sxlxxxxxxxds..",
                "..sxxxxxxxxxds..",
                "..sxxxxxxxxxds..",
                "..sxxxxxxxxxds..",
                "...sxxxxxxxxs...",
                "....sxxxxxxs....",
                ".....sxxxxs.....",
                "......ssss......"
            }
        );
        MAP.put(
            "steak",
            new String[]{
                "....kkkkkkk.....",
                "..kkkrrrrrrkk...",
                ".kkrreerrrrrrk..",
                ".krrrerrrrrrrrk.",
                ".krrrrrrrwwrrk.",
                ".kkrrrrrrwwrrk..",
                "..kkrrrrrrrrk...",
                "...kkkrrrrkkk...",
                ".....kkkkkk....."
            }
        );
        MAP.put(
            "potion",
            new String[]{
                "......oooo......",
                "......oqqo......",
                "......oqqo......",
                ".....oqqqqo.....",
                "....oqxxxxqo....",
                "...oqxxlxxxxo...",
                "...oxxxxxxxxo...",
                "...oxxxxxxxdo...",
                "....oxxxxxxdo...",
                ".....odddddo....",
                "......oooo......"
            }
        );
        MAP.put(
            "obsidian",
            new String[]{
                "..dddddddddddd..",
                "..dxxxxlxxxxxd..",
                "..dxlxxxxxxlxd..",
                "..dxxxxxxxxxxd..",
                "..dxxxlxxxxxxd..",
                "..dxxxxxxxlxxd..",
                "..dxlxxxxxxxxd..",
                "..dxxxxxlxxxxd..",
                "..dxxlxxxxxxxd..",
                "..dxxxxxxxxxxd..",
                "..dddddddddddd.."
            }
        );
        MAP.put(
            "totem",
            new String[]{
                "................",
                "....dddddddd....",
                "...dxxxxxxxxd...",
                "...dxgxxxxgxd...",
                "...dxxxxxxxxd...",
                "....dxxddxxd....",
                ".....dxxxxd.....",
                "...ddxxxxxxdd...",
                "..dxxxxxxxxxxd..",
                "...ddxxxxxxdd...",
                ".....dxxxxd.....",
                ".....dxddxd.....",
                ".....dddddd....."
            }
        );
        MAP.put(
            "apple",
            new String[]{
                "........hg......",
                ".....dddhddd....",
                "...dlxxxxxxxxd..",
                "..dlxxxxxxxxxxd.",
                "..dlxxxxxxxxxxd.",
                "..dxxxxxxxxxxxd.",
                "..dxxxxxxxxxxxd.",
                "...dxxxxxxxxxd..",
                "....dxxxxxxxd...",
                ".....dddddddd..."
            }
        );
        MAP.put(
            "pearl",
            new String[]{
                "................",
                "....dddddddd....",
                "...dxxxxxxxxd...",
                "..dxxlllxxxxxd..",
                "..dxllxxxxxxxd..",
                "..dxlxxxxddxxd..",
                "..dxxxxxxxxxxd..",
                "..dxxxxxxxxxxd..",
                "...dxxxxxxxxd...",
                "....dddddddd...."
            }
        );
        MAP.put(
            "bolt12",
            new String[]{
                ".......ddd..",
                "......dlxxd.",
                ".....dlxxd..",
                "....dlxxd...",
                "...dxxxxxxd.",
                "..dxxxxxxd..",
                ".....dxxd...",
                "....dxxd....",
                "...dxxd.....",
                "...dxd......",
                "...dd......."
            }
        );
        MAP.put(
            "blade12",
            new String[]{
                ".........ddd",
                "........dlxd",
                ".......dlxd.",
                "......dlxd..",
                ".....dlxd...",
                "..d.dxxd....",
                "..ddxxd.....",
                "...dxd......",
                "..hdd.......",
                ".hhd........",
                "hhd.........",
                "hd.........."
            }
        );
        MAP.put(
            "heart12",
            new String[]{
                "..ddd..ddd..",
                ".dxxxdddxxxd",
                "dxllxxxxxxxd",
                "dxlxxxxxxxxd",
                "dxxxxxxxxxxd",
                ".dxxxxxxxxd.",
                "..dxxxxxxd..",
                "...dxxxxd...",
                "....dxxd....",
                ".....dd....."
            }
        );
        MAP.put(
            "flame12",
            new String[]{
                "......dd....",
                ".....dxxd.d.",
                "....dxxxddxd",
                "...dxxxxxxxd",
                "...dxxllxxxd",
                "..dxxxlllxxd",
                "..dxxlllllxd",
                "..dxxlllllxd",
                "..dxxxlllxxd",
                "...dxxxxxxd.",
                "....dddddd.."
            }
        );
        MAP.put(
            "shield12",
            new String[]{
                ".dddddddddd.",
                ".dllxxxxxxxd",
                ".dlxxxxxxxxd",
                ".dxxxxxxxxxd",
                ".dxxxxxxxxxd",
                ".dxxxxxxxxxd",
                "..dxxxxxxxd.",
                "..dxxxxxxxd.",
                "...dxxxxxd..",
                "....dxxxd...",
                ".....ddd...."
            }
        );
        MAP.put(
            "up12",
            new String[]{
                ".....dd.....",
                "....dxxd....",
                "...dxxxxd...",
                "..dxxlxxxd..",
                ".dxxxlxxxxd.",
                "dddxxlxxxddd",
                "...dxlxxd...",
                "...dxlxxd...",
                "...dxxxxd...",
                "...dxxxxd...",
                "...dxxxxd...",
                "....dddd...."
            }
        );
        MAP.put(
            "pick12",
            new String[]{
                "..dddddddd..",
                ".dxxxxxxxxd.",
                "dxxlxxxxxxxd",
                "dxd.dhhd.dxd",
                "dd..dhhd..dd",
                "....dhhd....",
                "....dhhd....",
                "....dhhd....",
                "....dhhd....",
                "....dhhd....",
                "....dkkd....",
                "....dddd...."
            }
        );
        MAP.put(
            "eye12",
            new String[]{
                "...dddddd...", ".ddxxxxxxdd.", "dxwwwwwwwwxd", "dxwwxxxxwwxd", "dxwwxddxwwxd", "dxwwxxxxwwxd", "dxwwwwwwwwxd", ".ddxxxxxxdd.", "...dddddd..."
            }
        );
        MAP.put(
            "ghost12",
            new String[]{
                "...dddddd...",
                "..dxxxxxxd..",
                ".dxxxxxxxxd.",
                ".dxxdxxdxxd.",
                ".dxxdxxdxxd.",
                ".dxxxxxxxxd.",
                ".dxxxxxxxxd.",
                ".dxxxxxxxxd.",
                ".dxxxxxxxxd.",
                ".dxdxxxxdxd.",
                ".dd.dxxd.dd."
            }
        );
        MAP.put(
            "bubble12",
            new String[]{
                "...dddddd...",
                "..dxxxxxxd..",
                ".dxllxxxxxxd",
                "dxlxxxxxxxxd",
                "dxlxxxxxxxxd",
                "dxxxxxxxxxxd",
                "dxxxxxxxxxxd",
                "dxxxxxxxxxxd",
                ".dxxxxxxxxd.",
                "..dxxxxxxd..",
                "...dddddd..."
            }
        );
        MAP.put(
            "down12",
            new String[]{
                "....dddd....",
                "...dxxxxd...",
                "...dxxxxd...",
                "...dxxlxd...",
                "...dxxlxd...",
                "...dxxxxd...",
                "dddxxxxxxddd",
                ".dxxxxxxxxd.",
                "..dxxxxxxd..",
                "...dxxxxd...",
                "....dxxd....",
                ".....dd....."
            }
        );
        MAP.put("face", new String[]{"hhhhhhhh", "hhhhhhhh", "hssssssh", "swessews", "ssssssss", "sssmmsss", "ssssssss", "ssssssss"});
    }

    @Environment(EnvType.CLIENT)
    public static final class Cell {
        public float x;
        public float y;
        public float w = -1.0F;
        public float h = -1.0F;
        public float r = -1.0F;
        public int fill;
        public float fillAlpha = 1.0F;
        public String text;
        public String text2;
        public int color;
        public int color2;
        public float fontSize = -1.0F;
        public float secondarySize = -1.0F;
        public boolean bold;
        public boolean snapTextX;
        public PieceStyle.Icon icon;
        public float iw = -1.0F;
        public float spacing = -1.0F;
        public PieceStyle.Icon iconR;
        public float iwR = -1.0F;
        public float gapR = -1.0F;
        public float pad = -1.0F;
        public float padL = -1.0F;
        public float padR = -1.0F;
        public int align;
        public float minW;
        public boolean pinRight;
        public boolean fit;
        public float progress = -1.0F;
        public int progressColor;
        public String iconKey;

        public PieceStyle.Cell copy() {
            PieceStyle.Cell piecestyle$cell = new PieceStyle.Cell();
            piecestyle$cell.x = this.x;
            piecestyle$cell.y = this.y;
            piecestyle$cell.w = this.w;
            piecestyle$cell.h = this.h;
            piecestyle$cell.r = this.r;
            piecestyle$cell.fill = this.fill;
            piecestyle$cell.fillAlpha = this.fillAlpha;
            piecestyle$cell.text = this.text;
            piecestyle$cell.text2 = this.text2;
            piecestyle$cell.color = this.color;
            piecestyle$cell.color2 = this.color2;
            piecestyle$cell.fontSize = this.fontSize;
            piecestyle$cell.secondarySize = this.secondarySize;
            piecestyle$cell.bold = this.bold;
            piecestyle$cell.snapTextX = this.snapTextX;
            piecestyle$cell.icon = this.icon;
            piecestyle$cell.iw = this.iw;
            piecestyle$cell.spacing = this.spacing;
            piecestyle$cell.iconR = this.iconR;
            piecestyle$cell.iwR = this.iwR;
            piecestyle$cell.gapR = this.gapR;
            piecestyle$cell.pad = this.pad;
            piecestyle$cell.padL = this.padL;
            piecestyle$cell.padR = this.padR;
            piecestyle$cell.align = this.align;
            piecestyle$cell.minW = this.minW;
            piecestyle$cell.pinRight = this.pinRight;
            piecestyle$cell.fit = this.fit;
            piecestyle$cell.progress = this.progress;
            piecestyle$cell.progressColor = this.progressColor;
            piecestyle$cell.iconKey = this.iconKey;
            return piecestyle$cell;
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ay(Matrix3x2f matrix, float x, float y, float w, float h, Corners corners, float alpha) {
    }

    @Environment(EnvType.CLIENT)
    public static record Data_bj(
        Matrix3x2f pose,
        float ax,
        float ay,
        int ac,
        float bx,
        float by,
        int bc,
        float cx,
        float cy,
        int cc,
        float dx,
        float dy,
        int dc,
        ScreenRect scissorArea,
        ScreenRect bounds
    ) implements SimpleGuiElementRenderState {
        public void setupVertices(VertexConsumer var1) {
            var1.vertex(this.pose, this.ax, this.ay).color(this.ac);
            var1.vertex(this.pose, this.bx, this.by).color(this.bc);
            var1.vertex(this.pose, this.cx, this.cy).color(this.cc);
            var1.vertex(this.pose, this.dx, this.dy).color(this.dc);
        }

        public RenderPipeline pipeline() {
            return RenderPipelines.GUI;
        }

        public TextureSetup textureSetup() {
            return TextureSetup.empty();
        }

        public ScreenRect scissorArea() {
            return this.scissorArea;
        }

        public ScreenRect bounds() {
            return this.bounds;
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_s(List<PieceStyle.Cell> cells, List<PieceStyle.Pane> panes, float y, float w, float block) {
    }

    @Environment(EnvType.CLIENT)
    public static final class Icon {
        public String name;
        public int codepoint;
        public int color;
        public int color2;
        public int bg;
        public float boxR;
        public float is;
        public float px;
        public float progress;
        public float xOff;
        public float yOff;
        public int skin;
        public int hair;
        public Identifier skinTexture;
        public ItemStack itemStack;
        public RegistryEntry<StatusEffect> effect;

        public static PieceStyle.Icon face(int var0, int var1) {
            PieceStyle.Icon piecestyle$icon = new PieceStyle.Icon();
            piecestyle$icon.name = "face";
            piecestyle$icon.skin = var0;
            piecestyle$icon.hair = var1;
            return piecestyle$icon;
        }

        public static PieceStyle.Icon item(ItemStack var0) {
            PieceStyle.Icon piecestyle$icon = new PieceStyle.Icon();
            piecestyle$icon.itemStack = var0;
            return piecestyle$icon;
        }

        public static PieceStyle.Icon playerSkin(Identifier var0) {
            PieceStyle.Icon piecestyle$icon = new PieceStyle.Icon();
            piecestyle$icon.skinTexture = var0;
            return piecestyle$icon;
        }

        public static PieceStyle.Icon effect(RegistryEntry<StatusEffect> var0) {
            PieceStyle.Icon piecestyle$icon = new PieceStyle.Icon();
            piecestyle$icon.effect = var0;
            return piecestyle$icon;
        }

        public static PieceStyle.Icon ring(float var0, int var1) {
            PieceStyle.Icon piecestyle$icon = new PieceStyle.Icon();
            piecestyle$icon.name = "ring";
            piecestyle$icon.progress = var0;
            piecestyle$icon.color = var1;
            return piecestyle$icon;
        }

        public static PieceStyle.Icon lucide(int var0, float var1, int var2) {
            PieceStyle.Icon piecestyle$icon = new PieceStyle.Icon();
            piecestyle$icon.codepoint = var0;
            piecestyle$icon.is = var1;
            piecestyle$icon.color = var2;
            return piecestyle$icon;
        }

        public static PieceStyle.Icon sprite(String var0, int var1) {
            PieceStyle.Icon piecestyle$icon = new PieceStyle.Icon();
            piecestyle$icon.name = var0;
            piecestyle$icon.color = var1;
            return piecestyle$icon;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_an {
        private Map<String, PieceStyle.Data_s> map = new HashMap<>();
        private Map<String, PieceStyle.Data_s> map2 = new HashMap<>();
        private final Map<String, PieceStyle.Data_s> map3 = new LinkedHashMap<>();

        private void priv_up(String var1, PieceStyle.Data_s var2) {
            this.map2.put(var1, var2);
            this.map3.remove(var1);
        }

        private void priv_vp() {
            for (Entry entry : this.map.entrySet()) {
                if (!this.map2.containsKey(entry.getKey())) {
                    this.map3.put((String)entry.getKey(), (PieceStyle.Data_s)entry.getValue());
                }
            }

            Map mapx = this.map;
            this.map = this.map2;
            this.map2 = mapx;
            this.map2.clear();
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_bi implements SimpleGuiElementRenderState {
        private final Matrix3x2f matrix3x2f;
        private final float[] floatValues;
        private final int[] intValues;
        private final int intValue;
        private final ScreenRect comp4069;
        private final ScreenRect comp4274;

        public Inner_bi(Matrix3x2f var1, float[] var2, int[] var3, int var4, ScreenRect var5, ScreenRect var6) {
            this.matrix3x2f = var1;
            this.floatValues = var2;
            this.intValues = var3;
            this.intValue = var4;
            this.comp4069 = var5;
            this.comp4274 = var6;
        }

        public void setupVertices(VertexConsumer var1) {
            for (int i = 0; i < this.intValue; i++) {
                int j = i * 8;
                int k = i * 4;
                var1.vertex(this.matrix3x2f, this.floatValues[j], this.floatValues[j + 1]).color(this.intValues[k]);
                var1.vertex(this.matrix3x2f, this.floatValues[j + 2], this.floatValues[j + 3]).color(this.intValues[k + 1]);
                var1.vertex(this.matrix3x2f, this.floatValues[j + 4], this.floatValues[j + 5]).color(this.intValues[k + 2]);
                var1.vertex(this.matrix3x2f, this.floatValues[j + 6], this.floatValues[j + 7]).color(this.intValues[k + 3]);
            }
        }

        public RenderPipeline pipeline() {
            return RenderPipelines.GUI;
        }

        public TextureSetup textureSetup() {
            return TextureSetup.empty();
        }

        public ScreenRect bounds() {
            return this.comp4274;
        }

        public ScreenRect scissorArea() {
            return this.comp4069;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_t {
        private Object field;
        private PieceStyle.Icon icon;
        private PieceStyle.Icon icon2;
    }

    @Environment(EnvType.CLIENT)
    private static record Pane(float x, float w, Corners corners) {
    }
}
