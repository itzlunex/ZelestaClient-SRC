package zelesta.topka.features.cosmetic.watch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public final class WatchArmPose {
    private static final float FLOAT_VALUE = 0.45F;
    private static final float FLOAT_VALUE_2 = 1.45F;
    private static final float FLOAT_VALUE_3 = 0.49F;
    private static final float FLOAT_VALUE_4 = 1.15F;
    private static final int INT_VALUE = 8;
    private static final int INT_VALUE_2 = 32;
    private static final float FLOAT_VALUE_5 = 1.0E-6F;

    private WatchArmPose() {
    }

    public static float raise(long elapsed, long var2) {
        float f = progress(elapsed, var2);
        return !(f <= 0.0F) && !(f >= 1.0F) ? bezier(solveBezier(f), 1.45F, 1.15F) : f;
    }

    public static float retract(long elapsed, long var2) {
        float f = progress(elapsed, var2);
        return f * f * f;
    }

    private static float progress(long elapsed, long var2) {
        return MathHelper.clamp((float)elapsed / (float)var2, 0.0F, 1.0F);
    }

    private static float bezierSlope(float var0, float var1, float var2) {
        float f = 1.0F - var0;
        return 3.0F * f * f * var1 + 6.0F * f * var0 * (var2 - var1) + 3.0F * var0 * var0 * (1.0F - var2);
    }

    private static float solveBezier(float var0) {
        float f = var0;

        for (int i = 0; i < 8; i++) {
            float f1 = bezier(f, 0.45F, 0.49F) - var0;
            if (Math.abs(f1) < 1.0E-6F) {
                return f;
            }

            float f2 = bezierSlope(f, 0.45F, 0.49F);
            if (Math.abs(f2) < 1.0E-6F) {
                break;
            }

            f -= f1 / f2;
        }

        float f4 = 0.0F;
        float f5 = 1.0F;
        f = var0;

        for (int j = 0; j < 32; j++) {
            float f3 = bezier(f, 0.45F, 0.49F);
            if (Math.abs(f3 - var0) < 1.0E-6F) {
                return f;
            }

            if (f3 < var0) {
                f4 = f;
            } else {
                f5 = f;
            }

            f = (f4 + f5) * 0.5F;
        }

        return f;
    }

    private static float bezier(float var0, float var1, float var2) {
        float f = 1.0F - var0;
        return 3.0F * f * f * var0 * var1 + 3.0F * f * var0 * var0 * var2 + var0 * var0 * var0;
    }

    public static float ease(long elapsed, long var2) {
        float f = progress(elapsed, var2);
        float f1 = f - 1.0F;
        return f1 * f1 * f1 + 1.0F;
    }
}
