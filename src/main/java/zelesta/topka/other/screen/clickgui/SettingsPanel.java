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
    private float selectedMin = Float.NaN;
    private float increment = Float.NaN;
    private String text3;
    private boolean focused;
    private boolean flag;
    private boolean flag2;
    private float floatValue3;
    private float floatValue4;
    private float floatValue5;
    private float height;

    public void cancel() {
        this.focused = false;
        this.flag2 = false;
    }

    public void finish(DoubleConsumer doubleConsumer) {
        if (this.focused) {
            if (!this.flag) {
                Double input = this.parseInput();
                if (input != null) {
                    doubleConsumer.accept(input);
                }
            }

            this.cancel();
        }
    }

    public float render(float selectedMin, float increment, float var3, float lastY, float x, float y, float a, float scale, boolean var9) {
        if (increment != this.increment) {
            int i = increment > 0.0F ? Math.max(0, new BigDecimal(Float.toString(increment)).stripTrailingZeros().scale()) : 3;
            this.text3 = "%." + i + "f";
            this.increment = increment;
            this.selectedMin = Float.NaN;
        }

        if (selectedMin != this.selectedMin) {
            this.text = String.format(Locale.ROOT, this.text3, selectedMin);
            this.selectedMin = selectedMin;
        }

        String text = this.focused ? this.text2 : this.text;
        float size = 8.4F * scale;
        float width = FontRegistry.sf_medium.getWidth(text, size);
        float f2 = 3.0F * scale;
        float f3 = 3.0F * scale;
        this.height = 11.0F * scale;
        this.floatValue4 = lastY + 0.5F * scale;
        this.floatValue5 = Math.max(width, 5.0F * scale) + f2 + f3;
        this.floatValue3 = var3 + f3 - this.floatValue5;
        boolean isInputHovered = this.isInputHovered(x, y);
        float clamped = Math.clamp(this.spring.setOwner(this.focused ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
        float clamped2 = Math.clamp(this.spring2.setOwner(isInputHovered && !this.focused ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
        float x2 = var3 - width;
        if (clamped > 0.01F) {
            float x3 = var3 - Math.max(width, 5.0F * scale) - f2 * clamped;
            float f8 = var3 + f3 * clamped;
            int outline = this.flag2 ? -38045 : 352321535;
            ScrollBar.card(x3, this.floatValue4, f8 - x3, this.height, -1946157056, outline, scale, a * clamped);
            if (this.focused && this.flag && width > 0.0F) {
                Draw.rect(
                    x2 - 0.8F * scale,
                    this.floatValue4 + 2.0F * scale,
                    width + 1.6F * scale,
                    this.height - 4.0F * scale,
                    ScrollBar.tint(1090519039, a * clamped),
                    1.5F * scale
                );
            } else if (this.focused && System.currentTimeMillis() % 1000L < 500L) {
                Draw.rect(var3 + 0.5F * scale, this.floatValue4 + 2.2F * scale, 0.6F * scale, this.height - 4.4F * scale, ScrollBar.tint(-1, a * clamped));
            }
        }

        int color = ScrollBar.tint(ScrollBar.mix(ScrollBar.mix(-1107296257, -1, clamped2), -1, clamped), a);
        FontRegistry.sf_medium.draw(text, x2, ScrollBar.capY(FontRegistry.sf_medium, this.floatValue4 + this.height / 2.0F, size), size, color);
        if (clamped2 > 0.01F) {
            Draw.rect(x2, this.floatValue4 + this.height - 1.2F * scale, width * clamped2, 0.5F * scale, ScrollBar.tint(-1929379841, a * clamped2));
        }

        return var3 - Math.max(width, 5.0F * scale) - f2 * clamped;
    }

    public static float snap(double minimum, float min, float var3, float min2, float increment) {
        double minimum2 = Math.clamp(minimum, (double)min, (double)var3);
        if (increment > 0.0F && minimum2 > (double)min && minimum2 < (double)var3) {
            minimum2 = (double)min2 + (double)Math.round((minimum2 - (double)min2) / (double)increment) * (double)increment;
        }

        return (float)Math.clamp(minimum2, (double)min, (double)var3);
    }

    public boolean click(float x, float y) {
        if (!this.isInputHovered(x, y)) {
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

    public boolean keyPressed(int var1, DoubleConsumer doubleConsumer) {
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
                if (!this.flag && this.parseInput() == null) {
                    this.flag2 = true;
                    return true;
                }

                this.finish(doubleConsumer);
            }

            return true;
        }
    }

    private boolean isInputHovered(float x, float y) {
        return this.floatValue5 > 0.0F && MathHelper2.isHovered(x, y, this.floatValue3, this.floatValue4, this.floatValue5, this.height);
    }

    private Double parseInput() {
        try {
            double d0 = Double.parseDouble(this.text2);
            return Double.isFinite(d0) ? d0 : null;
        } catch (NumberFormatException numberFormatException) {
            return null;
        }
    }
}
