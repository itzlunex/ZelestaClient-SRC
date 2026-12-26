package zelesta.topka.other.utils.math;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public final class AngleTracker {
    private final boolean flag;
    private float floatValue;
    private float get;

    public AngleTracker(boolean var1) {
        this.flag = var1;
    }

    public void begin() {
        this.floatValue = this.get;
    }

    public float get(float var1) {
        return this.flag
            ? this.floatValue + MathHelper.wrapDegrees(this.get - this.floatValue) * var1
            : MathHelper.lerp(var1, this.floatValue, this.get);
    }

    public float get() {
        return this.get;
    }

    public void set(float var1) {
        this.get = var1;
    }

    public void approach(float var1, float var2) {
        this.get = this.get + (var1 - this.get) * var2;
    }

    public void snap(float var1) {
        this.floatValue = var1;
        this.get = var1;
    }

    public void approachAngle(float var1, float var2) {
        this.get = this.get + MathHelper.wrapDegrees(var1 - this.get) * var2;
    }
}
