package zelesta.topka.other.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;
import zelesta.topka.other.manager.Event;

@Environment(EnvType.CLIENT)
public class MoveEvent extends Event {
    private final MovementType movementType;
    private Vec3d movement;

    public MovementType getMovementType() {
        return this.movementType;
    }

    public Vec3d getMovement() {
        return this.movement;
    }

    public void setMovement(Vec3d var1) {
        this.movement = var1;
    }

    @Override
    public boolean equals(Object var1) {
        if (var1 == this) {
            return true;
        } else if (var1 instanceof MoveEvent moveevent) {
            if (!moveevent.canEqual(this)) {
                return false;
            } else {
                MovementType movementtype = this.getMovementType();
                MovementType movementtype1 = moveevent.getMovementType();
                if (movementtype == null ? movementtype1 == null : movementtype.equals(movementtype1)) {
                    Vec3d vec3d = this.getMovement();
                    Vec3d vec3d1 = moveevent.getMovement();
                    return vec3d == null ? vec3d1 == null : vec3d.equals(vec3d1);
                } else {
                    return false;
                }
            }
        } else {
            return false;
        }
    }

    public boolean canEqual(Object var1) {
        return var1 instanceof MoveEvent;
    }

    @Override
    public int hashCode() {
        byte b0 = 59;
        int i = 1;
        MovementType movementtype = this.getMovementType();
        i = i * 59 + (movementtype == null ? 43 : movementtype.hashCode());
        Vec3d vec3d = this.getMovement();
        return i * 59 + (vec3d == null ? 43 : vec3d.hashCode());
    }

    @Override
    public String toString() {
        String s1 = String.valueOf(this.getMovement());
        String s = String.valueOf(this.getMovementType());
        return "MoveEvent(movementType=" + s + ", movement=" + s1 + ")";
    }

    public MoveEvent(MovementType var1, Vec3d var2) {
        this.movementType = var1;
        this.movement = var2;
    }
}
