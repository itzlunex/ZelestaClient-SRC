package zelesta.topka.other.utils.other;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface TimerSpeed {
    float getSpeed();

    void setSpeed(float speed);

    default void resetSpeed() {
        this.setSpeed(1.0F);
    }
}
