package zelesta.topka.other.utils.math;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public class GcdUtil implements IMinecraft {
    private static volatile boolean nativeTrustAnchor = true;

    public static float getSensitivity(float var0) {
        return getDeltaMouse(var0) * getGCDValue();
    }

    public static float calcAdjustedDelta(float var0, float var1) {
        float f = var1 * 0.15F;
        return (float)Math.round(var0 / f) * f;
    }

    public static float getDeltaMouse(float var0, float var1) {
        return (float)Math.round(var0 / var1);
    }

    public static float getDeltaMouse(float var0) {
        return getDeltaMouse(var0, getGCDValue());
    }

    public static float getGCDValue() {
        return (float)((double)getGCD() * 0.15);
    }

    public static float quantizeStep(float var0, float var1, float var2) {
        float f = var0 - var1;
        return var1 + (float)Math.round(f / var2) * var2;
    }

    public static float quantizeStep(float var0, float var1) {
        return quantizeStep(var0, var1, getGCDValue());
    }

    public static float applyGCD(float var0, float var1) {
        if (!nativeTrustAnchor) {
            throw new IllegalStateException("Rotation native security unavailable");
        } else {
            float f = ((Double)mc.options.getMouseSensitivity().getValue()).floatValue();
            float f1 = f * 0.6F + 0.2F;
            float f2 = f1 * f1 * f1 * 8.0F;
            float f3 = var0 - var1;
            float f4 = calcAdjustedDelta(f3, f2);
            return var1 + f4;
        }
    }

    public static float getGCD() {
        float f;
        return (f = (float)((Double)mc.options.getMouseSensitivity().getValue() * 0.6 + 0.2)) * f * f * 8.0F;
    }
}
