package zelesta.topka.features.module.impl.render.emotes;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.client.world.ClientWorld;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class EmoteTiming {
    public static final float WITCH_DURATION = 5.0F;
    public static final float HORSE_DURATION = 4.8F;
    public static final float BEAR_DURATION = 6.4F;
    public static final float BEAR_SEAT = 7.0F;
    public static final float BROOM_Y = 11.5F;
    public static final float BROOM_FRONT_Z = -22.0F;
    public static final float BROOM_BACK_Z = 24.0F;
    public static final float TNT_DURATION = 6.0F;
    public static final float CARPET_DURATION = 7.0F;
    public static final float GUITAR_DURATION = 4.4F;
    public static final float PIG_DURATION = 5.0F;
    public static final float PIG_SEAT = 2.5F;
    public static final float MONEY_DURATION = 4.0F;
    public static final float AK_DURATION = 3.2F;
    public static final float MAYBACH_DURATION = 4.8F;
    public static final float MAYBACH_SEAT = 1.5F;
    public static final float TNT_TOP_Y = 13.0F;
    public static final float TNT_BOTTOM_Y = 23.0F;
    public static final float CARPET_Y = 13.5F;
    public static final float GUITAR_Y = 11.0F;
    public static final float GUITAR_Z = -4.2F;
    private static final float FLOAT_VALUE = 20.0F;
    private static final float FLOAT_VALUE_2 = 40.0F;
    private static final float FLOAT_VALUE_3 = 5.0F;
    private static final float FLOAT_VALUE_4 = 26.0F;
    private static final float FLOAT_VALUE_5 = 2.0F;
    private static final float FLOAT_VALUE_6 = 9.0F;
    private static final float FLOAT_VALUE_7 = 22.0F;
    private static final float FLOAT_VALUE_8 = 7.0F;
    private static final float FLOAT_VALUE_9 = 0.6F;
    private static final float FLOAT_VALUE_10 = 1.0F;
    private static final float[] FLOAT_VALUES = new float[]{1.9F, 5.2F};
    private static final float FLOAT_VALUE_11 = 31.0F;
    private static final float FLOAT_VALUE_12 = 10.0F;
    private static final float FLOAT_VALUE_13 = -12.0F;
    private static final float FLOAT_VALUE_14 = 0.3F;
    private static final float FLOAT_VALUE_15 = 1.2F;
    private static final float FLOAT_VALUE_16 = 2.6F;
    private static final float FLOAT_VALUE_17 = 3.0F;
    private static final float FLOAT_VALUE_18 = 4.6F;
    private static final float FLOAT_VALUE_19 = 64.0F;
    private static final float FLOAT_VALUE_20 = 6.0F;
    private static final float FLOAT_VALUE_21 = 16.0F;
    private static final float FLOAT_VALUE_22 = 130.0F;
    private static final float FLOAT_VALUE_23 = 2.2F;
    private static final float FLOAT_VALUE_24 = 30.0F;
    private static final float FLOAT_VALUE_25 = 14.0F;
    private static final Vector3f VECTOR3F = new Vector3f();
    private static final Vector3f VECTOR3F_2 = new Vector3f();
    private static final Vector3f VECTOR3F_3 = new Vector3f();

    private EmoteTiming() {
    }

    public static float bearRear(float stampedTime) {
        float f = stampedTime % 6.4F;
        float f1 = 0.0F;

        for (float f2 : FLOAT_VALUES) {
            float f3 = (f - f2) / 1.0F;
            if (f3 > 0.0F && f3 < 1.0F) {
                f1 = Math.max(f1, smoothStep(f3 / 0.3F) * (1.0F - smoothStep((f3 - 0.75F) / 0.25F)));
            }
        }

        return f1;
    }

    public static float tntFlash(float stampedTime) {
        float f = stampedTime % 6.0F;
        return f < 1.2F && MathHelper.sin((double)(f * (8.0F + f * 14.0F))) > 0.3F ? 0.45F : 0.0F;
    }

    public static boolean tntVisible(float stampedTime) {
        return stampedTime % 6.0F < 2.6F;
    }

    public static float pigStride(float stampedTime) {
        return stampedTime % 5.0F * 14.0F;
    }

    public static float bearStride(float stampedTime) {
        return stampedTime % 6.4F * 7.0F;
    }

    public static float guitarLift(float stampedTime) {
        return fadeMiddle(stampedTime % 4.4F) * 0.3F;
    }

    public static float horseNod(float stampedTime) {
        return MathHelper.sin((double)(stampedTime % 4.8F * 9.0F * 2.0F)) * 0.12F;
    }

    public static float pigRunning(float stampedTime) {
        return fadeInOut(rideProgress(stampedTime % 5.0F));
    }

    private static float applyCircularWalk(EmotePose emotePose, float var1, float var2, float var3, float var4) {
        float f = (float) (Math.PI * 2) * var2 * smoothStep(var1);
        float f1 = smoothStep(var1 / 0.15F) * (1.0F - smoothStep((var1 - 0.85F) / 0.15F));
        float f2 = fadeInOut(var1);
        emotePose.rootX = MathHelper.sin((double)f) * var3 * f1;
        emotePose.rootZ = -MathHelper.sin((double)(2.0F * f)) * 0.5F * var4 * f1;
        float f3 = MathHelper.cos((double)f) * var3;
        float f4 = -MathHelper.cos((double)(2.0F * f)) * var4;
        emotePose.rootYaw = (float)Math.atan2((double)(-f3), (double)(-f4)) * f2;
        return f2;
    }

    private static float tntHeight(float var0) {
        if (var0 < 1.2F || var0 >= 4.6F) {
            return 0.0F;
        } else if (var0 < 2.6F) {
            float f1 = (var0 - 1.2F) / 1.3999999F;
            return 64.0F * f1 * f1;
        } else if (var0 < 3.0F) {
            return 64.0F + 6.0F * MathHelper.sin((double)((var0 - 2.6F) / 0.4000001F * (float) Math.PI * 0.5F));
        } else {
            float f = (var0 - 3.0F) / 1.5999999F;
            return 70.0F * (1.0F - f * f);
        }
    }

    public static void pigRacer(EmotePose emotePose, float stampedTime) {
        float f = stampedTime % 5.0F;
        float f1 = smoothStep(f / 0.3F);
        float f2 = applyCircularTurn(emotePose, rideProgress(f), 3.0F, 30.0F);
        emotePose.rootUp = 2.5F + Math.abs(MathHelper.sin((double)(f * 14.0F))) * 1.2F * f2;
        emotePose.rootPitch = 0.15F * f2;
        emotePose.legs(-1.0F * f1, 0.5F * f1, -1.0F * f1, -0.5F * f1);
        emotePose.arms(
            -1.5F * f1, 0.0F, 0.0F, MathHelper.lerp(f2, -0.6F, -2.7F) * f1, 0.0F, (-0.3F + MathHelper.sin((double)(f * 12.0F)) * 0.4F) * f2
        );
        emotePose.head(-0.1F, 0.3F * f2, 0.0F);
    }

    public static void akSpray(EmotePose emotePose, float stampedTime) {
        float f = smoothStep(stampedTime % 3.2F / 0.25F);
        float sin = Math.max(0.0F, MathHelper.sin((double)(stampedTime * 32.0F)));
        float f2 = MathHelper.sin((double)(stampedTime * 2.6F)) * 0.35F;
        emotePose.arms(-1.55F * f - sin * 0.12F, -0.22F + f2, 0.05F, -1.35F * f - sin * 0.1F, 0.58F + f2, -0.05F);
        emotePose.bodyYaw = f2 * 0.8F;
        emotePose.bodyPitch = 0.08F - sin * 0.04F;
        emotePose.head(0.06F - sin * 0.06F, f2 * 0.6F, -0.1F);
        emotePose.legs(-0.22F, 0.12F, 0.18F, -0.12F);
    }

    private static float fadeMiddle(float var0) {
        return smoothStep((var0 - 2.2F) / 0.3F) * (1.0F - smoothStep((var0 - 4.0F) / 0.3F));
    }

    private static float clamp01(float var0) {
        return MathHelper.clamp(var0, 0.0F, 1.0F);
    }

    public static void hobbyHorse(EmotePose emotePose, float stampedTime) {
        float f = stampedTime % 4.8F;
        float f1 = smoothStep(f / 0.3F);
        float f2 = applyCircularTurn(emotePose, clamp01((f - 0.3F) / 4.2F), 2.0F, 26.0F);
        float f3 = f * 9.0F;
        float f4 = MathHelper.lerp(f2, 0.35F, 1.0F) * f1;
        emotePose.rootUp = Math.abs(MathHelper.sin((double)f3)) * 3.0F * f4;
        emotePose.rootPitch = 0.12F * f2;
        emotePose.legs(MathHelper.sin((double)f3) * 0.9F * f4 - 0.2F * f1, 0.0F, MathHelper.sin((double)(f3 + 0.9F)) * 0.9F * f4 - 0.2F * f1, 0.0F);
        emotePose.arms(-0.5F * f1, -0.25F * f1, 0.1F * f1, -2.7F * f1, 0.0F, (-0.3F + MathHelper.sin((double)(f * 7.0F)) * 0.35F) * f1);
        emotePose.head(MathHelper.sin((double)(f3 * 2.0F)) * 0.08F - 0.05F, 0.25F * f2, 0.0F);
        emotePose.bodyPitch = 0.08F * f4;
    }

    private static Vec3d toWorldPosition(EmotePose emotePose, PlayerEntity player, float var2, float var3, float var4) {
        Vector3f vector3f = VECTOR3F_3.set(var2, var3, var4).rotateX(emotePose.rootPitch).rotateY(emotePose.rootYaw).add(emotePose.rootX, -emotePose.rootUp, emotePose.rootZ);
        vector3f.set(-vector3f.x / 16.0F, 1.501F - vector3f.y / 16.0F, vector3f.z / 16.0F).rotateY((180.0F - player.bodyYaw) * (float) (Math.PI / 180.0));
        return player.getEntityPos().add((double)vector3f.x, (double)vector3f.y, (double)vector3f.z);
    }

    private static float fadeInOut(float var0) {
        return smoothStep(var0 / 0.1F) * (1.0F - smoothStep((var0 - 0.9F) / 0.1F));
    }

    private static float applyCircularTurn(EmotePose emotePose, float var1, float var2, float var3) {
        float f = (float) (Math.PI * 2) * var2 * smoothStep(var1);
        float f1 = var3 * smoothStep(var1 / 0.15F) * (1.0F - smoothStep((var1 - 0.85F) / 0.15F));
        float f2 = fadeInOut(var1);
        emotePose.rootX = MathHelper.sin((double)f) * f1;
        emotePose.rootZ = -MathHelper.cos((double)f) * f1;
        emotePose.rootYaw = MathHelper.wrapDegrees((float)Math.toDegrees((double)(-f - (float) (Math.PI / 2)))) * (float) (Math.PI / 180.0) * f2;
        return f2;
    }

    public static void guitarSolo(EmotePose emotePose, float stampedTime) {
        float f = stampedTime % 4.4F;
        float f1 = f * 130.0F / 60.0F;
        float sin = Math.abs(MathHelper.sin((double)((float) Math.PI * f1)));
        float f3 = fadeMiddle(f);
        emotePose.rootUp = -sin * 0.8F;
        emotePose.legs(-0.15F * sin, 0.12F + 0.15F * f3, 0.1F * sin, -0.12F - 0.15F * f3);
        emotePose.arms(-0.75F + MathHelper.sin((double)((float) (Math.PI * 2) * f1 * 2.0F)) * 0.22F, -0.5F, 0.0F, -1.35F - 0.3F * f3, -0.66F, 0.0F);
        emotePose.head(0.12F + sin * 0.35F * (1.0F - f3) - 0.35F * f3, 0.0F, MathHelper.sin((double)((float) Math.PI * f1)) * 0.1F * f3);
        emotePose.rootPitch = -0.22F * f3;
        pivotRoot(emotePose, 24.0F, 0.0F);
    }

    private static float smoothStep(float var0) {
        float f = clamp01(var0);
        return f * f * (3.0F - 2.0F * f);
    }

    private static float walkProgress(float stampedTime) {
        return clamp01((stampedTime - 0.4F) / 4.4F);
    }

    public static void tntRocket(EmotePose emotePose, float stampedTime) {
        float f = stampedTime % 6.0F;
        float f1 = smoothStep(f / 0.3F);
        float f2 = f1 * (1.0F - smoothStep((f - 2.6F) / 0.15F));
        float f3 = smoothStep((f - 1.2F) / 0.2F) * (1.0F - smoothStep((f - 2.6F) / 0.15F));
        float f4 = smoothStep((f - 2.6F) / 0.15F) * (1.0F - smoothStep((f - 4.6F) / 0.15F));
        float f5 = smoothStep((f - 4.6F) / 0.1F) * (1.0F - smoothStep((f - 4.6F - 0.5F) / 0.6F));
        float halfSin = MathHelper.sin((double)(f * 20.0F)) * 0.5F;
        float f7 = MathHelper.sin((double)(f * 18.0F)) * 0.7F;
        emotePose.rootUp = tntHeight(f) - 10.0F * f5;
        emotePose.rootX = f < 1.2F ? MathHelper.sin((double)(f * 60.0F)) * 0.6F * smoothStep(f / 1.2F) : 0.0F;
        emotePose.rootYaw = (float) (Math.PI * 6) * smoothStep((f - 1.2F) / 3.3999999F);
        float rightArmPitch = MathHelper.lerp(f5, MathHelper.lerp(f4, MathHelper.lerp(f3, -0.6F, -2.9F) * f2, -2.6F + halfSin), -0.4F);
        float rightArmRoll = MathHelper.lerp(f5, MathHelper.lerp(f4, MathHelper.lerp(f3, 0.35F, 0.2F) * f2, 0.6F + halfSin * 0.6F), 1.2F);
        float leftArmPitch = MathHelper.lerp(f5, MathHelper.lerp(f4, -0.6F * f2, -2.6F - halfSin), -0.4F);
        float leftArmRoll = MathHelper.lerp(f5, MathHelper.lerp(f4, -0.35F * f2, -0.6F + halfSin * 0.6F), -1.2F);
        emotePose.arms(rightArmPitch, 0.0F, rightArmRoll, leftArmPitch, 0.0F, leftArmRoll);
        emotePose.legs(
            MathHelper.lerp(f5, MathHelper.lerp(f4, -0.35F * f2, f7), -1.4F),
            MathHelper.lerp(f4, 0.6F * f2, 0.25F),
            MathHelper.lerp(f5, MathHelper.lerp(f4, -0.35F * f2, -f7), -1.4F),
            MathHelper.lerp(f4, -0.6F * f2, -0.25F)
        );
        emotePose.head(-0.2F * f3 - 0.3F * f4, MathHelper.sin((double)(f * 25.0F)) * 0.3F * f4, 0.0F);
        emotePose.bodyPitch = 0.3F * f5;
    }

    private static void pivotRoot(EmotePose emotePose, float var1, float var2) {
        VECTOR3F.set(0.0F, var1, var2);
        VECTOR3F_2.set(VECTOR3F).rotateX(emotePose.rootPitch);
        VECTOR3F.sub(VECTOR3F_2).rotateY(emotePose.rootYaw);
        emotePose.rootX = emotePose.rootX + VECTOR3F.x;
        emotePose.rootUp = emotePose.rootUp - VECTOR3F.y;
        emotePose.rootZ = emotePose.rootZ + VECTOR3F.z;
    }

    public static void bearRide(EmotePose emotePose, float stampedTime) {
        float elapsedSeconds = stampedTime % 6.4F;
        float f1 = smoothStep(elapsedSeconds / 0.4F);
        float f2 = applyCircularTurn(emotePose, walkProgress(elapsedSeconds), 1.0F, 22.0F);
        float f3 = bearRear(elapsedSeconds);
        emotePose.rootUp = 7.0F + Math.abs(MathHelper.sin((double)(elapsedSeconds * 7.0F))) * 0.8F * f2;
        emotePose.rootPitch = -0.6F * f3;
        pivotRoot(emotePose, 31.0F, 10.0F);
        emotePose.legs(-0.9F * f1, 0.55F * f1, -0.9F * f1, -0.55F * f1);
        emotePose.arms(-2.9F * f1, MathHelper.sin((double)(elapsedSeconds * 10.0F)) * 0.6F * f1, 0.3F * f1, -0.7F * f1, 0.3F * f1, 0.0F);
        emotePose.head(0.05F - 0.2F * f3, MathHelper.sin((double)(elapsedSeconds * 1.7F)) * 0.3F, 0.0F);
        emotePose.bodyPitch = 0.3F * f3;
    }

    private static void spawnParticle(ClientWorld world, ParticleEffect particleEffect, Vec3d vec, Random random, float var4, float var5) {
        world.addParticleClient(
            particleEffect,
            vec.x + random.nextGaussian() * (double)var4,
            vec.y + random.nextGaussian() * (double)var4,
            vec.z + random.nextGaussian() * (double)var4,
            random.nextGaussian() * (double)var5,
            Math.abs(random.nextGaussian()) * (double)var5,
            random.nextGaussian() * (double)var5
        );
    }

    private static boolean crossed(float var0, float var1, float var2) {
        return var0 < var2 && var1 >= var2;
    }

    private static float rideProgress(float var0) {
        return clamp01((var0 - 0.4F) / 4.2F);
    }

    public static float bearWalking(float stampedTime) {
        return fadeInOut(walkProgress(stampedTime % 6.4F));
    }

    public static void magicCarpet(EmotePose emotePose, float stampedTime) {
        float f = stampedTime % 7.0F;
        float f1 = smoothStep(f / 0.4F);
        float f2 = applyCircularWalk(emotePose, clamp01((f - 0.9F) / 5.2F), 2.0F, 44.0F, 36.0F);
        float f3 = smoothStep((f - 0.4F) / 0.9F) * (1.0F - smoothStep((f - 6.1F) / 0.8F));
        emotePose.rootUp = (16.0F + MathHelper.sin((double)(f * 2.5F)) * 2.0F) * f3;
        emotePose.legs(-1.45F * f1, 0.1F * f1, -1.45F * f1, -0.1F * f1);
        emotePose.rightLegYaw = -0.7F * f1;
        emotePose.leftLegYaw = 0.7F * f1;
        emotePose.arms(
            MathHelper.lerp(f2, -0.5F, -2.6F) * f1,
            0.2F * f1 * (1.0F - f2),
            (0.4F + MathHelper.sin((double)(f * 8.0F)) * 0.3F) * f2,
            -0.5F * f1,
            -0.2F * f1,
            0.0F
        );
        emotePose.head(-0.05F, MathHelper.sin((double)(f * 1.5F)) * 0.4F, 0.0F);
        emotePose.bodyPitch = 0.05F * f1;
    }

    public static void moneySpread(EmotePose emotePose, float stampedTime) {
        float f = stampedTime % 4.0F;
        float f1 = smoothStep(f / 0.35F);
        float sin = MathHelper.sin((double)(stampedTime * 9.5F));
        float sin2 = Math.abs(MathHelper.sin((double)(stampedTime * 4.8F)));
        emotePose.rootUp = sin2 * 1.1F;
        emotePose.arms(-1.25F * f1 + sin * 0.18F, -0.35F + sin * 0.2F, 0.25F, -1.35F * f1 - sin * 0.22F, 0.35F - sin * 0.25F, -0.25F);
        emotePose.bodyPitch = 0.06F;
        emotePose.bodyYaw = sin * 0.14F;
        emotePose.head(0.2F, sin * 0.18F, -sin * 0.08F);
        emotePose.legs(-0.08F * sin2, 0.05F, 0.08F * sin2, -0.05F);
    }

    public static void witchFlight(EmotePose emotePose, float stampedTime) {
        float f = stampedTime % 5.0F;
        float f1 = smoothStep(f / 0.35F);
        float f2 = applyCircularTurn(emotePose, clamp01((f - 0.5F) / 3.6F), 5.0F, 40.0F);
        float f3 = smoothStep((f - 4.0F) / 0.8F);
        emotePose.rootUp = 20.0F * smoothStep(f / 0.7F) * (1.0F - f3) + MathHelper.sin((double)(f * 6.0F)) * 3.0F * f2;
        emotePose.rootPitch = 0.3F * f2;
        emotePose.legs(-1.41F * f1, 0.07F * f1, -1.41F * f1, -0.07F * f1);
        emotePose.rightLegYaw = 0.31F * f1;
        emotePose.leftLegYaw = -0.31F * f1;
        emotePose.rightArmPitch = -0.9F * f1;
        emotePose.rightArmYaw = -0.3F * f1;
        emotePose.leftArmPitch = MathHelper.lerp(f2, -0.9F, -2.8F) * f1;
        emotePose.leftArmYaw = 0.3F * f1 * (1.0F - f2);
        emotePose.leftArmRoll = (-0.25F + MathHelper.sin((double)(f * 14.0F)) * 0.3F) * f2;
        emotePose.head(-0.15F * f1, 0.35F * f2, 0.0F);
        emotePose.bodyPitch = 0.15F * f1;
    }

    public static void maybachBounce(EmotePose emotePose, float stampedTime) {
        float f = stampedTime * 6.0F;
        float sin = Math.abs(MathHelper.sin((double)f));
        float sin2 = MathHelper.sin((double)(f * 0.5F));
        emotePose.rootUp = 1.5F + sin * 1.8F;
        emotePose.arms(-0.9F, -0.2F + sin2 * 0.15F, 0.25F, -0.9F, 0.2F + sin2 * 0.15F, -0.25F);
        emotePose.bodyPitch = 0.12F - sin * 0.08F;
        emotePose.bodyRoll = sin2 * 0.12F;
        emotePose.head(sin * 0.18F, sin2 * 0.25F, -sin2 * 0.08F);
        emotePose.legs(-1.35F, 0.25F, -1.35F, -0.25F);
    }

    public static void spawnParticles(EmoteProp prop, EmotePose emotePose, float elapsedSeconds, float elapsedSeconds2, PlayerEntity player, ClientWorld world) {
        Random random = world.random;
        switch (prop) {
            case BROOM:
                Vec3d vec = toWorldPosition(emotePose, player, 0.0F, 11.5F, 24.0F);

                for (int k = 0; k < 3; k++) {
                    spawnParticle(world, ParticleTypes.WITCH, vec, random, 0.15F, 0.0F);
                }

                spawnParticle(world, ParticleTypes.REVERSE_PORTAL, vec, random, 0.1F, 0.02F);
                spawnParticle(world, ParticleTypes.WITCH, toWorldPosition(emotePose, player, 0.0F, 11.5F, -22.0F), random, 0.05F, 0.0F);
                break;
            case HOBBY_HORSE:
                if (random.nextInt(6) == 0) {
                    spawnParticle(world, ParticleTypes.HEART, toWorldPosition(emotePose, player, 0.0F, -12.0F, 0.0F), random, 0.2F, 0.0F);
                }
                break;
            case BEAR:
                spawnParticle(world, ParticleTypes.SNOWFLAKE, toWorldPosition(emotePose, player, 0.0F, 15.0F, 0.0F), random, 0.8F, 0.01F);
                if (bearRear(elapsedSeconds2) > 0.3F && bearRear(elapsedSeconds) <= 0.3F) {
                    Vec3d vec2 = toWorldPosition(emotePose, player, 0.0F, 31.0F, -12.0F);

                    for (int j = 0; j < 12; j++) {
                        spawnParticle(world, ParticleTypes.POOF, vec2, random, 0.4F, 0.08F);
                    }
                }
                break;
            case TNT:
                float f1 = elapsedSeconds % 6.0F;
                float f2 = elapsedSeconds2 % 6.0F;
                if (f1 < 1.2F) {
                    spawnParticle(world, ParticleTypes.SMOKE, toWorldPosition(emotePose, player, 0.0F, 13.0F, -5.0F), random, 0.05F, 0.02F);
                } else if (f1 < 2.6F) {
                    Vec3d vec2 = toWorldPosition(emotePose, player, 0.0F, 23.0F, 0.0F);

                    for (int i = 0; i < 3; i++) {
                        spawnParticle(world, ParticleTypes.FLAME, vec2, random, 0.2F, 0.05F);
                    }

                    spawnParticle(world, ParticleTypes.LARGE_SMOKE, vec2, random, 0.25F, 0.02F);
                }

                if (crossed(f2, f1, 2.6F)) {
                    Vec3d vec2 = toWorldPosition(emotePose, player, 0.0F, 18.0F, 0.0F);

                    for (int l = 0; l < 3; l++) {
                        spawnParticle(world, ParticleTypes.EXPLOSION, vec2, random, 0.5F, 0.0F);
                    }

                    for (int i1 = 0; i1 < 24; i1++) {
                        spawnParticle(world, ParticleTypes.FIREWORK, vec2, random, 0.2F, 0.3F);
                    }
                }

                if (crossed(f2, f1, 4.6F)) {
                    Vec3d vec2 = toWorldPosition(emotePose, player, 0.0F, 24.0F, 0.0F);

                    for (int j1 = 0; j1 < 10; j1++) {
                        spawnParticle(world, ParticleTypes.POOF, vec2, random, 0.4F, 0.06F);
                    }
                }
                break;
            case CARPET:
                if (emotePose.rootUp > 2.0F) {
                    spawnParticle(
                        world,
                        ParticleTypes.END_ROD,
                        toWorldPosition(emotePose, player, random.nextFloat() * 16.0F - 8.0F, 14.5F, random.nextFloat() * 24.0F - 12.0F),
                        random,
                        0.05F,
                        0.01F
                    );
                    spawnParticle(world, ParticleTypes.ENCHANT, toWorldPosition(emotePose, player, 0.0F, 13.5F, 0.0F), random, 0.6F, 0.0F);
                }
                break;
            case GUITAR:
                if (random.nextInt(3) == 0) {
                    Vec3d vec2 = toWorldPosition(emotePose, player, 0.0F, 7.0F, -6.2F);
                    world.addParticleClient(
                        ParticleTypes.NOTE,
                        vec2.x + random.nextGaussian() * 0.3F,
                        vec2.y,
                        vec2.z + random.nextGaussian() * 0.3F,
                        (double)random.nextInt(25) / 24.0,
                        0.0,
                        0.0
                    );
                }

                if (fadeMiddle(elapsedSeconds % 4.4F) > 0.5F) {
                    spawnParticle(world, ParticleTypes.CRIT, toWorldPosition(emotePose, player, 0.0F, 11.0F, -6.2F), random, 0.3F, 0.15F);
                }
                break;
            case PIG:
                if (pigRunning(elapsedSeconds) > 0.5F && random.nextInt(3) == 0) {
                    spawnParticle(world, ParticleTypes.CLOUD, toWorldPosition(emotePose, player, 0.0F, 26.5F, 6.0F), random, 0.2F, 0.01F);
                }
                break;
            case CASH:
                if (random.nextInt(2) == 0) {
                    Vec3d vec2 = toWorldPosition(emotePose, player, (random.nextFloat() - 0.5F) * 6.0F, 6.0F, -8.0F);
                    spawnParticle(world, ParticleTypes.HAPPY_VILLAGER, vec2, random, 0.22F, 0.05F);
                    spawnParticle(world, ParticleTypes.END_ROD, vec2, random, 0.18F, 0.03F);
                }
                break;
            case AK47:
                float f = elapsedSeconds * 10.0F % 1.0F;
                if (f < 0.35F) {
                    Vec3d vec2 = toWorldPosition(emotePose, player, -5.0F, 5.0F, -20.0F);
                    spawnParticle(world, ParticleTypes.FLAME, vec2, random, 0.06F, 0.06F);
                    spawnParticle(world, ParticleTypes.SMOKE, vec2, random, 0.1F, 0.04F);
                }
                break;
            case MAYBACH:
                if (random.nextInt(3) == 0) {
                    Vec3d vec2 = toWorldPosition(emotePose, player, random.nextBoolean() ? -7.0F : 7.0F, 22.0F, 20.0F);
                    spawnParticle(world, ParticleTypes.CLOUD, vec2, random, 0.12F, 0.03F);
                    spawnParticle(world, ParticleTypes.WAX_ON, toWorldPosition(emotePose, player, 0.0F, 18.0F, 0.0F), random, 0.8F, 0.02F);
                }
            case NONE:
        }
    }
}
