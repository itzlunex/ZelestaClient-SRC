package zelesta.topka.other.screen.clickgui.rows;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.anim.Spring;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.screen.clickgui.ScrollBar;
import zelesta.topka.other.screen.clickgui.SettingsPanel;
import zelesta.topka.other.screen.clickgui.UiSoundPlayer;
import zelesta.topka.other.utils.math.MathHelper2;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class SliderRow extends SettingRow {
    private final NumberSetting numberSetting;
    private final SettingsPanel settingsPanel = new SettingsPanel();
    public static final float HEIGHT = 25.0F;
    public static final float TRACK_Y = 18.5F;
    private final Spring spring = new Spring(0.0, 0.2, 1.0);
    private boolean flag;
    private float floatValue;
    private Spring spring2;
    private final Spring spring3 = ScrollBar.grabSpring();

    public SliderRow(NumberSetting var1) {
        super(var1);
        this.numberSetting = var1;
    }

    @Override
    public float render(float var1, float var2, float var3, float var4, float var5, float var6, float var7, boolean var8) {
        this.lastX = var1;
        this.lastY = var2;
        this.lastWidth = var3;
        this.lastHeight = 25.0F * var7;
        boolean flagx = MathHelper2.isHovered(var4, var5, var1, var2, var3, this.lastHeight);
        float f = Math.clamp(this.spring.setOwner(!flagx && !this.flag ? 0.0 : 1.0).getFloat(), 0.0F, 1.0F);
        float f1 = this.settingsPanel.render(this.numberSetting.getValue(), this.numberSetting.increment, var1 + var3, var2, var4, var5, var6, var7, var8);
        ScrollBar.label(
            FontRegistry.sf_medium,
            this.numberSetting.getName(),
            var1,
            var2 + 6.5F * var7,
            8.6F * var7,
            f1 - var1 - 6.0F * var7,
            ScrollBar.tint(ScrollBar.mix(-1107296257, -1, f), var6)
        );
        float f2 = this.numberSetting.min;
        float f3 = this.numberSetting.max;
        float f4 = f3 - f2 <= 1.0E-4F ? 0.0F : Math.clamp((this.numberSetting.getValue() - f2) / (f3 - f2), 0.0F, 1.0F);
        if (this.spring2 == null) {
            this.spring2 = new Spring((double)f4, 0.32, 1.0);
        }

        if (this.flag) {
            this.spring2.configure(0.08, 1.0).setOwner((double)this.floatValue);
        } else {
            this.spring2.configure(0.32, 0.86).setOwner((double)f4);
        }

        float f5 = this.spring3.setOwner(this.flag ? 1.0 : 0.0).getFloat();
        ScrollBar.sliderTrack(this.priv_vqv(var7), var2 + 18.5F * var7, this.priv_oqv(var7), this.spring2.getFloat(), f, f5, var7, var6);
        return this.lastHeight;
    }

    @Override
    public boolean mouseClicked(float var1, float var2, int var3, float var4) {
        if (var3 != 0) {
            return false;
        } else if (this.settingsPanel.click(var1, var2)) {
            return true;
        } else {
            this.priv_fqv();
            if (MathHelper2.isHovered(var1, var2, this.lastX, this.lastY, this.lastWidth, this.lastHeight)) {
                this.flag = true;
                UiSoundPlayer.sliderGrab();
                this.priv_gqv(var1, var4);
                return true;
            } else {
                return false;
            }
        }
    }

    @Override
    public boolean mouseDragged(float var1, float var2, float var3) {
        if (this.flag) {
            this.priv_gqv(var1, var3);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void clearKeyboardFocus() {
        this.priv_fqv();
    }

    @Override
    public boolean wantsKeyboard() {
        return this.settingsPanel.focused();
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

    private void priv_fqv() {
        this.settingsPanel.finish(this::priv_pqv);
    }

    private void priv_pqv(double var1) {
        this.numberSetting
            .setBounded(SettingsPanel.snap(var1, this.numberSetting.min, this.numberSetting.manualMax(), this.numberSetting.min, this.numberSetting.increment));
    }

    private float priv_vqv(float var1) {
        return this.lastX + 3.5F * var1;
    }

    private float priv_oqv(float var1) {
        return this.lastWidth - 7.0F * var1;
    }

    @Override
    public boolean charTyped(char var1) {
        return this.settingsPanel.charTyped(var1);
    }

    @Override
    public boolean keyPressed(int var1) {
        return this.settingsPanel.keyPressed(var1, this::priv_pqv);
    }

    private void priv_gqv(float var1, float var2) {
        float f = this.priv_vqv(var2);
        float f1 = this.priv_oqv(var2);
        if (!(f1 <= 0.5F)) {
            float f2 = Math.clamp((var1 - f) / f1, 0.0F, 1.0F);
            this.floatValue = f2;
            float f3 = this.numberSetting.min;
            float f4 = this.numberSetting.max;
            float f5 = f3 + (f4 - f3) * f2;
            float f6 = this.numberSetting.increment;
            if (f6 > 0.0F) {
                f5 = (float)Math.round((f5 - f3) / f6) * f6 + f3;
            }

            float f7 = Math.clamp(f5, f3, f4);
            if (f7 != this.numberSetting.getValue()) {
                this.numberSetting.set(f7);
                UiSoundPlayer.sliderTick(f2);
            }
        }
    }
}
