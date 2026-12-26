package zelesta.topka.features.module.impl.render.emotes;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public final class Dance {
    private static final float FLOAT_VALUE = (float) Math.PI;
    private static final float FLOAT_VALUE_2 = (float) (Math.PI * 2);
    private static final EmotePose EMOTE_POSE = new EmotePose();
    public static final KeyframeTrack.Bouncing SPRINKLER_OUT = KeyframeTrack.bouncing(
        KeyframeTrack.keys(
            4.0F,
            priv_tlg().arms(-1.55F, -0.3F, 0.0F, -2.5F, 0.4F, -0.5F).head(0.0F, 0.1F, 0.0F).root(0.0F, 0.0F, 0.1F),
            priv_tlg().arms(-1.55F, 0.1F, 0.0F, -2.5F, 0.4F, -0.5F).head(0.0F, 0.1F, 0.0F).root(0.0F, 0.0F, 0.05F),
            priv_tlg().arms(-1.55F, 0.5F, 0.0F, -2.5F, 0.4F, -0.5F).head(0.0F, 0.1F, 0.0F).root(0.0F, 0.0F, 0.0F),
            priv_tlg().arms(-1.55F, 0.9F, 0.0F, -2.5F, 0.4F, -0.5F).head(0.0F, 0.1F, 0.0F).root(0.0F, 0.0F, -0.05F)
        ),
        0.8F
    );
    public static final KeyframeTrack.Bouncing SPRINKLER_BACK = KeyframeTrack.bouncing(
        KeyframeTrack.keys(
            4.0F,
            priv_tlg().arms(-1.55F, 0.9F, 0.0F, -2.5F, 0.4F, -0.5F).head(0.0F, 0.1F, 0.0F).root(0.0F, 0.0F, -0.05F),
            priv_tlg().arms(-1.55F, 0.5F, 0.0F, -2.5F, 0.4F, -0.5F).head(0.0F, 0.1F, 0.0F).root(0.0F, 0.0F, 0.0F),
            priv_tlg().arms(-1.55F, 0.1F, 0.0F, -2.5F, 0.4F, -0.5F).head(0.0F, 0.1F, 0.0F).root(0.0F, 0.0F, 0.05F),
            priv_tlg().arms(-1.55F, -0.3F, 0.0F, -2.5F, 0.4F, -0.5F).head(0.0F, 0.1F, 0.0F).root(0.0F, 0.0F, 0.1F)
        ),
        0.8F
    );
    public static final KeyframeTrack.Bouncing TUT_A = KeyframeTrack.bouncing(
        KeyframeTrack.keys(
            4.0F,
            priv_tlg().arms(-1.57F, 0.0F, 0.0F, 0.0F, 0.0F, -1.57F).head(0.0F, 0.5F, 0.0F).root(2.0F, 0.0F, 0.0F),
            priv_tlg().arms(0.0F, 0.0F, 1.57F, -1.57F, 0.0F, 0.0F).head(0.0F, -0.5F, 0.0F).root(-2.0F, 0.0F, 0.0F),
            priv_tlg().arms(-3.0F, 0.0F, 0.2F, -1.57F, 0.0F, 0.0F).head(0.0F, 0.5F, 0.0F).root(2.0F, 0.0F, 0.0F),
            priv_tlg().arms(-1.57F, -1.0F, 0.0F, -1.57F, 1.0F, 0.0F).head(0.0F, -0.5F, 0.0F).root(-2.0F, 0.0F, 0.0F)
        ),
        0.6F
    );
    public static final KeyframeTrack.Bouncing TUT_B = KeyframeTrack.bouncing(
        KeyframeTrack.keys(
            4.0F,
            priv_tlg().arms(-1.57F, -1.0F, 0.0F, -1.57F, 1.0F, 0.0F).head(0.0F, -0.5F, 0.0F).root(-2.0F, 0.0F, 0.0F),
            priv_tlg().arms(-3.0F, 0.0F, 0.2F, 0.0F, 0.0F, -1.57F).head(0.0F, 0.5F, 0.0F).root(2.0F, 0.0F, 0.0F),
            priv_tlg().arms(0.0F, 0.0F, 1.57F, 0.0F, 0.0F, -1.57F).head(0.0F, -0.5F, 0.0F).root(-2.0F, 0.0F, 0.0F),
            priv_tlg().arms(-1.57F, 0.0F, 0.0F, -3.0F, 0.0F, -0.2F).head(0.0F, 0.5F, 0.0F).root(2.0F, 0.0F, 0.0F)
        ),
        0.6F
    );
    public static final KeyframeTrack.Bouncing RENEGADE_A = KeyframeTrack.bouncing(
        KeyframeTrack.keys(
            5.0F,
            priv_tlg().arms(-3.1F, 0.0F, 0.2F, 0.1F, 0.0F, -0.2F).head(0.0F, 0.5F, 0.1F).torso(0.0F, 0.3F, 0.0F).root(0.0F, 0.0F, 0.3F),
            priv_tlg().arms(0.1F, 0.0F, 0.2F, -3.1F, 0.0F, -0.2F).head(0.0F, -0.5F, -0.1F).torso(0.0F, -0.3F, 0.0F).root(0.0F, 0.0F, -0.3F),
            priv_tlg().arms(-1.5F, -1.0F, 0.0F, 0.4F, 0.0F, -0.5F).head(0.2F, 0.0F, 0.3F).torso(0.0F, 0.4F, 0.0F).root(1.5F, 0.0F, 0.4F),
            priv_tlg().arms(0.0F, 0.0F, 1.4F, 0.0F, 0.0F, -1.4F).head(-0.2F, 0.0F, 0.0F).torso(0.0F, 0.0F, 0.0F).root(0.0F, 0.0F, 0.0F)
        ),
        0.8F
    );
    public static final KeyframeTrack.Bouncing RENEGADE_B = KeyframeTrack.bouncing(
        KeyframeTrack.keys(
            5.0F,
            priv_tlg().arms(-2.9F, 0.0F, 0.9F, -2.9F, 0.0F, -0.9F).head(-0.3F, 0.0F, 0.0F).root(0.0F, 0.0F, 0.0F),
            priv_tlg().arms(-0.7F, -0.9F, 0.0F, -0.7F, 0.9F, 0.0F).head(0.5F, 0.0F, 0.0F).torso(0.3F, 0.0F, 0.0F).root(0.0F, -1.5F, 0.0F),
            priv_tlg().arms(-2.9F, 0.0F, 0.9F, -2.9F, 0.0F, -0.9F).head(-0.3F, 0.0F, 0.0F).torso(0.0F, 0.0F, 0.0F).root(0.0F, 0.0F, 0.0F),
            priv_tlg().arms(-1.5F, 0.0F, 0.0F, 0.4F, 0.0F, -0.5F).head(0.0F, -0.5F, 0.0F).torso(0.0F, -0.4F, 0.0F).root(-1.5F, 0.0F, -0.4F)
        ),
        0.8F
    );
    public static final KeyframeTrack.Bouncing MACARENA_ARMS_OUT = KeyframeTrack.keys(
        3.0F,
        priv_tlg().arms(-1.55F, 0.0F, 0.05F, 0.0F, 0.0F, -0.1F),
        priv_tlg().arms(-1.55F, -0.05F, 0.05F, -1.55F, 0.05F, -0.05F),
        priv_tlg().arms(-1.45F, 0.0F, 0.35F, -1.55F, 0.05F, -0.05F),
        priv_tlg().arms(-1.45F, 0.0F, 0.35F, -1.45F, 0.0F, -0.35F)
    );
    public static final KeyframeTrack.Bouncing MACARENA_ARMS_UP = KeyframeTrack.keys(
        3.0F,
        priv_tlg().arms(-0.9F, -1.2F, 0.0F, -1.45F, 0.0F, -0.35F).head(0.0F, 0.2F, 0.0F),
        priv_tlg().arms(-0.9F, -1.2F, 0.0F, -0.9F, 1.2F, 0.0F).head(0.0F, -0.2F, 0.0F),
        priv_tlg().arms(-2.7F, -0.5F, 0.6F, -0.9F, 1.2F, 0.0F).head(0.0F, 0.0F, 0.2F),
        priv_tlg().arms(-2.7F, -0.5F, 0.6F, -2.7F, 0.5F, -0.6F).head(0.0F, 0.0F, -0.2F)
    );
    public static final KeyframeTrack.Bouncing MACARENA_HIPS = KeyframeTrack.keys(
        3.0F,
        priv_tlg().arms(0.1F, -0.6F, 0.0F, -2.7F, 0.5F, -0.6F),
        priv_tlg().arms(0.1F, -0.6F, 0.0F, 0.1F, 0.6F, 0.0F),
        priv_tlg().arms(0.2F, 0.0F, 0.55F, 0.1F, 0.6F, 0.0F),
        priv_tlg().arms(0.2F, 0.0F, 0.55F, 0.2F, 0.0F, -0.55F)
    );
    public static final KeyframeTrack.Bouncing MACARENA_SWAY = KeyframeTrack.bouncing(
        KeyframeTrack.keys(
            2.0F,
            priv_tlg().arms(0.2F, 0.0F, 0.6F, 0.2F, 0.0F, -0.6F).torso(0.0F, 0.3F, 0.0F).root(2.0F, 0.0F, 0.3F),
            priv_tlg().arms(0.2F, 0.0F, 0.6F, 0.2F, 0.0F, -0.6F).torso(0.0F, -0.3F, 0.0F).root(-2.0F, 0.0F, -0.3F),
            priv_tlg().arms(0.2F, 0.0F, 0.6F, 0.2F, 0.0F, -0.6F).torso(0.0F, 0.3F, 0.0F).root(2.0F, 0.0F, 0.3F),
            priv_tlg().arms(0.2F, 0.0F, 0.6F, 0.2F, 0.0F, -0.6F).torso(0.0F, -0.3F, 0.0F).root(-2.0F, 0.0F, -0.3F)
        ),
        1.0F
    );
    public static final KeyframeTrack.Bouncing YMCA_YM = KeyframeTrack.bouncing(
        KeyframeTrack.keys(
            3.0F,
            priv_tlg().arms(-0.1F, 0.0F, 2.45F, -0.1F, 0.0F, -2.45F).head(-0.3F, 0.0F, 0.0F),
            priv_tlg().arms(-0.1F, 0.0F, 2.45F, -0.1F, 0.0F, -2.45F).head(-0.3F, 0.0F, 0.0F),
            priv_tlg().arms(-2.7F, -0.5F, 0.45F, -2.7F, 0.5F, -0.45F).head(0.0F, 0.0F, 0.0F),
            priv_tlg().arms(-2.7F, -0.5F, 0.45F, -2.7F, 0.5F, -0.45F).head(0.0F, 0.0F, 0.0F)
        ),
        1.2F
    );
    public static final KeyframeTrack.Bouncing YMCA_CA = KeyframeTrack.bouncing(
        KeyframeTrack.keys(
            3.0F,
            priv_tlg().arms(-2.9F, -0.2F, 0.7F, -1.4F, 0.7F, 0.0F).head(0.0F, 0.0F, -0.3F).torso(0.0F, 0.0F, -0.25F),
            priv_tlg().arms(-2.9F, -0.2F, 0.7F, -1.4F, 0.7F, 0.0F).head(0.0F, 0.0F, -0.3F).torso(0.0F, 0.0F, -0.25F),
            priv_tlg().arms(-3.0F, -0.75F, 0.2F, -3.0F, 0.75F, -0.2F).head(-0.2F, 0.0F, 0.0F),
            priv_tlg().arms(-3.0F, -0.75F, 0.2F, -3.0F, 0.75F, -0.2F).head(-0.2F, 0.0F, 0.0F)
        ),
        1.2F
    );

    private Dance() {
    }

    public static void orangeTwist(EmotePose var0, float var1) {
        float f = priv_mlf(var1, 2.0F);
        var0.root(f * 1.5F, priv_nlf(var1 * 2.0F) * 1.2F, f * 0.7F);
        var0.torso(0.0F, -f * 0.5F, 0.0F);
        var0.head(0.0F, -f * 0.2F, 0.0F);
        var0.arms(-0.3F - f * 0.6F, 0.0F, 1.5F + f * 0.3F, -0.3F + f * 0.6F, 0.0F, -1.5F + f * 0.3F);
        var0.legs(0.0F, 0.12F, 0.0F, -0.12F);
    }

    public static void defaultPump(EmotePose var0, float var1) {
        float f = priv_aalf(var1);
        float f1 = (f + 1.0F) * 0.5F;
        var0.root(f, priv_nlf(var1) * 1.5F, 0.0F);
        var0.torso(0.0F, f * 0.25F, 0.0F);
        var0.head(-0.1F, -f * 0.2F, 0.0F);
        var0.arms(MathHelper.lerp(f1, -0.4F, -3.0F), -0.1F, 0.35F, MathHelper.lerp(f1, -3.0F, -0.4F), 0.1F, -0.35F);
        var0.legs(-priv_alg(f) * 0.3F, 0.12F, -priv_alg(-f) * 0.3F, -0.12F);
    }

    public static void defaultSnake(EmotePose var0, float var1) {
        float f = priv_mlf(var1, 2.0F);
        var0.root(f * 1.5F, priv_nlf(var1), 0.0F);
        var0.torso(0.0F, f * 0.2F, f * 0.1F);
        var0.head(0.0F, 0.0F, f * 0.2F);
        var0.arms(-0.2F, 0.0F, 1.7F + priv_mlf(var1, 1.0F) * 0.4F, -0.2F, 0.0F, -1.7F - priv_mlf(var1 - 0.25F, 1.0F) * 0.4F);
        var0.legs(0.0F, 0.1F, 0.0F, -0.1F);
    }

    public static void defaultBump(EmotePose var0, float var1) {
        float f = priv_aalf(var1);
        var0.root(f * 2.5F, priv_nlf(var1 * 2.0F) * 0.8F, f * 0.45F);
        var0.torso(0.0F, -f * 0.35F, f * 0.05F);
        var0.head(0.0F, -f * 0.1F, 0.0F);
        var0.arms(0.2F, 0.0F, 0.75F, 0.2F, 0.0F, -0.75F);
        var0.legs(-priv_alg(f) * 0.35F, 0.1F, -priv_alg(-f) * 0.35F, -0.1F);
    }

    public static void shuffleSlide(EmotePose var0, float var1) {
        float f = priv_mlf(var1, 2.0F);
        var0.root(f * 3.0F, priv_nlf(var1 * 2.0F) * 0.6F, 0.0F);
        var0.torso(0.1F, 0.0F, f * 0.05F);
        var0.arms(-0.6F, 0.0F, 0.4F + f * 0.25F, -0.6F, 0.0F, -0.4F + f * 0.25F);
        var0.legs(-priv_alg(f) * 0.5F, 0.1F + priv_alg(f) * 0.3F, -priv_alg(-f) * 0.5F, -0.1F - priv_alg(-f) * 0.3F);
    }

    public static void gangnamRide(EmotePose var0, float var1) {
        float f = priv_aalf(var1);
        var0.root(0.0F, priv_nlf(var1 * 2.0F) * 2.2F, 0.0F);
        var0.torso(0.15F, 0.0F, 0.0F);
        var0.arms(-1.1F, -0.5F, 0.1F + f * 0.15F, -1.4F, 0.5F, -0.1F + f * 0.15F);
        var0.legs(-0.5F - priv_alg(f) * 0.5F, 0.35F, -0.5F - priv_alg(-f) * 0.5F, -0.35F);
    }

    public static void gangnamCross(EmotePose var0, float var1) {
        float f = priv_mlf(var1, 1.0F);
        var0.root(0.0F, priv_nlf(var1 * 2.0F) * 2.0F, 0.0F);
        var0.torso(0.1F, 0.0F, 0.0F);
        var0.head(0.0F, 0.0F, f * 0.15F);
        var0.arms(-1.5F, -1.0F + f * 0.2F, 0.0F, -1.5F, 1.0F - f * 0.2F, 0.0F);
        var0.legs(-0.2F - f * 0.3F, 0.2F, -0.2F + f * 0.3F, -0.2F);
    }

    public static void thrillerClaw(EmotePose var0, float var1) {
        float f = priv_bblf(var1);
        float f1 = priv_mlf(var1, 0.25F) * 0.05F;
        var0.root(0.0F, -f + priv_nlf(var1) * 0.4F, 0.0F);
        var0.torso(0.35F * f, 0.0F, 0.0F);
        var0.head(0.5F * f, priv_mlf(var1, 4.0F) * 0.6F * f, 0.3F * f);
        var0.arms((-2.0F + f1) * f, -0.2F * f, 0.5F * f, (-2.0F - f1) * f, 0.2F * f, -0.5F * f);
        var0.legs(-0.35F * f, 0.3F * f, -0.35F * f, -0.3F * f);
    }

    public static void gangnamLasso(EmotePose var0, float var1) {
        float f = priv_aalf(var1);
        float f1 = (float) (Math.PI * 2) * var1 * 2.0F;
        var0.root(0.0F, priv_nlf(var1 * 2.0F) * 2.2F, 0.0F);
        var0.torso(0.1F, 0.0F, 0.0F);
        var0.head(0.0F, 0.0F, 0.1F);
        var0.arms(-2.9F, MathHelper.sin((double)f1) * 0.5F, 0.3F + MathHelper.cos((double)f1) * 0.3F, -0.2F, 0.0F, -0.6F);
        var0.legs(-0.5F - priv_alg(f) * 0.5F, 0.35F, -0.5F - priv_alg(-f) * 0.5F, -0.35F);
    }

    public static void thrillerShamble(EmotePose var0, float var1) {
        float f = priv_aalf(var1);
        var0.root(f * 0.8F, priv_nlf(var1) * 0.8F, 0.0F);
        var0.torso(0.2F, f * 0.2F, f * 0.08F);
        var0.head(0.35F, f * 0.2F, f * 0.35F);
        var0.arms(-1.5F + f * 0.12F, 0.05F, 0.1F, -1.5F - f * 0.12F, -0.05F, -0.1F);
        var0.legs(-priv_alg(f) * 0.7F, 0.08F, -priv_alg(-f) * 0.7F, -0.08F);
    }

    private static float priv_bblf(float var0) {
        return Math.min(priv_ylf(var0), priv_ylf(4.0F - var0));
    }

    private static float priv_aalf(float var0) {
        float f = (float)Math.floor((double)var0);
        float f1 = ((int)f & 1) == 0 ? -1.0F : 1.0F;
        return MathHelper.lerp(priv_ylf((var0 - f) * 2.5F), f1, -f1);
    }

    private static float priv_alg(float var0) {
        return Math.max(0.0F, var0);
    }

    public static void greedySway(EmotePose var0, float var1) {
        float f = priv_mlf(var1, 2.0F);
        float f1 = priv_alg(MathHelper.sin((double)((float) Math.PI * var1 / 4.0F)));
        var0.root(f * 1.8F, priv_nlf(var1) * 1.2F, f * 0.12F);
        var0.torso(0.0F, f * 0.3F, -f * 0.08F);
        var0.head(0.0F, f * 0.2F, -f * 0.2F);
        var0.arms(-0.15F - 2.85F * f1, -0.25F * f1, 0.35F + 0.3F * f1, 0.1F, 0.0F, -0.5F);
        var0.legs(-f * 0.25F, 0.1F, f * 0.25F, -0.1F);
    }

    public static void greedyPop(EmotePose var0, float var1) {
        float f = priv_aalf(var1);
        var0.root(f * 2.0F, priv_nlf(var1) * 1.5F, 0.0F);
        var0.torso(0.0F, f * 0.45F, 0.0F);
        var0.head(0.0F, -f * 0.3F, f * 0.12F);
        var0.arms(-1.3F + f * 0.5F, -0.3F, 0.7F, -1.3F - f * 0.5F, 0.3F, -0.7F);
        var0.legs(-priv_alg(f) * 0.3F, priv_alg(f) * 0.35F, -priv_alg(-f) * 0.3F, -priv_alg(-f) * 0.35F);
    }

    public static void greedyFlip(EmotePose var0, float var1) {
        float f = priv_bblf(var1);
        float f1 = priv_mlf(var1, 1.0F);
        var0.root(f1 * 1.2F * f, priv_nlf(var1 * 2.0F) * f, 0.0F);
        var0.torso(-0.2F * f, f1 * 0.2F * f, 0.0F);
        var0.head(-0.2F * f, 0.0F, 0.3F * f);
        var0.arms(-2.9F * f, -0.7F * f, (0.3F + f1 * 0.2F) * f, -2.9F * f, 0.7F * f, -(0.3F - f1 * 0.2F) * f);
        var0.legs(0.0F, 0.15F * f, 0.0F, -0.15F * f);
    }

    public static void lShake(EmotePose var0, float var1) {
        float f = priv_aalf(var1);
        var0.root(0.0F, -0.8F + priv_nlf(var1 * 2.0F) * 1.2F, 0.0F);
        var0.torso(0.15F, f * 0.3F, 0.0F);
        var0.head(0.2F, 0.0F, f * 0.2F);
        var0.arms(-1.5F + f * 0.4F, -0.5F, 0.2F, -1.5F - f * 0.4F, 0.5F, -0.2F);
        var0.legs(-0.25F, 0.25F, -0.25F, -0.25F);
    }

    public static void lSwing(EmotePose var0, float var1) {
        float f = priv_mlf(var1, 4.0F);
        float f1 = priv_mlf(var1, 2.0F);
        var0.root(f1 * 1.5F, priv_nlf(var1) * 1.5F, 0.0F);
        var0.torso(0.0F, f1 * 0.4F, -f1 * 0.1F);
        var0.head(0.1F, -f1 * 0.3F, f1 * 0.3F);
        var0.arms(-2.2F - f * 0.4F, -0.3F, 0.9F + f1 * 0.5F, -0.3F, 0.0F, -0.3F - f1 * 0.3F);
        var0.legs(-0.15F, 0.2F, 0.15F, -0.2F);
    }

    public static void orangeKick(EmotePose var0, float var1) {
        float f = priv_aalf(var1);
        var0.root(f, priv_nlf(var1) * 2.0F, 0.0F);
        var0.torso(0.05F, 0.0F, 0.0F);
        var0.arms(-1.3F - f * 0.9F, -0.3F, 0.3F, -1.3F + f * 0.9F, 0.3F, -0.3F);
        var0.legs(-priv_alg(f) * 0.9F, 0.1F, -priv_alg(-f) * 0.9F, -0.1F);
    }

    private static void priv_blg(EmotePose var0, float var1) {
        float f = priv_ylf(var1 * 3.0F);
        var0.root(0.0F, -0.5F * f, 0.0F);
        var0.torso(0.12F * f, 0.3F * f, 0.0F);
        var0.head(0.7F * f, -0.55F * f, 0.15F * f);
        var0.arms(0.0F, 0.0F, 2.3F * f, -2.0F * f, 1.1F * f, 0.0F);
        var0.legs(0.0F, 0.12F * f, 0.0F, -0.12F * f);
    }

    public static void orangeArms(EmotePose var0, float var1) {
        float f = priv_mlf(var1, 1.0F);
        var0.root(0.0F, priv_nlf(var1 * 2.0F), f * 0.35F);
        var0.torso(0.0F, -f * 0.3F, 0.0F);
        var0.head(0.0F, f * 0.2F, 0.0F);
        var0.arms(-1.5F, -0.5F + f * 0.9F, 0.1F, -1.5F, 0.5F + f * 0.9F, -0.1F);
        var0.legs(0.0F, 0.1F, 0.0F, -0.1F);
    }

    public static void celebrate(EmotePose var0, float var1) {
        float f = 2.4F + priv_mlf(var1, 1.0F) * 0.15F;
        var0.root(0.0F, priv_nlf(var1 * 2.0F) * 2.0F, 0.0F);
        var0.torso(-0.1F, 0.0F, 0.0F);
        var0.head(-0.3F, 0.0F, 0.0F);
        var0.arms(-0.2F, 0.0F, f, -0.2F, 0.0F, -f);
        var0.legs(0.0F, 0.3F, 0.0F, -0.3F);
    }

    public static void griddyStep(EmotePose var0, float var1) {
        float f = priv_aalf(var1);
        var0.root(f * 1.4F, priv_nlf(var1 * 2.0F) * 1.6F, 0.0F);
        var0.torso(0.3F, f * 0.25F, 0.0F);
        var0.head(0.25F, 0.0F, f * 0.1F);
        var0.arms(-0.3F, 0.0F, 1.45F + f * 0.2F, -0.3F, 0.0F, -1.45F + f * 0.2F);
        var0.legs(-priv_alg(f) * 0.7F, priv_alg(f) * 0.3F, -priv_alg(-f) * 0.7F, -priv_alg(-f) * 0.3F);
    }

    public static void dab(EmotePose var0, float var1) {
        priv_blg(var0, var1);
        EMOTE_POSE.reset();
        priv_blg(EMOTE_POSE, var1 - 2.0F);
        EMOTE_POSE.mirror();
        var0.blendToward(EMOTE_POSE, priv_ylf((var1 - 2.0F) * 2.0F));
    }

    public static void griddyWide(EmotePose var0, float var1) {
        float f = 1.5F + priv_mlf(var1, 1.0F) * 0.7F;
        var0.root(0.0F, -0.8F + priv_nlf(var1 * 2.0F) * 1.8F, 0.0F);
        var0.torso(0.2F, 0.0F, 0.0F);
        var0.head(0.25F, 0.0F, 0.0F);
        var0.arms(-0.2F, 0.0F, f, -0.2F, 0.0F, -f);
        var0.legs(0.0F, 0.38F, 0.0F, -0.38F);
    }

    public static void shuffleRun(EmotePose var0, float var1) {
        float f = priv_mlf(var1, 1.0F);
        var0.root(0.0F, priv_nlf(var1 * 2.0F), 0.0F);
        var0.torso(0.12F, 0.0F, 0.0F);
        var0.arms(-1.2F - f * 0.8F, 0.0F, 0.2F, -1.2F + f * 0.8F, 0.0F, -0.2F);
        var0.legs(f * 0.9F, 0.05F, -f * 0.9F, -0.05F);
    }

    private static EmotePose priv_tlg() {
        return new EmotePose();
    }

    public static void griddyLean(EmotePose var0, float var1) {
        float f = priv_mlf(var1, 2.0F);
        var0.root(f * 1.8F, priv_nlf(var1) * 1.5F, f * 0.15F);
        var0.torso(0.4F, f * 0.4F, -f * 0.1F);
        var0.head(0.3F, -f * 0.3F, 0.0F);
        var0.arms(0.5F, 0.0F, 0.5F, 0.5F, 0.0F, -0.5F);
        var0.legs(-f * 0.4F, 0.2F, f * 0.4F, -0.2F);
    }

    public static void twirlSpin(EmotePose var0, float var1) {
        float f = var1 < 2.0F ? (float) (Math.PI * 2) * priv_ylf(var1 / 2.0F) : 0.0F;
        var0.root(0.0F, priv_nlf(var1) * 1.5F, f);
        var0.torso(0.0F, 0.0F, 0.0F);
        var0.head(-0.15F, 0.0F, 0.0F);
        var0.arms(-3.0F, -0.6F, 0.3F, -3.0F, 0.6F, -0.3F);
        var0.legs(0.0F, 0.08F, 0.0F, -0.08F);
    }

    private static float priv_mlf(float var0, float var1) {
        return MathHelper.sin((double)((float) (Math.PI * 2) * var0 / var1));
    }

    private static float priv_nlf(float var0) {
        return Math.abs(MathHelper.sin((double)((float) Math.PI * var0)));
    }

    public static void lForehead(EmotePose var0, float var1) {
        float f = priv_mlf(var1, 2.0F);
        float f1 = priv_mlf(var1, 0.25F);
        var0.root(f * 2.2F, priv_nlf(var1), 0.0F);
        var0.torso(0.05F, f * 0.35F, f * 0.05F);
        var0.head(0.1F, f * 0.15F, f * 0.25F);
        var0.arms(-2.75F, -0.5F, 0.25F + f1 * 0.1F, 0.2F, 0.0F, -0.7F - f * 0.2F);
        var0.legs(-f * 0.2F, 0.2F, f * 0.2F, -0.2F);
    }

    private static float priv_ylf(float var0) {
        return KeyframeTrack.smooth(var0);
    }
}
