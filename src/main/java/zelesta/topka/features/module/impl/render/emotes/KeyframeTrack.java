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

    private KeyframeTrack(float var1, KeyframeTrack.Bouncing[] var2) {
        this.floatValue = var1;
        this.bouncings = var2;
    }

    public void apply(EmotePose var1, float var2) {
        float f = var2 * this.floatValue / 240.0F;
        int i = (int)Math.floor((double)f);
        float f1 = (f - (float)i) * 4.0F;
        this.bouncings[Math.floorMod(i, this.bouncings.length)].pose(var1, f1);
        float f2 = (f1 - 3.5F) / 0.5F;
        if (f2 > 0.0F) {
            EMOTE_POSE.reset();
            this.bouncings[Math.floorMod(i + 1, this.bouncings.length)].pose(EMOTE_POSE, f1 - 4.0F);
            var1.blendToward(EMOTE_POSE, smooth(f2));
        }
    }

    public static KeyframeTrack of(float var0, KeyframeTrack.Bouncing... var1) {
        return new KeyframeTrack(var0, var1);
    }

    public float duration() {
        return (float)this.bouncings.length * 4.0F * 60.0F / this.floatValue;
    }

    public static KeyframeTrack.Bouncing keys(float var0, EmotePose... var1) {
        return (var2, var3) -> {
            float f = var3 * (float)var1.length / 4.0F;
            int i = (int)Math.floor((double)f);
            float f1 = f - (float)i;
            var2.set(var1[Math.floorMod(i, var1.length)]);
            var2.blendToward(var1[Math.floorMod(i + 1, var1.length)], smooth(f1 * var0 - (var0 - 1.0F)));
        };
    }

    public static KeyframeTrack.Bouncing mirrored(KeyframeTrack.Bouncing var0) {
        return (var1, var2) -> {
            var0.pose(var1, var2);
            var1.mirror();
        };
    }

    public static KeyframeTrack.Bouncing bouncing(KeyframeTrack.Bouncing var0, float var1) {
        return (var2, var3) -> {
            var0.pose(var2, var3);
            var2.rootUp = var2.rootUp + Math.abs(MathHelper.sin((double)((float) Math.PI * var3))) * var1;
        };
    }

    public static float smooth(float var0) {
        float f = MathHelper.clamp(var0, 0.0F, 1.0F);
        return f * f * (3.0F - 2.0F * f);
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface Bouncing {
        void pose(EmotePose var1, float var2);
    }
}
