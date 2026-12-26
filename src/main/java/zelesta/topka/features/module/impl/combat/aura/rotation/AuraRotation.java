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

    static void rotate(float var0, float var1) {
        rotate(var0, var1, 1);
    }

    static void rotate(float var0, float var1, float var2, float var3, float var4) {
        RotationComponent.update(new Rotation(var0, MathHelper.clamp(var1, -90.0F, 90.0F)), var2, var3, var4, var4, 1, 15, false);
    }

    static void rotate(float var0, float var1, int var2) {
        RotationComponent.update(new Rotation(var0, MathHelper.clamp(var1, -90.0F, 90.0F)), 180.0F, 180.0F, 45.0F, 45.0F, var2, 15, false);
    }

    default void onIdle(AttackAura var1) {
    }

    default boolean canHit(AttackAura var1) {
        return true;
    }

    default void afterAttack(AttackAura var1) {
    }

    default boolean consumeExtraAttack() {
        return false;
    }

    default void beforeAttack(AttackAura var1) {
    }

    default void onFrame(AttackAura var1, LivingEntity var2) {
    }

    default boolean silent() {
        return false;
    }

    default boolean allowsAttack(AttackAura var1, LivingEntity var2) {
        return true;
    }

    void onRotation(AttackAura var1, LivingEntity var2, Vec3d var3, boolean var4);

    default void onAttack() {
    }
}
