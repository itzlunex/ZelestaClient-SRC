package zelesta.hud.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.anim.Spring;
import zelesta.topka.other.theme.ThemeColors;

@Environment(EnvType.CLIENT)
public final class Paint {
    private static final long LAST_TIME = System.nanoTime();
    public static float cornerShape = 2.6F;
    public static float cornerScale = 1.0F;
    public static float blurSpread = 1.6F;
    public static float lightAngle = 238.0F;
    public static int positive = -13577896;
    public static int warning = -24822;
    public static int danger = -47814;
    public static int neutral = -7434605;
    private static GlassMaterial dark = GlassMaterial.dark();
    private static GlassMaterial dark2 = GlassMaterial.dark();
    private static final Spring SPRING = new Spring(1.0, 0.5, 1.0);

    private Paint() {
    }

    public static float startTime() {
        return (float)(System.nanoTime() - LAST_TIME) / 1.0E9F;
    }

    public static int gradientEnd() {
        return ThemeColors.getColor2();
    }

    public static GlassMaterial glass() {
        float clamped = Math.clamp(SPRING.getFloat(), 0.0F, 1.0F);
        return clamped >= 1.0F ? dark2 : GlassMaterial.lerp(dark, dark2, clamped);
    }

    public static boolean gradient(int color) {
        return ThemeColors.staticGradient() && color == ThemeColors.getColor1();
    }

    public static int accent() {
        return ThemeColors.getMode() == ThemeColors.Mode.TWO_COLORS && !ThemeColors.staticGradient() ? ThemeColors.currentAccent() : ThemeColors.primary();
    }

    public static float lightX() {
        return (float)Math.cos(Math.toRadians((double)lightAngle));
    }

    public static void setGlass(GlassMaterial dark3, boolean var1) {
        dark = var1 ? glass() : dark3;
        dark2 = dark3;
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
