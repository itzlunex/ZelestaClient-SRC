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

    public HudNumberSetting(String name, double defaultValue, double min, double max, double step, String unit) {
        super(name, defaultValue);
        this.min = min;
        this.max = max;
        this.unitVector = step;
        this.text = unit;
    }

    public int intValue() {
        return (int)Math.round(this.get());
    }

    public float floatValue() {
        return this.get().floatValue();
    }

    public String format() {
        int decimalPlaces = this.decimalPlaces();
        String s = decimalPlaces == 0 ? Long.toString(Math.round(this.get())) : String.format(Locale.ROOT, "%." + decimalPlaces + "f", this.get());
        return this.text.isEmpty() ? s : s + Language.getInstance().get(this.text);
    }

    public double normalized() {
        return this.max > this.min ? (this.get() - this.min) / (this.max - this.min) : 0.0;
    }

    public void setNormalized(double normalized) {
        this.setter(Double.valueOf(this.min + (this.max - this.min) * normalized));
    }

    public double getMin() {
        return this.min;
    }

    public double getMax() {
        return this.max;
    }

    public Double sanitize(Double var1) {
        if (var1 != null && !var1.isNaN()) {
            double clamped = Math.clamp(var1, this.min, this.max);
            if (this.unitVector > 0.0) {
                clamped = this.min + (double)Math.round((clamped - this.min) / this.unitVector) * this.unitVector;
                clamped = BigDecimal.valueOf(clamped).setScale(this.decimalPlaces(), RoundingMode.HALF_UP).doubleValue();
                clamped = Math.clamp(clamped, this.min, this.max);
            }

            return clamped;
        } else {
            return this.getDefaultValue();
        }
    }

    public double getUnitVector() {
        return this.unitVector;
    }

    @Override
    public void fromJson(JsonElement jsonElement) {
        if (jsonElement.isJsonPrimitive() && jsonElement.getAsJsonPrimitive().isNumber()) {
            this.setter(Double.valueOf(jsonElement.getAsDouble()));
        }
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.get());
    }

    private int decimalPlaces() {
        return this.unitVector <= 0.0 ? 2 : Math.max(0, BigDecimal.valueOf(this.unitVector).stripTrailingZeros().scale());
    }
}
