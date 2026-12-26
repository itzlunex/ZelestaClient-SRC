package zelesta.topka.other.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import zelesta.topka.other.manager.CancellableEvent;

@Environment(EnvType.CLIENT)
public class UseItemEvent extends CancellableEvent {
    public byte type;
    public Hand hand;
    public float speedMultiplier = 1.0F;

    public UseItemEvent(byte var1) {
        this.type = var1;
    }

    public UseItemEvent(byte var1, Hand var2) {
        this.type = var1;
        this.hand = var2;
    }

    public byte getType() {
        return this.type;
    }

    public Hand getHand() {
        return this.hand;
    }

    public float getSpeedMultiplier() {
        return this.speedMultiplier;
    }

    public void setType(byte var1) {
        this.type = var1;
    }

    public void setHand(Hand var1) {
        this.hand = var1;
    }

    public void setSpeedMultiplier(float var1) {
        this.speedMultiplier = var1;
    }
}
