package zelesta.topka.features.module.impl.render.emotes;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public enum Emote {
    WITCH_FLIGHT("Witch Flight", 5.0F, EmoteProp.BROOM) {
        @Override
        public void apply(EmotePose var1, float var2) {
            EmoteTiming.witchFlight(var1, var2);
        }
    },
    HOBBY_HORSE("Hobby Horse", 4.8F, EmoteProp.HOBBY_HORSE) {
        @Override
        public void apply(EmotePose var1, float var2) {
            EmoteTiming.hobbyHorse(var1, var2);
        }
    },
    BEAR_RODEO("Bear Rodeo", 6.4F, EmoteProp.BEAR) {
        @Override
        public void apply(EmotePose var1, float var2) {
            EmoteTiming.bearRide(var1, var2);
        }
    },
    TNT_ROCKET("TNT Rocket", 6.0F, EmoteProp.TNT) {
        @Override
        public void apply(EmotePose var1, float var2) {
            EmoteTiming.tntRocket(var1, var2);
        }
    },
    MAGIC_CARPET("Magic Carpet", 7.0F, EmoteProp.CARPET) {
        @Override
        public void apply(EmotePose var1, float var2) {
            EmoteTiming.magicCarpet(var1, var2);
        }
    },
    GUITAR_SOLO("Guitar Solo", 4.4F, EmoteProp.GUITAR) {
        @Override
        public void apply(EmotePose var1, float var2) {
            EmoteTiming.guitarSolo(var1, var2);
        }
    },
    PIG_RACER("Pig Racer", 5.0F, EmoteProp.PIG) {
        @Override
        public void apply(EmotePose var1, float var2) {
            EmoteTiming.pigRacer(var1, var2);
        }
    },
    MONEY_SPREAD("Money Spread", 4.0F, EmoteProp.CASH) {
        @Override
        public void apply(EmotePose var1, float var2) {
            EmoteTiming.moneySpread(var1, var2);
        }
    },
    AK_SPRAY("AK Spray", 3.2F, EmoteProp.AK47) {
        @Override
        public void apply(EmotePose var1, float var2) {
            EmoteTiming.akSpray(var1, var2);
        }
    },
    MAYBACH_BOUNCE("Maybach Bounce", 4.8F, EmoteProp.MAYBACH) {
        @Override
        public void apply(EmotePose var1, float var2) {
            EmoteTiming.maybachBounce(var1, var2);
        }
    },
    HELLO("Hello", 3.4F) {
        @Override
        public void apply(EmotePose var1, float var2) {
            float f = Emote.priv_qlg(var2 * 2.2F);
            float f1 = MathHelper.sin((double)(var2 * 2.2F));
            float f2 = MathHelper.sin((double)(var2 * 9.0F)) * f;
            var1.rightArmPitch = -2.9F * f;
            var1.rightArmRoll = (0.5F + f2 * 0.38F) * f;
            var1.rightArmYaw = -0.12F * f;
            var1.leftArmPitch = f1 * 0.12F;
            var1.leftArmRoll = -0.12F;
            var1.headYaw = f1 * 0.2F;
            var1.headRoll = -0.1F * f;
            var1.headPitch = -0.05F;
            var1.bodyYaw = f1 * 0.07F;
            var1.bodyRoll = f1 * 0.03F;
        }
    },
    FLOSS("Floss", 4.0F) {
        @Override
        public void apply(EmotePose var1, float var2) {
            float f = MathHelper.sin((double)(var2 * 7.5F));
            float f1 = (MathHelper.cos((double)(var2 * 15.0F)) + 1.0F) * 0.5F;
            var1.rightArmRoll = 0.55F + f * 0.85F;
            var1.leftArmRoll = 0.55F + f * 0.85F;
            var1.rightArmPitch = -0.55F;
            var1.leftArmPitch = -0.55F;
            var1.bodyYaw = -f * 0.38F;
            var1.bodyRoll = f * 0.06F;
            var1.bodyPitch = 0.1F;
            var1.headYaw = f * 0.18F;
            var1.rightLegPitch = -0.28F - f1 * 0.12F;
            var1.leftLegPitch = -0.28F - f1 * 0.12F;
            var1.rightLegRoll = f * 0.1F;
            var1.leftLegRoll = f * 0.1F;
        }
    },
    DISCO("Disco", 3.6F) {
        @Override
        public void apply(EmotePose var1, float var2) {
            float f = var2 * 5.2F;
            float f1 = MathHelper.clamp(MathHelper.sin((double)(f * 0.5F)) * 2.5F, -1.0F, 1.0F) * 0.5F + 0.5F;
            float f2 = MathHelper.sin((double)f);
            var1.rightArmPitch = MathHelper.lerp(f1, -0.15F, -3.0F);
            var1.rightArmRoll = MathHelper.lerp(f1, 0.15F, 0.42F);
            var1.rightArmYaw = MathHelper.lerp(f1, 0.0F, -0.35F);
            var1.leftArmPitch = MathHelper.lerp(f1, -3.0F, -0.15F);
            var1.leftArmRoll = MathHelper.lerp(f1, -0.42F, -0.15F);
            var1.leftArmYaw = MathHelper.lerp(f1, 0.35F, 0.0F);
            var1.bodyYaw = (f1 - 0.5F) * 0.55F;
            var1.bodyRoll = (f1 - 0.5F) * -0.18F;
            var1.headRoll = (f1 - 0.5F) * -0.32F;
            var1.headYaw = (f1 - 0.5F) * 0.3F;
            var1.rightLegPitch = f2 * 0.3F;
            var1.leftLegPitch = -f2 * 0.3F;
            var1.rightLegRoll = Math.max(0.0F, f2) * 0.14F;
            var1.leftLegRoll = Math.min(0.0F, f2) * 0.14F;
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
        public void apply(EmotePose var1, float var2) {
            float f = var2 * 3.2F;
            int i = (int)Math.floor((double)f);
            float[] afloat = this.floatValues[Math.floorMod(i - 1, this.floatValues.length)];
            float[] afloat1 = this.floatValues[Math.floorMod(i, this.floatValues.length)];
            float f1 = Emote.priv_qlg((f - (float)i) * 7.0F);
            var1.rightArmPitch = MathHelper.lerp(f1, afloat[0], afloat1[0]);
            var1.rightArmRoll = MathHelper.lerp(f1, afloat[1], afloat1[1]);
            var1.leftArmPitch = MathHelper.lerp(f1, afloat[2], afloat1[2]);
            var1.leftArmRoll = MathHelper.lerp(f1, afloat[3], afloat1[3]);
            var1.headYaw = MathHelper.lerp(f1, afloat[4], afloat1[4]);
            var1.bodyYaw = MathHelper.lerp(f1, afloat[5], afloat1[5]);
            var1.headPitch = (i % 2 == 0 ? 0.12F : -0.12F) * f1;
        }
    },
    JACKS("Jacks", 3.2F) {
        @Override
        public void apply(EmotePose var1, float var2) {
            float f = (MathHelper.sin((double)(var2 * 8.0F)) + 1.0F) * 0.5F;
            float f1 = f * f * (3.0F - 2.0F * f);
            var1.rightArmRoll = f1 * 2.85F;
            var1.leftArmRoll = -f1 * 2.85F;
            var1.rightLegRoll = f1 * 0.45F;
            var1.leftLegRoll = -f1 * 0.45F;
            var1.headPitch = -0.12F * f1;
            var1.bodyPitch = 0.04F - 0.04F * f1;
        }
    },
    VICTORY("Victory", 3.6F) {
        @Override
        public void apply(EmotePose var1, float var2) {
            float f = Emote.priv_qlg(var2 * 3.0F);
            float f1 = Math.abs(MathHelper.sin((double)(var2 * 5.0F)));
            var1.rightArmRoll = (2.45F + f1 * 0.22F) * f;
            var1.leftArmRoll = -(2.45F + f1 * 0.22F) * f;
            var1.rightArmPitch = -0.2F * f;
            var1.leftArmPitch = -0.2F * f;
            var1.headPitch = -0.28F * f;
            var1.bodyPitch = -0.08F * f - f1 * 0.04F;
            var1.rightLegRoll = 0.12F;
            var1.leftLegRoll = -0.12F;
            var1.rightLegPitch = MathHelper.sin((double)(var2 * 5.0F)) * 0.1F;
            var1.leftLegPitch = -MathHelper.sin((double)(var2 * 5.0F)) * 0.1F;
        }
    },
    LOVE("Love", 3.4F) {
        @Override
        public void apply(EmotePose var1, float var2) {
            float f = Emote.priv_qlg(var2 * 2.5F);
            float f1 = (float)Math.pow(Math.max(0.0, (double)MathHelper.sin((double)(var2 * 6.0F))), 3.0) * 0.1F;
            float f2 = MathHelper.sin((double)(var2 * 2.0F));
            var1.rightArmPitch = (-2.65F - f1) * f;
            var1.leftArmPitch = (-2.65F - f1) * f;
            var1.rightArmYaw = -0.6F * f;
            var1.leftArmYaw = 0.6F * f;
            var1.rightArmRoll = (0.5F + f1) * f;
            var1.leftArmRoll = -(0.5F + f1) * f;
            var1.headRoll = f2 * 0.15F;
            var1.headPitch = -0.12F;
            var1.bodyRoll = f2 * 0.06F;
            var1.bodyYaw = f2 * 0.08F;
        }
    },
    MOONWALK("Moonwalk", 4.0F) {
        @Override
        public void apply(EmotePose var1, float var2) {
            float f = var2 * 3.0F;
            float f1 = MathHelper.sin((double)f);
            float f2 = Emote.priv_qlg(var2 * 3.0F);
            var1.rightLegPitch = f1 * 0.5F * f2;
            var1.leftLegPitch = -f1 * 0.5F * f2;
            var1.bodyPitch = -0.1F * f2;
            var1.headPitch = -0.1F * f2;
            var1.headYaw = MathHelper.sin((double)(var2 * 1.2F)) * 0.3F;
            var1.rightArmPitch = -2.0F * f2;
            var1.rightArmRoll = 0.3F * f2;
            var1.rightArmYaw = -0.5F * f2;
            var1.leftArmPitch = -f1 * 0.35F;
            var1.leftArmRoll = -0.2F;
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

    private Emote(String var3, float var4) {
        this.title = var3;
        this.duration = var4;
        this.keyframeTrack = null;
        this.prop = EmoteProp.NONE;
    }

    private Emote(String var3, float var4, EmoteProp var5) {
        this.title = var3;
        this.duration = var4;
        this.keyframeTrack = null;
        this.prop = var5;
    }

    private Emote(String var3, KeyframeTrack var4) {
        this.title = var3;
        this.duration = var4.duration();
        this.keyframeTrack = var4;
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

    public void apply(EmotePose var1, float var2) {
        this.keyframeTrack.apply(var1, var2);
    }

    private static float priv_qlg(float var0) {
        float f = MathHelper.clamp(var0, 0.0F, 1.0F);
        return f * f * (3.0F - 2.0F * f);
    }
}
