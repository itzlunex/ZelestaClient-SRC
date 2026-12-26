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

    public MotionEvent x(double x) {
        this.doubleValue = x;
        return this;
    }

    public MotionEvent y(double y) {
        this.doubleValue2 = y;
        return this;
    }

    public MotionEvent z(double z) {
        this.doubleValue3 = z;
        return this;
    }

    public MotionEvent yaw(double yaw) {
        this.yaw = yaw;
        return this;
    }

    public MotionEvent pitch(double pitch) {
        this.pitch = pitch;
        return this;
    }

    public MotionEvent ground(boolean ground) {
        this.ground = ground;
        return this;
    }

    public MotionEvent(double x, double y, double z, double yaw, double pitch, boolean ground) {
        this.doubleValue = x;
        this.doubleValue2 = y;
        this.doubleValue3 = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.ground = ground;
    }
}
