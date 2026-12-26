package zelesta.topka.other.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.other.manager.Event;

@Environment(EnvType.CLIENT)
public class RotationEvent extends Event {
    public float yaw;
    public float pitch;
    public float partialTicks;

    public RotationEvent(float var1, float var2, float var3) {
        this.yaw = var1;
        this.pitch = var2;
        this.partialTicks = var3;
    }

    public float getYaw() {
        return this.yaw;
    }

    public void setYaw(float var1) {
        this.yaw = var1;
    }

    public float getPitch() {
        return this.pitch;
    }

    public void setPitch(float var1) {
        this.pitch = var1;
    }

    public float getPartialTicks() {
        return this.partialTicks;
    }

    public void setPartialTicks(float var1) {
        this.partialTicks = var1;
    }
}
