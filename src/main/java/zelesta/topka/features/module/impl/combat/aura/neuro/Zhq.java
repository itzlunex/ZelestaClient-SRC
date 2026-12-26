package zelesta.topka.features.module.impl.combat.aura.neuro;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record Zhq(float[] mean, float[] std) {
    private static final float FLOAT_VALUE = 0.01F;
    private static final float FLOAT_VALUE_2 = 6.0F;

    public void applyInto(float[] var1, int var2, float[] var3, int var4) {
        for (int i = 0; i < this.mean.length; i++) {
            var3[var4 + i] = Math.clamp((var1[var2 + i] - this.mean[i]) / this.std[i], -6.0F, 6.0F);
        }
    }

    public static Zhq fit(float[] var0, int var1, int var2) {
        double[] adouble = new double[var2];
        double[] adouble1 = new double[var2];

        for (int i = 0; i < var1; i++) {
            for (int j = 0; j < var2; j++) {
                double d0 = (double)var0[i * var2 + j];
                adouble[j] += d0;
                adouble1[j] += d0 * d0;
            }
        }

        float[] afloat = new float[var2];
        float[] afloat1 = new float[var2];

        for (int k = 0; k < var2; k++) {
            double d1 = adouble[k] / (double)Math.max(1, var1);
            afloat[k] = (float)d1;
            afloat1[k] = Math.max(0.01F, (float)Math.sqrt(Math.max(0.0, adouble1[k] / (double)Math.max(1, var1) - d1 * d1)));
        }

        return new Zhq(afloat, afloat1);
    }
}
