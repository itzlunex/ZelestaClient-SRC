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
    private int minValue = Integer.MIN_VALUE;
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
        this.minValue = Integer.MIN_VALUE;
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
        float clamped = MathHelper.clamp(var0, 0.0F, 1.0F);
        float inverseClamped = 1.0F - clamped;
        return inverseClamped * inverseClamped * inverseClamped * var1 + 3.0F * inverseClamped * inverseClamped * clamped * var2 + 3.0F * inverseClamped * clamped * clamped * var3 + clamped * clamped * clamped * var4;
    }

    public static float minimumJerk(float var0) {
        float clamped = MathHelper.clamp(var0, 0.0F, 1.0F);
        float t3 = clamped * clamped * clamped;
        return t3 * (10.0F + clamped * (-15.0F + 6.0F * clamped));
    }

    public static float calcPitchCurve(float var0, float var1, float var2, float var3) {
        return var0 + (var1 - var0) * minimumJerk(var2) * var3;
    }

    public static float calcYawCurve(float var0, float var1, float var2, float var3) {
        return var0 + MathHelper.wrapDegrees(var1 - var0) * minimumJerk(var2) * var3;
    }

    private void randomizeSpeeds(ThreadLocalRandom threadLocalRandom) {
        this.floatValue4 = randomBetween(threadLocalRandom, 310.0F, 530.0F);
        this.floatValue5 = randomBetween(threadLocalRandom, 310.0F, 530.0F);
    }

    private void updateNoise(LivingEntity target, ThreadLocalRandom threadLocalRandom) {
        if (--this.intValue7 <= 0) {
            this.randomizePoint(threadLocalRandom);
        }

        this.doubleValue = this.doubleValue + this.doubleValue2 * MathHelper.clamp(0.8 + (double)mc.player.distanceTo(target) * 0.05, 0.8, 1.15);
        if (--this.intValue8 <= 0) {
            this.doubleValue6 = MathHelper.clamp(this.doubleValue6 + (threadLocalRandom.nextDouble() - 0.5) * 0.02, -0.05, 0.05);
            this.doubleValue7 = MathHelper.clamp(this.doubleValue7 + (threadLocalRandom.nextDouble() - 0.5) * 0.02, -0.05, 0.05);
            this.intValue8 = 14 + threadLocalRandom.nextInt(13);
        }

        if (threadLocalRandom.nextFloat() < 0.12F) {
            this.doubleValue = this.doubleValue + (threadLocalRandom.nextDouble() - 0.5) * 0.05;
        }

        this.doubleValue = MathHelper.wrapDegrees(Math.toDegrees(this.doubleValue)) * Math.PI / 180.0;
    }

    private Vec3d choosePoint(LivingEntity target, Vec3d eyePos, double range, boolean throughWalls) {
        if (this.intValue5 >= 14) {
            this.nextPattern();
        }

        Vec3d vec = this.swayPoint(target);
        Rotation rotation = Rotation.between(eyePos, vec);
        if (AuraRaycast.hits(eyePos, target, rotation.yaw, rotation.pitch, range, throughWalls)) {
            return vec;
        } else {
            for (int i = 0; i < 3; i++) {
                int j = (this.intValue4 + i) % 3;
                Vec3d vec2 = this.pointForPattern(target, eyePos, j);
                Rotation rotation2 = Rotation.between(eyePos, vec2);
                if (AuraRaycast.hits(target, rotation2.yaw, rotation2.pitch, range, throughWalls)) {
                    if (i != 0) {
                        this.intValue4 = j;
                        this.intValue5 = 0;
                    }

                    return vec2;
                }
            }

            Rotation rotation2 = AuraRaycast.nearestHitRotation(target, eyePos, mc.player.getYaw(), mc.player.getPitch(), range, throughWalls, 0.05);
            return rotation2 != null
                ? eyePos.add(
                    Vec3d.fromPolar(rotation2.pitch, rotation2.yaw).multiply(Math.min(range, eyePos.distanceTo(target.getBoundingBox().getCenter())))
                )
                : AuraRaycast.findAimPointOr(target, range, throughWalls, target.getEyePos());
        }
    }

    private Rotation jitterRotation(AttackAura attackAura, Rotation rotation, ThreadLocalRandom threadLocalRandom) {
        float inverseAttackCooldownProgress = 1.0F - mc.player.getAttackCooldownProgress(1.0F);
        float f1 = inverseAttackCooldownProgress * inverseAttackCooldownProgress;
        float f2 = attackAura.hitCount % 2 == 0 ? 1.0F : -1.0F;
        float f3 = randomBetween(threadLocalRandom, 5.0F, 15.0F) * MathHelper.cos((double)((float)mc.player.age * 0.5F));
        float f4 = randomBetween(threadLocalRandom, 5.0F, 10.0F) * MathHelper.sin((double)((float)mc.player.age * 0.5F));
        return new Rotation(
            rotation.yaw + (float)Math.ceil((double)(f1 * (f3 + this.floatValue4 * f2))),
            MathHelper.clamp(rotation.pitch + (float)Math.ceil((double)(f1 * (f4 + this.floatValue5 * f2))), -89.0F, 89.0F)
        );
    }

    private float strokeProgress() {
        int i = this.intValue3 - this.intValue2 + 1;
        float f = minimumJerk((float)i / (float)this.intValue3);
        float clamped = this.floatValue >= 1.0F ? 1.0F : MathHelper.clamp((f - this.floatValue) / (1.0F - this.floatValue), 0.0F, 1.0F);
        this.floatValue = f;
        if (--this.intValue2 <= 0) {
            this.floatValue = 0.0F;
        }

        return clamped;
    }

    private static float overshoot(float var0, float deltaYaw, ThreadLocalRandom threadLocalRandom) {
        if (!(Math.abs(deltaYaw) < 1.0E-4F) && !(threadLocalRandom.nextFloat() >= 0.3F)) {
            float f = var0 + (threadLocalRandom.nextFloat() * 2.0F - 1.0F) * randomBetween(threadLocalRandom, 0.02F, 0.14F);
            if (Math.abs(f) > Math.abs(deltaYaw)) {
                return deltaYaw;
            } else {
                return Math.signum(f) != Math.signum(deltaYaw) ? 0.0F : f;
            }
        } else {
            return var0;
        }
    }

    private static float randomBetween(ThreadLocalRandom threadLocalRandom, float var1, float var2) {
        return MathHelper.lerp(threadLocalRandom.nextFloat(), var1, var2);
    }

    private void nextPattern() {
        this.intValue4 = (this.intValue4 + 1) % 3;
        this.intValue5 = 0;
        this.intValue6 = -this.intValue6;
        this.floatValue3 = -this.floatValue3;
    }

    private Vec3d swayPoint(LivingEntity target) {
        Box box = target.getBoundingBox().contract(0.05);
        double d0 = target.getX() + this.doubleValue6 + Math.cos(this.doubleValue) * this.doubleValue3;
        double d1 = target.getZ() + this.doubleValue7 + Math.sin(this.doubleValue) * this.doubleValue3;
        double d2 = target.getY() + (double)target.getHeight() * this.doubleValue4 + this.doubleValue5 + Math.sin(this.doubleValue) * 0.005;
        return new Vec3d(
            MathHelper.clamp(d0, box.minX, box.maxX),
            MathHelper.clamp(d2, box.minY, box.maxY),
            MathHelper.clamp(d1, box.minZ, box.maxZ)
        );
    }

    private void startStroke(ThreadLocalRandom threadLocalRandom) {
        this.intValue3 = Math.max(2, 3 + (threadLocalRandom.nextBoolean() ? 0 : 1));
        this.intValue2 = this.intValue3;
        this.floatValue = 0.0F;
    }

    private Rotation idleRotation(LivingEntity target, Rotation rotation, double range, boolean throughWalls) {
        this.floatValue2 += 0.16F;
        float sin = (float)Math.sin((double)this.floatValue2);
        float sin2 = (float)Math.sin((double)(this.floatValue2 * 0.37F + 1.3F));
        float f2 = 1.2F * this.floatValue3 * (sin * 0.75F + sin2 * 0.25F);
        float f3 = 0.54F * (float)Math.sin((double)(this.floatValue2 * 0.61F));
        float f4 = fittingScale(target, rotation, f2, f3, range, throughWalls) * 0.85F;
        return new Rotation(rotation.yaw + f2 * f4, MathHelper.clamp(rotation.pitch + f3 * f4, -89.0F, 89.0F));
    }

    private void randomizePoint(ThreadLocalRandom threadLocalRandom) {
        this.doubleValue4 = (double)randomBetween(threadLocalRandom, 0.78F, 0.92F);
        this.doubleValue5 = (threadLocalRandom.nextDouble() - 0.5) * 0.04;
        this.doubleValue3 = MathHelper.lerp(threadLocalRandom.nextDouble(), 0.14, 0.26);
        this.doubleValue2 = (Math.PI * 2) / MathHelper.lerp(threadLocalRandom.nextDouble(), 40.0, 60.0) * (threadLocalRandom.nextBoolean() ? 1.0 : -1.0);
        this.doubleValue = threadLocalRandom.nextDouble() * Math.PI * 2.0;
        this.intValue7 = 20 + threadLocalRandom.nextInt(21);
        this.doubleValue6 = 0.0;
        this.doubleValue7 = 0.0;
        this.intValue8 = 14 + threadLocalRandom.nextInt(13);
    }

    private Vec3d pointForPattern(LivingEntity target, Vec3d eyePos, int var3) {
        Box box = target.getBoundingBox().contract(0.05);
        double d0 = box.maxY - 0.18;
        double clamped = MathHelper.clamp(box.maxY - 0.75, box.minY + 0.1, d0);
        double clamped2 = MathHelper.clamp(MathHelper.lerp((double)var3 / 2.0, d0, clamped), box.minY, box.maxY);
        double d3 = (box.minX + box.maxX) * 0.5;
        double d4 = (box.minZ + box.maxZ) * 0.5;
        double d5 = d3 - eyePos.x;
        double d6 = d4 - eyePos.z;
        double length = Math.hypot(d5, d6);
        if (length < 1.0E-6) {
            return new Vec3d(d3, clamped2, d4);
        } else {
            double d8 = Math.min(box.getLengthX(), box.getLengthZ()) * 0.22 * (double)this.intValue6;
            return new Vec3d(
                MathHelper.clamp(d3 - d6 / length * d8, box.minX, box.maxX),
                clamped2,
                MathHelper.clamp(d4 + d5 / length * d8, box.minZ, box.maxZ)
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

    private static float fittingScale(LivingEntity target, Rotation rotation, float var2, float var3, double range, boolean throughWalls) {
        if (hitsWithOffset(target, rotation, var2, var3, 1.0F, range, throughWalls)) {
            return 1.0F;
        } else {
            float f = 0.0F;
            float f1 = 1.0F;

            for (int i = 0; i < 5; i++) {
                float f2 = (f + f1) * 0.5F;
                if (hitsWithOffset(target, rotation, var2, var3, f2, range, throughWalls)) {
                    f = f2;
                } else {
                    f1 = f2;
                }
            }

            return f;
        }
    }

    private static boolean hitsWithOffset(LivingEntity target, Rotation rotation, float var2, float var3, float var4, double range, boolean throughWalls) {
        return AuraRaycast.rotationIntersectsTarget(
            target, rotation.yaw + var2 * var4, MathHelper.clamp(rotation.pitch + var3 * var4, -89.0F, 89.0F), range, 0.0, 0.0, throughWalls
        );
    }

    @Override
    public void onRotation(AttackAura attackAura, LivingEntity target, Vec3d predictedAimPoint, boolean isOutOfReach) {
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        if (this.minValue != target.getId()) {
            this.minValue = target.getId();
            this.intValue5 = 0;
            this.intValue4 = threadLocalRandom.nextInt(3);
            this.floatValue2 = (float)(threadLocalRandom.nextDouble() * Math.PI * 2.0);
            this.randomizeSpeeds(threadLocalRandom);
            this.startStroke(threadLocalRandom);
            this.randomizePoint(threadLocalRandom);
        }

        this.updateNoise(target, threadLocalRandom);
        double range = (double)attackAura.range.getValue().floatValue();
        boolean throughWalls = attackAura.throughWalls.getValue();
        float yaw = mc.player.getYaw();
        float pitch = mc.player.getPitch();
        Vec3d eyePos = mc.player.getEyePos();
        Rotation rotation = this.idleRotation(target, Rotation.between(eyePos, this.choosePoint(target, eyePos, range, throughWalls)), range, throughWalls);
        if (!isOutOfReach) {
            rotation = this.jitterRotation(attackAura, rotation, threadLocalRandom);
        }

        float deltaYaw = MathHelper.wrapDegrees(rotation.yaw - yaw);
        float deltaPitch = rotation.pitch - pitch;
        if (this.intValue2 <= 0 && Math.hypot((double)deltaYaw, (double)deltaPitch) > 18.0) {
            this.startStroke(threadLocalRandom);
        }

        boolean flag1 = this.intValue2 > 0;
        float f4 = flag1 ? this.strokeProgress() : MathHelper.lerp(0.55F, 0.62F, 0.2F);
        float f5 = flag1 ? 60.0F : 20.0F;
        float f6 = flag1 ? 40.0F : 14.0F;
        float f7 = overshoot(MathHelper.clamp(deltaYaw * f4, -f5, f5), deltaYaw, threadLocalRandom);
        float f8 = overshoot(MathHelper.clamp(deltaPitch * f4, -f6, f6), deltaPitch, threadLocalRandom);
        float aimYaw = yaw + GcdUtil.quantizeStep(f7, deltaYaw);
        float clamped = MathHelper.clamp(pitch + GcdUtil.quantizeStep(f8, deltaPitch), -89.0F, 89.0F);
        if (isOutOfReach && !attackAura.lookHits(aimYaw, clamped)) {
            aimYaw = attackAura.aimYaw;
            clamped = attackAura.aimPitch;
        }

        AuraRotation.rotate(aimYaw, clamped);
        this.intValue5++;
    }

    @Override
    public void onAttack() {
        this.nextPattern();
        this.randomizeSpeeds(ThreadLocalRandom.current());
    }
}
