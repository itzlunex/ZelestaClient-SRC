package zelesta.topka.other.utils.player;

import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.entity.EntityPose;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public final class PlayerIntersectionUtil implements IMinecraft {
    private static int intValue = 0;

    private PlayerIntersectionUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static boolean hasMovementRestrictions() {
        return mc.player.hasStatusEffect(StatusEffects.BLINDNESS)
            || mc.player.hasStatusEffect(StatusEffects.LEVITATION)
            || isPlayerInBlock(Blocks.COBWEB)
            || mc.player.isSubmergedInWater()
            || mc.player.isInLava()
            || mc.player.isClimbing()
            || !canChangeIntoPose(EntityPose.STANDING) && mc.player.isInSneakingPose()
            || mc.player.getAbilities().flying;
    }

    public static boolean isBox(Box var0, Predicate<BlockPos> var1) {
        return BlockPos.stream(var0).anyMatch(var1);
    }

    public static void attackEntity(Entity var0) {
        mc.interactionManager.attackEntity(mc.player, var0);
        mc.player.swingHand(Hand.MAIN_HAND);
        intValue++;
    }

    public static boolean canChangeIntoPose(EntityPose var0) {
        return mc.player
            .getEntityWorld()
            .isSpaceEmpty(mc.player, mc.player.getDimensions(var0).getBoxAt(mc.player.getEntityPos()).contract(1.0E-7));
    }

    public static boolean isBoxInBlock(Box var0, Block var1) {
        return isBox(var0, var1xx -> mc.world.getBlockState(var1xx).getBlock().equals(var1));
    }

    public static boolean isPlayerInBlock(Block var0) {
        return isBoxInBlock(mc.player.getBoundingBox().expand(-0.001), var0);
    }
}
