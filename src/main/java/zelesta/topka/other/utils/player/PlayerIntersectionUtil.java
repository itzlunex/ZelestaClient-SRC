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

    public static boolean isBox(Box box, Predicate<BlockPos> predicate) {
        return BlockPos.stream(box).anyMatch(predicate);
    }

    public static void attackEntity(Entity entity) {
        mc.interactionManager.attackEntity(mc.player, entity);
        mc.player.swingHand(Hand.MAIN_HAND);
        intValue++;
    }

    public static boolean canChangeIntoPose(EntityPose standing) {
        return mc.player
            .getEntityWorld()
            .isSpaceEmpty(mc.player, mc.player.getDimensions(standing).getBoxAt(mc.player.getEntityPos()).contract(1.0E-7));
    }

    public static boolean isBoxInBlock(Box box, Block cobweb) {
        return isBox(box, pos -> mc.world.getBlockState(pos).getBlock().equals(cobweb));
    }

    public static boolean isPlayerInBlock(Block cobweb) {
        return isBoxInBlock(mc.player.getBoundingBox().expand(-0.001), cobweb);
    }
}
