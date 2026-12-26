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
    private final NumberSetting setting10;
    private final SettingsPanel settingsPanel = new SettingsPanel();
    public static final float HEIGHT = 25.0F;
    public static final float TRACK_Y = 18.5F;
    private final Spring spring13 = new Spring(0.0, 0.2, 1.0);
    private boolean flag5;
    private float owner;
    private Spring spring14;
    private final Spring grabSpring = ScrollBar.grabSpring();

    public SliderRow(NumberSetting setting) {
        super(setting);
        this.setting10 = setting;
    }

    @Override
    public float render(float x, float lastY, float lastWidth, float x2, float y, float a, float scale, boolean var8) {
        this.lastX = x;
        this.lastY = lastY;
        this.lastWidth = lastWidth;
        this.lastHeight = 25.0F * scale;
        boolean flagx = MathHelper2.isHovered(x2, y, x, lastY, lastWidth, this.lastHeight);
        float clamped = Math.clamp(this.spring13.setOwner(!flagx && !this.flag5 ? 0.0 : 1.0).getFloat(), 0.0F, 1.0F);
        float f1 = this.settingsPanel.render(this.setting10.getValue(), this.setting10.increment, x + lastWidth, lastY, x2, y, a, scale, var8);
        ScrollBar.label(
            FontRegistry.sf_medium,
            this.setting10.getName(),
            x,
            lastY + 6.5F * scale,
            8.6F * scale,
            f1 - x - 6.0F * scale,
            ScrollBar.tint(ScrollBar.mix(-1107296257, -1, clamped), a)
        );
        float min = this.setting10.min;
        float max = this.setting10.max;
        float clamped2 = max - min <= 1.0E-4F ? 0.0F : Math.clamp((this.setting10.getValue() - min) / (max - min), 0.0F, 1.0F);
        if (this.spring14 == null) {
            this.spring14 = new Spring((double)clamped2, 0.32, 1.0);
        }

        if (this.flag5) {
            this.spring14.configure(0.08, 1.0).setOwner((double)this.owner);
        } else {
            this.spring14.configure(0.32, 0.86).setOwner((double)clamped2);
        }

        float f5 = this.grabSpring.setOwner(this.flag5 ? 1.0 : 0.0).getFloat();
        ScrollBar.sliderTrack(this.trackX(scale), lastY + 18.5F * scale, this.trackWidth(scale), this.spring14.getFloat(), clamped, f5, scale, a);
        return this.lastHeight;
    }

    @Override
    public boolean mouseClicked(float x, float y, int var3, float scale) {
        if (var3 != 0) {
            return false;
        } else if (this.settingsPanel.click(x, y)) {
            return true;
        } else {
            this.commitEdit();
            if (MathHelper2.isHovered(x, y, this.lastX, this.lastY, this.lastWidth, this.lastHeight)) {
                this.flag5 = true;
                UiSoundPlayer.sliderGrab();
                this.drag(x, scale);
                return true;
            } else {
                return false;
            }
        }
    }

    @Override
    public boolean mouseDragged(float mx, float my, float scale) {
        if (this.flag5) {
            this.drag(mx, scale);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void clearKeyboardFocus() {
        this.commitEdit();
    }

    @Override
    public boolean wantsKeyboard() {
        return this.settingsPanel.focused();
    }

    @Override
    public boolean mouseReleased(int var1) {
        if (var1 == 0 && this.flag5) {
            this.flag5 = false;
            UiSoundPlayer.sliderRelease();
            return true;
        } else {
            return false;
        }
    }

    private void commitEdit() {
        this.settingsPanel.finish(this::setValue);
    }

    private void setValue(double minimum) {
        this.setting10
            .setBounded(SettingsPanel.snap(minimum, this.setting10.min, this.setting10.manualMax(), this.setting10.min, this.setting10.increment));
    }

    private float trackX(float scale) {
        return this.lastX + 3.5F * scale;
    }

    private float trackWidth(float scale) {
        return this.lastWidth - 7.0F * scale;
    }

    @Override
    public boolean charTyped(char var1) {
        return this.settingsPanel.charTyped(var1);
    }

    @Override
    public boolean keyPressed(int var1) {
        return this.settingsPanel.keyPressed(var1, this::setValue);
    }

    private void drag(float x, float scale) {
        float f = this.trackX(scale);
        float f1 = this.trackWidth(scale);
        if (!(f1 <= 0.5F)) {
            float clamped = Math.clamp((x - f) / f1, 0.0F, 1.0F);
            this.owner = clamped;
            float min = this.setting10.min;
            float max = this.setting10.max;
            float f5 = min + (max - min) * clamped;
            float increment = this.setting10.increment;
            if (increment > 0.0F) {
                f5 = (float)Math.round((f5 - min) / increment) * increment + min;
            }

            float clamped2 = Math.clamp(f5, min, max);
            if (clamped2 != this.setting10.getValue()) {
                this.setting10.set(clamped2);
                UiSoundPlayer.sliderTick(clamped);
            }
        }
    }
}
