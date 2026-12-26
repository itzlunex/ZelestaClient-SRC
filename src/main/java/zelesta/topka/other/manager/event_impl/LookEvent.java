package zelesta.topka.other.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.other.manager.CancellableEvent;

@Environment(EnvType.CLIENT)
public class LookEvent extends CancellableEvent {
    public double yaw;
    public double pitch;

    public LookEvent(double var1, double var3) {
        this.yaw = var1;
        this.pitch = var3;
    }

    public double getYaw() {
        return this.yaw;
    }

    public void setYaw(double var1) {
        this.yaw = var1;
    }

    public double getPitch() {
        return this.pitch;
    }

    public void setPitch(double var1) {
        this.pitch = var1;
    }
}
