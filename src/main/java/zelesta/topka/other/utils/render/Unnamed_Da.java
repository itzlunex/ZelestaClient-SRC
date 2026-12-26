package zelesta.topka.other.utils.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class Unnamed_Da {
    public static final float GRIP_W = 16.0F;
    public static final float GRIP_H = 10.0F;
    private static final float FLOAT_VALUE = 3.0F;

    private Unnamed_Da() {
    }

    public static boolean movesRow(double var0, double var2, float var4, float var5) {
        float f = Math.abs((float)var0 - var4);
        float f1 = Math.abs((float)var2 - var5);
        return f1 > f && f1 > 3.0F;
    }

    public static float gripY(float[] var0) {
        return var0[1] >= 10.0F ? var0[1] - 10.0F : var0[1] + var0[3];
    }

    public static boolean inside(double var0, double var2, float[] var4) {
        return var4 != null
            && var4.length == 4
            && var0 >= (double)var4[0]
            && var0 <= (double)(var4[0] + var4[2])
            && var2 >= (double)var4[1]
            && var2 <= (double)(var4[1] + var4[3]);
    }

    public static boolean onGrip(double var0, double var2, float[] var4) {
        if (var4 != null && var4.length == 4 && !(var4[2] <= 0.0F)) {
            float f = gripY(var4);
            return var0 >= (double)var4[0] && var0 <= (double)(var4[0] + 16.0F) && var2 >= (double)f && var2 <= (double)(f + 10.0F);
        } else {
            return false;
        }
    }
}
