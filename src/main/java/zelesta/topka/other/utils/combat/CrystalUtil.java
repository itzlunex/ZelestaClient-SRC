package zelesta.topka.other.utils.combat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.impl.combat.AutoTotem;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.math.GcdUtil;

@Environment(EnvType.CLIENT)
public class CrystalUtil implements IMinecraft {
    private static final Direction[] DIRECTIONS = new Direction[]{
        Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN
    };
    private static final double DOUBLE_VALUE = 0.0311;
    private static final int INT_VALUE = 20;
    private static Module currentPlacer;

    public static boolean place(BlockHitResult hit, int slot, boolean swing, Module currentPlacer) {
        boolean[] aboolean = new boolean[1];
        withPlacer(currentPlacer, () -> aboolean[0] = place(hit, slot, swing));
        return aboolean[0];
    }

    public static boolean place(BlockHitResult hit, int slot, boolean swing) {
        if (mc.player != null && mc.interactionManager != null && slot != -1 && !AutoTotem.get().isSwapping()) {
            int selectedSlot = mc.player.getInventory().getSelectedSlot();
            boolean flag = selectedSlot != slot;
            if (flag) {
                mc.player.getInventory().setSelectedSlot(slot);
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(slot));
            }

            ActionResult actionResult = mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
            boolean isAccepted = actionResult.isAccepted();
            if (isAccepted && swing) {
                mc.player.swingHand(Hand.MAIN_HAND);
            }

            if (flag) {
                mc.player.getInventory().setSelectedSlot(selectedSlot);
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(selectedSlot));
            }

            return isAccepted;
        } else {
            return false;
        }
    }

    public static boolean attackBlockingCrystals(List<BlockPos> list) {
        if (mc.player == null) {
            return false;
        } else {
            for (BlockPos pos : list) {
                EndCrystalEntity endCrystalEntity = mc.world
                    .getOtherEntities(null, new Box(pos), entity -> entity instanceof EndCrystalEntity)
                    .stream()
                    .map(entity -> (EndCrystalEntity)entity)
                    .findFirst()
                    .orElse(null);
                if (endCrystalEntity != null) {
                    mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(endCrystalEntity, mc.player.isSneaking()));
                    mc.player.networkHandler.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
                    return true;
                }
            }

            return false;
        }
    }

    public static void aimAngles(float[] var0) {
        RotationComponent.update(new Rotation(var0[0], var0[1]), 180.0F, 180.0F, 0, 20);
    }

    public static PlayerEntity findTarget(float var0) {
        if (mc.player != null && mc.world != null) {
            PlayerEntity player = null;
            double squaredDistance = (double)(var0 * var0);

            for (PlayerEntity player2 : mc.world.getPlayers()) {
                if (player2 != mc.player
                    && !player2.isSpectator()
                    && player2.isAlive()
                    && !Client.get().friendManager().isFriend(player2.getName().getString())) {
                    double squaredDistance2 = player2.squaredDistanceTo(mc.player);
                    if (squaredDistance2 < squaredDistance) {
                        squaredDistance = squaredDistance2;
                        player = player2;
                    }
                }
            }

            return player;
        } else {
            return null;
        }
    }

    public static boolean canPlaceAt(BlockPos pos) {
        if (mc.world != null && mc.world.isInBuildLimit(pos)) {
            BlockState blockState = mc.world.getBlockState(pos);
            return !blockState.isAir() && !blockState.isReplaceable()
                ? false
                : mc.world
                    .getOtherEntities(null, new Box(pos), entity -> !entity.isSpectator() && (entity instanceof LivingEntity || entity instanceof EndCrystalEntity))
                    .isEmpty();
        } else {
            return false;
        }
    }

    public static float[] anglesTo(Vec3d pos) {
        Vec3d vec = pos.subtract(mc.player.getEyePos());
        float f = (float)Math.toDegrees(Math.atan2(vec.z, vec.x)) - 90.0F;
        float clamped = (float)MathHelper.clamp(-Math.toDegrees(Math.atan2(vec.y, Math.hypot(vec.x, vec.z))), -90.0, 90.0);
        return new float[]{MathHelper.wrapDegrees(f), clamped};
    }

    private static boolean isFaceVisible(BlockPos enemyAnchor, Direction direction, Vec3d eyePos) {
        return switch (direction) {
            case UP -> eyePos.y >= (double)(enemyAnchor.getY() + 1) - 0.0311;
            case DOWN -> eyePos.y <= (double)enemyAnchor.getY() + 0.0311;
            case NORTH -> eyePos.z <= (double)enemyAnchor.getZ() + 0.0311;
            case SOUTH -> eyePos.z >= (double)(enemyAnchor.getZ() + 1) - 0.0311;
            case WEST -> eyePos.x <= (double)enemyAnchor.getX() + 0.0311;
            case EAST -> eyePos.x >= (double)(enemyAnchor.getX() + 1) - 0.0311;
            default -> throw new MatchException(null, null);
        };
    }

    public static Vec3d faceCenter(BlockPos enemyAnchor, Direction direction) {
        Vec3d vec = Vec3d.ofCenter(enemyAnchor);
        return vec.add((double)direction.getOffsetX() * 0.5, (double)direction.getOffsetY() * 0.5, (double)direction.getOffsetZ() * 0.5);
    }

    private static boolean isFaceOpen(BlockPos enemyAnchor, Direction direction) {
        BlockState blockState = mc.world.getBlockState(enemyAnchor.offset(direction));
        return blockState.isAir() || blockState.isReplaceable();
    }

    public static boolean aimInTick(BlockHitResult hit) {
        aimAt(hit.getPos());
        return rayHitsBlock(hit.getBlockPos(), mc.player.getYaw(), mc.player.getPitch());
    }

    public static void withPlacer(Module currentPlacer2, Runnable action) {
        currentPlacer = currentPlacer2;

        try {
            action.run();
        } finally {
            currentPlacer = null;
        }
    }

    public static void sendSneak(boolean var0) {
        PlayerInput playerInput = mc.player.input.playerInput;
        mc.player
            .networkHandler
            .sendPacket(
                new PlayerInputC2SPacket(
                    new PlayerInput(
                        playerInput.forward(),
                        playerInput.backward(),
                        playerInput.left(),
                        playerInput.right(),
                        playerInput.jump(),
                        var0,
                        playerInput.sprint()
                    )
                )
            );
    }

    public static void aimAt(Vec3d pos) {
        if (mc.player != null) {
            aimAngles(anglesTo(pos));
        }
    }

    public static BlockHitResult buildInteractHit(BlockPos enemyAnchor) {
        if (mc.player != null && mc.world != null) {
            Vec3d eyePos = mc.player.getEyePos();

            for (Direction direction : DIRECTIONS) {
                if (isFaceVisible(enemyAnchor, direction, eyePos) && isFaceOpen(enemyAnchor, direction)) {
                    return new BlockHitResult(faceCenter(enemyAnchor, direction), direction, enemyAnchor, false);
                }
            }

            return null;
        } else {
            return null;
        }
    }

    public static BlockHitResult buildPlacementHit(BlockPos pos) {
        if (mc.player != null && mc.world != null) {
            Vec3d eyePos = mc.player.getEyePos();

            for (Direction direction : DIRECTIONS) {
                BlockPos enemyAnchor = pos.offset(direction.getOpposite());
                BlockState blockState = mc.world.getBlockState(enemyAnchor);
                if (!blockState.isAir() && !isExplosiveBlock(blockState.getBlock()) && isFaceVisible(enemyAnchor, direction, eyePos)) {
                    return new BlockHitResult(faceCenter(enemyAnchor, direction), direction, enemyAnchor, false);
                }
            }

            return null;
        } else {
            return null;
        }
    }

    public static boolean verifySentRotation(BlockHitResult ceilingHit) {
        if (mc.player != null && mc.world != null) {
            double distance = ceilingHit.getPos().distanceTo(mc.player.getEyePos());
            if (distance < 0.1) {
                return false;
            } else {
                BlockHitResult hit = sentRaycast(distance + 1.0);
                return hit.getType() == Type.BLOCK
                    && hit.getBlockPos().equals(ceilingHit.getBlockPos())
                    && hit.getSide() == ceilingHit.getSide();
            }
        } else {
            return false;
        }
    }

    public static boolean rayHitsBlock(BlockPos blockPos, float var1, float var2) {
        Vec3d eyePos = mc.player.getEyePos();
        Vec3d vec = eyePos.add(Vec3d.fromPolar(var2, var1).multiply(mc.player.getBlockInteractionRange() + 1.0));
        return new Box(blockPos).raycast(eyePos, vec).isPresent();
    }

    public static boolean sentLookHits(BlockPos blockPos) {
        return rayHitsBlock(blockPos, mc.player.lastYawClient, mc.player.lastPitchClient);
    }

    public static float[] snappedAnglesTo(Vec3d pos) {
        float[] afloat = anglesTo(pos);
        float f = mc.player.getYaw() + GcdUtil.getSensitivity(MathHelper.wrapDegrees(afloat[0] - mc.player.getYaw()));
        float clamped = MathHelper.clamp(mc.player.getPitch() + GcdUtil.getSensitivity(afloat[1] - mc.player.getPitch()), -90.0F, 90.0F);
        return new float[]{f, clamped};
    }

    public static Module currentPlacer() {
        return currentPlacer;
    }

    public static int detonateSlot() {
        int selectedSlot = mc.player.getInventory().getSelectedSlot();
        if (!(mc.player.getInventory().getStack(selectedSlot).getItem() instanceof BlockItem)) {
            return selectedSlot;
        } else {
            for (int j = 0; j < 9; j++) {
                if (!(mc.player.getInventory().getStack(j).getItem() instanceof BlockItem)) {
                    return j;
                }
            }

            return -1;
        }
    }

    public static BlockHitResult sentRaycast(double var0) {
        Vec3d eyePos = mc.player.getEyePos();
        Vec3d vec = eyePos.add(Vec3d.fromPolar(mc.player.lastPitchClient, mc.player.lastYawClient).multiply(var0));
        return mc.world.raycast(new RaycastContext(eyePos, vec, ShapeType.OUTLINE, FluidHandling.NONE, mc.player));
    }

    public static boolean placementRotating() {
        return RotationComponent.isRotating() && RotationComponent.currentPriority == 20;
    }

    public static BlockHitResult blastShieldHit(BlockPos pos, Vec3d entityPos, Predicate<BlockPos> predicate) {
        if (mc.player != null && mc.world != null) {
            ArrayList<Vec3d> list = new ArrayList<>();

            for (Vec3d vec : ExplosionUtil.samplePoints(mc.player)) {
                if (ExplosionUtil.reaches(vec, entityPos, pos, mc.player)) {
                    list.add(vec);
                }
            }

            if (list.isEmpty()) {
                return null;
            } else {
                BlockPos blockPos = mc.player.getBlockPos();
                BlockPos pos2 = new BlockPos(
                    Math.min(pos.getX(), blockPos.getX()) - 1,
                    Math.min(pos.getY(), blockPos.getY()) - 1,
                    Math.min(pos.getZ(), blockPos.getZ()) - 1
                );
                BlockPos pos3 = new BlockPos(
                    Math.max(pos.getX(), blockPos.getX()) + 1,
                    Math.max(pos.getY(), blockPos.getY() + 1) + 1,
                    Math.max(pos.getZ(), blockPos.getZ()) + 1
                );
                ArrayList<CrystalUtil.Data_hv> list2 = new ArrayList<>();

                for (BlockPos pos4 : BlockPos.iterate(pos2, pos3)) {
                    if (!pos4.equals(pos) && !pos4.equals(pos.up()) && predicate.test(pos4)) {
                        Box box = new Box(pos4);
                        int covered = 0;

                        for (Vec3d vec : list) {
                            if (box.raycast(vec, entityPos).isPresent()) {
                                covered++;
                            }
                        }

                        if (covered > 0) {
                            list2.add(new CrystalUtil.Data_hv(pos4.toImmutable(), covered, pos4.getSquaredDistance(pos)));
                        }
                    }
                }

                list2.sort(
                    Comparator.<CrystalUtil.Data_hv>comparingInt(data -> -data.covered())
                        .thenComparingInt(data -> data.pos().getY())
                        .thenComparingDouble(CrystalUtil.Data_hv::distance)
                );
                double d0 = mc.player.getBlockInteractionRange() * mc.player.getBlockInteractionRange();

                for (CrystalUtil.Data_hv data : list2) {
                    if (canPlaceAt(data.pos())) {
                        BlockHitResult placementHit = buildPlacementHit(data.pos());
                        if (placementHit != null && mc.player.getEyePos().squaredDistanceTo(placementHit.getPos()) <= d0) {
                            return placementHit;
                        }
                    }
                }

                return null;
            }
        } else {
            return null;
        }
    }

    public static BlockHitResult blastShieldHit(BlockPos blockPos, Predicate<BlockPos> predicate) {
        return blastShieldHit(blockPos, blockPos.toCenterPos(), predicate);
    }

    public static int findHotbarSlot(Item... items) {
        if (mc.player == null) {
            return -1;
        } else {
            for (int i = 0; i < 9; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (!stack.isEmpty()) {
                    for (Item item : items) {
                        if (stack.getItem() == item) {
                            return i;
                        }
                    }
                }
            }

            return -1;
        }
    }

    private static boolean isExplosiveBlock(Block block) {
        return block instanceof RespawnAnchorBlock || block instanceof BedBlock;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_hv(BlockPos pos, int covered, double distance) {
    }
}
