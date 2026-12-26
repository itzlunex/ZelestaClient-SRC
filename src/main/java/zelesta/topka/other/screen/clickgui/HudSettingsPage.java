package zelesta.topka.other.screen.clickgui;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.anim.Spring;
import zelesta.hud.hud.Decorations;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.impl.render.ClickGui;
import zelesta.topka.other.boot.BootManager;
import zelesta.topka.other.screen.GlassUi;
import zelesta.topka.other.screen.InputOverlay;
import zelesta.topka.other.screen.clickgui.rows.BindRow;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.Unnamed_Dcx;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class HudSettingsPage extends FramePage {
    private static final float FLOAT_VALUE_12 = 21.0F;
    private static final float FLOAT_VALUE_13 = 50.0F;
    private static final List<String> LIST = List.of("Classic", "Cards");
    private final Map<Object, Spring> map4 = new HashMap<>();
    private boolean listening;

    @Override
    public String icon() {
        return "H";
    }

    @Override
    public String title() {
        return "Settings";
    }

    @Override
    public void opened() {
        super.opened();
        this.listening = false;
        Decorations.rescan();
    }

    @Override
    public boolean mouseClicked(float mx, float my, int boardKey) {
        if (this.listening && boardKey >= 2 && boardKey <= 7) {
            this.bindKey(boardKey);
            return true;
        } else {
            return super.mouseClicked(mx, my, boardKey);
        }
    }

    @Override
    public boolean wantsKeyboard() {
        return this.listening || super.wantsKeyboard();
    }

    @Override
    public void draw() {
        ClickGui clickGui = GlassUi.clickGui();
        if (clickGui != null) {
            float beginMain = this.beginMain();
            float f1 = 7.0F * this.s;
            float w = (this.main.w() - f1 * 2.0F) / 3.0F;
            List list = List.copyOf(clickGui.effect.getValues());
            WindowFrame main = new WindowFrame(this.main.x(), beginMain, w, (30.0F + 21.0F * (float)(list.size() + 3) + 6.0F) * this.s);
            this.drawWindowPanel(main, clickGui, list);
            this.showStatus(new WindowFrame(main.x(), main.bottom() + 2.0F * this.s, main.w(), 14.0F * this.s));
            WindowFrame windowFrame = this.drawDecorations(this.main.x() + w + f1, beginMain, w * 2.0F + f1);
            this.endMain(Math.max(main.bottom(), windowFrame.bottom()) - beginMain);
        }
    }

    @Override
    public void blur() {
        super.blur();
        this.listening = false;
    }

    private void drawToggleRow(WindowFrame frame, String text, boolean isToggled, Runnable action) {
        float hover = this.hover(text, frame);
        if (hover > 0.01F) {
            ScrollBar.lift(frame.x(), frame.y(), frame.w(), frame.h(), 4.5F * this.s, 0.05F * hover, this.a);
        }

        ScrollBar.label(
            FontRegistry.sf_medium,
            text,
            frame.x() + 6.0F * this.s,
            frame.cy(),
            8.6F * this.s,
            frame.w() - 34.0F * this.s,
            ScrollBar.tint(ScrollBar.mix(-1107296257, -1, Math.max(hover, isToggled ? 1.0F : 0.0F)), this.a)
        );
        ScrollBar.toggle(frame.right() - 22.0F * this.s, frame.cy() - 4.7F * this.s, 16.0F * this.s, 9.4F * this.s, this.switchProgress(text, isToggled), hover, this.s, this.a);
        this.action(frame, () -> {
            action.run();
            UiSoundPlayer.toggle(!isToggled);
        });
    }

    private float switchProgress(Object text, boolean isToggled) {
        return Math.clamp(this.map4.computeIfAbsent(text, object -> ScrollBar.switchSpring(isToggled)).setOwner(isToggled ? 1.0 : 0.0).getFloat(), -0.3F, 1.3F);
    }

    private WindowFrame rowFrame(WindowFrame main, int var2) {
        return new WindowFrame(main.x() + 4.0F * this.s, main.y() + (30.0F + 21.0F * (float)var2) * this.s, main.w() - 8.0F * this.s, 21.0F * this.s);
    }

    private void drawPanelTitle(WindowFrame main, String icon, String text, String text2) {
        float centerY = main.y() + 15.0F * this.s;
        Unnamed_Dcx.draw(icon, main.x() + 13.0F * this.s, centerY, 10.0F * this.s, ScrollBar.tint(-1107296257, this.a));
        ScrollBar.label(FontRegistry.sf_bold, text, main.x() + 24.0F * this.s, centerY, 9.8F * this.s, main.w() - 60.0F * this.s, ScrollBar.tint(-1, this.a));
        if (text2 != null) {
            ScrollBar.right(FontRegistry.sf_medium, text2, main.right() - 10.0F * this.s, centerY, 7.8F * this.s, ScrollBar.tint(-1962934273, this.a));
        }
    }

    private void drawDecorationCard(Decorations.Hovered name, WindowFrame frame) {
        boolean isToggled = name.on();
        float f = this.hover(name, frame);
        float progress = Math.min(1.0F, this.switchProgress(name, isToggled));
        int outline = ScrollBar.mix(352321535, ScrollBar.accent(), progress);
        ScrollBar.card(frame, ScrollBar.mix(-1946157056, 402653183, 0.25F * f + 0.5F * progress), outline, this.s, this.a);
        float f2 = (6.0F - 1.2F * f) * this.s;
        this.drawDecorationImage(name, new WindowFrame(frame.x() + f2, frame.y() + f2, frame.w() - f2 * 2.0F, frame.h() - f2 * 2.0F), 0.45F + 0.55F * Math.max(progress, f * 0.6F));
        this.action(frame, () -> {
            Decorations.toggle(name);
            UiSoundPlayer.toggle(!isToggled);
        });
        if (!name.builtIn() && f > 0.5F) {
            float w = 12.0F * this.s;
            String name2 = name.name();
            this.iconButton("delete " + name2, new WindowFrame(frame.right() - w - 2.0F * this.s, frame.y() + 2.0F * this.s, w, w), "#38", () -> {
                String name3 = name.name();
                InputOverlay.show("Delete decoration", "Remove \"" + name3 + "\" from your decorations?", "Delete", () -> Decorations.delete(name));
            });
        }
    }

    private void drawAddCard(WindowFrame frame) {
        boolean busy = Decorations.busy();
        float progress = busy ? 0.0F : this.hover("add decor", frame);
        ScrollBar.card(frame, ScrollBar.mix(-1946157056, 402653183, progress * 0.5F), 352321535, this.s, this.a);
        int color = ScrollBar.tint(ScrollBar.mix(-1962934273, -1, progress), this.a);
        if (busy) {
            ScrollBar.center(FontRegistry.sf_bold, "...", frame.cx(), frame.cy(), 9.0F * this.s, color);
        } else {
            Unnamed_Dcx.draw("#31", frame.cx(), frame.cy() - 4.0F * this.s, (10.0F + progress) * this.s, color);
            ScrollBar.center(FontRegistry.sf_medium, "Upload", frame.cx(), frame.cy() + 9.0F * this.s, 7.0F * this.s, color);
            this.action(frame, () -> {
                UiSoundPlayer.button();
                Decorations.upload(status -> this.setStatus(status, true));
            });
        }
    }

    private void drawDecorationImage(Decorations.Hovered text, WindowFrame windowFrame, float var3) {
        float f = text.aspect();
        float width = Math.min(windowFrame.w(), windowFrame.h() * f);
        float height = width / f;
        Draw.texture(text.texture(), windowFrame.cx() - width / 2.0F, windowFrame.cy() - height / 2.0F, width, height, ScrollBar.tint(-1, this.a * var3));
    }

    private void bindKey(int boardKey) {
        ClickGui clickGui = GlassUi.clickGui();
        if (clickGui != null) {
            clickGui.setKey(boardKey);
        }

        this.listening = false;
        if (boardKey == -1) {
            UiSoundPlayer.bindReset();
        } else {
            UiSoundPlayer.bindSet();
        }
    }

    private void drawWindowPanel(WindowFrame main, ClickGui clickGui, List<BooleanSetting> list) {
        ScrollBar.panel(main, 0.0F, 0.0F, this.s, this.a);
        this.drawPanelTitle(main, "#16", "Window", null);
        WindowFrame windowFrame = this.rowFrame(main, 0);
        ScrollBar.label(
            FontRegistry.sf_medium,
            "Layout",
            windowFrame.x() + 6.0F * this.s,
            windowFrame.cy(),
            8.6F * this.s,
            50.0F * this.s,
            ScrollBar.tint(-1107296257, this.a)
        );
        float w = Math.min(96.0F * this.s, windowFrame.w() - 56.0F * this.s);
        this.segmented(
            "layout",
            new WindowFrame(windowFrame.right() - 4.0F * this.s - w, windowFrame.cy() - 7.0F * this.s, w, 14.0F * this.s),
            LIST,
            Math.max(0, LIST.indexOf(clickGui.layout.getValue())),
            7.6F,
            var1x -> clickGui.layout.set(LIST.get(var1x))
        );
        WindowFrame frame = this.rowFrame(main, 1);
        float size = this.hover("open key", frame);
        if (size > 0.01F || this.listening) {
            ScrollBar.lift(frame.x(), frame.y(), frame.w(), frame.h(), 4.5F * this.s, this.listening ? 0.08F : 0.05F * size, this.a);
        }

        String s = BindRow.shortKey(clickGui.getKey());
        String text = s.isEmpty() ? "None" : s;
        float width = ScrollBar.keycapWidth(this.listening ? "..." : text, this.s);
        ScrollBar.label(
            FontRegistry.sf_medium,
            this.listening ? "Press a key" : "Open key",
            frame.x() + 6.0F * this.s,
            frame.cy(),
            8.6F * this.s,
            frame.w() - width - 16.0F * this.s,
            ScrollBar.tint(this.listening ? -1 : ScrollBar.mix(-1107296257, -1, size), this.a)
        );
        ScrollBar.keycap(
            this, frame.right() - 6.0F * this.s - width, frame.cy() - 6.5F * this.s, width, 13.0F * this.s, text, size, this.listening, this.s, this.a
        );
        this.action(frame, () -> {
            this.listening = !this.listening;
            if (this.listening) {
                UiSoundPlayer.bindStart();
            }
        });

        for (int i = 0; i < list.size(); i++) {
            BooleanSetting booleanSetting = list.get(i);
            this.drawToggleRow(this.rowFrame(main, i + 2), booleanSetting.getName(), booleanSetting.getValue(), () -> booleanSetting.set(!booleanSetting.getValue()));
        }

        boolean introOn = BootManager.introOn();
        this.drawToggleRow(this.rowFrame(main, list.size() + 2), "Boot and close animation", introOn, () -> BootManager.setIntroOn(!introOn));
    }

    private WindowFrame drawDecorations(float x, float y, float w) {
        List list = List.copyOf(Decorations.all());
        float f = 5.0F * this.s;
        float f1 = w - 20.0F * this.s;
        int i = Math.max(4, (int)((f1 + f) / (55.0F * this.s)));
        float w2 = (f1 - (float)(i - 1) * f) / (float)i;
        int j = (list.size() + 1 + i - 1) / i;
        WindowFrame main = new WindowFrame(x, y, w, 30.0F * this.s + (float)j * (w2 + f) + 30.0F * this.s);
        ScrollBar.panel(main, 0.0F, 0.0F, this.s, this.a);
        int shown = Decorations.shown();
        this.drawPanelTitle(main, "G", "Decoration", shown + " on");
        float f3 = main.x() + 10.0F * this.s;
        float f4 = main.y() + 30.0F * this.s;

        for (int k = 0; k < list.size(); k++) {
            this.drawDecorationCard((Decorations.Hovered)list.get(k), new WindowFrame(f3 + (float)(k % i) * (w2 + f), f4 + (float)(k / i) * (w2 + f), w2, w2));
        }

        int i1 = list.size();
        this.drawAddCard(new WindowFrame(f3 + (float)(i1 % i) * (w2 + f), f4 + (float)(i1 / i) * (w2 + f), w2, w2));
        float centerY = f4 + (float)j * (w2 + f) + 7.0F * this.s;
        float w3 = FontRegistry.sf_bold.getWidth("Reset place", 8.2F * this.s) + 26.0F * this.s;
        float w4 = FontRegistry.sf_bold.getWidth("Open folder", 8.2F * this.s) + 26.0F * this.s;
        WindowFrame frame = new WindowFrame(main.right() - 10.0F * this.s - w3, centerY - 9.0F * this.s, w3, 18.0F * this.s);
        WindowFrame frame2 = new WindowFrame(frame.x() - 4.0F * this.s - w4, frame.y(), w4, 18.0F * this.s);
        Unnamed_Dcx.draw("#27", f3 + 5.0F * this.s, centerY, 9.0F * this.s, ScrollBar.tint(-1962934273, this.a));
        ScrollBar.label(
            FontRegistry.sf_medium,
            "Drag on screen, scroll to resize",
            f3 + 15.0F * this.s,
            centerY,
            8.2F * this.s,
            frame2.x() - f3 - 20.0F * this.s,
            ScrollBar.tint(-1962934273, this.a)
        );
        this.button("open folder", frame2, "#40", "Open folder", FramePage.Mode_er.NORMAL, Decorations::openFolder);
        this.button("reset place", frame, "#2", "Reset place", FramePage.Mode_er.NORMAL, Decorations.shown() == 0 ? null : Decorations::resetPlaces);
        return main;
    }

    @Override
    public boolean sidePanel() {
        return false;
    }

    @Override
    public boolean keyPressed(int var1) {
        if (!this.listening) {
            return super.keyPressed(var1);
        } else {
            if (var1 == 256) {
                this.listening = false;
            } else {
                this.bindKey(var1 != 261 && var1 != 259 ? var1 : -1);
            }

            return true;
        }
    }
}
