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
    private int intValue10 = -1;
    private int intValue11;
    private int intValue12;
    private Vec3d vec3d = Vec3d.ZERO;
    private Vec3d vec3d2 = Vec3d.ZERO;
    private Vec3d vec3d3 = Vec3d.ZERO;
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
        this.intValue10 = -1;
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
        this.vec3d = Vec3d.ZERO;
        this.vec3d2 = Vec3d.ZERO;
        this.vec3d3 = Vec3d.ZERO;
        this.intValue13 = 0;
        this.intValue = 0;
        this.intValue2 = 0;
        Arrays.fill(this.vec3ds, Vec3d.ZERO);
    }

    public static float spookyCurve(float var0, float var1, float var2) {
        float t = MathHelper.clamp(var2, 0.0F, 1.0F);
        t = t * t * (3.0F - 2.0F * t);
        return MathHelper.lerp(t, var0, var1);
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

    private void priv_bbey(ThreadLocalRandom var1) {
        this.reset();
        this.priv_aez(var1);
        this.doubleValue = var1.nextDouble(0.65, 0.9);
        this.floatValue = (float)var1.nextDouble(0.35, 0.8);
    }

    private void priv_aez(ThreadLocalRandom var1) {
        float f = var1.nextFloat();
        float f1 = 0.0F;

        for (int i = 0; i < FLOAT_VALUES.length; i++) {
            f1 += FLOAT_VALUES_2[i];
            if (f <= f1) {
                this.intValue3 = i;
                break;
            }
        }

        this.intValue4 = var1.nextInt(80, 160);
        this.intValue = 0;
        this.intValue2 = 0;
    }

    private float priv_yey(float[] var1, float var2) {
        float f = this.floatValues2[this.intValue6 % this.floatValues2.length];
        this.intValue6++;
        return f * (0.15F + Math.min(var2 * 0.02F, 0.35F)) * var1[4];
    }

    public static float spookyDamp(float var0, float var1, float var2) {
        return MathHelper.lerp(MathHelper.clamp(var2, 0.0F, 1.0F), var0, var1);
    }

    public static float spookyStep(float var0, float var1, float var2, float var3) {
        float delta = MathHelper.clamp(var0 * var1, -var2, var2);
        return delta * MathHelper.clamp(var3, 0.0F, 1.0F);
    }

    private void priv_aaey(ThreadLocalRandom var1, float[] var2) {
        this.intValue = var1.nextInt(3, 7);
        this.intValue2 = 0;
        float f = (float)var1.nextDouble((double)var2[0], (double)var2[1] + 0.15);
        int i = var1.nextFloat() < var2[6] ? var1.nextInt(1, this.intValue - 1) : -1;

        for (int j = 0; j < this.intValue; j++) {
            float f1 = (float)Math.sin(((double)j + 0.5) / (double)this.intValue * Math.PI);
            this.floatValues[j] = j == i ? -((float)var1.nextDouble(0.1, 0.28)) : MathHelper.clamp(f1 * f, 0.1F, 1.0F);
        }
    }

    @Override
    public void onRotation(AttackAura var1, LivingEntity var2, Vec3d var3, boolean var4) {
        ThreadLocalRandom threadlocalrandom = ThreadLocalRandom.current();
        if (var2.getId() != this.intValue10) {
            this.priv_bbey(threadlocalrandom);
            this.intValue10 = var2.getId();
        }

        if (--this.intValue4 <= 0 || threadlocalrandom.nextFloat() < 0.002F) {
            this.priv_aez(threadlocalrandom);
        }

        this.doubleValue = MathHelper.clamp(
            this.doubleValue + (threadlocalrandom.nextDouble() - 0.5) * 0.02 + (0.78 - this.doubleValue) * 0.01, 0.55, 1.0
        );
        float f = mc.player.getYaw();
        float f1 = mc.player.getPitch();
        float[] afloat = FLOAT_VALUES[this.intValue3];
        float f2 = afloat[7];
        Vec3d vec3dx = var1.targetMotion;
        this.vec3ds[this.intValue8] = vec3dx;
        this.intValue8 = (this.intValue8 + 1) % 6;
        this.intValue9 = Math.min(this.intValue9 + 1, 6);
        Vec3d vec3d1 = this.intValue9 > 4 ? this.vec3ds[(this.intValue8 - 4 + 6) % 6] : vec3dx;
        double d0 = Math.toRadians((double)f);
        double d1 = vec3dx.x * Math.cos(d0) + vec3dx.z * Math.sin(d0);
        int i = d1 > 0.02 ? 1 : (d1 < -0.02 ? -1 : 0);
        boolean flag = this.intValue11 != 0 && i != 0 && i != this.intValue11;
        this.intValue11 = i;
        if (--this.intValue13 <= 0) {
            this.intValue13 = threadlocalrandom.nextInt(50, 110);
            this.vec3d3 = new Vec3d(
                threadlocalrandom.nextDouble(-0.22, 0.22), threadlocalrandom.nextDouble(-0.3, 0.08), threadlocalrandom.nextDouble(-0.22, 0.22)
            );
        }

        this.vec3d2 = this.vec3d2.add(this.vec3d3.subtract(this.vec3d2).multiply(0.06));
        Vec3d vec3d2x = var3.add(this.vec3d2);
        if (vec3d1.lengthSquared() > 1.0E-6) {
            double d2 = MathHelper.clamp(var1.aimEye.distanceTo(var2.getBoundingBox().getCenter()) / 3.0, 0.0, 1.0);
            Vec3d vec3d3x = vec3d1.multiply(d2 * (double)this.floatValue);
            this.vec3d = this.vec3d.add(vec3d3x.subtract(this.vec3d).multiply(0.5));
            vec3d2x = vec3d2x.add(this.vec3d);
        } else {
            this.vec3d = this.vec3d.multiply(0.5);
        }

        Vec3d vec3d4 = vec3d2x.subtract(var1.aimEye);
        float f3 = (float)Math.toDegrees(Math.atan2(vec3d4.z, vec3d4.x)) - 90.0F;
        float f14 = (float)(-Math.toDegrees(Math.atan2(vec3d4.y * (double)f2, Math.hypot(vec3d4.x, vec3d4.z))));
        float f4 = MathHelper.wrapDegrees(f3 - f);
        float f5 = MathHelper.clamp(f14 - f1, -90.0F, 90.0F);
        float f6 = (float)Math.hypot((double)f4, (double)f5);
        float f7 = 0.0F;
        float f8 = 0.0F;
        if (f6 < 1.5F) {
            this.intValue = 0;
            this.intValue2 = 0;
        }

        if (flag && !var4 && f6 > 4.0F && f6 < 30.0F && this.intValue12 == 0 && threadlocalrandom.nextFloat() < 0.35F) {
            this.intValue12 = threadlocalrandom.nextInt(1, 4);
        }

        if (this.intValue12 > 0 && !var4) {
            this.intValue12--;
            if (this.intValue5 > 0) {
                this.intValue5--;
                f7 = this.priv_yey(afloat, 10.0F);
                f8 = f7 * 0.5F;
            }
        } else if (f6 >= 0.05F) {
            this.intValue12 = 0;
            float f9 = afloat[2] + (afloat[3] - afloat[2]) * threadlocalrandom.nextFloat();
            float f10 = f9 * (float)threadlocalrandom.nextDouble(0.45, 0.65);
            float f11 = f9 * (float)this.doubleValue + (var4 ? 10.0F : 0.0F);
            float f12 = f10 * (float)this.doubleValue + (var4 ? 6.0F : 0.0F);
            if (var4) {
                f7 = MathHelper.clamp(f4 * 0.85F, -f11 * 1.3F, f11 * 1.3F);
                f8 = MathHelper.clamp(f5 * 0.85F, -f12 * 1.3F, f12 * 1.3F);
            } else if (f6 > 6.0F) {
                if (this.intValue2 >= this.intValue) {
                    this.priv_aaey(threadlocalrandom, afloat);
                }

                float f13 = this.floatValues[this.intValue2++];
                f7 = MathHelper.clamp(f4 * f13, -f11, f11);
                f8 = MathHelper.clamp(f5 * f13 * (0.6F + f2 * 0.4F), -f12, f12);
            } else if (this.intValue7 > 0) {
                this.intValue7--;
                f7 = MathHelper.clamp(f4 * this.floatValue2, -f11, f11);
                f8 = MathHelper.clamp(f5 * this.floatValue2 * 0.7F, -f12, f12);
            } else if (threadlocalrandom.nextFloat() < 0.12F + afloat[5]) {
                this.intValue7 = threadlocalrandom.nextInt(1, 4);
                this.floatValue2 = (float)(threadlocalrandom.nextDouble(0.25, 0.6) * this.doubleValue);
                this.floatValue3 = (float)threadlocalrandom.nextDouble(0.2, 0.5);
            }

            if (!var4 && f6 > 5.0F && f6 < 45.0F && threadlocalrandom.nextFloat() < afloat[6]) {
                float f17 = (float)threadlocalrandom.nextDouble(1.12, 1.45);
                f7 = MathHelper.clamp(f7 * f17, -f11 * 1.2F, f11 * 1.2F);
                f8 = MathHelper.clamp(f8 * f17, -f12 * 1.2F, f12 * 1.2F);
            }

            if (!var4 && Math.abs(f5) < this.floatValue3) {
                f8 = 0.0F;
            }

            if (Math.abs(f7) > 0.1F && Math.abs(f8) > 0.1F) {
                float f18 = Math.abs(f7) / Math.abs(f8);
                if (f18 > 0.85F && f18 < 1.18F) {
                    f7 *= 1.25F;
                }
            }

            if (!var4 && this.intValue5 > 0) {
                this.intValue5--;
                float f19 = this.priv_yey(afloat, f6);
                f7 += f19;
                f8 += f19 * 0.5F;
            } else if (!var4 && this.intValue5 == 0 && threadlocalrandom.nextFloat() < afloat[5]) {
                this.intValue5 = threadlocalrandom.nextInt(1, 5);
                this.floatValues2 = FLOAT_VALUES_3[threadlocalrandom.nextInt(FLOAT_VALUES_3.length)];
                this.intValue6 = 0;
            }
        }

        if (!var4 && this.intValue14 > 0) {
            this.intValue14--;
            f7 += this.floatValue4;
            this.floatValue4 *= 0.34F;
        }

        if (this.intValue15 > 0) {
            this.intValue15--;
            f7 += (threadlocalrandom.nextFloat() - 0.5F) * this.floatValue5;
            f8 += (threadlocalrandom.nextFloat() - 0.5F) * this.floatValue5;
        }

        float f15 = f + f7;
        float f16 = MathHelper.clamp(f1 + f8, -89.5F, 89.5F);
        if (var4 && !var1.lookHits(f15, f16)) {
            f15 = var1.aimYaw;
            f16 = var1.aimPitch;
        }

        RotationComponent.update(new Rotation(f15, f16), 180.0F, 180.0F, 45.0F, 45.0F, 1, 15, false);
    }

    @Override
    public void onAttack() {
        ThreadLocalRandom threadlocalrandom = ThreadLocalRandom.current();
        this.floatValue5 = 0.15F + threadlocalrandom.nextFloat() * 0.2F;
        this.intValue15 = 3 + threadlocalrandom.nextInt(3);
        this.intValue = 0;
        this.intValue2 = 0;
        if (threadlocalrandom.nextInt(3) != 0) {
            this.floatValue4 = (threadlocalrandom.nextBoolean() ? -1.0F : 1.0F) * (float)threadlocalrandom.nextDouble(22.0, 34.0);
            this.intValue14 = 2;
        }
    }
}
