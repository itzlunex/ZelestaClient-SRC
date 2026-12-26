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
    private final RangeSetting rangeSetting;
    private final SettingsPanel settingsPanel = new SettingsPanel();
    private final SettingsPanel settingsPanel2 = new SettingsPanel();
    private final Spring spring = ScrollBar.grabSpring();
    private final Spring spring2 = ScrollBar.grabSpring();
    private boolean flag;
    private boolean flag2;

    public TextRow(RangeSetting var1) {
        super(var1);
        this.rangeSetting = var1;
    }

    @Override
    public float render(float var1, float var2, float var3, float var4, float var5, float var6, float var7, boolean var8) {
        this.lastX = var1;
        this.lastY = var2;
        this.lastWidth = var3;
        this.lastHeight = 25.0F * var7;
        boolean flagx = this.flag || MathHelper2.isHovered(var4, var5, var1, var2, var3, this.lastHeight);
        float f = this.settingsPanel2.render(this.rangeSetting.getSelectedMax(), this.rangeSetting.increment, var1 + var3, var2, var4, var5, var6, var7, var8);
        float f1 = this.settingsPanel
            .render(this.rangeSetting.getSelectedMin(), this.rangeSetting.increment, f - 7.5F * var7, var2, var4, var5, var6, var7, var8);
        int i = ScrollBar.tint(-1962934273, var6);
        Draw.rect(f - 5.0F * var7, var2 + 6.2F * var7, 2.4F * var7, 0.6F * var7, i);
        ScrollBar.label(
            FontRegistry.sf_medium,
            this.rangeSetting.getName(),
            var1,
            var2 + 6.5F * var7,
            8.6F * var7,
            f1 - var1 - 6.0F * var7,
            ScrollBar.tint(flagx ? -1 : -1107296257, var6)
        );
        float f2 = var2 + 18.5F * var7;
        float f3 = 2.4F * var7;
        float f4 = this.priv_iqu(this.rangeSetting.getSelectedMin(), var7);
        float f5 = this.priv_iqu(this.rangeSetting.getSelectedMax(), var7);
        Draw.rect(var1, f2 - f3 / 2.0F, var3, f3, ScrollBar.tint(385875967, var6), f3 / 2.0F);
        if (f5 > f4) {
            ScrollBar.accentFill(f4, f2 - f3 / 2.0F, f5 - f4, f3, 1.0F, f3 / 2.0F, var6);
        }

        float f6 = flagx ? 1.0F : 0.0F;
        float f7 = this.spring.setOwner(this.flag && this.flag2 ? 1.0 : 0.0).getFloat();
        float f8 = this.spring2.setOwner(this.flag && !this.flag2 ? 1.0 : 0.0).getFloat();
        ScrollBar.sliderKnob(f4, f2, f6, f7, var7, var6);
        if (f5 != f4) {
            ScrollBar.sliderKnob(f5, f2, f6, f8, var7, var6);
        }

        return this.lastHeight;
    }

    private float priv_iqu(float var1, float var2) {
        return this.lastX + 3.5F * var2 + this.priv_vqu(var2) * this.priv_uqu(var1);
    }

    @Override
    public boolean mouseClicked(float var1, float var2, int var3, float var4) {
        if (var3 != 0 || !MathHelper2.isHovered(var1, var2, this.lastX, this.lastY, this.lastWidth, this.lastHeight)) {
            return false;
        } else if (this.settingsPanel.click(var1, var2)) {
            this.settingsPanel2.finish(this::priv_fqu);
            return true;
        } else if (this.settingsPanel2.click(var1, var2)) {
            this.settingsPanel.finish(this::priv_gqu);
            return true;
        } else {
            this.clearKeyboardFocus();
            float f = this.priv_iqu(this.rangeSetting.getSelectedMin(), var4);
            float f1 = this.priv_iqu(this.rangeSetting.getSelectedMax(), var4);
            this.flag2 = var1 <= (f + f1) / 2.0F;
            this.flag = true;
            UiSoundPlayer.sliderGrab();
            this.priv_oqu(var1, var4);
            return true;
        }
    }

    @Override
    public boolean mouseDragged(float var1, float var2, float var3) {
        if (!this.flag) {
            return false;
        } else {
            this.priv_oqu(var1, var3);
            return true;
        }
    }

    @Override
    public void clearKeyboardFocus() {
        this.settingsPanel.finish(this::priv_gqu);
        this.settingsPanel2.finish(this::priv_fqu);
    }

    @Override
    public boolean wantsKeyboard() {
        return this.settingsPanel.focused() || this.settingsPanel2.focused();
    }

    @Override
    public boolean mouseReleased(int var1) {
        if (var1 == 0 && this.flag) {
            this.flag = false;
            UiSoundPlayer.sliderRelease();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean charTyped(char var1) {
        return this.settingsPanel.charTyped(var1) || this.settingsPanel2.charTyped(var1);
    }

    @Override
    public boolean keyPressed(int var1) {
        return this.settingsPanel.keyPressed(var1, this::priv_gqu) || this.settingsPanel2.keyPressed(var1, this::priv_fqu);
    }

    private float priv_vqu(float var1) {
        return Math.max(1.0F, this.lastWidth - 7.0F * var1);
    }

    private float priv_uqu(float var1) {
        float f = this.rangeSetting.max - this.rangeSetting.min;
        return f > 0.0F ? Math.clamp((var1 - this.rangeSetting.min) / f, 0.0F, 1.0F) : 0.0F;
    }

    private void priv_oqu(float var1, float var2) {
        float f = Math.clamp((var1 - this.lastX - 3.5F * var2) / this.priv_vqu(var2), 0.0F, 1.0F);
        float f1 = this.rangeSetting.min + (this.rangeSetting.max - this.rangeSetting.min) * f;
        float f2 = this.rangeSetting.increment;
        if (f2 > 0.0F) {
            f1 = this.rangeSetting.min + (float)Math.round((f1 - this.rangeSetting.min) / f2) * f2;
        }

        float f3 = this.rangeSetting.getSelectedMin();
        float f4 = this.rangeSetting.getSelectedMax();
        float f5 = this.flag2 ? Math.clamp(f1, this.rangeSetting.min, f4) : Math.clamp(f1, f3, this.rangeSetting.max);
        if (f5 != (this.flag2 ? f3 : f4)) {
            this.rangeSetting.set(this.flag2 ? f5 : f3, this.flag2 ? f4 : f5);
            UiSoundPlayer.sliderTick(f);
        }
    }

    private void priv_fqu(double var1) {
        this.rangeSetting
            .set(
                this.rangeSetting.getSelectedMin(),
                SettingsPanel.snap(var1, this.rangeSetting.getSelectedMin(), this.rangeSetting.max, this.rangeSetting.min, this.rangeSetting.increment)
            );
    }

    private void priv_gqu(double var1) {
        this.rangeSetting
            .set(
                SettingsPanel.snap(var1, this.rangeSetting.min, this.rangeSetting.getSelectedMax(), this.rangeSetting.min, this.rangeSetting.increment),
                this.rangeSetting.getSelectedMax()
            );
    }
}
