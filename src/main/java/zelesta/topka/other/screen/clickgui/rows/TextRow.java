package zelesta.topka.other.screen.clickgui.rows;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.anim.Spring;
import zelesta.topka.features.module.api.settings.impl.RangeSetting;
import zelesta.topka.other.screen.clickgui.ScrollBar;
import zelesta.topka.other.screen.clickgui.SettingsPanel;
import zelesta.topka.other.screen.clickgui.UiSoundPlayer;
import zelesta.topka.other.utils.math.MathHelper2;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class TextRow extends SettingRow {
    private final RangeSetting setting12;
    private final SettingsPanel settingsPanel2 = new SettingsPanel();
    private final SettingsPanel settingsPanel3 = new SettingsPanel();
    private final Spring grabSpring2 = ScrollBar.grabSpring();
    private final Spring grabSpring3 = ScrollBar.grabSpring();
    private boolean flag6;
    private boolean flag7;

    public TextRow(RangeSetting setting) {
        super(setting);
        this.setting12 = setting;
    }

    @Override
    public float render(float x, float lastY, float lastWidth, float x2, float y, float a, float scale, boolean var8) {
        this.lastX = x;
        this.lastY = lastY;
        this.lastWidth = lastWidth;
        this.lastHeight = 25.0F * scale;
        boolean flagx = this.flag6 || MathHelper2.isHovered(x2, y, x, lastY, lastWidth, this.lastHeight);
        float f = this.settingsPanel3.render(this.setting12.getSelectedMax(), this.setting12.increment, x + lastWidth, lastY, x2, y, a, scale, var8);
        float f1 = this.settingsPanel2
            .render(this.setting12.getSelectedMin(), this.setting12.increment, f - 7.5F * scale, lastY, x2, y, a, scale, var8);
        int color = ScrollBar.tint(-1962934273, a);
        Draw.rect(f - 5.0F * scale, lastY + 6.2F * scale, 2.4F * scale, 0.6F * scale, color);
        ScrollBar.label(
            FontRegistry.sf_medium,
            this.setting12.getName(),
            x,
            lastY + 6.5F * scale,
            8.6F * scale,
            f1 - x - 6.0F * scale,
            ScrollBar.tint(flagx ? -1 : -1107296257, a)
        );
        float f2 = lastY + 18.5F * scale;
        float height = 2.4F * scale;
        float x3 = this.valueX(this.setting12.getSelectedMin(), scale);
        float x4 = this.valueX(this.setting12.getSelectedMax(), scale);
        Draw.rect(x, f2 - height / 2.0F, lastWidth, height, ScrollBar.tint(385875967, a), height / 2.0F);
        if (x4 > x3) {
            ScrollBar.accentFill(x3, f2 - height / 2.0F, x4 - x3, height, 1.0F, height / 2.0F, a);
        }

        float hover = flagx ? 1.0F : 0.0F;
        float f7 = this.grabSpring2.setOwner(this.flag6 && this.flag7 ? 1.0 : 0.0).getFloat();
        float f8 = this.grabSpring3.setOwner(this.flag6 && !this.flag7 ? 1.0 : 0.0).getFloat();
        ScrollBar.sliderKnob(x3, f2, hover, f7, scale, a);
        if (x4 != x3) {
            ScrollBar.sliderKnob(x4, f2, hover, f8, scale, a);
        }

        return this.lastHeight;
    }

    private float valueX(float selectedMin, float scale) {
        return this.lastX + 3.5F * scale + this.trackWidth(scale) * this.valueProgress(selectedMin);
    }

    @Override
    public boolean mouseClicked(float x, float y, int var3, float scale) {
        if (var3 != 0 || !MathHelper2.isHovered(x, y, this.lastX, this.lastY, this.lastWidth, this.lastHeight)) {
            return false;
        } else if (this.settingsPanel2.click(x, y)) {
            this.settingsPanel3.finish(this::setMaximum);
            return true;
        } else if (this.settingsPanel3.click(x, y)) {
            this.settingsPanel2.finish(this::setMinimum);
            return true;
        } else {
            this.clearKeyboardFocus();
            float f = this.valueX(this.setting12.getSelectedMin(), scale);
            float f1 = this.valueX(this.setting12.getSelectedMax(), scale);
            this.flag7 = x <= (f + f1) / 2.0F;
            this.flag6 = true;
            UiSoundPlayer.sliderGrab();
            this.dragHandle(x, scale);
            return true;
        }
    }

    @Override
    public boolean mouseDragged(float mx, float my, float scale) {
        if (!this.flag6) {
            return false;
        } else {
            this.dragHandle(mx, scale);
            return true;
        }
    }

    @Override
    public void clearKeyboardFocus() {
        this.settingsPanel2.finish(this::setMinimum);
        this.settingsPanel3.finish(this::setMaximum);
    }

    @Override
    public boolean wantsKeyboard() {
        return this.settingsPanel2.focused() || this.settingsPanel3.focused();
    }

    @Override
    public boolean mouseReleased(int var1) {
        if (var1 == 0 && this.flag6) {
            this.flag6 = false;
            UiSoundPlayer.sliderRelease();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean charTyped(char var1) {
        return this.settingsPanel2.charTyped(var1) || this.settingsPanel3.charTyped(var1);
    }

    @Override
    public boolean keyPressed(int var1) {
        return this.settingsPanel2.keyPressed(var1, this::setMinimum) || this.settingsPanel3.keyPressed(var1, this::setMaximum);
    }

    private float trackWidth(float scale) {
        return Math.max(1.0F, this.lastWidth - 7.0F * scale);
    }

    private float valueProgress(float selectedMin) {
        float f = this.setting12.max - this.setting12.min;
        return f > 0.0F ? Math.clamp((selectedMin - this.setting12.min) / f, 0.0F, 1.0F) : 0.0F;
    }

    private void dragHandle(float x, float scale) {
        float clamped = Math.clamp((x - this.lastX - 3.5F * scale) / this.trackWidth(scale), 0.0F, 1.0F);
        float f1 = this.setting12.min + (this.setting12.max - this.setting12.min) * clamped;
        float increment = this.setting12.increment;
        if (increment > 0.0F) {
            f1 = this.setting12.min + (float)Math.round((f1 - this.setting12.min) / increment) * increment;
        }

        float selectedMin = this.setting12.getSelectedMin();
        float selectedMax = this.setting12.getSelectedMax();
        float clamped2 = this.flag7 ? Math.clamp(f1, this.setting12.min, selectedMax) : Math.clamp(f1, selectedMin, this.setting12.max);
        if (clamped2 != (this.flag7 ? selectedMin : selectedMax)) {
            this.setting12.set(this.flag7 ? clamped2 : selectedMin, this.flag7 ? selectedMax : clamped2);
            UiSoundPlayer.sliderTick(clamped);
        }
    }

    private void setMaximum(double maximum) {
        this.setting12
            .set(
                this.setting12.getSelectedMin(),
                SettingsPanel.snap(maximum, this.setting12.getSelectedMin(), this.setting12.max, this.setting12.min, this.setting12.increment)
            );
    }

    private void setMinimum(double minimum) {
        this.setting12
            .set(
                SettingsPanel.snap(minimum, this.setting12.min, this.setting12.getSelectedMax(), this.setting12.min, this.setting12.increment),
                this.setting12.getSelectedMax()
            );
    }
}
