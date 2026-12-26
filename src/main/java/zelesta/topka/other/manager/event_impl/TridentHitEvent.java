package zelesta.topka.other.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.TridentEntity;
import zelesta.topka.other.manager.Event;

@Environment(EnvType.CLIENT)
public class TridentHitEvent extends Event {
    private final TridentEntity trident;
    private final LivingEntity target;

    public TridentEntity getTrident() {
        return this.trident;
    }

    public LivingEntity getTarget() {
        return this.target;
    }

    public TridentHitEvent(TridentEntity var1, LivingEntity var2) {
        this.trident = var1;
        this.target = var2;
    }
}
