package zelesta.topka.other.screen.clickgui.rows;

import java.awt.Color;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.anim.Spring;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.other.screen.clickgui.ScrollBar;
import zelesta.topka.other.screen.clickgui.UiSoundPlayer;
import zelesta.topka.other.utils.math.MathHelper2;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.RenderStateGuard;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class ColorRow extends SettingRow {
    private final ColorSetting setting4;
    private final Spring spring3 = new Spring(0.0, 0.3, 1.0);
    private boolean expanded;
    private float floatValue;
    private float floatValue3;
    private float floatValue4;
    private float floatValue5 = 1.0F;
    private boolean flag;
    private boolean flag2;
    private boolean flag3;
    private static final float FLOAT_VALUE_3 = 5.0F;
    private static final float FLOAT_VALUE_4 = 82.0F;

    public ColorRow(ColorSetting setting) {
        super(setting);
        this.setting4 = setting;
        this.readColor();
    }

    @Override
    public float render(float x, float lastY, float lastWidth, float x2, float y, float a, float scale, boolean var8) {
        this.lastX = x;
        this.lastY = lastY;
        this.lastWidth = lastWidth;
        float clamped = Math.clamp(this.spring3.setOwner(this.expanded ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
        float f1 = 18.8F * scale;
        this.lastHeight = f1 + (82.0F * scale + 3.0F * scale) * clamped;
        boolean flagx = MathHelper2.isHovered(x2, y, x, lastY, lastWidth, f1);
        float centerY = lastY + f1 / 2.0F;
        float width = 8.7F * scale;
        float x3 = x + lastWidth - width;
        int setting = this.setting4.getValue();
        Draw.roundedWidget(x3, centerY - width / 2.0F, width, width, width / 2.0F, ScrollBar.tint(setting, a), ScrollBar.tint(352321535, a));
        String text = String.format(Locale.ROOT, "#%06X", setting & 16777215);
        float size = 8.4F * scale;
        float right = x3 - 5.0F * scale;
        ScrollBar.right(FontRegistry.sf_medium, text, right, centerY, size, ScrollBar.tint(ScrollBar.mix(-1962934273, -1, flagx ? 1.0F : 0.0F), a));
        ScrollBar.label(
            FontRegistry.sf_medium,
            this.setting4.getName(),
            x,
            centerY,
            8.6F * scale,
            right - FontRegistry.sf_medium.getWidth(text, size) - x - 6.0F * scale,
            ScrollBar.tint(flagx ? -1 : -1107296257, a)
        );
        if (clamped > 0.02F) {
            float a2 = a * clamped;
            RenderStateGuard.enable(x, lastY + f1, lastWidth, 82.0F * scale * clamped + scale);
            ScrollBar.card(x, lastY + f1, lastWidth, 82.0F * scale, -1946157056, 352321535, scale, a2);
            float x4 = this.innerX(scale);
            float y2 = this.pickerY(scale);
            float width2 = this.innerWidth(scale);
            float height = this.pickerHeight(scale);
            int j = Color.HSBtoRGB(this.floatValue, 1.0F, 1.0F);
            Draw.gradientRect(
                x4,
                y2,
                width2,
                height,
                new int[]{ScrollBar.tint(-1, a2), ScrollBar.tint(j | 0xFF000000, a2), ScrollBar.tint(-16777216, a2), ScrollBar.tint(-16777216, a2)},
                3.5F * scale
            );
            float centerX = x4 + width2 * this.floatValue3;
            float centerY2 = y2 + height * (1.0F - this.floatValue4);
            Draw.circle(centerX, centerY2, 3.4F * scale, ScrollBar.tint(Integer.MIN_VALUE, a2));
            Draw.circle(centerX, centerY2, 2.7F * scale, ScrollBar.tint(-1, a2));
            Draw.circle(centerX, centerY2, 1.9F * scale, ScrollBar.tint(setting | 0xFF000000, a2));
            float height2 = 5.0F * scale;
            float y3 = this.hueSliderY(scale);
            float f16 = width2 / 6.0F;
            int[] aint = new int[]{-65536, -256, -16711936, -16711681, -16776961, -65281, -65536};

            for (int k = 0; k < 6; k++) {
                float halfHeight = k == 0 ? height2 / 2.0F : 0.0F;
                float halfHeight2 = k == 5 ? height2 / 2.0F : 0.0F;
                Draw.gradientRect(
                    x4 + (float)k * f16,
                    y3,
                    f16 + (k < 5 ? 0.5F : 0.0F),
                    height2,
                    new int[]{ScrollBar.tint(aint[k], a2), ScrollBar.tint(aint[k + 1], a2), ScrollBar.tint(aint[k + 1], a2), ScrollBar.tint(aint[k], a2)},
                    halfHeight,
                    halfHeight2,
                    halfHeight2,
                    halfHeight
                );
            }

            drawHandle(x4 + width2 * this.floatValue, y3 + height2 / 2.0F, scale, a2);
            float y4 = this.alphaSliderY(scale);
            int color = setting | 0xFF000000;
            Draw.gradientLR(x4, y4, width2, height2, ScrollBar.tint(color, 0.08F * a2), ScrollBar.tint(color, a2), height2 / 2.0F);
            ScrollBar.rim(x4, y4, width2, height2, height2 / 2.0F, 352321535, a2);
            drawHandle(x4 + width2 * this.floatValue5, y4 + height2 / 2.0F, scale, a2);
            RenderStateGuard.disable();
        }

        return this.lastHeight;
    }

    @Override
    public boolean mouseClicked(float x, float y, int var3, float scale) {
        if (var3 != 0) {
            return false;
        } else if (MathHelper2.isHovered(x, y, this.lastX, this.lastY, this.lastWidth, 18.8F * scale)) {
            this.expanded = !this.expanded;
            if (this.expanded) {
                this.readColor();
            }

            UiSoundPlayer.expand(this.expanded);
            return true;
        } else if (!this.expanded) {
            return false;
        } else {
            float f = 3.0F * scale;
            if (MathHelper2.isHovered(
                x, y, this.innerX(scale) - f, this.pickerY(scale) - f, this.innerWidth(scale) + 2.0F * f, this.pickerHeight(scale) + 2.0F * f
            )) {
                this.flag = true;
                this.dragSaturationBrightness(x, y, scale);
                return true;
            } else if (MathHelper2.isHovered(
                x, y, this.innerX(scale) - f, this.hueSliderY(scale) - f, this.innerWidth(scale) + 2.0F * f, 5.0F * scale + 2.0F * f
            )) {
                this.flag2 = true;
                this.dragHue(x, scale);
                return true;
            } else if (MathHelper2.isHovered(
                x, y, this.innerX(scale) - f, this.alphaSliderY(scale) - f, this.innerWidth(scale) + 2.0F * f, 5.0F * scale + 2.0F * f
            )) {
                this.flag3 = true;
                this.dragAlpha(x, scale);
                return true;
            } else {
                return MathHelper2.isHovered(x, y, this.lastX, this.lastY, this.lastWidth, this.lastHeight);
            }
        }
    }

    @Override
    public boolean mouseDragged(float x, float my, float scale) {
        if (this.flag) {
            this.dragSaturationBrightness(x, my, scale);
            return true;
        } else if (this.flag2) {
            this.dragHue(x, scale);
            return true;
        } else if (this.flag3) {
            this.dragAlpha(x, scale);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean mouseReleased(int var1) {
        if (var1 == 0) {
            this.flag = false;
            this.flag2 = false;
            this.flag3 = false;
            return true;
        } else {
            return false;
        }
    }

    private float innerWidth(float scale) {
        return this.lastWidth - 2.0F * this.padding(scale);
    }

    private float padding(float scale) {
        return 4.0F * scale;
    }

    private float pickerHeight(float scale) {
        return 52.0F * scale;
    }

    private float hueSliderY(float scale) {
        return this.pickerY(scale) + this.pickerHeight(scale) + 6.0F * scale;
    }

    private float alphaSliderY(float scale) {
        return this.hueSliderY(scale) + 11.0F * scale;
    }

    private float innerX(float scale) {
        return this.lastX + this.padding(scale);
    }

    private static void drawHandle(float centerX, float centerY, float scale, float a) {
        float radius = 3.6F * scale;
        Draw.circle(centerX, centerY, radius + 0.8F * scale, ScrollBar.tint(1493172224, a));
        Draw.circle(centerX, centerY, radius, ScrollBar.tint(-1, a));
    }

    private void readColor() {
        int setting = this.setting4.getValue();
        int j = setting >> 24 & 0xFF;
        int k = setting >> 16 & 0xFF;
        int l = setting >> 8 & 0xFF;
        int i1 = setting & 0xFF;
        float[] afloat = Color.RGBtoHSB(k, l, i1, null);
        this.floatValue = afloat[0];
        this.floatValue3 = afloat[1];
        this.floatValue4 = afloat[2];
        this.floatValue5 = (float)j / 255.0F;
    }

    private void applyColor() {
        int i = Color.HSBtoRGB(this.floatValue, this.floatValue3, this.floatValue4) & 16777215;
        int j = Math.round(this.floatValue5 * 255.0F) & 0xFF;
        this.setting4.set(j << 24 | i);
    }

    private float pickerY(float scale) {
        return this.lastY + 18.8F * scale + this.padding(scale);
    }

    private void dragAlpha(float x, float scale) {
        float clamped = Math.clamp((x - this.innerX(scale)) / this.innerWidth(scale), 0.0F, 1.0F);
        if (Math.abs(clamped - this.floatValue5) >= 0.004F) {
            UiSoundPlayer.colorTick(clamped);
        }

        this.floatValue5 = clamped;
        this.applyColor();
    }

    private void dragSaturationBrightness(float x, float y, float scale) {
        float clamped = Math.clamp((x - this.innerX(scale)) / this.innerWidth(scale), 0.0F, 1.0F);
        float clamped2 = Math.clamp(1.0F - (y - this.pickerY(scale)) / this.pickerHeight(scale), 0.0F, 1.0F);
        if (Math.abs(clamped - this.floatValue3) >= 0.004F || Math.abs(clamped2 - this.floatValue4) >= 0.004F) {
            UiSoundPlayer.colorTick((clamped + clamped2) * 0.5F);
        }

        this.floatValue3 = clamped;
        this.floatValue4 = clamped2;
        this.applyColor();
    }

    private void dragHue(float x, float scale) {
        float clamped = Math.clamp((x - this.innerX(scale)) / this.innerWidth(scale), 0.0F, 1.0F);
        if (Math.abs(clamped - this.floatValue) >= 0.004F) {
            UiSoundPlayer.colorTick(clamped);
        }

        this.floatValue = clamped;
        this.applyColor();
    }

    @Override
    public boolean isExpanded() {
        return this.expanded;
    }
}
