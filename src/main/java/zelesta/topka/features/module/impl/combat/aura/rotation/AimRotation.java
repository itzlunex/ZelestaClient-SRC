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

    public void aim(AttackAura var1, LivingEntity var2, Vec3d var3) {
        int i = mc.player.isGliding() ? 17 : 15;
        Rotation rotation = new Rotation(var1.aimYaw, var1.aimPitch);
        double d0 = (double)var1.range.getValue().floatValue();
        boolean flag = var1.throughWalls.getValue();
        Box box = var2.getBoundingBox();
        if (!mc.player.isGliding()) {
            Rotation rotation1 = priv_teu(var3, box, 0.2, rotation);
            rotation = AuraRaycast.hits(var3, var2, rotation1.yaw, rotation1.pitch, d0, flag) ? rotation1 : priv_teu(var3, box, 0.04, rotation);
        }

        if (!flag && box.squaredMagnitude(var3) <= d0 * d0 && !AuraRaycast.hits(var3, var2, rotation.yaw, rotation.pitch, d0, false)) {
            Rotation rotation2 = AuraRaycast.nearestHitRotation(var2, var3, rotation.yaw, rotation.pitch, d0, false, 0.04);
            if (rotation2 != null) {
                rotation = rotation2;
            }
        }

        var1.aimYaw = rotation.yaw;
        var1.aimPitch = rotation.pitch;
        RotationComponent.update(rotation, 180.0F, 180.0F, 180.0F, 180.0F, 1, i, false);
    }

    private static Rotation priv_teu(Vec3d var0, Box var1, double var2, Rotation var4) {
        Box box = var2 == 0.2
            ? var1.expand(
                -Math.min(var2, var1.getLengthX() / 3.0), -Math.min(var2, var1.getLengthY() / 4.0), -Math.min(var2, var1.getLengthZ() / 3.0)
            )
            : var1.expand(
                (double)(-priv_beu((float)var1.getLengthX())),
                (double)(-priv_beu((float)var1.getLengthY())),
                (double)(-priv_beu((float)var1.getLengthZ()))
            );
        Vec3d vec3d = RotationMathUtil.getClosestVec(var0, box);
        return vec3d.squaredDistanceTo(var0) > 1.0E-6 ? Rotation.between(var0, vec3d) : var4;
    }

    private static float priv_beu(float var0) {
        return Math.min(0.04F, Math.max(0.0F, var0 / 3.0F));
    }

    @Override
    public void onRotation(AttackAura var1, LivingEntity var2, Vec3d var3, boolean var4) {
        this.aim(var1, var2, mc.player.isGliding() ? var1.aimEye : mc.player.getEyePos());
    }
}
