package zelesta.topka.features.module.impl.render.cars;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.impl.render.RealisticCars;

@Environment(EnvType.CLIENT)
public final class CarHeadlights {
    private static float headlights;

    public static float headlights() {
        return headlights;
    }

    private CarHeadlights() {
    }

    public static void apply(CarPipelines.Inner_rr var0, RealisticCars var1, NamesHelper.Spec var2, float var3, float var4, float var5, float var6) {
        boolean flag = var1.lights() && CarController.mounted();
        boolean flag1 = var2.kind() == NamesHelper.CarKind.BICYCLE;
        float f = flag ? CarController.startup(var6) : 0.0F;
        float f1 = 1.0F - Math.clamp(Math.max(var3 * var4, var5 * 0.8F) * 1.6F - 0.25F, 0.0F, 1.0F);
        headlights = headlights + ((float)(flag && f1 > 0.35F ? 1 : 0) - headlights) * 0.08F;
        var0.drl = flag1 ? 0.0F : f;
        var0.head = flag1 ? 0.0F : headlights * f;
        var0.tail = flag1 ? 0.0F : f * Math.max(0.55F, headlights);
        var0.brake = flag1 ? 0.0F : (flag ? CarController.brake(var6) * f : 0.0F);
        float f2 = CarController.steering(var6);
        boolean flag2 = (CarController.indicatorClock() + var6 * 0.05F) % 0.8F < 0.42F;
        var0.indicatorL = flag && f2 > 0.22F && flag2 ? 1.0F : 0.0F;
        var0.indicatorR = flag && f2 < -0.22F && flag2 ? 1.0F : 0.0F;
        var0.reverse = flag && CarController.dashboardGear() == -1 ? 1.0F : 0.0F;
        var0.interior = flag ? f1 : 0.0F;
    }
}
