package zelesta.topka.other.screen.clickgui;

import java.awt.Color;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.anim.Spring;
import zelesta.topka.other.screen.GlassUi;
import zelesta.topka.other.theme.ThemeColors;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.GlassBlurRenderer;
import zelesta.topka.other.utils.render.Unnamed_Dcx;
import zelesta.topka.other.utils.render.font.Font;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class ScrollBar {
    public static final float WIDTH = 560.0F;
    public static final float HEIGHT = 358.0F;
    public static final float TOP = 36.0F;
    public static final float BAR = 32.0F;
    public static final float PAD = 10.0F;
    public static final float GAP = 4.0F;
    public static final float ROW = 25.0F;
    public static final float R_WINDOW = 10.0F;
    public static final float R_PART = 4.5F;
    public static final float R_CARD = 6.0F;
    public static final float R_CONTROL = 4.5F;
    public static final float R_INNER = 3.5F;
    public static final float R_KEY = 2.5F;
    public static final float LINE = 0.55F;
    public static final float GLASS_ALPHA = 0.96F;
    public static final int DIVIDER = 234881023;
    public static final int OUTLINE = 352321535;
    public static final int CARD = 1241513984;
    public static final int WIDGET_LINE = 352321535;
    public static final int WELL = -1946157056;
    public static final int RAISED = 285212671;
    public static final int RAISED_HOVER = 536870911;
    public static final int HOVER = 184549375;
    public static final int SELECTED = 402653183;
    public static final int TEXT = -1;
    public static final int SECOND = -1107296257;
    public static final int MUTED = -1962934273;
    public static final int FAINT = 1728053247;
    public static final int INK = -16381941;
    public static final int DIM = 1560281087;
    public static final int KNOB_ON = -1;
    public static final int CHECK = -1052686;
    public static final int CHECK_MARK = -15198180;
    public static final int TRACK = 385875967;
    public static final int GOOD = -10826874;
    public static final int GOOD_TILE = -15583194;
    public static final int DANGER = -38045;
    public static final float T_TITLE = 9.0F;
    public static final float T_ROW = 8.6F;
    public static final float T_LABEL = 8.6F;
    public static final float T_VALUE = 8.4F;
    public static final float T_CONTROL = 8.0F;
    public static final float T_SEGMENT = 6.8F;
    public static final float T_NOTE = 7.8F;
    public static final float T_SECTION = 6.4F;
    private static int surface = -15002353;
    private static int intValue = -15002353;
    private static float floatValue = 0.96F;
    private static int accent = -4806145;
    private static int accentEnd = -4806145;
    private static final Map<Object, ScrollBar.Inner_ht> MAP = new WeakHashMap<>();

    public static int soft(int var0) {
        return mix(var0, surface, 0.36F);
    }

    public static void center(Font var0, String var1, float var2, float var3, float var4, int var5) {
        var0.drawCentered(var1, var2, capY(var0, var3, var4), var4, var5);
    }

    public static int tint(int var0, float var1) {
        float f = Math.clamp(var1, 0.0F, 1.0F) * ((float)(var0 >>> 24) / 255.0F);
        return Math.round(f * 255.0F) << 24 | var0 & 16777215;
    }

    public static int light(int var0) {
        return mix(var0, -1, 0.4F);
    }

    public static void track(WindowFrame var0, float var1, float var2) {
        Draw.rect(var0.x(), var0.y(), var0.w(), var0.h(), tint(-1946157056, var2), Math.min(6.0F * var1, var0.h() * 0.29F));
    }

    public static void rim(float var0, float var1, float var2, float var3, float var4, int var5, float var6) {
        Draw.roundedWidget(var0, var1, var2, var3, var4, 0, tint(var5, var6));
    }

    public static int deep() {
        return mix(surface, intValue, 0.5F);
    }

    private ScrollBar() {
    }

    public static int mix(int var0, int var1, float var2) {
        float f = Math.clamp(var2, 0.0F, 1.0F);
        int i = Math.round((float)(var0 >>> 24 & 0xFF) + (float)((var1 >>> 24 & 0xFF) - (var0 >>> 24 & 0xFF)) * f);
        int j = Math.round((float)(var0 >> 16 & 0xFF) + (float)((var1 >> 16 & 0xFF) - (var0 >> 16 & 0xFF)) * f);
        int k = Math.round((float)(var0 >> 8 & 0xFF) + (float)((var1 >> 8 & 0xFF) - (var0 >> 8 & 0xFF)) * f);
        int l = Math.round((float)(var0 & 0xFF) + (float)((var1 & 0xFF) - (var0 & 0xFF)) * f);
        return i << 24 | j << 16 | k << 8 | l;
    }

    public static void right(Font var0, String var1, float var2, float var3, float var4, int var5) {
        var0.draw(var1, var2 - var0.getWidth(var1, var4), capY(var0, var3, var4), var4, var5);
    }

    public static void label(Font var0, String var1, float var2, float var3, float var4, float var5, int var6) {
        if (var1 != null && !(var5 <= 0.0F)) {
            var0.draw(var0.fit(var1, var4, var5), var2, capY(var0, var3, var4), var4, var6);
        }
    }

    public static void updateSurface() {
        if (ThemeColors.getMode() == ThemeColors.Mode.TWO_COLORS && !ThemeColors.staticGradient()) {
            accent = ThemeColors.currentAccent();
            accentEnd = accent;
        } else {
            accent = ThemeColors.primary();
            accentEnd = ThemeColors.secondary();
        }

        if (!GlassUi.themed()) {
            intValue = -15132388;
            surface = -15132388;
            floatValue = 0.88F;
        } else {
            floatValue = 0.96F;
            surface = priv_aaqi(accent);
            intValue = accentEnd == accent ? surface : priv_aaqi(accentEnd);
        }
    }

    public static void lit(float var0, float var1, float var2, float var3, float var4, float var5) {
        if (var5 > 0.004F) {
            Draw.gradientLR(var0, var1, var2, var3, tint(accent, var5), tint(accentEnd, var5), var4);
        }
    }

    public static Spring switchSpring(boolean var0) {
        return new Spring(var0 ? 1.0 : 0.0, 0.3, 0.7);
    }

    public static void sliderTrack(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        float f = (2.4F + 1.2F * Math.clamp(var5, 0.0F, 1.0F)) * var6;
        float f1 = 3.5F * var6;
        Draw.rect(var0 - f1, var1 - f / 2.0F, var2 + f1 * 2.0F, f, tint(385875967, var7), f / 2.0F);
        float f2 = var2 * Math.clamp(var3, 0.0F, 1.0F);
        Draw.gradientLR(
            var0 - f1, var1 - f / 2.0F, f2 + f1, f, tint(light(accent), var7 * 0.12F), tint(light(mix(accent, accentEnd, var3)), var7 * 0.95F), f / 2.0F
        );
        sliderKnob(var0 + f2, var1, var4, var5, var6, var7);
    }

    public static float keycapWidth(String var0, float var1) {
        return Math.max(13.0F * var1, FontRegistry.sf_bold.getWidth(var0, 7.4F * var1) + 7.0F * var1);
    }

    public static void glass(WindowFrame var0, float var1, float var2) {
        float f = var0.x();
        float f1 = var0.y();
        float f2 = var0.w();
        float f3 = var0.h();
        float f4 = 10.0F * var1;
        if (GlassUi.onPanel()) {
            Draw.gradientLR(f, f1, f2, f3, tint(surface, var2), tint(intValue, var2), f4);
            Draw.outline(f, f1, f2, f3, 0.55F * var1, tint(352321535, var2), f4);
        } else {
            GlassBlurRenderer.drawWindow(f, f1, f2, f3, f4, 40.0F, var2, surface, intValue, floatValue, 0.55F * var1);
        }

        int i = tint(218103807, var2);
        Draw.gradientRect(f, f1, f2, f3, new int[]{i, i, 16777215, 16777215}, f4);
    }

    public static void rainbow(float var0, float var1, float var2, float var3, float var4, float var5) {
        int[] aint = new int[]{-65536, -256, -16711936, -16711681, -16776961, -65281, -65536};
        float f = var2 / 6.0F;

        for (int i = 0; i < 6; i++) {
            float f1 = i == 0 ? var4 : 0.0F;
            float f2 = i == 5 ? var4 : 0.0F;
            int j = tint(aint[i], var5);
            int k = tint(aint[i + 1], var5);
            Draw.gradientRect(var0 + (float)i * f, var1, f + (i < 5 ? 0.5F : 0.0F), var3, new int[]{j, k, k, j}, f1, f2, f2, f1);
        }
    }

    public static void toggle(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        float f = Math.clamp(var4, 0.0F, 1.0F);
        float f1 = Math.clamp(var4 - f, -0.3F, 0.3F);
        float f2 = f * f * (3.0F - 2.0F * f);
        float f3 = var3 / 2.0F;
        lift(var0, var1, var2, var3, f3, 0.09F + 0.05F * var5, var8);
        if (f2 > 0.004F) {
            Draw.gradientLR(var0, var1, var2, var3, tint(soft(accent), var8 * f2), tint(soft(accentEnd), var8 * f2), f3);
        }

        rim(var0, var1, var2, var3, f3, 352321535, var8);
        float f4 = 1.2F * var7;
        float f5 = var3 - 2.0F * f4;
        float f6 = var2 - 2.0F * f4 - f5;
        float f7 = var6 * 2.6F * var7 + f * (1.0F - f) * 7.0F * var7;
        float f8 = Math.abs(f1) * f5 * 0.8F;
        float f9 = var0 + f4 + f6 * f - f7 * f;
        float f10 = f5 + f7 - f8;
        if (f1 > 0.0F) {
            f9 += f8;
        }

        float f11 = f8 * 0.35F;
        Draw.rect(f9, var1 + f4 - f11 / 2.0F, f10, f5 + f11, tint(mix(-771751937, -1, f2), var8), (f5 + f11) / 2.0F);
    }

    public static void toggle(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        toggle(var0, var1, var2, var3, var4, var5, 0.0F, var6, var7);
    }

    public static void accentIcon(String var0, float var1, float var2, float var3, int var4, float var5, float var6) {
        Unnamed_Dcx.drawGradient(var0, var1, var2, var3, tint(mix(var4, accent, var5), var6), tint(mix(var4, accentEnd, var5), var6));
    }

    public static float glide(float var0) {
        return 1.0F - (float)Math.sqrt((double)(1.0F - var0));
    }

    public static int accentEnd() {
        return accentEnd;
    }

    public static void scrollbar(WindowFrame var0, float var1, float var2, float var3, float var4, float var5) {
        if (!(var3 <= 0.0F)) {
            float f = Math.max(14.0F * var4, var0.h() * var0.h() / var1);
            float f1 = var0.y() + (var0.h() - f) * var2 / var3;
            Draw.rect(var0.right() + 2.2F * var4, f1, 1.4F * var4, f, tint(788529151, var5), 0.7F * var4);
        }
    }

    public static void thumb(WindowFrame var0, float var1, float var2) {
        priv_aqj(var0, 0.29F, 0.2F, var1, var2);
    }

    public static int onAccent() {
        int i = mix(accent, accentEnd, 0.5F);
        float f = ((float)(i >> 16 & 0xFF) * 0.299F + (float)(i >> 8 & 0xFF) * 0.587F + (float)(i & 0xFF) * 0.114F) / 255.0F;
        return f > 0.55F ? -16381941 : -1;
    }

    public static void tile(String var0, float var1, float var2, float var3, float var4, float var5) {
        float f = Math.clamp(var4, 0.0F, 1.0F);
        lit(var1, var2, var3, var3, var3 * 0.29F, var5 * f);
        Unnamed_Dcx.draw(var0, var1 + var3 / 2.0F, var2 + var3 / 2.0F, var3 * (0.74F - 0.1F * f), tint(mix(-1107296257, -16381941, f), var5));
    }

    public static void panel(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        int i = mix(1241513984, 536870911, 0.6F * var4 + 0.35F * var5 * (1.0F - var4));
        card(var0, var1, var2, var3, i, mix(16777215, 654311423, var4), var6, var7);
    }

    public static void panel(WindowFrame var0, float var1, float var2, float var3, float var4) {
        panel(var0.x(), var0.y(), var0.w(), var0.h(), var1, var2, var3, var4);
    }

    public static void well(float var0, float var1, float var2, float var3, float var4, float var5) {
        Draw.rect(var0, var1, var2, var3, tint(1795162112, var5), var4);
    }

    public static int menu() {
        return 0xFF000000 | mix(surface, -1, 0.04F) & 16777215;
    }

    public static void sliderKnob(float var0, float var1, float var2, float var3, float var4, float var5) {
        float f = 8.0F * var4 * (1.0F + 0.16F * var2 + 0.34F * var3);
        float f1 = Math.clamp(var3, 0.0F, 1.0F);
        if (f1 > 0.01F) {
            float f2 = f + 7.0F * var4 * f1;
            Draw.rect(var0 - f2 / 2.0F, var1 - f2 / 2.0F, f2, f2, tint(mix(accent, accentEnd, 0.5F), var5 * 0.24F * f1), f2 / 2.0F);
        }

        Draw.rect(var0 - f / 2.0F, var1 - f / 2.0F, f, f, tint(-1, var5), f / 2.0F);
    }

    private static int priv_bbqi(int var0, float var1) {
        float[] afloat = Color.RGBtoHSB(var0 >> 16 & 0xFF, var0 >> 8 & 0xFF, var0 & 0xFF, null);
        return 0xFF000000 | Color.HSBtoRGB(afloat[0], afloat[1] * 1.15F, var1) & 16777215;
    }

    public static void accentCard(WindowFrame var0, float var1, float var2) {
        priv_aqj(var0, 0.26F, 0.25F, var1, var2);
    }

    public static void fadeOut(WindowFrame var0, WindowFrame var1, float var2) {
        int i = mix(surface, intValue, (var0.x() - var1.x()) / var1.w());
        int j = mix(surface, intValue, (var0.right() - var1.x()) / var1.w());
        Draw.gradientRect(var0.x(), var0.y(), var0.w(), var0.h(), new int[]{i & 16777215, j & 16777215, tint(j, var2), tint(i, var2)}, 0.0F);
    }

    public static void accentFill(float var0, float var1, float var2, float var3, float var4, float var5, float var6) {
        Draw.gradientLR(var0, var1, var2, var3, tint(accent, var6), tint(mix(accent, accentEnd, var4), var6), var5);
    }

    private static void priv_aqj(WindowFrame var0, float var1, float var2, float var3, float var4) {
        float f = Math.min(6.0F * var3, var0.h() * 0.29F);
        Draw.gradientRect(
            var0.x(),
            var0.y(),
            var0.w(),
            var0.h(),
            new int[]{
                tint(priv_bbqi(surface, var1), var4),
                tint(priv_bbqi(intValue, var1), var4),
                tint(priv_bbqi(intValue, var2), var4),
                tint(priv_bbqi(surface, var2), var4)
            },
            f
        );
        rim(var0.x(), var0.y(), var0.w(), var0.h(), f, 318767103, var4);
    }

    private static int priv_aaqi(int var0) {
        float[] afloat = Color.RGBtoHSB(var0 >> 16 & 0xFF, var0 >> 8 & 0xFF, var0 & 0xFF, null);
        float f = Math.clamp(afloat[1] / 0.2F, 0.0F, 1.0F);
        float f1 = f * f * (3.0F - 2.0F * f);
        float f2 = 0.03F + (Math.min(0.38F, 0.25F + afloat[1] * 0.17F) - 0.03F) * f1;
        return 0xFF000000 | Color.HSBtoRGB(afloat[0], f2, 0.175F) & 16777215;
    }

    public static void lift(float var0, float var1, float var2, float var3, float var4, float var5, float var6) {
        if (var5 * var6 > 0.002F) {
            Draw.rect(var0, var1, var2, var3, tint(-1, var5 * var6), var4);
        }
    }

    public static int accent() {
        return accent;
    }

    public static void keycap(float var0, float var1, float var2, float var3, String var4, float var5, boolean var6, float var7, float var8) {
        keycap(null, var0, var1, var2, var3, var4, var5, var6, var7, var8);
    }

    public static void keycap(Object var0, float var1, float var2, float var3, float var4, String var5, float var6, boolean var7, float var8, float var9) {
        float f = var7 ? 1.0F : 0.0F;
        float f1 = 0.0F;
        float f2 = var3;
        if (var0 != null) {
            ScrollBar.Inner_ht scrollbar$inner_ht = MAP.computeIfAbsent(var0, var3xx -> new ScrollBar.Inner_ht(var7, var3 / var8));
            if (scrollbar$inner_ht.listening != var7) {
                scrollbar$inner_ht.listening = var7;
                scrollbar$inner_ht.pop.push(var7 ? 7.0 : 9.0);
            }

            f = Math.clamp(scrollbar$inner_ht.lit.setOwner((double)f).getFloat(), 0.0F, 1.0F);
            f1 = scrollbar$inner_ht.pop.setOwner(0.0).getFloat();
            f2 = Math.max(var4, scrollbar$inner_ht.width.setOwner((double)(var3 / var8)).getFloat() * var8);
        }

        float f14 = 1.0F + 0.12F * f1;
        float f3 = f2 * f14;
        float f4 = var4 * f14;
        float f5 = var1 + var3 - f2 / 2.0F;
        float f6 = var2 + var4 / 2.0F;
        float f7 = f5 - f3 / 2.0F;
        float f8 = f6 - f4 / 2.0F;
        float f9 = 3.0F * var8 * f14;
        if (f < 0.995F) {
            lift(f7, f8, f3, f4, f9, (0.07F + 0.06F * var6) * (1.0F - f), var9);
        }

        if (f > 0.005F) {
            float f10 = var7 ? (float)(Math.sin((double)System.nanoTime() / 1.0E9 * 4.0) * 0.5 + 0.5) : 1.0F;
            lit(f7, f8, f3, f4, f9, var9 * f * (0.42F + 0.28F * f10));
        }

        rim(f7, f8, f3, f4, f9, 352321535, var9);
        if (!var7) {
            int j = mix(-1107296257, -1, f);
            if (var5.isEmpty()) {
                Draw.rect(f5 - 2.0F * var8, f6 - 0.35F * var8, 4.0F * var8, 0.7F * var8, tint(-1962934273, var9 * 0.8F), 0.35F * var8);
            } else {
                center(FontRegistry.sf_bold, var5, f5, f6, 7.4F * var8 * f14, tint(j, var9));
            }
        } else {
            float f15 = (float)System.nanoTime() / 1.0E9F * 7.5F;
            float f11 = 1.6F * var8;

            for (int i = 0; i < 3; i++) {
                float f12 = Math.max(0.0F, (float)Math.sin((double)(f15 - (float)i * 0.85F)));
                float f13 = f5 + (float)(i - 1) * 3.2F * var8 - f11 / 2.0F;
                Draw.rect(f13, f6 - f11 / 2.0F - f12 * 1.7F * var8, f11, f11, tint(-1, var9 * f), f11 / 2.0F);
            }
        }
    }

    public static float capY(Font var0, float var1, float var2) {
        return var1 - var0.getInkCenterY("H", var2);
    }

    public static void checkbox(float var0, float var1, float var2, float var3, float var4, float var5, float var6) {
        float f = Math.clamp(var3, 0.0F, 1.0F);
        Draw.rect(var0, var1, var2, var2, tint(mix(939524096, 536870911, var4 * 0.4F), var6 * (1.0F - f)), 2.5F * var5);
        if (f > 0.02F) {
            Draw.gradientLR(var0, var1, var2, var2, tint(light(accent), var6 * f), tint(light(accentEnd), var6 * f), 2.5F * var5);
        }

        rim(var0, var1, var2, var2, 2.5F * var5, 738197503, var6 * (1.0F - f));
        if (f > 0.02F) {
            Unnamed_Dcx.check(var0 + var2 / 2.0F, var1 + var2 / 2.0F, var2 * 0.72F * (0.7F + 0.3F * f), tint(-16381941, var6 * f));
        }
    }

    public static void card(WindowFrame var0, int var1, int var2, float var3, float var4) {
        card(var0.x(), var0.y(), var0.w(), var0.h(), var1, var2, var3, var4);
    }

    public static void card(float var0, float var1, float var2, float var3, int var4, int var5, float var6, float var7) {
        Draw.roundedWidget(var0, var1, var2, var3, Math.min(6.0F * var6, var3 * 0.29F), tint(var4, var7), tint(var5, var7));
    }

    public static Spring grabSpring() {
        return new Spring(0.0, 0.26, 0.5);
    }

    public static int surface() {
        return surface;
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_ht {
        public final Spring lit;
        public final Spring pop = new Spring(0.0, 0.3, 0.42);
        public final Spring width;
        public boolean listening;

        public Inner_ht(boolean var1, float var2) {
            this.listening = var1;
            this.lit = new Spring(var1 ? 1.0 : 0.0, 0.26, 1.0);
            this.width = new Spring((double)var2, 0.3, 0.8);
        }
    }
}
