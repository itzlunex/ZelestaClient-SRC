package zelesta.topka.features.module.impl.combat.aura.neuro;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class NeuroPlanner {
    private static final int INT_VALUE = 6;
    private static final float FLOAT_VALUE = 0.2F;
    private static final float FLOAT_VALUE_2 = 60.0F;
    private final Random random;
    private final float[] floatValues = new float[2];
    private final float[] floatValues2 = new float[2];
    private float lastYawStep;
    private float lastPitchStep;
    private float lastYawAccel;
    private float lastPitchAccel;

    public NeuroPlanner(Random var1) {
        this.random = var1;
    }

    public void reset() {
        this.floatValues[0] = this.floatValues[1] = 0.0F;
        this.lastYawStep = this.lastPitchStep = this.lastYawAccel = this.lastPitchAccel = 0.0F;
    }

    private static boolean priv_gel(NeuroPlanner.Callback_sd var0, float var1, float var2, float var3, float var4) {
        return var0.hits(var1 + var3, Math.clamp(var2 + var4, -90.0F, 90.0F));
    }

    private float priv_vel(float var1, float var2, Fqwa.Vzc var3, float var4) {
        return NeuroMotor.quantize(NeuroMotor.limit(var1, var2, var3.yawPeak(), var3.yawAccel(), this.lastYawStep, this.lastYawAccel), var4);
    }

    private float[] priv_fel(float var1, float var2, float var3, float var4) {
        this.floatValues[0] = var3;
        this.floatValues[1] = var4;
        this.remember(var1, var2);
        this.floatValues2[0] = var1;
        this.floatValues2[1] = var2;
        return this.floatValues2;
    }

    public float[] choose(
        NeuroPolicy var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        Fqwa.Vzc var8,
        float var9,
        boolean var10,
        NeuroPlanner.Callback_sd var11
    ) {
        float f = var8.yawGain() * var4;
        float f1 = var8.pitchGain() * var5;
        float f2 = Math.clamp((Math.abs(var6) - 60.0F) / 120.0F, 0.0F, 1.0F);
        float f3 = var8.noiseCorrelation();
        float f4 = (float)Math.sqrt((double)Math.max(0.0F, 1.0F - f3 * f3));
        float f5 = 0.0F;
        float f6 = 0.0F;
        float f7 = 0.0F;
        float f8 = 0.0F;

        for (int i = 0; i < (var10 ? 6 : 1); i++) {
            int j = var1.sampleComponent(this.random);
            float f9 = f3 * this.floatValues[0] + f4 * (float)this.random.nextGaussian();
            float f10 = f3 * this.floatValues[1] + f4 * (float)this.random.nextGaussian();
            float f11 = f + var1.step(j, 0, f9);
            float f12 = f1 + var1.step(j, 1, f10);
            float f13 = this.priv_vel(f11 + f2 * (var6 - f11), var6, var8, var9);
            float f14 = this.priv_oel(f12 + 0.2F * (var7 - f12), var7, var8, var9);
            if (i == 0) {
                f5 = f13;
                f6 = f14;
                f7 = f9;
                f8 = f10;
            }

            if (!var10 || priv_gel(var11, var2, var3, f13, f14)) {
                return this.priv_fel(f13, f14, f9, f10);
            }
        }

        float f15 = this.priv_vel(var6, var6, var8, var9);
        float f16 = this.priv_oel(var7, var7, var8, var9);
        return priv_gel(var11, var2, var3, f15, f16) ? this.priv_fel(f15, f16, f7, f8) : this.priv_fel(f5, f6, f7, f8);
    }

    private float priv_oel(float var1, float var2, Fqwa.Vzc var3, float var4) {
        return NeuroMotor.quantize(NeuroMotor.limit(var1, var2, var3.pitchPeak(), var3.pitchAccel(), this.lastPitchStep, this.lastPitchAccel), var4);
    }

    public void remember(float var1, float var2) {
        this.lastYawAccel = var1 - this.lastYawStep;
        this.lastPitchAccel = var2 - this.lastPitchStep;
        this.lastYawStep = var1;
        this.lastPitchStep = var2;
    }

    public float lastPitchStep() {
        return this.lastPitchStep;
    }

    public float lastYawStep() {
        return this.lastYawStep;
    }

    public float lastYawAccel() {
        return this.lastYawAccel;
    }

    public float lastPitchAccel() {
        return this.lastPitchAccel;
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface Callback_sd {
        boolean hits(float var1, float var2);
    }
}
