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
    private float[] floatValues;

    public RangeSetting(Module var1, String var2, float var3, float var4, float var5, float var6, float var7) {
        super(var1, var2, new float[]{var3, var4});
        this.min = var5;
        this.max = var6;
        this.increment = var7;
        this.set(var3, var4);
    }

    public float[] getValue() {
        if (this.floatValues == null) {
            this.floatValues = (float[])super.getValue();
        }

        return this.floatValues;
    }

    public RangeSetting set(float var1, float var2) {
        return this.set(new float[]{var1, var2});
    }

    public RangeSetting set(float[] var1) {
        RangeSetting rangesetting = (RangeSetting)super.set(this.priv_uch(var1));
        this.floatValues = (float[])super.getValue();
        return rangesetting;
    }

    public RangeSetting withMarkers(float... var1) {
        for (float f : var1) {
            this.markers.add(f);
        }

        return this;
    }

    public RangeSetting onSetVisible(Runnable var1) {
        return (RangeSetting)super.onSetVisible(var1);
    }

    public List<Float> getMarkers() {
        return this.markers;
    }

    public RangeSetting setVisible(Supplier<Boolean> var1) {
        return (RangeSetting)super.setVisible(var1);
    }

    private float[] priv_uch(float[] var1) {
        float f = Float.isNaN(var1[0]) ? this.min : Math.clamp(var1[0], this.min, this.max);
        float f1 = Float.isNaN(var1[1]) ? this.max : Math.clamp(var1[1], this.min, this.max);
        return new float[]{Math.min(f, f1), Math.max(f, f1)};
    }

    public float getSelectedMax() {
        return this.getValue()[1];
    }

    public float getSelectedMin() {
        return this.getValue()[0];
    }

    public RangeSetting onAction(Runnable var1) {
        return (RangeSetting)super.onAction(() -> {
            var1.run();
            this.floatValues = (float[])super.getValue();
        });
    }
}
