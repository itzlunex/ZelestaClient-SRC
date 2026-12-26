package zelesta.topka.other.screen.clickgui;

import java.awt.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.anim.Spring;
import zelesta.topka.other.screen.InputOverlay;
import zelesta.topka.other.theme.CustomThemeManager;
import zelesta.topka.other.theme.ThemeColors;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.Unnamed_Dcx;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class ThemesPage extends FramePage {
    private static final int INT_VALUE = 3;
    private static final float FLOAT_VALUE = 72.0F;
    private static final float FLOAT_VALUE_2 = 5.0F;
    private static final float FLOAT_VALUE_3 = 44.0F;
    private static final List<String> LIST = List.of("Solid", "Gradient", "Rainbow");
    private static final List<String> LIST_2 = List.of("Shifting", "Static");
    private final FramePage.Inner_ez innerEz = new FramePage.Inner_ez(32);
    private final FramePage.Inner_ez innerEz2 = new FramePage.Inner_ez(7);
    private final float[] floatValues = new float[3];
    private final Map<String, ThemesPage.Inner_gg> map = new HashMap<>();
    private final ThemesPage.Inner_gg innerGg = new ThemesPage.Inner_gg(false);
    private final Spring[] springs = new Spring[]{new Spring(1.0, 0.3, 0.62), new Spring(0.0, 0.3, 0.62)};
    private final Spring spring = new Spring(1.0, 0.36, 0.72);
    private final Spring spring2 = new Spring(0.5, 0.2, 0.86);
    private final Spring spring3 = new Spring(0.5, 0.2, 0.86);
    private final Spring spring4 = new Spring(0.5, 0.2, 0.86);
    private final Spring spring5 = new Spring(1.0, 0.32, 0.78);
    private final Spring spring6 = new Spring(1.0, 0.3, 0.8);
    private ThemeColors.Mode mode = ThemeColors.Mode.TWO_COLORS;
    private String text;
    private int intValue;
    private int intValue2;
    private int intValue3;
    private int intValue4;
    private boolean flag;
    private boolean flag2;
    private boolean flag3;

    @Override
    public String icon() {
        return "#7";
    }

    private void priv_qqp(CustomThemeManager.Theme var1) {
        ThemeColors.Mode themecolors$mode = ThemeColors.getMode();
        boolean flagx = themecolors$mode == ThemeColors.Mode.TWO_COLORS;
        boolean flag1 = themecolors$mode == ThemeColors.Mode.RAINBOW;
        if (!flagx) {
            this.intValue = 0;
        }

        int i = this.intValue == 0 ? ThemeColors.getColor1() : ThemeColors.getColor2();
        if (!this.flag || this.intValue2 != i) {
            this.priv_uqp(i);
        }

        float f = ScrollBar.glide(this.step);
        this.intValue3 = ScrollBar.mix(this.intValue3, ThemeColors.getColor1() | 0xFF000000, f);
        this.intValue4 = ScrollBar.mix(this.intValue4, (flagx ? ThemeColors.getColor2() : ThemeColors.getColor1()) | 0xFF000000, f);
        float f1 = this.side.x() + 8.0F * this.s;
        float f2 = this.side.w() - 16.0F * this.s;
        float f3 = this.side.y() + 8.0F * this.s;
        this.field(
            new WindowFrame(f1, f3, f2 - 42.0F * this.s, 18.0F * this.s),
            this.innerEz,
            var1 == null ? "Unsaved colors" : "Theme name",
            "#36",
            () -> this.priv_wqp(var1)
        );
        this.button(
            "duplicate",
            new WindowFrame(f1 + f2 - 39.0F * this.s, f3, 18.0F * this.s, 18.0F * this.s),
            "#1",
            "",
            FramePage.Mode_er.NORMAL,
            var1 == null ? null : () -> this.priv_pqp(var1)
        );
        this.button(
            "delete",
            new WindowFrame(f1 + f2 - 18.0F * this.s, f3, 18.0F * this.s, 18.0F * this.s),
            "#34",
            "",
            FramePage.Mode_er.DANGER,
            var1 == null ? null : () -> this.priv_lqp(var1)
        );
        f3 += 26.0F * this.s;
        this.priv_rqp(f1, f3, f2, 18.0F * this.s, themecolors$mode);
        f3 += 26.0F * this.s;
        float f4 = Math.max(60.0F * this.s, this.side.bottom() - 8.0F * this.s - 25.0F * this.s - 8.0F * this.s - 75.0F * this.s - 22.0F * this.s - f3);
        this.priv_zqp(f1, f3, f2, f4, i, flag1);
        f3 += f4 + 22.0F * this.s;
        Draw.rect(f1, f3, 18.0F * this.s, 18.0F * this.s, ScrollBar.tint(i | 0xFF000000, this.a * (flag1 ? 0.4F : 1.0F)), 4.5F * this.s);
        ScrollBar.rim(f1, f3, 18.0F * this.s, 18.0F * this.s, 4.5F * this.s, 352321535, this.a);
        this.field(new WindowFrame(f1 + 22.0F * this.s, f3, f2 - 22.0F * this.s, 18.0F * this.s), this.innerEz2, "#RRGGBB", null, this::priv_oqp);
        f3 += 25.0F * this.s;
        this.segmented(
            "mode",
            new WindowFrame(f1, f3, f2, 17.0F * this.s),
            LIST,
            flag1 ? 2 : (flagx ? 1 : 0),
            8.0F,
            var1x -> this.priv_eqp(var1x == 0 ? ThemeColors.Mode.ONE_COLOR : (var1x == 1 ? ThemeColors.Mode.TWO_COLORS : ThemeColors.Mode.RAINBOW))
        );
        f3 += 25.0F * this.s;
        float f5 = this.a;
        this.a = this.a * this.spring6.setOwner(flagx ? 1.0 : 0.35).getFloat();
        this.segmented(
            "flow",
            new WindowFrame(f1, f3, f2, 17.0F * this.s),
            LIST_2,
            ThemeColors.getFlow() == ThemeColors.Flow.STATIC ? 1 : 0,
            8.0F,
            var1x -> this.priv_iqp(var1x == 1 ? ThemeColors.Flow.STATIC : ThemeColors.Flow.SHIFTING)
        );
        this.a = f5;
        f3 += 25.0F * this.s;
        this.priv_sqp(new WindowFrame(f1, f3, f2, 25.0F * this.s));
    }

    private static String priv_mqp(String var0) {
        int i = 2;

        while (true) {
            String s = var0 + " " + i;
            if (!CustomThemeManager.nameInUse(s, null)) {
                return s;
            }

            i++;
        }
    }

    private void priv_vqp() {
        int i = Color.HSBtoRGB(this.floatValues[0], this.floatValues[1], this.floatValues[2]);
        this.priv_gqp(i);
        this.intValue2 = i;
        this.innerEz2.set(String.format(Locale.ROOT, "#%06X", i & 16777215));
    }

    private WindowFrame priv_cqp(WindowFrame var1, ThemesPage.Inner_gg var2, int var3, boolean var4) {
        float f = Math.clamp(var2.enter.setOwner(1.0).getFloat(), 0.0F, 1.2F);
        float f1 = Math.clamp(this.enter(var3) * 1.4F, 0.0F, 1.0F);
        if (f1 < 1.0F) {
            var2.enter.snap(0.0);
        }

        float f2 = var2.press.setOwner(0.0).getFloat();
        float f3 = (f2 * 3.2F - (var4 ? 0.6F : 0.0F)) * this.s + (1.0F - f) * 6.0F * this.s;
        return new WindowFrame(var1.x() + f3, var1.y() + f3 + (1.0F - f) * 10.0F * this.s, var1.w() - f3 * 2.0F, var1.h() - f3 * 2.0F);
    }

    private void priv_tqp(CustomThemeManager.Theme var1) {
        List list = CustomThemeManager.getThemes();
        float f = 5.0F * this.s;
        float f1 = (this.main.w() - f * 2.0F) / 3.0F;
        float f2 = 72.0F * this.s;
        int i = list.size() + 1;
        int j = (i + 3 - 1) / 3;
        float f3 = this.listOffset(this.main, (float)j * f2 + (float)(j - 1) * f);
        this.beginClip(
            new WindowFrame(this.main.x() - 2.0F * this.s, this.main.y() - 2.0F * this.s, this.main.w() + 4.0F * this.s, this.main.h() + 4.0F * this.s)
        );

        for (int k = 0; k < i; k++) {
            WindowFrame windowframe = new WindowFrame(this.main.x() + (float)(k % 3) * (f1 + f), this.main.y() + (float)(k / 3) * (f2 + f) - f3, f1, f2);
            if (!(windowframe.bottom() < this.main.y()) && !(windowframe.y() > this.main.bottom())) {
                if (k == list.size()) {
                    this.priv_dqp(windowframe, k);
                } else {
                    CustomThemeManager.Theme customthememanager$theme = (CustomThemeManager.Theme)list.get(k);
                    this.priv_jqp(windowframe, customthememanager$theme, customthememanager$theme == var1, k, list.size());
                }
            }
        }

        this.endClip();
    }

    private void priv_kqp(float var1, float var2, float var3, float var4, float var5, ThemeColors.Mode var6, int var7, int var8, float var9) {
        if (var6 == ThemeColors.Mode.RAINBOW) {
            ScrollBar.rainbow(var1, var2, var3, var4, var5, this.a * var9);
        } else {
            Draw.gradientLR(var1, var2, var3, var4, ScrollBar.tint(var7, this.a * var9), ScrollBar.tint(var8, this.a * var9), var5);
        }
    }

    private void priv_uqp(int var1) {
        this.intValue2 = var1;
        this.flag = true;
        Color.RGBtoHSB(var1 >> 16 & 0xFF, var1 >> 8 & 0xFF, var1 & 0xFF, this.floatValues);
        this.innerEz2.set(String.format(Locale.ROOT, "#%06X", var1 & 16777215));
    }

    private void priv_iqp(ThemeColors.Flow var1) {
        ThemeColors.setFlow(var1);
        if (ThemeColors.getMode() != ThemeColors.Mode.TWO_COLORS) {
            this.priv_eqp(ThemeColors.Mode.TWO_COLORS);
        }
    }

    private void priv_jqp(WindowFrame var1, CustomThemeManager.Theme var2, boolean var3, int var4, int var5) {
        ThemesPage.Inner_gg themespage$inner_gg = this.map.computeIfAbsent(var2.name, var1x -> new ThemesPage.Inner_gg(var3));
        boolean flagx = this.hovered(var1);
        WindowFrame windowframe = this.priv_cqp(var1, themespage$inner_gg, var4, flagx);
        float f = Math.clamp(themespage$inner_gg.on.setOwner(var3 ? 1.0 : 0.0).getFloat(), 0.0F, 1.15F);
        String s = var2.name;
        float f1 = this.hover("tile " + s, var1);
        int i = var2.color1 | 0xFF000000;
        int j = (var2.mode == ThemeColors.Mode.ONE_COLOR ? var2.color1 : var2.color2) | 0xFF000000;
        int k = ScrollBar.mix(352321535, ScrollBar.accent(), Math.min(f, 1.0F) * 0.9F);
        ScrollBar.card(windowframe, ScrollBar.mix(ScrollBar.deep(), -1, 0.045F + 0.03F * f1), k, this.s, this.a);
        WindowFrame windowframe1 = new WindowFrame(
            windowframe.x() + 4.0F * this.s,
            windowframe.y() + 4.0F * this.s,
            windowframe.w() - 8.0F * this.s,
            44.0F * this.s * windowframe.h() / (72.0F * this.s)
        );
        float f2 = themespage$inner_gg.fill.setOwner(flagx ? 0.86 : (var3 ? 0.62 : 0.42)).getFloat();
        this.priv_hqp(windowframe1, var2.mode, i, j, f2, var3);
        float f3 = (windowframe1.bottom() + windowframe.bottom()) / 2.0F;
        float f4 = 9.0F * this.s * Math.clamp(f, 0.0F, 1.15F);
        float f5 = windowframe.w() - 16.0F * this.s - (f > 0.02F ? 12.0F * this.s : 0.0F);
        ScrollBar.label(
            FontRegistry.sf_bold,
            var2.name,
            windowframe.x() + 8.0F * this.s,
            f3,
            8.6F * this.s,
            f5,
            ScrollBar.tint(ScrollBar.mix(-1107296257, -1, Math.max(Math.min(f, 1.0F), f1)), this.a)
        );
        if (f > 0.02F) {
            float f6 = windowframe.right() - 8.0F * this.s - 4.5F * this.s;
            Draw.rect(f6 - f4 / 2.0F, f3 - f4 / 2.0F, f4, f4, ScrollBar.tint(-1, this.a * Math.min(f, 1.0F)), f4 / 2.0F);
            Unnamed_Dcx.check(f6, f3, f4 * 0.7F, ScrollBar.tint(-16381941, this.a * Math.min(f, 1.0F)));
        }

        this.action(var1, () -> {
            themespage$inner_gg.press.push(9.0);
            if (!var3) {
                CustomThemeManager.apply(var2.name);
                this.flag = false;
                UiSoundPlayer.theme(var4, var5);
            }
        });
    }

    private void priv_hqp(WindowFrame var1, ThemeColors.Mode var2, int var3, int var4, float var5, boolean var6) {
        float f = 4.5F * this.s;
        Draw.rect(var1.x(), var1.y(), var1.w(), var1.h(), ScrollBar.tint(1543503872, this.a), f);
        if (var2 == ThemeColors.Mode.RAINBOW) {
            ScrollBar.rainbow(var1.x(), var1.y(), var1.w(), var1.h(), f, this.a * 0.16F);
        } else {
            Draw.gradientLR(var1.x(), var1.y(), var1.w(), var1.h(), ScrollBar.tint(var3, this.a * 0.16F), ScrollBar.tint(var4, this.a * 0.16F), f);
        }

        float f1 = var1.x() + 6.0F * this.s;
        float f2 = var1.y() + 6.0F * this.s;
        float f3 = 13.0F * this.s;
        this.priv_kqp(f1, f2, f3, f3, f3 * 0.29F, var2, var3, var4, 1.0F);
        Unnamed_Dcx.draw("A", f1 + f3 / 2.0F, f2 + f3 / 2.0F, f3 * 0.66F, ScrollBar.tint(-16381941, this.a));
        Draw.rect(f1 + f3 + 5.0F * this.s, f2 + 2.6F * this.s, var1.w() * 0.32F, 3.0F * this.s, ScrollBar.tint(-1929379841, this.a), 1.5F * this.s);
        Draw.rect(f1 + f3 + 5.0F * this.s, f2 + 8.0F * this.s, var1.w() * 0.2F, 2.4F * this.s, ScrollBar.tint(1090519039, this.a), 1.2F * this.s);
        float f4 = 16.0F * this.s;
        float f5 = 9.0F * this.s;
        float f6 = var1.right() - 6.0F * this.s - f4;
        float f7 = f2 + f3 / 2.0F - f5 / 2.0F;
        this.priv_kqp(f6, f7, f4, f5, f5 / 2.0F, var2, var3, var4, 1.0F);
        float f8 = f5 - 3.0F * this.s;
        Draw.rect(f6 + f4 - 1.5F * this.s - f8, f7 + 1.5F * this.s, f8, f8, ScrollBar.tint(-1, this.a), f8 / 2.0F);
        float f9 = var1.bottom() - 8.0F * this.s;
        float f10 = var1.x() + 8.0F * this.s;
        float f11 = var1.w() - 16.0F * this.s;
        Draw.rect(f10, f9 - 1.6F * this.s, f11, 3.2F * this.s, ScrollBar.tint(1711276032, this.a), 1.6F * this.s);
        float f12 = Math.clamp(var5, 0.0F, 1.0F);
        this.priv_kqp(f10, f9 - 1.6F * this.s, Math.max(3.2F * this.s, f11 * f12), 3.2F * this.s, 1.6F * this.s, var2, var3, var4, 1.0F);
        float f13 = (var6 ? 7.0F : 6.0F) * this.s;
        Draw.rect(f10 + f11 * f12 - f13 / 2.0F, f9 - f13 / 2.0F, f13, f13, ScrollBar.tint(-1, this.a), f13 / 2.0F);
    }

    private static CustomThemeManager.Theme priv_xqp() {
        String s = CustomThemeManager.getActiveThemeName();
        ThemeColors.Mode themecolors$mode = ThemeColors.getMode();

        for (CustomThemeManager.Theme customthememanager$theme : CustomThemeManager.getThemes()) {
            if (customthememanager$theme.name.equalsIgnoreCase(s)
                && themecolors$mode == customthememanager$theme.mode
                && (
                    themecolors$mode == ThemeColors.Mode.RAINBOW
                        || customthememanager$theme.color1 == ThemeColors.getColor1()
                            && (themecolors$mode == ThemeColors.Mode.ONE_COLOR || customthememanager$theme.color2 == ThemeColors.getColor2())
                )) {
                return customthememanager$theme;
            }
        }

        return null;
    }

    private void priv_oqp() {
        String s = this.innerEz2.text.strip().replaceFirst("^#", "");
        if (!s.matches("[0-9A-Fa-f]{6}")) {
            this.priv_uqp(this.intValue2);
            UiSoundPlayer.editCancel();
        } else {
            int i = 0xFF000000 | Integer.parseInt(s, 16);
            this.priv_gqp(i);
            this.priv_uqp(i);
            UiSoundPlayer.editCommit();
        }
    }

    private void priv_dqp(WindowFrame var1, int var2) {
        boolean flagx = this.hovered(var1);
        WindowFrame windowframe = this.priv_cqp(var1, this.innerGg, var2, flagx);
        float f = this.hover("adder", var1);
        ScrollBar.card(windowframe, ScrollBar.mix(1241513984, 536870911, f), 352321535, this.s, this.a);
        float f1 = (14.0F + 2.0F * f) * this.s;
        float f2 = windowframe.cy() - 6.0F * this.s;
        Draw.rect(
            windowframe.cx() - f1 / 2.0F, f2 - f1 / 2.0F, f1, f1, ScrollBar.tint(ScrollBar.mix(587202559, ScrollBar.accent(), f * 0.9F), this.a), f1 / 2.0F
        );
        Unnamed_Dcx.draw("#31", windowframe.cx(), f2, f1 * (0.6F + f * 0.05F), ScrollBar.tint(ScrollBar.mix(-1107296257, -16381941, f), this.a));
        ScrollBar.center(
            FontRegistry.sf_medium,
            "Save current colors",
            windowframe.cx(),
            windowframe.cy() + 12.0F * this.s,
            7.8F * this.s,
            ScrollBar.tint(ScrollBar.mix(-1962934273, -1, f), this.a)
        );
        this.action(var1, () -> {
            this.innerGg.press.push(9.0);
            this.priv_fqp();
        });
    }

    private void priv_eqp(ThemeColors.Mode var1) {
        ThemeColors.Mode themecolors$mode = ThemeColors.getMode();
        if (themecolors$mode != ThemeColors.Mode.RAINBOW) {
            this.mode = themecolors$mode;
        }

        if (themecolors$mode != var1) {
            if (var1 == ThemeColors.Mode.TWO_COLORS && themecolors$mode == ThemeColors.Mode.ONE_COLOR && ThemeColors.getColor2() == ThemeColors.getColor1()) {
                float[] afloat = Color.RGBtoHSB(ThemeColors.getColor1() >> 16 & 0xFF, ThemeColors.getColor1() >> 8 & 0xFF, ThemeColors.getColor1() & 0xFF, null);
                ThemeColors.setColor2(0xFF000000 | Color.HSBtoRGB((afloat[0] + 0.16F) % 1.0F, afloat[1], afloat[2]));
            }

            CustomThemeManager.clearActive();
            ThemeColors.setMode(var1);
            this.intValue = 0;
            this.flag = false;
        }
    }

    private void priv_gqp(int var1) {
        CustomThemeManager.clearActive();
        if (this.intValue == 0) {
            ThemeColors.setColor1(var1);
        }

        if (this.intValue == 1 || ThemeColors.getMode() == ThemeColors.Mode.ONE_COLOR) {
            ThemeColors.setColor2(var1);
        }
    }

    private void priv_sqp(WindowFrame var1) {
        boolean flagx = this.spring5.owner() > 0.5;
        float f = this.spring5.getFloat();
        ScrollBar.panel(var1, Math.clamp(f, 0.0F, 1.0F), this.hover("preview", var1), this.s, this.a);
        ScrollBar.tile("A", var1.x() + 5.0F * this.s, var1.y() + 4.5F * this.s, 16.0F * this.s, f, this.a);
        ScrollBar.label(
            FontRegistry.sf_bold, "Attack Aura", var1.x() + 26.0F * this.s, var1.cy(), 8.6F * this.s, var1.w() - 54.0F * this.s, ScrollBar.tint(-1, this.a)
        );
        ScrollBar.toggle(var1.right() - 25.0F * this.s, var1.cy() - 5.5F * this.s, 19.0F * this.s, 11.0F * this.s, f, 0.0F, this.s, this.a);
        this.action(var1, () -> {
            this.spring5.setOwner(flagx ? 0.0 : 1.0);
            UiSoundPlayer.toggle(!flagx);
        });
    }

    private void priv_zqp(float var1, float var2, float var3, float var4, int var5, boolean var6) {
        float f = this.a * (var6 ? 0.35F : 1.0F);
        int i = Color.HSBtoRGB(this.floatValues[0], 1.0F, 1.0F);
        float f1 = 4.5F * this.s;
        Draw.gradientLR(var1, var2, var3, var4, ScrollBar.tint(-1, f), ScrollBar.tint(i | 0xFF000000, f), f1);
        Draw.gradientRect(var1, var2, var3, var4, new int[]{0, 0, ScrollBar.tint(-16777216, f), ScrollBar.tint(-16777216, f)}, f1);
        ScrollBar.rim(var1, var2, var3, var4, f1, 352321535, f);
        if (!this.flag3) {
            this.spring2.snap((double)Math.clamp(this.floatValues[1], 0.03F, 0.97F));
            this.spring3.snap((double)Math.clamp(1.0F - this.floatValues[2], 0.04F, 0.96F));
            this.spring4.snap((double)this.floatValues[0]);
            this.flag3 = true;
        }

        float f2 = var1 + Math.clamp(this.spring2.setOwner((double)Math.clamp(this.floatValues[1], 0.03F, 0.97F)).getFloat(), 0.0F, 1.0F) * var3;
        float f3 = var2 + Math.clamp(this.spring3.setOwner((double)Math.clamp(1.0F - this.floatValues[2], 0.04F, 0.96F)).getFloat(), 0.0F, 1.0F) * var4;
        float f4 = (this.flag2 ? 6.8F : 5.5F) * this.s;
        Draw.rect(f2 - f4, f3 - f4, f4 * 2.0F, f4 * 2.0F, ScrollBar.tint(-1, f), f4);
        Draw.rect(
            f2 - f4 + 1.7F * this.s,
            f3 - f4 + 1.7F * this.s,
            (f4 - 1.7F * this.s) * 2.0F,
            (f4 - 1.7F * this.s) * 2.0F,
            ScrollBar.tint(var5 | 0xFF000000, f),
            f4 - 1.7F * this.s
        );
        float f5 = var2 + var4 + 8.0F * this.s;
        ScrollBar.rainbow(var1, f5, var3, 6.0F * this.s, 3.0F * this.s, f);
        float f6 = var1 + 4.0F * this.s + Math.clamp(this.spring4.setOwner((double)this.floatValues[0]).getFloat(), 0.0F, 1.0F) * (var3 - 8.0F * this.s);
        Draw.rect(f6 - 5.0F * this.s, f5 - 2.0F * this.s, 10.0F * this.s, 10.0F * this.s, ScrollBar.tint(-1, f), 5.0F * this.s);
        Draw.rect(f6 - 3.2F * this.s, f5 - 0.2F * this.s, 6.4F * this.s, 6.4F * this.s, ScrollBar.tint(i | 0xFF000000, f), 3.2F * this.s);
        if (!var6) {
            this.draggable(new WindowFrame(var1, var2, var3, var4), (var1x, var2x) -> {
                this.flag2 = true;
                this.floatValues[1] = var1x;
                this.floatValues[2] = 1.0F - var2x;
                this.priv_vqp();
            });
            this.draggable(new WindowFrame(var1, f5 - 5.0F * this.s, var3, 16.0F * this.s), (var2x, var3xx) -> {
                this.flag2 = true;
                this.floatValues[0] = Math.clamp((var2x * var3 - 4.0F * this.s) / (var3 - 8.0F * this.s), 0.0F, 0.999F);
                this.priv_vqp();
            });
        }
    }

    private void priv_fqp() {
        String s = this.innerEz.text.strip();
        if (s.isEmpty() || CustomThemeManager.nameInUse(s, null)) {
            s = priv_mqp(s.isEmpty() ? "Theme" : s);
        }

        if (CustomThemeManager.saveCurrentAs(s)) {
            CustomThemeManager.apply(s);
            UiSoundPlayer.editCommit();
        }
    }

    private void priv_wqp(CustomThemeManager.Theme var1) {
        if (var1 == null) {
            this.priv_fqp();
        } else if (CustomThemeManager.update(var1, this.innerEz.text, var1.mode, var1.color1, var1.color2)) {
            UiSoundPlayer.editCommit();
        } else {
            this.innerEz.set(var1.name);
            UiSoundPlayer.editCancel();
        }
    }

    private void priv_pqp(CustomThemeManager.Theme var1) {
        String s = priv_mqp(var1.name);
        if (CustomThemeManager.saveCurrentAs(s)) {
            CustomThemeManager.apply(s);
        }
    }

    private void priv_lqp(CustomThemeManager.Theme var1) {
        String s = var1.name;
        InputOverlay.show("Delete theme", "Delete " + s + "?", () -> CustomThemeManager.delete(var1.name));
    }

    @Override
    public String title() {
        return "Themes";
    }

    @Override
    public void opened() {
        super.opened();
        this.intValue = 0;
        this.flag = false;
        this.text = null;
        this.intValue3 = ThemeColors.getColor1() | 0xFF000000;
        this.intValue4 = ThemeColors.getColor2() | 0xFF000000;
        this.flag3 = false;
    }

    @Override
    public void mouseReleased(int var1) {
        if (var1 == 0 && this.flag2) {
            this.flag2 = false;
            UiSoundPlayer.sliderRelease();
        }

        super.mouseReleased(var1);
    }

    @Override
    public void draw() {
        CustomThemeManager.Theme customthememanager$theme = priv_xqp();
        String s = customthememanager$theme == null ? "" : customthememanager$theme.name;
        if (!s.equals(this.text)) {
            this.text = s;
            this.innerEz.set(s);
        }

        int i = CustomThemeManager.getThemes().size();
        ScrollBar.right(
            FontRegistry.sf_regular,
            i == 1 ? "1 saved theme" : i + " saved themes",
            this.head.right(),
            this.head.cy(),
            7.8F * this.s,
            ScrollBar.tint(-1962934273, this.a)
        );
        this.priv_tqp(customthememanager$theme);
        this.priv_qqp(customthememanager$theme);
    }

    private void priv_rqp(float var1, float var2, float var3, float var4, ThemeColors.Mode var5) {
        float f = var4 / 2.0F;
        if (var5 == ThemeColors.Mode.RAINBOW) {
            float f8 = (float)(System.nanoTime() % 4000000000L) / 4.0E9F;
            ScrollBar.rainbow(var1, var2, var3, var4, f, this.a);
            Draw.rect(var1 + f8 * (var3 - var4), var2, var4, var4, ScrollBar.tint(1442840575, this.a), f);
            ScrollBar.rim(var1, var2, var3, var4, f, 352321535, this.a);
        } else {
            Draw.gradientLR(var1, var2, var3, var4, ScrollBar.tint(this.intValue3, this.a), ScrollBar.tint(this.intValue4, this.a), f);
            ScrollBar.rim(var1, var2, var3, var4, f, 352321535, this.a);
            boolean flagx = var5 == ThemeColors.Mode.TWO_COLORS;
            float f1 = Math.clamp(this.spring.setOwner(flagx ? 1.0 : 0.0).getFloat(), 0.0F, 1.1F);
            float f2 = var2 + var4 / 2.0F;
            int i = !flagx && !(f1 > 0.02F) ? 1 : 2;

            for (int j = 0; j < i; j++) {
                float f3 = j == 0 ? var1 + f : var1 + var3 - f;
                float f4 = var1 + var3 / 2.0F + (f3 - var1 - var3 / 2.0F) * f1;
                WindowFrame windowframe = new WindowFrame(f4 - 11.0F * this.s, var2 - 3.0F * this.s, 22.0F * this.s, var4 + 6.0F * this.s);
                float f5 = this.springs[j].setOwner(j == this.intValue ? 1.0 : 0.0).getFloat();
                float f6 = (5.5F + 1.8F * f5 + 0.8F * this.hover("stop " + j, windowframe)) * this.s;
                float f7 = this.a * (j == 1 && !flagx ? f1 : 1.0F);
                Draw.rect(
                    f4 - f6 - 1.6F * this.s,
                    f2 - f6 - 1.6F * this.s,
                    (f6 + 1.6F * this.s) * 2.0F,
                    (f6 + 1.6F * this.s) * 2.0F,
                    ScrollBar.tint(-1, f7 * (0.6F + 0.4F * Math.clamp(f5, 0.0F, 1.0F))),
                    f6 + 1.6F * this.s
                );
                Draw.rect(f4 - f6, f2 - f6, f6 * 2.0F, f6 * 2.0F, ScrollBar.tint(j == 0 ? this.intValue3 : this.intValue4, f7), f6);
                int k = j;
                if (flagx && j != this.intValue) {
                    this.action(windowframe, () -> {
                        this.intValue = k;
                        this.flag = false;
                        UiSoundPlayer.chip(k, 2);
                    });
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_gg {
        public final Spring on;
        public final Spring press = new Spring(0.0, 0.22, 0.62);
        public final Spring fill = new Spring(0.5, 0.34, 0.7);
        public final Spring enter = new Spring(0.0, 0.42, 0.78);

        public Inner_gg(boolean var1) {
            this.on = new Spring(var1 ? 1.0 : 0.0, 0.3, 0.62);
        }
    }
}
