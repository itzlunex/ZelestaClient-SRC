package zelesta.topka.other.utils.math;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public class GcdUtil implements IMinecraft {
    private static volatile boolean nativeTrustAnchor = true;

    public static float getSensitivity(float deltaYaw) {
        return getDeltaMouse(deltaYaw) * getGCDValue();
    }

    public static float calcAdjustedDelta(float var0, float var1) {
        float f = var1 * 0.15F;
        return (float)Math.round(var0 / f) * f;
    }

    public static float getDeltaMouse(float deltaYaw, float gcdValue) {
        return (float)Math.round(deltaYaw / gcdValue);
    }

    public static float getDeltaMouse(float deltaYaw) {
        return getDeltaMouse(deltaYaw, getGCDValue());
    }

    public static float getGCDValue() {
        return (float)((double)getGCD() * 0.15);
    }

    public static float quantizeStep(float var0, float deltaYaw, float gcdValue) {
        float f = var0 - deltaYaw;
        return deltaYaw + (float)Math.round(f / gcdValue) * gcdValue;
    }

    public static float quantizeStep(float var0, float deltaYaw) {
        return quantizeStep(var0, deltaYaw, getGCDValue());
    }

    public static float applyGCD(float var0, float yaw) {
        if (!nativeTrustAnchor) {
            throw new IllegalStateException("Rotation native security unavailable");
        } else {
            float mouseSensitivity = ((Double)mc.options.getMouseSensitivity().getValue()).floatValue();
            float f1 = mouseSensitivity * 0.6F + 0.2F;
            float f2 = f1 * f1 * f1 * 8.0F;
            float f3 = var0 - yaw;
            float f4 = calcAdjustedDelta(f3, f2);
            return yaw + f4;
        }
    }

    public static float getGCD() {
        float f;
        return (f = (float)((Double)mc.options.getMouseSensitivity().getValue() * 0.6 + 0.2)) * f * f * 8.0F;
    }
}
