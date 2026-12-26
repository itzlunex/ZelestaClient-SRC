package zelesta.hud.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class VertexBuilder {
    public static final int MAX_ROTATION_INDEX = 4;
    private static final float FLOAT_VALUE = 1.4F;
    private final float[] floatValues = new float[4];
    private final float[] floatValues2 = new float[4];
    private final float[] floatValues3 = new float[4];
    private final long[] longValues = new long[4];
    private int intValue;

    public void add(float var1, float var2, float var3) {
        this.floatValues[this.intValue] = var1;
        this.floatValues2[this.intValue] = var2;
        this.floatValues3[this.intValue] = var3;
        this.longValues[this.intValue] = System.nanoTime();
        this.intValue = (this.intValue + 1) % 4;
    }

    public int write(float[] var1) {
        long i = System.nanoTime();
        int j = 0;

        for (int k = 0; k < 4; k++) {
            if (this.longValues[k] != 0L) {
                float f = (float)(i - this.longValues[k]) / 1.0E9F;
                if (!(f > 1.4F)) {
                    int l = j * 4;
                    var1[l] = this.floatValues[k];
                    var1[l + 1] = this.floatValues2[k];
                    var1[l + 2] = f;
                    var1[l + 3] = this.floatValues3[k];
                    j++;
                }
            }
        }

        for (int i1 = j * 4; i1 < var1.length; i1++) {
            var1[i1] = 0.0F;
        }

        return j;
    }
}
