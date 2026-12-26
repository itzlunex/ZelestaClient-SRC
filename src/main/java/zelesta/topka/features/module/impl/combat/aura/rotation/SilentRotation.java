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
    public Rotation movementRotation(LivingEntity var1, double var2, boolean var4) {
        Vec3d vec3d = mc.player.getEyePos();
        Vec3d vec3d1 = AuraRaycast.findAimPoint(var1, var1.getEntityPos(), var2, var4, Vec3d.ZERO);
        return vec3d1 == null ? null : Rotation.between(vec3d, vec3d1);
    }

    @Override
    public boolean silent() {
        return true;
    }

    @Override
    public void onRotation(AttackAura var1, LivingEntity var2, Vec3d var3, boolean var4) {
    }
}
