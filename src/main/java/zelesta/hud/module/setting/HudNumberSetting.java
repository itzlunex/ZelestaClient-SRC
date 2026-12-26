package zelesta.hud.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Language;

@Environment(EnvType.CLIENT)
public class HudNumberSetting extends HudSetting<Double> {
    private final double min;
    private final double max;
    private final double unitVector;
    private final String text;

    public HudNumberSetting(String var1, double var2, double var4, double var6, double var8, String var10) {
        super(var1, var2);
        this.min = var4;
        this.max = var6;
        this.unitVector = var8;
        this.text = var10;
    }

    public int intValue() {
        return (int)Math.round(this.get());
    }

    public float floatValue() {
        return this.get().floatValue();
    }

    public String format() {
        int i = this.priv_abd();
        String s = i == 0 ? Long.toString(Math.round(this.get())) : String.format(Locale.ROOT, "%." + i + "f", this.get());
        return this.text.isEmpty() ? s : s + Language.getInstance().get(this.text);
    }

    public double normalized() {
        return this.max > this.min ? (this.get() - this.min) / (this.max - this.min) : 0.0;
    }

    public void setNormalized(double var1) {
        this.setter(Double.valueOf(this.min + (this.max - this.min) * var1));
    }

    public double getMin() {
        return this.min;
    }

    public double getMax() {
        return this.max;
    }

    public Double sanitize(Double var1) {
        if (var1 != null && !var1.isNaN()) {
            double d0 = Math.clamp(var1, this.min, this.max);
            if (this.unitVector > 0.0) {
                d0 = this.min + (double)Math.round((d0 - this.min) / this.unitVector) * this.unitVector;
                d0 = BigDecimal.valueOf(d0).setScale(this.priv_abd(), RoundingMode.HALF_UP).doubleValue();
                d0 = Math.clamp(d0, this.min, this.max);
            }

            return d0;
        } else {
            return this.getDefaultValue();
        }
    }

    public double getUnitVector() {
        return this.unitVector;
    }

    @Override
    public void fromJson(JsonElement var1) {
        if (var1.isJsonPrimitive() && var1.getAsJsonPrimitive().isNumber()) {
            this.setter(Double.valueOf(var1.getAsDouble()));
        }
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.get());
    }

    private int priv_abd() {
        return this.unitVector <= 0.0 ? 2 : Math.max(0, BigDecimal.valueOf(this.unitVector).stripTrailingZeros().scale());
    }
}
