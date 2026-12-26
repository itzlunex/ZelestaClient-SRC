package zelesta.topka.features.module.impl.combat.aura.rotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.utils.aura.AuraRaycast;
import zelesta.topka.other.utils.math.RotationMathUtil;

@Environment(EnvType.CLIENT)
public class AimRotation implements AuraRotation {
    private static final int INT_VALUE = 15;
    private static final int INT_VALUE_2 = 17;
    private static final float FLOAT_VALUE = 180.0F;
    private static final double DOUBLE_VALUE = 0.04;
    private static final double DOUBLE_VALUE_2 = 0.2;

    public void aim(AttackAura attackAura, LivingEntity target, Vec3d eyePos) {
        int priority = mc.player.isGliding() ? 17 : 15;
        Rotation rotation = new Rotation(attackAura.aimYaw, attackAura.aimPitch);
        double range = (double)attackAura.range.getValue().floatValue();
        boolean throughWalls = attackAura.throughWalls.getValue();
        Box box = target.getBoundingBox();
        if (!mc.player.isGliding()) {
            Rotation rotation2 = rotationToBox(eyePos, box, 0.2, rotation);
            rotation = AuraRaycast.hits(eyePos, target, rotation2.yaw, rotation2.pitch, range, throughWalls) ? rotation2 : rotationToBox(eyePos, box, 0.04, rotation);
        }

        if (!throughWalls && box.squaredMagnitude(eyePos) <= range * range && !AuraRaycast.hits(eyePos, target, rotation.yaw, rotation.pitch, range, false)) {
            Rotation rotation2 = AuraRaycast.nearestHitRotation(target, eyePos, rotation.yaw, rotation.pitch, range, false, 0.04);
            if (rotation2 != null) {
                rotation = rotation2;
            }
        }

        attackAura.aimYaw = rotation.yaw;
        attackAura.aimPitch = rotation.pitch;
        RotationComponent.update(rotation, 180.0F, 180.0F, 180.0F, 180.0F, 1, priority, false);
    }

    private static Rotation rotationToBox(Vec3d eyePos, Box box2, double var2, Rotation rotation) {
        Box box = var2 == 0.2
            ? box2.expand(
                -Math.min(var2, box2.getLengthX() / 3.0), -Math.min(var2, box2.getLengthY() / 4.0), -Math.min(var2, box2.getLengthZ() / 3.0)
            )
            : box2.expand(
                (double)(-clampJitter((float)box2.getLengthX())),
                (double)(-clampJitter((float)box2.getLengthY())),
                (double)(-clampJitter((float)box2.getLengthZ()))
            );
        Vec3d closestVec = RotationMathUtil.getClosestVec(eyePos, box);
        return closestVec.squaredDistanceTo(eyePos) > 1.0E-6 ? Rotation.between(eyePos, closestVec) : rotation;
    }

    private static float clampJitter(float var0) {
        return Math.min(0.04F, Math.max(0.0F, var0 / 3.0F));
    }

    @Override
    public void onRotation(AttackAura attackAura, LivingEntity target, Vec3d predictedAimPoint, boolean isOutOfReach) {
        this.aim(attackAura, target, mc.player.isGliding() ? attackAura.aimEye : mc.player.getEyePos());
    }
}
