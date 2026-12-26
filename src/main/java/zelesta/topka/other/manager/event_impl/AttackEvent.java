package zelesta.topka.other.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import zelesta.topka.other.manager.CancellableEvent;

@Environment(EnvType.CLIENT)
public class AttackEvent extends CancellableEvent {
    private Entity target;

    public Entity getTarget() {
        return this.target;
    }

    public void setTarget(Entity var1) {
        this.target = var1;
    }

    public AttackEvent(Entity var1) {
        this.target = var1;
    }
}
