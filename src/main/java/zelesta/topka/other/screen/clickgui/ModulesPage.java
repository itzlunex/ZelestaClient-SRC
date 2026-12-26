package zelesta.topka.other.screen.clickgui;

import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.MinecraftClient;
import zelesta.engine.Client;
import zelesta.hud.anim.Spring;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.impl.render.EntityEsp;
import zelesta.topka.other.config.ConfigManager;
import zelesta.topka.other.screen.InputOverlay;
import zelesta.topka.other.screen.clickgui.rows.BindRow;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.Unnamed_Dcx;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class ModulesPage extends FramePage {
    private static final CompactModuleGrid.Mode_kw[] MODE_KWS = CompactModuleGrid.Mode_kw.values();
    private static final List<String> LIST = Arrays.stream(MODE_KWS).map(var0 -> var0.label).toList();
    private final CompactModuleGrid grid = new CompactModuleGrid();
    private final ModuleSettingsPanel moduleSettingsPanel = new ModuleSettingsPanel();
    private final Spring spring = ScrollBar.switchSpring(false);
    private Category category = Category.RENDER;
    private CompactModuleGrid.Mode_kw modeKw = CompactModuleGrid.Mode_kw.ALL;
    private String text = "";
    private boolean flag;
    private Module module;
    private float floatValue = 1.0F;

    public void scope(Category var1, String var2) {
        if (!var2.equals(this.text)) {
            this.flag = true;
        }

        this.category = var1;
        this.text = var2;
    }

    public boolean binding() {
        return this.module != null;
    }

    public Category category() {
        return this.category;
    }

    public void activateSearchResult() {
        if (!this.text.isBlank()) {
            this.grid.update(this.category, this.text, this.modeKw);
            Module modulex = this.grid.first();
            if (modulex != null) {
                this.priv_yqd(modulex);
                priv_aqe(modulex);
            }
        }
    }

    @Override
    public String title() {
        return "Modules";
    }

    public void configLoaded() {
        this.grid.reset();
        this.moduleSettingsPanel.reset();
        this.module = null;
    }

    public void cancelBinding() {
        this.module = null;
    }

    @Override
    public void opened() {
        super.opened();
        this.module = null;
        this.moduleSettingsPanel.reset();
        this.grid.reset();
        this.floatValue = 0.0F;
    }

    private void priv_yqd(Module var1) {
        if (var1 != null && this.moduleSettingsPanel.getModule() != var1) {
            this.module = null;
            this.moduleSettingsPanel.open(var1);
            this.spring.snap(var1.isToggled() ? 1.0 : 0.0);
            this.floatValue = 0.0F;
        }
    }

    public CompactModuleGrid grid() {
        return this.grid;
    }

    @Override
    public boolean mouseClicked(float var1, float var2, int var3) {
        if (this.module != null && var3 >= 2) {
            this.priv_bbqd(var3);
            return true;
        } else if (this.moduleSettingsPanel.mouseClicked(var1, var2, var3)) {
            return true;
        } else if (super.mouseClicked(var1, var2, var3)) {
            return true;
        } else if (this.main != null && var3 <= 2) {
            CompactModuleGrid.Hit compactmodulegrid$hit = this.grid.hit(this.main, var1, var2, this.s, this.module);
            if (compactmodulegrid$hit == null) {
                return false;
            } else {
                if (var3 != 2 && (var3 != 0 || !compactmodulegrid$hit.bind())) {
                    if (var3 == 0) {
                        priv_aqe(compactmodulegrid$hit.module());
                    } else {
                        if (this.moduleSettingsPanel.getModule() != compactmodulegrid$hit.module()) {
                            UiSoundPlayer.button();
                        }

                        this.priv_yqd(compactmodulegrid$hit.module());
                    }
                } else {
                    this.priv_yqd(compactmodulegrid$hit.module());
                    this.priv_aaqd(compactmodulegrid$hit.module());
                }

                return true;
            }
        } else {
            return false;
        }
    }

    @Override
    public boolean mouseDragged(float var1, float var2) {
        return super.mouseDragged(var1, var2) || this.moduleSettingsPanel.mouseDragged(var1, var2);
    }

    @Override
    public boolean wantsKeyboard() {
        return this.module != null || this.moduleSettingsPanel.wantsKeyboard() || super.wantsKeyboard();
    }

    @Override
    public void mouseReleased(int var1) {
        super.mouseReleased(var1);
        this.moduleSettingsPanel.mouseReleased(var1);
    }

    @Override
    public void draw() {
        this.grid.update(this.category, this.text, this.modeKw);
        Module modulex = this.moduleSettingsPanel.getModule();
        if (modulex == null || this.flag && (!this.text.isBlank() || !this.grid.contains(modulex))) {
            Module module1 = this.priv_lqd();
            if (module1 == null) {
                if (modulex != null) {
                    this.moduleSettingsPanel.reset();
                }
            } else {
                this.priv_yqd(module1);
            }
        }

        this.flag = false;
        this.floatValue = this.floatValue + (1.0F - this.floatValue) * this.step;
        WindowFrame windowframe = new WindowFrame(this.head.right() - 78.0F * this.s, this.head.cy() - 7.5F * this.s, 78.0F * this.s, 15.0F * this.s);
        this.segmented("filter", windowframe, LIST, this.modeKw.ordinal(), var1x -> {
            this.modeKw = MODE_KWS[var1x];
            this.flag = !this.text.isBlank();
        });
        this.grid.render(this.window, this.main, this.mx, this.my, this.s, this.a, this.step, this.moduleSettingsPanel.getModule(), this.module);
        this.priv_mqd();
    }

    @Override
    public void blur() {
        super.blur();
        this.moduleSettingsPanel.clearFocus();
    }

    @Override
    public boolean charTyped(CharInput var1) {
        if (this.module != null) {
            return true;
        } else {
            return !this.moduleSettingsPanel.wantsKeyboard()
                ? super.charTyped(var1)
                : var1.isValidChar() && this.moduleSettingsPanel.charTyped(var1.asString().charAt(0));
        }
    }

    @Override
    public boolean keyPressed(int var1) {
        if (this.module == null) {
            return this.moduleSettingsPanel.wantsKeyboard() ? this.moduleSettingsPanel.keyPressed(var1) : super.keyPressed(var1);
        } else {
            this.priv_bbqd(var1 != 256 && var1 != 259 && var1 != 261 ? var1 : -1);
            return true;
        }
    }

    @Override
    public boolean scroll(float var1, float var2, float var3) {
        if (this.main != null && this.main.contains(var1, var2)) {
            this.grid.scroll(var3, this.s);
            return true;
        } else {
            return this.moduleSettingsPanel.scroll(var1, var2, var3);
        }
    }

    private Module priv_lqd() {
        if (this.category == Category.RENDER && this.text.isBlank()) {
            Module modulex = Client.get().moduleManager().get(EntityEsp.class);
            if (modulex != null && this.grid.contains(modulex)) {
                return modulex;
            }
        }

        return this.grid.first();
    }

    private void priv_mqd() {
        Module modulex = this.moduleSettingsPanel.getModule();
        if (modulex == null) {
            Unnamed_Dcx.draw("#43", this.side.cx(), this.side.cy() - 9.0F * this.s, 12.0F * this.s, ScrollBar.tint(-1962934273, this.a));
            ScrollBar.center(
                FontRegistry.sf_medium, "Select a module", this.side.cx(), this.side.cy() + 7.0F * this.s, 8.4F * this.s, ScrollBar.tint(-1962934273, this.a)
            );
        } else {
            float f = this.a * (0.4F + 0.6F * this.floatValue);
            float f1 = this.side.x() + 10.0F * this.s;
            float f2 = this.side.w() - 20.0F * this.s;
            float f3 = this.side.y() + 13.0F * this.s;
            float f4 = this.side.y() + 24.0F * this.s;
            float f5 = 19.0F * this.s;
            float f6 = 10.5F * this.s;
            WindowFrame windowframe = new WindowFrame(this.side.right() - 10.0F * this.s - f5, (f3 + f4 - f6) / 2.0F, f5, f6);
            float f7 = windowframe.x() - f1 - 6.0F * this.s;
            ScrollBar.toggle(
                windowframe.x(),
                windowframe.y(),
                windowframe.w(),
                windowframe.h(),
                this.spring.setOwner(modulex.isToggled() ? 1.0 : 0.0).getFloat(),
                this.hover("inspector toggle", windowframe),
                this.s,
                f
            );
            this.action(
                new WindowFrame(
                    windowframe.x() - 3.0F * this.s, windowframe.y() - 3.0F * this.s, windowframe.w() + 6.0F * this.s, windowframe.h() + 6.0F * this.s
                ),
                () -> priv_aqe(modulex)
            );
            ScrollBar.label(FontRegistry.sf_bold, modulex.getBigName(), f1, f3, 9.0F * this.s, f7, ScrollBar.tint(-1, f));
            String s = modulex.getDesc();
            String s4;
            if (s != null && !s.isBlank()) {
                s4 = s;
            } else {
                s4 = modulex.getCategory().getName();
                String s3 = ModuleIcons.group(modulex);
                s4 = s4 + " / " + s3;
            }

            ScrollBar.label(FontRegistry.sf_regular, s4, f1, f4, 7.8F * this.s, f7, ScrollBar.tint(-1962934273, f));
            float f8 = 1.0F - this.floatValue;
            float f9 = this.side.y() + 38.0F * this.s;
            float f10 = this.side.bottom() - 38.0F * this.s;
            this.moduleSettingsPanel.render(new WindowFrame(f1 + f8 * f8 * 7.0F * this.s, f9, f2, f10 - f9), this.mx, this.my, f, this.s, this.step);
            Draw.rect(
                this.side.x() + 8.0F * this.s,
                this.side.bottom() - 34.0F * this.s,
                this.side.w() - 16.0F * this.s,
                0.55F * this.s,
                ScrollBar.tint(234881023, this.a)
            );
            ConfigManager configmanager = Client.get().configManager();
            boolean flagx = configmanager.hasModuleDefaults(modulex);
            float f11 = 17.0F * this.s;
            WindowFrame windowframe1 = new WindowFrame(this.side.x() + 12.0F * this.s + f11, this.side.bottom() - 25.4F * this.s, f11, f11);
            this.iconButton(
                "reset",
                new WindowFrame(this.side.x() + 8.0F * this.s, windowframe1.y(), f11, f11),
                "#2",
                flagx ? () -> InputOverlay.show("Reset module settings", "Restore the default settings for " + modulex.getBigName() + "?", "Reset", () -> {
                        configmanager.resetModuleSettings(modulex);
                        this.moduleSettingsPanel.open(modulex);
                    }) : null
            );
            this.priv_nqd(modulex, windowframe1, f);
        }
    }

    private static void priv_aqe(Module var0) {
        boolean flagx = var0.isToggled();
        var0.toggle();
        if (flagx != var0.isToggled() && MinecraftClient.getInstance().player == null) {
            UiSoundPlayer.toggle(var0.isToggled());
        }
    }

    private void priv_nqd(Module var1, WindowFrame var2, float var3) {
        boolean flagx = this.module == var1;
        String s = BindRow.shortKey(var1.getKey());
        float f = this.hover("bind box", var2);
        ScrollBar.keycap(var1, var2.x(), var2.y(), var2.w(), var2.h(), s, f, flagx, this.s, var3);
        this.action(var2, () -> this.priv_aaqd(var1));
    }

    private void priv_aaqd(Module var1) {
        this.module = this.module == var1 ? null : var1;
        if (this.module != null) {
            UiSoundPlayer.bindStart();
        }
    }

    private void priv_bbqd(int var1) {
        this.module.setKey(var1);
        this.module = null;
        if (var1 == -1) {
            UiSoundPlayer.bindReset();
        } else {
            UiSoundPlayer.bindSet();
        }
    }
}
