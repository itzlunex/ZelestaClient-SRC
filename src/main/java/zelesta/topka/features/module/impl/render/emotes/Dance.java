package zelesta.topka.features.module.impl.render.emotes;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public final class Dance {
    private static final float PI = (float) Math.PI;
    private static final float FLOAT_VALUE_2 = (float) (Math.PI * 2);
    private static final EmotePose EMOTE_POSE = new EmotePose();
    public static final KeyframeTrack.Bouncing SPRINKLER_OUT = KeyframeTrack.bouncing(
        KeyframeTrack.keys(
            4.0F,
            newPose().arms(-1.55F, -0.3F, 0.0F, -2.5F, 0.4F, -0.5F).head(0.0F, 0.1F, 0.0F).root(0.0F, 0.0F, 0.1F),
            newPose().arms(-1.55F, 0.1F, 0.0F, -2.5F, 0.4F, -0.5F).head(0.0F, 0.1F, 0.0F).root(0.0F, 0.0F, 0.05F),
            newPose().arms(-1.55F, 0.5F, 0.0F, -2.5F, 0.4F, -0.5F).head(0.0F, 0.1F, 0.0F).root(0.0F, 0.0F, 0.0F),
            newPose().arms(-1.55F, 0.9F, 0.0F, -2.5F, 0.4F, -0.5F).head(0.0F, 0.1F, 0.0F).root(0.0F, 0.0F, -0.05F)
        ),
        0.8F
    );
    public static final KeyframeTrack.Bouncing SPRINKLER_BACK = KeyframeTrack.bouncing(
        KeyframeTrack.keys(
            4.0F,
            newPose().arms(-1.55F, 0.9F, 0.0F, -2.5F, 0.4F, -0.5F).head(0.0F, 0.1F, 0.0F).root(0.0F, 0.0F, -0.05F),
            newPose().arms(-1.55F, 0.5F, 0.0F, -2.5F, 0.4F, -0.5F).head(0.0F, 0.1F, 0.0F).root(0.0F, 0.0F, 0.0F),
            newPose().arms(-1.55F, 0.1F, 0.0F, -2.5F, 0.4F, -0.5F).head(0.0F, 0.1F, 0.0F).root(0.0F, 0.0F, 0.05F),
            newPose().arms(-1.55F, -0.3F, 0.0F, -2.5F, 0.4F, -0.5F).head(0.0F, 0.1F, 0.0F).root(0.0F, 0.0F, 0.1F)
        ),
        0.8F
    );
    public static final KeyframeTrack.Bouncing TUT_A = KeyframeTrack.bouncing(
        KeyframeTrack.keys(
            4.0F,
            newPose().arms(-1.57F, 0.0F, 0.0F, 0.0F, 0.0F, -1.57F).head(0.0F, 0.5F, 0.0F).root(2.0F, 0.0F, 0.0F),
            newPose().arms(0.0F, 0.0F, 1.57F, -1.57F, 0.0F, 0.0F).head(0.0F, -0.5F, 0.0F).root(-2.0F, 0.0F, 0.0F),
            newPose().arms(-3.0F, 0.0F, 0.2F, -1.57F, 0.0F, 0.0F).head(0.0F, 0.5F, 0.0F).root(2.0F, 0.0F, 0.0F),
            newPose().arms(-1.57F, -1.0F, 0.0F, -1.57F, 1.0F, 0.0F).head(0.0F, -0.5F, 0.0F).root(-2.0F, 0.0F, 0.0F)
        ),
        0.6F
    );
    public static final KeyframeTrack.Bouncing TUT_B = KeyframeTrack.bouncing(
        KeyframeTrack.keys(
            4.0F,
            newPose().arms(-1.57F, -1.0F, 0.0F, -1.57F, 1.0F, 0.0F).head(0.0F, -0.5F, 0.0F).root(-2.0F, 0.0F, 0.0F),
            newPose().arms(-3.0F, 0.0F, 0.2F, 0.0F, 0.0F, -1.57F).head(0.0F, 0.5F, 0.0F).root(2.0F, 0.0F, 0.0F),
            newPose().arms(0.0F, 0.0F, 1.57F, 0.0F, 0.0F, -1.57F).head(0.0F, -0.5F, 0.0F).root(-2.0F, 0.0F, 0.0F),
            newPose().arms(-1.57F, 0.0F, 0.0F, -3.0F, 0.0F, -0.2F).head(0.0F, 0.5F, 0.0F).root(2.0F, 0.0F, 0.0F)
        ),
        0.6F
    );
    public static final KeyframeTrack.Bouncing RENEGADE_A = KeyframeTrack.bouncing(
        KeyframeTrack.keys(
            5.0F,
            newPose().arms(-3.1F, 0.0F, 0.2F, 0.1F, 0.0F, -0.2F).head(0.0F, 0.5F, 0.1F).torso(0.0F, 0.3F, 0.0F).root(0.0F, 0.0F, 0.3F),
            newPose().arms(0.1F, 0.0F, 0.2F, -3.1F, 0.0F, -0.2F).head(0.0F, -0.5F, -0.1F).torso(0.0F, -0.3F, 0.0F).root(0.0F, 0.0F, -0.3F),
            newPose().arms(-1.5F, -1.0F, 0.0F, 0.4F, 0.0F, -0.5F).head(0.2F, 0.0F, 0.3F).torso(0.0F, 0.4F, 0.0F).root(1.5F, 0.0F, 0.4F),
            newPose().arms(0.0F, 0.0F, 1.4F, 0.0F, 0.0F, -1.4F).head(-0.2F, 0.0F, 0.0F).torso(0.0F, 0.0F, 0.0F).root(0.0F, 0.0F, 0.0F)
        ),
        0.8F
    );
    public static final KeyframeTrack.Bouncing RENEGADE_B = KeyframeTrack.bouncing(
        KeyframeTrack.keys(
            5.0F,
            newPose().arms(-2.9F, 0.0F, 0.9F, -2.9F, 0.0F, -0.9F).head(-0.3F, 0.0F, 0.0F).root(0.0F, 0.0F, 0.0F),
            newPose().arms(-0.7F, -0.9F, 0.0F, -0.7F, 0.9F, 0.0F).head(0.5F, 0.0F, 0.0F).torso(0.3F, 0.0F, 0.0F).root(0.0F, -1.5F, 0.0F),
            newPose().arms(-2.9F, 0.0F, 0.9F, -2.9F, 0.0F, -0.9F).head(-0.3F, 0.0F, 0.0F).torso(0.0F, 0.0F, 0.0F).root(0.0F, 0.0F, 0.0F),
            newPose().arms(-1.5F, 0.0F, 0.0F, 0.4F, 0.0F, -0.5F).head(0.0F, -0.5F, 0.0F).torso(0.0F, -0.4F, 0.0F).root(-1.5F, 0.0F, -0.4F)
        ),
        0.8F
    );
    public static final KeyframeTrack.Bouncing MACARENA_ARMS_OUT = KeyframeTrack.keys(
        3.0F,
        newPose().arms(-1.55F, 0.0F, 0.05F, 0.0F, 0.0F, -0.1F),
        newPose().arms(-1.55F, -0.05F, 0.05F, -1.55F, 0.05F, -0.05F),
        newPose().arms(-1.45F, 0.0F, 0.35F, -1.55F, 0.05F, -0.05F),
        newPose().arms(-1.45F, 0.0F, 0.35F, -1.45F, 0.0F, -0.35F)
    );
    public static final KeyframeTrack.Bouncing MACARENA_ARMS_UP = KeyframeTrack.keys(
        3.0F,
        newPose().arms(-0.9F, -1.2F, 0.0F, -1.45F, 0.0F, -0.35F).head(0.0F, 0.2F, 0.0F),
        newPose().arms(-0.9F, -1.2F, 0.0F, -0.9F, 1.2F, 0.0F).head(0.0F, -0.2F, 0.0F),
        newPose().arms(-2.7F, -0.5F, 0.6F, -0.9F, 1.2F, 0.0F).head(0.0F, 0.0F, 0.2F),
        newPose().arms(-2.7F, -0.5F, 0.6F, -2.7F, 0.5F, -0.6F).head(0.0F, 0.0F, -0.2F)
    );
    public static final KeyframeTrack.Bouncing MACARENA_HIPS = KeyframeTrack.keys(
        3.0F,
        newPose().arms(0.1F, -0.6F, 0.0F, -2.7F, 0.5F, -0.6F),
        newPose().arms(0.1F, -0.6F, 0.0F, 0.1F, 0.6F, 0.0F),
        newPose().arms(0.2F, 0.0F, 0.55F, 0.1F, 0.6F, 0.0F),
        newPose().arms(0.2F, 0.0F, 0.55F, 0.2F, 0.0F, -0.55F)
    );
    public static final KeyframeTrack.Bouncing MACARENA_SWAY = KeyframeTrack.bouncing(
        KeyframeTrack.keys(
            2.0F,
            newPose().arms(0.2F, 0.0F, 0.6F, 0.2F, 0.0F, -0.6F).torso(0.0F, 0.3F, 0.0F).root(2.0F, 0.0F, 0.3F),
            newPose().arms(0.2F, 0.0F, 0.6F, 0.2F, 0.0F, -0.6F).torso(0.0F, -0.3F, 0.0F).root(-2.0F, 0.0F, -0.3F),
            newPose().arms(0.2F, 0.0F, 0.6F, 0.2F, 0.0F, -0.6F).torso(0.0F, 0.3F, 0.0F).root(2.0F, 0.0F, 0.3F),
            newPose().arms(0.2F, 0.0F, 0.6F, 0.2F, 0.0F, -0.6F).torso(0.0F, -0.3F, 0.0F).root(-2.0F, 0.0F, -0.3F)
        ),
        1.0F
    );
    public static final KeyframeTrack.Bouncing YMCA_YM = KeyframeTrack.bouncing(
        KeyframeTrack.keys(
            3.0F,
            newPose().arms(-0.1F, 0.0F, 2.45F, -0.1F, 0.0F, -2.45F).head(-0.3F, 0.0F, 0.0F),
            newPose().arms(-0.1F, 0.0F, 2.45F, -0.1F, 0.0F, -2.45F).head(-0.3F, 0.0F, 0.0F),
            newPose().arms(-2.7F, -0.5F, 0.45F, -2.7F, 0.5F, -0.45F).head(0.0F, 0.0F, 0.0F),
            newPose().arms(-2.7F, -0.5F, 0.45F, -2.7F, 0.5F, -0.45F).head(0.0F, 0.0F, 0.0F)
        ),
        1.2F
    );
    public static final KeyframeTrack.Bouncing YMCA_CA = KeyframeTrack.bouncing(
        KeyframeTrack.keys(
            3.0F,
            newPose().arms(-2.9F, -0.2F, 0.7F, -1.4F, 0.7F, 0.0F).head(0.0F, 0.0F, -0.3F).torso(0.0F, 0.0F, -0.25F),
            newPose().arms(-2.9F, -0.2F, 0.7F, -1.4F, 0.7F, 0.0F).head(0.0F, 0.0F, -0.3F).torso(0.0F, 0.0F, -0.25F),
            newPose().arms(-3.0F, -0.75F, 0.2F, -3.0F, 0.75F, -0.2F).head(-0.2F, 0.0F, 0.0F),
            newPose().arms(-3.0F, -0.75F, 0.2F, -3.0F, 0.75F, -0.2F).head(-0.2F, 0.0F, 0.0F)
        ),
        1.2F
    );

    private Dance() {
    }

    public static void orangeTwist(EmotePose emotePose, float var1) {
        float f = wave(var1, 2.0F);
        emotePose.root(f * 1.5F, absWave(var1 * 2.0F) * 1.2F, f * 0.7F);
        emotePose.torso(0.0F, -f * 0.5F, 0.0F);
        emotePose.head(0.0F, -f * 0.2F, 0.0F);
        emotePose.arms(-0.3F - f * 0.6F, 0.0F, 1.5F + f * 0.3F, -0.3F + f * 0.6F, 0.0F, -1.5F + f * 0.3F);
        emotePose.legs(0.0F, 0.12F, 0.0F, -0.12F);
    }

    public static void defaultPump(EmotePose emotePose, float var1) {
        float sin = alternateSide(var1);
        float f1 = (sin + 1.0F) * 0.5F;
        emotePose.root(sin, absWave(var1) * 1.5F, 0.0F);
        emotePose.torso(0.0F, sin * 0.25F, 0.0F);
        emotePose.head(-0.1F, -sin * 0.2F, 0.0F);
        emotePose.arms(MathHelper.lerp(f1, -0.4F, -3.0F), -0.1F, 0.35F, MathHelper.lerp(f1, -3.0F, -0.4F), 0.1F, -0.35F);
        emotePose.legs(-positive(sin) * 0.3F, 0.12F, -positive(-sin) * 0.3F, -0.12F);
    }

    public static void defaultSnake(EmotePose emotePose, float var1) {
        float f = wave(var1, 2.0F);
        emotePose.root(f * 1.5F, absWave(var1), 0.0F);
        emotePose.torso(0.0F, f * 0.2F, f * 0.1F);
        emotePose.head(0.0F, 0.0F, f * 0.2F);
        emotePose.arms(-0.2F, 0.0F, 1.7F + wave(var1, 1.0F) * 0.4F, -0.2F, 0.0F, -1.7F - wave(var1 - 0.25F, 1.0F) * 0.4F);
        emotePose.legs(0.0F, 0.1F, 0.0F, -0.1F);
    }

    public static void defaultBump(EmotePose emotePose, float var1) {
        float sin = alternateSide(var1);
        emotePose.root(sin * 2.5F, absWave(var1 * 2.0F) * 0.8F, sin * 0.45F);
        emotePose.torso(0.0F, -sin * 0.35F, sin * 0.05F);
        emotePose.head(0.0F, -sin * 0.1F, 0.0F);
        emotePose.arms(0.2F, 0.0F, 0.75F, 0.2F, 0.0F, -0.75F);
        emotePose.legs(-positive(sin) * 0.35F, 0.1F, -positive(-sin) * 0.35F, -0.1F);
    }

    public static void shuffleSlide(EmotePose emotePose, float var1) {
        float sin = wave(var1, 2.0F);
        emotePose.root(sin * 3.0F, absWave(var1 * 2.0F) * 0.6F, 0.0F);
        emotePose.torso(0.1F, 0.0F, sin * 0.05F);
        emotePose.arms(-0.6F, 0.0F, 0.4F + sin * 0.25F, -0.6F, 0.0F, -0.4F + sin * 0.25F);
        emotePose.legs(-positive(sin) * 0.5F, 0.1F + positive(sin) * 0.3F, -positive(-sin) * 0.5F, -0.1F - positive(-sin) * 0.3F);
    }

    public static void gangnamRide(EmotePose emotePose, float var1) {
        float sin = alternateSide(var1);
        emotePose.root(0.0F, absWave(var1 * 2.0F) * 2.2F, 0.0F);
        emotePose.torso(0.15F, 0.0F, 0.0F);
        emotePose.arms(-1.1F, -0.5F, 0.1F + sin * 0.15F, -1.4F, 0.5F, -0.1F + sin * 0.15F);
        emotePose.legs(-0.5F - positive(sin) * 0.5F, 0.35F, -0.5F - positive(-sin) * 0.5F, -0.35F);
    }

    public static void gangnamCross(EmotePose emotePose, float var1) {
        float f = wave(var1, 1.0F);
        emotePose.root(0.0F, absWave(var1 * 2.0F) * 2.0F, 0.0F);
        emotePose.torso(0.1F, 0.0F, 0.0F);
        emotePose.head(0.0F, 0.0F, f * 0.15F);
        emotePose.arms(-1.5F, -1.0F + f * 0.2F, 0.0F, -1.5F, 1.0F - f * 0.2F, 0.0F);
        emotePose.legs(-0.2F - f * 0.3F, 0.2F, -0.2F + f * 0.3F, -0.2F);
    }

    public static void thrillerClaw(EmotePose emotePose, float var1) {
        float f = fadeWindow(var1);
        float f1 = wave(var1, 0.25F) * 0.05F;
        emotePose.root(0.0F, -f + absWave(var1) * 0.4F, 0.0F);
        emotePose.torso(0.35F * f, 0.0F, 0.0F);
        emotePose.head(0.5F * f, wave(var1, 4.0F) * 0.6F * f, 0.3F * f);
        emotePose.arms((-2.0F + f1) * f, -0.2F * f, 0.5F * f, (-2.0F - f1) * f, 0.2F * f, -0.5F * f);
        emotePose.legs(-0.35F * f, 0.3F * f, -0.35F * f, -0.3F * f);
    }

    public static void gangnamLasso(EmotePose emotePose, float var1) {
        float sin = alternateSide(var1);
        float f1 = (float) (Math.PI * 2) * var1 * 2.0F;
        emotePose.root(0.0F, absWave(var1 * 2.0F) * 2.2F, 0.0F);
        emotePose.torso(0.1F, 0.0F, 0.0F);
        emotePose.head(0.0F, 0.0F, 0.1F);
        emotePose.arms(-2.9F, MathHelper.sin((double)f1) * 0.5F, 0.3F + MathHelper.cos((double)f1) * 0.3F, -0.2F, 0.0F, -0.6F);
        emotePose.legs(-0.5F - positive(sin) * 0.5F, 0.35F, -0.5F - positive(-sin) * 0.5F, -0.35F);
    }

    public static void thrillerShamble(EmotePose emotePose, float var1) {
        float sin = alternateSide(var1);
        emotePose.root(sin * 0.8F, absWave(var1) * 0.8F, 0.0F);
        emotePose.torso(0.2F, sin * 0.2F, sin * 0.08F);
        emotePose.head(0.35F, sin * 0.2F, sin * 0.35F);
        emotePose.arms(-1.5F + sin * 0.12F, 0.05F, 0.1F, -1.5F - sin * 0.12F, -0.05F, -0.1F);
        emotePose.legs(-positive(sin) * 0.7F, 0.08F, -positive(-sin) * 0.7F, -0.08F);
    }

    private static float fadeWindow(float var0) {
        return Math.min(smooth(var0), smooth(4.0F - var0));
    }

    private static float alternateSide(float var0) {
        float f = (float)Math.floor((double)var0);
        float f1 = ((int)f & 1) == 0 ? -1.0F : 1.0F;
        return MathHelper.lerp(smooth((var0 - f) * 2.5F), f1, -f1);
    }

    private static float positive(float sin) {
        return Math.max(0.0F, sin);
    }

    public static void greedySway(EmotePose emotePose, float var1) {
        float f = wave(var1, 2.0F);
        float f1 = positive(MathHelper.sin((double)((float) Math.PI * var1 / 4.0F)));
        emotePose.root(f * 1.8F, absWave(var1) * 1.2F, f * 0.12F);
        emotePose.torso(0.0F, f * 0.3F, -f * 0.08F);
        emotePose.head(0.0F, f * 0.2F, -f * 0.2F);
        emotePose.arms(-0.15F - 2.85F * f1, -0.25F * f1, 0.35F + 0.3F * f1, 0.1F, 0.0F, -0.5F);
        emotePose.legs(-f * 0.25F, 0.1F, f * 0.25F, -0.1F);
    }

    public static void greedyPop(EmotePose emotePose, float var1) {
        float sin = alternateSide(var1);
        emotePose.root(sin * 2.0F, absWave(var1) * 1.5F, 0.0F);
        emotePose.torso(0.0F, sin * 0.45F, 0.0F);
        emotePose.head(0.0F, -sin * 0.3F, sin * 0.12F);
        emotePose.arms(-1.3F + sin * 0.5F, -0.3F, 0.7F, -1.3F - sin * 0.5F, 0.3F, -0.7F);
        emotePose.legs(-positive(sin) * 0.3F, positive(sin) * 0.35F, -positive(-sin) * 0.3F, -positive(-sin) * 0.35F);
    }

    public static void greedyFlip(EmotePose emotePose, float var1) {
        float f = fadeWindow(var1);
        float f1 = wave(var1, 1.0F);
        emotePose.root(f1 * 1.2F * f, absWave(var1 * 2.0F) * f, 0.0F);
        emotePose.torso(-0.2F * f, f1 * 0.2F * f, 0.0F);
        emotePose.head(-0.2F * f, 0.0F, 0.3F * f);
        emotePose.arms(-2.9F * f, -0.7F * f, (0.3F + f1 * 0.2F) * f, -2.9F * f, 0.7F * f, -(0.3F - f1 * 0.2F) * f);
        emotePose.legs(0.0F, 0.15F * f, 0.0F, -0.15F * f);
    }

    public static void lShake(EmotePose emotePose, float var1) {
        float f = alternateSide(var1);
        emotePose.root(0.0F, -0.8F + absWave(var1 * 2.0F) * 1.2F, 0.0F);
        emotePose.torso(0.15F, f * 0.3F, 0.0F);
        emotePose.head(0.2F, 0.0F, f * 0.2F);
        emotePose.arms(-1.5F + f * 0.4F, -0.5F, 0.2F, -1.5F - f * 0.4F, 0.5F, -0.2F);
        emotePose.legs(-0.25F, 0.25F, -0.25F, -0.25F);
    }

    public static void lSwing(EmotePose emotePose, float var1) {
        float f = wave(var1, 4.0F);
        float f1 = wave(var1, 2.0F);
        emotePose.root(f1 * 1.5F, absWave(var1) * 1.5F, 0.0F);
        emotePose.torso(0.0F, f1 * 0.4F, -f1 * 0.1F);
        emotePose.head(0.1F, -f1 * 0.3F, f1 * 0.3F);
        emotePose.arms(-2.2F - f * 0.4F, -0.3F, 0.9F + f1 * 0.5F, -0.3F, 0.0F, -0.3F - f1 * 0.3F);
        emotePose.legs(-0.15F, 0.2F, 0.15F, -0.2F);
    }

    public static void orangeKick(EmotePose emotePose, float var1) {
        float sin = alternateSide(var1);
        emotePose.root(sin, absWave(var1) * 2.0F, 0.0F);
        emotePose.torso(0.05F, 0.0F, 0.0F);
        emotePose.arms(-1.3F - sin * 0.9F, -0.3F, 0.3F, -1.3F + sin * 0.9F, 0.3F, -0.3F);
        emotePose.legs(-positive(sin) * 0.9F, 0.1F, -positive(-sin) * 0.9F, -0.1F);
    }

    private static void applyBounce(EmotePose emotePose, float var1) {
        float f = smooth(var1 * 3.0F);
        emotePose.root(0.0F, -0.5F * f, 0.0F);
        emotePose.torso(0.12F * f, 0.3F * f, 0.0F);
        emotePose.head(0.7F * f, -0.55F * f, 0.15F * f);
        emotePose.arms(0.0F, 0.0F, 2.3F * f, -2.0F * f, 1.1F * f, 0.0F);
        emotePose.legs(0.0F, 0.12F * f, 0.0F, -0.12F * f);
    }

    public static void orangeArms(EmotePose emotePose, float var1) {
        float f = wave(var1, 1.0F);
        emotePose.root(0.0F, absWave(var1 * 2.0F), f * 0.35F);
        emotePose.torso(0.0F, -f * 0.3F, 0.0F);
        emotePose.head(0.0F, f * 0.2F, 0.0F);
        emotePose.arms(-1.5F, -0.5F + f * 0.9F, 0.1F, -1.5F, 0.5F + f * 0.9F, -0.1F);
        emotePose.legs(0.0F, 0.1F, 0.0F, -0.1F);
    }

    public static void celebrate(EmotePose emotePose, float var1) {
        float rightArmRoll = 2.4F + wave(var1, 1.0F) * 0.15F;
        emotePose.root(0.0F, absWave(var1 * 2.0F) * 2.0F, 0.0F);
        emotePose.torso(-0.1F, 0.0F, 0.0F);
        emotePose.head(-0.3F, 0.0F, 0.0F);
        emotePose.arms(-0.2F, 0.0F, rightArmRoll, -0.2F, 0.0F, -rightArmRoll);
        emotePose.legs(0.0F, 0.3F, 0.0F, -0.3F);
    }

    public static void griddyStep(EmotePose emotePose, float var1) {
        float sin = alternateSide(var1);
        emotePose.root(sin * 1.4F, absWave(var1 * 2.0F) * 1.6F, 0.0F);
        emotePose.torso(0.3F, sin * 0.25F, 0.0F);
        emotePose.head(0.25F, 0.0F, sin * 0.1F);
        emotePose.arms(-0.3F, 0.0F, 1.45F + sin * 0.2F, -0.3F, 0.0F, -1.45F + sin * 0.2F);
        emotePose.legs(-positive(sin) * 0.7F, positive(sin) * 0.3F, -positive(-sin) * 0.7F, -positive(-sin) * 0.3F);
    }

    public static void dab(EmotePose emotePose, float var1) {
        applyBounce(emotePose, var1);
        EMOTE_POSE.reset();
        applyBounce(EMOTE_POSE, var1 - 2.0F);
        EMOTE_POSE.mirror();
        emotePose.blendToward(EMOTE_POSE, smooth((var1 - 2.0F) * 2.0F));
    }

    public static void griddyWide(EmotePose emotePose, float var1) {
        float rightArmRoll = 1.5F + wave(var1, 1.0F) * 0.7F;
        emotePose.root(0.0F, -0.8F + absWave(var1 * 2.0F) * 1.8F, 0.0F);
        emotePose.torso(0.2F, 0.0F, 0.0F);
        emotePose.head(0.25F, 0.0F, 0.0F);
        emotePose.arms(-0.2F, 0.0F, rightArmRoll, -0.2F, 0.0F, -rightArmRoll);
        emotePose.legs(0.0F, 0.38F, 0.0F, -0.38F);
    }

    public static void shuffleRun(EmotePose emotePose, float var1) {
        float f = wave(var1, 1.0F);
        emotePose.root(0.0F, absWave(var1 * 2.0F), 0.0F);
        emotePose.torso(0.12F, 0.0F, 0.0F);
        emotePose.arms(-1.2F - f * 0.8F, 0.0F, 0.2F, -1.2F + f * 0.8F, 0.0F, -0.2F);
        emotePose.legs(f * 0.9F, 0.05F, -f * 0.9F, -0.05F);
    }

    private static EmotePose newPose() {
        return new EmotePose();
    }

    public static void griddyLean(EmotePose emotePose, float var1) {
        float f = wave(var1, 2.0F);
        emotePose.root(f * 1.8F, absWave(var1) * 1.5F, f * 0.15F);
        emotePose.torso(0.4F, f * 0.4F, -f * 0.1F);
        emotePose.head(0.3F, -f * 0.3F, 0.0F);
        emotePose.arms(0.5F, 0.0F, 0.5F, 0.5F, 0.0F, -0.5F);
        emotePose.legs(-f * 0.4F, 0.2F, f * 0.4F, -0.2F);
    }

    public static void twirlSpin(EmotePose emotePose, float var1) {
        float rootYaw = var1 < 2.0F ? (float) (Math.PI * 2) * smooth(var1 / 2.0F) : 0.0F;
        emotePose.root(0.0F, absWave(var1) * 1.5F, rootYaw);
        emotePose.torso(0.0F, 0.0F, 0.0F);
        emotePose.head(-0.15F, 0.0F, 0.0F);
        emotePose.arms(-3.0F, -0.6F, 0.3F, -3.0F, 0.6F, -0.3F);
        emotePose.legs(0.0F, 0.08F, 0.0F, -0.08F);
    }

    private static float wave(float var0, float var1) {
        return MathHelper.sin((double)((float) (Math.PI * 2) * var0 / var1));
    }

    private static float absWave(float var0) {
        return Math.abs(MathHelper.sin((double)((float) Math.PI * var0)));
    }

    public static void lForehead(EmotePose emotePose, float var1) {
        float f = wave(var1, 2.0F);
        float f1 = wave(var1, 0.25F);
        emotePose.root(f * 2.2F, absWave(var1), 0.0F);
        emotePose.torso(0.05F, f * 0.35F, f * 0.05F);
        emotePose.head(0.1F, f * 0.15F, f * 0.25F);
        emotePose.arms(-2.75F, -0.5F, 0.25F + f1 * 0.1F, 0.2F, 0.0F, -0.7F - f * 0.2F);
        emotePose.legs(-f * 0.2F, 0.2F, f * 0.2F, -0.2F);
    }

    private static float smooth(float var0) {
        return KeyframeTrack.smooth(var0);
    }
}
