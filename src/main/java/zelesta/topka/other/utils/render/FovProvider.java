package zelesta.topka.other.utils.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import zelesta.topka.features.module.impl.render.cars.CarController;

@Environment(EnvType.CLIENT)
public final class FovProvider {
    private static final float FLOAT_VALUE = 84.0F;
    private static float floatValue;
    private static long longValue;

    private FovProvider() {
    }

    public static void frame() {
        long i = System.nanoTime();
        float f = longValue == 0L ? 0.0F : Math.min(0.1F, (float)(i - longValue) / 1.0E9F);
        longValue = i;
        CarController.frame(f);
        float f1 = CarController.mounted() && !MinecraftClient.getInstance().options.getPerspective().isFirstPerson() ? 1.0F : 0.0F;
        floatValue = floatValue + (f1 - floatValue) * Math.min(1.0F, f * 8.0F);
    }

    public static float fov(float var0) {
        float f = Math.clamp(floatValue, 0.0F, 1.0F);
        if (f > 0.001F && var0 > 84.0F) {
            double d0 = Math.tan(Math.toRadians((double)var0) / 2.0);
            double d1 = Math.tan(Math.toRadians(84.0) / 2.0);
            return (float)Math.toDegrees(2.0 * Math.atan(d0 + (d1 - d0) * (double)f));
        } else {
            return var0;
        }
    }
}
