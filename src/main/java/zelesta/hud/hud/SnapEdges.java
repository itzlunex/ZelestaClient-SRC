package zelesta.hud.hud;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class SnapEdges {
    public static final int NONE = 0;
    public static final int LEFT = 1;
    public static final int RIGHT = 2;
    public static final int UP = 3;
    public static final int DOWN = 4;
    private static final float FLOAT_VALUE = 1.0F;
    private static final float FLOAT_VALUE_2 = 14.0F;

    private static float[] priv_fj(float var0, float var1, List<float[]> var2, int var3, float var4, float var5) {
        float[] afloat = new float[3 + var2.size() * 2];
        afloat[0] = Math.clamp(var0, 0.0F, var5);
        afloat[1] = 0.0F;
        afloat[2] = var5;
        int i = 3;

        for (float[] afloat1 : var2) {
            afloat[i++] = Math.clamp(afloat1[var3] - var4 - var1, 0.0F, var5);
            afloat[i++] = Math.clamp(afloat1[var3] + afloat1[var3 + 2] + var4, 0.0F, var5);
        }

        return afloat;
    }

    private SnapEdges() {
    }

    public static boolean free(float var0, float var1, float var2, float var3, List<float[]> var4) {
        for (float[] afloat : var4) {
            if (overlaps(var0, var1, var2, var3, afloat)) {
                return false;
            }
        }

        return true;
    }

    public static int side(float var0, float var1) {
        if (Math.abs(var0) < 0.5F && Math.abs(var1) < 0.5F) {
            return 0;
        } else if (Math.abs(var0) > Math.abs(var1)) {
            return var0 < 0.0F ? 1 : 2;
        } else {
            return var1 < 0.0F ? 3 : 4;
        }
    }

    public static boolean overlaps(float var0, float var1, float var2, float var3, float[] var4) {
        return var0 + var2 > var4[0] + 1.0F && var4[0] + var4[2] > var0 + 1.0F && var1 + var3 > var4[1] + 1.0F && var4[1] + var4[3] > var1 + 1.0F;
    }

    public static int entrySide(float var0, float var1, float var2, float var3, float[] var4, float var5) {
        if (!overlaps(var0, var1, var2, var3, var4)) {
            return 0;
        } else {
            float f = var0 + var2 - var4[0];
            float f1 = var4[0] + var4[2] - var0;
            float f2 = var1 + var3 - var4[1];
            float f3 = var4[1] + var4[3] - var1;
            float f4 = Math.min(Math.min(f, f1), Math.min(f2, f3));
            if (f4 > var5) {
                return 0;
            } else if (f4 == f) {
                return 1;
            } else if (f4 == f1) {
                return 2;
            } else {
                return f4 == f2 ? 3 : 4;
            }
        }
    }

    public static float[] nearestFree(
        float var0, float var1, float var2, float var3, List<float[]> var4, float var5, float var6, float var7, SnapEdges.Data_w var8, int var9
    ) {
        if (free(var0, var1, var2, var3, var4)) {
            return new float[]{var0, var1};
        } else {
            float[] afloat = priv_fj(var0, var2, var4, 0, var5, Math.max(0.0F, var6 - var2));
            float[] afloat1 = priv_fj(var1, var3, var4, 1, var5, Math.max(0.0F, var7 - var3));
            float[] afloat2 = new float[]{var0, var1};
            float f = Float.MAX_VALUE;

            for (float f1 : afloat) {
                for (float f2 : afloat1) {
                    float f3 = var8.cost(f1 - var0, f2 - var1);
                    if (var9 != 0 && side(f1 - var0, f2 - var1) == var9) {
                        f3 -= 14.0F;
                    }

                    if (f3 < f && free(f1, f2, var2, var3, var4)) {
                        f = f3;
                        afloat2[0] = f1;
                        afloat2[1] = f2;
                    }
                }
            }

            return afloat2;
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Data_w(float left, float right, float up, float down) {
        public static final SnapEdges.Data_w EVEN = new SnapEdges.Data_w(1.0F, 1.0F, 1.0F, 1.0F);
        public static final SnapEdges.Data_w DOWNWARD = new SnapEdges.Data_w(3.0F, 3.0F, 3.0F, 1.0F);
        public static final SnapEdges.Data_w UPWARD = new SnapEdges.Data_w(3.0F, 3.0F, 1.0F, 3.0F);

        public float cost(float var1, float var2) {
            return (var1 < 0.0F ? -var1 * this.left : var1 * this.right) + (var2 < 0.0F ? -var2 * this.up : var2 * this.down);
        }
    }
}
