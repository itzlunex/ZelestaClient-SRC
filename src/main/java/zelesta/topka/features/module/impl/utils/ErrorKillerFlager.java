package zelesta.topka.features.module.impl.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.CraftingTableBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.WallMountedBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.util.math.Direction;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.NoteBlock;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.WallRedstoneTorchBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.WallTorchBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.BlockFace;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.block.AbstractTorchBlock;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.combat.AutoTotem;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.InteractBlockEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.combat.CrystalUtil;

@ModuleInfo(
    name = "ErrorKillerFlager",
    desc = "Breaks levers & places",
    category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class ErrorKillerFlager extends Module {
    private final ModeSetting breakMode = new ModeSetting(this, "Break mode", "Instant", "Legit");
    private final ModeSetting method = new ModeSetting(this, "Method", "Auto", "Fluid", "Packet").setVisible(() -> this.breakMode.is("Instant"));
    private final ModeSetting fluid = new ModeSetting(this, "Fluid", "Auto", "Water", "Lava")
        .setVisible(() -> this.breakMode.is("Instant") && !this.method.is("Packet"));
    private final NumberSetting placeDelay = new NumberSetting(this, "Place delay", 0.0F, 0.0F, 1000.0F, 10.0F);
    private final BooleanSetting triggerOnNeighbors = new BooleanSetting(this, "Trigger on neighbors", true);
    private final BooleanSetting autoPlace = new BooleanSetting(this, "Auto place", true);
    private final ModeSetting blocks = new ModeSetting(this, "Blocks", "Any Block", "Web & Full", "Cobweb Only");
    private final BooleanSetting keepSprint = new BooleanSetting(this, "Keep sprint", true);
    private final MultiModeSetting targets = new MultiModeSetting(
        this, "Targets", new BooleanSetting("Levers", true), new BooleanSetting("Buttons", true), new BooleanSetting("Torches", false)
    );
    private static final long LONG_VALUE_70 = 3000L;
    private static final double[] DOUBLE_VALUES_3 = new double[]{0.1, 0.9, 0.25, 0.75, 0.5};
    private static final double[] DOUBLE_VALUES_4 = new double[]{0.5, 0.25, 0.75};
    private ErrorKillerFlager.Mode_oj modeOj = ErrorKillerFlager.Mode_oj.IDLE;
    private BlockPos blockPos14;
    private BlockHitResult hitResult;
    private Direction up2 = Direction.UP;
    private Hand mainHand2 = Hand.MAIN_HAND;
    private int selectedSlot24 = -1;
    private ErrorKillerFlager.Data_rd placementItem;
    private boolean flag152;
    private boolean flag153;
    private long longValue41;
    private long lastTime68;

    public static ErrorKillerFlager get() {
        return Modules.get(ErrorKillerFlager.class);
    }

    @Subscribe
    public void onInteractBlock(InteractBlockEvent interactBlockEvent) {
        if (!this.flag153
            && this.modeOj == ErrorKillerFlager.Mode_oj.IDLE
            && mc.player != null
            && mc.world != null
            && mc.interactionManager != null
            && mc.getNetworkHandler() != null
            && mc.currentScreen == null
            && interactBlockEvent.getPlayer() == mc.player
            && !AutoTotem.get().isSwapping()
            && this.isAllowedItem(mc.player.getStackInHand(interactBlockEvent.getHand()))) {
            BlockHitResult hitResult = interactBlockEvent.getHitResult();
            BlockPos pos = this.placementPosition(hitResult);
            if (pos != null && mc.world.isInBuildLimit(pos)) {
                double blockInteractionRange = mc.player.getBlockInteractionRange();
                if (!(mc.player.getEyePos().squaredDistanceTo(pos.toCenterPos()) > (blockInteractionRange + 1.0) * (blockInteractionRange + 1.0))) {
                    BlockHitResult hitResult2 = this.supportOrHit(pos, hitResult, this.supportFromHit(pos, hitResult));
                    interactBlockEvent.cancel();
                    this.blockPos14 = pos.toImmutable();
                    this.mainHand2 = interactBlockEvent.getHand();
                    this.hitResult = hitResult2;
                    this.up2 = hitResult.getSide();
                    this.selectedSlot24 = mc.player.getInventory().getSelectedSlot();
                    boolean flagx;
                    if (this.keepSprint.getValue() && (mc.player.isSprinting() || mc.options.sprintKey.isPressed())) {
                        flagx = true;
                    } else {
                        flagx = false;
                    }

                    this.flag152 = flagx;
                    this.placementItem = null;
                    if (!this.breakMode.is("Legit")) {
                        this.tickMethod();
                    } else {
                        this.attackTarget();
                    }
                }
            }
        }
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (this.modeOj != ErrorKillerFlager.Mode_oj.IDLE) {
            boolean flagx;
            label79:
            if (mc.player != null && mc.world != null && mc.interactionManager != null && mc.getNetworkHandler() != null) {
                if (this.blockPos14 != null && mc.world.isInBuildLimit(this.blockPos14)) {
                    double blockInteractionRange = mc.player.getBlockInteractionRange();
                    if (!(mc.player.getEyePos().squaredDistanceTo(this.blockPos14.toCenterPos()) > (blockInteractionRange + 1.5) * (blockInteractionRange + 1.5))) {
                        long now = System.currentTimeMillis();
                        int j = this.modeOj.ordinal();
                        if (j != 1) {
                            if (j - 1 != 1) {
                                if (j + -2 == 1) {
                                    long k = this.longValue41;
                                    if (now != k && now <= k) {
                                        return;
                                    }

                                    if (!this.isBreakTarget(mc.world.getBlockState(this.blockPos14))) {
                                        this.runGuarded(() -> {
                                            this.interactBlock(this.hitResult);
                                            this.resumeSprint();
                                        });
                                    }
                                }

                                this.resetState(true);
                            } else {
                                long l = this.longValue41;
                                if (now == l || now > l) {
                                    this.runGuarded(() -> {
                                        this.pickUpFluid(this.blockPos14, this.placementItem);
                                        this.restoreSlot();
                                        if (!this.isBreakTarget(mc.world.getBlockState(this.blockPos14))) {
                                            this.interactBlock(this.hitResult);
                                        }

                                        this.resumeSprint();
                                    });
                                    this.resetState(true);
                                    return;
                                }
                            }

                            return;
                        }

                        if (this.isTargetOccupied()) {
                            long placeDelay = this.placeDelay.getValue().longValue();
                            if (placeDelay != 0L && placeDelay > 0L) {
                                this.longValue41 = now + placeDelay;
                                this.modeOj = ErrorKillerFlager.Mode_oj.PLACING;
                            } else {
                                this.runGuarded(() -> {
                                    this.interactBlock(this.hitResult);
                                    this.resumeSprint();
                                });
                                this.resetState(true);
                            }

                            return;
                        }

                        long lastTime = this.lastTime68;
                        if (now - lastTime == 3000L || now - lastTime <= 3000L) {
                            mc.interactionManager.updateBlockBreakingProgress(this.blockPos14, this.up2);
                            return;
                        }

                        flagx = true;
                        break label79;
                    }
                }

                flagx = true;
            } else {
                flagx = false;
            }

            this.resetState(flagx);
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState(false);
    }

    private BlockHitResult raycast(Vec3d eyePos, float[] angles, double blockInteractionRange, FluidHandling sourceOnly) {
        Vec3d vec = eyePos.add(Vec3d.fromPolar(angles[1], angles[0]).multiply(blockInteractionRange));
        ClientWorld world = mc.world;
        ShapeType outline = ShapeType.OUTLINE;
        ClientPlayerEntity player = mc.player;
        return world.raycast(new RaycastContext(eyePos, vec, outline, sourceOnly, player));
    }

    private ErrorKillerFlager.Data_rd selectPlacementItem(BlockPos pos) {
        boolean flagx = Boolean.TRUE.equals(mc.world.getEnvironmentAttributes().getAttributeValue(EnvironmentAttributes.WATER_EVAPORATES_GAMEPLAY, pos));
        String fluid = this.fluid.getValue();
        int i = fluid.hashCode();
        int j;
        if (i != 2361088) {
            if (i != 83350775) {
                j = -1;
            } else if (fluid.equals("Water")) {
                j = 0;
            } else {
                j = -1;
            }
        } else {
            j = !fluid.equals("Lava") ? -1 : 1;
        }

        ErrorKillerFlager.Data_rd item;
        if (j != 0) {
            Item lavaBucket;
            if (j != 1) {
                if (!flagx) {
                    ErrorKillerFlager.Data_rd item2 = this.findItem(Items.WATER_BUCKET);
                    if (item2 != null) {
                        return item2;
                    }

                    lavaBucket = Items.LAVA_BUCKET;
                } else {
                    lavaBucket = Items.LAVA_BUCKET;
                }
            } else {
                lavaBucket = Items.LAVA_BUCKET;
            }

            item = this.findItem(lavaBucket);
        } else {
            item = this.findItem(Items.WATER_BUCKET);
        }

        return item;
    }

    private boolean isBreakTarget(BlockState blockState) {
        Block block = blockState.getBlock();
        String label;
        MultiModeSetting targets;
        if (block instanceof LeverBlock) {
            label = "Levers";
            targets = this.targets;
        } else {
            if (!(block instanceof ButtonBlock)) {
                if (!(block instanceof AbstractTorchBlock)) {
                    return false;
                }

                boolean torches = this.targets.getValue("Torches");
                boolean flag3 = false;
                return !flag3 ? torches : false;
            }

            label = "Buttons";
            targets = this.targets;
        }

        boolean flagx = targets.getValue(label);
        boolean flag1 = false;
        return !flag1 ? flagx : false;
    }

    private ErrorKillerFlager.Data_rd findItem(Item waterBucket) {
        int selectedSlot = mc.player.getInventory().getSelectedSlot();
        Hand mainHand;
        int slot;
        if (!mc.player.getInventory().getStack(selectedSlot).isOf(waterBucket)) {
            int slot2 = 0;

            while (true) {
                if (slot2 >= 9) {
                    if (this.mainHand2 == Hand.MAIN_HAND && mc.player.getOffHandStack().isOf(waterBucket)) {
                        byte slot3 = -1;
                        Hand offHand = Hand.OFF_HAND;
                        return new ErrorKillerFlager.Data_rd(offHand, slot3);
                    }

                    return null;
                }

                if (mc.player.getInventory().getStack(slot2).isOf(waterBucket)) {
                    mainHand = Hand.MAIN_HAND;
                    slot = slot2;
                    break;
                }

                slot2++;
            }
        } else {
            mainHand = Hand.MAIN_HAND;
            slot = selectedSlot;
        }

        return new ErrorKillerFlager.Data_rd(mainHand, slot);
    }

    private BlockHitResult supportOrHit(BlockPos pos, BlockHitResult hitResult, ErrorKillerFlager.Support support) {
        BlockHitResult hitResult2;
        if (hitResult != null && hitResult.getBlockPos().offset(hitResult.getSide()).equals(pos)) {
            hitResult2 = hitResult;
        } else if (support != null) {
            hitResult2 = new BlockHitResult(CrystalUtil.faceCenter(support.pos(), support.face()), support.face(), support.pos(), false);
        } else {
            hitResult2 = null;
        }

        return hitResult2;
    }

    private ErrorKillerFlager.Data_py aimAtSupport(BlockPos pos, ErrorKillerFlager.Support support) {
        Vec3d eyePos = mc.player.getEyePos();
        double blockInteractionRange = mc.player.getBlockInteractionRange();
        float[] angles = new float[]{mc.player.getYaw(), mc.player.getPitch()};
        BlockHitResult hit = this.raycast(eyePos, angles, blockInteractionRange, FluidHandling.NONE);
        ErrorKillerFlager.Data_py data;
        if (hit.getType() == Type.BLOCK && hit.getBlockPos().offset(hit.getSide()).equals(pos)) {
            data = new ErrorKillerFlager.Data_py(
                new ErrorKillerFlager.Support(hit.getBlockPos().toImmutable(), hit.getSide()),
                hit.getPos(),
                angles
            );
        } else {
            if (support != null) {
                ErrorKillerFlager.Data_py data2 = this.aimAtFace(support, eyePos, blockInteractionRange);
                if (data2 != null) {
                    return data2;
                }
            }

            for (Direction direction : Direction.values()) {
                BlockPos pos2 = pos.offset(direction);
                Direction opposite = direction.getOpposite();
                if (support == null || !pos2.equals(support.pos()) || opposite != support.face()) {
                    BlockState blockState = mc.world.getBlockState(pos2);
                    if (!blockState.isAir() && !blockState.isReplaceable()) {
                        ErrorKillerFlager.Data_py data2 = this.aimAtFace(
                            new ErrorKillerFlager.Support(pos2.toImmutable(), opposite), eyePos, blockInteractionRange
                        );
                        if (data2 != null) {
                            return data2;
                        }
                    }
                }
            }

            data = null;
        }

        return data;
    }

    private boolean isAllowedItem(ItemStack stackInHand) {
        if (stackInHand != null && !stackInHand.isEmpty()) {
            Item item = stackInHand.getItem();
            if (item instanceof BlockItem) {
                String blocks = this.blocks.getValue();
                int i = blocks.hashCode();
                int j;
                if (i != 665616597) {
                    if (i == 2005532782) {
                        if (blocks.equals("Cobweb Only")) {
                            j = 0;
                        } else {
                            j = -1;
                        }
                    } else {
                        j = -1;
                    }
                } else {
                    j = !blocks.equals("Web & Full") ? -1 : 1;
                }

                boolean isOf;
                if (j != 0) {
                    if (j != 1) {
                        isOf = true;
                    } else {
                        if (!stackInHand.isOf(Items.COBWEB)) {
                            boolean isFullCube = ((BlockItem)item).getBlock().getDefaultState().isFullCube(mc.world, BlockPos.ORIGIN);
                            if (!isFullCube) {
                                return isFullCube;
                            }
                        }

                        isOf = true;
                    }
                } else {
                    isOf = stackInHand.isOf(Items.COBWEB);
                }

                return isOf;
            }
        }

        return false;
    }

    private boolean isInteractive(BlockState state) {
        boolean flag1;
        if (!state.hasBlockEntity()) {
            Block block = state.getBlock();
            boolean flagx;
            if (!(block instanceof DoorBlock)
                && !(block instanceof TrapdoorBlock)
                && !(block instanceof FenceGateBlock)
                && !(block instanceof CraftingTableBlock)
                && !(block instanceof AnvilBlock)
                && !(block instanceof NoteBlock)
                && !(block instanceof LeverBlock)
                && !(block instanceof ButtonBlock)
                && !(block instanceof BedBlock)
                && !(block instanceof RespawnAnchorBlock)) {
                flagx = false;
            } else {
                flagx = true;
            }

            flag1 = flagx;
        } else {
            flag1 = true;
        }

        return flag1;
    }

    private float[] anglesTo(BlockPos pos) {
        Vec3d eyePos = mc.player.getEyePos();
        double blockInteractionRange = mc.player.getBlockInteractionRange();
        float[] angles = new float[]{mc.player.getYaw(), mc.player.getPitch()};
        BlockHitResult hit = this.raycast(eyePos, angles, blockInteractionRange, FluidHandling.SOURCE_ONLY);
        float[] angles2;
        if (hit.getType() == Type.BLOCK && hit.getBlockPos().equals(pos)) {
            angles2 = angles;
        } else {
            for (double d1 : DOUBLE_VALUES_4) {
                for (double d2 : DOUBLE_VALUES_4) {
                    for (double d3 : DOUBLE_VALUES_4) {
                        int x = pos.getX();
                        int y = pos.getY();
                        int z = pos.getZ();
                        Vec3d pos2 = new Vec3d((double)x + d1, (double)y + d2, (double)z + d3);
                        if (!(eyePos.squaredDistanceTo(pos2) > blockInteractionRange * blockInteractionRange)) {
                            float[] angles3 = CrystalUtil.anglesTo(pos2);
                            BlockHitResult hit2 = this.raycast(eyePos, angles3, blockInteractionRange, FluidHandling.SOURCE_ONLY);
                            if (hit2.getType() == Type.BLOCK && hit2.getBlockPos().equals(pos)) {
                                return angles3;
                            }
                        }
                    }
                }
            }

            angles2 = null;
        }

        return angles2;
    }

    private ErrorKillerFlager.Data_rd filledBucket(ErrorKillerFlager.Data_rd placementItem) {
        if (placementItem != null && mc.player.getStackInHand(placementItem.hand()).isOf(Items.BUCKET) && placementItem.hand() == Hand.OFF_HAND) {
            return placementItem;
        } else {
            if (placementItem != null && placementItem.hand() == Hand.MAIN_HAND && placementItem.slot() >= 0) {
                int j = placementItem.slot();
                if (j <= 8 && mc.player.getInventory().getStack(placementItem.slot()).isOf(Items.BUCKET)) {
                    return placementItem;
                }
            }

            return this.findItem(Items.BUCKET);
        }
    }

    private Direction placementFacing(BlockState blockState) {
        Block block = blockState.getBlock();
        Object up;
        if (!(block instanceof WallMountedBlock)) {
            Object up2;
            if (!(block instanceof WallRedstoneTorchBlock)) {
                if (!(block instanceof WallTorchBlock)) {
                    if (!(block instanceof AbstractTorchBlock)) {
                        up = null;
                        return (Direction)up;
                    }

                    up2 = Direction.UP;
                } else {
                    Comparable up3 = blockState.get(WallTorchBlock.FACING);
                    if (up3 == null) {
                        return (Direction)up3;
                    }

                    up2 = up3;
                }
            } else {
                Comparable up3 = blockState.get(WallRedstoneTorchBlock.FACING);
                if (up3 == null) {
                    return (Direction)up3;
                }

                up2 = up3;
            }

            up = up2;
        } else {
            up = switch ((BlockFace)blockState.get(WallMountedBlock.FACE)) {
                case FLOOR -> Direction.UP;
                case CEILING -> Direction.DOWN;
                case WALL -> {
                    Comparable comparable = blockState.get(WallMountedBlock.FACING);
                    yield comparable == null ? comparable : comparable;
                }
                default -> throw new MatchException(null, null);
            };
        }

        return (Direction)up;
    }

    private ErrorKillerFlager.Data_py aimAtFace(ErrorKillerFlager.Support support, Vec3d eyePos, double blockInteractionRange) {
        BlockPos pos = support.pos();
        Direction direction = support.face();

        float f = switch (direction) {
            case DOWN, WEST, NORTH -> 0.0F;
            default -> 0.0F;
        };

        for (double d0 : DOUBLE_VALUES_3) {
            for (double d1 : DOUBLE_VALUES_3) {
                double d2;
                double d3;
                double d4;
                switch (direction.getAxis()) {
                    case X:
                        int x = pos.getX();
                        int y = pos.getY();
                        int z = pos.getZ();
                        double d6 = (double)z + d1;
                        double d8 = (double)y + d0;
                        d2 = (double)x + (double)f;
                        d3 = d8;
                        d4 = d6;
                        break;
                    case Y:
                        int x2 = pos.getX();
                        int y2 = pos.getY();
                        int z2 = pos.getZ();
                        double d5 = (double)z2 + d1;
                        double d7 = (double)y2 + (double)f;
                        d2 = (double)x2 + d0;
                        d3 = d7;
                        d4 = d5;
                        break;
                    case Z:
                        int x3 = pos.getX();
                        int y3 = pos.getY();
                        int z3 = pos.getZ();
                        double d9 = (double)z3 + (double)f;
                        double d10 = (double)y3 + d1;
                        d2 = (double)x3 + d0;
                        d3 = d10;
                        d4 = d9;
                        break;
                    default:
                        throw new MatchException(null, null);
                }

                Vec3d pos2 = new Vec3d(d2, d3, d4);
                if (!(eyePos.squaredDistanceTo(pos2) > blockInteractionRange * blockInteractionRange)) {
                    float[] angles = CrystalUtil.anglesTo(pos2);
                    BlockHitResult hit = this.raycast(eyePos, angles, blockInteractionRange, FluidHandling.NONE);
                    if (hit.getType() == Type.BLOCK
                        && hit.getBlockPos().equals(pos)
                        && hit.getSide() == direction) {
                        return new ErrorKillerFlager.Data_py(support, pos2, angles);
                    }
                }
            }
        }

        return null;
    }

    private boolean isTargetOccupied() {
        boolean flagx;
        if (!this.isBreakTarget(mc.world.getBlockState(this.blockPos14)) && !mc.world.getFluidState(this.blockPos14).isStill()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private BlockPos placementPosition(BlockHitResult hitResult) {
        BlockPos blockPos = hitResult.getBlockPos();
        BlockPos blockPos2;
        if (this.isBreakTarget(mc.world.getBlockState(blockPos))) {
            blockPos2 = blockPos;
        } else {
            if (!this.triggerOnNeighbors.getValue()) {
                return null;
            }

            BlockPos blockPos3 = blockPos.offset(hitResult.getSide());
            if (!this.isBreakTarget(mc.world.getBlockState(blockPos3))) {
                return null;
            }

            blockPos2 = blockPos3;
        }

        return blockPos2;
    }

    private ErrorKillerFlager.Support supportFromHit(BlockPos pos, BlockHitResult hitResult) {
        if (hitResult != null && hitResult.getBlockPos().offset(hitResult.getSide()).equals(pos)) {
            BlockState blockState = mc.world.getBlockState(hitResult.getBlockPos());
            if (!blockState.isAir() && !blockState.isReplaceable()) {
                return new ErrorKillerFlager.Support(hitResult.getBlockPos().toImmutable(), hitResult.getSide());
            }
        }

        Direction face = this.placementFacing(mc.world.getBlockState(pos));
        if (face != null) {
            BlockPos pos2 = pos.offset(face.getOpposite());
            BlockState blockState = mc.world.getBlockState(pos2);
            if (!blockState.isAir() && !blockState.isReplaceable()) {
                return new ErrorKillerFlager.Support(pos2.toImmutable(), face);
            }
        }

        for (Direction direction : Direction.values()) {
            BlockPos pos2 = pos.offset(direction);
            BlockState blockState = mc.world.getBlockState(pos2);
            if (!blockState.isAir() && !blockState.isReplaceable()) {
                return new ErrorKillerFlager.Support(pos2.toImmutable(), direction.getOpposite());
            }
        }

        return null;
    }

    private boolean useItem(ErrorKillerFlager.Data_rd placementItem, float[] var2) {
        if (placementItem.hand() == Hand.MAIN_HAND) {
            this.selectSlot(placementItem.slot());
        }

        return this.interactItem(placementItem.hand(), var2).isAccepted();
    }

    private boolean tickPlacement() {
        if (!mc.world.getFluidState(this.blockPos14).isStill()) {
            ErrorKillerFlager.Data_rd placementItem = this.selectPlacementItem(this.blockPos14);
            if (placementItem == null) {
                return false;
            }

            ErrorKillerFlager.Support support = this.supportFromHit(this.blockPos14, this.hitResult);
            ErrorKillerFlager.Data_py data = this.aimAtSupport(this.blockPos14, support);
            if (data == null) {
                return false;
            }

            BlockHitResult hitResult;
            label45: {
                BlockHitResult hitResult2 = this.hitResult;
                Direction direction;
                BlockPos pos;
                Vec3d vec;
                if (hitResult2 != null) {
                    if (support == null) {
                        hitResult = hitResult2;
                        break label45;
                    }

                    if (!data.support().pos().equals(support.pos())) {
                        hitResult = hitResult2;
                        break label45;
                    }

                    if (data.support().face() != support.face()) {
                        hitResult = hitResult2;
                        break label45;
                    }

                    Vec3d vec2 = data.point();
                    Direction direction2 = data.support().face();
                    BlockPos pos2 = data.support().pos();
                    direction = direction2;
                    pos = pos2;
                    vec = vec2;
                } else {
                    Vec3d vec2 = data.point();
                    Direction direction2 = data.support().face();
                    BlockPos pos2 = data.support().pos();
                    direction = direction2;
                    pos = pos2;
                    vec = vec2;
                }

                BlockHitResult hitResult3 = new BlockHitResult(vec, direction, pos, false);
                hitResult = hitResult3;
            }

            this.hitResult = hitResult;
            long placeDelay = this.placeDelay.getValue().longValue();
            if (placeDelay != 0L && placeDelay > 0L) {
                boolean[] aboolean = new boolean[1];
                this.runGuarded(() -> {
                    aboolean[0] = this.useItem(placementItem, data.angles());
                    this.resumeSprint();
                });
                if (aboolean[0]) {
                    this.placementItem = placementItem;
                    this.longValue41 = placeDelay + System.currentTimeMillis();
                    this.modeOj = ErrorKillerFlager.Mode_oj.DRAINING;
                    return true;
                }

                return false;
            }

            boolean[] aboolean1 = new boolean[1];
            this.runGuarded(() -> {
                aboolean1[0] = this.useItem(placementItem, data.angles());
                this.resumeSprint();
            });
            if (!aboolean1[0]) {
                return false;
            }

            this.placementItem = placementItem;
            this.longValue41 = System.currentTimeMillis() + 50L;
            this.modeOj = ErrorKillerFlager.Mode_oj.DRAINING;
        } else {
            this.runGuarded(() -> {
                this.pickUpFluid(this.blockPos14, null);
                this.restoreSlot();
                this.interactBlock(this.hitResult);
                this.resumeSprint();
            });
            this.resetState(true);
        }

        return true;
    }

    private void interactBlock(BlockHitResult hitResult) {
        if (hitResult != null && mc.player != null && mc.interactionManager != null) {
            ActionResult result = mc.interactionManager.interactBlock(mc.player, this.mainHand2, hitResult);
            if (result.isAccepted()) {
                mc.player.swingHand(this.mainHand2);
            }
        }
    }

    private void runGuarded(Runnable action) {
        this.flag153 = true;
        action.run();
        this.flag153 = false;
    }

    private void restoreSlot() {
        if (this.selectedSlot24 >= 0) {
            int selectedSlot = this.selectedSlot24;
            if (selectedSlot <= 8 && mc.player != null && mc.getNetworkHandler() != null) {
                this.selectSlot(this.selectedSlot24);
            }
        }
    }

    private void pickUpFluid(BlockPos pos, ErrorKillerFlager.Data_rd placementItem) {
        if (mc.world.getFluidState(pos).isStill()) {
            ErrorKillerFlager.Data_rd data = this.filledBucket(placementItem);
            if (data != null) {
                float[] afloat = this.anglesTo(pos);
                if (afloat != null) {
                    if (data.hand() == Hand.MAIN_HAND) {
                        this.selectSlot(data.slot());
                    }

                    this.interactItem(data.hand(), afloat);
                }
            }
        }
    }

    private ActionResult interactItem(Hand hand, float[] var2) {
        float yaw = mc.player.getYaw();
        float pitch = mc.player.getPitch();

        MinecraftClient client;
        try {
            client = mc;
        } catch (Throwable throwable) {
            mc.player.setYaw(yaw);
            mc.player.setPitch(pitch);
            throw throwable;
        }

        client.player.setYaw(var2[0]);

        MinecraftClient client2;
        try {
            client2 = mc;
        } catch (Throwable throwable) {
            mc.player.setYaw(yaw);
            mc.player.setPitch(pitch);
            throw throwable;
        }

        client2.player.setPitch(var2[1]);

        MinecraftClient client3;
        ClientPlayerInteractionManager interactionManager;
        try {
            MinecraftClient client4 = mc;
            interactionManager = client4.interactionManager;
            client3 = mc;
        } catch (Throwable throwable) {
            mc.player.setYaw(yaw);
            mc.player.setPitch(pitch);
            throw throwable;
        }

        ActionResult actionResult = interactionManager.interactItem(client3.player, hand);
        mc.player.setYaw(yaw);
        mc.player.setPitch(pitch);
        return actionResult;
    }

    private void selectSlot(int selectedSlot) {
        if (selectedSlot >= 0 && selectedSlot <= 8 && mc.player != null && mc.getNetworkHandler() != null && mc.player.getInventory().getSelectedSlot() != selectedSlot) {
            mc.player.getInventory().setSelectedSlot(selectedSlot);
            mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(selectedSlot));
        }
    }

    private void resumeSprint() {
        if (this.flag152 && mc.player != null && !mc.options.sneakKey.isPressed() && mc.options.forwardKey.isPressed()) {
            mc.player.setSprinting(true);
        }
    }

    private void resetState(boolean var1) {
        if (var1) {
            this.restoreSlot();
        }

        this.modeOj = ErrorKillerFlager.Mode_oj.IDLE;
        this.blockPos14 = null;
        this.hitResult = null;
        this.mainHand2 = Hand.MAIN_HAND;
        this.selectedSlot24 = -1;
        this.placementItem = null;
        this.flag152 = false;
        this.flag153 = false;
    }

    private void attackTarget() {
        mc.interactionManager.attackBlock(this.blockPos14, this.up2);
        mc.player.swingHand(Hand.MAIN_HAND);
        this.lastTime68 = System.currentTimeMillis();
        this.modeOj = ErrorKillerFlager.Mode_oj.BREAKING;
    }

    private void sendBreakPackets() {
        if (this.blockPos14 != null && this.up2 != null && mc.player != null && mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, this.blockPos14, this.up2));
            mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.blockPos14, this.up2));
            mc.player.swingHand(Hand.MAIN_HAND);
            long delayMs = this.placeDelay.getValue().longValue();
            if (delayMs > 0L) {
                this.longValue41 = System.currentTimeMillis() + delayMs;
                this.modeOj = ErrorKillerFlager.Mode_oj.PLACING;
            } else {
                this.runGuarded(() -> {
                    this.interactBlock(this.hitResult);
                    this.resumeSprint();
                });
                this.resetState(true);
            }
        }
    }

    private void tickMethod() {
        String method = this.method.getValue();
        int i = method.hashCode();
        int j;
        if (i != -1911998296) {
            if (i == 67979690 && method.equals("Fluid")) {
                j = 0;
            } else {
                j = -1;
            }
        } else {
            j = !method.equals("Packet") ? -1 : 1;
        }

        boolean flagx;
        label38: {
            boolean flag1;
            if (j != 0) {
                if (j != 1 && !mc.player.getAbilities().creativeMode) {
                    flagx = true;
                    break label38;
                }

                flag1 = false;
            } else {
                flag1 = true;
            }

            flagx = flag1;
        }

        if (flagx) {
            if (this.tickPlacement()) {
                return;
            }

            if (method.equals("Fluid")) {
                this.resetState(true);
                return;
            }
        }

        this.sendBreakPackets();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.resetState(true);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_py(ErrorKillerFlager.Support support, Vec3d point, float[] angles) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_rd(Hand hand, int slot) {
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_oj {
        IDLE,
        BREAKING,
        DRAINING,
        PLACING;
    }

    @Environment(EnvType.CLIENT)
    private static record Support(BlockPos pos, Direction face) {
    }
}
