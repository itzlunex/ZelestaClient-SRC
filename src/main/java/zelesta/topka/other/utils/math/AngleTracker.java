package zelesta.topka.other.utils.math;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public final class AngleTracker {
    private final boolean flag;
    private float yaw;
    private float get;

    public AngleTracker(boolean var1) {
        this.flag = var1;
    }

    public void begin() {
        this.yaw = this.get;
    }

    public float get(float tickDelta) {
        return this.flag
            ? this.yaw + MathHelper.wrapDegrees(this.get - this.yaw) * tickDelta
            : MathHelper.lerp(tickDelta, this.yaw, this.get);
    }

    public float get() {
        return this.get;
    }

    public void set(float var1) {
        this.get = var1;
    }

    public void approach(float target, float factor) {
        this.get = this.get + (target - this.get) * factor;
    }

    public void snap(float yaw) {
        this.yaw = yaw;
        this.get = yaw;
    }

    public void approachAngle(float var1, float var2) {
        this.get = this.get + MathHelper.wrapDegrees(var1 - this.get) * var2;
    }
}
