package zelesta.topka.features.module.impl.combat.aura.rotation;

import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.other.manager.rotation.Rotation;

@Environment(EnvType.CLIENT)
public class HumanizedRotation implements AuraRotation {
    private static final float FLOAT_VALUE = 0.45F;
    private static final float FLOAT_VALUE_2 = 0.7F;
    private static final float FLOAT_VALUE_3 = 0.6F;
    private static final float FLOAT_VALUE_4 = 0.4F;
    private static final float FLOAT_VALUE_5 = 0.15F;
    private static final float FLOAT_VALUE_6 = 0.35F;
    private int minValue = Integer.MIN_VALUE;
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private float floatValue4;
    private float floatValue5;

    @Override
    public void reset() {
        this.minValue = Integer.MIN_VALUE;
        this.floatValue = 0.0F;
        this.floatValue2 = 0.0F;
    }

    public static float rwSpeed(float var0, float var1, float var2) {
        return MathHelper.lerp(MathHelper.clamp(var0 / 90.0F, 0.0F, 1.0F), var1, var2);
    }

    public static float rwCurve(float var0, float var1, float var2) {
        float clamped = MathHelper.clamp(var2, 0.0F, 1.0F);
        clamped = clamped * clamped * (3.0F - 2.0F * clamped);
        return MathHelper.lerp(clamped, var0, var1);
    }

    public static float rwSmooth(float var0, float var1, float var2) {
        return MathHelper.lerp(MathHelper.clamp(var2, 0.0F, 1.0F), var0, var1);
    }

    public static float rwAngle(float var0, float var1, float var2, float var3) {
        float delta = MathHelper.wrapDegrees(var1 - var0);
        return var0 + MathHelper.clamp(delta * var2, -var3, var3);
    }

    public static float rwJitter(float var0, float var1, float var2) {
        return var0 + MathHelper.lerp(ThreadLocalRandom.current().nextFloat(), var1, var2);
    }

    @Override
    public void onRotation(AttackAura attackAura, LivingEntity target, Vec3d predictedAimPoint, boolean isOutOfReach) {
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        if (this.minValue != target.getId()) {
            this.minValue = target.getId();
            this.floatValue3 = 0.42F + threadLocalRandom.nextFloat() * 0.3F;
            this.floatValue4 = (threadLocalRandom.nextBoolean() ? 1.0F : -1.0F) * threadLocalRandom.nextFloat() * 0.05F;
            this.floatValue5 = (threadLocalRandom.nextBoolean() ? 1.0F : -1.0F) * (0.03F + threadLocalRandom.nextFloat() * 0.02F);
        }

        float yaw = mc.player.getYaw();
        float pitch = mc.player.getPitch();
        float f2 = isOutOfReach ? target.getStandingEyeHeight() * 0.92F : target.getHeight() * this.floatValue3;
        Vec3d vec = target.getEntityPos().add((double)this.floatValue4, (double)f2, (double)this.floatValue5);
        if (isOutOfReach) {
            vec = vec.add(attackAura.targetMotion);
        }

        Rotation rotation = Rotation.between(mc.player.getEyePos(), vec);
        float f3 = isOutOfReach ? 0.7F : 0.45F;
        float f4 = isOutOfReach ? 0.35F : 1.0F;
        this.floatValue = this.floatValue + ((float)threadLocalRandom.nextDouble(-0.6F, 0.6F) - this.floatValue) * 0.15F;
        this.floatValue2 = this.floatValue2 + ((float)threadLocalRandom.nextDouble(-0.4F, 0.4F) - this.floatValue2) * 0.15F;
        float aimYaw = yaw + MathHelper.wrapDegrees(rotation.yaw - yaw) * f3 + this.floatValue * f4;
        float clamped = MathHelper.clamp(pitch + (rotation.pitch - pitch) * f3 + this.floatValue2 * f4, -89.9F, 89.9F);
        if (isOutOfReach && !attackAura.lookHits(aimYaw, clamped)) {
            aimYaw = attackAura.aimYaw;
            clamped = attackAura.aimPitch;
        }

        AuraRotation.rotate(aimYaw, clamped);
    }
}
