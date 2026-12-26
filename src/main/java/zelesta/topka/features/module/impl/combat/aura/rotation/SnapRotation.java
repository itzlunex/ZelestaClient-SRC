package zelesta.topka.features.module.impl.combat.aura.rotation;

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
public class SnapRotation implements AuraRotation {
    private static final long LONG_VALUE = 50L;

    private static float speedFor(float var0) {
        return MathHelper.lerp(MathHelper.clamp(var0, 0.0F, 1.0F), 60.0F, 120.0F);
    }

    @Override
    public void onRotation(AttackAura attackAura, LivingEntity target, Vec3d predictedAimPoint, boolean isOutOfReach) {
        if (isOutOfReach || attackAura.msSinceAttack() < 50L) {
            float yawReturnSpeed = speedFor(ThreadLocalRandom.current().nextFloat());
            RotationComponent.update(new Rotation(attackAura.aimYaw, attackAura.aimPitch), 180.0F, 180.0F, yawReturnSpeed, yawReturnSpeed, 1, 15, false);
        }
    }
}
