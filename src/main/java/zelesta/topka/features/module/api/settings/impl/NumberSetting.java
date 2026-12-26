package zelesta.topka.features.module.api.settings.impl;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.Setting;
import zelesta.topka.other.utils.animation.Animation;
import zelesta.topka.other.utils.animation.DecelerateAnimation;

@Environment(EnvType.CLIENT)
public class NumberSetting extends Setting<Float> {
    public float min;
    public float max;
    public float increment;
    private Float floatValue;
    private float floatValue2 = Float.NaN;
    public Animation animation = new DecelerateAnimation(300, 1.0);
    public Animation animation2 = new DecelerateAnimation(300, 1.0);
    public Animation animation3 = new DecelerateAnimation(300, 1.0);

    public NumberSetting(Module var1, String var2, float var3, float var4, float var5, float var6) {
        super(var1, var2, var3);
        this.min = var4;
        this.max = var5;
        this.increment = var6;
        this.floatValue = var3;
    }

    public Float getValue() {
        if (this.floatValue == null) {
            this.floatValue = (Float)super.getValue();
        }

        return this.floatValue;
    }

    public NumberSetting set(Float var1) {
        if (!Float.isNaN(this.floatValue2)) {
            if (Float.isNaN(var1)) {
                return this;
            }

            var1 = Math.clamp(var1, this.min, this.manualMax());
        }

        NumberSetting numbersetting = (NumberSetting)super.set(var1);
        this.floatValue = (Float)super.getValue();
        return numbersetting;
    }

    public NumberSetting withManualMax(float var1) {
        if (Float.isFinite(var1) && !(var1 < this.max)) {
            this.floatValue2 = var1;
            return this;
        } else {
            throw new IllegalArgumentException("Invalid manual slider maximum");
        }
    }

    public NumberSetting onSetVisible(Runnable var1) {
        return (NumberSetting)super.onSetVisible(var1);
    }

    public NumberSetting setVisible(Supplier<Boolean> var1) {
        return (NumberSetting)super.setVisible(var1);
    }

    public NumberSetting onAction(Runnable var1) {
        return (NumberSetting)super.onAction(() -> {
            var1.run();
            this.floatValue = (Float)super.getValue();
        });
    }

    public void setBounded(float var1) {
        if (!Float.isNaN(var1)) {
            this.set(Math.clamp(var1, this.min, this.manualMax()));
        }
    }

    public float manualMax() {
        return Float.isNaN(this.floatValue2) ? this.max : this.floatValue2;
    }
}
