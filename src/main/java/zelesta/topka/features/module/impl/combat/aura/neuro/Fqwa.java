package zelesta.topka.features.module.impl.combat.aura.neuro;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record Fqwa(int version, Lkbt.Wdn shape, Zhq scaler, float[][] parameters, Fqwa.Vzc style, Fqwa.Xrm meta) {
    public static final int VERSION = 6;
    public static final int MIN_TRAIN_FRAMES = 1200;
    public static final Fqwa.Vzc DEFAULT_STYLE = new Fqwa.Vzc(30.0F, 16.0F, 14.0F, 8.0F, 0.35F, 0.3F, 0.6F, 3);

    @Environment(EnvType.CLIENT)
    public static record Vzc(
        float yawPeak, float pitchPeak, float yawAccel, float pitchAccel, float yawGain, float pitchGain, float noiseCorrelation, int maxAttackDelay
    ) {
        public Fqwa.Vzc scaled(float var1) {
            return new Fqwa.Vzc(
                this.yawPeak * var1,
                this.pitchPeak * var1,
                this.yawAccel * var1,
                this.pitchAccel * var1,
                this.yawGain,
                this.pitchGain,
                this.noiseCorrelation,
                this.maxAttackDelay
            );
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Xrm(
        int generation,
        long epochs,
        long steps,
        int frames,
        int records,
        long trainedAt,
        long trainMillis,
        int parameterCount,
        float fit,
        float error,
        float aimError,
        float timingAccuracy,
        float onTarget,
        float humanOnTarget
    ) {
    }
}
