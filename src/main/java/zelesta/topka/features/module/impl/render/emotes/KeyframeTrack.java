package zelesta.topka.features.module.impl.render.emotes;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public final class KeyframeTrack {
    private static final float FLOAT_VALUE = 4.0F;
    private static final float FLOAT_VALUE_2 = 0.5F;
    private static final EmotePose EMOTE_POSE = new EmotePose();
    private final float floatValue;
    private final KeyframeTrack.Bouncing[] bouncings;

    private KeyframeTrack(float var1, KeyframeTrack.Bouncing[] bouncings) {
        this.floatValue = var1;
        this.bouncings = bouncings;
    }

    public void apply(EmotePose emotePose, float stampedTime) {
        float f = stampedTime * this.floatValue / 240.0F;
        int i = (int)Math.floor((double)f);
        float f1 = (f - (float)i) * 4.0F;
        this.bouncings[Math.floorMod(i, this.bouncings.length)].pose(emotePose, f1);
        float f2 = (f1 - 3.5F) / 0.5F;
        if (f2 > 0.0F) {
            EMOTE_POSE.reset();
            this.bouncings[Math.floorMod(i + 1, this.bouncings.length)].pose(EMOTE_POSE, f1 - 4.0F);
            emotePose.blendToward(EMOTE_POSE, smooth(f2));
        }
    }

    public static KeyframeTrack of(float var0, KeyframeTrack.Bouncing... bouncings) {
        return new KeyframeTrack(var0, bouncings);
    }

    public float duration() {
        return (float)this.bouncings.length * 4.0F * 60.0F / this.floatValue;
    }

    public static KeyframeTrack.Bouncing keys(float var0, EmotePose... emotePoses) {
        return (emotePose, var3) -> {
            float f = var3 * (float)emotePoses.length / 4.0F;
            int i = (int)Math.floor((double)f);
            float f1 = f - (float)i;
            emotePose.set(emotePoses[Math.floorMod(i, emotePoses.length)]);
            emotePose.blendToward(emotePoses[Math.floorMod(i + 1, emotePoses.length)], smooth(f1 * var0 - (var0 - 1.0F)));
        };
    }

    public static KeyframeTrack.Bouncing mirrored(KeyframeTrack.Bouncing bouncing) {
        return (emotePose, var2) -> {
            bouncing.pose(emotePose, var2);
            emotePose.mirror();
        };
    }

    public static KeyframeTrack.Bouncing bouncing(KeyframeTrack.Bouncing bouncing, float var1) {
        return (emotePose, var3) -> {
            bouncing.pose(emotePose, var3);
            emotePose.rootUp = emotePose.rootUp + Math.abs(MathHelper.sin((double)((float) Math.PI * var3))) * var1;
        };
    }

    public static float smooth(float var0) {
        float clamped = MathHelper.clamp(var0, 0.0F, 1.0F);
        return clamped * clamped * (3.0F - 2.0F * clamped);
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface Bouncing {
        void pose(EmotePose emotePose, float var2);
    }
}
