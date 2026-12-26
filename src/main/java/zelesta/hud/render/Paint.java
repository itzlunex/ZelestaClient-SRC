package zelesta.hud.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.anim.Spring;
import zelesta.topka.other.theme.ThemeColors;

@Environment(EnvType.CLIENT)
public final class Paint {
    private static final long LONG_VALUE = System.nanoTime();
    public static float cornerShape = 2.6F;
    public static float cornerScale = 1.0F;
    public static float blurSpread = 1.6F;
    public static float lightAngle = 238.0F;
    public static int positive = -13577896;
    public static int warning = -24822;
    public static int danger = -47814;
    public static int neutral = -7434605;
    private static GlassMaterial glassMaterial = GlassMaterial.dark();
    private static GlassMaterial glassMaterial2 = GlassMaterial.dark();
    private static final Spring SPRING = new Spring(1.0, 0.5, 1.0);

    private Paint() {
    }

    public static float startTime() {
        return (float)(System.nanoTime() - LONG_VALUE) / 1.0E9F;
    }

    public static int gradientEnd() {
        return ThemeColors.getColor2();
    }

    public static GlassMaterial glass() {
        float f = Math.clamp(SPRING.getFloat(), 0.0F, 1.0F);
        return f >= 1.0F ? glassMaterial2 : GlassMaterial.lerp(glassMaterial, glassMaterial2, f);
    }

    public static boolean gradient(int var0) {
        return ThemeColors.staticGradient() && var0 == ThemeColors.getColor1();
    }

    public static int accent() {
        return ThemeColors.getMode() == ThemeColors.Mode.TWO_COLORS && !ThemeColors.staticGradient() ? ThemeColors.currentAccent() : ThemeColors.primary();
    }

    public static float lightX() {
        return (float)Math.cos(Math.toRadians((double)lightAngle));
    }

    public static void setGlass(GlassMaterial var0, boolean var1) {
        glassMaterial = var1 ? glass() : var0;
        glassMaterial2 = var0;
        SPRING.snap(var1 ? 0.0 : 1.0);
        SPRING.setOwner(1.0);
    }

    public static float lightY() {
        return (float)Math.sin(Math.toRadians((double)lightAngle));
    }

    public static int accent2() {
        return ThemeColors.secondary();
    }

    public static int accent3() {
        return ThemeColors.primary();
    }
}
