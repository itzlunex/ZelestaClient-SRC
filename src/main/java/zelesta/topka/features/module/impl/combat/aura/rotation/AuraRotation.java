package zelesta.topka.features.module.impl.combat.aura.rotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public interface AuraRotation extends IMinecraft {
    int AURA_PRIORITY = 15;

    default void reset() {
    }

    static void rotate(float yaw, float pitch) {
        rotate(yaw, pitch, 1);
    }

    static void rotate(float yaw, float var1, float yawSpeed, float pitchSpeed, float yawReturnSpeed) {
        RotationComponent.update(new Rotation(yaw, MathHelper.clamp(var1, -90.0F, 90.0F)), yawSpeed, pitchSpeed, yawReturnSpeed, yawReturnSpeed, 1, 15, false);
    }

    static void rotate(float yaw, float pitch, int timeout) {
        RotationComponent.update(new Rotation(yaw, MathHelper.clamp(pitch, -90.0F, 90.0F)), 180.0F, 180.0F, 45.0F, 45.0F, timeout, 15, false);
    }

    default void onIdle(AttackAura attackAura) {
    }

    default boolean canHit(AttackAura attackAura) {
        return true;
    }

    default void afterAttack(AttackAura attackAura) {
    }

    default boolean consumeExtraAttack() {
        return false;
    }

    default void beforeAttack(AttackAura attackAura) {
    }

    default void onFrame(AttackAura attackAura, LivingEntity target) {
    }

    default boolean silent() {
        return false;
    }

    default boolean allowsAttack(AttackAura attackAura, LivingEntity target) {
        return true;
    }

    void onRotation(AttackAura attackAura, LivingEntity target, Vec3d predictedAimPoint, boolean isOutOfReach);

    default void onAttack() {
    }
}
