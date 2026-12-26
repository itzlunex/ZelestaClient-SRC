package zelesta.topka.other.screen.clickgui.rows;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.settings.Setting;

@Environment(EnvType.CLIENT)
public abstract class SettingRow {
    public static final float ROW = 18.8F;
    public static final float LABEL_ROW = 12.0F;
    public final Setting<?> setting;
    public float lastX;
    public float lastY;
    public float lastWidth;
    public float lastHeight;

    public SettingRow(Setting<?> var1) {
        this.setting = var1;
    }

    public abstract float render(float var1, float var2, float var3, float var4, float var5, float var6, float var7, boolean var8);

    public abstract boolean mouseClicked(float var1, float var2, int var3, float var4);

    public boolean mouseScrolled(float var1, float var2, float var3) {
        return false;
    }

    public float currentHeight(float var1) {
        return this.lastHeight;
    }

    public boolean mouseDragged(float var1, float var2, float var3) {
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
        return this.setting;
    }

    public boolean isVisible() {
        return this.setting != null && (this.setting.getVisible() == null || this.setting.getVisible().get());
    }
}
