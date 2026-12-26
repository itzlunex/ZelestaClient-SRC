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

    public static float bearRear(float var0) {
        float f = var0 % 6.4F;
        float f1 = 0.0F;

        for (float f2 : FLOAT_VALUES) {
            float f3 = (f - f2) / 1.0F;
            if (f3 > 0.0F && f3 < 1.0F) {
                f1 = Math.max(f1, priv_nlm(f3 / 0.3F) * (1.0F - priv_nlm((f3 - 0.75F) / 0.25F)));
            }
        }

        return f1;
    }

    public static float tntFlash(float var0) {
        float f = var0 % 6.0F;
        return f < 1.2F && MathHelper.sin((double)(f * (8.0F + f * 14.0F))) > 0.3F ? 0.45F : 0.0F;
    }

    public static boolean tntVisible(float var0) {
        return var0 % 6.0F < 2.6F;
    }

    public static float pigStride(float var0) {
        return var0 % 5.0F * 14.0F;
    }

    public static float bearStride(float var0) {
        return var0 % 6.4F * 7.0F;
    }

    public static float guitarLift(float var0) {
        return priv_olm(var0 % 4.4F) * 0.3F;
    }

    public static float horseNod(float var0) {
        return MathHelper.sin((double)(var0 % 4.8F * 9.0F * 2.0F)) * 0.12F;
    }

    public static float pigRunning(float var0) {
        return priv_wlm(priv_vlm(var0 % 5.0F));
    }

    private static float priv_flm(EmotePose var0, float var1, float var2, float var3, float var4) {
        float f = (float) (Math.PI * 2) * var2 * priv_nlm(var1);
        float f1 = priv_nlm(var1 / 0.15F) * (1.0F - priv_nlm((var1 - 0.85F) / 0.15F));
        float f2 = priv_wlm(var1);
        var0.rootX = MathHelper.sin((double)f) * var3 * f1;
        var0.rootZ = -MathHelper.sin((double)(2.0F * f)) * 0.5F * var4 * f1;
        float f3 = MathHelper.cos((double)f) * var3;
        float f4 = -MathHelper.cos((double)(2.0F * f)) * var4;
        var0.rootYaw = (float)Math.atan2((double)(-f3), (double)(-f4)) * f2;
        return f2;
    }

    private static float priv_glm(float var0) {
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

    public static void pigRacer(EmotePose var0, float var1) {
        float f = var1 % 5.0F;
        float f1 = priv_nlm(f / 0.3F);
        float f2 = priv_plm(var0, priv_vlm(f), 3.0F, 30.0F);
        var0.rootUp = 2.5F + Math.abs(MathHelper.sin((double)(f * 14.0F))) * 1.2F * f2;
        var0.rootPitch = 0.15F * f2;
        var0.legs(-1.0F * f1, 0.5F * f1, -1.0F * f1, -0.5F * f1);
        var0.arms(
            -1.5F * f1, 0.0F, 0.0F, MathHelper.lerp(f2, -0.6F, -2.7F) * f1, 0.0F, (-0.3F + MathHelper.sin((double)(f * 12.0F)) * 0.4F) * f2
        );
        var0.head(-0.1F, 0.3F * f2, 0.0F);
    }

    public static void akSpray(EmotePose var0, float var1) {
        float f = priv_nlm(var1 % 3.2F / 0.25F);
        float f1 = Math.max(0.0F, MathHelper.sin((double)(var1 * 32.0F)));
        float f2 = MathHelper.sin((double)(var1 * 2.6F)) * 0.35F;
        var0.arms(-1.55F * f - f1 * 0.12F, -0.22F + f2, 0.05F, -1.35F * f - f1 * 0.1F, 0.58F + f2, -0.05F);
        var0.bodyYaw = f2 * 0.8F;
        var0.bodyPitch = 0.08F - f1 * 0.04F;
        var0.head(0.06F - f1 * 0.06F, f2 * 0.6F, -0.1F);
        var0.legs(-0.22F, 0.12F, 0.18F, -0.12F);
    }

    private static float priv_olm(float var0) {
        return priv_nlm((var0 - 2.2F) / 0.3F) * (1.0F - priv_nlm((var0 - 4.0F) / 0.3F));
    }

    private static float priv_mlm(float var0) {
        return MathHelper.clamp(var0, 0.0F, 1.0F);
    }

    public static void hobbyHorse(EmotePose var0, float var1) {
        float f = var1 % 4.8F;
        float f1 = priv_nlm(f / 0.3F);
        float f2 = priv_plm(var0, priv_mlm((f - 0.3F) / 4.2F), 2.0F, 26.0F);
        float f3 = f * 9.0F;
        float f4 = MathHelper.lerp(f2, 0.35F, 1.0F) * f1;
        var0.rootUp = Math.abs(MathHelper.sin((double)f3)) * 3.0F * f4;
        var0.rootPitch = 0.12F * f2;
        var0.legs(MathHelper.sin((double)f3) * 0.9F * f4 - 0.2F * f1, 0.0F, MathHelper.sin((double)(f3 + 0.9F)) * 0.9F * f4 - 0.2F * f1, 0.0F);
        var0.arms(-0.5F * f1, -0.25F * f1, 0.1F * f1, -2.7F * f1, 0.0F, (-0.3F + MathHelper.sin((double)(f * 7.0F)) * 0.35F) * f1);
        var0.head(MathHelper.sin((double)(f3 * 2.0F)) * 0.08F - 0.05F, 0.25F * f2, 0.0F);
        var0.bodyPitch = 0.08F * f4;
    }

    private static Vec3d priv_ilm(EmotePose var0, PlayerEntity var1, float var2, float var3, float var4) {
        Vector3f vector3f = VECTOR3F_3.set(var2, var3, var4).rotateX(var0.rootPitch).rotateY(var0.rootYaw).add(var0.rootX, -var0.rootUp, var0.rootZ);
        vector3f.set(-vector3f.x / 16.0F, 1.501F - vector3f.y / 16.0F, vector3f.z / 16.0F).rotateY((180.0F - var1.bodyYaw) * (float) (Math.PI / 180.0));
        return var1.getEntityPos().add((double)vector3f.x, (double)vector3f.y, (double)vector3f.z);
    }

    private static float priv_wlm(float var0) {
        return priv_nlm(var0 / 0.1F) * (1.0F - priv_nlm((var0 - 0.9F) / 0.1F));
    }

    private static float priv_plm(EmotePose var0, float var1, float var2, float var3) {
        float f = (float) (Math.PI * 2) * var2 * priv_nlm(var1);
        float f1 = var3 * priv_nlm(var1 / 0.15F) * (1.0F - priv_nlm((var1 - 0.85F) / 0.15F));
        float f2 = priv_wlm(var1);
        var0.rootX = MathHelper.sin((double)f) * f1;
        var0.rootZ = -MathHelper.cos((double)f) * f1;
        var0.rootYaw = MathHelper.wrapDegrees((float)Math.toDegrees((double)(-f - (float) (Math.PI / 2)))) * (float) (Math.PI / 180.0) * f2;
        return f2;
    }

    public static void guitarSolo(EmotePose var0, float var1) {
        float f = var1 % 4.4F;
        float f1 = f * 130.0F / 60.0F;
        float f2 = Math.abs(MathHelper.sin((double)((float) Math.PI * f1)));
        float f3 = priv_olm(f);
        var0.rootUp = -f2 * 0.8F;
        var0.legs(-0.15F * f2, 0.12F + 0.15F * f3, 0.1F * f2, -0.12F - 0.15F * f3);
        var0.arms(-0.75F + MathHelper.sin((double)((float) (Math.PI * 2) * f1 * 2.0F)) * 0.22F, -0.5F, 0.0F, -1.35F - 0.3F * f3, -0.66F, 0.0F);
        var0.head(0.12F + f2 * 0.35F * (1.0F - f3) - 0.35F * f3, 0.0F, MathHelper.sin((double)((float) Math.PI * f1)) * 0.1F * f3);
        var0.rootPitch = -0.22F * f3;
        priv_llm(var0, 24.0F, 0.0F);
    }

    private static float priv_nlm(float var0) {
        float f = priv_mlm(var0);
        return f * f * (3.0F - 2.0F * f);
    }

    private static float priv_ulm(float var0) {
        return priv_mlm((var0 - 0.4F) / 4.4F);
    }

    public static void tntRocket(EmotePose var0, float var1) {
        float f = var1 % 6.0F;
        float f1 = priv_nlm(f / 0.3F);
        float f2 = f1 * (1.0F - priv_nlm((f - 2.6F) / 0.15F));
        float f3 = priv_nlm((f - 1.2F) / 0.2F) * (1.0F - priv_nlm((f - 2.6F) / 0.15F));
        float f4 = priv_nlm((f - 2.6F) / 0.15F) * (1.0F - priv_nlm((f - 4.6F) / 0.15F));
        float f5 = priv_nlm((f - 4.6F) / 0.1F) * (1.0F - priv_nlm((f - 4.6F - 0.5F) / 0.6F));
        float f6 = MathHelper.sin((double)(f * 20.0F)) * 0.5F;
        float f7 = MathHelper.sin((double)(f * 18.0F)) * 0.7F;
        var0.rootUp = priv_glm(f) - 10.0F * f5;
        var0.rootX = f < 1.2F ? MathHelper.sin((double)(f * 60.0F)) * 0.6F * priv_nlm(f / 1.2F) : 0.0F;
        var0.rootYaw = (float) (Math.PI * 6) * priv_nlm((f - 1.2F) / 3.3999999F);
        float f8 = MathHelper.lerp(f5, MathHelper.lerp(f4, MathHelper.lerp(f3, -0.6F, -2.9F) * f2, -2.6F + f6), -0.4F);
        float f9 = MathHelper.lerp(f5, MathHelper.lerp(f4, MathHelper.lerp(f3, 0.35F, 0.2F) * f2, 0.6F + f6 * 0.6F), 1.2F);
        float f10 = MathHelper.lerp(f5, MathHelper.lerp(f4, -0.6F * f2, -2.6F - f6), -0.4F);
        float f11 = MathHelper.lerp(f5, MathHelper.lerp(f4, -0.35F * f2, -0.6F + f6 * 0.6F), -1.2F);
        var0.arms(f8, 0.0F, f9, f10, 0.0F, f11);
        var0.legs(
            MathHelper.lerp(f5, MathHelper.lerp(f4, -0.35F * f2, f7), -1.4F),
            MathHelper.lerp(f4, 0.6F * f2, 0.25F),
            MathHelper.lerp(f5, MathHelper.lerp(f4, -0.35F * f2, -f7), -1.4F),
            MathHelper.lerp(f4, -0.6F * f2, -0.25F)
        );
        var0.head(-0.2F * f3 - 0.3F * f4, MathHelper.sin((double)(f * 25.0F)) * 0.3F * f4, 0.0F);
        var0.bodyPitch = 0.3F * f5;
    }

    private static void priv_llm(EmotePose var0, float var1, float var2) {
        VECTOR3F.set(0.0F, var1, var2);
        VECTOR3F_2.set(VECTOR3F).rotateX(var0.rootPitch);
        VECTOR3F.sub(VECTOR3F_2).rotateY(var0.rootYaw);
        var0.rootX = var0.rootX + VECTOR3F.x;
        var0.rootUp = var0.rootUp - VECTOR3F.y;
        var0.rootZ = var0.rootZ + VECTOR3F.z;
    }

    public static void bearRide(EmotePose var0, float var1) {
        float f = var1 % 6.4F;
        float f1 = priv_nlm(f / 0.4F);
        float f2 = priv_plm(var0, priv_ulm(f), 1.0F, 22.0F);
        float f3 = bearRear(f);
        var0.rootUp = 7.0F + Math.abs(MathHelper.sin((double)(f * 7.0F))) * 0.8F * f2;
        var0.rootPitch = -0.6F * f3;
        priv_llm(var0, 31.0F, 10.0F);
        var0.legs(-0.9F * f1, 0.55F * f1, -0.9F * f1, -0.55F * f1);
        var0.arms(-2.9F * f1, MathHelper.sin((double)(f * 10.0F)) * 0.6F * f1, 0.3F * f1, -0.7F * f1, 0.3F * f1, 0.0F);
        var0.head(0.05F - 0.2F * f3, MathHelper.sin((double)(f * 1.7F)) * 0.3F, 0.0F);
        var0.bodyPitch = 0.3F * f3;
    }

    private static void priv_elm(ClientWorld var0, ParticleEffect var1, Vec3d var2, Random var3, float var4, float var5) {
        var0.addParticleClient(
            var1,
            var2.x + var3.nextGaussian() * (double)var4,
            var2.y + var3.nextGaussian() * (double)var4,
            var2.z + var3.nextGaussian() * (double)var4,
            var3.nextGaussian() * (double)var5,
            Math.abs(var3.nextGaussian()) * (double)var5,
            var3.nextGaussian() * (double)var5
        );
    }

    private static boolean priv_xlm(float var0, float var1, float var2) {
        return var0 < var2 && var1 >= var2;
    }

    private static float priv_vlm(float var0) {
        return priv_mlm((var0 - 0.4F) / 4.2F);
    }

    public static float bearWalking(float var0) {
        return priv_wlm(priv_ulm(var0 % 6.4F));
    }

    public static void magicCarpet(EmotePose var0, float var1) {
        float f = var1 % 7.0F;
        float f1 = priv_nlm(f / 0.4F);
        float f2 = priv_flm(var0, priv_mlm((f - 0.9F) / 5.2F), 2.0F, 44.0F, 36.0F);
        float f3 = priv_nlm((f - 0.4F) / 0.9F) * (1.0F - priv_nlm((f - 6.1F) / 0.8F));
        var0.rootUp = (16.0F + MathHelper.sin((double)(f * 2.5F)) * 2.0F) * f3;
        var0.legs(-1.45F * f1, 0.1F * f1, -1.45F * f1, -0.1F * f1);
        var0.rightLegYaw = -0.7F * f1;
        var0.leftLegYaw = 0.7F * f1;
        var0.arms(
            MathHelper.lerp(f2, -0.5F, -2.6F) * f1,
            0.2F * f1 * (1.0F - f2),
            (0.4F + MathHelper.sin((double)(f * 8.0F)) * 0.3F) * f2,
            -0.5F * f1,
            -0.2F * f1,
            0.0F
        );
        var0.head(-0.05F, MathHelper.sin((double)(f * 1.5F)) * 0.4F, 0.0F);
        var0.bodyPitch = 0.05F * f1;
    }

    public static void moneySpread(EmotePose var0, float var1) {
        float f = var1 % 4.0F;
        float f1 = priv_nlm(f / 0.35F);
        float f2 = MathHelper.sin((double)(var1 * 9.5F));
        float f3 = Math.abs(MathHelper.sin((double)(var1 * 4.8F)));
        var0.rootUp = f3 * 1.1F;
        var0.arms(-1.25F * f1 + f2 * 0.18F, -0.35F + f2 * 0.2F, 0.25F, -1.35F * f1 - f2 * 0.22F, 0.35F - f2 * 0.25F, -0.25F);
        var0.bodyPitch = 0.06F;
        var0.bodyYaw = f2 * 0.14F;
        var0.head(0.2F, f2 * 0.18F, -f2 * 0.08F);
        var0.legs(-0.08F * f3, 0.05F, 0.08F * f3, -0.05F);
    }

    public static void witchFlight(EmotePose var0, float var1) {
        float f = var1 % 5.0F;
        float f1 = priv_nlm(f / 0.35F);
        float f2 = priv_plm(var0, priv_mlm((f - 0.5F) / 3.6F), 5.0F, 40.0F);
        float f3 = priv_nlm((f - 4.0F) / 0.8F);
        var0.rootUp = 20.0F * priv_nlm(f / 0.7F) * (1.0F - f3) + MathHelper.sin((double)(f * 6.0F)) * 3.0F * f2;
        var0.rootPitch = 0.3F * f2;
        var0.legs(-1.41F * f1, 0.07F * f1, -1.41F * f1, -0.07F * f1);
        var0.rightLegYaw = 0.31F * f1;
        var0.leftLegYaw = -0.31F * f1;
        var0.rightArmPitch = -0.9F * f1;
        var0.rightArmYaw = -0.3F * f1;
        var0.leftArmPitch = MathHelper.lerp(f2, -0.9F, -2.8F) * f1;
        var0.leftArmYaw = 0.3F * f1 * (1.0F - f2);
        var0.leftArmRoll = (-0.25F + MathHelper.sin((double)(f * 14.0F)) * 0.3F) * f2;
        var0.head(-0.15F * f1, 0.35F * f2, 0.0F);
        var0.bodyPitch = 0.15F * f1;
    }

    public static void maybachBounce(EmotePose var0, float var1) {
        float f = var1 * 6.0F;
        float f1 = Math.abs(MathHelper.sin((double)f));
        float f2 = MathHelper.sin((double)(f * 0.5F));
        var0.rootUp = 1.5F + f1 * 1.8F;
        var0.arms(-0.9F, -0.2F + f2 * 0.15F, 0.25F, -0.9F, 0.2F + f2 * 0.15F, -0.25F);
        var0.bodyPitch = 0.12F - f1 * 0.08F;
        var0.bodyRoll = f2 * 0.12F;
        var0.head(f1 * 0.18F, f2 * 0.25F, -f2 * 0.08F);
        var0.legs(-1.35F, 0.25F, -1.35F, -0.25F);
    }

    public static void spawnParticles(EmoteProp var0, EmotePose var1, float var2, float var3, PlayerEntity var4, ClientWorld var5) {
        Random random = var5.random;
        switch (var0) {
            case BROOM:
                Vec3d vec3d6 = priv_ilm(var1, var4, 0.0F, 11.5F, 24.0F);

                for (int k = 0; k < 3; k++) {
                    priv_elm(var5, ParticleTypes.WITCH, vec3d6, random, 0.15F, 0.0F);
                }

                priv_elm(var5, ParticleTypes.REVERSE_PORTAL, vec3d6, random, 0.1F, 0.02F);
                priv_elm(var5, ParticleTypes.WITCH, priv_ilm(var1, var4, 0.0F, 11.5F, -22.0F), random, 0.05F, 0.0F);
                break;
            case HOBBY_HORSE:
                if (random.nextInt(6) == 0) {
                    priv_elm(var5, ParticleTypes.HEART, priv_ilm(var1, var4, 0.0F, -12.0F, 0.0F), random, 0.2F, 0.0F);
                }
                break;
            case BEAR:
                priv_elm(var5, ParticleTypes.SNOWFLAKE, priv_ilm(var1, var4, 0.0F, 15.0F, 0.0F), random, 0.8F, 0.01F);
                if (bearRear(var3) > 0.3F && bearRear(var2) <= 0.3F) {
                    Vec3d vec3d5 = priv_ilm(var1, var4, 0.0F, 31.0F, -12.0F);

                    for (int j = 0; j < 12; j++) {
                        priv_elm(var5, ParticleTypes.POOF, vec3d5, random, 0.4F, 0.08F);
                    }
                }
                break;
            case TNT:
                float f1 = var2 % 6.0F;
                float f2 = var3 % 6.0F;
                if (f1 < 1.2F) {
                    priv_elm(var5, ParticleTypes.SMOKE, priv_ilm(var1, var4, 0.0F, 13.0F, -5.0F), random, 0.05F, 0.02F);
                } else if (f1 < 2.6F) {
                    Vec3d vec3d2 = priv_ilm(var1, var4, 0.0F, 23.0F, 0.0F);

                    for (int i = 0; i < 3; i++) {
                        priv_elm(var5, ParticleTypes.FLAME, vec3d2, random, 0.2F, 0.05F);
                    }

                    priv_elm(var5, ParticleTypes.LARGE_SMOKE, vec3d2, random, 0.25F, 0.02F);
                }

                if (priv_xlm(f2, f1, 2.6F)) {
                    Vec3d vec3d7 = priv_ilm(var1, var4, 0.0F, 18.0F, 0.0F);

                    for (int l = 0; l < 3; l++) {
                        priv_elm(var5, ParticleTypes.EXPLOSION, vec3d7, random, 0.5F, 0.0F);
                    }

                    for (int i1 = 0; i1 < 24; i1++) {
                        priv_elm(var5, ParticleTypes.FIREWORK, vec3d7, random, 0.2F, 0.3F);
                    }
                }

                if (priv_xlm(f2, f1, 4.6F)) {
                    Vec3d vec3d8 = priv_ilm(var1, var4, 0.0F, 24.0F, 0.0F);

                    for (int j1 = 0; j1 < 10; j1++) {
                        priv_elm(var5, ParticleTypes.POOF, vec3d8, random, 0.4F, 0.06F);
                    }
                }
                break;
            case CARPET:
                if (var1.rootUp > 2.0F) {
                    priv_elm(
                        var5,
                        ParticleTypes.END_ROD,
                        priv_ilm(var1, var4, random.nextFloat() * 16.0F - 8.0F, 14.5F, random.nextFloat() * 24.0F - 12.0F),
                        random,
                        0.05F,
                        0.01F
                    );
                    priv_elm(var5, ParticleTypes.ENCHANT, priv_ilm(var1, var4, 0.0F, 13.5F, 0.0F), random, 0.6F, 0.0F);
                }
                break;
            case GUITAR:
                if (random.nextInt(3) == 0) {
                    Vec3d vec3d4 = priv_ilm(var1, var4, 0.0F, 7.0F, -6.2F);
                    var5.addParticleClient(
                        ParticleTypes.NOTE,
                        vec3d4.x + random.nextGaussian() * 0.3F,
                        vec3d4.y,
                        vec3d4.z + random.nextGaussian() * 0.3F,
                        (double)random.nextInt(25) / 24.0,
                        0.0,
                        0.0
                    );
                }

                if (priv_olm(var2 % 4.4F) > 0.5F) {
                    priv_elm(var5, ParticleTypes.CRIT, priv_ilm(var1, var4, 0.0F, 11.0F, -6.2F), random, 0.3F, 0.15F);
                }
                break;
            case PIG:
                if (pigRunning(var2) > 0.5F && random.nextInt(3) == 0) {
                    priv_elm(var5, ParticleTypes.CLOUD, priv_ilm(var1, var4, 0.0F, 26.5F, 6.0F), random, 0.2F, 0.01F);
                }
                break;
            case CASH:
                if (random.nextInt(2) == 0) {
                    Vec3d vec3d3 = priv_ilm(var1, var4, (random.nextFloat() - 0.5F) * 6.0F, 6.0F, -8.0F);
                    priv_elm(var5, ParticleTypes.HAPPY_VILLAGER, vec3d3, random, 0.22F, 0.05F);
                    priv_elm(var5, ParticleTypes.END_ROD, vec3d3, random, 0.18F, 0.03F);
                }
                break;
            case AK47:
                float f = var2 * 10.0F % 1.0F;
                if (f < 0.35F) {
                    Vec3d vec3d1 = priv_ilm(var1, var4, -5.0F, 5.0F, -20.0F);
                    priv_elm(var5, ParticleTypes.FLAME, vec3d1, random, 0.06F, 0.06F);
                    priv_elm(var5, ParticleTypes.SMOKE, vec3d1, random, 0.1F, 0.04F);
                }
                break;
            case MAYBACH:
                if (random.nextInt(3) == 0) {
                    Vec3d vec3d = priv_ilm(var1, var4, random.nextBoolean() ? -7.0F : 7.0F, 22.0F, 20.0F);
                    priv_elm(var5, ParticleTypes.CLOUD, vec3d, random, 0.12F, 0.03F);
                    priv_elm(var5, ParticleTypes.WAX_ON, priv_ilm(var1, var4, 0.0F, 18.0F, 0.0F), random, 0.8F, 0.02F);
                }
            case NONE:
        }
    }
}
