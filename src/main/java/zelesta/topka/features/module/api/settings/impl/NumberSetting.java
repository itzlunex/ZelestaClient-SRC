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
    private Float red4;
    private float floatValue2 = Float.NaN;
    public Animation animation10 = new DecelerateAnimation(300, 1.0);
    public Animation animation11 = new DecelerateAnimation(300, 1.0);
    public Animation animation12 = new DecelerateAnimation(300, 1.0);

    public NumberSetting(Module module, String name, float cachedValue, float min, float max, float increment) {
        super(module, name, cachedValue);
        this.min = min;
        this.max = max;
        this.increment = increment;
        this.red4 = cachedValue;
    }

    public Float getValue() {
        if (this.red4 == null) {
            this.red4 = (Float)super.getValue();
        }

        return this.red4;
    }

    public NumberSetting set(Float increment) {
        if (!Float.isNaN(this.floatValue2)) {
            if (Float.isNaN(increment)) {
                return this;
            }

            increment = Math.clamp(increment, this.min, this.manualMax());
        }

        NumberSetting numberSetting = (NumberSetting)super.set(increment);
        this.red4 = (Float)super.getValue();
        return numberSetting;
    }

    public NumberSetting withManualMax(float var1) {
        if (Float.isFinite(var1) && !(var1 < this.max)) {
            this.floatValue2 = var1;
            return this;
        } else {
            throw new IllegalArgumentException("Invalid manual slider maximum");
        }
    }

    public NumberSetting onSetVisible(Runnable onSetVisible) {
        return (NumberSetting)super.onSetVisible(onSetVisible);
    }

    public NumberSetting setVisible(Supplier<Boolean> visible) {
        return (NumberSetting)super.setVisible(visible);
    }

    public NumberSetting onAction(Runnable onAction) {
        return (NumberSetting)super.onAction(() -> {
            onAction.run();
            this.red4 = (Float)super.getValue();
        });
    }

    public void setBounded(float bounded) {
        if (!Float.isNaN(bounded)) {
            this.set(Math.clamp(bounded, this.min, this.manualMax()));
        }
    }

    public float manualMax() {
        return Float.isNaN(this.floatValue2) ? this.max : this.floatValue2;
    }
}
