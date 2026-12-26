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

    public static String hex(int var0) {
        return var0 >>> 24 == 255 ? String.format("#%06X", var0 & 16777215) : String.format("#%08X", var0);
    }

    public static int red(int var0) {
        return var0 >> 16 & 0xFF;
    }

    public static float[] normalize(Color var0) {
        return new float[]{(float)var0.getRed() / 255.0F, (float)var0.getGreen() / 255.0F, (float)var0.getBlue() / 255.0F, (float)var0.getAlpha() / 255.0F};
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

    public static int alpha(int var0) {
        return var0 >> 24 & 0xFF;
    }

    public static void shutdownCacheCleaner() {
        SCHEDULED_EXECUTOR_SERVICE.shutdown();
    }

    public static int interpolate(int var0, int var1, double var2) {
        var2 = (double)((float)MathHelper.clamp(var2, 0.0, 1.0));
        return getColorRaw(
            Interpolator.lerp(red(var0), red(var1), var2),
            Interpolator.lerp(green(var0), green(var1), var2),
            Interpolator.lerp(blue(var0), blue(var1), var2),
            Interpolator.lerp(alpha(var0), alpha(var1), var2)
        );
    }

    public static int green(int var0) {
        return var0 >> 8 & 0xFF;
    }

    public static int blue(int var0) {
        return var0 & 0xFF;
    }

    public static int[] unpack(int var0) {
        return new int[]{var0 >> 16 & 0xFF, var0 >> 8 & 0xFF, var0 & 0xFF, var0 >> 24 & 0xFF};
    }

    public static int interpolateColorsBackAndForth(int var0, int var1, int var2, int var3, boolean var4) {
        int i = (int)((System.currentTimeMillis() / (long)var0 + (long)var1) % 360L);
        i = (i >= 180 ? 360 - i : i) * 2;
        return interpolateColor(var2, var3, (float)i / 360.0F, var4);
    }

    public static String removeFormatting(String var0) {
        return var0 != null && !var0.isEmpty() ? FORMATTING_CODE_PATTERN.matcher(var0).replaceAll("") : null;
    }

    public static int getGlobalRainbow(float var0, long var1) {
        float f = (float)Math.floorMod(System.currentTimeMillis() + var1, 20000L) / 20000.0F * 4.0F * var0 % 1.0F;
        return Color.HSBtoRGB(f, 1.0F, 1.0F);
    }

    public static int getGlobalRainbow(float var0) {
        return getGlobalRainbow(var0, 0L);
    }

    public static int getHealthColor(float var0, float var1) {
        float f = MathHelper.clamp(var0 / var1, 0.0F, 1.0F);
        return f <= 0.5F
            ? interpolateColor2(new Color(255, 0, 0).getRGB(), new Color(255, 255, 0).getRGB(), f / 0.5F)
            : interpolateColor2(new Color(255, 255, 0).getRGB(), new Color(0, 255, 0).getRGB(), (f - 0.5F) / 0.5F);
    }

    public static int interpolateColor(int var0, int var1, float var2) {
        var2 = Math.min(1.0F, Math.max(0.0F, var2));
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
        return i2 << 24 | j2 << 16 | k2 << 8 | l2;
    }

    public static int interpolateColor(int var0, int var1, float var2, boolean var3) {
        var2 = Math.min(1.0F, Math.max(0.0F, var2));
        Color color = new Color(var0, true);
        Color color1 = new Color(var1, true);
        return new Color(
                (int)((float)color.getRed() + (float)(color1.getRed() - color.getRed()) * var2),
                (int)((float)color.getGreen() + (float)(color1.getGreen() - color.getGreen()) * var2),
                (int)((float)color.getBlue() + (float)(color1.getBlue() - color.getBlue()) * var2),
                (int)((float)color.getAlpha() + (float)(color1.getAlpha() - color.getAlpha()) * var2)
            )
            .getRGB();
    }

    public static int[] genGradientForText(int var0, int var1, int var2) {
        int[] aint = new int[var2];

        for (int i = 0; i < var2; i++) {
            float f = (float)i / (float)(var2 - 1);
            aint[i] = overCol(var0, var1, f);
        }

        return aint;
    }

    public static int getClientColor1(int var0) {
        return GlassTheme.getVisualColor();
    }

    public static int getRectColor(float var0) {
        return replAlpha(GlassTheme.getBackgroundColor(), var0);
    }

    public static int interpolateColor2(int var0, int var1, float var2) {
        var2 = MathHelper.clamp(var2, 0.0F, 1.0F);
        Color color = new Color(var0, true);
        Color color1 = new Color(var1, true);
        int i = (int)((float)color.getRed() + (float)(color1.getRed() - color.getRed()) * var2);
        int j = (int)((float)color.getGreen() + (float)(color1.getGreen() - color.getGreen()) * var2);
        int k = (int)((float)color.getBlue() + (float)(color1.getBlue() - color.getBlue()) * var2);
        int l = (int)((float)color.getAlpha() + (float)(color1.getAlpha() - color.getAlpha()) * var2);
        return new Color(i, j, k, l).getRGB();
    }

    public static int applyOpacity(int var0, float var1) {
        int i = var0 >> 24 & 0xFF;
        int j = (int)((float)i * var1);
        j = Math.max(0, Math.min(255, j));
        return var0 & 16777215 | j << 24;
    }

    public static int getColorRaw(float var0, float var1, float var2, float var3) {
        return MathHelper.clamp(Math.round(var3), 0, 255) << 24
            | MathHelper.clamp(Math.round(var0), 0, 255) << 16
            | MathHelper.clamp(Math.round(var1), 0, 255) << 8
            | MathHelper.clamp(Math.round(var2), 0, 255);
    }

    public static int getColorRaw(int var0, int var1, int var2, int var3) {
        return MathHelper.clamp(var3, 0, 255) << 24
            | MathHelper.clamp(var0, 0, 255) << 16
            | MathHelper.clamp(var1, 0, 255) << 8
            | MathHelper.clamp(var2, 0, 255);
    }

    public static Color TwoColoreffect(Color var0, Color var1, double var2) {
        float f = MathHelper.clamp((float)Math.sin((Math.PI * 6) * (var2 / 4.0 % 1.0)) / 2.0F + 0.5F, 0.0F, 1.0F);
        return new Color(
            MathHelper.lerp((float)var0.getRed() / 255.0F, (float)var1.getRed() / 255.0F, f),
            MathHelper.lerp((float)var0.getGreen() / 255.0F, (float)var1.getGreen() / 255.0F, f),
            MathHelper.lerp((float)var0.getBlue() / 255.0F, (float)var1.getBlue() / 255.0F, f),
            MathHelper.lerp((float)var0.getAlpha() / 255.0F, (float)var1.getAlpha() / 255.0F, f)
        );
    }

    public static int interpolateInt(int var0, int var1, double var2) {
        return interpolateD((double)var0, (double)var1, (double)((float)var2)).intValue();
    }

    public static Double interpolateD(double var0, double var2, double var4) {
        return var0 + (var2 - var0) * var4;
    }

    public static int fadeBetween(int var0, int var1, float var2) {
        var2 = priv_nqz(var2);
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

    public static int getColorRectMain(float var0) {
        return replAlpha(getClientColor(1), var0);
    }

    private static int priv_yqz(int var0, int var1, float var2) {
        float[] afloat = Color.RGBtoHSB(var0 >> 16 & 0xFF, var0 >> 8 & 0xFF, var0 & 0xFF, null);
        float[] afloat1 = Color.RGBtoHSB(var1 >> 16 & 0xFF, var1 >> 8 & 0xFF, var1 & 0xFF, null);
        float f = (float)(1.0 - Math.cos((double)var2 * Math.PI)) / 2.0F;
        float f1 = priv_aaqz(afloat[0], afloat1[0], f);
        float f2 = priv_aaqz(afloat[1], afloat1[1], f);
        float f3 = priv_aaqz(afloat[2], afloat1[2], f);
        return Color.HSBtoRGB(f1, f2, f3);
    }

    public static int replAlpha(int var0, float var1) {
        return getColorRaw(red(var0), green(var0), blue(var0), Math.round(var1 * 255.0F));
    }

    public static int replAlpha(int var0, int var1) {
        return getColorRaw(red(var0), green(var0), blue(var0), var1);
    }

    public static int fade(int var0, int var1, int var2, int var3) {
        int i = (int)((System.currentTimeMillis() / (long)var0 + (long)var1) % 360L);
        i = i >= 180 ? 360 - i : i;
        return overCol(var2, var3, (float)i / 180.0F);
    }

    public static int fade(int var0) {
        return fade(10, var0, getClientColor1(var0), multBright(getClientColor1(var0), 0.75F));
    }

    private static Theme priv_lqz() {
        return ClickGuiScreen.selectedTheme != null ? ClickGuiScreen.selectedTheme : Theme.NIGHT;
    }

    public static int overCol(int var0, int var1) {
        return overCol(var0, var1, 0.5F);
    }

    public static int overCol(int var0, int var1, float var2) {
        float f = MathHelper.clamp(var2, 0.0F, 1.0F);
        return getColorRaw(
            Interpolator.lerp(red(var0), red(var1), (double)f),
            Interpolator.lerp(green(var0), green(var1), (double)f),
            Interpolator.lerp(blue(var0), blue(var1), (double)f),
            Interpolator.lerp(alpha(var0), alpha(var1), (double)f)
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

        return priv_yqz(i, j, f1);
    }

    public static int gradient(int var0, int var1, int var2, int var3) {
        int i = (int)((System.currentTimeMillis() / (long)var3 + (long)var2) % 360L);
        i = (i > 180 ? 360 - i : i) + 180;
        int j = interpolate(var0, var1, (double)MathHelper.clamp((float)i / 180.0F - 1.0F, 0.0F, 1.0F));
        float[] afloat = rgba(j);
        float[] afloat1 = Color.RGBtoHSB((int)(afloat[0] * 255.0F), (int)(afloat[1] * 255.0F), (int)(afloat[2] * 255.0F), null);
        afloat1[1] *= 1.5F;
        afloat1[1] = Math.min(afloat1[1], 1.0F);
        return Color.HSBtoRGB(afloat1[0], afloat1[1], afloat1[2]);
    }

    public static int gradient(int var0, int var1, int var2, int var3, int var4) {
        float f = ((float)System.currentTimeMillis() / (float)var4 + (float)var3) % 360.0F / 360.0F;
        int i;
        if (f < 0.5F) {
            i = interpolate(var0, var1, (double)(f * 2.0F));
        } else {
            i = interpolate(var1, var2, (double)((f - 0.5F) * 2.0F));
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

    public static float greenf(int var0) {
        return (float)green(var0) / 255.0F;
    }

    private static float priv_nqz(float var0) {
        if (var0 < 0.0F) {
            return 0.0F;
        } else {
            return var0 > 1.0F ? 1.0F : var0;
        }
    }

    public static float redf(int var0) {
        return (float)red(var0) / 255.0F;
    }

    public static float[] getRGBAf(int var0) {
        return new float[]{redf(var0), greenf(var0), bluef(var0), alphaf(var0)};
    }

    public static int multAlpha(int var0, float var1) {
        return getColorRaw(red(var0), green(var0), blue(var0), Math.round((float)alpha(var0) * var1));
    }

    public static int swapAlpha(int var0, float var1) {
        int i = var0 >> 16 & 0xFF;
        int j = var0 >> 8 & 0xFF;
        int k = var0 & 0xFF;
        return getColor2(i, j, k, (int)var1);
    }

    public static int reAlphaInt(int var0, int var1) {
        return MathHelper.clamp(var1, 0, 255) << 24 | var0 & 16777215;
    }

    public static int[] getRGB(int var0) {
        return new int[]{red(var0), green(var0), blue(var0)};
    }

    public static int getColor(int var0, int var1, int var2) {
        return getColor(var0, var1, var2, 255);
    }

    public static int getColor(int var0, int var1, int var2, int var3) {
        ColorUtil.Key colorutil$key = new ColorUtil.Key(var0, var1, var2, var3);
        ColorUtil.Inner_gh colorutil$inner_gh = CONCURRENT_HASH_MAP.computeIfAbsent(colorutil$key, var4x -> {
            ColorUtil.Inner_gh colorutil$inner_ghx = new ColorUtil.Inner_gh(var4x, priv_bbqz(var0, var1, var2, var3), 60000L);
            DELAY_QUEUE.offer(colorutil$inner_ghx);
            return colorutil$inner_ghx;
        });
        return colorutil$inner_gh.getColor();
    }

    public static int getColor(int var0, float var1) {
        return getColor(var0, Math.round(var1 * 255.0F));
    }

    public static int getColor(int var0) {
        return getColor(var0, var0, var0);
    }

    public static int getColor(int var0, int var1) {
        return getColor(var0, var0, var0, var1);
    }

    public static int getColor(float var0, float var1, float var2) {
        return getColor(var0, var1, var2, 1.0F);
    }

    public static int getColor(int var0, int var1, int var2, float var3) {
        return getColor(var0, var1, var2, Math.round(var3 * 255.0F));
    }

    public static int getColor(float var0, float var1, float var2, float var3) {
        return getColor(Math.round(var0 * 255.0F), Math.round(var1 * 255.0F), Math.round(var2 * 255.0F), Math.round(var3 * 255.0F));
    }

    public static int multRed(int var0, float var1) {
        return getColorRaw(red(var0), Math.min(255, Math.round((float)green(var0) / var1)), Math.min(255, Math.round((float)blue(var0) / var1)), alpha(var0));
    }

    public static int[] rgbas(int var0) {
        return new int[]{
            (int)((float)(var0 >> 16 & 0xFF) / 255.0F),
            (int)((float)(var0 >> 8 & 0xFF) / 255.0F),
            (int)((float)(var0 & 0xFF) / 255.0F),
            (int)((float)(var0 >> 24 & 0xFF) / 255.0F)
        };
    }

    public static float bluef(int var0) {
        return (float)blue(var0) / 255.0F;
    }

    public static int[] solid8(int var0) {
        return new int[]{var0, var0, var0, var0, var0, var0, var0, var0};
    }

    public static float alphaf(int var0) {
        return (float)alpha(var0) / 255.0F;
    }

    public static int parseColor(JsonElement var0) {
        if (var0.isJsonPrimitive() && var0.getAsJsonPrimitive().isString()) {
            String s = var0.getAsString().trim();
            if (s.startsWith("#")) {
                long i = Long.parseLong(s.substring(1), 16);
                return s.length() <= 7 ? (int)(i | 4278190080L) : (int)i;
            }
        }

        return var0.getAsInt();
    }

    public static int[] getRGBA(int var0) {
        return new int[]{red(var0), green(var0), blue(var0), alpha(var0)};
    }

    public static float[] getRGBf(int var0) {
        return new float[]{redf(var0), greenf(var0), bluef(var0)};
    }

    public static int[] solid(int var0) {
        return new int[]{var0, var0, var0, var0, var0, var0, var0, var0, var0};
    }

    private static Theme priv_mqz() {
        return ClickGuiScreen.preSelectedTheme != null ? ClickGuiScreen.preSelectedTheme : Theme.NIGHT;
    }

    public static int background() {
        Theme theme = priv_lqz();
        Theme theme1 = priv_mqz();
        return interpolate(theme.getRect(), theme1.getRect(), (double)(1.0F - ClickGuiScreen.animation14.getOutput()));
    }

    public static int multDark(int var0, float var1) {
        return getColorRaw(Math.round((float)red(var0) * var1), Math.round((float)green(var0) * var1), Math.round((float)blue(var0) * var1), alpha(var0));
    }

    public static int multBright(int var0, float var1) {
        return getColorRaw(
            Math.min(255, Math.round((float)red(var0) / var1)),
            Math.min(255, Math.round((float)green(var0) / var1)),
            Math.min(255, Math.round((float)blue(var0) / var1)),
            alpha(var0)
        );
    }

    public static int toGray(int var0, float var1) {
        int i = red(var0);
        int j = green(var0);
        int k = blue(var0);
        int l = alpha(var0);
        short short1 = 128;
        i = Math.round((float)i + (float)(short1 - i) * var1);
        j = Math.round((float)j + (float)(short1 - j) * var1);
        k = Math.round((float)k + (float)(short1 - k) * var1);
        float f = var1 / 2.0F;
        i = Math.round((float)i * f);
        j = Math.round((float)j * f);
        k = Math.round((float)k * f);
        return getColorRaw(i, j, k, l);
    }

    public static int rainbow(int var0, int var1, float var2, float var3, float var4) {
        int i = (int)((System.currentTimeMillis() / (long)var0 + (long)var1) % 360L);
        float f = (float)i / 360.0F;
        int j = Color.HSBtoRGB(f, var2, var3);
        return getColor(red(j), green(j), blue(j), Math.round(var4 * 255.0F));
    }

    private static int priv_bbqz(int var0, int var1, int var2, int var3) {
        return MathHelper.clamp(var3, 0, 255) << 24
            | MathHelper.clamp(var0, 0, 255) << 16
            | MathHelper.clamp(var1, 0, 255) << 8
            | MathHelper.clamp(var2, 0, 255);
    }

    private static float priv_aaqz(float var0, float var1, float var2) {
        if ((double)Math.abs(var1 - var0) > 0.5) {
            if (var1 > var0) {
                var0++;
            } else {
                var1++;
            }
        }

        float f = var0 + (var1 - var0) * var2;
        return f > 1.0F ? f - 1.0F : f;
    }

    static {
        SCHEDULED_EXECUTOR_SERVICE.scheduleWithFixedDelay(() -> {
            for (ColorUtil.Inner_gh colorutil$inner_gh = DELAY_QUEUE.poll(); colorutil$inner_gh != null; colorutil$inner_gh = DELAY_QUEUE.poll()) {
                if (colorutil$inner_gh.isExpired()) {
                    CONCURRENT_HASH_MAP.remove(colorutil$inner_gh.getKey());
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

        public Inner_gh(ColorUtil.Key var1, int var2, long var3) {
            this.key = var1;
            this.color = var2;
            this.expirationTime = System.currentTimeMillis() + var3;
        }

        public int compareTo(Delayed var1) {
            return var1 instanceof ColorUtil.Inner_gh ? Long.compare(this.expirationTime, ((ColorUtil.Inner_gh)var1).expirationTime) : 0;
        }

        public ColorUtil.Key getKey() {
            return this.key;
        }

        @Override
        public long getDelay(TimeUnit var1) {
            long i = this.expirationTime - System.currentTimeMillis();
            return var1.convert(i, TimeUnit.MILLISECONDS);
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

        public Key(int var1, int var2, int var3, int var4) {
            this.red = var1;
            this.green = var2;
            this.blue = var3;
            this.alpha = var4;
        }

        @Override
        public boolean equals(Object var1) {
            if (var1 == this) {
                return true;
            } else if (var1 instanceof ColorUtil.Key colorutil$key) {
                if (!colorutil$key.canEqual(this)) {
                    return false;
                } else if (this.getRed() != colorutil$key.getRed()) {
                    return false;
                } else if (this.getGreen() != colorutil$key.getGreen()) {
                    return false;
                } else {
                    return this.getBlue() != colorutil$key.getBlue() ? false : this.getAlpha() == colorutil$key.getAlpha();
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

        public boolean canEqual(Object var1) {
            return var1 instanceof ColorUtil.Key;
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
