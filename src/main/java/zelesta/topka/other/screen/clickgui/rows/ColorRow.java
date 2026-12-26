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
    private final ColorSetting colorSetting;
    private final Spring spring = new Spring(0.0, 0.3, 1.0);
    private boolean expanded;
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private float floatValue4 = 1.0F;
    private boolean flag;
    private boolean flag2;
    private boolean flag3;
    private static final float FLOAT_VALUE = 5.0F;
    private static final float FLOAT_VALUE_2 = 82.0F;

    public ColorRow(ColorSetting var1) {
        super(var1);
        this.colorSetting = var1;
        this.priv_kqt();
    }

    @Override
    public float render(float var1, float var2, float var3, float var4, float var5, float var6, float var7, boolean var8) {
        this.lastX = var1;
        this.lastY = var2;
        this.lastWidth = var3;
        float f = Math.clamp(this.spring.setOwner(this.expanded ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
        float f1 = 18.8F * var7;
        this.lastHeight = f1 + (82.0F * var7 + 3.0F * var7) * f;
        boolean flagx = MathHelper2.isHovered(var4, var5, var1, var2, var3, f1);
        float f2 = var2 + f1 / 2.0F;
        float f3 = 8.7F * var7;
        float f4 = var1 + var3 - f3;
        int i = this.colorSetting.getValue();
        Draw.roundedWidget(f4, f2 - f3 / 2.0F, f3, f3, f3 / 2.0F, ScrollBar.tint(i, var6), ScrollBar.tint(352321535, var6));
        String s = String.format(Locale.ROOT, "#%06X", i & 16777215);
        float f5 = 8.4F * var7;
        float f6 = f4 - 5.0F * var7;
        ScrollBar.right(FontRegistry.sf_medium, s, f6, f2, f5, ScrollBar.tint(ScrollBar.mix(-1962934273, -1, flagx ? 1.0F : 0.0F), var6));
        ScrollBar.label(
            FontRegistry.sf_medium,
            this.colorSetting.getName(),
            var1,
            f2,
            8.6F * var7,
            f6 - FontRegistry.sf_medium.getWidth(s, f5) - var1 - 6.0F * var7,
            ScrollBar.tint(flagx ? -1 : -1107296257, var6)
        );
        if (f > 0.02F) {
            float f7 = var6 * f;
            RenderStateGuard.enable(var1, var2 + f1, var3, 82.0F * var7 * f + var7);
            ScrollBar.card(var1, var2 + f1, var3, 82.0F * var7, -1946157056, 352321535, var7, f7);
            float f8 = this.priv_rqt(var7);
            float f9 = this.priv_zqt(var7);
            float f10 = this.priv_sqt(var7);
            float f11 = this.priv_xqt(var7);
            int j = Color.HSBtoRGB(this.floatValue, 1.0F, 1.0F);
            Draw.gradientRect(
                f8,
                f9,
                f10,
                f11,
                new int[]{ScrollBar.tint(-1, f7), ScrollBar.tint(j | 0xFF000000, f7), ScrollBar.tint(-16777216, f7), ScrollBar.tint(-16777216, f7)},
                3.5F * var7
            );
            float f12 = f8 + f10 * this.floatValue2;
            float f13 = f9 + f11 * (1.0F - this.floatValue3);
            Draw.circle(f12, f13, 3.4F * var7, ScrollBar.tint(Integer.MIN_VALUE, f7));
            Draw.circle(f12, f13, 2.7F * var7, ScrollBar.tint(-1, f7));
            Draw.circle(f12, f13, 1.9F * var7, ScrollBar.tint(i | 0xFF000000, f7));
            float f14 = 5.0F * var7;
            float f15 = this.priv_eqt(var7);
            float f16 = f10 / 6.0F;
            int[] aint = new int[]{-65536, -256, -16711936, -16711681, -16776961, -65281, -65536};

            for (int k = 0; k < 6; k++) {
                float f17 = k == 0 ? f14 / 2.0F : 0.0F;
                float f18 = k == 5 ? f14 / 2.0F : 0.0F;
                Draw.gradientRect(
                    f8 + (float)k * f16,
                    f15,
                    f16 + (k < 5 ? 0.5F : 0.0F),
                    f14,
                    new int[]{ScrollBar.tint(aint[k], f7), ScrollBar.tint(aint[k + 1], f7), ScrollBar.tint(aint[k + 1], f7), ScrollBar.tint(aint[k], f7)},
                    f17,
                    f18,
                    f18,
                    f17
                );
            }

            priv_uqt(f8 + f10 * this.floatValue, f15 + f14 / 2.0F, var7, f7);
            float f19 = this.priv_iqt(var7);
            int l = i | 0xFF000000;
            Draw.gradientLR(f8, f19, f10, f14, ScrollBar.tint(l, 0.08F * f7), ScrollBar.tint(l, f7), f14 / 2.0F);
            ScrollBar.rim(f8, f19, f10, f14, f14 / 2.0F, 352321535, f7);
            priv_uqt(f8 + f10 * this.floatValue4, f19 + f14 / 2.0F, var7, f7);
            RenderStateGuard.disable();
        }

        return this.lastHeight;
    }

    @Override
    public boolean mouseClicked(float var1, float var2, int var3, float var4) {
        if (var3 != 0) {
            return false;
        } else if (MathHelper2.isHovered(var1, var2, this.lastX, this.lastY, this.lastWidth, 18.8F * var4)) {
            this.expanded = !this.expanded;
            if (this.expanded) {
                this.priv_kqt();
            }

            UiSoundPlayer.expand(this.expanded);
            return true;
        } else if (!this.expanded) {
            return false;
        } else {
            float f = 3.0F * var4;
            if (MathHelper2.isHovered(
                var1, var2, this.priv_rqt(var4) - f, this.priv_zqt(var4) - f, this.priv_sqt(var4) + 2.0F * f, this.priv_xqt(var4) + 2.0F * f
            )) {
                this.flag = true;
                this.priv_vqt(var1, var2, var4);
                return true;
            } else if (MathHelper2.isHovered(
                var1, var2, this.priv_rqt(var4) - f, this.priv_eqt(var4) - f, this.priv_sqt(var4) + 2.0F * f, 5.0F * var4 + 2.0F * f
            )) {
                this.flag2 = true;
                this.priv_oqt(var1, var4);
                return true;
            } else if (MathHelper2.isHovered(
                var1, var2, this.priv_rqt(var4) - f, this.priv_iqt(var4) - f, this.priv_sqt(var4) + 2.0F * f, 5.0F * var4 + 2.0F * f
            )) {
                this.flag3 = true;
                this.priv_gqt(var1, var4);
                return true;
            } else {
                return MathHelper2.isHovered(var1, var2, this.lastX, this.lastY, this.lastWidth, this.lastHeight);
            }
        }
    }

    @Override
    public boolean mouseDragged(float var1, float var2, float var3) {
        if (this.flag) {
            this.priv_vqt(var1, var2, var3);
            return true;
        } else if (this.flag2) {
            this.priv_oqt(var1, var3);
            return true;
        } else if (this.flag3) {
            this.priv_gqt(var1, var3);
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

    private float priv_sqt(float var1) {
        return this.lastWidth - 2.0F * this.priv_qqt(var1);
    }

    private float priv_qqt(float var1) {
        return 4.0F * var1;
    }

    private float priv_xqt(float var1) {
        return 52.0F * var1;
    }

    private float priv_eqt(float var1) {
        return this.priv_zqt(var1) + this.priv_xqt(var1) + 6.0F * var1;
    }

    private float priv_iqt(float var1) {
        return this.priv_eqt(var1) + 11.0F * var1;
    }

    private float priv_rqt(float var1) {
        return this.lastX + this.priv_qqt(var1);
    }

    private static void priv_uqt(float var0, float var1, float var2, float var3) {
        float f = 3.6F * var2;
        Draw.circle(var0, var1, f + 0.8F * var2, ScrollBar.tint(1493172224, var3));
        Draw.circle(var0, var1, f, ScrollBar.tint(-1, var3));
    }

    private void priv_kqt() {
        int i = this.colorSetting.getValue();
        int j = i >> 24 & 0xFF;
        int k = i >> 16 & 0xFF;
        int l = i >> 8 & 0xFF;
        int i1 = i & 0xFF;
        float[] afloat = Color.RGBtoHSB(k, l, i1, null);
        this.floatValue = afloat[0];
        this.floatValue2 = afloat[1];
        this.floatValue3 = afloat[2];
        this.floatValue4 = (float)j / 255.0F;
    }

    private void priv_dqt() {
        int i = Color.HSBtoRGB(this.floatValue, this.floatValue2, this.floatValue3) & 16777215;
        int j = Math.round(this.floatValue4 * 255.0F) & 0xFF;
        this.colorSetting.set(j << 24 | i);
    }

    private float priv_zqt(float var1) {
        return this.lastY + 18.8F * var1 + this.priv_qqt(var1);
    }

    private void priv_gqt(float var1, float var2) {
        float f = Math.clamp((var1 - this.priv_rqt(var2)) / this.priv_sqt(var2), 0.0F, 1.0F);
        if (Math.abs(f - this.floatValue4) >= 0.004F) {
            UiSoundPlayer.colorTick(f);
        }

        this.floatValue4 = f;
        this.priv_dqt();
    }

    private void priv_vqt(float var1, float var2, float var3) {
        float f = Math.clamp((var1 - this.priv_rqt(var3)) / this.priv_sqt(var3), 0.0F, 1.0F);
        float f1 = Math.clamp(1.0F - (var2 - this.priv_zqt(var3)) / this.priv_xqt(var3), 0.0F, 1.0F);
        if (Math.abs(f - this.floatValue2) >= 0.004F || Math.abs(f1 - this.floatValue3) >= 0.004F) {
            UiSoundPlayer.colorTick((f + f1) * 0.5F);
        }

        this.floatValue2 = f;
        this.floatValue3 = f1;
        this.priv_dqt();
    }

    private void priv_oqt(float var1, float var2) {
        float f = Math.clamp((var1 - this.priv_rqt(var2)) / this.priv_sqt(var2), 0.0F, 1.0F);
        if (Math.abs(f - this.floatValue) >= 0.004F) {
            UiSoundPlayer.colorTick(f);
        }

        this.floatValue = f;
        this.priv_dqt();
    }

    @Override
    public boolean isExpanded() {
        return this.expanded;
    }
}
