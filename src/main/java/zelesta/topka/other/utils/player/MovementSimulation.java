package zelesta.topka.other.utils.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.attribute.EntityAttributes;

@Environment(EnvType.CLIENT)
public final class MovementSimulation {
    private MovementSimulation() {
    }

    public static Vec3d calculateGlidingVelocity(PlayerEntity var0, Vec3d var1, Vec3d var2) {
        double d0 = 0.08;
        if (var1.y <= 0.0 && var0.hasStatusEffect(StatusEffects.SLOW_FALLING)) {
            d0 = 0.01;
        }

        float f = var0.getPitch() * (float) (Math.PI / 180.0);
        double d1 = Math.sqrt(var2.x * var2.x + var2.z * var2.z);
        double d2 = var1.horizontalLength();
        float f1 = MathHelper.cos((double)f);
        f1 = (float)((double)f1 * (double)f1 * Math.min(1.0, var2.length() / 0.4));
        Vec3d vec3d = var1.add(0.0, d0 * (-1.0 + (double)f1 * 0.75), 0.0);
        if (vec3d.y < 0.0 && d1 > 0.0) {
            double d3 = vec3d.y * -0.1 * (double)f1;
            vec3d = vec3d.add(var2.x * d3 / d1, d3, var2.z * d3 / d1);
        }

        if (f < 0.0F && d1 > 0.0) {
            double d4 = d2 * (double)(-MathHelper.sin((double)f)) * 0.04;
            vec3d = vec3d.add(-var2.x * d4 / d1, d4 * 3.2, -var2.z * d4 / d1);
        }

        if (d1 > 0.0) {
            vec3d = vec3d.add((var2.x / d1 * d2 - vec3d.x) * 0.1, 0.0, (var2.z / d1 * d2 - vec3d.z) * 0.1);
        }

        return vec3d.multiply(0.99, 0.98, 0.99);
    }

    public static Vec3d simulateTravelInFluidVelocity(PlayerEntity var0, Vec3d var1, boolean var2, boolean var3) {
        double d0 = 0.08;
        boolean flag = var1.y <= 0.0;
        if (flag && var0.hasStatusEffect(StatusEffects.SLOW_FALLING)) {
            d0 = 0.01;
        }

        if (var2 && var0.shouldSwimInFluids()) {
            float f = var0.isSprinting() ? 0.9F : 0.8F;
            float f1 = (float)var0.getAttributeValue(EntityAttributes.WATER_MOVEMENT_EFFICIENCY);
            if (!var0.isOnGround()) {
                f1 *= 0.5F;
            }

            if (f1 > 0.0F) {
                f += (0.54600006F - f) * f1 / 3.0F;
            }

            if (var0.hasStatusEffect(StatusEffects.DOLPHINS_GRACE)) {
                f = 0.96F;
            }

            var1 = var1.multiply((double)f, 0.8, (double)f);
            return var0.applyFluidMovingSpeed(d0, flag, var1);
        } else {
            if (var3 && var0.shouldSwimInFluids()) {
                if (var0.getFluidHeight(FluidTags.LAVA) <= var0.getSwimHeight()) {
                    var1 = var1.multiply(0.5, 0.8, 0.5);
                    var1 = var0.applyFluidMovingSpeed(d0, flag, var1);
                } else {
                    var1 = var1.multiply(0.5);
                }

                if (!var0.hasNoGravity()) {
                    var1 = var1.add(0.0, -d0 / 4.0, 0.0);
                }
            }

            return var1;
        }
    }
}
