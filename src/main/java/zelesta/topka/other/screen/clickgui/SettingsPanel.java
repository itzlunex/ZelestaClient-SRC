package zelesta.topka.other.screen.clickgui;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.function.DoubleConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.anim.Spring;
import zelesta.topka.other.utils.math.MathHelper2;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class SettingsPanel {
    private final Spring spring = new Spring(0.0, 0.24, 0.72);
    private final Spring spring2 = new Spring(0.0, 0.2, 1.0);
    private String text = "";
    private String text2 = "";
    private float floatValue = Float.NaN;
    private float floatValue2 = Float.NaN;
    private String text3;
    private boolean focused;
    private boolean flag;
    private boolean flag2;
    private float floatValue3;
    private float floatValue4;
    private float floatValue5;
    private float floatValue6;

    public void cancel() {
        this.focused = false;
        this.flag2 = false;
    }

    public void finish(DoubleConsumer var1) {
        if (this.focused) {
            if (!this.flag) {
                Double d0 = this.priv_qqw();
                if (d0 != null) {
                    var1.accept(d0);
                }
            }

            this.cancel();
        }
    }

    public float render(float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, boolean var9) {
        if (var2 != this.floatValue2) {
            int i = var2 > 0.0F ? Math.max(0, new BigDecimal(Float.toString(var2)).stripTrailingZeros().scale()) : 3;
            this.text3 = "%." + i + "f";
            this.floatValue2 = var2;
            this.floatValue = Float.NaN;
        }

        if (var1 != this.floatValue) {
            this.text = String.format(Locale.ROOT, this.text3, var1);
            this.floatValue = var1;
        }

        String s = this.focused ? this.text2 : this.text;
        float f = 8.4F * var8;
        float f1 = FontRegistry.sf_medium.getWidth(s, f);
        float f2 = 3.0F * var8;
        float f3 = 3.0F * var8;
        this.floatValue6 = 11.0F * var8;
        this.floatValue4 = var4 + 0.5F * var8;
        this.floatValue5 = Math.max(f1, 5.0F * var8) + f2 + f3;
        this.floatValue3 = var3 + f3 - this.floatValue5;
        boolean flagx = this.priv_dqw(var5, var6);
        float f4 = Math.clamp(this.spring.setOwner(this.focused ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
        float f5 = Math.clamp(this.spring2.setOwner(flagx && !this.focused ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
        float f6 = var3 - f1;
        if (f4 > 0.01F) {
            float f7 = var3 - Math.max(f1, 5.0F * var8) - f2 * f4;
            float f8 = var3 + f3 * f4;
            int j = this.flag2 ? -38045 : 352321535;
            ScrollBar.card(f7, this.floatValue4, f8 - f7, this.floatValue6, -1946157056, j, var8, var7 * f4);
            if (this.focused && this.flag && f1 > 0.0F) {
                Draw.rect(
                    f6 - 0.8F * var8,
                    this.floatValue4 + 2.0F * var8,
                    f1 + 1.6F * var8,
                    this.floatValue6 - 4.0F * var8,
                    ScrollBar.tint(1090519039, var7 * f4),
                    1.5F * var8
                );
            } else if (this.focused && System.currentTimeMillis() % 1000L < 500L) {
                Draw.rect(var3 + 0.5F * var8, this.floatValue4 + 2.2F * var8, 0.6F * var8, this.floatValue6 - 4.4F * var8, ScrollBar.tint(-1, var7 * f4));
            }
        }

        int k = ScrollBar.tint(ScrollBar.mix(ScrollBar.mix(-1107296257, -1, f5), -1, f4), var7);
        FontRegistry.sf_medium.draw(s, f6, ScrollBar.capY(FontRegistry.sf_medium, this.floatValue4 + this.floatValue6 / 2.0F, f), f, k);
        if (f5 > 0.01F) {
            Draw.rect(f6, this.floatValue4 + this.floatValue6 - 1.2F * var8, f1 * f5, 0.5F * var8, ScrollBar.tint(-1929379841, var7 * f5));
        }

        return var3 - Math.max(f1, 5.0F * var8) - f2 * f4;
    }

    public static float snap(double var0, float var2, float var3, float var4, float var5) {
        double d0 = Math.clamp(var0, (double)var2, (double)var3);
        if (var5 > 0.0F && d0 > (double)var2 && d0 < (double)var3) {
            d0 = (double)var4 + (double)Math.round((d0 - (double)var4) / (double)var5) * (double)var5;
        }

        return (float)Math.clamp(d0, (double)var2, (double)var3);
    }

    public boolean click(float var1, float var2) {
        if (!this.priv_dqw(var1, var2)) {
            return false;
        } else if (this.focused) {
            return true;
        } else {
            this.text2 = this.text;
            this.focused = true;
            this.flag = true;
            this.flag2 = false;
            UiSoundPlayer.editStart();
            return true;
        }
    }

    public boolean focused() {
        return this.focused;
    }

    public boolean charTyped(char var1) {
        if (!this.focused) {
            return false;
        } else {
            if (var1 >= '0' && var1 <= '9' || var1 == '.' || var1 == ',' || var1 == '-') {
                if (this.flag) {
                    this.text2 = "";
                }

                this.flag = false;
                if (this.text2.length() < 12) {
                    this.text2 = this.text2 + (var1 == ',' ? '.' : var1);
                }

                this.flag2 = false;
            }

            return true;
        }
    }

    public boolean keyPressed(int var1, DoubleConsumer var2) {
        if (!this.focused) {
            return false;
        } else {
            if (var1 == 256) {
                this.cancel();
            } else if (var1 != 257 && var1 != 335) {
                if (var1 == 259 || var1 == 261) {
                    if (this.flag || var1 == 261) {
                        this.text2 = "";
                    } else if (!this.text2.isEmpty()) {
                        this.text2 = this.text2.substring(0, this.text2.length() - 1);
                    }

                    this.flag = false;
                    this.flag2 = false;
                }
            } else {
                if (!this.flag && this.priv_qqw() == null) {
                    this.flag2 = true;
                    return true;
                }

                this.finish(var2);
            }

            return true;
        }
    }

    private boolean priv_dqw(float var1, float var2) {
        return this.floatValue5 > 0.0F && MathHelper2.isHovered(var1, var2, this.floatValue3, this.floatValue4, this.floatValue5, this.floatValue6);
    }

    private Double priv_qqw() {
        try {
            double d0 = Double.parseDouble(this.text2);
            return Double.isFinite(d0) ? d0 : null;
        } catch (NumberFormatException var3) {
            return null;
        }
    }
}
