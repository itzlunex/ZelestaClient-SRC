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

    public NeuroPlanner(Random random) {
        this.random = random;
    }

    public void reset() {
        this.floatValues[0] = this.floatValues[1] = 0.0F;
        this.lastYawStep = this.lastPitchStep = this.lastYawAccel = this.lastPitchAccel = 0.0F;
    }

    private static boolean wouldHit(NeuroPlanner.Callback_sd callback, float yaw, float pitch, float lastYawStep, float lastPitchStep) {
        return callback.hits(yaw + lastYawStep, Math.clamp(pitch + lastPitchStep, -90.0F, 90.0F));
    }

    private float limitYawStep(float capped, float capped2, Fqwa.Vzc defaultStyle, float var4) {
        return NeuroMotor.quantize(NeuroMotor.limit(capped, capped2, defaultStyle.yawPeak(), defaultStyle.yawAccel(), this.lastYawStep, this.lastYawAccel), var4);
    }

    private float[] commitStep(float lastYawStep, float lastPitchStep, float var3, float var4) {
        this.floatValues[0] = var3;
        this.floatValues[1] = var4;
        this.remember(lastYawStep, lastPitchStep);
        this.floatValues2[0] = lastYawStep;
        this.floatValues2[1] = lastPitchStep;
        return this.floatValues2;
    }

    public float[] choose(
        NeuroPolicy neuroPolicy,
        float yaw,
        float pitch,
        float errorYaw,
        float errorPitch,
        float capped,
        float capped2,
        Fqwa.Vzc defaultStyle,
        float var9,
        boolean isOutOfReach,
        NeuroPlanner.Callback_sd callback
    ) {
        float f = defaultStyle.yawGain() * errorYaw;
        float f1 = defaultStyle.pitchGain() * errorPitch;
        float clamped = Math.clamp((Math.abs(capped) - 60.0F) / 120.0F, 0.0F, 1.0F);
        float f3 = defaultStyle.noiseCorrelation();
        float length = (float)Math.sqrt((double)Math.max(0.0F, 1.0F - f3 * f3));
        float lastYawStep = 0.0F;
        float lastPitchStep = 0.0F;
        float f7 = 0.0F;
        float f8 = 0.0F;

        for (int i = 0; i < (isOutOfReach ? 6 : 1); i++) {
            int j = neuroPolicy.sampleComponent(this.random);
            float f9 = f3 * this.floatValues[0] + length * (float)this.random.nextGaussian();
            float f10 = f3 * this.floatValues[1] + length * (float)this.random.nextGaussian();
            float f11 = f + neuroPolicy.step(j, 0, f9);
            float f12 = f1 + neuroPolicy.step(j, 1, f10);
            float lastYawStep2 = this.limitYawStep(f11 + clamped * (capped - f11), capped, defaultStyle, var9);
            float lastPitchStep2 = this.limitPitchStep(f12 + 0.2F * (capped2 - f12), capped2, defaultStyle, var9);
            if (i == 0) {
                lastYawStep = lastYawStep2;
                lastPitchStep = lastPitchStep2;
                f7 = f9;
                f8 = f10;
            }

            if (!isOutOfReach || wouldHit(callback, yaw, pitch, lastYawStep2, lastPitchStep2)) {
                return this.commitStep(lastYawStep2, lastPitchStep2, f9, f10);
            }
        }

        float lastYawStep2 = this.limitYawStep(capped, capped, defaultStyle, var9);
        float lastPitchStep2 = this.limitPitchStep(capped2, capped2, defaultStyle, var9);
        return wouldHit(callback, yaw, pitch, lastYawStep2, lastPitchStep2) ? this.commitStep(lastYawStep2, lastPitchStep2, f7, f8) : this.commitStep(lastYawStep, lastPitchStep, f7, f8);
    }

    private float limitPitchStep(float capped, float capped2, Fqwa.Vzc defaultStyle, float var4) {
        return NeuroMotor.quantize(NeuroMotor.limit(capped, capped2, defaultStyle.pitchPeak(), defaultStyle.pitchAccel(), this.lastPitchStep, this.lastPitchAccel), var4);
    }

    public void remember(float lastYawStep, float lastPitchStep) {
        this.lastYawAccel = lastYawStep - this.lastYawStep;
        this.lastPitchAccel = lastPitchStep - this.lastPitchStep;
        this.lastYawStep = lastYawStep;
        this.lastPitchStep = lastPitchStep;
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
