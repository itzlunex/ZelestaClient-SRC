package zelesta.topka.other.utils.render;

import com.google.gson.JsonElement;
import it.unimi.dsi.fastutil.chars.Char2IntArrayMap;
import java.awt.Color;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.DelayQueue;
import java.util.concurrent.Delayed;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;
import zelesta.topka.other.manager.Theme;
import zelesta.topka.other.screen.clickgui.ClickGuiScreen;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.theme.ThemeColors;
import zelesta.topka.other.utils.math.Interpolator;

@Environment(EnvType.CLIENT)
public final class ColorUtil {
    private static final long LONG_VALUE = 60000L;
    private static final ConcurrentHashMap<ColorUtil.Key, ColorUtil.Inner_gh> CONCURRENT_HASH_MAP = new ConcurrentHashMap<>();
    private static final ScheduledExecutorService SCHEDULED_EXECUTOR_SERVICE = Executors.newScheduledThreadPool(1);
    private static final DelayQueue<ColorUtil.Inner_gh> DELAY_QUEUE = new DelayQueue<>();
    public static Char2IntArrayMap colorCodes = new Char2IntArrayMap() {
        {
            this.put('0', 0);
            this.put('1', 170);
            this.put('2', 43520);
            this.put('3', 43690);
            this.put('4', 11141120);
            this.put('5', 11141290);
            this.put('6', 16755200);
            this.put('7', 11184810);
            this.put('8', 5592405);
            this.put('9', 5592575);
            this.put('A', 5635925);
            this.put('B', 5636095);
            this.put('C', 16733525);
            this.put('D', 16733695);
            this.put('E', 16777045);
            this.put('F', 16777215);
        }
    };
    public static final Pattern FORMATTING_CODE_PATTERN = Pattern.compile("(?i)§[0-9a-f-or]");
    public static final int RED = getColor(255, 0, 0);
    public static final int GREEN = getColor(0, 255, 0);
    public static final int BLUE = getColor(0, 0, 255);
    public static final int YELLOW = getColor(255, 255, 0);
    public static final int WHITE = getColor(255);
    public static final int BLACK = getColor(0);

    private ColorUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static String hex(int color2) {
        return color2 >>> 24 == 255 ? String.format("#%06X", color2 & 16777215) : String.format("#%08X", color2);
    }

    public static int red(int color) {
        return color >> 16 & 0xFF;
    }

    public static float[] normalize(Color color) {
        return new float[]{(float)color.getRed() / 255.0F, (float)color.getGreen() / 255.0F, (float)color.getBlue() / 255.0F, (float)color.getAlpha() / 255.0F};
    }

    public static float[] normalize(int var0) {
        int[] aint = unpack(var0);
        return new float[]{(float)aint[0] / 255.0F, (float)aint[1] / 255.0F, (float)aint[2] / 255.0F, (float)aint[3] / 255.0F};
    }

    public static int client() {
        return client(0L);
    }

    public static int client(long var0) {
        return ThemeColors.visualAccentAt(var0);
    }

    public static int alpha(int color) {
        return color >> 24 & 0xFF;
    }

    public static void shutdownCacheCleaner() {
        SCHEDULED_EXECUTOR_SERVICE.shutdown();
    }

    public static int interpolate(int color, int color2, double inverseOutput) {
        inverseOutput = (double)((float)MathHelper.clamp(inverseOutput, 0.0, 1.0));
        return getColorRaw(
            Interpolator.lerp(red(color), red(color2), inverseOutput),
            Interpolator.lerp(green(color), green(color2), inverseOutput),
            Interpolator.lerp(blue(color), blue(color2), inverseOutput),
            Interpolator.lerp(alpha(color), alpha(color2), inverseOutput)
        );
    }

    public static int green(int color) {
        return color >> 8 & 0xFF;
    }

    public static int blue(int color) {
        return color & 0xFF;
    }

    public static int[] unpack(int var0) {
        return new int[]{var0 >> 16 & 0xFF, var0 >> 8 & 0xFF, var0 & 0xFF, var0 >> 24 & 0xFF};
    }

    public static int interpolateColorsBackAndForth(int var0, int var1, int color1, int color2, boolean var4) {
        int i = (int)((System.currentTimeMillis() / (long)var0 + (long)var1) % 360L);
        i = (i >= 180 ? 360 - i : i) * 2;
        return interpolateColor(color1, color2, (float)i / 360.0F, var4);
    }

    public static String removeFormatting(String text) {
        return text != null && !text.isEmpty() ? FORMATTING_CODE_PATTERN.matcher(text).replaceAll("") : null;
    }

    public static int getGlobalRainbow(float rainbowSpeed, long var1) {
        float f = (float)Math.floorMod(System.currentTimeMillis() + var1, 20000L) / 20000.0F * 4.0F * rainbowSpeed % 1.0F;
        return Color.HSBtoRGB(f, 1.0F, 1.0F);
    }

    public static int getGlobalRainbow(float rainbowSpeed) {
        return getGlobalRainbow(rainbowSpeed, 0L);
    }

    public static int getHealthColor(float var0, float var1) {
        float clamped = MathHelper.clamp(var0 / var1, 0.0F, 1.0F);
        return clamped <= 0.5F
            ? interpolateColor2(new Color(255, 0, 0).getRGB(), new Color(255, 255, 0).getRGB(), clamped / 0.5F)
            : interpolateColor2(new Color(255, 255, 0).getRGB(), new Color(0, 255, 0).getRGB(), (clamped - 0.5F) / 0.5F);
    }

    public static int interpolateColor(int from, int to, float progress) {
        progress = Math.min(1.0F, Math.max(0.0F, progress));
        int i = from >> 24 & 0xFF;
        int j = from >> 16 & 0xFF;
        int k = from >> 8 & 0xFF;
        int l = from & 0xFF;
        int i1 = to >> 24 & 0xFF;
        int j1 = to >> 16 & 0xFF;
        int k1 = to >> 8 & 0xFF;
        int l1 = to & 0xFF;
        int i2 = (int)((float)i + (float)(i1 - i) * progress);
        int j2 = (int)((float)j + (float)(j1 - j) * progress);
        int k2 = (int)((float)k + (float)(k1 - k) * progress);
        int l2 = (int)((float)l + (float)(l1 - l) * progress);
        return i2 << 24 | j2 << 16 | k2 << 8 | l2;
    }

    public static int interpolateColor(int color1, int color2, float var2, boolean var3) {
        var2 = Math.min(1.0F, Math.max(0.0F, var2));
        Color color = new Color(color1, true);
        Color color3 = new Color(color2, true);
        return new Color(
                (int)((float)color.getRed() + (float)(color3.getRed() - color.getRed()) * var2),
                (int)((float)color.getGreen() + (float)(color3.getGreen() - color.getGreen()) * var2),
                (int)((float)color.getBlue() + (float)(color3.getBlue() - color.getBlue()) * var2),
                (int)((float)color.getAlpha() + (float)(color3.getAlpha() - color.getAlpha()) * var2)
            )
            .getRGB();
    }

    public static int[] genGradientForText(int from, int to, int var2) {
        int[] aint = new int[var2];

        for (int i = 0; i < var2; i++) {
            float progress = (float)i / (float)(var2 - 1);
            aint[i] = overCol(from, to, progress);
        }

        return aint;
    }

    public static int getClientColor1(int colorIndex) {
        return GlassTheme.getVisualColor();
    }

    public static int getRectColor(float alpha) {
        return replAlpha(GlassTheme.getBackgroundColor(), alpha);
    }

    public static int interpolateColor2(int rgb, int rgb2, float var2) {
        var2 = MathHelper.clamp(var2, 0.0F, 1.0F);
        Color color = new Color(rgb, true);
        Color color2 = new Color(rgb2, true);
        int i = (int)((float)color.getRed() + (float)(color2.getRed() - color.getRed()) * var2);
        int j = (int)((float)color.getGreen() + (float)(color2.getGreen() - color.getGreen()) * var2);
        int k = (int)((float)color.getBlue() + (float)(color2.getBlue() - color.getBlue()) * var2);
        int l = (int)((float)color.getAlpha() + (float)(color2.getAlpha() - color.getAlpha()) * var2);
        return new Color(i, j, k, l).getRGB();
    }

    public static int applyOpacity(int var0, float var1) {
        int i = var0 >> 24 & 0xFF;
        int j = (int)((float)i * var1);
        j = Math.max(0, Math.min(255, j));
        return var0 & 16777215 | j << 24;
    }

    public static int getColorRaw(float red, float green, float blue, float alpha) {
        return MathHelper.clamp(Math.round(alpha), 0, 255) << 24
            | MathHelper.clamp(Math.round(red), 0, 255) << 16
            | MathHelper.clamp(Math.round(green), 0, 255) << 8
            | MathHelper.clamp(Math.round(blue), 0, 255);
    }

    public static int getColorRaw(int red, int green, int blue, int alpha) {
        return MathHelper.clamp(alpha, 0, 255) << 24
            | MathHelper.clamp(red, 0, 255) << 16
            | MathHelper.clamp(green, 0, 255) << 8
            | MathHelper.clamp(blue, 0, 255);
    }

    public static Color TwoColoreffect(Color color, Color color2, double var2) {
        float clamped = MathHelper.clamp((float)Math.sin((Math.PI * 6) * (var2 / 4.0 % 1.0)) / 2.0F + 0.5F, 0.0F, 1.0F);
        return new Color(
            MathHelper.lerp((float)color.getRed() / 255.0F, (float)color2.getRed() / 255.0F, clamped),
            MathHelper.lerp((float)color.getGreen() / 255.0F, (float)color2.getGreen() / 255.0F, clamped),
            MathHelper.lerp((float)color.getBlue() / 255.0F, (float)color2.getBlue() / 255.0F, clamped),
            MathHelper.lerp((float)color.getAlpha() / 255.0F, (float)color2.getAlpha() / 255.0F, clamped)
        );
    }

    public static int interpolateInt(int var0, int var1, double var2) {
        return interpolateD((double)var0, (double)var1, (double)((float)var2)).intValue();
    }

    public static Double interpolateD(double var0, double var2, double var4) {
        return var0 + (var2 - var0) * var4;
    }

    public static int fadeBetween(int var0, int var1, float var2) {
        var2 = clamp01(var2);
        int i = var0 >> 24 & 0xFF;
        int j = var0 >> 16 & 0xFF;
        int k = var0 >> 8 & 0xFF;
        int l = var0 & 0xFF;
        int i1 = var1 >> 24 & 0xFF;
        int j1 = var1 >> 16 & 0xFF;
        int k1 = var1 >> 8 & 0xFF;
        int l1 = var1 & 0xFF;
        int i2 = (int)((float)i + (float)(i1 - i) * var2);
        int j2 = (int)((float)j + (float)(j1 - j) * var2);
        int k2 = (int)((float)k + (float)(k1 - k) * var2);
        int l2 = (int)((float)l + (float)(l1 - l) * var2);
        return (i2 & 0xFF) << 24 | (j2 & 0xFF) << 16 | (k2 & 0xFF) << 8 | l2 & 0xFF;
    }

    public static int fadeBetween(float var0, int var1, int var2, int var3) {
        long i = System.currentTimeMillis() + (long)var1;
        double d0 = (Math.sin((double)i * 0.001 * (double)var0) + 1.0) / 2.0;
        int j = var2 >> 16 & 0xFF;
        int k = var2 >> 8 & 0xFF;
        int l = var2 & 0xFF;
        int i1 = var3 >> 16 & 0xFF;
        int j1 = var3 >> 8 & 0xFF;
        int k1 = var3 & 0xFF;
        int l1 = (int)((double)j + (double)(i1 - j) * d0);
        int i2 = (int)((double)k + (double)(j1 - k) * d0);
        int j2 = (int)((double)l + (double)(k1 - l) * d0);
        return l1 << 16 | i2 << 8 | j2;
    }

    public static int getClientColor(int var0) {
        return GlassTheme.getHudColor();
    }

    public static int getColorRectMain(float alpha) {
        return replAlpha(getClientColor(1), alpha);
    }

    private static int interpolateHue(int var0, int var1, float var2) {
        float[] afloat = Color.RGBtoHSB(var0 >> 16 & 0xFF, var0 >> 8 & 0xFF, var0 & 0xFF, null);
        float[] afloat1 = Color.RGBtoHSB(var1 >> 16 & 0xFF, var1 >> 8 & 0xFF, var1 & 0xFF, null);
        float halfInverseCos = (float)(1.0 - Math.cos((double)var2 * Math.PI)) / 2.0F;
        float f1 = interpolateHueValue(afloat[0], afloat1[0], halfInverseCos);
        float f2 = interpolateHueValue(afloat[1], afloat1[1], halfInverseCos);
        float f3 = interpolateHueValue(afloat[2], afloat1[2], halfInverseCos);
        return Color.HSBtoRGB(f1, f2, f3);
    }

    public static int replAlpha(int color, float alpha) {
        return getColorRaw(red(color), green(color), blue(color), Math.round(alpha * 255.0F));
    }

    public static int replAlpha(int color, int alpha) {
        return getColorRaw(red(color), green(color), blue(color), alpha);
    }

    public static int fade(int var0, int colorIndex, int clientColor1, int to) {
        int i = (int)((System.currentTimeMillis() / (long)var0 + (long)colorIndex) % 360L);
        i = i >= 180 ? 360 - i : i;
        return overCol(clientColor1, to, (float)i / 180.0F);
    }

    public static int fade(int colorIndex) {
        return fade(10, colorIndex, getClientColor1(colorIndex), multBright(getClientColor1(colorIndex), 0.75F));
    }

    private static Theme selectedTheme() {
        return ClickGuiScreen.selectedTheme != null ? ClickGuiScreen.selectedTheme : Theme.NIGHT;
    }

    public static int overCol(int from, int to) {
        return overCol(from, to, 0.5F);
    }

    public static int overCol(int from, int to, float progress) {
        float progress2 = MathHelper.clamp(progress, 0.0F, 1.0F);
        return getColorRaw(
            Interpolator.lerp(red(from), red(to), (double)progress2),
            Interpolator.lerp(green(from), green(to), (double)progress2),
            Interpolator.lerp(blue(from), blue(to), (double)progress2),
            Interpolator.lerp(alpha(from), alpha(to), (double)progress2)
        );
    }

    public static int gradient(int var0, int var1, int var2, int var3, int var4, int var5, int var6) {
        double d0 = (double)((System.currentTimeMillis() + (long)var5 * 50L) % (long)var6);
        float f = (float)(d0 / (double)var6);
        int i;
        int j;
        float f1;
        if (f < 0.2F) {
            i = var0;
            j = var1;
            f1 = f / 0.2F;
        } else if (f < 0.4F) {
            i = var1;
            j = var2;
            f1 = (f - 0.2F) / 0.2F;
        } else if (f < 0.6F) {
            i = var2;
            j = var3;
            f1 = (f - 0.4F) / 0.2F;
        } else if (f < 0.8F) {
            i = var3;
            j = var4;
            f1 = (f - 0.6F) / 0.2F;
        } else {
            i = var4;
            j = var0;
            f1 = (f - 0.8F) / 0.2F;
        }

        return interpolateHue(i, j, f1);
    }

    public static int gradient(int green, int green2, int var2, int var3) {
        int i = (int)((System.currentTimeMillis() / (long)var3 + (long)var2) % 360L);
        i = (i > 180 ? 360 - i : i) + 180;
        int j = interpolate(green, green2, (double)MathHelper.clamp((float)i / 180.0F - 1.0F, 0.0F, 1.0F));
        float[] afloat = rgba(j);
        float[] afloat1 = Color.RGBtoHSB((int)(afloat[0] * 255.0F), (int)(afloat[1] * 255.0F), (int)(afloat[2] * 255.0F), null);
        afloat1[1] *= 1.5F;
        afloat1[1] = Math.min(afloat1[1], 1.0F);
        return Color.HSBtoRGB(afloat1[0], afloat1[1], afloat1[2]);
    }

    public static int gradient(int color, int color2, int color3, int var3, int var4) {
        float f = ((float)System.currentTimeMillis() / (float)var4 + (float)var3) % 360.0F / 360.0F;
        int i;
        if (f < 0.5F) {
            i = interpolate(color, color2, (double)(f * 2.0F));
        } else {
            i = interpolate(color2, color3, (double)((f - 0.5F) * 2.0F));
        }

        float[] afloat = rgba(i);
        float[] afloat1 = Color.RGBtoHSB((int)(afloat[0] * 255.0F), (int)(afloat[1] * 255.0F), (int)(afloat[2] * 255.0F), null);
        afloat1[1] *= 1.5F;
        afloat1[1] = Math.min(afloat1[1], 1.0F);
        return Color.HSBtoRGB(afloat1[0], afloat1[1], afloat1[2]);
    }

    public static int getColor2(int var0, int var1, int var2, int var3) {
        int i = 0;
        i |= var3 << 24;
        i |= var0 << 16;
        i |= var1 << 8;
        int j;
        return j = i | var2;
    }

    public static int skyRainbow(int var0, int var1) {
        double d0 = (double)((int)((System.currentTimeMillis() / (long)var0 + (long)var1) % 360L));
        double d1;
        return Color.getHSBColor((d1 = d0 % 360.0) / 360.0 < 0.5 ? -((float)(d1 / 360.0)) : (float)(d1 / 360.0), 0.5F, 1.0F).hashCode();
    }

    public static float[] rgba(int var0) {
        return new float[]{
            (float)(var0 >> 16 & 0xFF) / 255.0F, (float)(var0 >> 8 & 0xFF) / 255.0F, (float)(var0 & 0xFF) / 255.0F, (float)(var0 >> 24 & 0xFF) / 255.0F
        };
    }

    public static float greenf(int color) {
        return (float)green(color) / 255.0F;
    }

    private static float clamp01(float var0) {
        if (var0 < 0.0F) {
            return 0.0F;
        } else {
            return var0 > 1.0F ? 1.0F : var0;
        }
    }

    public static float redf(int color) {
        return (float)red(color) / 255.0F;
    }

    public static float[] getRGBAf(int color) {
        return new float[]{redf(color), greenf(color), bluef(color), alphaf(color)};
    }

    public static int multAlpha(int color, float factor) {
        return getColorRaw(red(color), green(color), blue(color), Math.round((float)alpha(color) * factor));
    }

    public static int swapAlpha(int var0, float var1) {
        int i = var0 >> 16 & 0xFF;
        int j = var0 >> 8 & 0xFF;
        int k = var0 & 0xFF;
        return getColor2(i, j, k, (int)var1);
    }

    public static int reAlphaInt(int color, int alpha) {
        return MathHelper.clamp(alpha, 0, 255) << 24 | color & 16777215;
    }

    public static int[] getRGB(int color) {
        return new int[]{red(color), green(color), blue(color)};
    }

    public static int getColor(int red, int green, int blue) {
        return getColor(red, green, blue, 255);
    }

    public static int getColor(int red, int green, int blue, int alpha) {
        ColorUtil.Key key = new ColorUtil.Key(red, green, blue, alpha);
        ColorUtil.Inner_gh ifAbsent = CONCURRENT_HASH_MAP.computeIfAbsent(key, key2 -> {
            ColorUtil.Inner_gh inner = new ColorUtil.Inner_gh(key2, packColor(red, green, blue, alpha), 60000L);
            DELAY_QUEUE.offer(inner);
            return inner;
        });
        return ifAbsent.getColor();
    }

    public static int getColor(int gray, float alpha) {
        return getColor(gray, Math.round(alpha * 255.0F));
    }

    public static int getColor(int var0) {
        return getColor(var0, var0, var0);
    }

    public static int getColor(int gray, int alpha) {
        return getColor(gray, gray, gray, alpha);
    }

    public static int getColor(float red, float green, float blue) {
        return getColor(red, green, blue, 1.0F);
    }

    public static int getColor(int red, int green, int blue, float alpha) {
        return getColor(red, green, blue, Math.round(alpha * 255.0F));
    }

    public static int getColor(float red, float green, float blue, float alpha) {
        return getColor(Math.round(red * 255.0F), Math.round(green * 255.0F), Math.round(blue * 255.0F), Math.round(alpha * 255.0F));
    }

    public static int multRed(int color, float var1) {
        return getColorRaw(red(color), Math.min(255, Math.round((float)green(color) / var1)), Math.min(255, Math.round((float)blue(color) / var1)), alpha(color));
    }

    public static int[] rgbas(int var0) {
        return new int[]{
            (int)((float)(var0 >> 16 & 0xFF) / 255.0F),
            (int)((float)(var0 >> 8 & 0xFF) / 255.0F),
            (int)((float)(var0 & 0xFF) / 255.0F),
            (int)((float)(var0 >> 24 & 0xFF) / 255.0F)
        };
    }

    public static float bluef(int color) {
        return (float)blue(color) / 255.0F;
    }

    public static int[] solid8(int var0) {
        return new int[]{var0, var0, var0, var0, var0, var0, var0, var0};
    }

    public static float alphaf(int color) {
        return (float)alpha(color) / 255.0F;
    }

    public static int parseColor(JsonElement jsonElement) {
        if (jsonElement.isJsonPrimitive() && jsonElement.getAsJsonPrimitive().isString()) {
            String s = jsonElement.getAsString().trim();
            if (s.startsWith("#")) {
                long i = Long.parseLong(s.substring(1), 16);
                return s.length() <= 7 ? (int)(i | 4278190080L) : (int)i;
            }
        }

        return jsonElement.getAsInt();
    }

    public static int[] getRGBA(int color) {
        return new int[]{red(color), green(color), blue(color), alpha(color)};
    }

    public static float[] getRGBf(int color) {
        return new float[]{redf(color), greenf(color), bluef(color)};
    }

    public static int[] solid(int color) {
        return new int[]{color, color, color, color, color, color, color, color, color};
    }

    private static Theme previousTheme() {
        return ClickGuiScreen.preSelectedTheme != null ? ClickGuiScreen.preSelectedTheme : Theme.NIGHT;
    }

    public static int background() {
        Theme selectedTheme = selectedTheme();
        Theme previousTheme = previousTheme();
        return interpolate(selectedTheme.getRect(), previousTheme.getRect(), (double)(1.0F - ClickGuiScreen.animation14.getOutput()));
    }

    public static int multDark(int color, float factor) {
        return getColorRaw(Math.round((float)red(color) * factor), Math.round((float)green(color) * factor), Math.round((float)blue(color) * factor), alpha(color));
    }

    public static int multBright(int color, float var1) {
        return getColorRaw(
            Math.min(255, Math.round((float)red(color) / var1)),
            Math.min(255, Math.round((float)green(color) / var1)),
            Math.min(255, Math.round((float)blue(color) / var1)),
            alpha(color)
        );
    }

    public static int toGray(int color, float var1) {
        int red = red(color);
        int green = green(color);
        int blue = blue(color);
        int alpha = alpha(color);
        short short1 = 128;
        red = Math.round((float)red + (float)(short1 - red) * var1);
        green = Math.round((float)green + (float)(short1 - green) * var1);
        blue = Math.round((float)blue + (float)(short1 - blue) * var1);
        float f = var1 / 2.0F;
        red = Math.round((float)red * f);
        green = Math.round((float)green * f);
        blue = Math.round((float)blue * f);
        return getColorRaw(red, green, blue, alpha);
    }

    public static int rainbow(int var0, int var1, float var2, float var3, float var4) {
        int i = (int)((System.currentTimeMillis() / (long)var0 + (long)var1) % 360L);
        float f = (float)i / 360.0F;
        int color = Color.HSBtoRGB(f, var2, var3);
        return getColor(red(color), green(color), blue(color), Math.round(var4 * 255.0F));
    }

    private static int packColor(int red, int green, int blue, int alpha) {
        return MathHelper.clamp(alpha, 0, 255) << 24
            | MathHelper.clamp(red, 0, 255) << 16
            | MathHelper.clamp(green, 0, 255) << 8
            | MathHelper.clamp(blue, 0, 255);
    }

    private static float interpolateHueValue(float var0, float var1, float halfInverseCos) {
        if ((double)Math.abs(var1 - var0) > 0.5) {
            if (var1 > var0) {
                var0++;
            } else {
                var1++;
            }
        }

        float f = var0 + (var1 - var0) * halfInverseCos;
        return f > 1.0F ? f - 1.0F : f;
    }

    static {
        SCHEDULED_EXECUTOR_SERVICE.scheduleWithFixedDelay(() -> {
            for (ColorUtil.Inner_gh inner = DELAY_QUEUE.poll(); inner != null; inner = DELAY_QUEUE.poll()) {
                if (inner.isExpired()) {
                    CONCURRENT_HASH_MAP.remove(inner.getKey());
                }
            }
        }, 0L, 1L, TimeUnit.SECONDS);
    }

    @Environment(EnvType.CLIENT)
    private static class Inner_gh implements Delayed {
        private final ColorUtil.Key key;
        private final int color;
        private final long expirationTime;

        public long getExpirationTime() {
            return this.expirationTime;
        }

        public Inner_gh(ColorUtil.Key key, int color, long var3) {
            this.key = key;
            this.color = color;
            this.expirationTime = System.currentTimeMillis() + var3;
        }

        public int compareTo(Delayed delayed) {
            return delayed instanceof ColorUtil.Inner_gh ? Long.compare(this.expirationTime, ((ColorUtil.Inner_gh)delayed).expirationTime) : 0;
        }

        public ColorUtil.Key getKey() {
            return this.key;
        }

        @Override
        public long getDelay(TimeUnit timeUnit) {
            long i = this.expirationTime - System.currentTimeMillis();
            return timeUnit.convert(i, TimeUnit.MILLISECONDS);
        }

        public int getColor() {
            return this.color;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() > this.expirationTime;
        }
    }

    @Environment(EnvType.CLIENT)
    private static class Key {
        public final int red;
        public final int green;
        public final int blue;
        public final int alpha;

        public Key(int red, int green, int blue, int alpha) {
            this.red = red;
            this.green = green;
            this.blue = blue;
            this.alpha = alpha;
        }

        @Override
        public boolean equals(Object object) {
            if (object == this) {
                return true;
            } else if (object instanceof ColorUtil.Key key) {
                if (!key.canEqual(this)) {
                    return false;
                } else if (this.getRed() != key.getRed()) {
                    return false;
                } else if (this.getGreen() != key.getGreen()) {
                    return false;
                } else {
                    return this.getBlue() != key.getBlue() ? false : this.getAlpha() == key.getAlpha();
                }
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            byte b0 = 59;
            int i = 1;
            i = i * 59 + this.getRed();
            i = i * 59 + this.getGreen();
            i = i * 59 + this.getBlue();
            return i * 59 + this.getAlpha();
        }

        public boolean canEqual(Object object) {
            return object instanceof ColorUtil.Key;
        }

        public int getBlue() {
            return this.blue;
        }

        public int getRed() {
            return this.red;
        }

        public int getGreen() {
            return this.green;
        }

        public int getAlpha() {
            return this.alpha;
        }
    }
}
