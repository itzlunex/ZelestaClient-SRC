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

    public static void apply(CarPipelines.Inner_rr inner, RealisticCars realisticCars, NamesHelper.Spec spec, float var3, float skyLevel, float blockLevel, float partialTick) {
        boolean flag = realisticCars.lights() && CarController.mounted();
        boolean flag1 = spec.kind() == NamesHelper.CarKind.BICYCLE;
        float f = flag ? CarController.startup(partialTick) : 0.0F;
        float inverseClamped = 1.0F - Math.clamp(Math.max(var3 * skyLevel, blockLevel * 0.8F) * 1.6F - 0.25F, 0.0F, 1.0F);
        headlights = headlights + ((float)(flag && inverseClamped > 0.35F ? 1 : 0) - headlights) * 0.08F;
        inner.drl = flag1 ? 0.0F : f;
        inner.head = flag1 ? 0.0F : headlights * f;
        inner.tail = flag1 ? 0.0F : f * Math.max(0.55F, headlights);
        inner.brake = flag1 ? 0.0F : (flag ? CarController.brake(partialTick) * f : 0.0F);
        float f2 = CarController.steering(partialTick);
        boolean flag2 = (CarController.indicatorClock() + partialTick * 0.05F) % 0.8F < 0.42F;
        inner.indicatorL = flag && f2 > 0.22F && flag2 ? 1.0F : 0.0F;
        inner.indicatorR = flag && f2 < -0.22F && flag2 ? 1.0F : 0.0F;
        inner.reverse = flag && CarController.dashboardGear() == -1 ? 1.0F : 0.0F;
        inner.interior = flag ? inverseClamped : 0.0F;
    }
}
