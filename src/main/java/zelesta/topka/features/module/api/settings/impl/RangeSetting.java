package zelesta.topka.features.module.api.settings.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.Setting;

@Environment(EnvType.CLIENT)
public class RangeSetting extends Setting<float[]> {
    public float min;
    public float max;
    public float increment;
    public int selectedDot;
    private final List<Float> markers = new ArrayList<>();
    private float[] floatValues2;

    public RangeSetting(Module parent, String name, float selectedMin, float selectedMax, float min, float max, float increment) {
        super(parent, name, new float[]{selectedMin, selectedMax});
        this.min = min;
        this.max = max;
        this.increment = increment;
        this.set(selectedMin, selectedMax);
    }

    public float[] getValue() {
        if (this.floatValues2 == null) {
            this.floatValues2 = (float[])super.getValue();
        }

        return this.floatValues2;
    }

    public RangeSetting set(float selectedMin, float selectedMax) {
        return this.set(new float[]{selectedMin, selectedMax});
    }

    public RangeSetting set(float[] var1) {
        RangeSetting rangeSetting = (RangeSetting)super.set(this.clampRange(var1));
        this.floatValues2 = (float[])super.getValue();
        return rangeSetting;
    }

    public RangeSetting withMarkers(float... var1) {
        for (float f : var1) {
            this.markers.add(f);
        }

        return this;
    }

    public RangeSetting onSetVisible(Runnable onSetVisible) {
        return (RangeSetting)super.onSetVisible(onSetVisible);
    }

    public List<Float> getMarkers() {
        return this.markers;
    }

    public RangeSetting setVisible(Supplier<Boolean> visible) {
        return (RangeSetting)super.setVisible(visible);
    }

    private float[] clampRange(float[] red) {
        float f = Float.isNaN(red[0]) ? this.min : Math.clamp(red[0], this.min, this.max);
        float f1 = Float.isNaN(red[1]) ? this.max : Math.clamp(red[1], this.min, this.max);
        return new float[]{Math.min(f, f1), Math.max(f, f1)};
    }

    public float getSelectedMax() {
        return this.getValue()[1];
    }

    public float getSelectedMin() {
        return this.getValue()[0];
    }

    public RangeSetting onAction(Runnable onAction) {
        return (RangeSetting)super.onAction(() -> {
            onAction.run();
            this.floatValues2 = (float[])super.getValue();
        });
    }
}
