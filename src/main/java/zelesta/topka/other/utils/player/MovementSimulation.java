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

    public static Vec3d calculateGlidingVelocity(PlayerEntity player, Vec3d velocity, Vec3d vec) {
        double d0 = 0.08;
        if (velocity.y <= 0.0 && player.hasStatusEffect(StatusEffects.SLOW_FALLING)) {
            d0 = 0.01;
        }

        float f = player.getPitch() * (float) (Math.PI / 180.0);
        double length = Math.sqrt(vec.x * vec.x + vec.z * vec.z);
        double d2 = velocity.horizontalLength();
        float cos = MathHelper.cos((double)f);
        cos = (float)((double)cos * (double)cos * Math.min(1.0, vec.length() / 0.4));
        Vec3d vec2 = velocity.add(0.0, d0 * (-1.0 + (double)cos * 0.75), 0.0);
        if (vec2.y < 0.0 && length > 0.0) {
            double d3 = vec2.y * -0.1 * (double)cos;
            vec2 = vec2.add(vec.x * d3 / length, d3, vec.z * d3 / length);
        }

        if (f < 0.0F && length > 0.0) {
            double d4 = d2 * (double)(-MathHelper.sin((double)f)) * 0.04;
            vec2 = vec2.add(-vec.x * d4 / length, d4 * 3.2, -vec.z * d4 / length);
        }

        if (length > 0.0) {
            vec2 = vec2.add((vec.x / length * d2 - vec2.x) * 0.1, 0.0, (vec.z / length * d2 - vec2.z) * 0.1);
        }

        return vec2.multiply(0.99, 0.98, 0.99);
    }

    public static Vec3d simulateTravelInFluidVelocity(PlayerEntity player, Vec3d velocity, boolean isTouchingWater, boolean isInLava) {
        double d0 = 0.08;
        boolean flag = velocity.y <= 0.0;
        if (flag && player.hasStatusEffect(StatusEffects.SLOW_FALLING)) {
            d0 = 0.01;
        }

        if (isTouchingWater && player.shouldSwimInFluids()) {
            float f = player.isSprinting() ? 0.9F : 0.8F;
            float attributeValue = (float)player.getAttributeValue(EntityAttributes.WATER_MOVEMENT_EFFICIENCY);
            if (!player.isOnGround()) {
                attributeValue *= 0.5F;
            }

            if (attributeValue > 0.0F) {
                f += (0.54600006F - f) * attributeValue / 3.0F;
            }

            if (player.hasStatusEffect(StatusEffects.DOLPHINS_GRACE)) {
                f = 0.96F;
            }

            velocity = velocity.multiply((double)f, 0.8, (double)f);
            return player.applyFluidMovingSpeed(d0, flag, velocity);
        } else {
            if (isInLava && player.shouldSwimInFluids()) {
                if (player.getFluidHeight(FluidTags.LAVA) <= player.getSwimHeight()) {
                    velocity = velocity.multiply(0.5, 0.8, 0.5);
                    velocity = player.applyFluidMovingSpeed(d0, flag, velocity);
                } else {
                    velocity = velocity.multiply(0.5);
                }

                if (!player.hasNoGravity()) {
                    velocity = velocity.add(0.0, -d0 / 4.0, 0.0);
                }
            }

            return velocity;
        }
    }
}
