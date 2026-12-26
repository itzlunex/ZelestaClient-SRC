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

    public static boolean place(BlockHitResult var0, int var1, boolean var2, Module var3) {
        boolean[] aboolean = new boolean[1];
        withPlacer(var3, () -> aboolean[0] = place(var0, var1, var2));
        return aboolean[0];
    }

    public static boolean place(BlockHitResult var0, int var1, boolean var2) {
        if (mc.player != null && mc.interactionManager != null && var1 != -1 && !AutoTotem.get().isSwapping()) {
            int i = mc.player.getInventory().getSelectedSlot();
            boolean flag = i != var1;
            if (flag) {
                mc.player.getInventory().setSelectedSlot(var1);
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(var1));
            }

            ActionResult actionresult = mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, var0);
            boolean flag1 = actionresult.isAccepted();
            if (flag1 && var2) {
                mc.player.swingHand(Hand.MAIN_HAND);
            }

            if (flag) {
                mc.player.getInventory().setSelectedSlot(i);
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(i));
            }

            return flag1;
        } else {
            return false;
        }
    }

    public static boolean attackBlockingCrystals(List<BlockPos> var0) {
        if (mc.player == null) {
            return false;
        } else {
            for (BlockPos blockpos : var0) {
                EndCrystalEntity endcrystalentity = mc.world
                    .getOtherEntities(null, new Box(blockpos), var0x -> var0x instanceof EndCrystalEntity)
                    .stream()
                    .map(var0x -> (EndCrystalEntity)var0x)
                    .findFirst()
                    .orElse(null);
                if (endcrystalentity != null) {
                    mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(endcrystalentity, mc.player.isSneaking()));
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
            PlayerEntity playerentity = null;
            double d0 = (double)(var0 * var0);

            for (PlayerEntity playerentity1 : mc.world.getPlayers()) {
                if (playerentity1 != mc.player
                    && !playerentity1.isSpectator()
                    && playerentity1.isAlive()
                    && !Client.get().friendManager().isFriend(playerentity1.getName().getString())) {
                    double d1 = playerentity1.squaredDistanceTo(mc.player);
                    if (d1 < d0) {
                        d0 = d1;
                        playerentity = playerentity1;
                    }
                }
            }

            return playerentity;
        } else {
            return null;
        }
    }

    public static boolean canPlaceAt(BlockPos var0) {
        if (mc.world != null && mc.world.isInBuildLimit(var0)) {
            BlockState blockstate = mc.world.getBlockState(var0);
            return !blockstate.isAir() && !blockstate.isReplaceable()
                ? false
                : mc.world
                    .getOtherEntities(null, new Box(var0), var0x -> !var0x.isSpectator() && (var0x instanceof LivingEntity || var0x instanceof EndCrystalEntity))
                    .isEmpty();
        } else {
            return false;
        }
    }

    public static float[] anglesTo(Vec3d var0) {
        Vec3d vec3d = var0.subtract(mc.player.getEyePos());
        float f = (float)Math.toDegrees(Math.atan2(vec3d.z, vec3d.x)) - 90.0F;
        float f1 = (float)MathHelper.clamp(-Math.toDegrees(Math.atan2(vec3d.y, Math.hypot(vec3d.x, vec3d.z))), -90.0, 90.0);
        return new float[]{MathHelper.wrapDegrees(f), f1};
    }

    private static boolean priv_bbrg(BlockPos var0, Direction var1, Vec3d var2) {
        return switch (var1) {
            case UP -> var2.y >= (double)(var0.getY() + 1) - 0.0311;
            case DOWN -> var2.y <= (double)var0.getY() + 0.0311;
            case NORTH -> var2.z <= (double)var0.getZ() + 0.0311;
            case SOUTH -> var2.z >= (double)(var0.getZ() + 1) - 0.0311;
            case WEST -> var2.x <= (double)var0.getX() + 0.0311;
            case EAST -> var2.x >= (double)(var0.getX() + 1) - 0.0311;
            default -> throw new MatchException(null, null);
        };
    }

    public static Vec3d faceCenter(BlockPos var0, Direction var1) {
        Vec3d vec3d = Vec3d.ofCenter(var0);
        return vec3d.add((double)var1.getOffsetX() * 0.5, (double)var1.getOffsetY() * 0.5, (double)var1.getOffsetZ() * 0.5);
    }

    private static boolean priv_yrg(BlockPos var0, Direction var1) {
        BlockState blockstate = mc.world.getBlockState(var0.offset(var1));
        return blockstate.isAir() || blockstate.isReplaceable();
    }

    public static boolean aimInTick(BlockHitResult var0) {
        aimAt(var0.getPos());
        return rayHitsBlock(var0.getBlockPos(), mc.player.getYaw(), mc.player.getPitch());
    }

    public static void withPlacer(Module var0, Runnable var1) {
        currentPlacer = var0;

        try {
            var1.run();
        } finally {
            currentPlacer = null;
        }
    }

    public static void sendSneak(boolean var0) {
        PlayerInput playerinput = mc.player.input.playerInput;
        mc.player
            .networkHandler
            .sendPacket(
                new PlayerInputC2SPacket(
                    new PlayerInput(
                        playerinput.forward(),
                        playerinput.backward(),
                        playerinput.left(),
                        playerinput.right(),
                        playerinput.jump(),
                        var0,
                        playerinput.sprint()
                    )
                )
            );
    }

    public static void aimAt(Vec3d var0) {
        if (mc.player != null) {
            aimAngles(anglesTo(var0));
        }
    }

    public static BlockHitResult buildInteractHit(BlockPos var0) {
        if (mc.player != null && mc.world != null) {
            Vec3d vec3d = mc.player.getEyePos();

            for (Direction direction : DIRECTIONS) {
                if (priv_bbrg(var0, direction, vec3d) && priv_yrg(var0, direction)) {
                    return new BlockHitResult(faceCenter(var0, direction), direction, var0, false);
                }
            }

            return null;
        } else {
            return null;
        }
    }

    public static BlockHitResult buildPlacementHit(BlockPos var0) {
        if (mc.player != null && mc.world != null) {
            Vec3d vec3d = mc.player.getEyePos();

            for (Direction direction : DIRECTIONS) {
                BlockPos blockpos = var0.offset(direction.getOpposite());
                BlockState blockstate = mc.world.getBlockState(blockpos);
                if (!blockstate.isAir() && !priv_aarg(blockstate.getBlock()) && priv_bbrg(blockpos, direction, vec3d)) {
                    return new BlockHitResult(faceCenter(blockpos, direction), direction, blockpos, false);
                }
            }

            return null;
        } else {
            return null;
        }
    }

    public static boolean verifySentRotation(BlockHitResult var0) {
        if (mc.player != null && mc.world != null) {
            double d0 = var0.getPos().distanceTo(mc.player.getEyePos());
            if (d0 < 0.1) {
                return false;
            } else {
                BlockHitResult blockhitresult = sentRaycast(d0 + 1.0);
                return blockhitresult.getType() == Type.BLOCK
                    && blockhitresult.getBlockPos().equals(var0.getBlockPos())
                    && blockhitresult.getSide() == var0.getSide();
            }
        } else {
            return false;
        }
    }

    public static boolean rayHitsBlock(BlockPos var0, float var1, float var2) {
        Vec3d vec3d = mc.player.getEyePos();
        Vec3d vec3d1 = vec3d.add(Vec3d.fromPolar(var2, var1).multiply(mc.player.getBlockInteractionRange() + 1.0));
        return new Box(var0).raycast(vec3d, vec3d1).isPresent();
    }

    public static boolean sentLookHits(BlockPos var0) {
        return rayHitsBlock(var0, mc.player.lastYawClient, mc.player.lastPitchClient);
    }

    public static float[] snappedAnglesTo(Vec3d var0) {
        float[] afloat = anglesTo(var0);
        float f = mc.player.getYaw() + GcdUtil.getSensitivity(MathHelper.wrapDegrees(afloat[0] - mc.player.getYaw()));
        float f1 = MathHelper.clamp(mc.player.getPitch() + GcdUtil.getSensitivity(afloat[1] - mc.player.getPitch()), -90.0F, 90.0F);
        return new float[]{f, f1};
    }

    public static Module currentPlacer() {
        return currentPlacer;
    }

    public static int detonateSlot() {
        int i = mc.player.getInventory().getSelectedSlot();
        if (!(mc.player.getInventory().getStack(i).getItem() instanceof BlockItem)) {
            return i;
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
        Vec3d vec3d = mc.player.getEyePos();
        Vec3d vec3d1 = vec3d.add(Vec3d.fromPolar(mc.player.lastPitchClient, mc.player.lastYawClient).multiply(var0));
        return mc.world.raycast(new RaycastContext(vec3d, vec3d1, ShapeType.OUTLINE, FluidHandling.NONE, mc.player));
    }

    public static boolean placementRotating() {
        return RotationComponent.isRotating() && RotationComponent.currentPriority == 20;
    }

    public static BlockHitResult blastShieldHit(BlockPos var0, Vec3d var1, Predicate<BlockPos> var2) {
        if (mc.player != null && mc.world != null) {
            ArrayList<Vec3d> arraylist = new ArrayList<>();

            for (Vec3d vec3d : ExplosionUtil.samplePoints(mc.player)) {
                if (ExplosionUtil.reaches(vec3d, var1, var0, mc.player)) {
                    arraylist.add(vec3d);
                }
            }

            if (arraylist.isEmpty()) {
                return null;
            } else {
                BlockPos blockpos2 = mc.player.getBlockPos();
                BlockPos blockpos3 = new BlockPos(
                    Math.min(var0.getX(), blockpos2.getX()) - 1,
                    Math.min(var0.getY(), blockpos2.getY()) - 1,
                    Math.min(var0.getZ(), blockpos2.getZ()) - 1
                );
                BlockPos blockpos = new BlockPos(
                    Math.max(var0.getX(), blockpos2.getX()) + 1,
                    Math.max(var0.getY(), blockpos2.getY() + 1) + 1,
                    Math.max(var0.getZ(), blockpos2.getZ()) + 1
                );
                ArrayList<CrystalUtil.Data_hv> arraylist1 = new ArrayList<>();

                for (BlockPos blockpos1 : BlockPos.iterate(blockpos3, blockpos)) {
                    if (!blockpos1.equals(var0) && !blockpos1.equals(var0.up()) && var2.test(blockpos1)) {
                        Box box = new Box(blockpos1);
                        int i = 0;

                        for (Vec3d vec3d1 : arraylist) {
                            if (box.raycast(vec3d1, var1).isPresent()) {
                                i++;
                            }
                        }

                        if (i > 0) {
                            arraylist1.add(new CrystalUtil.Data_hv(blockpos1.toImmutable(), i, blockpos1.getSquaredDistance(var0)));
                        }
                    }
                }

                arraylist1.sort(
                    Comparator.<CrystalUtil.Data_hv>comparingInt(var0x -> -var0x.covered())
                        .thenComparingInt(var0x -> var0x.pos().getY())
                        .thenComparingDouble(CrystalUtil.Data_hv::distance)
                );
                double d0 = mc.player.getBlockInteractionRange() * mc.player.getBlockInteractionRange();

                for (CrystalUtil.Data_hv crystalutil$data_hv : arraylist1) {
                    if (canPlaceAt(crystalutil$data_hv.pos())) {
                        BlockHitResult blockhitresult = buildPlacementHit(crystalutil$data_hv.pos());
                        if (blockhitresult != null && mc.player.getEyePos().squaredDistanceTo(blockhitresult.getPos()) <= d0) {
                            return blockhitresult;
                        }
                    }
                }

                return null;
            }
        } else {
            return null;
        }
    }

    public static BlockHitResult blastShieldHit(BlockPos var0, Predicate<BlockPos> var1) {
        return blastShieldHit(var0, var0.toCenterPos(), var1);
    }

    public static int findHotbarSlot(Item... var0) {
        if (mc.player == null) {
            return -1;
        } else {
            for (int i = 0; i < 9; i++) {
                ItemStack itemstack = mc.player.getInventory().getStack(i);
                if (!itemstack.isEmpty()) {
                    for (Item item : var0) {
                        if (itemstack.getItem() == item) {
                            return i;
                        }
                    }
                }
            }

            return -1;
        }
    }

    private static boolean priv_aarg(Block var0) {
        return var0 instanceof RespawnAnchorBlock || var0 instanceof BedBlock;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_hv(BlockPos pos, int covered, double distance) {
    }
}
