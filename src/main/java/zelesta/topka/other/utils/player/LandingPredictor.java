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

    public static Optional<Vec3d> findLandingPosition(PlayerEntity var0, World var1) {
        if (var1 == null || var0.isOnGround()) {
            return Optional.empty();
        } else if (var0.getAbilities().flying) {
            return Optional.empty();
        } else if (var0.isGliding()) {
            return Optional.empty();
        } else if (var0.hasVehicle()) {
            return Optional.empty();
        } else if (var0.isClimbing()) {
            return Optional.empty();
        } else if (var0.hasStatusEffect(StatusEffects.LEVITATION)) {
            return Optional.empty();
        } else if (!var0.isTouchingWater() && !var0.isInLava()) {
            double d0 = var0.getAttributeValue(EntityAttributes.GRAVITY);
            Box box = var0.getBoundingBox();
            Vec3d vec3d = var0.getVelocity();
            double d1 = 0.0;
            double d2 = 0.0;
            double d3 = 0.0;
            ArrayList arraylist = new ArrayList();

            for (int i = 0; i < 400; i++) {
                double d4 = vec3d.x * 0.98;
                double d5 = (vec3d.y - d0) * 0.98;
                double d6 = vec3d.z * 0.98;
                Vec3d vec3d1 = new Vec3d(d4, d5, d6);
                Box box1 = box.offset(d1, d2, d3);
                Vec3d vec3d2 = Entity.adjustMovementForCollisions(var0, vec3d1, box1, var1, arraylist);
                if (vec3d1.y < -1.0E-5 && vec3d2.y > vec3d1.y + 1.0E-5) {
                    return Optional.of(var0.getEntityPos().add(d1 + vec3d2.x, d2 + vec3d2.y, d3 + vec3d2.z));
                }

                d1 += vec3d2.x;
                d2 += vec3d2.y;
                d3 += vec3d2.z;
                Box box2 = box.offset(d1, d2, d3);
                if (priv_tqz(var1, box2)) {
                    return Optional.of(var0.getEntityPos().add(d1, d2, d3));
                }

                if (Math.abs(vec3d2.x - vec3d1.x) > 1.0E-5) {
                    vec3d = new Vec3d(0.0, vec3d.y, vec3d.z);
                }

                if (Math.abs(vec3d2.y - vec3d1.y) > 1.0E-5) {
                    vec3d = new Vec3d(vec3d.x, 0.0, vec3d.z);
                }

                if (Math.abs(vec3d2.z - vec3d1.z) > 1.0E-5) {
                    vec3d = new Vec3d(vec3d.x, vec3d.y, 0.0);
                }

                if (vec3d.lengthSquared() < 1.0E-12 && vec3d1.y >= -1.0E-5) {
                    break;
                }
            }

            return Optional.of(var0.getEntityPos().add(d1, d2, d3));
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

    public static boolean isAboutToLandOrGetCaught(Entity var0, World var1) {
        if (var1 != null && !var0.isOnGround()) {
            double d0 = var0 instanceof LivingEntity livingentity ? livingentity.getAttributeValue(EntityAttributes.GRAVITY) : 0.08;
            Vec3d vec3d = var0.getVelocity();
            double d1 = 0.0;

            for (int i = 0; i < 2; i++) {
                double d2 = (vec3d.y - d0) * 0.98;
                Box box = var0.getBoundingBox().offset(0.0, d1, 0.0);
                Box box1 = box.offset(0.0, d2, 0.0);
                if (d2 < 0.0 && priv_cqz(var1, box, box1)) {
                    return true;
                }

                d1 += d2;
                vec3d = new Vec3d(vec3d.x, d2, vec3d.z);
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

    private static boolean priv_tqz(World var0, Box var1) {
        for (BlockPos blockpos : BlockPos.iterate(
            (int)Math.floor(var1.minX),
            (int)Math.floor(var1.minY),
            (int)Math.floor(var1.minZ),
            (int)Math.floor(var1.maxX),
            (int)Math.floor(var1.maxY),
            (int)Math.floor(var1.maxZ)
        )) {
            FluidState fluidstate = var0.getFluidState(blockpos);
            if (fluidstate.isIn(FluidTags.WATER) || fluidstate.isIn(FluidTags.LAVA)) {
                return true;
            }
        }

        return false;
    }

    private static boolean priv_cqz(World var0, Box var1, Box var2) {
        double d0 = Math.min(var1.minY, var2.minY);
        double d1 = Math.max(var1.maxY, var2.maxY);

        for (BlockPos blockpos : BlockPos.iterate(
            (int)Math.floor(var1.minX),
            (int)Math.floor(d0),
            (int)Math.floor(var1.minZ),
            (int)Math.floor(var1.maxX),
            (int)Math.floor(d1),
            (int)Math.floor(var1.maxZ)
        )) {
            BlockState blockstate = var0.getBlockState(blockpos);
            if (!blockstate.isOf(Blocks.COBWEB) && !blockstate.isOf(Blocks.SWEET_BERRY_BUSH)) {
                FluidState fluidstate = var0.getFluidState(blockpos);
                if (!fluidstate.isIn(FluidTags.WATER) && !fluidstate.isIn(FluidTags.LAVA)) {
                    continue;
                }

                return true;
            }

            return true;
        }

        return false;
    }
}
