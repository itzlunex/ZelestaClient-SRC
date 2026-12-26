package zelesta.topka.other.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import zelesta.topka.other.manager.CancellableEvent;

@Environment(EnvType.CLIENT)
public class UseItemEvent extends CancellableEvent {
    public byte type;
    public Hand hand2;
    public float speedMultiplier = 1.0F;

    public UseItemEvent(byte type) {
        this.type = type;
    }

    public UseItemEvent(byte type, Hand hand) {
        this.type = type;
        this.hand2 = hand;
    }

    public byte getType() {
        return this.type;
    }

    public Hand getHand() {
        return this.hand2;
    }

    public float getSpeedMultiplier() {
        return this.speedMultiplier;
    }

    public void setType(byte type) {
        this.type = type;
    }

    public void setHand(Hand hand) {
        this.hand2 = hand;
    }

    public void setSpeedMultiplier(float speedMultiplier) {
        this.speedMultiplier = speedMultiplier;
    }
}
