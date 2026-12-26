package zelesta.topka.other.utils.other;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public class TimerSpeedImpl {
    public static float getSpeed() {
        return MinecraftClient.getInstance().getRenderTickCounter() instanceof TimerSpeed timerSpeed ? timerSpeed.getSpeed() : 1.0F;
    }

    public static void setSpeed(float speed) {
        if (MinecraftClient.getInstance().getRenderTickCounter() instanceof TimerSpeed timerSpeed) {
            timerSpeed.setSpeed(speed);
        }
    }

    public static void resetSpeed() {
        setSpeed(1.0F);
    }
}
