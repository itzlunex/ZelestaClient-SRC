package zelesta.topka.other.screen.clickgui;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.Setting;
import zelesta.topka.features.module.api.settings.impl.BindSetting;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ButtonSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ImageModeSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.api.settings.impl.RangeSetting;
import zelesta.topka.features.module.api.settings.impl.RegistryListSetting;
import zelesta.topka.features.module.api.settings.impl.StringSetting;
import zelesta.topka.other.screen.clickgui.rows.BindRow;
import zelesta.topka.other.screen.clickgui.rows.BooleanRow;
import zelesta.topka.other.screen.clickgui.rows.ButtonRow;
import zelesta.topka.other.screen.clickgui.rows.ColorRow;
import zelesta.topka.other.screen.clickgui.rows.GroupRow;
import zelesta.topka.other.screen.clickgui.rows.HeaderRow;
import zelesta.topka.other.screen.clickgui.rows.ModeRow;
import zelesta.topka.other.screen.clickgui.rows.RegistryListRow;
import zelesta.topka.other.screen.clickgui.rows.SettingRow;
import zelesta.topka.other.screen.clickgui.rows.SliderRow;
import zelesta.topka.other.screen.clickgui.rows.StringRow;
import zelesta.topka.other.screen.clickgui.rows.TextRow;
import zelesta.topka.other.utils.render.RenderStateGuard;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class ModuleSettingsPanel {
    private static final float FLOAT_VALUE = 1.5F;
    private Module module;
    private final List<SettingRow> list = new ArrayList<>();
    private WindowFrame windowFrame;
    private float scale = 1.0F;
    private float floatValue2;
    private float floatValue3;
    private float floatValue4;
    private long lastTime;

    public void reset() {
        this.module = null;
        this.list.clear();
        this.floatValue2 = this.floatValue3 = 0.0F;
        this.windowFrame = null;
    }

    public Module getModule() {
        return this.module;
    }

    public void open(Module module) {
        if (module != null) {
            this.module = module;
            this.floatValue2 = this.floatValue3 = 0.0F;
            this.lastTime = System.nanoTime();
            this.list.clear();
            this.list.addAll(createComponents(module));
        }
    }

    public void render(WindowFrame windowFrame, float x, float y, float a, float scale, float step) {
        this.windowFrame = windowFrame;
        this.scale = scale;
        if (this.module != null) {
            this.floatValue2 = this.floatValue2 + (this.floatValue3 - this.floatValue2) * ScrollBar.glide(step);
            if (Math.abs(this.floatValue2 - this.floatValue3) < 0.05F) {
                this.floatValue2 = this.floatValue3;
            }

            RenderStateGuard.enable(windowFrame.x() - 4.0F * scale, windowFrame.y(), windowFrame.w() + 8.0F * scale, windowFrame.h());
            boolean flag = windowFrame.contains(x, y);
            float x2 = flag ? x : Float.NEGATIVE_INFINITY;
            float f1 = windowFrame.y() - this.floatValue2;
            float f2 = (float)(System.nanoTime() - this.lastTime) / 1000000.0F;
            int i = 0;
            int j = 0;

            for (SettingRow settingRow : this.list) {
                if (settingRow.isVisible()) {
                    j++;
                    float clamped = Math.clamp((f2 - (float)(i++) * 22.0F) / 220.0F, 0.0F, 1.0F);
                    float f4 = 1.0F - (1.0F - clamped) * (1.0F - clamped) * (1.0F - clamped);
                    float f5 = settingRow.render(windowFrame.x(), f1 + (1.0F - f4) * 6.0F * scale, windowFrame.w(), x2, y, a * f4, scale, true);
                    f1 += f5 + 1.5F * scale;
                }
            }

            RenderStateGuard.disable();
            if (j == 0) {
                ScrollBar.center(FontRegistry.sf_medium, "No settings", windowFrame.cx(), windowFrame.y() + 26.0F * scale, 8.4F * scale, ScrollBar.tint(-1962934273, a));
            }

            float height = f1 + this.floatValue2 - windowFrame.y();
            this.floatValue4 = Math.max(0.0F, height - windowFrame.h() + 4.0F * scale);
            this.floatValue3 = Math.min(this.floatValue3, this.floatValue4);
            WindowFrame main = new WindowFrame(windowFrame.x(), windowFrame.y(), windowFrame.w() + 3.5F * scale, windowFrame.h());
            ScrollBar.scrollbar(main, height, this.floatValue2, this.floatValue4, scale, a);
        }
    }

    public static List<SettingRow> createComponents(Module module) {
        ArrayList list = new ArrayList();

        for (Setting setting : module.getSettings()) {
            if (setting instanceof BooleanSetting setting2) {
                list.add(new HeaderRow(setting2));
            } else if (setting instanceof NumberSetting setting3) {
                list.add(new SliderRow(setting3));
            } else if (setting instanceof RangeSetting setting4) {
                list.add(new TextRow(setting4));
            } else if (setting instanceof ModeSetting setting5) {
                list.add(new GroupRow(setting5));
            } else if (setting instanceof ImageModeSetting setting6) {
                list.add(new ButtonRow(setting6));
            } else if (setting instanceof MultiModeSetting setting7) {
                list.add(new BooleanRow(setting7));
            } else if (setting instanceof ColorSetting setting8) {
                list.add(new ColorRow(setting8));
            } else if (setting instanceof BindSetting setting9) {
                list.add(new BindRow(setting9));
            } else if (setting instanceof StringSetting setting10) {
                list.add(new StringRow(setting10));
            } else if (setting instanceof ButtonSetting setting11) {
                list.add(new ModeRow(setting11));
            } else if (setting instanceof RegistryListSetting) {
                list.add(new RegistryListRow(setting));
            }
        }

        return list;
    }

    public boolean mouseClicked(float x, float y, int boardKey) {
        if (this.module != null && this.windowFrame != null && this.windowFrame.contains(x, y)) {
            for (SettingRow settingRow : this.list) {
                if (settingRow.isVisible() && settingRow.mouseClicked(x, y, boardKey, this.scale)) {
                    if (boardKey == 0) {
                        for (SettingRow settingRow2 : this.list) {
                            if (settingRow2 != settingRow) {
                                settingRow2.clearKeyboardFocus();
                            }
                        }
                    }

                    return true;
                }
            }

            if (boardKey == 0) {
                this.list.forEach(SettingRow::clearKeyboardFocus);
            }

            return true;
        } else {
            this.list.forEach(SettingRow::clearKeyboardFocus);
            return false;
        }
    }

    public boolean mouseDragged(float mx, float my) {
        for (SettingRow settingRow : this.list) {
            if (settingRow.mouseDragged(mx, my, this.scale)) {
                return true;
            }
        }

        return false;
    }

    public boolean wantsKeyboard() {
        return this.list.stream().anyMatch(settingRow -> settingRow.isVisible() && settingRow.wantsKeyboard());
    }

    public void mouseReleased(int var1) {
        for (SettingRow settingRow : this.list) {
            settingRow.mouseReleased(var1);
        }
    }

    public void clearFocus() {
        this.list.forEach(SettingRow::clearKeyboardFocus);
        this.mouseReleased(0);
    }

    public boolean charTyped(char var1) {
        for (SettingRow settingRow : this.list) {
            if (settingRow.isVisible() && settingRow.charTyped(var1)) {
                return true;
            }
        }

        return false;
    }

    public boolean keyPressed(int var1) {
        for (SettingRow settingRow : this.list) {
            if (settingRow.isVisible() && settingRow.keyPressed(var1)) {
                return true;
            }
        }

        return false;
    }

    public boolean scroll(float x, float y, float var3) {
        if (this.windowFrame != null && this.windowFrame.contains(x, y)) {
            for (SettingRow settingRow : this.list) {
                if (settingRow.isVisible() && settingRow.mouseScrolled(x, y, var3)) {
                    return true;
                }
            }

            this.floatValue3 = Math.clamp(this.floatValue3 - var3 * 40.0F * this.scale, 0.0F, this.floatValue4);
            return true;
        } else {
            return false;
        }
    }
}
