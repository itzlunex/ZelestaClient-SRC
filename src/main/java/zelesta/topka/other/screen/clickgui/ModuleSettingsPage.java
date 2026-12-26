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
    private Category render = Category.RENDER;
    private String text = "";
    private Module module;
    private Runnable runnable2;

    public void scope(Category render, String text, Runnable action) {
        this.render = render;
        this.text = text;
        this.runnable2 = action;
    }

    public boolean binding() {
        return this.module != null;
    }

    public void activateSearchResult() {
        if (!this.text.isBlank()) {
            this.grid.update(this.render, this.text);
            Module module = this.grid.first();
            if (module != null) {
                toggleModule(module);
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

    private void startBinding(Module module) {
        this.module = this.module == module ? null : module;
        if (this.module != null) {
            UiSoundPlayer.bindStart();
        }
    }

    private void bindKey(int boardKey) {
        this.module.setKey(boardKey);
        this.module = null;
        if (boardKey == -1) {
            UiSoundPlayer.bindReset();
        } else {
            UiSoundPlayer.bindSet();
        }
    }

    private void resetModule(Module module) {
        ConfigManager configManager = Client.get().configManager();
        if (configManager.hasModuleDefaults(module)) {
            String bigName = module.getBigName();
            InputOverlay.show("Reset module settings", "Restore the default settings for " + bigName + "?", "Reset", () -> {
                configManager.resetModuleSettings(module);
                this.grid.refresh(module);
            });
        }
    }

    private static void toggleModule(Module module) {
        boolean isToggled = module.isToggled();
        module.toggle();
        if (isToggled != module.isToggled() && MinecraftClient.getInstance().player == null) {
            UiSoundPlayer.toggle(module.isToggled());
        }
    }

    private SettingRow activeKeyboardRow() {
        for (SettingRow openSetting : this.grid.openSettings()) {
            if (openSetting.isVisible() && openSetting.wantsKeyboard()) {
                return openSetting;
            }
        }

        return null;
    }

    @Override
    public boolean mouseClicked(float mx, float my, int boardKey) {
        if (this.module != null && boardKey >= 2) {
            this.bindKey(boardKey);
            return true;
        } else if (super.mouseClicked(mx, my, boardKey)) {
            return true;
        } else {
            ModuleGrid.Hit hit = this.grid.hit(mx, my, this.module);
            List<SettingRow> openSettings = this.grid.openSettings();
            if (hit == null || hit.part() != ModuleGrid.Part.SETTINGS) {
                openSettings.forEach(SettingRow::clearKeyboardFocus);
            }

            if (hit == null) {
                return false;
            } else {
                Module module = hit.module();
                switch (hit.part()) {
                    case SETTINGS:
                        for (SettingRow settingRow : this.grid.settingsOf(module)) {
                            if (settingRow.isVisible() && settingRow.mouseClicked(mx, my, boardKey, this.s)) {
                                for (SettingRow openSetting : openSettings) {
                                    if (openSetting != settingRow) {
                                        openSetting.clearKeyboardFocus();
                                    }
                                }

                                return true;
                            }
                        }

                        return true;
                    case BIND:
                        this.startBinding(module);
                        break;
                    case RESET:
                        if (boardKey == 0) {
                            this.resetModule(module);
                        }
                        break;
                    case EXPAND:
                        if (boardKey <= 1) {
                            this.grid.toggleOpen(module);
                        }
                        break;
                    case TOGGLE:
                        if (boardKey == 2) {
                            this.startBinding(module);
                        } else if (boardKey == 1) {
                            this.grid.toggleOpen(module);
                        } else {
                            this.grid.hold(module);
                            toggleModule(module);
                        }
                }

                return true;
            }
        }
    }

    @Override
    public boolean mouseDragged(float mx, float my) {
        if (super.mouseDragged(mx, my)) {
            return true;
        } else {
            for (SettingRow openSetting : this.grid.openSettings()) {
                if (openSetting.mouseDragged(mx, my, this.s)) {
                    return true;
                }
            }

            return false;
        }
    }

    @Override
    public boolean wantsKeyboard() {
        return this.module != null || this.activeKeyboardRow() != null || super.wantsKeyboard();
    }

    @Override
    public void mouseReleased(int var1) {
        super.mouseReleased(var1);
        this.grid.hold(null);

        for (SettingRow openSetting : this.grid.openSettings()) {
            openSetting.mouseReleased(var1);
        }
    }

    @Override
    public void draw() {
        this.grid.update(this.render, this.text);
        this.grid.render(this.window, this.mx, this.my, this.s, this.a, this.module);
        if (this.grid.shown() <= 0 && !this.text.isBlank()) {
            float centerX = this.window.cx();
            float centerY = this.window.y() + 164.0F * this.s;
            ScrollBar.center(
                FontRegistry.sf_bold,
                "No module called \"" + FontRegistry.sf_bold.fit(this.text.strip(), 10.0F * this.s, 200.0F * this.s) + "\"",
                centerX,
                centerY,
                10.0F * this.s,
                ScrollBar.tint(-1, this.a)
            );
            this.button(
                "clear search",
                new WindowFrame(centerX - 40.0F * this.s, centerY + 13.0F * this.s, 80.0F * this.s, 18.0F * this.s),
                null,
                "Clear search",
                FramePage.Mode_er.NORMAL,
                this.runnable2
            );
        }
    }

    @Override
    public void blur() {
        super.blur();

        for (SettingRow openSetting : this.grid.openSettings()) {
            openSetting.clearKeyboardFocus();
        }
    }

    @Override
    public boolean sidePanel() {
        return false;
    }

    @Override
    public boolean charTyped(CharInput charInput) {
        if (this.module != null) {
            return true;
        } else {
            SettingRow activeKeyboardRow = this.activeKeyboardRow();
            return activeKeyboardRow == null ? super.charTyped(charInput) : charInput.isValidChar() && activeKeyboardRow.charTyped(charInput.asString().charAt(0));
        }
    }

    @Override
    public boolean keyPressed(int var1) {
        if (this.module == null) {
            SettingRow activeKeyboardRow = this.activeKeyboardRow();
            return activeKeyboardRow != null ? activeKeyboardRow.keyPressed(var1) : super.keyPressed(var1);
        } else {
            this.bindKey(var1 != 256 && var1 != 259 && var1 != 261 ? var1 : -1);
            return true;
        }
    }

    @Override
    public boolean scroll(float lastMouseX, float lastMouseY, float var3) {
        for (SettingRow openSetting : this.grid.openSettings()) {
            if (openSetting.isVisible() && openSetting.mouseScrolled(lastMouseX, lastMouseY, var3)) {
                return true;
            }
        }

        return this.grid.scroll(var3);
    }
}
