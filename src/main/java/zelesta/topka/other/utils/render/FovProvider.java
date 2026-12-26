package zelesta.topka.other.utils.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import zelesta.topka.features.module.impl.render.cars.CarController;

@Environment(EnvType.CLIENT)
public final class FovProvider {
    private static final float FLOAT_VALUE = 84.0F;
    private static float floatValue;
    private static long lastTime;

    private FovProvider() {
    }

    public static void frame() {
        long now = System.nanoTime();
        float f = lastTime == 0L ? 0.0F : Math.min(0.1F, (float)(now - lastTime) / 1.0E9F);
        lastTime = now;
        CarController.frame(f);
        float f1 = CarController.mounted() && !MinecraftClient.getInstance().options.getPerspective().isFirstPerson() ? 1.0F : 0.0F;
        floatValue = floatValue + (f1 - floatValue) * Math.min(1.0F, f * 8.0F);
    }

    public static float fov(float returnValueF) {
        float clamped = Math.clamp(floatValue, 0.0F, 1.0F);
        if (clamped > 0.001F && returnValueF > 84.0F) {
            double d0 = Math.tan(Math.toRadians((double)returnValueF) / 2.0);
            double d1 = Math.tan(Math.toRadians(84.0) / 2.0);
            return (float)Math.toDegrees(2.0 * Math.atan(d0 + (d1 - d0) * (double)clamped));
        } else {
            return returnValueF;
        }
    }
}
