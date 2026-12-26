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

    public void setMovement(Vec3d movement) {
        this.movement = movement;
    }

    @Override
    public boolean equals(Object object) {
        if (object == this) {
            return true;
        } else if (object instanceof MoveEvent moveEvent) {
            if (!moveEvent.canEqual(this)) {
                return false;
            } else {
                MovementType movementType = this.getMovementType();
                MovementType movementType2 = moveEvent.getMovementType();
                if (movementType == null ? movementType2 == null : movementType.equals(movementType2)) {
                    Vec3d movement = this.getMovement();
                    Vec3d movement2 = moveEvent.getMovement();
                    return movement == null ? movement2 == null : movement.equals(movement2);
                } else {
                    return false;
                }
            }
        } else {
            return false;
        }
    }

    public boolean canEqual(Object object) {
        return object instanceof MoveEvent;
    }

    @Override
    public int hashCode() {
        byte b0 = 59;
        int i = 1;
        MovementType movementType = this.getMovementType();
        i = i * 59 + (movementType == null ? 43 : movementType.hashCode());
        Vec3d movement = this.getMovement();
        return i * 59 + (movement == null ? 43 : movement.hashCode());
    }

    @Override
    public String toString() {
        String s1 = String.valueOf(this.getMovement());
        String s = String.valueOf(this.getMovementType());
        return "MoveEvent(movementType=" + s + ", movement=" + s1 + ")";
    }

    public MoveEvent(MovementType movementType, Vec3d movement) {
        this.movementType = movementType;
        this.movement = movement;
    }
}
