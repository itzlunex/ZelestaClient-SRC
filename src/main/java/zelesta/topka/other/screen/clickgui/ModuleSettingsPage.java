package zelesta.topka.other.screen.clickgui;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.MinecraftClient;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.other.config.ConfigManager;
import zelesta.topka.other.screen.InputOverlay;
import zelesta.topka.other.screen.clickgui.rows.SettingRow;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class ModuleSettingsPage extends FramePage {
    private final ModuleGrid grid = new ModuleGrid();
    private Category category = Category.RENDER;
    private String text = "";
    private Module module;
    private Runnable runnable;

    public void scope(Category var1, String var2, Runnable var3) {
        this.category = var1;
        this.text = var2;
        this.runnable = var3;
    }

    public boolean binding() {
        return this.module != null;
    }

    public void activateSearchResult() {
        if (!this.text.isBlank()) {
            this.grid.update(this.category, this.text);
            Module modulex = this.grid.first();
            if (modulex != null) {
                priv_zqm(modulex);
            }
        }
    }

    @Override
    public String title() {
        return "Modules";
    }

    public void configLoaded() {
        this.grid.reset();
        this.module = null;
    }

    public void cancelBinding() {
        this.module = null;
    }

    @Override
    public void opened() {
        super.opened();
        this.module = null;
        this.grid.reset();
    }

    public ModuleGrid grid() {
        return this.grid;
    }

    private void priv_qqm(Module var1) {
        this.module = this.module == var1 ? null : var1;
        if (this.module != null) {
            UiSoundPlayer.bindStart();
        }
    }

    private void priv_rqm(int var1) {
        this.module.setKey(var1);
        this.module = null;
        if (var1 == -1) {
            UiSoundPlayer.bindReset();
        } else {
            UiSoundPlayer.bindSet();
        }
    }

    private void priv_sqm(Module var1) {
        ConfigManager configmanager = Client.get().configManager();
        if (configmanager.hasModuleDefaults(var1)) {
            String s = var1.getBigName();
            InputOverlay.show("Reset module settings", "Restore the default settings for " + s + "?", "Reset", () -> {
                configmanager.resetModuleSettings(var1);
                this.grid.refresh(var1);
            });
        }
    }

    private static void priv_zqm(Module var0) {
        boolean flag = var0.isToggled();
        var0.toggle();
        if (flag != var0.isToggled() && MinecraftClient.getInstance().player == null) {
            UiSoundPlayer.toggle(var0.isToggled());
        }
    }

    private SettingRow priv_xqm() {
        for (SettingRow settingrow : this.grid.openSettings()) {
            if (settingrow.isVisible() && settingrow.wantsKeyboard()) {
                return settingrow;
            }
        }

        return null;
    }

    @Override
    public boolean mouseClicked(float var1, float var2, int var3) {
        if (this.module != null && var3 >= 2) {
            this.priv_rqm(var3);
            return true;
        } else if (super.mouseClicked(var1, var2, var3)) {
            return true;
        } else {
            ModuleGrid.Hit modulegrid$hit = this.grid.hit(var1, var2, this.module);
            List<SettingRow> list = this.grid.openSettings();
            if (modulegrid$hit == null || modulegrid$hit.part() != ModuleGrid.Part.SETTINGS) {
                list.forEach(SettingRow::clearKeyboardFocus);
            }

            if (modulegrid$hit == null) {
                return false;
            } else {
                Module modulex = modulegrid$hit.module();
                switch (modulegrid$hit.part()) {
                    case SETTINGS:
                        for (SettingRow settingrow : this.grid.settingsOf(modulex)) {
                            if (settingrow.isVisible() && settingrow.mouseClicked(var1, var2, var3, this.s)) {
                                for (SettingRow settingrow1 : list) {
                                    if (settingrow1 != settingrow) {
                                        settingrow1.clearKeyboardFocus();
                                    }
                                }

                                return true;
                            }
                        }

                        return true;
                    case BIND:
                        this.priv_qqm(modulex);
                        break;
                    case RESET:
                        if (var3 == 0) {
                            this.priv_sqm(modulex);
                        }
                        break;
                    case EXPAND:
                        if (var3 <= 1) {
                            this.grid.toggleOpen(modulex);
                        }
                        break;
                    case TOGGLE:
                        if (var3 == 2) {
                            this.priv_qqm(modulex);
                        } else if (var3 == 1) {
                            this.grid.toggleOpen(modulex);
                        } else {
                            this.grid.hold(modulex);
                            priv_zqm(modulex);
                        }
                }

                return true;
            }
        }
    }

    @Override
    public boolean mouseDragged(float var1, float var2) {
        if (super.mouseDragged(var1, var2)) {
            return true;
        } else {
            for (SettingRow settingrow : this.grid.openSettings()) {
                if (settingrow.mouseDragged(var1, var2, this.s)) {
                    return true;
                }
            }

            return false;
        }
    }

    @Override
    public boolean wantsKeyboard() {
        return this.module != null || this.priv_xqm() != null || super.wantsKeyboard();
    }

    @Override
    public void mouseReleased(int var1) {
        super.mouseReleased(var1);
        this.grid.hold(null);

        for (SettingRow settingrow : this.grid.openSettings()) {
            settingrow.mouseReleased(var1);
        }
    }

    @Override
    public void draw() {
        this.grid.update(this.category, this.text);
        this.grid.render(this.window, this.mx, this.my, this.s, this.a, this.module);
        if (this.grid.shown() <= 0 && !this.text.isBlank()) {
            float f = this.window.cx();
            float f1 = this.window.y() + 164.0F * this.s;
            ScrollBar.center(
                FontRegistry.sf_bold,
                "No module called \"" + FontRegistry.sf_bold.fit(this.text.strip(), 10.0F * this.s, 200.0F * this.s) + "\"",
                f,
                f1,
                10.0F * this.s,
                ScrollBar.tint(-1, this.a)
            );
            this.button(
                "clear search",
                new WindowFrame(f - 40.0F * this.s, f1 + 13.0F * this.s, 80.0F * this.s, 18.0F * this.s),
                null,
                "Clear search",
                FramePage.Mode_er.NORMAL,
                this.runnable
            );
        }
    }

    @Override
    public void blur() {
        super.blur();

        for (SettingRow settingrow : this.grid.openSettings()) {
            settingrow.clearKeyboardFocus();
        }
    }

    @Override
    public boolean sidePanel() {
        return false;
    }

    @Override
    public boolean charTyped(CharInput var1) {
        if (this.module != null) {
            return true;
        } else {
            SettingRow settingrow = this.priv_xqm();
            return settingrow == null ? super.charTyped(var1) : var1.isValidChar() && settingrow.charTyped(var1.asString().charAt(0));
        }
    }

    @Override
    public boolean keyPressed(int var1) {
        if (this.module == null) {
            SettingRow settingrow = this.priv_xqm();
            return settingrow != null ? settingrow.keyPressed(var1) : super.keyPressed(var1);
        } else {
            this.priv_rqm(var1 != 256 && var1 != 259 && var1 != 261 ? var1 : -1);
            return true;
        }
    }

    @Override
    public boolean scroll(float var1, float var2, float var3) {
        for (SettingRow settingrow : this.grid.openSettings()) {
            if (settingrow.isVisible() && settingrow.mouseScrolled(var1, var2, var3)) {
                return true;
            }
        }

        return this.grid.scroll(var3);
    }
}
