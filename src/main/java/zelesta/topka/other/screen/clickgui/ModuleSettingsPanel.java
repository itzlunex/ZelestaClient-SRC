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
    private float floatValue = 1.0F;
    private float floatValue2;
    private float floatValue3;
    private float floatValue4;
    private long longValue;

    public void reset() {
        this.module = null;
        this.list.clear();
        this.floatValue2 = this.floatValue3 = 0.0F;
        this.windowFrame = null;
    }

    public Module getModule() {
        return this.module;
    }

    public void open(Module var1) {
        if (var1 != null) {
            this.module = var1;
            this.floatValue2 = this.floatValue3 = 0.0F;
            this.longValue = System.nanoTime();
            this.list.clear();
            this.list.addAll(createComponents(var1));
        }
    }

    public void render(WindowFrame var1, float var2, float var3, float var4, float var5, float var6) {
        this.windowFrame = var1;
        this.floatValue = var5;
        if (this.module != null) {
            this.floatValue2 = this.floatValue2 + (this.floatValue3 - this.floatValue2) * ScrollBar.glide(var6);
            if (Math.abs(this.floatValue2 - this.floatValue3) < 0.05F) {
                this.floatValue2 = this.floatValue3;
            }

            RenderStateGuard.enable(var1.x() - 4.0F * var5, var1.y(), var1.w() + 8.0F * var5, var1.h());
            boolean flag = var1.contains(var2, var3);
            float f = flag ? var2 : Float.NEGATIVE_INFINITY;
            float f1 = var1.y() - this.floatValue2;
            float f2 = (float)(System.nanoTime() - this.longValue) / 1000000.0F;
            int i = 0;
            int j = 0;

            for (SettingRow settingrow : this.list) {
                if (settingrow.isVisible()) {
                    j++;
                    float f3 = Math.clamp((f2 - (float)(i++) * 22.0F) / 220.0F, 0.0F, 1.0F);
                    float f4 = 1.0F - (1.0F - f3) * (1.0F - f3) * (1.0F - f3);
                    float f5 = settingrow.render(var1.x(), f1 + (1.0F - f4) * 6.0F * var5, var1.w(), f, var3, var4 * f4, var5, true);
                    f1 += f5 + 1.5F * var5;
                }
            }

            RenderStateGuard.disable();
            if (j == 0) {
                ScrollBar.center(FontRegistry.sf_medium, "No settings", var1.cx(), var1.y() + 26.0F * var5, 8.4F * var5, ScrollBar.tint(-1962934273, var4));
            }

            float f6 = f1 + this.floatValue2 - var1.y();
            this.floatValue4 = Math.max(0.0F, f6 - var1.h() + 4.0F * var5);
            this.floatValue3 = Math.min(this.floatValue3, this.floatValue4);
            WindowFrame windowframe = new WindowFrame(var1.x(), var1.y(), var1.w() + 3.5F * var5, var1.h());
            ScrollBar.scrollbar(windowframe, f6, this.floatValue2, this.floatValue4, var5, var4);
        }
    }

    public static List<SettingRow> createComponents(Module var0) {
        ArrayList arraylist = new ArrayList();

        for (Setting setting : var0.getSettings()) {
            if (setting instanceof BooleanSetting booleansetting) {
                arraylist.add(new HeaderRow(booleansetting));
            } else if (setting instanceof NumberSetting numbersetting) {
                arraylist.add(new SliderRow(numbersetting));
            } else if (setting instanceof RangeSetting rangesetting) {
                arraylist.add(new TextRow(rangesetting));
            } else if (setting instanceof ModeSetting modesetting) {
                arraylist.add(new GroupRow(modesetting));
            } else if (setting instanceof ImageModeSetting imagemodesetting) {
                arraylist.add(new ButtonRow(imagemodesetting));
            } else if (setting instanceof MultiModeSetting multimodesetting) {
                arraylist.add(new BooleanRow(multimodesetting));
            } else if (setting instanceof ColorSetting colorsetting) {
                arraylist.add(new ColorRow(colorsetting));
            } else if (setting instanceof BindSetting bindsetting) {
                arraylist.add(new BindRow(bindsetting));
            } else if (setting instanceof StringSetting stringsetting) {
                arraylist.add(new StringRow(stringsetting));
            } else if (setting instanceof ButtonSetting buttonsetting) {
                arraylist.add(new ModeRow(buttonsetting));
            } else if (setting instanceof RegistryListSetting) {
                arraylist.add(new RegistryListRow(setting));
            }
        }

        return arraylist;
    }

    public boolean mouseClicked(float var1, float var2, int var3) {
        if (this.module != null && this.windowFrame != null && this.windowFrame.contains(var1, var2)) {
            for (SettingRow settingrow : this.list) {
                if (settingrow.isVisible() && settingrow.mouseClicked(var1, var2, var3, this.floatValue)) {
                    if (var3 == 0) {
                        for (SettingRow settingrow1 : this.list) {
                            if (settingrow1 != settingrow) {
                                settingrow1.clearKeyboardFocus();
                            }
                        }
                    }

                    return true;
                }
            }

            if (var3 == 0) {
                this.list.forEach(SettingRow::clearKeyboardFocus);
            }

            return true;
        } else {
            this.list.forEach(SettingRow::clearKeyboardFocus);
            return false;
        }
    }

    public boolean mouseDragged(float var1, float var2) {
        for (SettingRow settingrow : this.list) {
            if (settingrow.mouseDragged(var1, var2, this.floatValue)) {
                return true;
            }
        }

        return false;
    }

    public boolean wantsKeyboard() {
        return this.list.stream().anyMatch(var0 -> var0.isVisible() && var0.wantsKeyboard());
    }

    public void mouseReleased(int var1) {
        for (SettingRow settingrow : this.list) {
            settingrow.mouseReleased(var1);
        }
    }

    public void clearFocus() {
        this.list.forEach(SettingRow::clearKeyboardFocus);
        this.mouseReleased(0);
    }

    public boolean charTyped(char var1) {
        for (SettingRow settingrow : this.list) {
            if (settingrow.isVisible() && settingrow.charTyped(var1)) {
                return true;
            }
        }

        return false;
    }

    public boolean keyPressed(int var1) {
        for (SettingRow settingrow : this.list) {
            if (settingrow.isVisible() && settingrow.keyPressed(var1)) {
                return true;
            }
        }

        return false;
    }

    public boolean scroll(float var1, float var2, float var3) {
        if (this.windowFrame != null && this.windowFrame.contains(var1, var2)) {
            for (SettingRow settingrow : this.list) {
                if (settingrow.isVisible() && settingrow.mouseScrolled(var1, var2, var3)) {
                    return true;
                }
            }

            this.floatValue3 = Math.clamp(this.floatValue3 - var3 * 40.0F * this.floatValue, 0.0F, this.floatValue4);
            return true;
        } else {
            return false;
        }
    }
}
