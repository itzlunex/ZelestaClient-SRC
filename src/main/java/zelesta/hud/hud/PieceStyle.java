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
    private static HudContext hud;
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

    public static PieceStyle.Cell iconCell(PieceStyle.Icon iconR) {
        PieceStyle.Cell cell = new PieceStyle.Cell();
        cell.fill = chipFill();
        cell.w = 20.0F;
        cell.align = 2;
        cell.pad = 0.0F;
        cell.iconR2 = iconR;
        cell.iw = iconR.effect != null ? 16.0F : (iconR.empty != null ? 14.0F : 13.0F);
        if (iconR.skinTexture != null) {
            cell.iw = 12.0F;
            iconR.boxR = 3.0F;
        }

        cell.pinRight = true;
        return cell;
    }

    private PieceStyle() {
    }

    public static Measure el(DrawContext penalizedPathLength, HudContext hud, PieceStyle.Cell cell) {
        float h = cell.h > 0.0F ? cell.h : 20.0F;
        float pad = cell.pad >= 0.0F ? cell.pad : 6.0F;
        float f2 = cell.padL >= 0.0F ? cell.padL : pad;
        float f3 = cell.padR >= 0.0F ? cell.padR : pad;
        float size = cell.fontSize > 0.0F ? cell.fontSize : 15.0F;
        float size2 = cell.secondarySize > 0.0F ? cell.secondarySize : size;
        float f6 = cell.text != null ? measureText(hud, cell.text, size, cell.bold) : 0.0F;
        float f7 = cell.text2 != null ? measureText(hud, cell.text2, size2, cell.bold) : 0.0F;
        float iw = cell.iconR2 != null ? (cell.iw > 0.0F ? cell.iw : 12.0F) : 0.0F;
        float spacing = cell.iconR2 != null && cell.text != null ? (cell.spacing >= 0.0F ? cell.spacing : 6.0F) : 0.0F;
        float f10 = iw + spacing + f6 + f7;
        float iwR = cell.iconR != null ? (cell.iwR > 0.0F ? cell.iwR : 12.0F) : 0.0F;
        float width = cell.w > 0.0F ? cell.w : f2 + f10 + (iwR > 0.0F ? (cell.gapR > 0.0F ? cell.gapR : 10.0F) + iwR : 0.0F) + f3;
        if (cell.minW > 0.0F) {
            width = Math.max(width, cell.minW);
        }

        if (penalizedPathLength == null) {
            return new Measure(width, h);
        } else {
            float centerY = cell.y + h / 2.0F;
            float getAlpha = hud != null ? hud.getAlpha : 1.0F;
            float getAlpha2 = getAlpha * cell.fillAlpha;
            if (cell.fill != 0 && getAlpha2 > 0.004F) {
                float r = cell.r > 0.0F ? cell.r : 8.0F;
                boolean flag = isGlass() && (cell.fill == -16777216 || cell.fill == -16711423 || cell.fill == tileFill() || cell.fill == chipFill());
                int fill = cell.fill;
                if (flag) {
                    if (hud != null) {
                        hud.getAlpha = getAlpha2;
                        drawHudGlass(hud, cell.x, cell.y, width, h, r);
                        hud.getAlpha = getAlpha;
                    }

                    if (fill == -16777216) {
                        fill = tileFill();
                    } else if (fill == -16711423) {
                        fill = chipFill();
                    }
                }

                rr(penalizedPathLength, cell.x, cell.y, width, h, r, fill, getAlpha2);
            }

            if (cell.progress >= 0.0F) {
                float height = 4.0F;
                float x = cell.x + f2;
                float width2 = Math.max(2.0F, width - f2 - f3);
                float y = centerY - height / 2.0F;
                rr(penalizedPathLength, x, y, width2, height, height / 2.0F, trackFill(), getAlpha);
                float f18 = width2 * Math.clamp(cell.progress, 0.0F, 1.0F);
                if (f18 > 0.5F) {
                    rr(penalizedPathLength, x, y, Math.max(f18, height), height, height / 2.0F, cell.progressColor != 0 ? cell.progressColor : A(), getAlpha);
                }
            }

            float x = cell.align == 2 ? cell.x + width / 2.0F - f10 / 2.0F : (cell.align == 1 ? cell.x + width - f3 - f10 : cell.x + f2);
            if (cell.iconR2 != null) {
                swapIcon(penalizedPathLength, hud, cell.iconKey, cell.iconR2, x, centerY, iw);
                x += iw + spacing;
            }

            if (cell.text != null) {
                if (cell.snapTextX && hud != null) {
                    x = hud.snapTextX(x);
                }

                int color = cell.color != 0 ? cell.color : txtColor();
                int color2 = cell.color2 != 0 ? cell.color2 : offColor();
                MsdfFont msdfFont = hud == null ? null : (cell.bold ? hud.bold : hud.medium);
                if (cell.text2 != null && !cell.text2.isEmpty() && msdfFont != null) {
                    float size3 = size * 0.82215F;
                    float size4 = size2 * 0.82215F;
                    float f20 = msdfFont.centeredBaseline(centerY, Math.max(size3, size4));
                    msdfFont.drawAtBaseline(penalizedPathLength, cell.text, x, f20, size3, resolveTextColor(color, getAlpha));
                    msdfFont.drawAtBaseline(penalizedPathLength, cell.text2, x + f6, f20, size4, resolveTextColor(color2, getAlpha));
                } else if (cell.align == 2 && cell.iconR2 == null && cell.iconR == null && cell.text2 == null) {
                    txt(penalizedPathLength, hud, cell.text, cell.x + width / 2.0F, centerY, size, color, cell.bold, 2);
                } else {
                    txt(penalizedPathLength, hud, cell.text, x, centerY, size, color, cell.bold, 0);
                    if (cell.text2 != null) {
                        txt(penalizedPathLength, hud, cell.text2, x + f6, centerY, size2, color2, cell.bold, 0);
                    }
                }
            }

            if (cell.iconR != null) {
                swapIcon(penalizedPathLength, hud, cell.iconKey == null ? null : cell.iconKey + ">", cell.iconR, cell.x + width - f3 - iwR, centerY, iwR);
            }

            return new Measure(width, h);
        }
    }

    public static void separator(DrawContext context, HudContext hud, PieceLayout.Missing separator, float var3, float y) {
        int offColor = offColor();
        float alpha = hud.getAlpha;
        switch (separator) {
            case LINE:
                rr(context, var3 - 0.25F, y - 5.5F, 0.5F, 11.0F, 0.0F, 587202559, alpha);
                break;
            case DOT:
                rr(context, var3 - 1.25F, y - 1.25F, 2.5F, 2.5F, 1.25F, offColor, alpha);
                break;
            case BULLET:
                rr(context, var3 - 2.25F, y - 2.25F, 4.5F, 4.5F, 2.25F, offColor, alpha);
                break;
            case PIPE:
                rr(context, var3 - 0.75F, y - 5.5F, 1.5F, 11.0F, 0.75F, offColor, alpha);
                break;
            case SLASH:
                drawRotatedRect(context, var3, y, 18.0F, 1.5F, 12.0F, offColor, alpha);
                break;
            case DASH:
                rr(context, var3 - 3.0F, y - 0.75F, 6.0F, 1.5F, 0.75F, offColor, alpha);
        }
    }

    public static int A() {
        return Paint.accent();
    }

    public static void graph(DrawContext penalizedPathLength, float var1, float y, float width, float var4, float y2, float height, float[] var7, float tickProgress) {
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
                afloat1[j3] = tangentAt(var7, j3);
            }

            int from = A();
            int to = Paint.gradient(from) ? Paint.gradientEnd() : from;
            Matrix3x2f matrix3x2f = new Matrix3x2f(penalizedPathLength.getMatrices());
            ScreenRect comp4069 = ((DrawContextAccessor)penalizedPathLength).night$scissorStack().peekLast();
            int j = (int)Math.floor((double)var1);
            int k = (int)Math.ceil((double)(var1 + width));
            int y3 = (int)Math.floor((double)y);
            int i1 = (int)Math.ceil((double)(y + var4));
            ScreenRect screenRect = new ScreenRect(j, y3, Math.max(1, k - j), Math.max(1, i1 - y3)).transform(matrix3x2f);
            ScreenRect comp4274 = comp4069 != null ? comp4069.intersection(screenRect) : screenRect;
            if (comp4274 != null) {
                float[] afloat = FLOAT_VALUES[intValue];
                int[] aint = INT_VALUES[intValue];
                intValue = (intValue + 1) % 3;
                float f2 = (float)i3 - 2.0F;
                float tickProgress2 = MathHelper.clamp(tickProgress, 0.0F, 1.0F);
                float f4 = isLiquidGlass() ? glassRadius(width, height) : Math.min(8.0F, Math.min(width, height) / 2.0F);

                for (int j1 = 0; j1 <= 256; j1++) {
                    float f5 = (float)j1 / 256.0F;
                    float f6 = tickProgress2 + f5 * f2;
                    int k1 = Math.min((int)f6, i3 - 2);
                    float f7 = f6 - (float)k1;
                    float f8 = f7 * f7;
                    float f9 = f8 * f7;
                    float f10 = (2.0F * f9 - 3.0F * f8 + 1.0F) * var7[k1]
                        + (f9 - 2.0F * f8 + f7) * afloat1[k1]
                        + (-2.0F * f9 + 3.0F * f8) * var7[k1 + 1]
                        + (f9 - f8) * afloat1[k1 + 1];
                    float clamped = MathHelper.clamp(f10 / f17, 0.0F, 1.0F);
                    float f12 = cornerInset(f5 * width, width, f4);
                    FLOAT_VALUES_2[j1] = var1 + f5 * width;
                    FLOAT_VALUES_3[j1] = y + var4 - (clamped * (var4 - 10.0F) + 5.0F);
                    FLOAT_VALUES_4[j1] = Math.max(FLOAT_VALUES_3[j1], Math.min(y + var4, y2 + height - f12));
                }

                for (int l3 = 0; l3 <= 256; l3++) {
                    int j4 = Math.max(0, l3 - 1);
                    int l4 = Math.min(256, l3 + 1);
                    float f20 = FLOAT_VALUES_2[l4] - FLOAT_VALUES_2[j4];
                    float f23 = FLOAT_VALUES_3[l4] - FLOAT_VALUES_3[j4];
                    float length = Math.max((float)Math.sqrt((double)(f20 * f20 + f23 * f23)), 1.0E-4F);
                    FLOAT_VALUES_5[l3] = -f23 / length;
                    FLOAT_VALUES_6[l3] = f20 / length;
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
                    int l1 = to == from ? from : HudColors.lerp(from, to, ((float)k4 - 0.5F) / 256.0F);
                    int i2 = l1 & 16777215;
                    int j2 = i2 | 1207959552;
                    int k2 = i4 * 8;
                    int l2 = i4 * 4;
                    afloat[k2] = f18;
                    afloat[k2 + 1] = f21;
                    aint[l2] = multiplyAlpha(j2, f13);
                    afloat[k2 + 2] = f18;
                    afloat[k2 + 3] = f15;
                    aint[l2 + 1] = i2;
                    afloat[k2 + 4] = f24;
                    afloat[k2 + 5] = f16;
                    aint[l2 + 2] = i2;
                    afloat[k2 + 6] = f24;
                    afloat[k2 + 7] = f26;
                    aint[l2 + 3] = multiplyAlpha(j2, f14);
                    i4 = putVertex(afloat, aint, ++i4, f18, f21, f27, f28, f24, f26, f29, f30, -0.55F, 0.55F, l1, l1, f13, f14);
                    i4 = putVertex(afloat, aint, i4, f18, f21, f27, f28, f24, f26, f29, f30, 0.55F, 1.3F, l1, i2, f13, f14);
                    i4 = putVertex(afloat, aint, i4, f18, f21, f27, f28, f24, f26, f29, f30, -1.3F, -0.55F, i2, l1, f13, f14);
                }

                for (int b0 = 0; b0 < i4 * 8; b0 += 2) {
                    float clamped = MathHelper.clamp(afloat[b0 + 1], y2, y2 + height);
                    float f22 = cornerInset(clamped - y2, height, f4);
                    afloat[b0] = MathHelper.clamp(afloat[b0], var1 + f22, var1 + width - f22);
                    afloat[b0 + 1] = clamped;
                }

                penalizedPathLength.state.addSimpleElement(new PieceStyle.Inner_bi(matrix3x2f, afloat, aint, i4, comp4069, comp4274));
            }
        }
    }

    public static void missing(HudContext hud, PieceLayout pieceLayout, float x, float y, float var4, float var5) {
        PieceLayout.Separator separator = pieceLayout == null ? PieceLayout.Separator.BAR : pieceLayout.missing();
        DrawContext context = hud.penalizedPathLength;
        float f = x + var4 / 2.0F;
        float y2 = y + var5 / 2.0F;
        int offColor = offColor();
        float alpha = hud.getAlpha;
        switch (separator) {
            case BAR:
                rr(context, f - 5.0F, y2 - 1.0F, 10.0F, 2.0F, 1.0F, offColor, alpha);
                break;
            case DASH:
                rr(context, f - 2.5F, y2 - 1.0F, 5.0F, 2.0F, 1.0F, offColor, alpha);
                break;
            case CROSS:
                drawRotatedRect(context, f, y2, 45.0F, 2.0F, 10.0F, offColor, alpha);
                drawRotatedRect(context, f, y2, -45.0F, 2.0F, 10.0F, offColor, alpha);
                break;
            case DOT:
                rr(context, f - 2.0F, y2 - 2.0F, 4.0F, 4.0F, 2.0F, offColor, alpha);
        }
    }

    public static boolean isLiquidGlass() {
        HudSettingsModule hud = HudModules.hud();
        return GlassUi.isTintGlass() || hud != null && hud.style() == HudSettingsModule.Style.LIQUID_GLASS;
    }

    public static boolean isMirageGlass() {
        return GlassUi.isMirageGlass();
    }

    public static float txt(DrawContext context, HudContext hud, String text, float x, float centerY, float size, int color, boolean bold, int align) {
        if (text != null && !text.isEmpty()) {
            float f = measureText(hud, text, size, bold);
            size *= 0.82215F;
            float x2 = align == 1 ? x - f : (align == 2 ? x - f / 2.0F : x);
            if (hud == null) {
                hud = HudLayout.context();
            }

            if (hud != null) {
                MsdfFont msdfFont = bold ? (hud.bold != null ? hud.bold : hud.semibold) : (hud.medium != null ? hud.medium : hud.regular);
                if (msdfFont != null) {
                    if (align == 2) {
                        x2 = x - msdfFont.visibleCenterX(text, size);
                    }

                    int textColor = resolveTextColor(color, hud.getAlpha);
                    float f4 = msdfFont.centeredBaseline(centerY, size);
                    if (Paint.gradient(color)) {
                        msdfFont.drawGradientAtBaseline(context, text, x2, f4, size, textColor, HudColors.fade(Paint.gradientEnd(), hud.getAlpha));
                    } else {
                        msdfFont.drawAtBaseline(context, text, x2, f4, size, textColor);
                    }

                    return f;
                }
            }

            MinecraftClient client = MinecraftClient.getInstance();
            if (client.textRenderer != null) {
                context.getMatrices().pushMatrix();
                float f2 = size / 9.0F;
                float f3 = centerY - 9.0F * f2 / 2.0F;
                context.getMatrices().translate(x2, f3);
                context.getMatrices().scale(f2, f2);
                context.drawText(client.textRenderer, text, 0, 0, color, false);
                context.getMatrices().popMatrix();
            }

            return f;
        } else {
            return 0.0F;
        }
    }

    public static void forget(String text) {
        String s = text + ":";
        MAP_2.keySet().removeIf(text2 -> text2.startsWith(s));
        MAP_3.remove(text);
    }

    public static float glassRadius(float width, float height) {
        return 8.0F * Math.clamp(Math.min(width, height) / 22.0F, 0.0F, 1.0F);
    }

    public static void requestLiquidGlass(
        float x, float y, float width, float height, float radius, float radius2, float radius3, float radius4, float getAlpha, float smoothing
    ) {
        GaussianBlur.request(x, y, width, height, radius, radius2, radius3, radius4, getAlpha, smoothing);
    }

    private static void drawRemovedCells(DrawContext penalizedPathLength, HudContext hud, PieceStyle.Inner_an ifAbsent, float x, float getAlpha) {
        ifAbsent.beginFrame();
        if (!ifAbsent.map3.isEmpty()) {
            Matrix3x2fStack matrices = penalizedPathLength.getMatrices();
            Iterator iterator = ifAbsent.map3.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry)iterator.next();
                float clamped = Math.clamp(hud.animate("pc:out" + (String)entry.getKey(), 1.0F, 0.0F, 0.28, 1.0), 0.0F, 1.0F);
                if (clamped <= 0.01F) {
                    iterator.remove();
                } else {
                    PieceStyle.Data_s data = (PieceStyle.Data_s)entry.getValue();
                    float getAlpha2 = getAlpha * clamped * clamped;
                    matrices.pushMatrix();

                    try {
                        matrices.translate(alignmentDirection(hud) * 8.0F * (1.0F - clamped), 0.0F);
                        if (data.block() > 0.01F) {
                            drawGlassTile(penalizedPathLength, hud, x, data.y(), data.w(), 20.0F, getAlpha2 * data.block());
                        }

                        hud.getAlpha = getAlpha2;

                        for (PieceStyle.Pane pane : data.panes()) {
                            drawHudGlass(hud, pane.x(), data.y(), pane.w(), 20.0F, pane.corners());
                        }

                        for (PieceStyle.Cell cell : data.cells()) {
                            el(penalizedPathLength, hud, cell);
                        }
                    } finally {
                        hud.getAlpha = getAlpha;
                        matrices.popMatrix();
                    }
                }
            }
        }
    }

    public static void ico(DrawContext penalizedPathLength, HudContext context, PieceStyle.Icon iconR, float x, float centerY, float width) {
        if (iconR != null) {
            if (context == null) {
                context = HudLayout.context();
            }

            int color = iconR.color != 0 ? iconR.color : A();
            float y = centerY - width / 2.0F;
            float getAlpha = context != null ? context.getAlpha : 1.0F;
            if (iconR.bg != 0) {
                rr(penalizedPathLength, x, y, width, width, iconR.boxR > 0.0F ? iconR.boxR : 5.0F, iconR.bg, getAlpha);
            }

            if (iconR.skinTexture != null && context != null) {
                context.face(iconR.skinTexture, x, y, width, iconR.boxR > 0.0F ? iconR.boxR : 4.0F);
            } else if (iconR.empty != null && context != null) {
                context.item(iconR.empty, x + iconR.xOff, y + iconR.yOff, width);
            } else if (iconR.effect != null && context != null) {
                context.getAction(iconR.effect, x, y, width);
            } else if ("ring".equals(iconR.name)) {
                ring(penalizedPathLength, context, x + width / 2.0F, centerY, (float)Math.round(width * 0.4F), width * 0.14F, iconR.progress, color);
            } else if ("face".equals(iconR.name)) {
                spr(penalizedPathLength, "face", x, y, width / 8.0F, iconR.skin != 0 ? iconR.skin : -7710150, iconR.hair != 0 ? iconR.hair : -14017776);
            } else if (MAP.containsKey(iconR.name)) {
                spr(penalizedPathLength, iconR.name, x, y, width, 1.0F, color, iconR.color2);
            } else if (iconR.codepoint != 0 && context != null) {
                float size = iconR.is > 0.0F ? iconR.is : width;
                context.icon(iconR.codepoint, x + width / 2.0F + iconR.xOff, centerY + iconR.yOff, size, color);
            }
        }
    }

    public static float styledText(DrawContext context, Text name, float var2, float centerY, float var4, int getName) {
        return drawStyledText(context, name, var2, centerY, var4, getName, false);
    }

    public static void swapIcon(DrawContext penalizedPathLength, HudContext context, String iconKey, PieceStyle.Icon iconR, float x, float centerY, float width) {
        if (iconKey != null && context != null && context.element() != null) {
            String s = "icon:" + iconKey;
            PieceStyle.Inner_t ifAbsent = MAP_2.computeIfAbsent(context.element().id() + ":" + iconKey, text -> new PieceStyle.Inner_t());
            Object object = iconIdentity(iconR);
            if (ifAbsent.field != null && !ifAbsent.field.equals(object)) {
                ifAbsent.iconR4 = ifAbsent.iconR3;
                context.spring(s, 0.0, 0.34, 0.9).snap(0.0);
            }

            ifAbsent.field = object;
            ifAbsent.iconR3 = iconR;
            float f = context.animate(s, 1.0F, 1.0F, 0.34, 0.9);
            float clamped = Math.clamp(f * 1.8F, 0.0F, 1.0F);
            if (ifAbsent.iconR4 != null) {
                if (clamped >= 0.999F) {
                    ifAbsent.iconR4 = null;
                } else {
                    drawScaledIcon(penalizedPathLength, context, ifAbsent.iconR4, x, centerY, width, 1.0F - 0.39999998F * clamped, (1.0F - clamped) * (1.0F - clamped));
                }
            }

            float clamped2 = Math.clamp(f * 1.5F, 0.0F, 1.0F);
            drawScaledIcon(penalizedPathLength, context, iconR, x, centerY, width, 0.6F + 0.39999998F * Math.clamp(f, 0.0F, 1.0F), clamped2);
        } else {
            ico(penalizedPathLength, context, iconR, x, centerY, width);
        }
    }

    private static Object iconIdentity(PieceStyle.Icon iconR) {
        if (iconR.skinTexture != null) {
            return iconR.skinTexture;
        } else if (iconR.empty != null) {
            return iconR.empty.getItem();
        } else if (iconR.effect != null) {
            return iconR.effect;
        } else {
            return iconR.name != null ? iconR.name : iconR.codepoint;
        }
    }

    private static void drawScaledIcon(DrawContext penalizedPathLength, HudContext context, PieceStyle.Icon iconR, float x, float halfContentHeight, float width, float var6, float var7) {
        if (Math.abs(var6 - 1.0F) < 0.001F && var7 >= 0.999F) {
            ico(penalizedPathLength, context, iconR, x, halfContentHeight, width);
        } else if (!(var7 <= 0.004F) && !(var6 <= 0.01F)) {
            float getAlpha = context.getAlpha;
            float f1 = x + width / 2.0F;
            Matrix3x2fStack matrices = penalizedPathLength.getMatrices();
            matrices.pushMatrix();

            try {
                context.getAlpha = getAlpha * var7;
                matrices.translate(f1, halfContentHeight);
                matrices.scale(var6, var6);
                matrices.translate(-f1, -halfContentHeight);
                ico(penalizedPathLength, context, iconR, x, halfContentHeight, width);
            } finally {
                context.getAlpha = getAlpha;
                matrices.popMatrix();
            }
        }
    }

    private static int resolveTextColor(int color, float getAlpha) {
        return HudColors.fade(isLiquidGlass() && color == -7631975 ? offColor() : color, getAlpha);
    }

    private static float drawStyledText(DrawContext penalizedPathLength, Text name, float var2, float centerY, float var4, int getName, boolean var6) {
        MsdfFont semibold = Fonts.get(FontWeight.MEDIUM);
        if (semibold == null) {
            return 0.0F;
        } else {
            float size = var4 * 0.945F;
            float f1 = semibold.centeredBaseline(centerY, size);
            return Unnamed_Se.draw(
                penalizedPathLength,
                semibold,
                name,
                var2,
                f1,
                size,
                getName,
                1.0F,
                IntUnaryOperator.identity(),
                var6,
                (text, x, textColor) -> semibold.drawAtBaseline(penalizedPathLength, text, x, f1, size, textColor)
            );
        }
    }

    private static float animateFlag(HudContext hud, String text, boolean var2) {
        float target = var2 ? 1.0F : 0.0F;
        return hud == null ? target : Math.clamp(hud.animate(text, target, 0.34, 0.9), 0.0F, 1.0F);
    }

    private static void drawRotatedRect(DrawContext context, float var1, float y, float var3, float width, float height, int color, float alpha) {
        context.getMatrices().pushMatrix();
        context.getMatrices().translate(var1, y);
        context.getMatrices().rotate((float)Math.toRadians((double)var3));
        rr(context, -width / 2.0F, -height / 2.0F, width, height, Math.min(width, height) / 2.0F, color, alpha);
        context.getMatrices().popMatrix();
    }

    private static float animateValue(HudContext hud, String text, float var2) {
        return hud == null ? var2 : hud.animate(text, var2, 0.34, 0.9);
    }

    private static float edgeFade(float var0) {
        return 1.0F - Math.clamp(var0 / 4.0F, 0.0F, 1.0F);
    }

    private static void drawGlassTile(DrawContext penalizedPathLength, HudContext hud, float x, float y, float width, float height, float getAlpha) {
        float getAlpha2 = hud.getAlpha;
        hud.getAlpha = getAlpha;
        drawHudGlass(hud, x, y, width, height, 8.0F);
        hud.getAlpha = getAlpha2;
        rr(penalizedPathLength, x, y, width, height, 8.0F, tileFill(), getAlpha);
    }

    private static float alignmentDirection(HudContext hud) {
        return hud.alignRight() ? 1.0F : (hud.alignCenter() ? 0.0F : -1.0F);
    }

    private static int[] columnOrder(PieceLayout pieceLayout, int equipmentSlotCount) {
        if (pieceLayout != null) {
            return pieceLayout.columns(equipmentSlotCount);
        } else {
            int[] aint = new int[equipmentSlotCount];
            int i = 0;

            while (i < equipmentSlotCount) {
                aint[i] = i++;
            }

            return aint;
        }
    }

    private static Corners joinedCorners(float var0, float var1, float var2, float var3, float var4) {
        return new Corners(
            CornerShape.round(var0 * (1.0F - var1) * (1.0F - var3)),
            CornerShape.round(var0 * (1.0F - var2) * (1.0F - var3)),
            CornerShape.round(var0 * (1.0F - var2) * (1.0F - var4)),
            CornerShape.round(var0 * (1.0F - var1) * (1.0F - var4))
        );
    }

    public static void addMesh(DrawContext context, float[] var1, int[] var2, int var3, float var4, float var5, float var6, float var7) {
        if (var3 > 0) {
            Matrix3x2f matrix3x2f = new Matrix3x2f(context.getMatrices());
            ScreenRect comp4069 = ((DrawContextAccessor)context).night$scissorStack().peekLast();
            ScreenRect screenRect = new ScreenRect((int)var4, (int)var5, (int)Math.max(1.0F, var6), (int)Math.max(1.0F, var7)).transform(matrix3x2f);
            ScreenRect comp4274 = comp4069 != null ? comp4069.intersection(screenRect) : screenRect;
            if (comp4274 != null) {
                context.state.addSimpleElement(new PieceStyle.Inner_bi(matrix3x2f, var1, var2, var3, comp4069, comp4274));
            }
        }
    }

    private static int putVertex(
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
        var1[j] = multiplyAlpha(var13, var15);
        var0[i + 2] = var3 + var5 * var12;
        var0[i + 3] = var4 + var6 * var12;
        var1[j + 1] = multiplyAlpha(var14, var15);
        var0[i + 4] = var7 + var9 * var12;
        var0[i + 5] = var8 + var10 * var12;
        var1[j + 2] = multiplyAlpha(var14, var16);
        var0[i + 6] = var7 + var9 * var11;
        var0[i + 7] = var8 + var10 * var11;
        var1[j + 3] = multiplyAlpha(var13, var16);
        return var2 + 1;
    }

    private static int multiplyAlpha(int var0, float var1) {
        return var1 >= 1.0F ? var0 : (int)((float)(var0 >>> 24) * var1) << 24 | var0 & 16777215;
    }

    private static float cornerInset(float var0, float width, float var2) {
        float f = Math.min(var0, width - var0);
        if (f >= var2) {
            return 0.0F;
        } else {
            float f1 = var2 - f;
            return var2 - (float)Math.sqrt((double)Math.max(0.0F, var2 * var2 - f1 * f1));
        }
    }

    private static float tangentAt(float[] var0, int var1) {
        int i = var0.length;
        return (var0[Math.min(var1 + 1, i - 1)] - var0[Math.max(var1 - 1, 0)]) * 0.5F;
    }

    public static void ring(DrawContext penalizedPathLength, HudContext hud, float x, float centerY, float radius, float thickness, float progress, int color) {
        if (hud != null) {
            hud.ring(x, centerY, radius, thickness, progress, color, HudColors.withAlpha(color, 55));
        } else {
            float width = radius * 2.0F;
            HudDraw.border(penalizedPathLength, x - radius, centerY - radius, width, width, Corners.round(radius), thickness, 536870911, 1.0F);
            if (progress > 0.01F) {
                HudDraw.border(penalizedPathLength, x - radius, centerY - radius, width, width, Corners.round(radius), thickness, color, 1.0F);
            }
        }
    }

    public static int shade(int skin, float var1) {
        int i = skin >> 16 & 0xFF;
        int j = skin >> 8 & 0xFF;
        int k = skin & 0xFF;
        int l = var1 < 0.0F ? 0 : 255;
        float f = Math.abs(var1);
        int i1 = Math.round((float)(l - i) * f + (float)i);
        int j1 = Math.round((float)(l - j) * f + (float)j);
        int k1 = Math.round((float)(l - k) * f + (float)k);
        return 0xFF000000 | Math.clamp((long)i1, 0, 255) << 16 | Math.clamp((long)j1, 0, 255) << 8 | Math.clamp((long)k1, 0, 255);
    }

    public static void glint(DrawContext context, HudContext hud, float x, float y, float width, float height, Corners corners, float alpha) {
        if (hud != null && !(width <= 0.0F) && !(height <= 0.0F) && HudModules.hud() != null && HudModules.hud().glint()) {
            Vector2f vector2f = context.getMatrices().transformPosition(x, y, new Vector2f());
            Vector2f vector2f2 = context.getMatrices().transformPosition(x + width, y + height, new Vector2f());
            float x2 = Math.min(vector2f.x, vector2f2.x);
            float y2 = Math.min(vector2f.y, vector2f2.y);
            float deltaX = Math.abs(vector2f2.x - vector2f.x);
            float deltaY = Math.abs(vector2f2.y - vector2f.y);
            float f4 = (float)(-context.getScaledWindowHeight()) * 0.70710677F - 52.0F;
            float f5 = (float)(context.getScaledWindowWidth() + context.getScaledWindowHeight()) * 0.70710677F + 104.0F + 520.0F;
            float f6 = f4 + (float)((double)Util.getMeasuringTimeMs() * 320.0 / 1000.0 % (double)f5);
            float f7 = (x2 + deltaX / 2.0F - y2 - deltaY / 2.0F) * 0.70710677F;
            float f8 = Math.max(1.0F, (deltaX + deltaY) * 0.70710677F);
            if (!(Math.abs(f6 - f7) > f8 / 2.0F + 52.0F)) {
                int color = HudColors.lerp(-1, A(), 0.3F);
                Gradient gradient = shineGradient(HudColors.withAlpha(color, 46), f6, f7, f8, 52.0F);
                Gradient gradient2 = shineGradient(HudColors.withAlpha(-1, 110), f6, f7, f8, 14.0F);
                HudDraw.fill(context, x, y, width, height, corners, gradient, alpha);
                HudDraw.fill(context, x, y, width, height, corners, gradient2, alpha);
                HudDraw.border(context, x, y, width, height, corners, 1.0F, gradient2, alpha);
            }
        }
    }

    public static int editorFill() {
        return isGlass() ? 0 : tileFill();
    }

    public static int txtColor() {
        return -1250062;
    }

    public static int knobColor(float progress, int var1) {
        float f = (float)Math.min(var1 >> 16 & 0xFF, Math.min(var1 >> 8 & 0xFF, var1 & 0xFF)) / 255.0F;
        float progress2 = Math.clamp((f - 0.7F) / 0.15F, 0.0F, 1.0F) * Math.clamp(progress, 0.0F, 1.0F);
        return HudColors.lerp(-1, -15395042, progress2);
    }

    public static int knobColor(float progress) {
        return knobColor(progress, A());
    }

    public static void border(DrawContext context, float x, float y, float width, float height, float radius, float thickness, int color, float alpha) {
        if (!(width <= 0.0F) && !(height <= 0.0F) && color != 0) {
            HudDraw.border(context, x, y, width, height, Corners.round(radius), thickness, color, alpha);
        }
    }

    public static void border(DrawContext context, float x, float y, float width, float height, float halfHeight, float thickness, int color) {
        border(context, x, y, width, height, halfHeight, thickness, color, 1.0F);
    }

    public static boolean isGlass() {
        return GlassUi.isGlass();
    }

    public static int offColor() {
        return isLiquidGlass() ? -3551269 : -7631975;
    }

    public static void endGlintScope(DrawContext context) {
        HudContext hud2 = hud;
        hud = null;
        if (!LIST.isEmpty()) {
            context.createNewRootLayer();
            Matrix3x2fStack matrices = context.getMatrices();
            matrices.pushMatrix();

            for (PieceStyle.Data_ay data : LIST) {
                matrices.set(data.matrix());
                glint(
                    context,
                    hud2,
                    data.x(),
                    data.y(),
                    data.w(),
                    data.h(),
                    data.corners(),
                    data.alpha()
                );
            }

            matrices.popMatrix();
            LIST.clear();
        }
    }

    public static void beginGlintScope(HudContext hud2) {
        hud = hud2;
        LIST.clear();
    }

    public static String clipRowName(String text) {
        int i = 0;
        int j = 0;
        int k = 0;

        while (k < text.length()) {
            int l = text.codePointAt(k);
            k += Character.charCount(l);
            if (!Character.isWhitespace(l) && !Character.isSpaceChar(l)) {
                if (!Character.isDigit(l)) {
                    if (++i > 10) {
                        Matcher matcher = PATTERN.matcher(text).region(k, text.length());
                        return text.substring(0, j) + "..." + (matcher.find() ? " " + matcher.group(1) : "");
                    }
                }

                j = k;
            }
        }

        return text;
    }

    public static void drawHudGlass(HudContext hud, float x, float y, float width, float height, Corners radius) {
        if (hud != null && isGlass()) {
            float x2 = hud.toScreenX(x);
            float y2 = hud.toScreenY(y);
            float width2 = hud.toScreenW(width);
            float height2 = hud.toScreenH(height);
            float f4 = hud.toScreenH(1.0F);
            float topLeft = radius.topLeft().radius() * f4;
            float topRight = radius.topRight().radius() * f4;
            float radius2 = radius.bottomRight().radius() * f4;
            float radius3 = radius.bottomLeft().radius() * f4;
            if (isLiquidGlass()) {
                requestLiquidGlass(x2, y2, width2, height2, topLeft, topRight, radius2, radius3, hud.getAlpha, 0.0F);
            } else if (isSmokeGlass()) {
                GlassUi.requestSmokeGlass(x2, y2, width2, height2, topLeft, topRight, radius2, radius3, hud.getAlpha);
                smokeSheen(hud, x, y, width, height, radius);
            } else if (isMirageGlass()) {
                float radius4 = Math.max(Math.max(topLeft, topRight), Math.max(radius2, radius3));
                MirageGlassPipeline.requestPanel(x2, y2, width2, height2, radius4, hud.getAlpha);
            }
        }
    }

    public static void drawHudGlass(HudContext hud, float x, float y, float width, float height, float radius) {
        drawHudGlass(hud, x, y, width, height, radius, 0.0F);
    }

    public static void drawHudGlass(HudContext hud, float x, float y, float width, float height, float radius, float smoothing) {
        if (hud != null && isGlass()) {
            float x2 = hud.toScreenX(x);
            float y2 = hud.toScreenY(y);
            float width2 = hud.toScreenW(width);
            float height2 = hud.toScreenH(height);
            float radius2 = radius * (height2 / Math.max(1.0F, height));
            if (isLiquidGlass()) {
                float radius3 = hud.toScreenH(glassRadius(width, height));
                requestLiquidGlass(x2, y2, width2, height2, radius3, radius3, radius3, radius3, hud.getAlpha, smoothing);
            } else if (isSmokeGlass()) {
                GlassUi.requestSmokeGlass(x2, y2, width2, height2, radius2, hud.getAlpha, smoothing);
                smokeSheen(hud, x, y, width, height, Corners.round(Math.min(radius, Math.min(width, height) / 2.0F)));
            } else if (isMirageGlass()) {
                MirageGlassPipeline.requestPanel(x2, y2, width2, height2, radius2, hud.getAlpha);
            }
        }
    }

    public static void addGraphQuad(
        DrawContext context,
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
        int dc
    ) {
        Matrix3x2f pose = new Matrix3x2f(context.getMatrices());
        ScreenRect scissorArea = ((DrawContextAccessor)context).night$scissorStack().peekLast();
        int i = (int)Math.floor((double)Math.min(Math.min(ax, bx), Math.min(cx, dx)));
        int j = (int)Math.ceil((double)Math.max(Math.max(ax, bx), Math.max(cx, dx)));
        int k = (int)Math.floor((double)Math.min(Math.min(ay, by), Math.min(cy, dy)));
        int l = (int)Math.ceil((double)Math.max(Math.max(ay, by), Math.max(cy, dy)));
        ScreenRect screenRect = new ScreenRect(i, k, Math.max(1, j - i), Math.max(1, l - k)).transform(pose);
        ScreenRect bounds = scissorArea != null ? scissorArea.intersection(screenRect) : screenRect;
        if (bounds != null) {
            context.state
                .addSimpleElement(
                    new PieceStyle.Data_bj(pose, ax, ay, ac, bx, by, bc, cx, cy, cc, dx, dy, dc, scissorArea, bounds)
                );
        }
    }

    public static float styledTitle(DrawContext penalizedPathLength, Text displayName, float var2, float centerY, float var4, int getName) {
        return drawStyledText(penalizedPathLength, displayName, var2, centerY, var4, getName, true);
    }

    public static Measure panel(DrawContext penalizedPathLength, HudContext hud, float x, float var3, String text, int codepoint, List<List<PieceStyle.Cell>> cells, float var7) {
        return panel(penalizedPathLength, hud, x, var3, text, codepoint, cells, null, var7, null);
    }

    public static Measure panel(
        DrawContext penalizedPathLength, HudContext hud, float x, float var3, String text, int codepoint, List<List<PieceStyle.Cell>> cells, float var7, PieceLayout pieceLayout
    ) {
        return panel(penalizedPathLength, hud, x, var3, text, codepoint, cells, null, var7, pieceLayout);
    }

    public static Measure panel(
        DrawContext penalizedPathLength,
        HudContext hud,
        float x,
        float var3,
        String text,
        int codepoint,
        List<List<PieceStyle.Cell>> cells,
        List<String> list,
        float var8,
        PieceLayout pieceLayout
    ) {
        float fontSize = 16.0F;
        boolean flag = pieceLayout != null && pieceLayout.merged();
        boolean flag1 = pieceLayout != null && pieceLayout.rowMerged();
        boolean flag2 = flag || pieceLayout != null && pieceLayout.headerMerged();
        boolean flag3 = pieceLayout != null && pieceLayout.headerHidden();
        boolean flag4 = pieceLayout != null && pieceLayout.headerBottom();
        boolean flag5 = pieceLayout != null && pieceLayout.iconRight();
        boolean flag6 = flag && flag1;
        PieceLayout.Missing separator = pieceLayout != null ? pieceLayout.separator() : PieceLayout.Missing.NONE;
        float f1 = separator == PieceLayout.Missing.NONE ? 0.0F : 6.0F;
        float f2 = f1 > 0.0F ? f1 + 6.0F : 2.0F;
        int cellCount = cells.size();
        int j = 0;

        for (List cell : cells) {
            j = Math.max(j, cell.size() - 1);
        }

        if (pieceLayout != null) {
            pieceLayout.gaps(j);
        }

        boolean[] aboolean = new boolean[j];
        float[] afloat3 = new float[j];

        for (int k = 0; k < j; k++) {
            aboolean[k] = pieceLayout != null && pieceLayout.gapJoined(k);
            afloat3[k] = aboolean[k] ? f2 : 4.0F;
        }

        float[][] afloat4 = new float[cellCount][];
        float[] afloat = new float[cellCount];

        for (int l = 0; l < cellCount; l++) {
            List list2 = cells.get(l);
            afloat4[l] = new float[list2.size()];

            for (int i1 = 0; i1 < list2.size(); i1++) {
                afloat4[l][i1] = el(null, hud, (PieceStyle.Cell)list2.get(i1)).getWidth();
                afloat[l] += afloat4[l][i1];
            }

            for (int j3 = 0; j3 < list2.size() - 1 && j3 < j; j3++) {
                afloat[l] += afloat3[j3];
            }
        }

        if (pieceLayout != null && list != null) {
            pieceLayout.rows(list);
        }

        RowLayout rowLayout = RowLayout.of(DATA_AG, x, var3, afloat, measureText(hud, text, fontSize, true), var8, flag1, flag6, flag2, flag3, flag4, flag5, f1);
        if (!flag1) {
            for (int i3 = 0; i3 < cellCount; i3++) {
                float f41 = rowLayout.totalW - afloat[i3];
                List list2 = cells.get(i3);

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

        if (penalizedPathLength == null) {
            return new Measure(rowLayout.totalW, rowLayout.totalH);
        } else {
            boolean isLiquidGlass = isLiquidGlass();
            int lastMergeState = (flag ? 1 : 0) | (flag1 ? 2 : 0) | (flag2 ? 4 : 0);
            if (pieceLayout != null && pieceLayout.lastMergeState != lastMergeState) {
                if (pieceLayout.lastMergeState != -1 && hud != null && hud.element() != null) {
                    hud.element().kick(Integer.bitCount(lastMergeState) > Integer.bitCount(pieceLayout.lastMergeState) ? -9.0 : 9.0);
                }

                pieceLayout.lastMergeState = lastMergeState;
            }

            float[] afloat5 = new float[j];
            float[] afloat6 = new float[j];

            for (int k1 = 0; k1 < j; k1++) {
                afloat5[k1] = animateValue(hud, "pc:join" + k1, afloat3[k1]);
                afloat6[k1] = animateFlag(hud, "pc:gap" + k1, aboolean[k1]);
            }

            float width = animateValue(hud, "pc:w", rowLayout.totalW);
            float getAlpha = hud != null ? hud.getAlpha : 1.0F;
            float y = animateValue(hud, "pc:headerY", rowLayout.headerY);
            float f5 = animateValue(hud, "pc:rowsY", rowLayout.rowsY);
            float f6 = animateFlag(hud, "pc:block", flag6);
            float f7 = animateFlag(hud, "pc:headerBlock", flag2);
            float f8 = animateFlag(hud, "pc:cells", flag1);
            float height = animateValue(hud, "pc:h", rowLayout.totalH);
            float f10 = 20.0F + animateValue(hud, "pc:rowGap", rowLayout.rowGap);
            float f11 = cellCount > 0 ? (float)(cellCount - 1) * f10 + 20.0F : 0.0F;
            float f12 = edgeFade(f10 - 20.0F);
            float f13 = !flag3 && cellCount != 0 ? edgeFade(flag4 ? y - (f5 + f11) : f5 - (y + 20.0F)) : 0.0F;
            if (!isLiquidGlass) {
                if (f6 > 0.01F) {
                    drawGlassTile(penalizedPathLength, hud, x, flag3 ? f5 : Math.min(y, f5), width, height, getAlpha * f6);
                }

                if (!flag3 && f7 * (1.0F - f6) > 0.01F) {
                    drawGlassTile(penalizedPathLength, hud, x, y, width, 20.0F, getAlpha * f7 * (1.0F - f6));
                }
            }

            if (f6 > 0.01F && !flag3 && cellCount > 0 && (isSmokeGlass() || isLiquidGlass())) {
                float y2 = flag4 ? f5 + f11 : y + 20.0F;
                rr(penalizedPathLength, x + 6.0F, y2, width - 12.0F, 0.5F, 0.0F, isLiquidGlass() ? 1157627903 : 419430399, getAlpha * f6);
            }

            if (!flag3) {
                float x2 = animateValue(hud, "pc:iconX", rowLayout.iconX);
                float x3 = animateValue(hud, "pc:titleX", rowLayout.titleX);
                float fillAlpha = isLiquidGlass ? 0.0F : 1.0F - f7;
                float w = animateValue(hud, "pc:titleW", rowLayout.titleW);
                if (isLiquidGlass && hud != null) {
                    float f18 = edgeFade(flag5 ? x2 - (x3 + w) : x3 - (x2 + 20.0F));
                    float f19 = flag4 ? f13 : 0.0F;
                    float f20 = flag4 ? 0.0F : f13;
                    float f21 = glassRadius(20.0F, 20.0F);
                    float f22 = flag5 ? f18 : 0.0F;
                    float f23 = flag5 ? 0.0F : f18;
                    drawHudGlass(hud, x2, y, 20.0F, 20.0F, joinedCorners(f21, f22, f23, f19, f20));
                    drawHudGlass(hud, x3, y, w, 20.0F, joinedCorners(f21, f23, f22, f19, f20));
                }

                PieceStyle.Cell cell = new PieceStyle.Cell();
                cell.x = x2;
                cell.y = y;
                cell.w = 20.0F;
                cell.h = 20.0F;
                cell.align = 2;
                cell.fill = -16777216;
                cell.fillAlpha = fillAlpha;
                cell.pad = 0.0F;
                cell.iconR2 = PieceStyle.Icon.lucide(codepoint, 12.0F, A());
                cell.iw = 12.0F;
                cell.iconKey = "pc:hi";
                el(penalizedPathLength, hud, cell);
                PieceStyle.Cell cell2 = new PieceStyle.Cell();
                cell2.x = x3;
                cell2.y = y;
                cell2.w = w;
                cell2.h = 20.0F;
                cell2.text = text;
                cell2.fontSize = fontSize;
                cell2.bold = true;
                cell2.fill = -16777216;
                cell2.fillAlpha = fillAlpha;
                cell2.padL = animateValue(hud, "pc:titleSide", flag2 ? (flag5 ? 5.0F : 3.0F) : 6.0F);
                cell2.padR = flag2 ? 6.0F : 6.0F;
                el(penalizedPathLength, hud, cell2);
                if (pieceLayout != null) {
                    pieceLayout.piece(hud, "icon", x2, y, 20.0F, 20.0F);
                    pieceLayout.piece(hud, "title", x3, y, rowLayout.titleW, 20.0F);
                    if (pieceLayout.hasHeaderMerge()) {
                        float f47 = flag5 ? x3 + rowLayout.titleW : x2 + 20.0F;
                        float headerGap = Math.max(rowLayout.headerGap, 8.0F);
                        pieceLayout.piece(hud, "sep:header", f47 + rowLayout.headerGap / 2.0F - headerGap / 2.0F, y, headerGap, 20.0F);
                    }
                }
            }

            if (pieceLayout != null && pieceLayout.hasHeaderMerge() && flag1 && !flag3 && cellCount > 0) {
                float f44 = flag4 ? f5 + f11 : y + 20.0F;
                float f45 = flag4 ? y - f44 : f5 - f44;
                float height2 = Math.max(f45, 8.0F);
                pieceLayout.piece(hud, "sep:block", x + width / 4.0F, f44 + f45 / 2.0F - height2 / 2.0F, width / 2.0F, height2);
            }

            String liftedRow = pieceLayout != null && HudLayout.editing() ? pieceLayout.liftedRow : null;
            PieceStyle.Inner_an ifAbsent = list != null && hud != null && hud.element() != null
                ? MAP_3.computeIfAbsent(hud.element().id(), text2 -> new PieceStyle.Inner_an())
                : null;
            ArrayList list2 = new ArrayList();
            boolean flag11 = hud != null && hud.element() != null && hud.element().presence.getFloat() < 0.98F;

            for (int l3 = 0; l3 < 2; l3++) {
                for (int i4 = 0; i4 < cellCount; i4++) {
                    List list3 = cells.get(i4);
                    int equipmentSlotCount = list3.size();
                    String s1 = list != null && i4 < list.size() ? list.get(i4) : String.valueOf(i4);
                    float f49 = animateFlag(hud, "pc:lift" + s1, ("row" + s1).equals(liftedRow));
                    if (l3 == 1 == f49 > 0.02F) {
                        float y2 = f5 + (float)i4 * f10;
                        float y3 = isLiquidGlass ? f5 + animateValue(hud, "pc:rowIndex" + s1, (float)i4) * f10 : animateValue(hud, "pc:rowY" + s1, y2);
                        float y4 = y3;
                        float initial = flag11 ? -0.12F * (float)Math.min(i4, 6) : 0.0F;
                        float f28 = hud == null ? 1.0F : hud.animate("pc:in" + s1, initial, 1.0F, 0.34, 0.9);
                        float clamped = Math.clamp(f28, 0.0F, 1.0F);
                        clamped *= 2.0F - clamped;
                        if (hud != null) {
                            hud.getAlpha = getAlpha * clamped;
                        }

                        float f30 = hud != null && hud.element() != null ? alignmentDirection(hud) * 8.0F * (1.0F - clamped) * (1.0F - f12) : 0.0F;
                        boolean flag7 = Math.abs(f30) > 0.01F;
                        if (flag7) {
                            penalizedPathLength.getMatrices().pushMatrix();
                            penalizedPathLength.getMatrices().translate(f30, 0.0F);
                        }

                        boolean flag8 = isLiquidGlass && f49 > 0.02F;
                        if (flag8) {
                            float f31 = 1.0F + 0.05F * Math.clamp(f49, 0.0F, 1.0F);
                            penalizedPathLength.getMatrices().pushMatrix();
                            penalizedPathLength.getMatrices().translate(x + width / 2.0F, y3 + 10.0F);
                            penalizedPathLength.getMatrices().scale(f31, f31);
                            penalizedPathLength.getMatrices().translate(-(x + width / 2.0F), -(y3 + 10.0F));
                        }

                        float f50 = i4 > 0 ? f12 : (flag4 ? 0.0F : f13);
                        float f32 = i4 < cellCount - 1 ? f12 : (flag4 ? f13 : 0.0F);
                        ArrayList list4 = ifAbsent != null && isLiquidGlass ? new ArrayList() : null;
                        float block = isLiquidGlass ? 0.0F : Math.max(f8 * (1.0F - f6), f49 * f8);
                        if (block > 0.01F) {
                            drawGlassTile(penalizedPathLength, hud, x, y3, width, 20.0F, getAlpha * clamped * block);
                        }

                        int[] aint = columnOrder(pieceLayout, equipmentSlotCount);
                        float[] afloat1 = new float[equipmentSlotCount];
                        float[] afloat2 = new float[equipmentSlotCount];
                        float x2 = x;

                        for (int l1 = 0; l1 < equipmentSlotCount; l1++) {
                            int i2 = aint[l1];
                            boolean flag9 = ((PieceStyle.Cell)list3.get(i2)).pinRight && flag1 && equipmentSlotCount > 1 && l1 == equipmentSlotCount - 1;
                            afloat1[l1] = flag9 ? x + rowLayout.totalW - afloat4[i4][i2] : x2;
                            afloat2[l1] = animateValue(hud, "pc:r" + s1 + "c" + i2, afloat1[l1]);
                            if (l1 < equipmentSlotCount - 1) {
                                int j2 = Math.min(l1, j - 1);
                                x2 += afloat4[i4][i2] + afloat3[j2];
                            } else {
                                x2 += afloat4[i4][i2];
                            }
                        }

                        float f51 = isLiquidGlass ? 1.0F : 1.0F - f8;
                        float getAlpha2 = getAlpha * clamped * f51;
                        if (!isLiquidGlass && getAlpha2 > 0.01F && equipmentSlotCount > 1) {
                            int k4 = 0;
                            float f53 = 0.0F;

                            for (int k2 = 0; k2 < equipmentSlotCount; k2++) {
                                float f35 = k2 < equipmentSlotCount - 1 ? afloat6[Math.min(k2, j - 1)] : 0.0F;
                                if (f35 > 0.01F) {
                                    f53 = Math.max(f53, f35);
                                } else {
                                    if (k2 > k4) {
                                        int l2 = aint[k2];
                                        drawGlassTile(penalizedPathLength, hud, afloat2[k4], y4, afloat2[k2] + afloat4[i4][l2] - afloat2[k4], 20.0F, getAlpha2 * f53);
                                    }

                                    k4 = k2 + 1;
                                    f53 = 0.0F;
                                }
                            }
                        }

                        for (int l4 = 0; l4 < equipmentSlotCount; l4++) {
                            int i5 = aint[l4];
                            PieceStyle.Cell cell = (PieceStyle.Cell)list3.get(i5);
                            float f54 = l4 > 0 ? afloat6[Math.min(l4 - 1, j - 1)] : 0.0F;
                            float f55 = l4 < equipmentSlotCount - 1 ? afloat6[Math.min(l4, j - 1)] : 0.0F;
                            if (isLiquidGlass) {
                                f54 = l4 > 0 ? Math.max(f54, f8) : 0.0F;
                                f55 = l4 < equipmentSlotCount - 1 ? Math.max(f55, f8) : 0.0F;
                            }

                            cell.x = afloat2[l4];
                            cell.y = y4;
                            cell.h = 20.0F;
                            if (cell.iconKey == null) {
                                cell.iconKey = "pc:ic" + s1 + ":" + i5;
                            }

                            if (isLiquidGlass && hud != null && isTileColor(cell.fill)) {
                                float f36 = l4 > 0
                                    ? Math.max(0.0F, afloat2[l4] - afloat2[l4 - 1] - afloat4[i4][aint[l4 - 1]] + 3.0F) * 0.5F * f54
                                    : Math.max(0.0F, afloat2[l4] - x) * f8;
                                float f37 = l4 + 1 < equipmentSlotCount
                                    ? Math.max(0.0F, afloat2[l4 + 1] - afloat2[l4] - afloat4[i4][i5] + 3.0F) * 0.5F * f55
                                    : Math.max(0.0F, x + width - afloat2[l4] - afloat4[i4][i5]) * f8;
                                Corners corners = joinedCorners(glassRadius(afloat4[i4][i5], 20.0F), f54, f55, f50, f32);
                                float x3 = cell.x - f36;
                                float width2 = afloat4[i4][i5] + f36 + f37;
                                float getAlpha3 = hud.getAlpha;
                                hud.getAlpha = getAlpha2;
                                drawHudGlass(hud, x3, cell.y, width2, 20.0F, corners);
                                if (getAlpha2 > 0.004F) {
                                    queueGlint(penalizedPathLength, hud, x3, cell.y, width2, 20.0F, corners);
                                }

                                hud.getAlpha = getAlpha3;
                                cell.fillAlpha = 0.0F;
                                if (list4 != null) {
                                    list4.add(new PieceStyle.Pane(x3, width2, corners));
                                }
                            } else {
                                cell.fillAlpha = f51 * (1.0F - Math.max(f54, f55));
                            }

                            el(penalizedPathLength, hud, cell);
                            if (ifAbsent != null) {
                                PieceStyle.Cell cell2 = cell.copy();
                                cell2.w = afloat4[i4][i5];
                                cell2.iconKey = null;
                                list2.add(cell2);
                            }

                            if (pieceLayout != null) {
                                pieceLayout.piece(hud, "col" + i5, afloat1[l4], y2, afloat4[i4][i5], 20.0F);
                            }

                            if (l4 < equipmentSlotCount - 1) {
                                int j5 = Math.min(l4, j - 1);
                                int k5 = aint[l4 + 1];
                                boolean flag12 = ((PieceStyle.Cell)list3.get(k5)).pinRight && flag1 && l4 == equipmentSlotCount - 2;
                                float f56 = flag12 ? afloat1[l4 + 1] - afloat3[j5] / 2.0F : afloat1[l4] + afloat4[i4][i5] + afloat3[j5] / 2.0F;
                                float f57 = flag12 ? afloat2[l4 + 1] - afloat5[j5] / 2.0F : afloat2[l4] + afloat4[i4][i5] + afloat5[j5] / 2.0F;
                                if (afloat6[j5] > 0.01F && hud != null) {
                                    float getAlpha3 = hud.getAlpha;
                                    hud.getAlpha = getAlpha3 * afloat6[j5];
                                    separator(penalizedPathLength, hud, separator, f57, y4 + 10.0F);
                                    hud.getAlpha = getAlpha3;
                                }

                                if (pieceLayout != null && pieceLayout.hasMerge()) {
                                    pieceLayout.piece(hud, "sep:row" + j5, f56 - 4.0F, y2, 8.0F, 20.0F);
                                }
                            }
                        }

                        if (pieceLayout != null && list != null && i4 < list.size()) {
                            pieceLayout.piece(hud, "row" + s1, x, y2, rowLayout.totalW, 20.0F);
                        }

                        if (flag8) {
                            penalizedPathLength.getMatrices().popMatrix();
                        }

                        if (flag7) {
                            penalizedPathLength.getMatrices().popMatrix();
                        }

                        if (ifAbsent != null) {
                            ifAbsent.putRow(
                                s1,
                                new PieceStyle.Data_s(
                                    List.copyOf(list2), (List<PieceStyle.Pane>)(Object)(list4 == null ? List.of() : list4), y4, width, block
                                )
                            );
                            list2.clear();
                        }

                        if (hud != null) {
                            hud.getAlpha = getAlpha;
                        }
                    }
                }
            }

            if (ifAbsent != null) {
                drawRemovedCells(penalizedPathLength, hud, ifAbsent, x, getAlpha);
            }

            return new Measure(rowLayout.totalW, rowLayout.totalH);
        }
    }

    public static float measureText(HudContext hud, String text, float size, boolean bold) {
        if (text != null && !text.isEmpty()) {
            size *= 0.82215F;
            if (hud == null) {
                hud = HudLayout.context();
            }

            if (hud != null) {
                MsdfFont msdfFont = bold ? (hud.bold != null ? hud.bold : hud.semibold) : (hud.medium != null ? hud.medium : hud.regular);
                if (msdfFont != null) {
                    return msdfFont.getWidth(text, size);
                }
            }

            MinecraftClient client = MinecraftClient.getInstance();
            return client.textRenderer != null
                ? (float)client.textRenderer.getWidth(text) * (size / 9.0F)
                : (float)text.length() * size * 0.55F;
        } else {
            return 0.0F;
        }
    }

    public static void editorPanel(DrawContext context, HudContext hud, float x, float y, float width, float height, float var6, float getAlpha) {
        if (isGlass() && !(width <= 0.0F) && !(height <= 0.0F) && !(getAlpha <= 0.001F)) {
            Vector2f vector2f = context.getMatrices().transformPosition(x, y, new Vector2f());
            Vector2f vector2f2 = context.getMatrices().transformPosition(x + width, y + height, new Vector2f());
            float x2 = Math.min(vector2f.x, vector2f2.x);
            float y2 = Math.min(vector2f.y, vector2f2.y);
            float width2 = Math.abs(vector2f2.x - vector2f.x);
            float height2 = Math.abs(vector2f2.y - vector2f.y);
            float radius = var6 * height2 / height;
            Corners corners = Corners.round(Math.min(var6, Math.min(width, height) / 2.0F));
            float getAlpha2 = hud.getAlpha;
            hud.getAlpha = getAlpha;
            if (isLiquidGlass()) {
                requestLiquidGlass(x2, y2, width2, height2, radius, radius, radius, radius, getAlpha, 0.0F);
                GaussianBlur.flush();
                GlassBlurRenderer.flush();
            } else if (isSmokeGlass()) {
                GlassUi.requestSmokeGlass(x2, y2, width2, height2, radius, getAlpha, 0.0F);
                GlassBlurRenderer.flush();
                smokeSheen(hud, x, y, width, height, corners);
            } else {
                MirageGlassPipeline.requestPanel(x2, y2, width2, height2, radius, getAlpha);
                MirageGlassPipeline.flush();
            }

            hud.getAlpha = getAlpha2;
        }
    }

    public static boolean isSmokeGlass() {
        return GlassUi.isSmokeGlass() && !isLiquidGlass();
    }

    public static void rr(DrawContext context, float x, float y, float width, float height, float radius, int color) {
        rr(context, x, y, width, height, radius, color, 1.0F);
    }

    public static void rr(DrawContext context, float x, float y, float width, float height, float radius, int color, float alpha) {
        if (!(width <= 0.0F) && !(height <= 0.0F) && color != 0) {
            boolean isTileColor = isTileColor(color);
            boolean flag1 = isLiquidGlass() && isTileColor;
            if (!flag1) {
                int color3 = Paint.gradient(color) ? Paint.gradientEnd() : color;
                HudDraw.fill(context, x, y, width, height, Corners.round(radius), color, color3, color3, color, alpha);
            }

            if (hud != null && isTileColor) {
                queueGlint(context, hud, x, y, width, height, Corners.round(flag1 ? glassRadius(width, height) : radius), alpha);
            }
        }
    }

    public static void smokeSheen(HudContext hud, float x, float y, float width, float height, Corners corners) {
        Gradient gradient = Gradient.linear(90.0F, HudColors.withAlpha(-1, 13), HudColors.withAlpha(-1, 0), 503316480);
        HudDraw.fill(hud.penalizedPathLength, x, y, width, height, corners, gradient, hud.getAlpha);
    }

    public static void queueGlint(DrawContext context, HudContext hud2, float x, float y, float width, float height, Corners corners, float alpha) {
        if (hud == null) {
            glint(context, hud2, x, y, width, height, corners, alpha);
        } else {
            LIST.add(new PieceStyle.Data_ay(new Matrix3x2f(context.getMatrices()), x, y, width, height, corners, alpha));
        }
    }

    public static void queueGlint(DrawContext penalizedPathLength, HudContext hud, float x, float y, float width, float height, Corners corners) {
        queueGlint(penalizedPathLength, hud, x, y, width, height, corners, hud == null ? 1.0F : hud.getAlpha);
    }

    public static String clip(String text, int var1) {
        if (text.length() <= var1) {
            return text;
        } else {
            String s = text.substring(0, var1);
            int index = s.lastIndexOf(32);
            return (index >= var1 / 2 ? s.substring(0, index) : s.trim()) + "...";
        }
    }

    private static Gradient shineGradient(int var0, float var1, float var2, float var3, float var4) {
        int i = var0 & 16777215;
        return Gradient.linear(-45.0F, i, var0, i)
            .withStops((var1 - var4 - var2) / var3 + 0.5F, (var1 - var2) / var3 + 0.5F, (var1 + var4 - var2) / var3 + 0.5F);
    }

    private static boolean isTileColor(int fill) {
        return fill == -16777216 || fill == -16711423 || fill == tileFill() || fill == chipFill();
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

    private static Map<Character, Integer> pixelArtPalette(String name, int skin, int hair) {
        HashMap map = new HashMap();
        if ("face".equals(name)) {
            map.put('h', hair);
            map.put('s', skin);
            map.put('w', -1);
            map.put('e', -13425894);
            map.put('m', shade(skin, -0.25F));
            return map;
        } else {
            map.put('x', skin);
            map.put('d', shade(skin, -0.5F));
            map.put('l', shade(skin, 0.45F));
            map.put('g', hair != 0 ? hair : -11542390);
            map.put('h', -7710154);
            map.put('k', -11916774);
            map.put('r', -4700369);
            map.put('e', -2068390);
            map.put('w', -1117962);
            map.put('s', -3552044);
            map.put('o', -13948109);
            map.put('q', -3152914);
            return map;
        }
    }

    public static void spr(DrawContext penalizedPathLength, String name, float x, float y, float var4, int skin, int hair) {
        spr(penalizedPathLength, name, x, y, 16.0F, var4, skin, hair);
    }

    public static void spr(DrawContext penalizedPathLength, String name, float x, float y, float width, float var5, int skin, int color2) {
        String[] astring = MAP.get(name);
        if (astring != null && astring.length != 0) {
            Map map = pixelArtPalette(name, skin, color2);
            int maxValue = Integer.MAX_VALUE;
            int maxValue2 = -1;
            int maxValue3 = Integer.MAX_VALUE;
            int maxValue4 = -1;

            for (int maxValue5 = 0; maxValue5 < astring.length; maxValue5++) {
                String s = astring[maxValue5];

                for (int maxValue6 = 0; maxValue6 < s.length(); maxValue6++) {
                    char c0 = s.charAt(maxValue6);
                    if (map.containsKey(c0)) {
                        if (maxValue6 < maxValue) {
                            maxValue = maxValue6;
                        }

                        if (maxValue6 > maxValue2) {
                            maxValue2 = maxValue6;
                        }

                        if (maxValue5 < maxValue3) {
                            maxValue3 = maxValue5;
                        }

                        if (maxValue5 > maxValue4) {
                            maxValue4 = maxValue5;
                        }
                    }
                }
            }

            if (maxValue2 >= maxValue && maxValue4 >= maxValue3) {
                int k3 = Math.max(1, Math.round(var5));
                int l3 = (maxValue2 - maxValue + 1) * k3;
                int i4 = (maxValue4 - maxValue3 + 1) * k3;
                int j4 = Math.round(x + (width - (float)l3) / 2.0F);
                int k1 = Math.round(y + (width - (float)i4) / 2.0F);

                for (int maxValue5 = maxValue3; maxValue5 <= maxValue4; maxValue5++) {
                    String s1 = astring[maxValue5];
                    int i2 = k1 + (maxValue5 - maxValue3) * k3;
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
                                int i3 = j4 + (j2 - maxValue) * k3;
                                int j3 = j4 + (l2 - maxValue) * k3;
                                penalizedPathLength.fill(i3, i2, j3, i2 + k3, k2);
                                j2 = l2;
                                k2 = integer;
                            }
                        } else if (j2 != -1) {
                            int i5 = j4 + (j2 - maxValue) * k3;
                            int j5 = j4 + (l2 - maxValue) * k3;
                            penalizedPathLength.fill(i5, i2, j5, i2 + k3, k2);
                            j2 = -1;
                        }
                    }

                    if (j2 != -1) {
                        int k4 = j4 + (j2 - maxValue) * k3;
                        int l4 = j4 + (s1.length() - maxValue) * k3;
                        penalizedPathLength.fill(k4, i2, l4, i2 + k3, k2);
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
        public PieceStyle.Icon iconR2;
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
            PieceStyle.Cell cell = new PieceStyle.Cell();
            cell.x = this.x;
            cell.y = this.y;
            cell.w = this.w;
            cell.h = this.h;
            cell.r = this.r;
            cell.fill = this.fill;
            cell.fillAlpha = this.fillAlpha;
            cell.text = this.text;
            cell.text2 = this.text2;
            cell.color = this.color;
            cell.color2 = this.color2;
            cell.fontSize = this.fontSize;
            cell.secondarySize = this.secondarySize;
            cell.bold = this.bold;
            cell.snapTextX = this.snapTextX;
            cell.iconR2 = this.iconR2;
            cell.iw = this.iw;
            cell.spacing = this.spacing;
            cell.iconR = this.iconR;
            cell.iwR = this.iwR;
            cell.gapR = this.gapR;
            cell.pad = this.pad;
            cell.padL = this.padL;
            cell.padR = this.padR;
            cell.align = this.align;
            cell.minW = this.minW;
            cell.pinRight = this.pinRight;
            cell.fit = this.fit;
            cell.progress = this.progress;
            cell.progressColor = this.progressColor;
            cell.iconKey = this.iconKey;
            return cell;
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
        public void setupVertices(VertexConsumer consumer) {
            consumer.vertex(this.pose, this.ax, this.ay).color(this.ac);
            consumer.vertex(this.pose, this.bx, this.by).color(this.bc);
            consumer.vertex(this.pose, this.cx, this.cy).color(this.cc);
            consumer.vertex(this.pose, this.dx, this.dy).color(this.dc);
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
        public ItemStack empty;
        public RegistryEntry<StatusEffect> effect;

        public static PieceStyle.Icon face(int skin, int hair) {
            PieceStyle.Icon icon = new PieceStyle.Icon();
            icon.name = "face";
            icon.skin = skin;
            icon.hair = hair;
            return icon;
        }

        public static PieceStyle.Icon item(ItemStack empty) {
            PieceStyle.Icon icon = new PieceStyle.Icon();
            icon.empty = empty;
            return icon;
        }

        public static PieceStyle.Icon playerSkin(Identifier skinTexture) {
            PieceStyle.Icon icon = new PieceStyle.Icon();
            icon.skinTexture = skinTexture;
            return icon;
        }

        public static PieceStyle.Icon effect(RegistryEntry<StatusEffect> effect) {
            PieceStyle.Icon icon = new PieceStyle.Icon();
            icon.effect = effect;
            return icon;
        }

        public static PieceStyle.Icon ring(float progress, int color) {
            PieceStyle.Icon icon = new PieceStyle.Icon();
            icon.name = "ring";
            icon.progress = progress;
            icon.color = color;
            return icon;
        }

        public static PieceStyle.Icon lucide(int codepoint, float is, int color) {
            PieceStyle.Icon icon = new PieceStyle.Icon();
            icon.codepoint = codepoint;
            icon.is = is;
            icon.color = color;
            return icon;
        }

        public static PieceStyle.Icon sprite(String name, int color) {
            PieceStyle.Icon icon = new PieceStyle.Icon();
            icon.name = name;
            icon.color = color;
            return icon;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_an {
        private Map<String, PieceStyle.Data_s> map = new HashMap<>();
        private Map<String, PieceStyle.Data_s> map2 = new HashMap<>();
        private final Map<String, PieceStyle.Data_s> map3 = new LinkedHashMap<>();

        private void putRow(String text, PieceStyle.Data_s data) {
            this.map2.put(text, data);
            this.map3.remove(text);
        }

        private void beginFrame() {
            for (Entry entry : this.map.entrySet()) {
                if (!this.map2.containsKey(entry.getKey())) {
                    this.map3.put((String)entry.getKey(), (PieceStyle.Data_s)entry.getValue());
                }
            }

            Map map = this.map;
            this.map = this.map2;
            this.map2 = map;
            this.map2.clear();
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_bi implements SimpleGuiElementRenderState {
        private final Matrix3x2f matrix3x2f;
        private final float[] floatValues2;
        private final int[] intValues;
        private final int intValue2;
        private final ScreenRect comp4069;
        private final ScreenRect comp4274;

        public Inner_bi(Matrix3x2f matrix3x2f, float[] var2, int[] var3, int var4, ScreenRect comp4069, ScreenRect comp4274) {
            this.matrix3x2f = matrix3x2f;
            this.floatValues2 = var2;
            this.intValues = var3;
            this.intValue2 = var4;
            this.comp4069 = comp4069;
            this.comp4274 = comp4274;
        }

        public void setupVertices(VertexConsumer consumer) {
            for (int i = 0; i < this.intValue2; i++) {
                int j = i * 8;
                int k = i * 4;
                consumer.vertex(this.matrix3x2f, this.floatValues2[j], this.floatValues2[j + 1]).color(this.intValues[k]);
                consumer.vertex(this.matrix3x2f, this.floatValues2[j + 2], this.floatValues2[j + 3]).color(this.intValues[k + 1]);
                consumer.vertex(this.matrix3x2f, this.floatValues2[j + 4], this.floatValues2[j + 5]).color(this.intValues[k + 2]);
                consumer.vertex(this.matrix3x2f, this.floatValues2[j + 6], this.floatValues2[j + 7]).color(this.intValues[k + 3]);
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
        private PieceStyle.Icon iconR3;
        private PieceStyle.Icon iconR4;
    }

    @Environment(EnvType.CLIENT)
    private static record Pane(float x, float w, Corners corners) {
    }
}
