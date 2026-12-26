package zelesta.topka.other.utils.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class Unnamed_Ddy {
    private static final float FLOAT_VALUE = 22.0F;
    private static final long LONG_VALUE = 250000000L;
    private final float[] floatValues;
    private final long[] longValues;

    public Unnamed_Ddy(int var1) {
        this.floatValues = new float[var1];
        this.longValues = new long[var1];
    }

    public float get(int var1, float var2, boolean isEditing) {
        long now = System.nanoTime();
        long j = this.longValues[var1];
        this.longValues[var1] = now;
        if (!isEditing && j != 0L && now - j <= 250000000L) {
            float f = (float)(now - j) / 1.0E9F;
            float f1 = this.floatValues[var1];
            float f2 = f1 + (var2 - f1) * (1.0F - (float)Math.exp((double)(-22.0F * f)));
            if (Math.abs(var2 - f2) < 1.0E-4F) {
                f2 = var2;
            }

            this.floatValues[var1] = f2;
            return f2;
        } else {
            this.floatValues[var1] = var2;
            return var2;
        }
    }
}
