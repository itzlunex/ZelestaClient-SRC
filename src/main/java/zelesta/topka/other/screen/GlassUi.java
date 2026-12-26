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

    public static void requestSmokeGlass(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        GlassBlurRenderer.requestGlass(var0, var1, var2, var3, var4, var5, var6, var7, 40.0F, var8, 0.0F, 0.09803922F, 0.09803922F, 0.10980392F, 0.88F);
    }

    public static void requestSmokeGlass(float var0, float var1, float var2, float var3, float var4, float var5, float var6) {
        GlassBlurRenderer.requestGlass(var0, var1, var2, var3, var4, 40.0F, var5, var6, 0.09803922F, 0.09803922F, 0.10980392F, 0.88F);
    }

    public static boolean isLiquidGlass() {
        return false;
    }

    public static int panelBorder(float var0, boolean var1) {
        if (var1) {
            if (!hasGlassOutline()) {
                return 0;
            } else {
                return isSmokeGlass() ? ColorUtil.getColor(255, 0.08F * var0) : ColorUtil.replAlpha(ColorUtil.client(), 0.35F * var0);
            }
        } else {
            return ColorUtil.getColor(20, 20, 24, var0);
        }
    }

    public static boolean isMirageGlass() {
        return false;
    }

    public static boolean isTintGlass() {
        return false;
    }

    public static void drawSmokeGlass(float var0, float var1, float var2, float var3, float var4, float var5) {
        if (onPanel()) {
            Draw.rect(var0, var1, var2, var3, ColorUtil.getColor(8, 8, 10, var5), var4);
        } else {
            GlassBlurRenderer.requestOverlayGlass(var0, var1, var2, var3, var4, 40.0F, var5, 0.0F, 0.09803922F, 0.09803922F, 0.10980392F, 0.84F);
            GlassBlurRenderer.flush();
        }

        int l = ColorUtil.getColor(255, 0.045F * var5);
        int j = ColorUtil.getColor(255, 0.018F * var5);
        int k = ColorUtil.getColor(0, 0.0F);
        Draw.gradientRect(var0, var1, var2, var3, new int[]{l, j, k, k}, var4);
        if (hasGlassOutline()) {
            Draw.outline(var0, var1, var2, var3, 0.5F, ColorUtil.getColor(255, 0.16F * var5), var4);
        }
    }

    public static int textPrimary(float var0, boolean var1) {
        return ColorUtil.getColor(255, var0);
    }

    public static int textSecondary(float var0, boolean var1) {
        return ColorUtil.getColor(var1 ? 230 : 215, (var1 ? 0.75F : 0.72F) * var0);
    }

    public static int controlBorder(float var0, boolean var1, float var2) {
        if (var1 && !hasGlassOutline()) {
            return 0;
        } else {
            return var1
                ? ColorUtil.overCol(ColorUtil.getColor(255, 0.18F * var0), ColorUtil.getColor(255, 0.38F * var0), var2)
                : ColorUtil.overCol(ColorUtil.getColor(22, 22, 26, var0), ColorUtil.getColor(32, 32, 38, var0), var2);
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

    public static int panelBg(float var0, boolean var1) {
        return var1 ? ColorUtil.getColor(7, 7, 9, 0.6F * var0) : ColorUtil.getColor(0, 0, 0, var0);
    }

    public static int cardBg(float var0, boolean var1, float var2) {
        if (var1 && isMirageGlass()) {
            return ColorUtil.overCol(ColorUtil.getColor(10, 12, 18, 0.3F * var0), ColorUtil.getColor(14, 16, 24, 0.38F * var0), var2);
        } else {
            return var1
                ? ColorUtil.overCol(ColorUtil.getColor(7, 7, 9, 0.55F * var0), ColorUtil.getColor(13, 13, 16, 0.65F * var0), var2)
                : ColorUtil.overCol(ColorUtil.getColor(0, 0, 0, var0), ColorUtil.getColor(8, 8, 8, var0), var2);
        }
    }

    public static boolean onPanel() {
        return false;
    }

    public static int cardBorder(float var0, boolean var1, boolean var2, float var3) {
        if (var1 && !hasGlassOutline()) {
            return 0;
        } else if (var2) {
            return ColorUtil.replAlpha(ColorUtil.client(), (var1 ? 0.75F : 0.85F) * var0);
        } else {
            return var1
                ? ColorUtil.overCol(ColorUtil.getColor(255, 0.14F * var0), ColorUtil.getColor(255, 0.28F * var0), var3)
                : ColorUtil.overCol(ColorUtil.getColor(24, 24, 28, var0), ColorUtil.getColor(36, 36, 42, var0), var3);
        }
    }

    public static int pillBg(boolean var0, float var1, float var2, boolean var3) {
        if (var0) {
            return ColorUtil.replAlpha(ColorUtil.client(), (var3 ? 0.45F : 0.38F) * var2);
        } else if (var3 && isMirageGlass()) {
            return ColorUtil.overCol(ColorUtil.getColor(10, 12, 18, 0.22F * var2), ColorUtil.getColor(14, 16, 24, 0.32F * var2), var1);
        } else {
            return var3
                ? ColorUtil.overCol(ColorUtil.getColor(10, 10, 12, 0.38F * var2), ColorUtil.getColor(16, 16, 20, 0.48F * var2), var1)
                : ColorUtil.overCol(ColorUtil.getColor(0, var2), ColorUtil.getColor(14, var2), var1);
        }
    }

    public static int pillBorder(boolean var0, float var1, float var2, boolean var3) {
        if (var3 && !hasGlassOutline()) {
            return 0;
        } else if (var0) {
            return ColorUtil.replAlpha(ColorUtil.client(), 0.85F * var2);
        } else {
            return var3
                ? ColorUtil.overCol(ColorUtil.getColor(255, 0.14F * var2), ColorUtil.getColor(255, 0.32F * var2), var1)
                : ColorUtil.overCol(ColorUtil.getColor(255, 0.05F * var2), ColorUtil.getColor(255, 0.12F * var2), var1);
        }
    }

    public static int controlBg(float var0, boolean var1, float var2) {
        if (var1 && isMirageGlass()) {
            return ColorUtil.overCol(ColorUtil.getColor(8, 10, 16, 0.34F * var0), ColorUtil.getColor(12, 14, 22, 0.44F * var0), var2);
        } else {
            return var1
                ? ColorUtil.overCol(ColorUtil.getColor(6, 6, 8, 0.58F * var0), ColorUtil.getColor(12, 12, 15, 0.68F * var0), var2)
                : ColorUtil.overCol(ColorUtil.getColor(0, 0, 0, var0), ColorUtil.getColor(8, 8, 8, var0), var2);
        }
    }

    public static int textBright(float var0, boolean var1) {
        return ColorUtil.getColor(255, var0);
    }

    public static boolean hasGlassOutline() {
        return true;
    }

    public static boolean isSmokeGlass() {
        return true;
    }

    public static boolean themed() {
        ClickGui clickgui = clickGui();
        return clickgui == null || clickgui.effect.getValue("Theme background");
    }
}
