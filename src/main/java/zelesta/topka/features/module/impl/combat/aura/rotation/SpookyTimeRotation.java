package zelesta.topka.features.module.impl.combat.aura.rotation;

import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;

@Environment(EnvType.CLIENT)
public class SpookyTimeRotation implements AuraRotation {
    private static final int INT_VALUE = 6;
    private static final int INT_VALUE_2 = 4;
    private static final float[][] FLOAT_VALUES = new float[][]{
        {0.55F, 0.8F, 25.0F, 42.0F, 0.35F, 0.015F, 0.3F, 0.5F},
        {0.35F, 0.55F, 15.0F, 30.0F, 0.5F, 0.03F, 0.15F, 0.9F},
        {0.7F, 0.95F, 30.0F, 48.0F, 0.25F, 0.01F, 0.45F, 0.35F},
        {0.3F, 0.45F, 14.0F, 26.0F, 0.6F, 0.05F, 0.1F, 1.1F},
        {0.45F, 0.65F, 20.0F, 36.0F, 0.4F, 0.025F, 0.2F, 0.7F}
    };
    private static final float[] FLOAT_VALUES_2 = new float[]{0.2F, 0.2F, 0.2F, 0.15F, 0.25F};
    private static final float[][] FLOAT_VALUES_3 = new float[][]{
        {1.0F, -0.6F, 0.3F, -0.15F},
        {0.7F, 0.5F, -0.8F, -0.2F, 0.4F},
        {1.0F, -1.0F, 0.5F, 0.2F},
        {0.5F, 0.9F, -0.4F, -0.9F, 0.3F, 0.6F},
        {-0.8F, 1.0F, -0.3F, 0.4F}
    };
    private final float[] floatValues = new float[8];
    private final Vec3d[] vec3ds = new Vec3d[6];
    private int intValue;
    private int intValue2;
    private int intValue3 = 4;
    private int intValue4;
    private double doubleValue = 0.78;
    private float floatValue = 0.7F;
    private float floatValue2;
    private float floatValue3;
    private int intValue5;
    private int intValue6;
    private float[] floatValues2 = FLOAT_VALUES_3[0];
    private int intValue7;
    private int intValue8;
    private int intValue9;
    private int id = -1;
    private int intValue11;
    private int intValue12;
    private Vec3d zero = Vec3d.ZERO;
    private Vec3d zero2 = Vec3d.ZERO;
    private Vec3d zero3 = Vec3d.ZERO;
    private int intValue13;
    private float floatValue4;
    private int intValue14;
    private float floatValue5;
    private int intValue15;

    public SpookyTimeRotation() {
        Arrays.fill(this.vec3ds, Vec3d.ZERO);
    }

    @Override
    public void reset() {
        this.floatValue4 = 0.0F;
        this.intValue14 = 0;
        this.intValue15 = 0;
        this.id = -1;
        this.intValue4 = 0;
        this.doubleValue = 0.78;
        this.floatValue = 0.7F;
        this.floatValue2 = 0.0F;
        this.floatValue3 = 0.0F;
        this.intValue5 = 0;
        this.intValue6 = 0;
        this.floatValues2 = FLOAT_VALUES_3[0];
        this.intValue7 = 0;
        this.intValue8 = 0;
        this.intValue9 = 0;
        this.intValue11 = 0;
        this.intValue12 = 0;
        this.zero = Vec3d.ZERO;
        this.zero2 = Vec3d.ZERO;
        this.zero3 = Vec3d.ZERO;
        this.intValue13 = 0;
        this.intValue = 0;
        this.intValue2 = 0;
        Arrays.fill(this.vec3ds, Vec3d.ZERO);
    }

    public static float spookyCurve(float var0, float var1, float var2) {
        float clamped = MathHelper.clamp(var2, 0.0F, 1.0F);
        clamped = clamped * clamped * (3.0F - 2.0F * clamped);
        return MathHelper.lerp(clamped, var0, var1);
    }

    public static float spookySpeed(float var0, float var1, float var2) {
        return MathHelper.lerp(MathHelper.clamp(var0 / 90.0F, 0.0F, 1.0F), var1, var2);
    }

    public static float spookyAngle(float var0, float var1, float var2, float var3) {
        float delta = MathHelper.wrapDegrees(var1 - var0);
        return var0 + MathHelper.clamp(delta * var2, -var3, var3);
    }

    public static float spookyJitter(float var0, float var1, float var2) {
        return var0 + MathHelper.lerp(ThreadLocalRandom.current().nextFloat(), var1, var2);
    }

    private void initialize(ThreadLocalRandom threadLocalRandom) {
        this.reset();
        this.shuffleSpeeds(threadLocalRandom);
        this.doubleValue = threadLocalRandom.nextDouble(0.65, 0.9);
        this.floatValue = (float)threadLocalRandom.nextDouble(0.35, 0.8);
    }

    private void shuffleSpeeds(ThreadLocalRandom threadLocalRandom) {
        float f = threadLocalRandom.nextFloat();
        float f1 = 0.0F;

        for (int i = 0; i < FLOAT_VALUES.length; i++) {
            f1 += FLOAT_VALUES_2[i];
            if (f <= f1) {
                this.intValue3 = i;
                break;
            }
        }

        this.intValue4 = threadLocalRandom.nextInt(80, 160);
        this.intValue = 0;
        this.intValue2 = 0;
    }

    private float nextJitter(float[] var1, float length) {
        float f = this.floatValues2[this.intValue6 % this.floatValues2.length];
        this.intValue6++;
        return f * (0.15F + Math.min(length * 0.02F, 0.35F)) * var1[4];
    }

    public static float spookyDamp(float var0, float var1, float var2) {
        return MathHelper.lerp(MathHelper.clamp(var2, 0.0F, 1.0F), var0, var1);
    }

    public static float spookyStep(float var0, float var1, float var2, float var3) {
        float delta = MathHelper.clamp(var0 * var1, -var2, var2);
        return delta * MathHelper.clamp(var3, 0.0F, 1.0F);
    }

    private void startBurst(ThreadLocalRandom threadLocalRandom, float[] var2) {
        this.intValue = threadLocalRandom.nextInt(3, 7);
        this.intValue2 = 0;
        float f = (float)threadLocalRandom.nextDouble((double)var2[0], (double)var2[1] + 0.15);
        int i = threadLocalRandom.nextFloat() < var2[6] ? threadLocalRandom.nextInt(1, this.intValue - 1) : -1;

        for (int j = 0; j < this.intValue; j++) {
            float sin = (float)Math.sin(((double)j + 0.5) / (double)this.intValue * Math.PI);
            this.floatValues[j] = j == i ? -((float)threadLocalRandom.nextDouble(0.1, 0.28)) : MathHelper.clamp(sin * f, 0.1F, 1.0F);
        }
    }

    @Override
    public void onRotation(AttackAura attackAura, LivingEntity target, Vec3d predictedAimPoint, boolean isOutOfReach) {
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        if (target.getId() != this.id) {
            this.initialize(threadLocalRandom);
            this.id = target.getId();
        }

        if (--this.intValue4 <= 0 || threadLocalRandom.nextFloat() < 0.002F) {
            this.shuffleSpeeds(threadLocalRandom);
        }

        this.doubleValue = MathHelper.clamp(
            this.doubleValue + (threadLocalRandom.nextDouble() - 0.5) * 0.02 + (0.78 - this.doubleValue) * 0.01, 0.55, 1.0
        );
        float yaw = mc.player.getYaw();
        float pitch = mc.player.getPitch();
        float[] afloat = FLOAT_VALUES[this.intValue3];
        float f2 = afloat[7];
        Vec3d targetMotion = attackAura.targetMotion;
        this.vec3ds[this.intValue8] = targetMotion;
        this.intValue8 = (this.intValue8 + 1) % 6;
        this.intValue9 = Math.min(this.intValue9 + 1, 6);
        Vec3d vec = this.intValue9 > 4 ? this.vec3ds[(this.intValue8 - 4 + 6) % 6] : targetMotion;
        double yaw2 = Math.toRadians((double)yaw);
        double d1 = targetMotion.x * Math.cos(yaw2) + targetMotion.z * Math.sin(yaw2);
        int i = d1 > 0.02 ? 1 : (d1 < -0.02 ? -1 : 0);
        boolean flag = this.intValue11 != 0 && i != 0 && i != this.intValue11;
        this.intValue11 = i;
        if (--this.intValue13 <= 0) {
            this.intValue13 = threadLocalRandom.nextInt(50, 110);
            this.zero3 = new Vec3d(
                threadLocalRandom.nextDouble(-0.22, 0.22), threadLocalRandom.nextDouble(-0.3, 0.08), threadLocalRandom.nextDouble(-0.22, 0.22)
            );
        }

        this.zero2 = this.zero2.add(this.zero3.subtract(this.zero2).multiply(0.06));
        Vec3d vec2 = predictedAimPoint.add(this.zero2);
        if (vec.lengthSquared() > 1.0E-6) {
            double clamped = MathHelper.clamp(attackAura.aimEye.distanceTo(target.getBoundingBox().getCenter()) / 3.0, 0.0, 1.0);
            Vec3d vec3 = vec.multiply(clamped * (double)this.floatValue);
            this.zero = this.zero.add(vec3.subtract(this.zero).multiply(0.5));
            vec2 = vec2.add(this.zero);
        } else {
            this.zero = this.zero.multiply(0.5);
        }

        Vec3d vec3 = vec2.subtract(attackAura.aimEye);
        float f3 = (float)Math.toDegrees(Math.atan2(vec3.z, vec3.x)) - 90.0F;
        float f14 = (float)(-Math.toDegrees(Math.atan2(vec3.y * (double)f2, Math.hypot(vec3.x, vec3.z))));
        float f4 = MathHelper.wrapDegrees(f3 - yaw);
        float clamped = MathHelper.clamp(f14 - pitch, -90.0F, 90.0F);
        float length = (float)Math.hypot((double)f4, (double)clamped);
        float clamped2 = 0.0F;
        float clamped3 = 0.0F;
        if (length < 1.5F) {
            this.intValue = 0;
            this.intValue2 = 0;
        }

        if (flag && !isOutOfReach && length > 4.0F && length < 30.0F && this.intValue12 == 0 && threadLocalRandom.nextFloat() < 0.35F) {
            this.intValue12 = threadLocalRandom.nextInt(1, 4);
        }

        if (this.intValue12 > 0 && !isOutOfReach) {
            this.intValue12--;
            if (this.intValue5 > 0) {
                this.intValue5--;
                clamped2 = this.nextJitter(afloat, 10.0F);
                clamped3 = clamped2 * 0.5F;
            }
        } else if (length >= 0.05F) {
            this.intValue12 = 0;
            float f9 = afloat[2] + (afloat[3] - afloat[2]) * threadLocalRandom.nextFloat();
            float f10 = f9 * (float)threadLocalRandom.nextDouble(0.45, 0.65);
            float f11 = f9 * (float)this.doubleValue + (isOutOfReach ? 10.0F : 0.0F);
            float f12 = f10 * (float)this.doubleValue + (isOutOfReach ? 6.0F : 0.0F);
            if (isOutOfReach) {
                clamped2 = MathHelper.clamp(f4 * 0.85F, -f11 * 1.3F, f11 * 1.3F);
                clamped3 = MathHelper.clamp(clamped * 0.85F, -f12 * 1.3F, f12 * 1.3F);
            } else if (length > 6.0F) {
                if (this.intValue2 >= this.intValue) {
                    this.startBurst(threadLocalRandom, afloat);
                }

                float f13 = this.floatValues[this.intValue2++];
                clamped2 = MathHelper.clamp(f4 * f13, -f11, f11);
                clamped3 = MathHelper.clamp(clamped * f13 * (0.6F + f2 * 0.4F), -f12, f12);
            } else if (this.intValue7 > 0) {
                this.intValue7--;
                clamped2 = MathHelper.clamp(f4 * this.floatValue2, -f11, f11);
                clamped3 = MathHelper.clamp(clamped * this.floatValue2 * 0.7F, -f12, f12);
            } else if (threadLocalRandom.nextFloat() < 0.12F + afloat[5]) {
                this.intValue7 = threadLocalRandom.nextInt(1, 4);
                this.floatValue2 = (float)(threadLocalRandom.nextDouble(0.25, 0.6) * this.doubleValue);
                this.floatValue3 = (float)threadLocalRandom.nextDouble(0.2, 0.5);
            }

            if (!isOutOfReach && length > 5.0F && length < 45.0F && threadLocalRandom.nextFloat() < afloat[6]) {
                float f17 = (float)threadLocalRandom.nextDouble(1.12, 1.45);
                clamped2 = MathHelper.clamp(clamped2 * f17, -f11 * 1.2F, f11 * 1.2F);
                clamped3 = MathHelper.clamp(clamped3 * f17, -f12 * 1.2F, f12 * 1.2F);
            }

            if (!isOutOfReach && Math.abs(clamped) < this.floatValue3) {
                clamped3 = 0.0F;
            }

            if (Math.abs(clamped2) > 0.1F && Math.abs(clamped3) > 0.1F) {
                float f18 = Math.abs(clamped2) / Math.abs(clamped3);
                if (f18 > 0.85F && f18 < 1.18F) {
                    clamped2 *= 1.25F;
                }
            }

            if (!isOutOfReach && this.intValue5 > 0) {
                this.intValue5--;
                float f19 = this.nextJitter(afloat, length);
                clamped2 += f19;
                clamped3 += f19 * 0.5F;
            } else if (!isOutOfReach && this.intValue5 == 0 && threadLocalRandom.nextFloat() < afloat[5]) {
                this.intValue5 = threadLocalRandom.nextInt(1, 5);
                this.floatValues2 = FLOAT_VALUES_3[threadLocalRandom.nextInt(FLOAT_VALUES_3.length)];
                this.intValue6 = 0;
            }
        }

        if (!isOutOfReach && this.intValue14 > 0) {
            this.intValue14--;
            clamped2 += this.floatValue4;
            this.floatValue4 *= 0.34F;
        }

        if (this.intValue15 > 0) {
            this.intValue15--;
            clamped2 += (threadLocalRandom.nextFloat() - 0.5F) * this.floatValue5;
            clamped3 += (threadLocalRandom.nextFloat() - 0.5F) * this.floatValue5;
        }

        float aimYaw = yaw + clamped2;
        float clamped4 = MathHelper.clamp(pitch + clamped3, -89.5F, 89.5F);
        if (isOutOfReach && !attackAura.lookHits(aimYaw, clamped4)) {
            aimYaw = attackAura.aimYaw;
            clamped4 = attackAura.aimPitch;
        }

        RotationComponent.update(new Rotation(aimYaw, clamped4), 180.0F, 180.0F, 45.0F, 45.0F, 1, 15, false);
    }

    @Override
    public void onAttack() {
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        this.floatValue5 = 0.15F + threadLocalRandom.nextFloat() * 0.2F;
        this.intValue15 = 3 + threadLocalRandom.nextInt(3);
        this.intValue = 0;
        this.intValue2 = 0;
        if (threadLocalRandom.nextInt(3) != 0) {
            this.floatValue4 = (threadLocalRandom.nextBoolean() ? -1.0F : 1.0F) * (float)threadLocalRandom.nextDouble(22.0, 34.0);
            this.intValue14 = 2;
        }
    }
}
