package zelesta.hud.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class HudColors {
    private HudColors() {
    }

    public static int argb(int alpha, int var1, int var2, int var3) {
        return (alpha & 0xFF) << 24 | (var1 & 0xFF) << 16 | (var2 & 0xFF) << 8 | var3 & 0xFF;
    }

    public static int lerp(int from, int to, float progress) {
        return argb(
            Math.round((float)getAlpha(from) + (float)(getAlpha(to) - getAlpha(from)) * progress),
            Math.round((float)getRed(from) + (float)(getRed(to) - getRed(from)) * progress),
            Math.round((float)getGreen(from) + (float)(getGreen(to) - getGreen(from)) * progress),
            Math.round((float)getBlue(from) + (float)(getBlue(to) - getBlue(from)) * progress)
        );
    }

    public static float[] toOklab(int var0) {
        double d0 = srgbToLinear((double)getRed(var0) / 255.0);
        double d1 = srgbToLinear((double)getGreen(var0) / 255.0);
        double d2 = srgbToLinear((double)getBlue(var0) / 255.0);
        double d3 = Math.cbrt(0.4122214708 * d0 + 0.5363325363 * d1 + 0.0514459929 * d2);
        double d4 = Math.cbrt(0.2119034982 * d0 + 0.6806995451 * d1 + 0.1073969566 * d2);
        double d5 = Math.cbrt(0.0883024619 * d0 + 0.2817188376 * d1 + 0.6299787005 * d2);
        return new float[]{
            (float)(0.2104542553 * d3 + 0.793617785 * d4 - 0.0040720468 * d5),
            (float)(1.9779984951 * d3 - 2.428592205 * d4 + 0.4505937099 * d5),
            (float)(0.0259040371 * d3 + 0.7827717662 * d4 - 0.808675766 * d5)
        };
    }

    public static int getBlue(int specularColor) {
        return specularColor & 0xFF;
    }

    public static int fade(int color, float alpha) {
        return withAlpha(color, Math.round((float)getAlpha(color) * alpha));
    }

    public static int getRed(int specularColor) {
        return specularColor >> 16 & 0xFF;
    }

    public static int getGreen(int specularColor) {
        return specularColor >> 8 & 0xFF;
    }

    public static float[] toHsb(int getColor) {
        float f = (float)getRed(getColor) / 255.0F;
        float f1 = (float)getGreen(getColor) / 255.0F;
        float f2 = (float)getBlue(getColor) / 255.0F;
        float f3 = Math.max(f, Math.max(f1, f2));
        float f4 = Math.min(f, Math.min(f1, f2));
        float f5 = f3 - f4;
        float f6 = 0.0F;
        if (f5 > 0.0F) {
            if (f3 == f) {
                f6 = (f1 - f2) / f5 % 6.0F;
            } else if (f3 == f1) {
                f6 = (f2 - f) / f5 + 2.0F;
            } else {
                f6 = (f - f1) / f5 + 4.0F;
            }

            f6 /= 6.0F;
            if (f6 < 0.0F) {
                f6++;
            }
        }

        return new float[]{f6, f3 == 0.0F ? 0.0F : f5 / f3, f3};
    }

    private static double srgbToLinear(double var0) {
        return var0 <= 0.04045 ? var0 / 12.92 : Math.pow((var0 + 0.055) / 1.055, 2.4);
    }

    public static int withAlpha(int color, int alpha) {
        return Math.clamp((long)alpha, 0, 255) << 24 | color & 16777215;
    }

    public static int hsb(float var0, float var1, float var2, int alpha) {
        float f = (var0 - (float)Math.floor((double)var0)) * 6.0F;
        int i = (int)f;
        float f1 = f - (float)i;
        float f2 = var2 * (1.0F - var1);
        float f3 = var2 * (1.0F - var1 * f1);
        float f4 = var2 * (1.0F - var1 * (1.0F - f1));
        float f5;
        float f6;
        float f7;
        switch (i) {
            case 0:
                f5 = var2;
                f6 = f4;
                f7 = f2;
                break;
            case 1:
                f5 = f3;
                f6 = var2;
                f7 = f2;
                break;
            case 2:
                f5 = f2;
                f6 = var2;
                f7 = f4;
                break;
            case 3:
                f5 = f2;
                f6 = f3;
                f7 = var2;
                break;
            case 4:
                f5 = f4;
                f6 = f2;
                f7 = var2;
                break;
            default:
                f5 = var2;
                f6 = f2;
                f7 = f3;
        }

        return argb(alpha, Math.round(f5 * 255.0F), Math.round(f6 * 255.0F), Math.round(f7 * 255.0F));
    }

    public static int getAlpha(int var0) {
        return var0 >>> 24;
    }
}
