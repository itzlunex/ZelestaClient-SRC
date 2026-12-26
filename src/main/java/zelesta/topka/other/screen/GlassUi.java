package zelesta.topka.other.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.engine.Client;
import zelesta.topka.features.module.impl.render.ClickGui;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.GlassBlurRenderer;

@Environment(EnvType.CLIENT)
public final class GlassUi {
    private static final float FLOAT_VALUE = 40.0F;
    private static final float FLOAT_VALUE_2 = 0.84F;
    public static final float HUD_TINT_ALPHA = 0.88F;
    public static final int SMOKE_BASE = -15132388;
    private static ClickGui clickGui;

    private GlassUi() {
    }

    public static void requestSmokeGlass(float x, float y, float width, float height, float topLeft, float topRight, float bottomRight, float bottomLeft, float alpha) {
        GlassBlurRenderer.requestGlass(x, y, width, height, topLeft, topRight, bottomRight, bottomLeft, 40.0F, alpha, 0.0F, 0.09803922F, 0.09803922F, 0.10980392F, 0.88F);
    }

    public static void requestSmokeGlass(float x, float y, float width, float height, float radius, float getAlpha, float smoothing) {
        GlassBlurRenderer.requestGlass(x, y, width, height, radius, 40.0F, getAlpha, smoothing, 0.09803922F, 0.09803922F, 0.10980392F, 0.88F);
    }

    public static boolean isLiquidGlass() {
        return false;
    }

    public static int panelBorder(float alpha, boolean var1) {
        if (var1) {
            if (!hasGlassOutline()) {
                return 0;
            } else {
                return isSmokeGlass() ? ColorUtil.getColor(255, 0.08F * alpha) : ColorUtil.replAlpha(ColorUtil.client(), 0.35F * alpha);
            }
        } else {
            return ColorUtil.getColor(20, 20, 24, alpha);
        }
    }

    public static boolean isMirageGlass() {
        return false;
    }

    public static boolean isTintGlass() {
        return false;
    }

    public static void drawSmokeGlass(float x, float y, float width, float height, float radius, float alpha) {
        if (onPanel()) {
            Draw.rect(x, y, width, height, ColorUtil.getColor(8, 8, 10, alpha), radius);
        } else {
            GlassBlurRenderer.requestOverlayGlass(x, y, width, height, radius, 40.0F, alpha, 0.0F, 0.09803922F, 0.09803922F, 0.10980392F, 0.84F);
            GlassBlurRenderer.flush();
        }

        int color = ColorUtil.getColor(255, 0.045F * alpha);
        int color2 = ColorUtil.getColor(255, 0.018F * alpha);
        int color3 = ColorUtil.getColor(0, 0.0F);
        Draw.gradientRect(x, y, width, height, new int[]{color, color2, color3, color3}, radius);
        if (hasGlassOutline()) {
            Draw.outline(x, y, width, height, 0.5F, ColorUtil.getColor(255, 0.16F * alpha), radius);
        }
    }

    public static int textPrimary(float alpha, boolean var1) {
        return ColorUtil.getColor(255, alpha);
    }

    public static int textSecondary(float var0, boolean isGlass) {
        return ColorUtil.getColor(isGlass ? 230 : 215, (isGlass ? 0.75F : 0.72F) * var0);
    }

    public static int controlBorder(float alpha, boolean var1, float progress) {
        if (var1 && !hasGlassOutline()) {
            return 0;
        } else {
            return var1
                ? ColorUtil.overCol(ColorUtil.getColor(255, 0.18F * alpha), ColorUtil.getColor(255, 0.38F * alpha), progress)
                : ColorUtil.overCol(ColorUtil.getColor(22, 22, 26, alpha), ColorUtil.getColor(32, 32, 38, alpha), progress);
        }
    }

    public static boolean isGlass() {
        return true;
    }

    public static ClickGui clickGui() {
        if (clickGui == null && Client.get() != null) {
            clickGui = Client.get().moduleManager().get(ClickGui.class);
        }

        return clickGui;
    }

    public static boolean isBlack() {
        return false;
    }

    public static int panelBg(float alpha, boolean var1) {
        return var1 ? ColorUtil.getColor(7, 7, 9, 0.6F * alpha) : ColorUtil.getColor(0, 0, 0, alpha);
    }

    public static int cardBg(float alpha, boolean var1, float progress) {
        if (var1 && isMirageGlass()) {
            return ColorUtil.overCol(ColorUtil.getColor(10, 12, 18, 0.3F * alpha), ColorUtil.getColor(14, 16, 24, 0.38F * alpha), progress);
        } else {
            return var1
                ? ColorUtil.overCol(ColorUtil.getColor(7, 7, 9, 0.55F * alpha), ColorUtil.getColor(13, 13, 16, 0.65F * alpha), progress)
                : ColorUtil.overCol(ColorUtil.getColor(0, 0, 0, alpha), ColorUtil.getColor(8, 8, 8, alpha), progress);
        }
    }

    public static boolean onPanel() {
        return false;
    }

    public static int cardBorder(float alpha, boolean var1, boolean var2, float progress) {
        if (var1 && !hasGlassOutline()) {
            return 0;
        } else if (var2) {
            return ColorUtil.replAlpha(ColorUtil.client(), (var1 ? 0.75F : 0.85F) * alpha);
        } else {
            return var1
                ? ColorUtil.overCol(ColorUtil.getColor(255, 0.14F * alpha), ColorUtil.getColor(255, 0.28F * alpha), progress)
                : ColorUtil.overCol(ColorUtil.getColor(24, 24, 28, alpha), ColorUtil.getColor(36, 36, 42, alpha), progress);
        }
    }

    public static int pillBg(boolean var0, float progress, float alpha, boolean var3) {
        if (var0) {
            return ColorUtil.replAlpha(ColorUtil.client(), (var3 ? 0.45F : 0.38F) * alpha);
        } else if (var3 && isMirageGlass()) {
            return ColorUtil.overCol(ColorUtil.getColor(10, 12, 18, 0.22F * alpha), ColorUtil.getColor(14, 16, 24, 0.32F * alpha), progress);
        } else {
            return var3
                ? ColorUtil.overCol(ColorUtil.getColor(10, 10, 12, 0.38F * alpha), ColorUtil.getColor(16, 16, 20, 0.48F * alpha), progress)
                : ColorUtil.overCol(ColorUtil.getColor(0, alpha), ColorUtil.getColor(14, alpha), progress);
        }
    }

    public static int pillBorder(boolean var0, float progress, float var2, boolean var3) {
        if (var3 && !hasGlassOutline()) {
            return 0;
        } else if (var0) {
            return ColorUtil.replAlpha(ColorUtil.client(), 0.85F * var2);
        } else {
            return var3
                ? ColorUtil.overCol(ColorUtil.getColor(255, 0.14F * var2), ColorUtil.getColor(255, 0.32F * var2), progress)
                : ColorUtil.overCol(ColorUtil.getColor(255, 0.05F * var2), ColorUtil.getColor(255, 0.12F * var2), progress);
        }
    }

    public static int controlBg(float alpha, boolean var1, float progress) {
        if (var1 && isMirageGlass()) {
            return ColorUtil.overCol(ColorUtil.getColor(8, 10, 16, 0.34F * alpha), ColorUtil.getColor(12, 14, 22, 0.44F * alpha), progress);
        } else {
            return var1
                ? ColorUtil.overCol(ColorUtil.getColor(6, 6, 8, 0.58F * alpha), ColorUtil.getColor(12, 12, 15, 0.68F * alpha), progress)
                : ColorUtil.overCol(ColorUtil.getColor(0, 0, 0, alpha), ColorUtil.getColor(8, 8, 8, alpha), progress);
        }
    }

    public static int textBright(float alpha, boolean isGlass) {
        return ColorUtil.getColor(255, alpha);
    }

    public static boolean hasGlassOutline() {
        return true;
    }

    public static boolean isSmokeGlass() {
        return true;
    }

    public static boolean themed() {
        ClickGui clickGui = clickGui();
        return clickGui == null || clickGui.effect.getValue("Theme background");
    }
}
