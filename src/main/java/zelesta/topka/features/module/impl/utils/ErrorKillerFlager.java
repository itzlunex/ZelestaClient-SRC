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
    private static final long LONG_VALUE = 3000L;
    private static final double[] DOUBLE_VALUES = new double[]{0.1, 0.9, 0.25, 0.75, 0.5};
    private static final double[] DOUBLE_VALUES_2 = new double[]{0.5, 0.25, 0.75};
    private ErrorKillerFlager.Mode_oj modeOj = ErrorKillerFlager.Mode_oj.IDLE;
    private BlockPos blockPos;
    private BlockHitResult blockHitResult;
    private Direction direction = Direction.UP;
    private Hand hand = Hand.MAIN_HAND;
    private int intValue = -1;
    private ErrorKillerFlager.Data_rd dataRd;
    private boolean flag;
    private boolean flag2;
    private long longValue;
    private long longValue2;

    public static ErrorKillerFlager get() {
        return Modules.get(ErrorKillerFlager.class);
    }

    @Subscribe
    public void onInteractBlock(InteractBlockEvent var1) {
        if (!this.flag2
            && this.modeOj == ErrorKillerFlager.Mode_oj.IDLE
            && mc.player != null
            && mc.world != null
            && mc.interactionManager != null
            && mc.getNetworkHandler() != null
            && mc.currentScreen == null
            && var1.getPlayer() == mc.player
            && !AutoTotem.get().isSwapping()
            && this.priv_dmt(mc.player.getStackInHand(var1.getHand()))) {
            BlockHitResult blockhitresult = var1.getHitResult();
            BlockPos blockpos = this.priv_jmt(blockhitresult);
            if (blockpos != null && mc.world.isInBuildLimit(blockpos)) {
                double d0 = mc.player.getBlockInteractionRange();
                if (!(mc.player.getEyePos().squaredDistanceTo(blockpos.toCenterPos()) > (d0 + 1.0) * (d0 + 1.0))) {
                    BlockHitResult blockhitresult1 = this.priv_zmt(blockpos, blockhitresult, this.priv_qmt(blockpos, blockhitresult));
                    var1.cancel();
                    this.blockPos = blockpos.toImmutable();
                    this.hand = var1.getHand();
                    this.blockHitResult = blockhitresult1;
                    this.direction = blockhitresult.getSide();
                    this.intValue = mc.player.getInventory().getSelectedSlot();
                    boolean flagx;
                    if (this.keepSprint.getValue() && (mc.player.isSprinting() || mc.options.sprintKey.isPressed())) {
                        flagx = true;
                    } else {
                        flagx = false;
                    }

                    this.flag = flagx;
                    this.dataRd = null;
                    if (!this.breakMode.is("Legit")) {
                        this.priv_pms();
                    } else {
                        this.priv_fms();
                    }
                }
            }
        }
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (this.modeOj != ErrorKillerFlager.Mode_oj.IDLE) {
            boolean flagx;
            label79:
            if (mc.player != null && mc.world != null && mc.interactionManager != null && mc.getNetworkHandler() != null) {
                if (this.blockPos != null && mc.world.isInBuildLimit(this.blockPos)) {
                    double d0 = mc.player.getBlockInteractionRange();
                    if (!(mc.player.getEyePos().squaredDistanceTo(this.blockPos.toCenterPos()) > (d0 + 1.5) * (d0 + 1.5))) {
                        long i = System.currentTimeMillis();
                        int j = this.modeOj.ordinal();
                        if (j != 1) {
                            if (j - 1 != 1) {
                                if (j + -2 == 1) {
                                    long k = this.longValue;
                                    if (i != k && i <= k) {
                                        return;
                                    }

                                    if (!this.priv_hmt(mc.world.getBlockState(this.blockPos))) {
                                        this.priv_bbms(() -> {
                                            this.priv_aams(this.blockHitResult);
                                            this.priv_cmt();
                                        });
                                    }
                                }

                                this.priv_amt(true);
                            } else {
                                long l = this.longValue;
                                if (i == l || i > l) {
                                    this.priv_bbms(() -> {
                                        this.priv_nms(this.blockPos, this.dataRd);
                                        this.priv_bmt();
                                        if (!this.priv_hmt(mc.world.getBlockState(this.blockPos))) {
                                            this.priv_aams(this.blockHitResult);
                                        }

                                        this.priv_cmt();
                                    });
                                    this.priv_amt(true);
                                    return;
                                }
                            }

                            return;
                        }

                        if (this.priv_kmt()) {
                            long j1 = this.placeDelay.getValue().longValue();
                            if (j1 != 0L && j1 > 0L) {
                                this.longValue = i + j1;
                                this.modeOj = ErrorKillerFlager.Mode_oj.PLACING;
                            } else {
                                this.priv_bbms(() -> {
                                    this.priv_aams(this.blockHitResult);
                                    this.priv_cmt();
                                });
                                this.priv_amt(true);
                            }

                            return;
                        }

                        long i1 = this.longValue2;
                        if (i - i1 == 3000L || i - i1 <= 3000L) {
                            mc.interactionManager.updateBlockBreakingProgress(this.blockPos, this.direction);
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

            this.priv_amt(flagx);
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_amt(false);
    }

    private BlockHitResult priv_imt(Vec3d var1, float[] var2, double var3, FluidHandling var5) {
        Vec3d vec3d = var1.add(Vec3d.fromPolar(var2[1], var2[0]).multiply(var3));
        ClientWorld clientworld = mc.world;
        ShapeType shapetype = ShapeType.OUTLINE;
        ClientPlayerEntity clientplayerentity = mc.player;
        return clientworld.raycast(new RaycastContext(var1, vec3d, shapetype, var5, clientplayerentity));
    }

    private ErrorKillerFlager.Data_rd priv_umt(BlockPos var1) {
        boolean flagx = Boolean.TRUE.equals(mc.world.getEnvironmentAttributes().getAttributeValue(EnvironmentAttributes.WATER_EVAPORATES_GAMEPLAY, var1));
        String s = this.fluid.getValue();
        int i = s.hashCode();
        int j;
        if (i != 2361088) {
            if (i != 83350775) {
                j = -1;
            } else if (s.equals("Water")) {
                j = 0;
            } else {
                j = -1;
            }
        } else {
            j = !s.equals("Lava") ? -1 : 1;
        }

        ErrorKillerFlager.Data_rd errorkillerflager$data_rd1;
        if (j != 0) {
            Item item;
            if (j != 1) {
                if (!flagx) {
                    ErrorKillerFlager.Data_rd errorkillerflager$data_rd = this.priv_omt(Items.WATER_BUCKET);
                    if (errorkillerflager$data_rd != null) {
                        return errorkillerflager$data_rd;
                    }

                    item = Items.LAVA_BUCKET;
                } else {
                    item = Items.LAVA_BUCKET;
                }
            } else {
                item = Items.LAVA_BUCKET;
            }

            errorkillerflager$data_rd1 = this.priv_omt(item);
        } else {
            errorkillerflager$data_rd1 = this.priv_omt(Items.WATER_BUCKET);
        }

        return errorkillerflager$data_rd1;
    }

    private boolean priv_hmt(BlockState var1) {
        Block block = var1.getBlock();
        String s;
        MultiModeSetting multimodesetting;
        if (block instanceof LeverBlock) {
            s = "Levers";
            multimodesetting = this.targets;
        } else {
            if (!(block instanceof ButtonBlock)) {
                if (!(block instanceof AbstractTorchBlock)) {
                    return false;
                }

                boolean flag2x = this.targets.getValue("Torches");
                boolean flag3 = false;
                return !flag3 ? flag2x : false;
            }

            s = "Buttons";
            multimodesetting = this.targets;
        }

        boolean flagx = multimodesetting.getValue(s);
        boolean flag1 = false;
        return !flag1 ? flagx : false;
    }

    private ErrorKillerFlager.Data_rd priv_omt(Item var1) {
        int i = mc.player.getInventory().getSelectedSlot();
        Hand handx;
        int i1;
        if (!mc.player.getInventory().getStack(i).isOf(var1)) {
            int j = 0;

            while (true) {
                if (j >= 9) {
                    if (this.hand == Hand.MAIN_HAND && mc.player.getOffHandStack().isOf(var1)) {
                        byte b0 = -1;
                        Hand hand1 = Hand.OFF_HAND;
                        return new ErrorKillerFlager.Data_rd(hand1, b0);
                    }

                    return null;
                }

                if (mc.player.getInventory().getStack(j).isOf(var1)) {
                    handx = Hand.MAIN_HAND;
                    i1 = j;
                    break;
                }

                j++;
            }
        } else {
            handx = Hand.MAIN_HAND;
            i1 = i;
        }

        return new ErrorKillerFlager.Data_rd(handx, i1);
    }

    private BlockHitResult priv_zmt(BlockPos var1, BlockHitResult var2, ErrorKillerFlager.Support var3) {
        BlockHitResult blockhitresult;
        if (var2 != null && var2.getBlockPos().offset(var2.getSide()).equals(var1)) {
            blockhitresult = var2;
        } else if (var3 != null) {
            blockhitresult = new BlockHitResult(CrystalUtil.faceCenter(var3.pos(), var3.face()), var3.face(), var3.pos(), false);
        } else {
            blockhitresult = null;
        }

        return blockhitresult;
    }

    private ErrorKillerFlager.Data_py priv_smt(BlockPos var1, ErrorKillerFlager.Support var2) {
        Vec3d vec3d = mc.player.getEyePos();
        double d0 = mc.player.getBlockInteractionRange();
        float[] afloat = new float[]{mc.player.getYaw(), mc.player.getPitch()};
        BlockHitResult blockhitresult = this.priv_imt(vec3d, afloat, d0, FluidHandling.NONE);
        ErrorKillerFlager.Data_py errorkillerflager$data_py;
        if (blockhitresult.getType() == Type.BLOCK && blockhitresult.getBlockPos().offset(blockhitresult.getSide()).equals(var1)) {
            errorkillerflager$data_py = new ErrorKillerFlager.Data_py(
                new ErrorKillerFlager.Support(blockhitresult.getBlockPos().toImmutable(), blockhitresult.getSide()),
                blockhitresult.getPos(),
                afloat
            );
        } else {
            if (var2 != null) {
                ErrorKillerFlager.Data_py errorkillerflager$data_py1 = this.priv_xmt(var2, vec3d, d0);
                if (errorkillerflager$data_py1 != null) {
                    return errorkillerflager$data_py1;
                }
            }

            for (Direction directionx : Direction.values()) {
                BlockPos blockpos = var1.offset(directionx);
                Direction direction1 = directionx.getOpposite();
                if (var2 == null || !blockpos.equals(var2.pos()) || direction1 != var2.face()) {
                    BlockState blockstate = mc.world.getBlockState(blockpos);
                    if (!blockstate.isAir() && !blockstate.isReplaceable()) {
                        ErrorKillerFlager.Data_py errorkillerflager$data_py2 = this.priv_xmt(
                            new ErrorKillerFlager.Support(blockpos.toImmutable(), direction1), vec3d, d0
                        );
                        if (errorkillerflager$data_py2 != null) {
                            return errorkillerflager$data_py2;
                        }
                    }
                }
            }

            errorkillerflager$data_py = null;
        }

        return errorkillerflager$data_py;
    }

    private boolean priv_dmt(ItemStack var1) {
        if (var1 != null && !var1.isEmpty()) {
            Item item = var1.getItem();
            if (item instanceof BlockItem) {
                String s = this.blocks.getValue();
                int i = s.hashCode();
                int j;
                if (i != 665616597) {
                    if (i == 2005532782) {
                        if (s.equals("Cobweb Only")) {
                            j = 0;
                        } else {
                            j = -1;
                        }
                    } else {
                        j = -1;
                    }
                } else {
                    j = !s.equals("Web & Full") ? -1 : 1;
                }

                boolean flagx;
                if (j != 0) {
                    if (j != 1) {
                        flagx = true;
                    } else {
                        if (!var1.isOf(Items.COBWEB)) {
                            boolean flag1 = ((BlockItem)item).getBlock().getDefaultState().isFullCube(mc.world, BlockPos.ORIGIN);
                            if (!flag1) {
                                return flag1;
                            }
                        }

                        flagx = true;
                    }
                } else {
                    flagx = var1.isOf(Items.COBWEB);
                }

                return flagx;
            }
        }

        return false;
    }

    private boolean priv_gmt(BlockState var1) {
        boolean flag1;
        if (!var1.hasBlockEntity()) {
            Block block = var1.getBlock();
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

    private float[] priv_emt(BlockPos var1) {
        Vec3d vec3d = mc.player.getEyePos();
        double d0 = mc.player.getBlockInteractionRange();
        float[] afloat = new float[]{mc.player.getYaw(), mc.player.getPitch()};
        BlockHitResult blockhitresult = this.priv_imt(vec3d, afloat, d0, FluidHandling.SOURCE_ONLY);
        float[] afloat1;
        if (blockhitresult.getType() == Type.BLOCK && blockhitresult.getBlockPos().equals(var1)) {
            afloat1 = afloat;
        } else {
            for (double d1 : DOUBLE_VALUES_2) {
                for (double d2 : DOUBLE_VALUES_2) {
                    for (double d3 : DOUBLE_VALUES_2) {
                        int i = var1.getX();
                        int j = var1.getY();
                        int k = var1.getZ();
                        Vec3d vec3d1 = new Vec3d((double)i + d1, (double)j + d2, (double)k + d3);
                        if (!(vec3d.squaredDistanceTo(vec3d1) > d0 * d0)) {
                            float[] afloat2 = CrystalUtil.anglesTo(vec3d1);
                            BlockHitResult blockhitresult1 = this.priv_imt(vec3d, afloat2, d0, FluidHandling.SOURCE_ONLY);
                            if (blockhitresult1.getType() == Type.BLOCK && blockhitresult1.getBlockPos().equals(var1)) {
                                return afloat2;
                            }
                        }
                    }
                }
            }

            afloat1 = null;
        }

        return afloat1;
    }

    private ErrorKillerFlager.Data_rd priv_vmt(ErrorKillerFlager.Data_rd var1) {
        if (var1 != null && mc.player.getStackInHand(var1.hand()).isOf(Items.BUCKET) && var1.hand() == Hand.OFF_HAND) {
            return var1;
        } else {
            if (var1 != null && var1.hand() == Hand.MAIN_HAND && var1.slot() >= 0) {
                int j = var1.slot();
                if (j <= 8 && mc.player.getInventory().getStack(var1.slot()).isOf(Items.BUCKET)) {
                    return var1;
                }
            }

            return this.priv_omt(Items.BUCKET);
        }
    }

    private Direction priv_rmt(BlockState var1) {
        Block block = var1.getBlock();
        Object object1;
        if (!(block instanceof WallMountedBlock)) {
            Object object;
            if (!(block instanceof WallRedstoneTorchBlock)) {
                if (!(block instanceof WallTorchBlock)) {
                    if (!(block instanceof AbstractTorchBlock)) {
                        object1 = null;
                        return (Direction)object1;
                    }

                    object = Direction.UP;
                } else {
                    Comparable comparable = var1.get(WallTorchBlock.FACING);
                    if (comparable == null) {
                        return (Direction)comparable;
                    }

                    object = comparable;
                }
            } else {
                Comparable comparable1 = var1.get(WallRedstoneTorchBlock.FACING);
                if (comparable1 == null) {
                    return (Direction)comparable1;
                }

                object = comparable1;
            }

            object1 = object;
        } else {
            object1 = switch ((BlockFace)var1.get(WallMountedBlock.FACE)) {
                case FLOOR -> Direction.UP;
                case CEILING -> Direction.DOWN;
                case WALL -> {
                    Comparable comparable2 = var1.get(WallMountedBlock.FACING);
                    yield comparable2 == null ? comparable2 : comparable2;
                }
                default -> throw new MatchException(null, null);
            };
        }

        return (Direction)object1;
    }

    private ErrorKillerFlager.Data_py priv_xmt(ErrorKillerFlager.Support var1, Vec3d var2, double var3) {
        BlockPos blockpos = var1.pos();
        Direction directionx = var1.face();

        float f = switch (directionx) {
            case DOWN, WEST, NORTH -> 0.0F;
            default -> 0.0F;
        };

        for (double d0 : DOUBLE_VALUES) {
            for (double d1 : DOUBLE_VALUES) {
                double d2;
                double d3;
                double d4;
                switch (directionx.getAxis()) {
                    case X:
                        int k1 = blockpos.getX();
                        int l1 = blockpos.getY();
                        int i2 = blockpos.getZ();
                        double d6 = (double)i2 + d1;
                        double d8 = (double)l1 + d0;
                        d2 = (double)k1 + (double)f;
                        d3 = d8;
                        d4 = d6;
                        break;
                    case Y:
                        int l = blockpos.getX();
                        int i1 = blockpos.getY();
                        int j1 = blockpos.getZ();
                        double d5 = (double)j1 + d1;
                        double d7 = (double)i1 + (double)f;
                        d2 = (double)l + d0;
                        d3 = d7;
                        d4 = d5;
                        break;
                    case Z:
                        int i = blockpos.getX();
                        int j = blockpos.getY();
                        int k = blockpos.getZ();
                        double d9 = (double)k + (double)f;
                        double d10 = (double)j + d1;
                        d2 = (double)i + d0;
                        d3 = d10;
                        d4 = d9;
                        break;
                    default:
                        throw new MatchException(null, null);
                }

                Vec3d vec3d = new Vec3d(d2, d3, d4);
                if (!(var2.squaredDistanceTo(vec3d) > var3 * var3)) {
                    float[] afloat = CrystalUtil.anglesTo(vec3d);
                    BlockHitResult blockhitresult = this.priv_imt(var2, afloat, var3, FluidHandling.NONE);
                    if (blockhitresult.getType() == Type.BLOCK
                        && blockhitresult.getBlockPos().equals(blockpos)
                        && blockhitresult.getSide() == directionx) {
                        return new ErrorKillerFlager.Data_py(var1, vec3d, afloat);
                    }
                }
            }
        }

        return null;
    }

    private boolean priv_kmt() {
        boolean flagx;
        if (!this.priv_hmt(mc.world.getBlockState(this.blockPos)) && !mc.world.getFluidState(this.blockPos).isStill()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private BlockPos priv_jmt(BlockHitResult var1) {
        BlockPos blockpos = var1.getBlockPos();
        BlockPos blockpos1;
        if (this.priv_hmt(mc.world.getBlockState(blockpos))) {
            blockpos1 = blockpos;
        } else {
            if (!this.triggerOnNeighbors.getValue()) {
                return null;
            }

            BlockPos blockpos2 = blockpos.offset(var1.getSide());
            if (!this.priv_hmt(mc.world.getBlockState(blockpos2))) {
                return null;
            }

            blockpos1 = blockpos2;
        }

        return blockpos1;
    }

    private ErrorKillerFlager.Support priv_qmt(BlockPos var1, BlockHitResult var2) {
        if (var2 != null && var2.getBlockPos().offset(var2.getSide()).equals(var1)) {
            BlockState blockstate = mc.world.getBlockState(var2.getBlockPos());
            if (!blockstate.isAir() && !blockstate.isReplaceable()) {
                return new ErrorKillerFlager.Support(var2.getBlockPos().toImmutable(), var2.getSide());
            }
        }

        Direction directionx = this.priv_rmt(mc.world.getBlockState(var1));
        if (directionx != null) {
            BlockPos blockpos = var1.offset(directionx.getOpposite());
            BlockState blockstate1 = mc.world.getBlockState(blockpos);
            if (!blockstate1.isAir() && !blockstate1.isReplaceable()) {
                return new ErrorKillerFlager.Support(blockpos.toImmutable(), directionx);
            }
        }

        for (Direction direction1 : Direction.values()) {
            BlockPos blockpos1 = var1.offset(direction1);
            BlockState blockstate2 = mc.world.getBlockState(blockpos1);
            if (!blockstate2.isAir() && !blockstate2.isReplaceable()) {
                return new ErrorKillerFlager.Support(blockpos1.toImmutable(), direction1.getOpposite());
            }
        }

        return null;
    }

    private boolean priv_mms(ErrorKillerFlager.Data_rd var1, float[] var2) {
        if (var1.hand() == Hand.MAIN_HAND) {
            this.priv_tmt(var1.slot());
        }

        return this.priv_yms(var1.hand(), var2).isAccepted();
    }

    private boolean priv_wms() {
        if (!mc.world.getFluidState(this.blockPos).isStill()) {
            ErrorKillerFlager.Data_rd errorkillerflager$data_rd = this.priv_umt(this.blockPos);
            if (errorkillerflager$data_rd == null) {
                return false;
            }

            ErrorKillerFlager.Support errorkillerflager$support = this.priv_qmt(this.blockPos, this.blockHitResult);
            ErrorKillerFlager.Data_py errorkillerflager$data_py = this.priv_smt(this.blockPos, errorkillerflager$support);
            if (errorkillerflager$data_py == null) {
                return false;
            }

            BlockHitResult blockhitresult1;
            label45: {
                BlockHitResult blockhitresult = this.blockHitResult;
                Direction direction1;
                BlockPos blockpos1;
                Vec3d vec3d1;
                if (blockhitresult != null) {
                    if (errorkillerflager$support == null) {
                        blockhitresult1 = blockhitresult;
                        break label45;
                    }

                    if (!errorkillerflager$data_py.support().pos().equals(errorkillerflager$support.pos())) {
                        blockhitresult1 = blockhitresult;
                        break label45;
                    }

                    if (errorkillerflager$data_py.support().face() != errorkillerflager$support.face()) {
                        blockhitresult1 = blockhitresult;
                        break label45;
                    }

                    Vec3d vec3d = errorkillerflager$data_py.point();
                    Direction directionx = errorkillerflager$data_py.support().face();
                    BlockPos blockpos = errorkillerflager$data_py.support().pos();
                    direction1 = directionx;
                    blockpos1 = blockpos;
                    vec3d1 = vec3d;
                } else {
                    Vec3d vec3d2 = errorkillerflager$data_py.point();
                    Direction direction2 = errorkillerflager$data_py.support().face();
                    BlockPos blockpos2 = errorkillerflager$data_py.support().pos();
                    direction1 = direction2;
                    blockpos1 = blockpos2;
                    vec3d1 = vec3d2;
                }

                BlockHitResult blockhitresult2 = new BlockHitResult(vec3d1, direction1, blockpos1, false);
                blockhitresult1 = blockhitresult2;
            }

            this.blockHitResult = blockhitresult1;
            long i = this.placeDelay.getValue().longValue();
            if (i != 0L && i > 0L) {
                boolean[] aboolean = new boolean[1];
                this.priv_bbms(() -> {
                    aboolean[0] = this.priv_mms(errorkillerflager$data_rd, errorkillerflager$data_py.angles());
                    this.priv_cmt();
                });
                if (aboolean[0]) {
                    this.dataRd = errorkillerflager$data_rd;
                    this.longValue = i + System.currentTimeMillis();
                    this.modeOj = ErrorKillerFlager.Mode_oj.DRAINING;
                    return true;
                }

                return false;
            }

            boolean[] aboolean1 = new boolean[1];
            this.priv_bbms(() -> {
                aboolean1[0] = this.priv_mms(errorkillerflager$data_rd, errorkillerflager$data_py.angles());
                this.priv_cmt();
            });
            if (!aboolean1[0]) {
                return false;
            }

            this.dataRd = errorkillerflager$data_rd;
            this.longValue = System.currentTimeMillis() + 50L;
            this.modeOj = ErrorKillerFlager.Mode_oj.DRAINING;
        } else {
            this.priv_bbms(() -> {
                this.priv_nms(this.blockPos, null);
                this.priv_bmt();
                this.priv_aams(this.blockHitResult);
                this.priv_cmt();
            });
            this.priv_amt(true);
        }

        return true;
    }

    private void priv_aams(BlockHitResult var1) {
        if (var1 != null && mc.player != null && mc.interactionManager != null) {
            ActionResult result = mc.interactionManager.interactBlock(mc.player, this.hand, var1);
            if (result.isAccepted()) {
                mc.player.swingHand(this.hand);
            }
        }
    }

    private void priv_bbms(Runnable var1) {
        this.flag2 = true;
        var1.run();
        this.flag2 = false;
    }

    private void priv_bmt() {
        if (this.intValue >= 0) {
            int j = this.intValue;
            if (j <= 8 && mc.player != null && mc.getNetworkHandler() != null) {
                this.priv_tmt(this.intValue);
            }
        }
    }

    private void priv_nms(BlockPos var1, ErrorKillerFlager.Data_rd var2) {
        if (mc.world.getFluidState(var1).isStill()) {
            ErrorKillerFlager.Data_rd errorkillerflager$data_rd = this.priv_vmt(var2);
            if (errorkillerflager$data_rd != null) {
                float[] afloat = this.priv_emt(var1);
                if (afloat != null) {
                    if (errorkillerflager$data_rd.hand() == Hand.MAIN_HAND) {
                        this.priv_tmt(errorkillerflager$data_rd.slot());
                    }

                    this.priv_yms(errorkillerflager$data_rd.hand(), afloat);
                }
            }
        }
    }

    private ActionResult priv_yms(Hand var1, float[] var2) {
        float f = mc.player.getYaw();
        float f1 = mc.player.getPitch();

        MinecraftClient minecraftclient;
        try {
            minecraftclient = mc;
        } catch (Throwable var12) {
            mc.player.setYaw(f);
            mc.player.setPitch(f1);
            throw var12;
        }

        minecraftclient.player.setYaw(var2[0]);

        MinecraftClient minecraftclient1;
        try {
            minecraftclient1 = mc;
        } catch (Throwable var11) {
            mc.player.setYaw(f);
            mc.player.setPitch(f1);
            throw var11;
        }

        minecraftclient1.player.setPitch(var2[1]);

        MinecraftClient minecraftclient3;
        ClientPlayerInteractionManager clientplayerinteractionmanager;
        try {
            MinecraftClient minecraftclient2 = mc;
            clientplayerinteractionmanager = minecraftclient2.interactionManager;
            minecraftclient3 = mc;
        } catch (Throwable var10) {
            mc.player.setYaw(f);
            mc.player.setPitch(f1);
            throw var10;
        }

        ActionResult actionresult = clientplayerinteractionmanager.interactItem(minecraftclient3.player, var1);
        mc.player.setYaw(f);
        mc.player.setPitch(f1);
        return actionresult;
    }

    private void priv_tmt(int var1) {
        if (var1 >= 0 && var1 <= 8 && mc.player != null && mc.getNetworkHandler() != null && mc.player.getInventory().getSelectedSlot() != var1) {
            mc.player.getInventory().setSelectedSlot(var1);
            mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(var1));
        }
    }

    private void priv_cmt() {
        if (this.flag && mc.player != null && !mc.options.sneakKey.isPressed() && mc.options.forwardKey.isPressed()) {
            mc.player.setSprinting(true);
        }
    }

    private void priv_amt(boolean var1) {
        if (var1) {
            this.priv_bmt();
        }

        this.modeOj = ErrorKillerFlager.Mode_oj.IDLE;
        this.blockPos = null;
        this.blockHitResult = null;
        this.hand = Hand.MAIN_HAND;
        this.intValue = -1;
        this.dataRd = null;
        this.flag = false;
        this.flag2 = false;
    }

    private void priv_fms() {
        mc.interactionManager.attackBlock(this.blockPos, this.direction);
        mc.player.swingHand(Hand.MAIN_HAND);
        this.longValue2 = System.currentTimeMillis();
        this.modeOj = ErrorKillerFlager.Mode_oj.BREAKING;
    }

    private void priv_lms() {
        if (this.blockPos != null && this.direction != null && mc.player != null && mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, this.blockPos, this.direction));
            mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.blockPos, this.direction));
            mc.player.swingHand(Hand.MAIN_HAND);
            long delayMs = this.placeDelay.getValue().longValue();
            if (delayMs > 0L) {
                this.longValue = System.currentTimeMillis() + delayMs;
                this.modeOj = ErrorKillerFlager.Mode_oj.PLACING;
            } else {
                this.priv_bbms(() -> {
                    this.priv_aams(this.blockHitResult);
                    this.priv_cmt();
                });
                this.priv_amt(true);
            }
        }
    }

    private void priv_pms() {
        String s = this.method.getValue();
        int i = s.hashCode();
        int j;
        if (i != -1911998296) {
            if (i == 67979690 && s.equals("Fluid")) {
                j = 0;
            } else {
                j = -1;
            }
        } else {
            j = !s.equals("Packet") ? -1 : 1;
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
            if (this.priv_wms()) {
                return;
            }

            if (s.equals("Fluid")) {
                this.priv_amt(true);
                return;
            }
        }

        this.priv_lms();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_amt(true);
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
