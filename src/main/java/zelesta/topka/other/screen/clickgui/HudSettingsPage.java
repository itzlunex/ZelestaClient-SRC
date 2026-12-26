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
    private static final float FLOAT_VALUE = 21.0F;
    private static final float FLOAT_VALUE_2 = 50.0F;
    private static final List<String> LIST = List.of("Classic", "Cards");
    private final Map<Object, Spring> map = new HashMap<>();
    private boolean flag;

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
        this.flag = false;
        Decorations.rescan();
    }

    @Override
    public boolean mouseClicked(float var1, float var2, int var3) {
        if (this.flag && var3 >= 2 && var3 <= 7) {
            this.priv_nqk(var3);
            return true;
        } else {
            return super.mouseClicked(var1, var2, var3);
        }
    }

    @Override
    public boolean wantsKeyboard() {
        return this.flag || super.wantsKeyboard();
    }

    @Override
    public void draw() {
        ClickGui clickgui = GlassUi.clickGui();
        if (clickgui != null) {
            float f = this.beginMain();
            float f1 = 7.0F * this.s;
            float f2 = (this.main.w() - f1 * 2.0F) / 3.0F;
            List list = List.copyOf(clickgui.effect.getValues());
            WindowFrame windowframe = new WindowFrame(this.main.x(), f, f2, (30.0F + 21.0F * (float)(list.size() + 3) + 6.0F) * this.s);
            this.priv_fqk(windowframe, clickgui, list);
            this.showStatus(new WindowFrame(windowframe.x(), windowframe.bottom() + 2.0F * this.s, windowframe.w(), 14.0F * this.s));
            WindowFrame windowframe1 = this.priv_pqk(this.main.x() + f2 + f1, f, f2 * 2.0F + f1);
            this.endMain(Math.max(windowframe.bottom(), windowframe1.bottom()) - f);
        }
    }

    @Override
    public void blur() {
        super.blur();
        this.flag = false;
    }

    private void priv_gqk(WindowFrame var1, String var2, boolean var3, Runnable var4) {
        float f = this.hover(var2, var1);
        if (f > 0.01F) {
            ScrollBar.lift(var1.x(), var1.y(), var1.w(), var1.h(), 4.5F * this.s, 0.05F * f, this.a);
        }

        ScrollBar.label(
            FontRegistry.sf_medium,
            var2,
            var1.x() + 6.0F * this.s,
            var1.cy(),
            8.6F * this.s,
            var1.w() - 34.0F * this.s,
            ScrollBar.tint(ScrollBar.mix(-1107296257, -1, Math.max(f, var3 ? 1.0F : 0.0F)), this.a)
        );
        ScrollBar.toggle(var1.right() - 22.0F * this.s, var1.cy() - 4.7F * this.s, 16.0F * this.s, 9.4F * this.s, this.priv_uqk(var2, var3), f, this.s, this.a);
        this.action(var1, () -> {
            var4.run();
            UiSoundPlayer.toggle(!var3);
        });
    }

    private float priv_uqk(Object var1, boolean var2) {
        return Math.clamp(this.map.computeIfAbsent(var1, var1x -> ScrollBar.switchSpring(var2)).setOwner(var2 ? 1.0 : 0.0).getFloat(), -0.3F, 1.3F);
    }

    private WindowFrame priv_oqk(WindowFrame var1, int var2) {
        return new WindowFrame(var1.x() + 4.0F * this.s, var1.y() + (30.0F + 21.0F * (float)var2) * this.s, var1.w() - 8.0F * this.s, 21.0F * this.s);
    }

    private void priv_vqk(WindowFrame var1, String var2, String var3, String var4) {
        float f = var1.y() + 15.0F * this.s;
        Unnamed_Dcx.draw(var2, var1.x() + 13.0F * this.s, f, 10.0F * this.s, ScrollBar.tint(-1107296257, this.a));
        ScrollBar.label(FontRegistry.sf_bold, var3, var1.x() + 24.0F * this.s, f, 9.8F * this.s, var1.w() - 60.0F * this.s, ScrollBar.tint(-1, this.a));
        if (var4 != null) {
            ScrollBar.right(FontRegistry.sf_medium, var4, var1.right() - 10.0F * this.s, f, 7.8F * this.s, ScrollBar.tint(-1962934273, this.a));
        }
    }

    private void priv_wqk(Decorations.Hovered var1, WindowFrame var2) {
        boolean flagx = var1.on();
        float f = this.hover(var1, var2);
        float f1 = Math.min(1.0F, this.priv_uqk(var1, flagx));
        int i = ScrollBar.mix(352321535, ScrollBar.accent(), f1);
        ScrollBar.card(var2, ScrollBar.mix(-1946157056, 402653183, 0.25F * f + 0.5F * f1), i, this.s, this.a);
        float f2 = (6.0F - 1.2F * f) * this.s;
        this.priv_mqk(var1, new WindowFrame(var2.x() + f2, var2.y() + f2, var2.w() - f2 * 2.0F, var2.h() - f2 * 2.0F), 0.45F + 0.55F * Math.max(f1, f * 0.6F));
        this.action(var2, () -> {
            Decorations.toggle(var1);
            UiSoundPlayer.toggle(!flagx);
        });
        if (!var1.builtIn() && f > 0.5F) {
            float f3 = 12.0F * this.s;
            String s = var1.name();
            this.iconButton("delete " + s, new WindowFrame(var2.right() - f3 - 2.0F * this.s, var2.y() + 2.0F * this.s, f3, f3), "#38", () -> {
                String sx = var1.name();
                InputOverlay.show("Delete decoration", "Remove \"" + sx + "\" from your decorations?", "Delete", () -> Decorations.delete(var1));
            });
        }
    }

    private void priv_lqk(WindowFrame var1) {
        boolean flagx = Decorations.busy();
        float f = flagx ? 0.0F : this.hover("add decor", var1);
        ScrollBar.card(var1, ScrollBar.mix(-1946157056, 402653183, f * 0.5F), 352321535, this.s, this.a);
        int i = ScrollBar.tint(ScrollBar.mix(-1962934273, -1, f), this.a);
        if (flagx) {
            ScrollBar.center(FontRegistry.sf_bold, "...", var1.cx(), var1.cy(), 9.0F * this.s, i);
        } else {
            Unnamed_Dcx.draw("#31", var1.cx(), var1.cy() - 4.0F * this.s, (10.0F + f) * this.s, i);
            ScrollBar.center(FontRegistry.sf_medium, "Upload", var1.cx(), var1.cy() + 9.0F * this.s, 7.0F * this.s, i);
            this.action(var1, () -> {
                UiSoundPlayer.button();
                Decorations.upload(var1x -> this.setStatus(var1x, true));
            });
        }
    }

    private void priv_mqk(Decorations.Hovered var1, WindowFrame var2, float var3) {
        float f = var1.aspect();
        float f1 = Math.min(var2.w(), var2.h() * f);
        float f2 = f1 / f;
        Draw.texture(var1.texture(), var2.cx() - f1 / 2.0F, var2.cy() - f2 / 2.0F, f1, f2, ScrollBar.tint(-1, this.a * var3));
    }

    private void priv_nqk(int var1) {
        ClickGui clickgui = GlassUi.clickGui();
        if (clickgui != null) {
            clickgui.setKey(var1);
        }

        this.flag = false;
        if (var1 == -1) {
            UiSoundPlayer.bindReset();
        } else {
            UiSoundPlayer.bindSet();
        }
    }

    private void priv_fqk(WindowFrame var1, ClickGui var2, List<BooleanSetting> var3) {
        ScrollBar.panel(var1, 0.0F, 0.0F, this.s, this.a);
        this.priv_vqk(var1, "#16", "Window", null);
        WindowFrame windowframe = this.priv_oqk(var1, 0);
        ScrollBar.label(
            FontRegistry.sf_medium,
            "Layout",
            windowframe.x() + 6.0F * this.s,
            windowframe.cy(),
            8.6F * this.s,
            50.0F * this.s,
            ScrollBar.tint(-1107296257, this.a)
        );
        float f = Math.min(96.0F * this.s, windowframe.w() - 56.0F * this.s);
        this.segmented(
            "layout",
            new WindowFrame(windowframe.right() - 4.0F * this.s - f, windowframe.cy() - 7.0F * this.s, f, 14.0F * this.s),
            LIST,
            Math.max(0, LIST.indexOf(var2.layout.getValue())),
            7.6F,
            var1x -> var2.layout.set(LIST.get(var1x))
        );
        WindowFrame windowframe1 = this.priv_oqk(var1, 1);
        float f1 = this.hover("open key", windowframe1);
        if (f1 > 0.01F || this.flag) {
            ScrollBar.lift(windowframe1.x(), windowframe1.y(), windowframe1.w(), windowframe1.h(), 4.5F * this.s, this.flag ? 0.08F : 0.05F * f1, this.a);
        }

        String s = BindRow.shortKey(var2.getKey());
        String s1 = s.isEmpty() ? "None" : s;
        float f2 = ScrollBar.keycapWidth(this.flag ? "..." : s1, this.s);
        ScrollBar.label(
            FontRegistry.sf_medium,
            this.flag ? "Press a key" : "Open key",
            windowframe1.x() + 6.0F * this.s,
            windowframe1.cy(),
            8.6F * this.s,
            windowframe1.w() - f2 - 16.0F * this.s,
            ScrollBar.tint(this.flag ? -1 : ScrollBar.mix(-1107296257, -1, f1), this.a)
        );
        ScrollBar.keycap(
            this, windowframe1.right() - 6.0F * this.s - f2, windowframe1.cy() - 6.5F * this.s, f2, 13.0F * this.s, s1, f1, this.flag, this.s, this.a
        );
        this.action(windowframe1, () -> {
            this.flag = !this.flag;
            if (this.flag) {
                UiSoundPlayer.bindStart();
            }
        });

        for (int i = 0; i < var3.size(); i++) {
            BooleanSetting booleansetting = var3.get(i);
            this.priv_gqk(this.priv_oqk(var1, i + 2), booleansetting.getName(), booleansetting.getValue(), () -> booleansetting.set(!booleansetting.getValue()));
        }

        boolean flagx = BootManager.introOn();
        this.priv_gqk(this.priv_oqk(var1, var3.size() + 2), "Boot and close animation", flagx, () -> BootManager.setIntroOn(!flagx));
    }

    private WindowFrame priv_pqk(float var1, float var2, float var3) {
        List list = List.copyOf(Decorations.all());
        float f = 5.0F * this.s;
        float f1 = var3 - 20.0F * this.s;
        int i = Math.max(4, (int)((f1 + f) / (55.0F * this.s)));
        float f2 = (f1 - (float)(i - 1) * f) / (float)i;
        int j = (list.size() + 1 + i - 1) / i;
        WindowFrame windowframe = new WindowFrame(var1, var2, var3, 30.0F * this.s + (float)j * (f2 + f) + 30.0F * this.s);
        ScrollBar.panel(windowframe, 0.0F, 0.0F, this.s, this.a);
        int l = Decorations.shown();
        this.priv_vqk(windowframe, "G", "Decoration", l + " on");
        float f3 = windowframe.x() + 10.0F * this.s;
        float f4 = windowframe.y() + 30.0F * this.s;

        for (int k = 0; k < list.size(); k++) {
            this.priv_wqk((Decorations.Hovered)list.get(k), new WindowFrame(f3 + (float)(k % i) * (f2 + f), f4 + (float)(k / i) * (f2 + f), f2, f2));
        }

        int i1 = list.size();
        this.priv_lqk(new WindowFrame(f3 + (float)(i1 % i) * (f2 + f), f4 + (float)(i1 / i) * (f2 + f), f2, f2));
        float f5 = f4 + (float)j * (f2 + f) + 7.0F * this.s;
        float f6 = FontRegistry.sf_bold.getWidth("Reset place", 8.2F * this.s) + 26.0F * this.s;
        float f7 = FontRegistry.sf_bold.getWidth("Open folder", 8.2F * this.s) + 26.0F * this.s;
        WindowFrame windowframe1 = new WindowFrame(windowframe.right() - 10.0F * this.s - f6, f5 - 9.0F * this.s, f6, 18.0F * this.s);
        WindowFrame windowframe2 = new WindowFrame(windowframe1.x() - 4.0F * this.s - f7, windowframe1.y(), f7, 18.0F * this.s);
        Unnamed_Dcx.draw("#27", f3 + 5.0F * this.s, f5, 9.0F * this.s, ScrollBar.tint(-1962934273, this.a));
        ScrollBar.label(
            FontRegistry.sf_medium,
            "Drag on screen, scroll to resize",
            f3 + 15.0F * this.s,
            f5,
            8.2F * this.s,
            windowframe2.x() - f3 - 20.0F * this.s,
            ScrollBar.tint(-1962934273, this.a)
        );
        this.button("open folder", windowframe2, "#40", "Open folder", FramePage.Mode_er.NORMAL, Decorations::openFolder);
        this.button("reset place", windowframe1, "#2", "Reset place", FramePage.Mode_er.NORMAL, Decorations.shown() == 0 ? null : Decorations::resetPlaces);
        return windowframe;
    }

    @Override
    public boolean sidePanel() {
        return false;
    }

    @Override
    public boolean keyPressed(int var1) {
        if (!this.flag) {
            return super.keyPressed(var1);
        } else {
            if (var1 == 256) {
                this.flag = false;
            } else {
                this.priv_nqk(var1 != 261 && var1 != 259 ? var1 : -1);
            }

            return true;
        }
    }
}
