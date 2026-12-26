package zelesta.topka.other.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.other.manager.CancellableEvent;

@Environment(EnvType.CLIENT)
public class SwingDurationEvent extends CancellableEvent {
    private float animation;

    public float getAnimation() {
        return this.animation;
    }

    public void setAnimation(float var1) {
        this.animation = var1;
    }
}
