package zelesta.topka.other.utils.other;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public class TimerSpeedImpl {
    public static float getSpeed() {
        return MinecraftClient.getInstance().getRenderTickCounter() instanceof TimerSpeed timerspeed ? timerspeed.getSpeed() : 1.0F;
    }

    public static void setSpeed(float var0) {
        if (MinecraftClient.getInstance().getRenderTickCounter() instanceof TimerSpeed timerspeed) {
            timerspeed.setSpeed(var0);
        }
    }

    public static void resetSpeed() {
        setSpeed(1.0F);
    }
}
