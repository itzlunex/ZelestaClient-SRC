package zelesta.topka.features.module.impl.combat.aura.rotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.utils.aura.AuraRaycast;

@Environment(EnvType.CLIENT)
public class SilentRotation implements AuraRotation {
    public Rotation movementRotation(LivingEntity target, double aimDistance, boolean throughWalls) {
        Vec3d eyePos = mc.player.getEyePos();
        Vec3d aimPoint = AuraRaycast.findAimPoint(target, target.getEntityPos(), aimDistance, throughWalls, Vec3d.ZERO);
        return aimPoint == null ? null : Rotation.between(eyePos, aimPoint);
    }

    @Override
    public boolean silent() {
        return true;
    }

    @Override
    public void onRotation(AttackAura attackAura, LivingEntity target, Vec3d predictedAimPoint, boolean isOutOfReach) {
    }
}
