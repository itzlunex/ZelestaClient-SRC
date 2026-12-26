package zelesta.topka.features.module.impl.combat.aura.rotation;

import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.utils.aura.AuraRaycast;
import zelesta.topka.other.utils.math.GcdUtil;

@Environment(EnvType.CLIENT)
public class JerkRotation implements AuraRotation {
    private static final float FLOAT_VALUE = 18.0F;
    private static final float FLOAT_VALUE_2 = 60.0F;
    private static final float FLOAT_VALUE_3 = 40.0F;
    private static final float FLOAT_VALUE_4 = 20.0F;
    private static final float FLOAT_VALUE_5 = 14.0F;
    private static final float FLOAT_VALUE_6 = 0.16F;
    private static final int INT_VALUE = 5;
    private static final float FLOAT_VALUE_7 = 0.85F;
    private static final int INT_VALUE_2 = 14;
    private static final int INT_VALUE_3 = 3;
    private static final float FLOAT_VALUE_8 = 0.55F;
    private static final float FLOAT_VALUE_9 = 1.2F;
    private static final int INT_VALUE_4 = 3;
    private static final float FLOAT_VALUE_10 = 89.0F;
    private static final double DOUBLE_VALUE = 0.14;
    private static final double DOUBLE_VALUE_2 = 0.26;
    private static final float FLOAT_VALUE_11 = 0.02F;
    private static final float FLOAT_VALUE_12 = 0.14F;
    private static final float FLOAT_VALUE_13 = 0.3F;
    private int intValue = Integer.MIN_VALUE;
    private int intValue2;
    private int intValue3;
    private float floatValue;
    private int intValue4;
    private int intValue5;
    private int intValue6 = 1;
    private float floatValue2;
    private float floatValue3 = 1.0F;
    private float floatValue4;
    private float floatValue5;
    private double doubleValue;
    private double doubleValue2;
    private double doubleValue3;
    private double doubleValue4;
    private double doubleValue5;
    private double doubleValue6;
    private double doubleValue7;
    private int intValue7;
    private int intValue8;

    @Override
    public void reset() {
        this.intValue = Integer.MIN_VALUE;
        this.intValue2 = 0;
        this.intValue3 = 0;
        this.floatValue = 0.0F;
        this.intValue4 = 0;
        this.intValue5 = 0;
        this.intValue6 = 1;
        this.floatValue2 = 0.0F;
        this.floatValue3 = 1.0F;
        this.floatValue4 = 0.0F;
        this.floatValue5 = 0.0F;
        this.doubleValue3 = 0.0;
        this.intValue7 = 0;
    }

    public static float applyBezier(float var0, float var1, float var2, float var3, float var4) {
        float t = MathHelper.clamp(var0, 0.0F, 1.0F);
        float u = 1.0F - t;
        return u * u * u * var1 + 3.0F * u * u * t * var2 + 3.0F * u * t * t * var3 + t * t * t * var4;
    }

    public static float minimumJerk(float var0) {
        float t = MathHelper.clamp(var0, 0.0F, 1.0F);
        float t3 = t * t * t;
        return t3 * (10.0F + t * (-15.0F + 6.0F * t));
    }

    public static float calcPitchCurve(float var0, float var1, float var2, float var3) {
        return var0 + (var1 - var0) * minimumJerk(var2) * var3;
    }

    public static float calcYawCurve(float var0, float var1, float var2, float var3) {
        return var0 + MathHelper.wrapDegrees(var1 - var0) * minimumJerk(var2) * var3;
    }

    private void priv_nes(ThreadLocalRandom var1) {
        this.floatValue4 = priv_yes(var1, 310.0F, 530.0F);
        this.floatValue5 = priv_yes(var1, 310.0F, 530.0F);
    }

    private void priv_tet(LivingEntity var1, ThreadLocalRandom var2) {
        if (--this.intValue7 <= 0) {
            this.priv_bet(var2);
        }

        this.doubleValue = this.doubleValue + this.doubleValue2 * MathHelper.clamp(0.8 + (double)mc.player.distanceTo(var1) * 0.05, 0.8, 1.15);
        if (--this.intValue8 <= 0) {
            this.doubleValue6 = MathHelper.clamp(this.doubleValue6 + (var2.nextDouble() - 0.5) * 0.02, -0.05, 0.05);
            this.doubleValue7 = MathHelper.clamp(this.doubleValue7 + (var2.nextDouble() - 0.5) * 0.02, -0.05, 0.05);
            this.intValue8 = 14 + var2.nextInt(13);
        }

        if (var2.nextFloat() < 0.12F) {
            this.doubleValue = this.doubleValue + (var2.nextDouble() - 0.5) * 0.05;
        }

        this.doubleValue = MathHelper.wrapDegrees(Math.toDegrees(this.doubleValue)) * Math.PI / 180.0;
    }

    private Vec3d priv_aet(LivingEntity var1, Vec3d var2, double var3, boolean var5) {
        if (this.intValue5 >= 14) {
            this.priv_ket();
        }

        Vec3d vec3d = this.priv_cet(var1);
        Rotation rotation = Rotation.between(var2, vec3d);
        if (AuraRaycast.hits(var2, var1, rotation.yaw, rotation.pitch, var3, var5)) {
            return vec3d;
        } else {
            for (int i = 0; i < 3; i++) {
                int j = (this.intValue4 + i) % 3;
                Vec3d vec3d1 = this.priv_het(var1, var2, j);
                Rotation rotation1 = Rotation.between(var2, vec3d1);
                if (AuraRaycast.hits(var1, rotation1.yaw, rotation1.pitch, var3, var5)) {
                    if (i != 0) {
                        this.intValue4 = j;
                        this.intValue5 = 0;
                    }

                    return vec3d1;
                }
            }

            Rotation rotation2 = AuraRaycast.nearestHitRotation(var1, var2, mc.player.getYaw(), mc.player.getPitch(), var3, var5, 0.05);
            return rotation2 != null
                ? var2.add(
                    Vec3d.fromPolar(rotation2.pitch, rotation2.yaw).multiply(Math.min(var3, var2.distanceTo(var1.getBoundingBox().getCenter())))
                )
                : AuraRaycast.findAimPointOr(var1, var3, var5, var1.getEyePos());
        }
    }

    private Rotation priv_mes(AttackAura var1, Rotation var2, ThreadLocalRandom var3) {
        float f = 1.0F - mc.player.getAttackCooldownProgress(1.0F);
        float f1 = f * f;
        float f2 = var1.hitCount % 2 == 0 ? 1.0F : -1.0F;
        float f3 = priv_yes(var3, 5.0F, 15.0F) * MathHelper.cos((double)((float)mc.player.age * 0.5F));
        float f4 = priv_yes(var3, 5.0F, 10.0F) * MathHelper.sin((double)((float)mc.player.age * 0.5F));
        return new Rotation(
            var2.yaw + (float)Math.ceil((double)(f1 * (f3 + this.floatValue4 * f2))),
            MathHelper.clamp(var2.pitch + (float)Math.ceil((double)(f1 * (f4 + this.floatValue5 * f2))), -89.0F, 89.0F)
        );
    }

    private float priv_bbes() {
        int i = this.intValue3 - this.intValue2 + 1;
        float f = minimumJerk((float)i / (float)this.intValue3);
        float f1 = this.floatValue >= 1.0F ? 1.0F : MathHelper.clamp((f - this.floatValue) / (1.0F - this.floatValue), 0.0F, 1.0F);
        this.floatValue = f;
        if (--this.intValue2 <= 0) {
            this.floatValue = 0.0F;
        }

        return f1;
    }

    private static float priv_jet(float var0, float var1, ThreadLocalRandom var2) {
        if (!(Math.abs(var1) < 1.0E-4F) && !(var2.nextFloat() >= 0.3F)) {
            float f = var0 + (var2.nextFloat() * 2.0F - 1.0F) * priv_yes(var2, 0.02F, 0.14F);
            if (Math.abs(f) > Math.abs(var1)) {
                return var1;
            } else {
                return Math.signum(f) != Math.signum(var1) ? 0.0F : f;
            }
        } else {
            return var0;
        }
    }

    private static float priv_yes(ThreadLocalRandom var0, float var1, float var2) {
        return MathHelper.lerp(var0.nextFloat(), var1, var2);
    }

    private void priv_ket() {
        this.intValue4 = (this.intValue4 + 1) % 3;
        this.intValue5 = 0;
        this.intValue6 = -this.intValue6;
        this.floatValue3 = -this.floatValue3;
    }

    private Vec3d priv_cet(LivingEntity var1) {
        Box box = var1.getBoundingBox().contract(0.05);
        double d0 = var1.getX() + this.doubleValue6 + Math.cos(this.doubleValue) * this.doubleValue3;
        double d1 = var1.getZ() + this.doubleValue7 + Math.sin(this.doubleValue) * this.doubleValue3;
        double d2 = var1.getY() + (double)var1.getHeight() * this.doubleValue4 + this.doubleValue5 + Math.sin(this.doubleValue) * 0.005;
        return new Vec3d(
            MathHelper.clamp(d0, box.minX, box.maxX),
            MathHelper.clamp(d2, box.minY, box.maxY),
            MathHelper.clamp(d1, box.minZ, box.maxZ)
        );
    }

    private void priv_aaes(ThreadLocalRandom var1) {
        this.intValue3 = Math.max(2, 3 + (var1.nextBoolean() ? 0 : 1));
        this.intValue2 = this.intValue3;
        this.floatValue = 0.0F;
    }

    private Rotation priv_det(LivingEntity var1, Rotation var2, double var3, boolean var5) {
        this.floatValue2 += 0.16F;
        float f = (float)Math.sin((double)this.floatValue2);
        float f1 = (float)Math.sin((double)(this.floatValue2 * 0.37F + 1.3F));
        float f2 = 1.2F * this.floatValue3 * (f * 0.75F + f1 * 0.25F);
        float f3 = 0.54F * (float)Math.sin((double)(this.floatValue2 * 0.61F));
        float f4 = priv_qet(var1, var2, f2, f3, var3, var5) * 0.85F;
        return new Rotation(var2.yaw + f2 * f4, MathHelper.clamp(var2.pitch + f3 * f4, -89.0F, 89.0F));
    }

    private void priv_bet(ThreadLocalRandom var1) {
        this.doubleValue4 = (double)priv_yes(var1, 0.78F, 0.92F);
        this.doubleValue5 = (var1.nextDouble() - 0.5) * 0.04;
        this.doubleValue3 = MathHelper.lerp(var1.nextDouble(), 0.14, 0.26);
        this.doubleValue2 = (Math.PI * 2) / MathHelper.lerp(var1.nextDouble(), 40.0, 60.0) * (var1.nextBoolean() ? 1.0 : -1.0);
        this.doubleValue = var1.nextDouble() * Math.PI * 2.0;
        this.intValue7 = 20 + var1.nextInt(21);
        this.doubleValue6 = 0.0;
        this.doubleValue7 = 0.0;
        this.intValue8 = 14 + var1.nextInt(13);
    }

    private Vec3d priv_het(LivingEntity var1, Vec3d var2, int var3) {
        Box box = var1.getBoundingBox().contract(0.05);
        double d0 = box.maxY - 0.18;
        double d1 = MathHelper.clamp(box.maxY - 0.75, box.minY + 0.1, d0);
        double d2 = MathHelper.clamp(MathHelper.lerp((double)var3 / 2.0, d0, d1), box.minY, box.maxY);
        double d3 = (box.minX + box.maxX) * 0.5;
        double d4 = (box.minZ + box.maxZ) * 0.5;
        double d5 = d3 - var2.x;
        double d6 = d4 - var2.z;
        double d7 = Math.hypot(d5, d6);
        if (d7 < 1.0E-6) {
            return new Vec3d(d3, d2, d4);
        } else {
            double d8 = Math.min(box.getLengthX(), box.getLengthZ()) * 0.22 * (double)this.intValue6;
            return new Vec3d(
                MathHelper.clamp(d3 - d6 / d7 * d8, box.minX, box.maxX),
                d2,
                MathHelper.clamp(d4 + d5 / d7 * d8, box.minZ, box.maxZ)
            );
        }
    }

    public static float jerkDelta(float var0, float var1, float var2) {
        float step = var0 * minimumJerk(var1);
        return MathHelper.clamp(step, -var2, var2);
    }

    public static float antiShake(float var0, float var1, float var2) {
        return Math.abs(var0 - var1) < var2 ? var1 : var0;
    }

    private static float priv_qet(LivingEntity var0, Rotation var1, float var2, float var3, double var4, boolean var6) {
        if (priv_ret(var0, var1, var2, var3, 1.0F, var4, var6)) {
            return 1.0F;
        } else {
            float f = 0.0F;
            float f1 = 1.0F;

            for (int i = 0; i < 5; i++) {
                float f2 = (f + f1) * 0.5F;
                if (priv_ret(var0, var1, var2, var3, f2, var4, var6)) {
                    f = f2;
                } else {
                    f1 = f2;
                }
            }

            return f;
        }
    }

    private static boolean priv_ret(LivingEntity var0, Rotation var1, float var2, float var3, float var4, double var5, boolean var7) {
        return AuraRaycast.rotationIntersectsTarget(
            var0, var1.yaw + var2 * var4, MathHelper.clamp(var1.pitch + var3 * var4, -89.0F, 89.0F), var5, 0.0, 0.0, var7
        );
    }

    @Override
    public void onRotation(AttackAura var1, LivingEntity var2, Vec3d var3, boolean var4) {
        ThreadLocalRandom threadlocalrandom = ThreadLocalRandom.current();
        if (this.intValue != var2.getId()) {
            this.intValue = var2.getId();
            this.intValue5 = 0;
            this.intValue4 = threadlocalrandom.nextInt(3);
            this.floatValue2 = (float)(threadlocalrandom.nextDouble() * Math.PI * 2.0);
            this.priv_nes(threadlocalrandom);
            this.priv_aaes(threadlocalrandom);
            this.priv_bet(threadlocalrandom);
        }

        this.priv_tet(var2, threadlocalrandom);
        double d0 = (double)var1.range.getValue().floatValue();
        boolean flag = var1.throughWalls.getValue();
        float f = mc.player.getYaw();
        float f1 = mc.player.getPitch();
        Vec3d vec3d = mc.player.getEyePos();
        Rotation rotation = this.priv_det(var2, Rotation.between(vec3d, this.priv_aet(var2, vec3d, d0, flag)), d0, flag);
        if (!var4) {
            rotation = this.priv_mes(var1, rotation, threadlocalrandom);
        }

        float f2 = MathHelper.wrapDegrees(rotation.yaw - f);
        float f3 = rotation.pitch - f1;
        if (this.intValue2 <= 0 && Math.hypot((double)f2, (double)f3) > 18.0) {
            this.priv_aaes(threadlocalrandom);
        }

        boolean flag1 = this.intValue2 > 0;
        float f4 = flag1 ? this.priv_bbes() : MathHelper.lerp(0.55F, 0.62F, 0.2F);
        float f5 = flag1 ? 60.0F : 20.0F;
        float f6 = flag1 ? 40.0F : 14.0F;
        float f7 = priv_jet(MathHelper.clamp(f2 * f4, -f5, f5), f2, threadlocalrandom);
        float f8 = priv_jet(MathHelper.clamp(f3 * f4, -f6, f6), f3, threadlocalrandom);
        float f9 = f + GcdUtil.quantizeStep(f7, f2);
        float f10 = MathHelper.clamp(f1 + GcdUtil.quantizeStep(f8, f3), -89.0F, 89.0F);
        if (var4 && !var1.lookHits(f9, f10)) {
            f9 = var1.aimYaw;
            f10 = var1.aimPitch;
        }

        AuraRotation.rotate(f9, f10);
        this.intValue5++;
    }

    @Override
    public void onAttack() {
        this.priv_ket();
        this.priv_nes(ThreadLocalRandom.current());
    }
}
