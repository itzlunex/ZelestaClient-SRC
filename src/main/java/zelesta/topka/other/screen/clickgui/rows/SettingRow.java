package zelesta.topka.other.screen.clickgui.rows;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.settings.Setting;

@Environment(EnvType.CLIENT)
public abstract class SettingRow {
    public static final float ROW = 18.8F;
    public static final float LABEL_ROW = 12.0F;
    public final Setting<?> setting9;
    public float lastX;
    public float lastY;
    public float lastWidth;
    public float lastHeight;

    public SettingRow(Setting<?> setting) {
        this.setting9 = setting;
    }

    public abstract float render(float x, float var2, float var3, float x2, float y, float a, float scale, boolean var8);

    public abstract boolean mouseClicked(float x, float y, int boardKey, float scale);

    public boolean mouseScrolled(float x, float y, float var3) {
        return false;
    }

    public float currentHeight(float var1) {
        return this.lastHeight;
    }

    public boolean mouseDragged(float mx, float my, float scale) {
        return false;
    }

    public void clearKeyboardFocus() {
    }

    public boolean wantsKeyboard() {
        return false;
    }

    public boolean mouseReleased(int var1) {
        return false;
    }

    public boolean isExpanded() {
        return false;
    }

    public boolean charTyped(char var1) {
        return false;
    }

    public boolean keyPressed(int var1) {
        return false;
    }

    public Setting<?> getSetting() {
        return this.setting9;
    }

    public boolean isVisible() {
        return this.setting9 != null && (this.setting9.getVisible() == null || this.setting9.getVisible().get());
    }
}
