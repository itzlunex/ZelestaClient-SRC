package zelesta.topka.features.module.impl.render.emotes;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public enum Emote {
    WITCH_FLIGHT("Witch Flight", 5.0F, EmoteProp.BROOM) {
        @Override
        public void apply(EmotePose emotePose, float stampedTime) {
            EmoteTiming.witchFlight(emotePose, stampedTime);
        }
    },
    HOBBY_HORSE("Hobby Horse", 4.8F, EmoteProp.HOBBY_HORSE) {
        @Override
        public void apply(EmotePose emotePose, float stampedTime) {
            EmoteTiming.hobbyHorse(emotePose, stampedTime);
        }
    },
    BEAR_RODEO("Bear Rodeo", 6.4F, EmoteProp.BEAR) {
        @Override
        public void apply(EmotePose emotePose, float stampedTime) {
            EmoteTiming.bearRide(emotePose, stampedTime);
        }
    },
    TNT_ROCKET("TNT Rocket", 6.0F, EmoteProp.TNT) {
        @Override
        public void apply(EmotePose emotePose, float stampedTime) {
            EmoteTiming.tntRocket(emotePose, stampedTime);
        }
    },
    MAGIC_CARPET("Magic Carpet", 7.0F, EmoteProp.CARPET) {
        @Override
        public void apply(EmotePose emotePose, float stampedTime) {
            EmoteTiming.magicCarpet(emotePose, stampedTime);
        }
    },
    GUITAR_SOLO("Guitar Solo", 4.4F, EmoteProp.GUITAR) {
        @Override
        public void apply(EmotePose emotePose, float stampedTime) {
            EmoteTiming.guitarSolo(emotePose, stampedTime);
        }
    },
    PIG_RACER("Pig Racer", 5.0F, EmoteProp.PIG) {
        @Override
        public void apply(EmotePose emotePose, float stampedTime) {
            EmoteTiming.pigRacer(emotePose, stampedTime);
        }
    },
    MONEY_SPREAD("Money Spread", 4.0F, EmoteProp.CASH) {
        @Override
        public void apply(EmotePose emotePose, float stampedTime) {
            EmoteTiming.moneySpread(emotePose, stampedTime);
        }
    },
    AK_SPRAY("AK Spray", 3.2F, EmoteProp.AK47) {
        @Override
        public void apply(EmotePose emotePose, float stampedTime) {
            EmoteTiming.akSpray(emotePose, stampedTime);
        }
    },
    MAYBACH_BOUNCE("Maybach Bounce", 4.8F, EmoteProp.MAYBACH) {
        @Override
        public void apply(EmotePose emotePose, float stampedTime) {
            EmoteTiming.maybachBounce(emotePose, stampedTime);
        }
    },
    HELLO("Hello", 3.4F) {
        @Override
        public void apply(EmotePose emotePose, float stampedTime) {
            float f = Emote.smoothStep(stampedTime * 2.2F);
            float sin = MathHelper.sin((double)(stampedTime * 2.2F));
            float f2 = MathHelper.sin((double)(stampedTime * 9.0F)) * f;
            emotePose.rightArmPitch = -2.9F * f;
            emotePose.rightArmRoll = (0.5F + f2 * 0.38F) * f;
            emotePose.rightArmYaw = -0.12F * f;
            emotePose.leftArmPitch = sin * 0.12F;
            emotePose.leftArmRoll = -0.12F;
            emotePose.headYaw = sin * 0.2F;
            emotePose.headRoll = -0.1F * f;
            emotePose.headPitch = -0.05F;
            emotePose.bodyYaw = sin * 0.07F;
            emotePose.bodyRoll = sin * 0.03F;
        }
    },
    FLOSS("Floss", 4.0F) {
        @Override
        public void apply(EmotePose emotePose, float stampedTime) {
            float sin = MathHelper.sin((double)(stampedTime * 7.5F));
            float f1 = (MathHelper.cos((double)(stampedTime * 15.0F)) + 1.0F) * 0.5F;
            emotePose.rightArmRoll = 0.55F + sin * 0.85F;
            emotePose.leftArmRoll = 0.55F + sin * 0.85F;
            emotePose.rightArmPitch = -0.55F;
            emotePose.leftArmPitch = -0.55F;
            emotePose.bodyYaw = -sin * 0.38F;
            emotePose.bodyRoll = sin * 0.06F;
            emotePose.bodyPitch = 0.1F;
            emotePose.headYaw = sin * 0.18F;
            emotePose.rightLegPitch = -0.28F - f1 * 0.12F;
            emotePose.leftLegPitch = -0.28F - f1 * 0.12F;
            emotePose.rightLegRoll = sin * 0.1F;
            emotePose.leftLegRoll = sin * 0.1F;
        }
    },
    DISCO("Disco", 3.6F) {
        @Override
        public void apply(EmotePose emotePose, float stampedTime) {
            float f = stampedTime * 5.2F;
            float f1 = MathHelper.clamp(MathHelper.sin((double)(f * 0.5F)) * 2.5F, -1.0F, 1.0F) * 0.5F + 0.5F;
            float sin = MathHelper.sin((double)f);
            emotePose.rightArmPitch = MathHelper.lerp(f1, -0.15F, -3.0F);
            emotePose.rightArmRoll = MathHelper.lerp(f1, 0.15F, 0.42F);
            emotePose.rightArmYaw = MathHelper.lerp(f1, 0.0F, -0.35F);
            emotePose.leftArmPitch = MathHelper.lerp(f1, -3.0F, -0.15F);
            emotePose.leftArmRoll = MathHelper.lerp(f1, -0.42F, -0.15F);
            emotePose.leftArmYaw = MathHelper.lerp(f1, 0.35F, 0.0F);
            emotePose.bodyYaw = (f1 - 0.5F) * 0.55F;
            emotePose.bodyRoll = (f1 - 0.5F) * -0.18F;
            emotePose.headRoll = (f1 - 0.5F) * -0.32F;
            emotePose.headYaw = (f1 - 0.5F) * 0.3F;
            emotePose.rightLegPitch = sin * 0.3F;
            emotePose.leftLegPitch = -sin * 0.3F;
            emotePose.rightLegRoll = Math.max(0.0F, sin) * 0.14F;
            emotePose.leftLegRoll = Math.min(0.0F, sin) * 0.14F;
        }
    },
    ROBOT("Robot", 4.0F) {
        private final float[][] floatValues = new float[][]{
            {-1.57F, 0.1F, 0.0F, -0.1F, 0.5F, 0.3F},
            {0.0F, 1.57F, 0.0F, -1.57F, -0.5F, -0.3F},
            {0.0F, 0.1F, -1.57F, -0.1F, 0.5F, 0.3F},
            {-3.0F, 0.3F, -3.0F, -0.3F, -0.5F, -0.3F}
        };

        @Override
        public void apply(EmotePose emotePose, float stampedTime) {
            float f = stampedTime * 3.2F;
            int i = (int)Math.floor((double)f);
            float[] afloat = this.floatValues[Math.floorMod(i - 1, this.floatValues.length)];
            float[] afloat1 = this.floatValues[Math.floorMod(i, this.floatValues.length)];
            float f1 = Emote.smoothStep((f - (float)i) * 7.0F);
            emotePose.rightArmPitch = MathHelper.lerp(f1, afloat[0], afloat1[0]);
            emotePose.rightArmRoll = MathHelper.lerp(f1, afloat[1], afloat1[1]);
            emotePose.leftArmPitch = MathHelper.lerp(f1, afloat[2], afloat1[2]);
            emotePose.leftArmRoll = MathHelper.lerp(f1, afloat[3], afloat1[3]);
            emotePose.headYaw = MathHelper.lerp(f1, afloat[4], afloat1[4]);
            emotePose.bodyYaw = MathHelper.lerp(f1, afloat[5], afloat1[5]);
            emotePose.headPitch = (i % 2 == 0 ? 0.12F : -0.12F) * f1;
        }
    },
    JACKS("Jacks", 3.2F) {
        @Override
        public void apply(EmotePose emotePose, float stampedTime) {
            float f = (MathHelper.sin((double)(stampedTime * 8.0F)) + 1.0F) * 0.5F;
            float f1 = f * f * (3.0F - 2.0F * f);
            emotePose.rightArmRoll = f1 * 2.85F;
            emotePose.leftArmRoll = -f1 * 2.85F;
            emotePose.rightLegRoll = f1 * 0.45F;
            emotePose.leftLegRoll = -f1 * 0.45F;
            emotePose.headPitch = -0.12F * f1;
            emotePose.bodyPitch = 0.04F - 0.04F * f1;
        }
    },
    VICTORY("Victory", 3.6F) {
        @Override
        public void apply(EmotePose emotePose, float stampedTime) {
            float f = Emote.smoothStep(stampedTime * 3.0F);
            float sin = Math.abs(MathHelper.sin((double)(stampedTime * 5.0F)));
            emotePose.rightArmRoll = (2.45F + sin * 0.22F) * f;
            emotePose.leftArmRoll = -(2.45F + sin * 0.22F) * f;
            emotePose.rightArmPitch = -0.2F * f;
            emotePose.leftArmPitch = -0.2F * f;
            emotePose.headPitch = -0.28F * f;
            emotePose.bodyPitch = -0.08F * f - sin * 0.04F;
            emotePose.rightLegRoll = 0.12F;
            emotePose.leftLegRoll = -0.12F;
            emotePose.rightLegPitch = MathHelper.sin((double)(stampedTime * 5.0F)) * 0.1F;
            emotePose.leftLegPitch = -MathHelper.sin((double)(stampedTime * 5.0F)) * 0.1F;
        }
    },
    LOVE("Love", 3.4F) {
        @Override
        public void apply(EmotePose emotePose, float stampedTime) {
            float f = Emote.smoothStep(stampedTime * 2.5F);
            float f1 = (float)Math.pow(Math.max(0.0, (double)MathHelper.sin((double)(stampedTime * 6.0F))), 3.0) * 0.1F;
            float sin = MathHelper.sin((double)(stampedTime * 2.0F));
            emotePose.rightArmPitch = (-2.65F - f1) * f;
            emotePose.leftArmPitch = (-2.65F - f1) * f;
            emotePose.rightArmYaw = -0.6F * f;
            emotePose.leftArmYaw = 0.6F * f;
            emotePose.rightArmRoll = (0.5F + f1) * f;
            emotePose.leftArmRoll = -(0.5F + f1) * f;
            emotePose.headRoll = sin * 0.15F;
            emotePose.headPitch = -0.12F;
            emotePose.bodyRoll = sin * 0.06F;
            emotePose.bodyYaw = sin * 0.08F;
        }
    },
    MOONWALK("Moonwalk", 4.0F) {
        @Override
        public void apply(EmotePose emotePose, float stampedTime) {
            float f = stampedTime * 3.0F;
            float sin = MathHelper.sin((double)f);
            float f2 = Emote.smoothStep(stampedTime * 3.0F);
            emotePose.rightLegPitch = sin * 0.5F * f2;
            emotePose.leftLegPitch = -sin * 0.5F * f2;
            emotePose.bodyPitch = -0.1F * f2;
            emotePose.headPitch = -0.1F * f2;
            emotePose.headYaw = MathHelper.sin((double)(stampedTime * 1.2F)) * 0.3F;
            emotePose.rightArmPitch = -2.0F * f2;
            emotePose.rightArmRoll = 0.3F * f2;
            emotePose.rightArmYaw = -0.5F * f2;
            emotePose.leftArmPitch = -sin * 0.35F;
            emotePose.leftArmRoll = -0.2F;
        }
    },
    GREEDY(
        "Greedy",
        KeyframeTrack.of(
            108.0F,
            Dance::greedySway,
            Dance::greedyPop,
            Dance::greedyFlip,
            KeyframeTrack.mirrored(Dance::greedySway),
            Dance::greedyPop,
            KeyframeTrack.mirrored(Dance::greedyFlip)
        )
    ),
    TAKE_THE_L(
        "Take the L",
        KeyframeTrack.of(
            120.0F,
            Dance::lForehead,
            Dance::lShake,
            Dance::lSwing,
            KeyframeTrack.mirrored(Dance::lForehead),
            Dance::lShake,
            KeyframeTrack.mirrored(Dance::lSwing)
        )
    ),
    ORANGE_JUSTICE(
        "Orange Justice",
        KeyframeTrack.of(
            128.0F, Dance::orangeArms, Dance::orangeKick, Dance::orangeTwist, Dance::orangeArms, Dance::orangeKick, KeyframeTrack.mirrored(Dance::orangeTwist)
        )
    ),
    DEFAULT_DANCE(
        "Default Dance",
        KeyframeTrack.of(
            118.0F,
            Dance::defaultPump,
            Dance::defaultSnake,
            Dance::defaultBump,
            KeyframeTrack.mirrored(Dance::defaultPump),
            Dance::defaultSnake,
            KeyframeTrack.mirrored(Dance::defaultBump)
        )
    ),
    DAB("Dab", KeyframeTrack.of(130.0F, Dance::dab, Dance::celebrate, Dance::dab, Dance::defaultBump)),
    GRIDDY(
        "Griddy",
        KeyframeTrack.of(
            140.0F,
            Dance::griddyStep,
            Dance::griddyWide,
            Dance::griddyLean,
            KeyframeTrack.mirrored(Dance::griddyStep),
            Dance::griddyWide,
            KeyframeTrack.mirrored(Dance::griddyLean)
        )
    ),
    RENEGADE("Renegade", KeyframeTrack.of(96.0F, Dance.RENEGADE_A, Dance.RENEGADE_B, Dance.RENEGADE_A, KeyframeTrack.mirrored(Dance.RENEGADE_B))),
    TUT("Tut", KeyframeTrack.of(110.0F, Dance.TUT_A, Dance.TUT_B, KeyframeTrack.mirrored(Dance.TUT_A), KeyframeTrack.mirrored(Dance.TUT_B))),
    GANGNAM(
        "Gangnam Style",
        KeyframeTrack.of(132.0F, Dance::gangnamRide, Dance::gangnamLasso, Dance::gangnamCross, Dance::gangnamRide, Dance::gangnamLasso, Dance::gangnamCross)
    ),
    MACARENA("Macarena", KeyframeTrack.of(103.0F, Dance.MACARENA_ARMS_OUT, Dance.MACARENA_ARMS_UP, Dance.MACARENA_HIPS, Dance.MACARENA_SWAY)),
    YMCA("YMCA", KeyframeTrack.of(130.0F, Dance.YMCA_YM, Dance.YMCA_CA, Dance.YMCA_YM, Dance.YMCA_CA)),
    SHUFFLE("Shuffle", KeyframeTrack.of(128.0F, Dance::shuffleRun, Dance::shuffleSlide, KeyframeTrack.mirrored(Dance::shuffleRun), Dance::shuffleSlide)),
    SPRINKLER(
        "Sprinkler",
        KeyframeTrack.of(
            120.0F, Dance.SPRINKLER_OUT, Dance.SPRINKLER_BACK, KeyframeTrack.mirrored(Dance.SPRINKLER_OUT), KeyframeTrack.mirrored(Dance.SPRINKLER_BACK)
        )
    ),
    THRILLER(
        "Thriller", KeyframeTrack.of(118.0F, Dance::thrillerShamble, Dance::thrillerClaw, KeyframeTrack.mirrored(Dance::thrillerShamble), Dance::thrillerClaw)
    ),
    TWIRL(
        "Twirl",
        KeyframeTrack.of(120.0F, Dance::twirlSpin, Dance::greedySway, KeyframeTrack.mirrored(Dance::twirlSpin), KeyframeTrack.mirrored(Dance::greedySway))
    );

    private final String title;
    private final float duration;
    private final KeyframeTrack keyframeTrack;
    private final EmoteProp prop;

    private Emote(String title, float duration) {
        this.title = title;
        this.duration = duration;
        this.keyframeTrack = null;
        this.prop = EmoteProp.NONE;
    }

    private Emote(String title, float duration, EmoteProp prop) {
        this.title = title;
        this.duration = duration;
        this.keyframeTrack = null;
        this.prop = prop;
    }

    private Emote(String title, KeyframeTrack keyframeTrack) {
        this.title = title;
        this.duration = keyframeTrack.duration();
        this.keyframeTrack = keyframeTrack;
        this.prop = EmoteProp.NONE;
    }

    public String getTitle() {
        return this.title;
    }

    public float getDuration() {
        return this.duration;
    }

    public EmoteProp getProp() {
        return this.prop;
    }

    public void apply(EmotePose emotePose, float stampedTime) {
        this.keyframeTrack.apply(emotePose, stampedTime);
    }

    private static float smoothStep(float var0) {
        float clamped = MathHelper.clamp(var0, 0.0F, 1.0F);
        return clamped * clamped * (3.0F - 2.0F * clamped);
    }
}
