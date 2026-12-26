package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import zelesta.topka.features.module.impl.combat.MaceElytraTarget;
import zelesta.topka.features.module.impl.movement.ElytraBoost;
import zelesta.topka.features.module.impl.movement.SuperFirework;

@Environment(EnvType.CLIENT)
@Mixin({FireworkRocketEntity.class})
public class FireworkRocketEntityMixin {
    @Shadow
    private LivingEntity shooter;

    @Redirect(
        method = {"tick"},
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/util/math/Vec3d;add(DDD)Lnet/minecraft/util/math/Vec3d;",
            ordinal = 0
        )
    )
    private Vec3d zelesta$boostFirework(Vec3d var1, double var2, double var4, double var6) {
        Vec3d vec3d = var1.add(var2, var4, var6);
        if (this.shooter != null && this.shooter == MinecraftClient.getInstance().player) {
            ElytraBoost elytraboost = ElytraBoost.get();
            MaceElytraTarget maceelytratarget = MaceElytraTarget.get();
            if (maceelytratarget != null && maceelytratarget.controlsBoost()) {
                vec3d = maceelytratarget.rocketVelocity(var1);
            } else if (elytraboost != null && elytraboost.isEnabled()) {
                vec3d = elytraboost.getFireworkBoost(vec3d);
            }

            SuperFirework superfirework = SuperFirework.get();
            if (superfirework != null && superfirework.isEnabled()) {
                vec3d = superfirework.limitFireworkBoost(vec3d);
            }

            return vec3d;
        } else {
            return vec3d;
        }
    }
}
