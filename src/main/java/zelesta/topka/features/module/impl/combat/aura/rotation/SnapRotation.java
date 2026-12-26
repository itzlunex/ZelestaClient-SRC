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

    private static float priv_pex(float var0) {
        return MathHelper.lerp(MathHelper.clamp(var0, 0.0F, 1.0F), 60.0F, 120.0F);
    }

    @Override
    public void onRotation(AttackAura var1, LivingEntity var2, Vec3d var3, boolean var4) {
        if (var4 || var1.msSinceAttack() < 50L) {
            float f = priv_pex(ThreadLocalRandom.current().nextFloat());
            RotationComponent.update(new Rotation(var1.aimYaw, var1.aimPitch), 180.0F, 180.0F, f, f, 1, 15, false);
        }
    }
}
