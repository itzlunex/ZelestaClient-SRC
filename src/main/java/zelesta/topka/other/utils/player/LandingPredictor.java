package zelesta.topka.other.utils.player;

import java.util.ArrayList;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.fluid.FluidState;
import net.minecraft.entity.attribute.EntityAttributes;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public final class LandingPredictor implements IMinecraft {
    private static final double DOUBLE_VALUE = 0.98;
    private static final double DOUBLE_VALUE_2 = 1.0E-5;
    private static final double DOUBLE_VALUE_3 = 1.0E-12;
    private static final int INT_VALUE = 400;

    private LandingPredictor() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static Optional<Vec3d> findLandingPosition(PlayerEntity player, World world) {
        if (world == null || player.isOnGround()) {
            return Optional.empty();
        } else if (player.getAbilities().flying) {
            return Optional.empty();
        } else if (player.isGliding()) {
            return Optional.empty();
        } else if (player.hasVehicle()) {
            return Optional.empty();
        } else if (player.isClimbing()) {
            return Optional.empty();
        } else if (player.hasStatusEffect(StatusEffects.LEVITATION)) {
            return Optional.empty();
        } else if (!player.isTouchingWater() && !player.isInLava()) {
            double attributeValue = player.getAttributeValue(EntityAttributes.GRAVITY);
            Box box = player.getBoundingBox();
            Vec3d velocity = player.getVelocity();
            double d1 = 0.0;
            double d2 = 0.0;
            double d3 = 0.0;
            ArrayList list = new ArrayList();

            for (int i = 0; i < 400; i++) {
                double d4 = velocity.x * 0.98;
                double d5 = (velocity.y - attributeValue) * 0.98;
                double d6 = velocity.z * 0.98;
                Vec3d vec = new Vec3d(d4, d5, d6);
                Box box1 = box.offset(d1, d2, d3);
                Vec3d vec2 = Entity.adjustMovementForCollisions(player, vec, box1, world, list);
                if (vec.y < -1.0E-5 && vec2.y > vec.y + 1.0E-5) {
                    return Optional.of(player.getEntityPos().add(d1 + vec2.x, d2 + vec2.y, d3 + vec2.z));
                }

                d1 += vec2.x;
                d2 += vec2.y;
                d3 += vec2.z;
                Box box2 = box.offset(d1, d2, d3);
                if (touchesWater(world, box2)) {
                    return Optional.of(player.getEntityPos().add(d1, d2, d3));
                }

                if (Math.abs(vec2.x - vec.x) > 1.0E-5) {
                    velocity = new Vec3d(0.0, velocity.y, velocity.z);
                }

                if (Math.abs(vec2.y - vec.y) > 1.0E-5) {
                    velocity = new Vec3d(velocity.x, 0.0, velocity.z);
                }

                if (Math.abs(vec2.z - vec.z) > 1.0E-5) {
                    velocity = new Vec3d(velocity.x, velocity.y, 0.0);
                }

                if (velocity.lengthSquared() < 1.0E-12 && vec.y >= -1.0E-5) {
                    break;
                }
            }

            return Optional.of(player.getEntityPos().add(d1, d2, d3));
        } else {
            return Optional.empty();
        }
    }

    public static Optional<Vec3d> findLandingPosition() {
        return mc.player != null && mc.world != null ? findLandingPosition(mc.player, mc.world) : Optional.empty();
    }

    public static boolean isAboutToLandOrGetCaught() {
        return mc.player != null && mc.world != null ? isAboutToLandOrGetCaught(mc.player, mc.world) : false;
    }

    public static boolean isAboutToLandOrGetCaught(Entity player, World world) {
        if (world != null && !player.isOnGround()) {
            double attributeValue = player instanceof LivingEntity living ? living.getAttributeValue(EntityAttributes.GRAVITY) : 0.08;
            Vec3d velocity = player.getVelocity();
            double d1 = 0.0;

            for (int i = 0; i < 2; i++) {
                double d2 = (velocity.y - attributeValue) * 0.98;
                Box box = player.getBoundingBox().offset(0.0, d1, 0.0);
                Box box1 = box.offset(0.0, d2, 0.0);
                if (d2 < 0.0 && blocksLanding(world, box, box1)) {
                    return true;
                }

                d1 += d2;
                velocity = new Vec3d(velocity.x, d2, velocity.z);
            }

            return false;
        } else {
            return false;
        }
    }

    public static boolean isHoldingMace() {
        return mc.player != null && mc.player.getMainHandStack().isOf(Items.MACE);
    }

    public static double getFallDistance() {
        return mc.player == null ? 0.0 : mc.player.fallDistance;
    }

    public static boolean canMaceCrit() {
        return mc.player != null && mc.player.fallDistance > 1.5 && !mc.player.isOnGround() && !mc.player.isGliding();
    }

    private static boolean touchesWater(World world, Box box2) {
        for (BlockPos pos : BlockPos.iterate(
            (int)Math.floor(box2.minX),
            (int)Math.floor(box2.minY),
            (int)Math.floor(box2.minZ),
            (int)Math.floor(box2.maxX),
            (int)Math.floor(box2.maxY),
            (int)Math.floor(box2.maxZ)
        )) {
            FluidState fluidState = world.getFluidState(pos);
            if (fluidState.isIn(FluidTags.WATER) || fluidState.isIn(FluidTags.LAVA)) {
                return true;
            }
        }

        return false;
    }

    private static boolean blocksLanding(World world, Box box, Box box1) {
        double minY = Math.min(box.minY, box1.minY);
        double maxY = Math.max(box.maxY, box1.maxY);

        for (BlockPos pos : BlockPos.iterate(
            (int)Math.floor(box.minX),
            (int)Math.floor(minY),
            (int)Math.floor(box.minZ),
            (int)Math.floor(box.maxX),
            (int)Math.floor(maxY),
            (int)Math.floor(box.maxZ)
        )) {
            BlockState blockState = world.getBlockState(pos);
            if (!blockState.isOf(Blocks.COBWEB) && !blockState.isOf(Blocks.SWEET_BERRY_BUSH)) {
                FluidState fluidState = world.getFluidState(pos);
                if (!fluidState.isIn(FluidTags.WATER) && !fluidState.isIn(FluidTags.LAVA)) {
                    continue;
                }

                return true;
            }

            return true;
        }

        return false;
    }
}
