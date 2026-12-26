package zelesta.topka.other.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.other.manager.CancellableEvent;

@Environment(EnvType.CLIENT)
public class MotionEvent extends CancellableEvent {
    private double doubleValue;
    private double doubleValue2;
    private double doubleValue3;
    private double yaw;
    private double pitch;
    private boolean ground;

    public double x() {
        return this.doubleValue;
    }

    public double y() {
        return this.doubleValue2;
    }

    public double z() {
        return this.doubleValue3;
    }

    public double yaw() {
        return this.yaw;
    }

    public double pitch() {
        return this.pitch;
    }

    public boolean ground() {
        return this.ground;
    }

    public MotionEvent x(double var1) {
        this.doubleValue = var1;
        return this;
    }

    public MotionEvent y(double var1) {
        this.doubleValue2 = var1;
        return this;
    }

    public MotionEvent z(double var1) {
        this.doubleValue3 = var1;
        return this;
    }

    public MotionEvent yaw(double var1) {
        this.yaw = var1;
        return this;
    }

    public MotionEvent pitch(double var1) {
        this.pitch = var1;
        return this;
    }

    public MotionEvent ground(boolean var1) {
        this.ground = var1;
        return this;
    }

    public MotionEvent(double var1, double var3, double var5, double var7, double var9, boolean var11) {
        this.doubleValue = var1;
        this.doubleValue2 = var3;
        this.doubleValue3 = var5;
        this.yaw = var7;
        this.pitch = var9;
        this.ground = var11;
    }
}
