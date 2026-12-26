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
    private static final float FLOAT_VALUE_14 = 72.0F;
    private static final float FLOAT_VALUE_15 = 5.0F;
    private static final float FLOAT_VALUE_16 = 44.0F;
    private static final List<String> LIST_5 = List.of("Solid", "Gradient", "Rainbow");
    private static final List<String> LIST_6 = List.of("Shifting", "Static");
    private final FramePage.Inner_ez innerEz4 = new FramePage.Inner_ez(32);
    private final FramePage.Inner_ez innerEz5 = new FramePage.Inner_ez(7);
    private final float[] floatValues3 = new float[3];
    private final Map<String, ThemesPage.Inner_gg> map5 = new HashMap<>();
    private final ThemesPage.Inner_gg ifAbsent = new ThemesPage.Inner_gg(false);
    private final Spring[] springs = new Spring[]{new Spring(1.0, 0.3, 0.62), new Spring(0.0, 0.3, 0.62)};
    private final Spring spring4 = new Spring(1.0, 0.36, 0.72);
    private final Spring spring5 = new Spring(0.5, 0.2, 0.86);
    private final Spring spring6 = new Spring(0.5, 0.2, 0.86);
    private final Spring spring7 = new Spring(0.5, 0.2, 0.86);
    private final Spring spring8 = new Spring(1.0, 0.32, 0.78);
    private final Spring spring9 = new Spring(1.0, 0.3, 0.8);
    private ThemeColors.Mode twoColors = ThemeColors.Mode.TWO_COLORS;
    private String text;
    private int intValue5;
    private int editColor;
    private int from;
    private int from2;
    private boolean flag6;
    private boolean flag7;
    private boolean flag8;

    @Override
    public String icon() {
        return "#7";
    }

    private void drawEditor(CustomThemeManager.Theme activeTheme) {
        ThemeColors.Mode mode = ThemeColors.getMode();
        boolean flagx = mode == ThemeColors.Mode.TWO_COLORS;
        boolean flag1 = mode == ThemeColors.Mode.RAINBOW;
        if (!flagx) {
            this.intValue5 = 0;
        }

        int editColor = this.intValue5 == 0 ? ThemeColors.getColor1() : ThemeColors.getColor2();
        if (!this.flag6 || this.editColor != editColor) {
            this.setEditColor(editColor);
        }

        float progress = ScrollBar.glide(this.step);
        this.from = ScrollBar.mix(this.from, ThemeColors.getColor1() | 0xFF000000, progress);
        this.from2 = ScrollBar.mix(this.from2, (flagx ? ThemeColors.getColor2() : ThemeColors.getColor1()) | 0xFF000000, progress);
        float x = this.side.x() + 8.0F * this.s;
        float w = this.side.w() - 16.0F * this.s;
        float y = this.side.y() + 8.0F * this.s;
        this.field(
            new WindowFrame(x, y, w - 42.0F * this.s, 18.0F * this.s),
            this.innerEz4,
            activeTheme == null ? "Unsaved colors" : "Theme name",
            "#36",
            () -> this.updateTheme(activeTheme)
        );
        this.button(
            "duplicate",
            new WindowFrame(x + w - 39.0F * this.s, y, 18.0F * this.s, 18.0F * this.s),
            "#1",
            "",
            FramePage.Mode_er.NORMAL,
            activeTheme == null ? null : () -> this.duplicateTheme(activeTheme)
        );
        this.button(
            "delete",
            new WindowFrame(x + w - 18.0F * this.s, y, 18.0F * this.s, 18.0F * this.s),
            "#34",
            "",
            FramePage.Mode_er.DANGER,
            activeTheme == null ? null : () -> this.confirmDelete(activeTheme)
        );
        y += 26.0F * this.s;
        this.drawModeGradient(x, y, w, 18.0F * this.s, mode);
        y += 26.0F * this.s;
        float height = Math.max(60.0F * this.s, this.side.bottom() - 8.0F * this.s - 25.0F * this.s - 8.0F * this.s - 75.0F * this.s - 22.0F * this.s - y);
        this.drawColorPicker(x, y, w, height, editColor, flag1);
        y += height + 22.0F * this.s;
        Draw.rect(x, y, 18.0F * this.s, 18.0F * this.s, ScrollBar.tint(editColor | 0xFF000000, this.a * (flag1 ? 0.4F : 1.0F)), 4.5F * this.s);
        ScrollBar.rim(x, y, 18.0F * this.s, 18.0F * this.s, 4.5F * this.s, 352321535, this.a);
        this.field(new WindowFrame(x + 22.0F * this.s, y, w - 22.0F * this.s, 18.0F * this.s), this.innerEz5, "#RRGGBB", null, this::applyHexInput);
        y += 25.0F * this.s;
        this.segmented(
            "mode",
            new WindowFrame(x, y, w, 17.0F * this.s),
            LIST_5,
            flag1 ? 2 : (flagx ? 1 : 0),
            8.0F,
            var1x -> this.setMode(var1x == 0 ? ThemeColors.Mode.ONE_COLOR : (var1x == 1 ? ThemeColors.Mode.TWO_COLORS : ThemeColors.Mode.RAINBOW))
        );
        y += 25.0F * this.s;
        float a = this.a;
        this.a = this.a * this.spring9.setOwner(flagx ? 1.0 : 0.35).getFloat();
        this.segmented(
            "flow",
            new WindowFrame(x, y, w, 17.0F * this.s),
            LIST_6,
            ThemeColors.getFlow() == ThemeColors.Flow.STATIC ? 1 : 0,
            8.0F,
            var1x -> this.setFlow(var1x == 1 ? ThemeColors.Flow.STATIC : ThemeColors.Flow.SHIFTING)
        );
        this.a = a;
        y += 25.0F * this.s;
        this.drawPreviewBar(new WindowFrame(x, y, w, 25.0F * this.s));
    }

    private static String uniqueName(String text) {
        int i = 2;

        while (true) {
            String text2 = text + " " + i;
            if (!CustomThemeManager.nameInUse(text2, null)) {
                return text2;
            }

            i++;
        }
    }

    private void applyHsv() {
        int editColor = Color.HSBtoRGB(this.floatValues3[0], this.floatValues3[1], this.floatValues3[2]);
        this.applyEditColor(editColor);
        this.editColor = editColor;
        this.innerEz5.set(String.format(Locale.ROOT, "#%06X", editColor & 16777215));
    }

    private WindowFrame tileFrame(WindowFrame frame, ThemesPage.Inner_gg ifAbsent, int var3, boolean var4) {
        float clamped = Math.clamp(ifAbsent.enter.setOwner(1.0).getFloat(), 0.0F, 1.2F);
        float clamped2 = Math.clamp(this.enter(var3) * 1.4F, 0.0F, 1.0F);
        if (clamped2 < 1.0F) {
            ifAbsent.enter.snap(0.0);
        }

        float f2 = ifAbsent.press.setOwner(0.0).getFloat();
        float f3 = (f2 * 3.2F - (var4 ? 0.6F : 0.0F)) * this.s + (1.0F - clamped) * 6.0F * this.s;
        return new WindowFrame(frame.x() + f3, frame.y() + f3 + (1.0F - clamped) * 10.0F * this.s, frame.w() - f3 * 2.0F, frame.h() - f3 * 2.0F);
    }

    private void drawThemeGrid(CustomThemeManager.Theme activeTheme) {
        List themes = CustomThemeManager.getThemes();
        float f = 5.0F * this.s;
        float w = (this.main.w() - f * 2.0F) / 3.0F;
        float h = 72.0F * this.s;
        int i = themes.size() + 1;
        int j = (i + 3 - 1) / 3;
        float f3 = this.listOffset(this.main, (float)j * h + (float)(j - 1) * f);
        this.beginClip(
            new WindowFrame(this.main.x() - 2.0F * this.s, this.main.y() - 2.0F * this.s, this.main.w() + 4.0F * this.s, this.main.h() + 4.0F * this.s)
        );

        for (int k = 0; k < i; k++) {
            WindowFrame frame = new WindowFrame(this.main.x() + (float)(k % 3) * (w + f), this.main.y() + (float)(k / 3) * (h + f) - f3, w, h);
            if (!(frame.bottom() < this.main.y()) && !(frame.y() > this.main.bottom())) {
                if (k == themes.size()) {
                    this.drawAddTile(frame, k);
                } else {
                    CustomThemeManager.Theme theme = (CustomThemeManager.Theme)themes.get(k);
                    this.drawThemeTile(frame, theme, theme == activeTheme, k, themes.size());
                }
            }
        }

        this.endClip();
    }

    private void drawModePreview(float x, float y, float width, float height, float radius, ThemeColors.Mode twoColors, int color, int color2, float var9) {
        if (twoColors == ThemeColors.Mode.RAINBOW) {
            ScrollBar.rainbow(x, y, width, height, radius, this.a * var9);
        } else {
            Draw.gradientLR(x, y, width, height, ScrollBar.tint(color, this.a * var9), ScrollBar.tint(color2, this.a * var9), radius);
        }
    }

    private void setEditColor(int editColor) {
        this.editColor = editColor;
        this.flag6 = true;
        Color.RGBtoHSB(editColor >> 16 & 0xFF, editColor >> 8 & 0xFF, editColor & 0xFF, this.floatValues3);
        this.innerEz5.set(String.format(Locale.ROOT, "#%06X", editColor & 16777215));
    }

    private void setFlow(ThemeColors.Flow flow) {
        ThemeColors.setFlow(flow);
        if (ThemeColors.getMode() != ThemeColors.Mode.TWO_COLORS) {
            this.setMode(ThemeColors.Mode.TWO_COLORS);
        }
    }

    private void drawThemeTile(WindowFrame frame, CustomThemeManager.Theme theme, boolean var3, int var4, int tabLabelCount) {
        ThemesPage.Inner_gg ifAbsent = this.map5.computeIfAbsent(theme.name, text -> new ThemesPage.Inner_gg(var3));
        boolean flagx = this.hovered(frame);
        WindowFrame frame2 = this.tileFrame(frame, ifAbsent, var4, flagx);
        float clamped = Math.clamp(ifAbsent.on.setOwner(var3 ? 1.0 : 0.0).getFloat(), 0.0F, 1.15F);
        String name = theme.name;
        float f1 = this.hover("tile " + name, frame);
        int color = theme.color1 | 0xFF000000;
        int color2 = (theme.twoColors == ThemeColors.Mode.ONE_COLOR ? theme.color1 : theme.color2) | 0xFF000000;
        int outline = ScrollBar.mix(352321535, ScrollBar.accent(), Math.min(clamped, 1.0F) * 0.9F);
        ScrollBar.card(frame2, ScrollBar.mix(ScrollBar.deep(), -1, 0.045F + 0.03F * f1), outline, this.s, this.a);
        WindowFrame windowFrame = new WindowFrame(
            frame2.x() + 4.0F * this.s,
            frame2.y() + 4.0F * this.s,
            frame2.w() - 8.0F * this.s,
            44.0F * this.s * frame2.h() / (72.0F * this.s)
        );
        float f2 = ifAbsent.fill.setOwner(flagx ? 0.86 : (var3 ? 0.62 : 0.42)).getFloat();
        this.drawTileSwatch(windowFrame, theme.twoColors, color, color2, f2, var3);
        float centerY = (windowFrame.bottom() + frame2.bottom()) / 2.0F;
        float width = 9.0F * this.s * Math.clamp(clamped, 0.0F, 1.15F);
        float maxWidth = frame2.w() - 16.0F * this.s - (clamped > 0.02F ? 12.0F * this.s : 0.0F);
        ScrollBar.label(
            FontRegistry.sf_bold,
            theme.name,
            frame2.x() + 8.0F * this.s,
            centerY,
            8.6F * this.s,
            maxWidth,
            ScrollBar.tint(ScrollBar.mix(-1107296257, -1, Math.max(Math.min(clamped, 1.0F), f1)), this.a)
        );
        if (clamped > 0.02F) {
            float centerX = frame2.right() - 8.0F * this.s - 4.5F * this.s;
            Draw.rect(centerX - width / 2.0F, centerY - width / 2.0F, width, width, ScrollBar.tint(-1, this.a * Math.min(clamped, 1.0F)), width / 2.0F);
            Unnamed_Dcx.check(centerX, centerY, width * 0.7F, ScrollBar.tint(-16381941, this.a * Math.min(clamped, 1.0F)));
        }

        this.action(frame, () -> {
            ifAbsent.press.push(9.0);
            if (!var3) {
                CustomThemeManager.apply(theme.name);
                this.flag6 = false;
                UiSoundPlayer.theme(var4, tabLabelCount);
            }
        });
    }

    private void drawTileSwatch(WindowFrame windowFrame, ThemeColors.Mode twoColors, int color, int color2, float var5, boolean var6) {
        float radius = 4.5F * this.s;
        Draw.rect(windowFrame.x(), windowFrame.y(), windowFrame.w(), windowFrame.h(), ScrollBar.tint(1543503872, this.a), radius);
        if (twoColors == ThemeColors.Mode.RAINBOW) {
            ScrollBar.rainbow(windowFrame.x(), windowFrame.y(), windowFrame.w(), windowFrame.h(), radius, this.a * 0.16F);
        } else {
            Draw.gradientLR(windowFrame.x(), windowFrame.y(), windowFrame.w(), windowFrame.h(), ScrollBar.tint(color, this.a * 0.16F), ScrollBar.tint(color2, this.a * 0.16F), radius);
        }

        float x = windowFrame.x() + 6.0F * this.s;
        float y = windowFrame.y() + 6.0F * this.s;
        float width = 13.0F * this.s;
        this.drawModePreview(x, y, width, width, width * 0.29F, twoColors, color, color2, 1.0F);
        Unnamed_Dcx.draw("A", x + width / 2.0F, y + width / 2.0F, width * 0.66F, ScrollBar.tint(-16381941, this.a));
        Draw.rect(x + width + 5.0F * this.s, y + 2.6F * this.s, windowFrame.w() * 0.32F, 3.0F * this.s, ScrollBar.tint(-1929379841, this.a), 1.5F * this.s);
        Draw.rect(x + width + 5.0F * this.s, y + 8.0F * this.s, windowFrame.w() * 0.2F, 2.4F * this.s, ScrollBar.tint(1090519039, this.a), 1.2F * this.s);
        float width2 = 16.0F * this.s;
        float height = 9.0F * this.s;
        float x2 = windowFrame.right() - 6.0F * this.s - width2;
        float y2 = y + width / 2.0F - height / 2.0F;
        this.drawModePreview(x2, y2, width2, height, height / 2.0F, twoColors, color, color2, 1.0F);
        float width3 = height - 3.0F * this.s;
        Draw.rect(x2 + width2 - 1.5F * this.s - width3, y2 + 1.5F * this.s, width3, width3, ScrollBar.tint(-1, this.a), width3 / 2.0F);
        float f9 = windowFrame.bottom() - 8.0F * this.s;
        float x3 = windowFrame.x() + 8.0F * this.s;
        float width4 = windowFrame.w() - 16.0F * this.s;
        Draw.rect(x3, f9 - 1.6F * this.s, width4, 3.2F * this.s, ScrollBar.tint(1711276032, this.a), 1.6F * this.s);
        float clamped = Math.clamp(var5, 0.0F, 1.0F);
        this.drawModePreview(x3, f9 - 1.6F * this.s, Math.max(3.2F * this.s, width4 * clamped), 3.2F * this.s, 1.6F * this.s, twoColors, color, color2, 1.0F);
        float width5 = (var6 ? 7.0F : 6.0F) * this.s;
        Draw.rect(x3 + width4 * clamped - width5 / 2.0F, f9 - width5 / 2.0F, width5, width5, ScrollBar.tint(-1, this.a), width5 / 2.0F);
    }

    private static CustomThemeManager.Theme activeTheme() {
        String activeThemeName = CustomThemeManager.getActiveThemeName();
        ThemeColors.Mode mode = ThemeColors.getMode();

        for (CustomThemeManager.Theme theme : CustomThemeManager.getThemes()) {
            if (theme.name.equalsIgnoreCase(activeThemeName)
                && mode == theme.twoColors
                && (
                    mode == ThemeColors.Mode.RAINBOW
                        || theme.color1 == ThemeColors.getColor1()
                            && (mode == ThemeColors.Mode.ONE_COLOR || theme.color2 == ThemeColors.getColor2())
                )) {
                return theme;
            }
        }

        return null;
    }

    private void applyHexInput() {
        String s = this.innerEz5.text.strip().replaceFirst("^#", "");
        if (!s.matches("[0-9A-Fa-f]{6}")) {
            this.setEditColor(this.editColor);
            UiSoundPlayer.editCancel();
        } else {
            int editColor = 0xFF000000 | Integer.parseInt(s, 16);
            this.applyEditColor(editColor);
            this.setEditColor(editColor);
            UiSoundPlayer.editCommit();
        }
    }

    private void drawAddTile(WindowFrame frame, int var2) {
        boolean flagx = this.hovered(frame);
        WindowFrame frame2 = this.tileFrame(frame, this.ifAbsent, var2, flagx);
        float progress = this.hover("adder", frame);
        ScrollBar.card(frame2, ScrollBar.mix(1241513984, 536870911, progress), 352321535, this.s, this.a);
        float width = (14.0F + 2.0F * progress) * this.s;
        float centerY = frame2.cy() - 6.0F * this.s;
        Draw.rect(
            frame2.cx() - width / 2.0F, centerY - width / 2.0F, width, width, ScrollBar.tint(ScrollBar.mix(587202559, ScrollBar.accent(), progress * 0.9F), this.a), width / 2.0F
        );
        Unnamed_Dcx.draw("#31", frame2.cx(), centerY, width * (0.6F + progress * 0.05F), ScrollBar.tint(ScrollBar.mix(-1107296257, -16381941, progress), this.a));
        ScrollBar.center(
            FontRegistry.sf_medium,
            "Save current colors",
            frame2.cx(),
            frame2.cy() + 12.0F * this.s,
            7.8F * this.s,
            ScrollBar.tint(ScrollBar.mix(-1962934273, -1, progress), this.a)
        );
        this.action(frame, () -> {
            this.ifAbsent.press.push(9.0);
            this.createTheme();
        });
    }

    private void setMode(ThemeColors.Mode mode) {
        ThemeColors.Mode mode2 = ThemeColors.getMode();
        if (mode2 != ThemeColors.Mode.RAINBOW) {
            this.twoColors = mode2;
        }

        if (mode2 != mode) {
            if (mode == ThemeColors.Mode.TWO_COLORS && mode2 == ThemeColors.Mode.ONE_COLOR && ThemeColors.getColor2() == ThemeColors.getColor1()) {
                float[] afloat = Color.RGBtoHSB(ThemeColors.getColor1() >> 16 & 0xFF, ThemeColors.getColor1() >> 8 & 0xFF, ThemeColors.getColor1() & 0xFF, null);
                ThemeColors.setColor2(0xFF000000 | Color.HSBtoRGB((afloat[0] + 0.16F) % 1.0F, afloat[1], afloat[2]));
            }

            CustomThemeManager.clearActive();
            ThemeColors.setMode(mode);
            this.intValue5 = 0;
            this.flag6 = false;
        }
    }

    private void applyEditColor(int editColor) {
        CustomThemeManager.clearActive();
        if (this.intValue5 == 0) {
            ThemeColors.setColor1(editColor);
        }

        if (this.intValue5 == 1 || ThemeColors.getMode() == ThemeColors.Mode.ONE_COLOR) {
            ThemeColors.setColor2(editColor);
        }
    }

    private void drawPreviewBar(WindowFrame frame) {
        boolean flagx = this.spring8.owner() > 0.5;
        float on = this.spring8.getFloat();
        ScrollBar.panel(frame, Math.clamp(on, 0.0F, 1.0F), this.hover("preview", frame), this.s, this.a);
        ScrollBar.tile("A", frame.x() + 5.0F * this.s, frame.y() + 4.5F * this.s, 16.0F * this.s, on, this.a);
        ScrollBar.label(
            FontRegistry.sf_bold, "Attack Aura", frame.x() + 26.0F * this.s, frame.cy(), 8.6F * this.s, frame.w() - 54.0F * this.s, ScrollBar.tint(-1, this.a)
        );
        ScrollBar.toggle(frame.right() - 25.0F * this.s, frame.cy() - 5.5F * this.s, 19.0F * this.s, 11.0F * this.s, on, 0.0F, this.s, this.a);
        this.action(frame, () -> {
            this.spring8.setOwner(flagx ? 0.0 : 1.0);
            UiSoundPlayer.toggle(!flagx);
        });
    }

    private void drawColorPicker(float x, float y, float width, float height, int editColor, boolean var6) {
        float a = this.a * (var6 ? 0.35F : 1.0F);
        int i = Color.HSBtoRGB(this.floatValues3[0], 1.0F, 1.0F);
        float radius = 4.5F * this.s;
        Draw.gradientLR(x, y, width, height, ScrollBar.tint(-1, a), ScrollBar.tint(i | 0xFF000000, a), radius);
        Draw.gradientRect(x, y, width, height, new int[]{0, 0, ScrollBar.tint(-16777216, a), ScrollBar.tint(-16777216, a)}, radius);
        ScrollBar.rim(x, y, width, height, radius, 352321535, a);
        if (!this.flag8) {
            this.spring5.snap((double)Math.clamp(this.floatValues3[1], 0.03F, 0.97F));
            this.spring6.snap((double)Math.clamp(1.0F - this.floatValues3[2], 0.04F, 0.96F));
            this.spring7.snap((double)this.floatValues3[0]);
            this.flag8 = true;
        }

        float f2 = x + Math.clamp(this.spring5.setOwner((double)Math.clamp(this.floatValues3[1], 0.03F, 0.97F)).getFloat(), 0.0F, 1.0F) * width;
        float f3 = y + Math.clamp(this.spring6.setOwner((double)Math.clamp(1.0F - this.floatValues3[2], 0.04F, 0.96F)).getFloat(), 0.0F, 1.0F) * height;
        float radius2 = (this.flag7 ? 6.8F : 5.5F) * this.s;
        Draw.rect(f2 - radius2, f3 - radius2, radius2 * 2.0F, radius2 * 2.0F, ScrollBar.tint(-1, a), radius2);
        Draw.rect(
            f2 - radius2 + 1.7F * this.s,
            f3 - radius2 + 1.7F * this.s,
            (radius2 - 1.7F * this.s) * 2.0F,
            (radius2 - 1.7F * this.s) * 2.0F,
            ScrollBar.tint(editColor | 0xFF000000, a),
            radius2 - 1.7F * this.s
        );
        float y2 = y + height + 8.0F * this.s;
        ScrollBar.rainbow(x, y2, width, 6.0F * this.s, 3.0F * this.s, a);
        float f6 = x + 4.0F * this.s + Math.clamp(this.spring7.setOwner((double)this.floatValues3[0]).getFloat(), 0.0F, 1.0F) * (width - 8.0F * this.s);
        Draw.rect(f6 - 5.0F * this.s, y2 - 2.0F * this.s, 10.0F * this.s, 10.0F * this.s, ScrollBar.tint(-1, a), 5.0F * this.s);
        Draw.rect(f6 - 3.2F * this.s, y2 - 0.2F * this.s, 6.4F * this.s, 6.4F * this.s, ScrollBar.tint(i | 0xFF000000, a), 3.2F * this.s);
        if (!var6) {
            this.draggable(new WindowFrame(x, y, width, height), (var1x, var2x) -> {
                this.flag7 = true;
                this.floatValues3[1] = var1x;
                this.floatValues3[2] = 1.0F - var2x;
                this.applyHsv();
            });
            this.draggable(new WindowFrame(x, y2 - 5.0F * this.s, width, 16.0F * this.s), (var2x, var3xx) -> {
                this.flag7 = true;
                this.floatValues3[0] = Math.clamp((var2x * width - 4.0F * this.s) / (width - 8.0F * this.s), 0.0F, 0.999F);
                this.applyHsv();
            });
        }
    }

    private void createTheme() {
        String text = this.innerEz4.text.strip();
        if (text.isEmpty() || CustomThemeManager.nameInUse(text, null)) {
            text = uniqueName(text.isEmpty() ? "Theme" : text);
        }

        if (CustomThemeManager.saveCurrentAs(text)) {
            CustomThemeManager.apply(text);
            UiSoundPlayer.editCommit();
        }
    }

    private void updateTheme(CustomThemeManager.Theme activeTheme) {
        if (activeTheme == null) {
            this.createTheme();
        } else if (CustomThemeManager.update(activeTheme, this.innerEz4.text, activeTheme.twoColors, activeTheme.color1, activeTheme.color2)) {
            UiSoundPlayer.editCommit();
        } else {
            this.innerEz4.set(activeTheme.name);
            UiSoundPlayer.editCancel();
        }
    }

    private void duplicateTheme(CustomThemeManager.Theme activeTheme) {
        String text = uniqueName(activeTheme.name);
        if (CustomThemeManager.saveCurrentAs(text)) {
            CustomThemeManager.apply(text);
        }
    }

    private void confirmDelete(CustomThemeManager.Theme activeTheme) {
        String name = activeTheme.name;
        InputOverlay.show("Delete theme", "Delete " + name + "?", () -> CustomThemeManager.delete(activeTheme.name));
    }

    @Override
    public String title() {
        return "Themes";
    }

    @Override
    public void opened() {
        super.opened();
        this.intValue5 = 0;
        this.flag6 = false;
        this.text = null;
        this.from = ThemeColors.getColor1() | 0xFF000000;
        this.from2 = ThemeColors.getColor2() | 0xFF000000;
        this.flag8 = false;
    }

    @Override
    public void mouseReleased(int var1) {
        if (var1 == 0 && this.flag7) {
            this.flag7 = false;
            UiSoundPlayer.sliderRelease();
        }

        super.mouseReleased(var1);
    }

    @Override
    public void draw() {
        CustomThemeManager.Theme activeTheme = activeTheme();
        String text = activeTheme == null ? "" : activeTheme.name;
        if (!text.equals(this.text)) {
            this.text = text;
            this.innerEz4.set(text);
        }

        int themeCount = CustomThemeManager.getThemes().size();
        ScrollBar.right(
            FontRegistry.sf_regular,
            themeCount == 1 ? "1 saved theme" : themeCount + " saved themes",
            this.head.right(),
            this.head.cy(),
            7.8F * this.s,
            ScrollBar.tint(-1962934273, this.a)
        );
        this.drawThemeGrid(activeTheme);
        this.drawEditor(activeTheme);
    }

    private void drawModeGradient(float x, float y, float width, float height, ThemeColors.Mode mode) {
        float radius = height / 2.0F;
        if (mode == ThemeColors.Mode.RAINBOW) {
            float f8 = (float)(System.nanoTime() % 4000000000L) / 4.0E9F;
            ScrollBar.rainbow(x, y, width, height, radius, this.a);
            Draw.rect(x + f8 * (width - height), y, height, height, ScrollBar.tint(1442840575, this.a), radius);
            ScrollBar.rim(x, y, width, height, radius, 352321535, this.a);
        } else {
            Draw.gradientLR(x, y, width, height, ScrollBar.tint(this.from, this.a), ScrollBar.tint(this.from2, this.a), radius);
            ScrollBar.rim(x, y, width, height, radius, 352321535, this.a);
            boolean flagx = mode == ThemeColors.Mode.TWO_COLORS;
            float clamped = Math.clamp(this.spring4.setOwner(flagx ? 1.0 : 0.0).getFloat(), 0.0F, 1.1F);
            float f2 = y + height / 2.0F;
            int i = !flagx && !(clamped > 0.02F) ? 1 : 2;

            for (int j = 0; j < i; j++) {
                float f3 = j == 0 ? x + radius : x + width - radius;
                float f4 = x + width / 2.0F + (f3 - x - width / 2.0F) * clamped;
                WindowFrame frame = new WindowFrame(f4 - 11.0F * this.s, y - 3.0F * this.s, 22.0F * this.s, height + 6.0F * this.s);
                float f5 = this.springs[j].setOwner(j == this.intValue5 ? 1.0 : 0.0).getFloat();
                float radius2 = (5.5F + 1.8F * f5 + 0.8F * this.hover("stop " + j, frame)) * this.s;
                float a = this.a * (j == 1 && !flagx ? clamped : 1.0F);
                Draw.rect(
                    f4 - radius2 - 1.6F * this.s,
                    f2 - radius2 - 1.6F * this.s,
                    (radius2 + 1.6F * this.s) * 2.0F,
                    (radius2 + 1.6F * this.s) * 2.0F,
                    ScrollBar.tint(-1, a * (0.6F + 0.4F * Math.clamp(f5, 0.0F, 1.0F))),
                    radius2 + 1.6F * this.s
                );
                Draw.rect(f4 - radius2, f2 - radius2, radius2 * 2.0F, radius2 * 2.0F, ScrollBar.tint(j == 0 ? this.from : this.from2, a), radius2);
                int k = j;
                if (flagx && j != this.intValue5) {
                    this.action(frame, () -> {
                        this.intValue5 = k;
                        this.flag6 = false;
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
