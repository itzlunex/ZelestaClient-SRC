package zelesta.topka.features.module.impl.combat.aura.rotation;

import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.other.manager.rotation.FreeLookComponent;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.utils.aura.AuraRaycast;

@Environment(EnvType.CLIENT)
public class SmoothStepRotation implements AuraRotation {
    private static final float FLOAT_VALUE = 3.0F;
    private static final double DOUBLE_VALUE = 0.06;
    private static final float FLOAT_VALUE_2 = 1.6F;
    private Vec3d zero = Vec3d.ZERO;
    private Vec3d zero2 = Vec3d.ZERO;
    private int intValue;
    private float yaw = Float.NaN;
    private float pitch = Float.NaN;
    private float deltaYaw;
    private float deltaYaw2;
    private float floatValue5;
    private float floatValue6;
    private float floatValue7 = 1.0F;
    private long longValue;

    public static float smoothStep(float var0, float var1, float var2, float var3) {
        float span = var2 - var1;
        if (Math.abs(span) < 1.0E-5F) {
            return var3;
        } else {
            float clamped = MathHelper.clamp((var0 - var1) / span, 0.0F, 1.0F);
            return clamped * clamped * (3.0F - 2.0F * clamped) * var3;
        }
    }

    @Override
    public void reset() {
        this.zero = Vec3d.ZERO;
        this.zero2 = Vec3d.ZERO;
        this.intValue = 0;
        this.yaw = Float.NaN;
        this.pitch = Float.NaN;
        this.deltaYaw = 0.0F;
        this.deltaYaw2 = 0.0F;
    }

    public static float interpolateSpeed(float length, float var1, float var2) {
        float clamped = MathHelper.clamp(length / 90.0F, 0.0F, 1.0F);
        clamped = clamped * clamped * (3.0F - 2.0F * clamped);
        return MathHelper.lerp(clamped, var1, var2);
    }

    @Override
    public void onIdle(AttackAura attackAura) {
        if (RotationComponent.isRotating()) {
            Rotation rotation = new Rotation(mc.player);
            Rotation rotation2 = FreeLookComponent.active ? new Rotation(FreeLookComponent.freeYaw, FreeLookComponent.freePitch) : rotation;
            if (!(rotation.getDelta(rotation2) < 3.0F)) {
                Rotation rotation3 = this.stepRotation(rotation, rotation2, 1.0F);
                AuraRotation.rotate(rotation3.yaw, rotation3.pitch);
            }
        }
    }

    public static float calcSpeedMultiplier(float var0, float var1, float var2) {
        float clamped = MathHelper.clamp(var0 / 90.0F, 0.0F, 1.0F);
        return MathHelper.lerp(clamped, var1, var2);
    }

    private Vec3d choosePoint(AttackAura attackAura, LivingEntity target) {
        double range = (double)Math.max(attackAura.range.getValue(), attackAura.aimRange.getValue());
        Vec3d vec = AuraRaycast.bestColumnPoint(
            target.getBoundingBox(), range, attackAura.throughWalls.getValue(), mc.player.getYaw(), mc.player.getPitch()
        );
        Vec3d vec2 = vec != null ? vec : target.getEyePos();
        if (--this.intValue <= 0) {
            this.intValue = ThreadLocalRandom.current().nextInt(20, 41);
            this.zero2 = new Vec3d((double)randomLerp(-0.16F, 0.16F), (double)randomLerp(-0.2F, 0.1F), (double)randomLerp(-0.16F, 0.16F));
        }

        this.zero = this.zero.add(this.zero2.subtract(this.zero).multiply(0.06));
        double clamped = MathHelper.clamp(mc.player.getEyePos().distanceTo(vec2) * 0.035, 0.03, 0.22);
        return vec2.add(target.getVelocity().multiply(clamped)).add(this.zero);
    }

    public static float clampDelta(float var0, float var1, float var2) {
        return MathHelper.clamp(var0, var1, var2);
    }

    private Rotation stepRotation(Rotation rotation, Rotation rotation2, float var3) {
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        long now = System.currentTimeMillis();
        if (Float.isNaN(this.yaw)
            || Math.abs(MathHelper.wrapDegrees(rotation.yaw - this.yaw)) > 45.0F
            || Math.abs(rotation.pitch - this.pitch) > 30.0F) {
            this.yaw = rotation.yaw;
            this.pitch = rotation.pitch;
            this.deltaYaw = 0.0F;
            this.deltaYaw2 = 0.0F;
        }

        if (now >= this.longValue) {
            this.floatValue7 = 0.9F + threadLocalRandom.nextFloat() * 0.2F;
            this.longValue = now + 120L + (long)threadLocalRandom.nextInt(181);
        }

        float deltaYaw = MathHelper.wrapDegrees(rotation2.yaw - this.yaw);
        float deltaPitch = rotation2.pitch - this.pitch;
        float length = (float)Math.hypot((double)deltaYaw, (double)deltaPitch);
        float f3 = interpolateSpeed(length, 2.4F, 24.0F) * this.floatValue7 * var3;
        float f4 = interpolateSpeed(length, 1.55F, 14.0F) * this.floatValue7 * var3;
        float f5 = Math.min(length / 45.0F, 1.0F);
        this.deltaYaw = approach(this.deltaYaw, MathHelper.clamp(deltaYaw * 0.58F, -f3, f3), 2.25F + f5 * 2.25F);
        this.deltaYaw2 = approach(this.deltaYaw2, MathHelper.clamp(deltaPitch * 0.48F, -f4, f4), 1.45F + f5 * 1.55F);
        float clamped = MathHelper.clamp(length / 18.0F, 0.0F, 1.0F);
        this.floatValue5 = this.floatValue5 * 0.82F + (threadLocalRandom.nextFloat() * 2.0F - 1.0F) * 0.18F * clamped;
        this.floatValue6 = this.floatValue6 * 0.86F + (threadLocalRandom.nextFloat() * 2.0F - 1.0F) * 0.12F * clamped;
        float deltaYaw2 = this.deltaYaw + this.floatValue5;
        float deltaPitch2 = this.deltaYaw2 + this.floatValue6;
        if (length < 0.35F) {
            deltaYaw2 = deltaYaw;
            deltaPitch2 = deltaPitch;
        }

        float yaw = this.yaw + deltaYaw2;
        float pitch = MathHelper.clamp(this.pitch + deltaPitch2, -90.0F, 90.0F);
        this.deltaYaw = MathHelper.wrapDegrees(yaw - this.yaw);
        this.deltaYaw2 = pitch - this.pitch;
        this.yaw = yaw;
        this.pitch = pitch;
        return new Rotation(yaw, pitch);
    }

    public static float approach(float deltaYaw, float var1, float var2) {
        float delta = var1 - deltaYaw;
        float step = Math.max(0.0F, var2);
        return Math.abs(delta) <= step ? var1 : deltaYaw + Math.copySign(step, delta);
    }

    public static float randomLerp(float var0, float var1) {
        return MathHelper.lerp(ThreadLocalRandom.current().nextFloat(), var0, var1);
    }

    @Override
    public void onRotation(AttackAura attackAura, LivingEntity target, Vec3d predictedAimPoint, boolean isOutOfReach) {
        Rotation rotation = this.stepRotation(
            new Rotation(mc.player), Rotation.between(mc.player.getEyePos(), this.choosePoint(attackAura, target)), isOutOfReach ? 1.6F : 1.0F
        );
        AuraRotation.rotate(rotation.yaw, rotation.pitch);
    }
}
