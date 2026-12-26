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
    private Vec3d vec3d = Vec3d.ZERO;
    private Vec3d vec3d2 = Vec3d.ZERO;
    private int intValue;
    private float floatValue = Float.NaN;
    private float floatValue2 = Float.NaN;
    private float floatValue3;
    private float floatValue4;
    private float floatValue5;
    private float floatValue6;
    private float floatValue7 = 1.0F;
    private long longValue;

    public static float smoothStep(float var0, float var1, float var2, float var3) {
        float span = var2 - var1;
        if (Math.abs(span) < 1.0E-5F) {
            return var3;
        } else {
            float t = MathHelper.clamp((var0 - var1) / span, 0.0F, 1.0F);
            return t * t * (3.0F - 2.0F * t) * var3;
        }
    }

    @Override
    public void reset() {
        this.vec3d = Vec3d.ZERO;
        this.vec3d2 = Vec3d.ZERO;
        this.intValue = 0;
        this.floatValue = Float.NaN;
        this.floatValue2 = Float.NaN;
        this.floatValue3 = 0.0F;
        this.floatValue4 = 0.0F;
    }

    public static float interpolateSpeed(float var0, float var1, float var2) {
        float t = MathHelper.clamp(var0 / 90.0F, 0.0F, 1.0F);
        t = t * t * (3.0F - 2.0F * t);
        return MathHelper.lerp(t, var1, var2);
    }

    @Override
    public void onIdle(AttackAura var1) {
        if (RotationComponent.isRotating()) {
            Rotation rotation = new Rotation(mc.player);
            Rotation rotation1 = FreeLookComponent.active ? new Rotation(FreeLookComponent.freeYaw, FreeLookComponent.freePitch) : rotation;
            if (!(rotation.getDelta(rotation1) < 3.0F)) {
                Rotation rotation2 = this.priv_gex(rotation, rotation1, 1.0F);
                AuraRotation.rotate(rotation2.yaw, rotation2.pitch);
            }
        }
    }

    public static float calcSpeedMultiplier(float var0, float var1, float var2) {
        float t = MathHelper.clamp(var0 / 90.0F, 0.0F, 1.0F);
        return MathHelper.lerp(t, var1, var2);
    }

    private Vec3d priv_oex(AttackAura var1, LivingEntity var2) {
        double d0 = (double)Math.max(var1.range.getValue(), var1.aimRange.getValue());
        Vec3d vec3dx = AuraRaycast.bestColumnPoint(
            var2.getBoundingBox(), d0, var1.throughWalls.getValue(), mc.player.getYaw(), mc.player.getPitch()
        );
        Vec3d vec3d1 = vec3dx != null ? vec3dx : var2.getEyePos();
        if (--this.intValue <= 0) {
            this.intValue = ThreadLocalRandom.current().nextInt(20, 41);
            this.vec3d2 = new Vec3d((double)randomLerp(-0.16F, 0.16F), (double)randomLerp(-0.2F, 0.1F), (double)randomLerp(-0.16F, 0.16F));
        }

        this.vec3d = this.vec3d.add(this.vec3d2.subtract(this.vec3d).multiply(0.06));
        double d1 = MathHelper.clamp(mc.player.getEyePos().distanceTo(vec3d1) * 0.035, 0.03, 0.22);
        return vec3d1.add(var2.getVelocity().multiply(d1)).add(this.vec3d);
    }

    public static float clampDelta(float var0, float var1, float var2) {
        return MathHelper.clamp(var0, var1, var2);
    }

    private Rotation priv_gex(Rotation var1, Rotation var2, float var3) {
        ThreadLocalRandom threadlocalrandom = ThreadLocalRandom.current();
        long i = System.currentTimeMillis();
        if (Float.isNaN(this.floatValue)
            || Math.abs(MathHelper.wrapDegrees(var1.yaw - this.floatValue)) > 45.0F
            || Math.abs(var1.pitch - this.floatValue2) > 30.0F) {
            this.floatValue = var1.yaw;
            this.floatValue2 = var1.pitch;
            this.floatValue3 = 0.0F;
            this.floatValue4 = 0.0F;
        }

        if (i >= this.longValue) {
            this.floatValue7 = 0.9F + threadlocalrandom.nextFloat() * 0.2F;
            this.longValue = i + 120L + (long)threadlocalrandom.nextInt(181);
        }

        float f = MathHelper.wrapDegrees(var2.yaw - this.floatValue);
        float f1 = var2.pitch - this.floatValue2;
        float f2 = (float)Math.hypot((double)f, (double)f1);
        float f3 = interpolateSpeed(f2, 2.4F, 24.0F) * this.floatValue7 * var3;
        float f4 = interpolateSpeed(f2, 1.55F, 14.0F) * this.floatValue7 * var3;
        float f5 = Math.min(f2 / 45.0F, 1.0F);
        this.floatValue3 = approach(this.floatValue3, MathHelper.clamp(f * 0.58F, -f3, f3), 2.25F + f5 * 2.25F);
        this.floatValue4 = approach(this.floatValue4, MathHelper.clamp(f1 * 0.48F, -f4, f4), 1.45F + f5 * 1.55F);
        float f6 = MathHelper.clamp(f2 / 18.0F, 0.0F, 1.0F);
        this.floatValue5 = this.floatValue5 * 0.82F + (threadlocalrandom.nextFloat() * 2.0F - 1.0F) * 0.18F * f6;
        this.floatValue6 = this.floatValue6 * 0.86F + (threadlocalrandom.nextFloat() * 2.0F - 1.0F) * 0.12F * f6;
        float f7 = this.floatValue3 + this.floatValue5;
        float f8 = this.floatValue4 + this.floatValue6;
        if (f2 < 0.35F) {
            f7 = f;
            f8 = f1;
        }

        float f9 = this.floatValue + f7;
        float f10 = MathHelper.clamp(this.floatValue2 + f8, -90.0F, 90.0F);
        this.floatValue3 = MathHelper.wrapDegrees(f9 - this.floatValue);
        this.floatValue4 = f10 - this.floatValue2;
        this.floatValue = f9;
        this.floatValue2 = f10;
        return new Rotation(f9, f10);
    }

    public static float approach(float var0, float var1, float var2) {
        float delta = var1 - var0;
        float step = Math.max(0.0F, var2);
        return Math.abs(delta) <= step ? var1 : var0 + Math.copySign(step, delta);
    }

    public static float randomLerp(float var0, float var1) {
        return MathHelper.lerp(ThreadLocalRandom.current().nextFloat(), var0, var1);
    }

    @Override
    public void onRotation(AttackAura var1, LivingEntity var2, Vec3d var3, boolean var4) {
        Rotation rotation = this.priv_gex(
            new Rotation(mc.player), Rotation.between(mc.player.getEyePos(), this.priv_oex(var1, var2)), var4 ? 1.6F : 1.0F
        );
        AuraRotation.rotate(rotation.yaw, rotation.pitch);
    }
}
