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

    private static float[] collectSnapCandidates(float homeY, float bound, List<float[]> list, int var3, float var4, float var5) {
        float[] afloat = new float[3 + list.size() * 2];
        afloat[0] = Math.clamp(homeY, 0.0F, var5);
        afloat[1] = 0.0F;
        afloat[2] = var5;
        int i = 3;

        for (float[] afloat1 : list) {
            afloat[i++] = Math.clamp(afloat1[var3] - var4 - bound, 0.0F, var5);
            afloat[i++] = Math.clamp(afloat1[var3] + afloat1[var3 + 2] + var4, 0.0F, var5);
        }

        return afloat;
    }

    private SnapEdges() {
    }

    public static boolean free(float bound, float bound2, float bound3, float bound4, List<float[]> list) {
        for (float[] bounds : list) {
            if (overlaps(bound, bound2, bound3, bound4, bounds)) {
                return false;
            }
        }

        return true;
    }

    public static int side(float owner, float owner2) {
        if (Math.abs(owner) < 0.5F && Math.abs(owner2) < 0.5F) {
            return 0;
        } else if (Math.abs(owner) > Math.abs(owner2)) {
            return owner < 0.0F ? 1 : 2;
        } else {
            return owner2 < 0.0F ? 3 : 4;
        }
    }

    public static boolean overlaps(float bound, float bound2, float bound3, float bound4, float[] bounds) {
        return bound + bound3 > bounds[0] + 1.0F && bounds[0] + bounds[2] > bound + 1.0F && bound2 + bound4 > bounds[1] + 1.0F && bounds[1] + bounds[3] > bound2 + 1.0F;
    }

    public static int entrySide(float bound, float bound2, float bound3, float bound4, float[] bounds, float var5) {
        if (!overlaps(bound, bound2, bound3, bound4, bounds)) {
            return 0;
        } else {
            float f = bound + bound3 - bounds[0];
            float f1 = bounds[0] + bounds[2] - bound;
            float f2 = bound2 + bound4 - bounds[1];
            float f3 = bounds[1] + bounds[3] - bound2;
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
        float bound, float bound2, float bound3, float bound4, List<float[]> list, float var5, float width, float height, SnapEdges.Data_w upward, int pushSide
    ) {
        if (free(bound, bound2, bound3, bound4, list)) {
            return new float[]{bound, bound2};
        } else {
            float[] afloat = collectSnapCandidates(bound, bound3, list, 0, var5, Math.max(0.0F, width - bound3));
            float[] afloat1 = collectSnapCandidates(bound2, bound4, list, 1, var5, Math.max(0.0F, height - bound4));
            float[] afloat2 = new float[]{bound, bound2};
            float maxValue = Float.MAX_VALUE;

            for (float bound5 : afloat) {
                for (float bound6 : afloat1) {
                    float maxValue2 = upward.cost(bound5 - bound, bound6 - bound2);
                    if (pushSide != 0 && side(bound5 - bound, bound6 - bound2) == pushSide) {
                        maxValue2 -= 14.0F;
                    }

                    if (maxValue2 < maxValue && free(bound5, bound6, bound3, bound4, list)) {
                        maxValue = maxValue2;
                        afloat2[0] = bound5;
                        afloat2[1] = bound6;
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

        public float cost(float deltaBound, float var2) {
            return (deltaBound < 0.0F ? -deltaBound * this.left : deltaBound * this.right) + (var2 < 0.0F ? -var2 * this.up : var2 * this.down);
        }
    }
}
