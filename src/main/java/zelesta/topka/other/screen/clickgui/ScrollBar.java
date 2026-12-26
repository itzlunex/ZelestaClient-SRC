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
    private static int to = -15002353;
    private static float tintAlpha = 0.96F;
    private static int accent = -4806145;
    private static int accentEnd = -4806145;
    private static final Map<Object, ScrollBar.Inner_ht> MAP = new WeakHashMap<>();

    public static int soft(int from) {
        return mix(from, surface, 0.36F);
    }

    public static void center(Font font, String text, float centerX, float centerY, float size, int color) {
        font.drawCentered(text, centerX, capY(font, centerY, size), size, color);
    }

    public static int tint(int color, float a) {
        float f = Math.clamp(a, 0.0F, 1.0F) * ((float)(color >>> 24) / 255.0F);
        return Math.round(f * 255.0F) << 24 | color & 16777215;
    }

    public static int light(int accent) {
        return mix(accent, -1, 0.4F);
    }

    public static void track(WindowFrame frame, float scale, float alpha) {
        Draw.rect(frame.x(), frame.y(), frame.w(), frame.h(), tint(-1946157056, alpha), Math.min(6.0F * scale, frame.h() * 0.29F));
    }

    public static void rim(float x, float y, float width, float height, float radius, int color, float alpha) {
        Draw.roundedWidget(x, y, width, height, radius, 0, tint(color, alpha));
    }

    public static int deep() {
        return mix(surface, to, 0.5F);
    }

    private ScrollBar() {
    }

    public static int mix(int from, int to, float progress) {
        float progress2 = Math.clamp(progress, 0.0F, 1.0F);
        int i = Math.round((float)(from >>> 24 & 0xFF) + (float)((to >>> 24 & 0xFF) - (from >>> 24 & 0xFF)) * progress2);
        int j = Math.round((float)(from >> 16 & 0xFF) + (float)((to >> 16 & 0xFF) - (from >> 16 & 0xFF)) * progress2);
        int k = Math.round((float)(from >> 8 & 0xFF) + (float)((to >> 8 & 0xFF) - (from >> 8 & 0xFF)) * progress2);
        int l = Math.round((float)(from & 0xFF) + (float)((to & 0xFF) - (from & 0xFF)) * progress2);
        return i << 24 | j << 16 | k << 8 | l;
    }

    public static void right(Font font, String text, float right, float centerY, float size, int color) {
        font.draw(text, right - font.getWidth(text, size), capY(font, centerY, size), size, color);
    }

    public static void label(Font font, String text, float x, float centerY, float size, float maxWidth, int color) {
        if (text != null && !(maxWidth <= 0.0F)) {
            font.draw(font.fit(text, size, maxWidth), x, capY(font, centerY, size), size, color);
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
            to = -15132388;
            surface = -15132388;
            tintAlpha = 0.88F;
        } else {
            tintAlpha = 0.96F;
            surface = adjustAccent(accent);
            to = accentEnd == accent ? surface : adjustAccent(accentEnd);
        }
    }

    public static void lit(float x, float y, float width, float height, float radius, float a) {
        if (a > 0.004F) {
            Draw.gradientLR(x, y, width, height, tint(accent, a), tint(accentEnd, a), radius);
        }
    }

    public static Spring switchSpring(boolean isToggled) {
        return new Spring(isToggled ? 1.0 : 0.0, 0.3, 0.7);
    }

    public static void sliderTrack(float var0, float var1, float var2, float progress, float hover, float var5, float scale, float a) {
        float height = (2.4F + 1.2F * Math.clamp(var5, 0.0F, 1.0F)) * scale;
        float f1 = 3.5F * scale;
        Draw.rect(var0 - f1, var1 - height / 2.0F, var2 + f1 * 2.0F, height, tint(385875967, a), height / 2.0F);
        float f2 = var2 * Math.clamp(progress, 0.0F, 1.0F);
        Draw.gradientLR(
            var0 - f1, var1 - height / 2.0F, f2 + f1, height, tint(light(accent), a * 0.12F), tint(light(mix(accent, accentEnd, progress)), a * 0.95F), height / 2.0F
        );
        sliderKnob(var0 + f2, var1, hover, var5, scale, a);
    }

    public static float keycapWidth(String text, float scale) {
        return Math.max(13.0F * scale, FontRegistry.sf_bold.getWidth(text, 7.4F * scale) + 7.0F * scale);
    }

    public static void glass(WindowFrame window, float scale, float a) {
        float x = window.x();
        float y = window.y();
        float width = window.w();
        float height = window.h();
        float radius = 10.0F * scale;
        if (GlassUi.onPanel()) {
            Draw.gradientLR(x, y, width, height, tint(surface, a), tint(to, a), radius);
            Draw.outline(x, y, width, height, 0.55F * scale, tint(352321535, a), radius);
        } else {
            GlassBlurRenderer.drawWindow(x, y, width, height, radius, 40.0F, a, surface, to, tintAlpha, 0.55F * scale);
        }

        int i = tint(218103807, a);
        Draw.gradientRect(x, y, width, height, new int[]{i, i, 16777215, 16777215}, radius);
    }

    public static void rainbow(float x, float y, float width, float height, float radius, float a) {
        int[] aint = new int[]{-65536, -256, -16711936, -16711681, -16776961, -65281, -65536};
        float f = width / 6.0F;

        for (int i = 0; i < 6; i++) {
            float radius2 = i == 0 ? radius : 0.0F;
            float radius3 = i == 5 ? radius : 0.0F;
            int j = tint(aint[i], a);
            int k = tint(aint[i + 1], a);
            Draw.gradientRect(x + (float)i * f, y, f + (i < 5 ? 0.5F : 0.0F), height, new int[]{j, k, k, j}, radius2, radius3, radius3, radius2);
        }
    }

    public static void toggle(float x, float y, float width, float height, float on, float hover, float var6, float scale, float a) {
        float on2 = Math.clamp(on, 0.0F, 1.0F);
        float deltaOn = Math.clamp(on - on2, -0.3F, 0.3F);
        float progress = on2 * on2 * (3.0F - 2.0F * on2);
        float radius = height / 2.0F;
        lift(x, y, width, height, radius, 0.09F + 0.05F * hover, a);
        if (progress > 0.004F) {
            Draw.gradientLR(x, y, width, height, tint(soft(accent), a * progress), tint(soft(accentEnd), a * progress), radius);
        }

        rim(x, y, width, height, radius, 352321535, a);
        float f4 = 1.2F * scale;
        float f5 = height - 2.0F * f4;
        float f6 = width - 2.0F * f4 - f5;
        float f7 = var6 * 2.6F * scale + on2 * (1.0F - on2) * 7.0F * scale;
        float f8 = Math.abs(deltaOn) * f5 * 0.8F;
        float x2 = x + f4 + f6 * on2 - f7 * on2;
        float width2 = f5 + f7 - f8;
        if (deltaOn > 0.0F) {
            x2 += f8;
        }

        float f11 = f8 * 0.35F;
        Draw.rect(x2, y + f4 - f11 / 2.0F, width2, f5 + f11, tint(mix(-771751937, -1, progress), a), (f5 + f11) / 2.0F);
    }

    public static void toggle(float x, float y, float width, float height, float on, float hover, float scale, float a) {
        toggle(x, y, width, height, on, hover, 0.0F, scale, a);
    }

    public static void accentIcon(String text, float centerX, float centerY, float size, int from, float progress, float a) {
        Unnamed_Dcx.drawGradient(text, centerX, centerY, size, tint(mix(from, accent, progress), a), tint(mix(from, accentEnd, progress), a));
    }

    public static float glide(float step) {
        return 1.0F - (float)Math.sqrt((double)(1.0F - step));
    }

    public static int accentEnd() {
        return accentEnd;
    }

    public static void scrollbar(WindowFrame main, float height, float var2, float var3, float scale, float a) {
        if (!(var3 <= 0.0F)) {
            float height2 = Math.max(14.0F * scale, main.h() * main.h() / height);
            float y = main.y() + (main.h() - height2) * var2 / var3;
            Draw.rect(main.right() + 2.2F * scale, y, 1.4F * scale, height2, tint(788529151, a), 0.7F * scale);
        }
    }

    public static void thumb(WindowFrame windowFrame, float scale, float a) {
        drawAccentGradient(windowFrame, 0.29F, 0.2F, scale, a);
    }

    public static int onAccent() {
        int i = mix(accent, accentEnd, 0.5F);
        float f = ((float)(i >> 16 & 0xFF) * 0.299F + (float)(i >> 8 & 0xFF) * 0.587F + (float)(i & 0xFF) * 0.114F) / 255.0F;
        return f > 0.55F ? -16381941 : -1;
    }

    public static void tile(String icon, float x, float y, float width, float on, float a) {
        float on2 = Math.clamp(on, 0.0F, 1.0F);
        lit(x, y, width, width, width * 0.29F, a * on2);
        Unnamed_Dcx.draw(icon, x + width / 2.0F, y + width / 2.0F, width * (0.74F - 0.1F * on2), tint(mix(-1107296257, -16381941, on2), a));
    }

    public static void panel(float x, float y, float width, float height, float progress, float hover, float scale, float alpha) {
        int fill = mix(1241513984, 536870911, 0.6F * progress + 0.35F * hover * (1.0F - progress));
        card(x, y, width, height, fill, mix(16777215, 654311423, progress), scale, alpha);
    }

    public static void panel(WindowFrame main, float progress, float hover, float scale, float a) {
        panel(main.x(), main.y(), main.w(), main.h(), progress, hover, scale, a);
    }

    public static void well(float x, float y, float width, float height, float radius, float a) {
        Draw.rect(x, y, width, height, tint(1795162112, a), radius);
    }

    public static int menu() {
        return 0xFF000000 | mix(surface, -1, 0.04F) & 16777215;
    }

    public static void sliderKnob(float x, float var1, float hover, float var3, float scale, float a) {
        float width = 8.0F * scale * (1.0F + 0.16F * hover + 0.34F * var3);
        float clamped = Math.clamp(var3, 0.0F, 1.0F);
        if (clamped > 0.01F) {
            float width2 = width + 7.0F * scale * clamped;
            Draw.rect(x - width2 / 2.0F, var1 - width2 / 2.0F, width2, width2, tint(mix(accent, accentEnd, 0.5F), a * 0.24F * clamped), width2 / 2.0F);
        }

        Draw.rect(x - width / 2.0F, var1 - width / 2.0F, width, width, tint(-1, a), width / 2.0F);
    }

    private static int shiftHue(int to, float var1) {
        float[] afloat = Color.RGBtoHSB(to >> 16 & 0xFF, to >> 8 & 0xFF, to & 0xFF, null);
        return 0xFF000000 | Color.HSBtoRGB(afloat[0], afloat[1] * 1.15F, var1) & 16777215;
    }

    public static void accentCard(WindowFrame windowFrame, float scale, float a) {
        drawAccentGradient(windowFrame, 0.26F, 0.25F, scale, a);
    }

    public static void fadeOut(WindowFrame windowFrame, WindowFrame window, float a) {
        int color = mix(surface, to, (windowFrame.x() - window.x()) / window.w());
        int color2 = mix(surface, to, (windowFrame.right() - window.x()) / window.w());
        Draw.gradientRect(windowFrame.x(), windowFrame.y(), windowFrame.w(), windowFrame.h(), new int[]{color & 16777215, color2 & 16777215, tint(color2, a), tint(color, a)}, 0.0F);
    }

    public static void accentFill(float x, float y, float width, float height, float progress, float radius, float a) {
        Draw.gradientLR(x, y, width, height, tint(accent, a), tint(mix(accent, accentEnd, progress), a), radius);
    }

    private static void drawAccentGradient(WindowFrame windowFrame, float var1, float var2, float scale, float a) {
        float radius = Math.min(6.0F * scale, windowFrame.h() * 0.29F);
        Draw.gradientRect(
            windowFrame.x(),
            windowFrame.y(),
            windowFrame.w(),
            windowFrame.h(),
            new int[]{
                tint(shiftHue(surface, var1), a),
                tint(shiftHue(to, var1), a),
                tint(shiftHue(to, var2), a),
                tint(shiftHue(surface, var2), a)
            },
            radius
        );
        rim(windowFrame.x(), windowFrame.y(), windowFrame.w(), windowFrame.h(), radius, 318767103, a);
    }

    private static int adjustAccent(int accentEnd) {
        float[] afloat = Color.RGBtoHSB(accentEnd >> 16 & 0xFF, accentEnd >> 8 & 0xFF, accentEnd & 0xFF, null);
        float clamped = Math.clamp(afloat[1] / 0.2F, 0.0F, 1.0F);
        float f1 = clamped * clamped * (3.0F - 2.0F * clamped);
        float f2 = 0.03F + (Math.min(0.38F, 0.25F + afloat[1] * 0.17F) - 0.03F) * f1;
        return 0xFF000000 | Color.HSBtoRGB(afloat[0], f2, 0.175F) & 16777215;
    }

    public static void lift(float x, float y, float width, float height, float radius, float strength, float alpha) {
        if (strength * alpha > 0.002F) {
            Draw.rect(x, y, width, height, tint(-1, strength * alpha), radius);
        }
    }

    public static int accent() {
        return accent;
    }

    public static void keycap(float x, float y, float width, float height, String text, float size, boolean listening, float scale, float alpha) {
        keycap(null, x, y, width, height, text, size, listening, scale, alpha);
    }

    public static void keycap(Object module, float x, float y, float width, float height, String text, float size, boolean listening, float scale, float alpha) {
        float f = listening ? 1.0F : 0.0F;
        float f1 = 0.0F;
        float width2 = width;
        if (module != null) {
            ScrollBar.Inner_ht ifAbsent = MAP.computeIfAbsent(module, object -> new ScrollBar.Inner_ht(listening, width / scale));
            if (ifAbsent.listening != listening) {
                ifAbsent.listening = listening;
                ifAbsent.pop.push(listening ? 7.0 : 9.0);
            }

            f = Math.clamp(ifAbsent.lit.setOwner((double)f).getFloat(), 0.0F, 1.0F);
            f1 = ifAbsent.pop.setOwner(0.0).getFloat();
            width2 = Math.max(height, ifAbsent.width.setOwner((double)(width / scale)).getFloat() * scale);
        }

        float f14 = 1.0F + 0.12F * f1;
        float width3 = width2 * f14;
        float height2 = height * f14;
        float centerX = x + width - width2 / 2.0F;
        float centerY = y + height / 2.0F;
        float x2 = centerX - width3 / 2.0F;
        float y2 = centerY - height2 / 2.0F;
        float radius = 3.0F * scale * f14;
        if (f < 0.995F) {
            lift(x2, y2, width3, height2, radius, (0.07F + 0.06F * size) * (1.0F - f), alpha);
        }

        if (f > 0.005F) {
            float f10 = listening ? (float)(Math.sin((double)System.nanoTime() / 1.0E9 * 4.0) * 0.5 + 0.5) : 1.0F;
            lit(x2, y2, width3, height2, radius, alpha * f * (0.42F + 0.28F * f10));
        }

        rim(x2, y2, width3, height2, radius, 352321535, alpha);
        if (!listening) {
            int color = mix(-1107296257, -1, f);
            if (text.isEmpty()) {
                Draw.rect(centerX - 2.0F * scale, centerY - 0.35F * scale, 4.0F * scale, 0.7F * scale, tint(-1962934273, alpha * 0.8F), 0.35F * scale);
            } else {
                center(FontRegistry.sf_bold, text, centerX, centerY, 7.4F * scale * f14, tint(color, alpha));
            }
        } else {
            float f15 = (float)System.nanoTime() / 1.0E9F * 7.5F;
            float width4 = 1.6F * scale;

            for (int i = 0; i < 3; i++) {
                float sin = Math.max(0.0F, (float)Math.sin((double)(f15 - (float)i * 0.85F)));
                float x3 = centerX + (float)(i - 1) * 3.2F * scale - width4 / 2.0F;
                Draw.rect(x3, centerY - width4 / 2.0F - sin * 1.7F * scale, width4, width4, tint(-1, alpha * f), width4 / 2.0F);
            }
        }
    }

    public static float capY(Font font, float centerY, float size) {
        return centerY - font.getInkCenterY("H", size);
    }

    public static void checkbox(float x, float y, float width, float progress, float var4, float scale, float a) {
        float progress2 = Math.clamp(progress, 0.0F, 1.0F);
        Draw.rect(x, y, width, width, tint(mix(939524096, 536870911, var4 * 0.4F), a * (1.0F - progress2)), 2.5F * scale);
        if (progress2 > 0.02F) {
            Draw.gradientLR(x, y, width, width, tint(light(accent), a * progress2), tint(light(accentEnd), a * progress2), 2.5F * scale);
        }

        rim(x, y, width, width, 2.5F * scale, 738197503, a * (1.0F - progress2));
        if (progress2 > 0.02F) {
            Unnamed_Dcx.check(x + width / 2.0F, y + width / 2.0F, width * 0.72F * (0.7F + 0.3F * progress2), tint(-16381941, a * progress2));
        }
    }

    public static void card(WindowFrame frame, int fill, int outline, float scale, float alpha) {
        card(frame.x(), frame.y(), frame.w(), frame.h(), fill, outline, scale, alpha);
    }

    public static void card(float x, float y, float width, float height, int fill, int outline, float scale, float alpha) {
        Draw.roundedWidget(x, y, width, height, Math.min(6.0F * scale, height * 0.29F), tint(fill, alpha), tint(outline, alpha));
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

        public Inner_ht(boolean listening, float index) {
            this.listening = listening;
            this.lit = new Spring(listening ? 1.0 : 0.0, 0.26, 1.0);
            this.width = new Spring((double)index, 0.3, 0.8);
        }
    }
}
