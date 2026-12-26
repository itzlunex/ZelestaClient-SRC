package zelesta.topka.features.module.impl.combat.aura.neuro;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class NeuroMotor {
    public static final float PEAK_MARGIN = 1.1F;
    private static final float FLOAT_VALUE = 1.2F;
    private static final float FLOAT_VALUE_2 = 1.25F;
    private static final float FLOAT_VALUE_3 = 0.85F;
    private static final float FLOAT_VALUE_4 = 1.3F;
    private static final float FLOAT_VALUE_5 = 0.5F;

    private NeuroMotor() {
    }

    public static float limit(float capped2, float capped3, float var2, float var3, float lastYawStep, float lastYawAccel) {
        float peakAbs = Math.max(0.5F, var2);
        float accelAbs = Math.max(0.5F, var3);
        float capped = Math.clamp(capped2, lastYawStep - accelAbs, lastYawStep + accelAbs);
        capped = Math.clamp(capped, -peakAbs, peakAbs);
        if (capped3 * capped > 0.0F && Math.abs(capped) > Math.abs(capped3) * 1.1F) {
            capped = capped3;
        }

        return capped;
    }

    public static float quantize(float var0, float var1) {
        return var1 > 1.0E-5F ? (float)Math.round(var0 / var1) * var1 : var0;
    }

    public static float gridStep(float sensitivity) {
        float f = Math.clamp(sensitivity, 0.0F, 1.0F) * 0.6F + 0.2F;
        return f * f * f * 8.0F * 0.15F;
    }

    public static float motorAccel(float var0, float var1, float var2) {
        float step = Math.max(0.0F, var2);
        return Math.clamp(var1, var0 - step, var0 + step);
    }

    public static float motorDecel(float var0, float var1, float var2) {
        float v = var0 * Math.clamp(1.0F - var1, 0.0F, 1.0F);
        return Math.abs(v) < var2 ? 0.0F : v;
    }

    public static float motorFriction(float var0, float var1, float var2) {
        float v = var0 * Math.clamp(var1, 0.0F, 1.0F);
        return Math.abs(v) < var2 ? 0.0F : v;
    }

    public static float motorDeadzone(float var0, float var1, float var2) {
        return Math.abs(var0) < var1 ? 0.0F : Math.clamp(var0, -var2, var2);
    }

    public static float towardTarget(float var0, float var1, float var2) {
        return var0 + (var1 - var0) * Math.clamp(var2, 0.0F, 1.0F);
    }
}
