package zelesta.topka.other.utils.math;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Interpolator {
    public static <T extends Number> T lerp(T var0, T var1, double progress) {
        double d0 = var0.doubleValue();
        double d1 = var1.doubleValue();
        double d2 = d0 + progress * (d1 - d0);
        if (var0 instanceof Integer) {
            return (T)Integer.valueOf((int)Math.round(d2));
        } else if (var0 instanceof Double) {
            return (T)Double.valueOf(d2);
        } else if (var0 instanceof Float) {
            return (T)Float.valueOf((float)d2);
        } else if (var0 instanceof Long) {
            return (T)Long.valueOf(Math.round(d2));
        } else if (var0 instanceof Short) {
            return (T)Short.valueOf((short)((int)Math.round(d2)));
        } else if (var0 instanceof Byte) {
            return (T)Byte.valueOf((byte)((int)Math.round(d2)));
        } else {
            String simpleName = var0.getClass().getSimpleName();
            throw new IllegalArgumentException("Unsupported type: " + simpleName);
        }
    }
}
