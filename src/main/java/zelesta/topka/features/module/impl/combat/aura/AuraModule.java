package zelesta.topka.features.module.impl.combat.aura;

import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.NoteBlock;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.network.packet.s2c.play.BlockBreakingProgressS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.block.ShapeContext;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.engine.Client;
import zelesta.engine.PreLaunch;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.combat.AutoTotem;
import zelesta.topka.features.module.impl.combat.FakeLag;
import zelesta.topka.features.module.impl.render.BlockEffects;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.theme.ThemeColors;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.combat.CrystalUtil;

@Environment(EnvType.CLIENT)
public abstract class AuraModule extends Module {
    private static volatile boolean nativeModuleGate = true;
    private static final int INT_VALUE = 3;
    private static final int INT_VALUE_2 = 1;
    private static final long LONG_VALUE = 1500L;
    private static final double[] DOUBLE_VALUES = new double[]{0.2, 0.8};
    public final ModeSetting timing = new ModeSetting(this, "Timing", "Vanilla", "Instant").onAction(this::priv_vdg);
    public final NumberSetting blocksPerAction = new NumberSetting(this, "Blocks per action", 6.0F, 2.0F, 20.0F, 1.0F).setVisible(this::priv_idg);
    public final NumberSetting delayPerAction = new NumberSetting(this, "Delay per action", 0.0F, 0.0F, 10.0F, 1.0F).setVisible(this::priv_idg);
    public final BooleanSetting rotate = new BooleanSetting(this, "Rotate", true).onAction(this::priv_vdg);
    public final ModeSetting placeMode = new ModeSetting(this, "Place mode", "Packet", "Normal").set("Normal");
    public final ModeSetting interactMode = new ModeSetting(this, "Interact", "Vanilla", "Strict", "Air Place", "Grim").set("Strict").onAction(this::priv_vdg);
    public final ModeSetting switchMode = new ModeSetting(this, "Switch", "Silent", "Normal", "Alternative");
    public final NumberSetting range = new NumberSetting(this, "Range", 4.0F, 2.0F, 10.0F, 0.1F).setVisible(this::showRange);
    public final NumberSetting wallRange = new NumberSetting(this, "Wall range", 4.0F, 0.0F, 10.0F, 0.1F).setVisible(this::showRange);
    public final MultiModeSetting pause = new MultiModeSetting(
        this,
        "Pause",
        new BooleanSetting("Mining", false),
        new BooleanSetting("Eating", false),
        new BooleanSetting("Inventory", false),
        new BooleanSetting("Blink", false)
    );
    public final ModeSetting render = new ModeSetting(this, "Render", "Shader", "Fill", "Line", "Both", "None").set("Both");
    public final ModeSetting animation = new ModeSetting(this, "Animation", "Fade", "Hover", "Decrease", "Static", "Flash", "Grow", "Fill", "TNT", "Pull")
        .setVisible(this::priv_udg);
    public final BooleanSetting syncColors = new BooleanSetting(this, "Sync colors", false).setVisible(this::priv_udg);
    public final ColorSetting fillColor = new ColorSetting(this, "Fill color", -1).setVisible(() -> this.priv_udg() && !this.syncColors.getValue());
    public final ColorSetting outlineColor = new ColorSetting(this, "Outline color", -1).setVisible(() -> this.priv_udg() && !this.syncColors.getValue());
    public final BooleanSetting useInventory = new BooleanSetting(this, "Use inventory", true).setVisible(() -> !this.switchMode.is("Normal"));
    public final BooleanSetting cancelInScreens = new BooleanSetting(this, "Cancel in screens", false);
    public final BooleanSetting ignoreFriends = new BooleanSetting(this, "Ignore friends", true);
    public final BooleanSetting ignoreSpectators = new BooleanSetting(this, "Ignore spectators", true);
    public final BooleanSetting includeInvisibles = new BooleanSetting(this, "Include invisibles", false);
    public final BooleanSetting ignoreMoving = new BooleanSetting(this, "Ignore moving", false);
    public final BooleanSetting swing = new BooleanSetting(this, "Swing", true);
    private final BlockEffects blockEffects = new BlockEffects();
    private final Map<BlockPos, Integer> map = new ConcurrentHashMap<>();
    private final Map<BlockPos, AuraModule.Data_qu> map2 = new ConcurrentHashMap<>();
    private final Map<BlockPos, AuraModule.Data_ru> map3 = new ConcurrentHashMap<>();
    private volatile boolean flag;
    private AuraModule.Data_or dataOr;
    private int intValue = -1000;

    public final boolean ready() {
        return mc.player != null
            && mc.world != null
            && mc.interactionManager != null
            && mc.player.isAlive()
            && !mc.player.isSpectator()
            && !AutoTotem.get().isSwapping()
            && (!this.cancelInScreens.getValue() && !this.pause.getValue("Inventory") || mc.currentScreen == null)
            && (!this.pause.getValue("Mining") || !mc.interactionManager.isBreakingBlock())
            && (!this.pause.getValue("Eating") || !mc.player.isUsingItem())
            && (!this.pause.getValue("Blink") || !FakeLag.get().isEnabled());
    }

    public final boolean busy() {
        return this.isEnabled() && mc.player != null && this.dataOr != null;
    }

    public final int latency(PlayerEntity var1) {
        ClientPlayNetworkHandler clientplaynetworkhandler = mc.getNetworkHandler();
        PlayerListEntry playerlistentry = clientplaynetworkhandler == null ? null : clientplaynetworkhandler.getPlayerListEntry(var1.getUuid());
        return playerlistentry == null ? 0 : playerlistentry.getLatency();
    }

    private void priv_gdg(int var1, long var2) {
        this.map.values().removeIf(var1xx -> var1xx <= var1);
        this.map3.values().removeIf(var2xx -> var2 - var2xx.timeMs() > 1500L);
        long i = (long)this.latency(mc.player);
        long j = Math.clamp(i + 50L, 50L, 160L);
        long k = Math.clamp(i * 2L + 50L, 120L, 450L);
        Iterator iterator = this.map2.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry)iterator.next();
            BlockPos blockpos = (BlockPos)entry.getKey();
            AuraModule.Data_qu auramodule$data_qu = (AuraModule.Data_qu)entry.getValue();
            long l = auramodule$data_qu.seenSolid() ? k : j;
            if (var2 - auramodule$data_qu.timeMs() > l) {
                iterator.remove();
            } else {
                boolean flagx = mc.world.getBlockState(blockpos).isReplaceable();
                if (!flagx) {
                    if (!auramodule$data_qu.seenSolid()) {
                        entry.setValue(new AuraModule.Data_qu(auramodule$data_qu.timeMs(), true));
                    }
                } else if (auramodule$data_qu.seenSolid()) {
                    iterator.remove();
                    this.map.remove(blockpos);
                }
            }
        }
    }

    public final Comparator<PlayerEntity> byView() {
        Vec3d vec3d = mc.player.getEyePos();
        Vec3d vec3d1 = Vec3d.fromPolar(mc.player.getPitch(), mc.player.getYaw());
        return Comparator.comparingDouble(var2x -> -vec3d1.dotProduct(var2x.getBoundingBox().getCenter().subtract(vec3d).normalize()));
    }

    private void priv_odg(BlockPos var1, BlockState var2) {
        if (var2.isReplaceable()) {
            boolean flag1 = this.map2.remove(var1) != null;
            boolean flagx = this.map.remove(var1) != null;
            if (flag1 || flagx) {
                this.flag = true;
            }
        } else {
            AuraModule.Data_qu auramodule$data_qu = this.map2.get(var1);
            if (auramodule$data_qu != null && !auramodule$data_qu.seenSolid()) {
                this.map2.put(var1.toImmutable(), new AuraModule.Data_qu(auramodule$data_qu.timeMs(), true));
            }
        }
    }

    public abstract boolean usable(ItemStack var1);

    private int priv_bdh() {
        int i = mc.player.getInventory().getSelectedSlot();
        if (this.usable(mc.player.getMainHandStack())) {
            return i;
        } else {
            int j = this.useInventory.getValue() && this.priv_tdh() ? 36 : 9;

            for (int k = 0; k < j; k++) {
                if (this.usable(mc.player.getInventory().getStack(k))) {
                    return k;
                }
            }

            return -1;
        }
    }

    private boolean priv_fdg(BlockPos var1, BlockItem var2) {
        return this.priv_pdg(var1) && mc.world.canPlace(var2.getBlock().getDefaultState(), var1, ShapeContext.absent());
    }

    private BlockHitResult priv_wdg(BlockPos var1, Set<BlockPos> var2, boolean var3) {
        Vec3d vec3d = mc.player.getEyePos();
        double d0 = Math.min((double)this.range.getValue().floatValue(), mc.player.getBlockInteractionRange());
        double d1 = d0 * d0;
        double d2 = Math.min(d0, (double)this.wallRange.getValue().floatValue());
        double d3 = d2 * d2;
        boolean flagx = this.interactMode.is("Vanilla");
        BlockHitResult blockhitresult = null;
        double d4 = Double.POSITIVE_INFINITY;

        for (Direction direction : Direction.values()) {
            BlockPos blockpos = var1.offset(direction.getOpposite());
            boolean flag1 = !mc.world.getBlockState(blockpos).isReplaceable();
            boolean flag2 = !flag1 && var3 && var2.contains(blockpos);
            if (flag1 || flag2) {
                if (flag2) {
                    Vec3d vec3d1 = CrystalUtil.faceCenter(blockpos, direction);
                    double d5 = vec3d.squaredDistanceTo(vec3d1);
                    if (!(d5 > d1) && !(d5 >= d4) && (flagx || priv_ydg(blockpos, direction, vec3d))) {
                        BlockHitResult blockhitresult1 = mc.world
                            .raycast(new RaycastContext(vec3d, vec3d1, ShapeType.OUTLINE, FluidHandling.NONE, mc.player));
                        if (blockhitresult1.getType() == Type.MISS) {
                            blockhitresult = new BlockHitResult(vec3d1, direction, blockpos, false);
                            d4 = d5;
                        }
                    }
                } else {
                    BlockHitResult blockhitresult2 = this.priv_ldg(vec3d, blockpos, direction, d1, d4);
                    if (blockhitresult2 != null) {
                        double d7 = vec3d.squaredDistanceTo(blockhitresult2.getPos());
                        blockhitresult = blockhitresult2;
                        d4 = d7;
                    } else {
                        Vec3d vec3d2 = CrystalUtil.faceCenter(blockpos, direction);
                        double d6 = vec3d.squaredDistanceTo(vec3d2);
                        if (d6 <= d3 && d2 > 0.0 && d6 < d4 && (flagx || priv_ydg(blockpos, direction, vec3d))) {
                            blockhitresult = new BlockHitResult(vec3d2, direction, blockpos, false);
                            d4 = d6;
                        }
                    }
                }
            }
        }

        return blockhitresult == null && this.interactMode.is("Air Place") && vec3d.squaredDistanceTo(var1.toCenterPos()) <= d1
            ? new BlockHitResult(var1.toCenterPos(), Direction.UP, var1, false)
            : blockhitresult;
    }

    private boolean priv_idg() {
        return this.timing.is("Instant");
    }

    private void priv_vdg() {
        this.dataOr = null;
    }

    private boolean priv_udg() {
        return !this.render.is("None");
    }

    public boolean showRange() {
        return true;
    }

    private boolean priv_pdg(BlockPos var1) {
        return mc.world.isInBuildLimit(var1) && mc.world.getWorldBorder().contains(var1) && mc.world.getBlockState(var1).isReplaceable();
    }

    public final boolean hasSupport(BlockPos var1, Set<BlockPos> var2) {
        return this.priv_wdg(var1, var2, this.placeMode.is("Packet")) != null;
    }

    public final boolean hasSupport(BlockPos var1) {
        return this.priv_wdg(var1, Set.of(), this.placeMode.is("Packet")) != null;
    }

    private BlockHitResult priv_ldg(Vec3d var1, BlockPos var2, Direction var3, double var4, double var6) {
        Vec3d vec3d = CrystalUtil.faceCenter(var2, var3);
        double d0 = var1.squaredDistanceTo(vec3d);
        if (d0 <= var4 && d0 < var6) {
            BlockHitResult blockhitresult = priv_mdg(var1, var2, var3, vec3d);
            if (blockhitresult != null) {
                return blockhitresult;
            }
        }

        BlockHitResult blockhitresult2 = null;
        double d1 = Math.min(var6, var4 + 1.0E-6);
        Axis axis = var3.getAxis();

        for (double d2 : DOUBLE_VALUES) {
            for (double d3 : DOUBLE_VALUES) {
                Vec3d vec3d1 = switch (axis) {
                    case X -> new Vec3d(
                    (double)var2.getX() + (var3 == Direction.EAST ? 1.0 : 0.0),
                    (double)var2.getY() + d2,
                    (double)var2.getZ() + d3
                );
                    case Y -> new Vec3d(
                    (double)var2.getX() + d2,
                    (double)var2.getY() + (var3 == Direction.UP ? 1.0 : 0.0),
                    (double)var2.getZ() + d3
                );
                    case Z -> new Vec3d(
                    (double)var2.getX() + d2,
                    (double)var2.getY() + d3,
                    (double)var2.getZ() + (var3 == Direction.SOUTH ? 1.0 : 0.0)
                );
                    default -> throw new MatchException(null, null);
                };
                double d4 = var1.squaredDistanceTo(vec3d1);
                if (!(d4 > var4) && !(d4 >= d1)) {
                    BlockHitResult blockhitresult1 = priv_mdg(var1, var2, var3, vec3d1);
                    if (blockhitresult1 != null) {
                        blockhitresult2 = blockhitresult1;
                        d1 = d4;
                    }
                }
            }
        }

        return blockhitresult2;
    }

    private boolean priv_tdh() {
        return mc.player.currentScreenHandler == mc.player.playerScreenHandler && mc.player.playerScreenHandler.getCursorStack().isEmpty();
    }

    private void priv_jdh(int var1) {
        if (mc.player.getInventory().getSelectedSlot() != var1) {
            mc.player.getInventory().setSelectedSlot(var1);
            mc.interactionManager.syncSelectedSlot();
        }
    }

    private boolean priv_ndg(BlockHitResult var1) {
        return !(this.wallRange.getValue() > 0.0F) && !mc.world.getBlockState(var1.getBlockPos()).isReplaceable()
            ? CrystalUtil.verifySentRotation(var1)
            : CrystalUtil.sentLookHits(var1.getBlockPos());
    }

    private static BlockHitResult priv_mdg(Vec3d var0, BlockPos var1, Direction var2, Vec3d var3) {
        Vec3d vec3d = var3.subtract(Vec3d.of(var2.getVector()).multiply(0.001));
        BlockHitResult blockhitresult = mc.world.raycast(new RaycastContext(var0, vec3d, ShapeType.OUTLINE, FluidHandling.NONE, mc.player));
        return blockhitresult.getType() == Type.BLOCK && blockhitresult.getBlockPos().equals(var1) && blockhitresult.getSide() == var2
            ? blockhitresult
            : null;
    }

    private void priv_cdh(int var1, int var2) {
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, var1, var2, SlotActionType.SWAP, mc.player);
    }

    private static boolean priv_ydg(BlockPos var0, Direction var1, Vec3d var2) {
        Vec3d vec3d = var2.subtract(CrystalUtil.faceCenter(var0, var1));
        return vec3d.dotProduct(Vec3d.of(var1.getVector())) >= 0.0;
    }

    private void priv_bbdg(float var1, float var2) {
        mc.player.networkHandler.sendPacket(new LookAndOnGround(var1, var2, mc.player.isOnGround(), mc.player.horizontalCollision));
    }

    private boolean priv_adh(AuraModule.Inner_re var1, BlockPos var2, BlockHitResult var3, long var4) {
        if (!var1.ensureSlot()) {
            return false;
        } else if (!this.usable(mc.player.getStackInHand(var1.hand))) {
            return false;
        } else {
            var1.ensureLook(var3);
            boolean flagx = !mc.player.isSneaking()
                && !var3.getBlockPos().equals(var2)
                && priv_aadg(mc.world.getBlockState(var3.getBlockPos()).getBlock());
            if (flagx) {
                CrystalUtil.sendSneak(true);
            }

            boolean[] aboolean = new boolean[]{false};

            try {
                CrystalUtil.withPlacer(this, () -> {
                    if (var1.packetMode) {
                        mc.interactionManager.sendSequencedPacket(mc.world, var2xx -> new PlayerInteractBlockC2SPacket(var1.hand, var3, var2xx));
                        aboolean[0] = true;
                    } else {
                        aboolean[0] = mc.interactionManager.interactBlock(mc.player, var1.hand, var3).isAccepted();
                    }
                });
            } finally {
                if (flagx) {
                    CrystalUtil.sendSneak(false);
                }
            }

            BlockPos blockpos = var2.toImmutable();
            if (!aboolean[0]) {
                this.map.put(blockpos, mc.player.age + 1);
                return false;
            } else {
                boolean flag1 = !var1.packetMode && !mc.world.getBlockState(blockpos).isReplaceable();
                this.map2.put(blockpos, new AuraModule.Data_qu(var4, flag1));
                this.map.remove(blockpos);
                this.intValue = mc.player.age;
                if (this.swing.getValue()) {
                    mc.player.swingHand(var1.hand);
                }

                if (this.priv_udg()) {
                    this.blockEffects.add(blockpos);
                }

                return true;
            }
        }
    }

    private static boolean priv_aadg(Block var0) {
        return var0 instanceof BlockWithEntity
            || var0 == Blocks.CRAFTING_TABLE
            || var0 instanceof DoorBlock
            || var0 instanceof TrapdoorBlock
            || var0 instanceof FenceGateBlock
            || var0 instanceof LeverBlock
            || var0 instanceof ButtonBlock
            || var0 instanceof NoteBlock
            || var0 instanceof AnvilBlock;
    }

    public final void resetPlacement() {
        this.priv_vdg();
        this.map.clear();
        this.map2.clear();
        this.map3.clear();
        this.flag = false;
        this.blockEffects.clear();
        this.intValue = -1000;
    }

    public final int miningProgressByOther(BlockPos var1) {
        if (mc.player == null) {
            return -1;
        } else {
            AuraModule.Data_ru auramodule$data_ru = this.map3.get(var1);
            if (auramodule$data_ru == null) {
                return -1;
            } else if (System.currentTimeMillis() - auramodule$data_ru.timeMs() > 1500L) {
                this.map3.remove(var1);
                return -1;
            } else {
                return auramodule$data_ru.entityId() == mc.player.getId() ? -1 : auramodule$data_ru.progress();
            }
        }
    }

    public final boolean isBeingMinedByOther(BlockPos var1) {
        return this.miningProgressByOther(var1) >= 0;
    }

    public final Set<BlockPos> recentPlacedPositions() {
        return (Set<BlockPos>)(this.map2.isEmpty() ? Set.of() : new LinkedHashSet<>(this.map2.keySet()));
    }

    public final boolean consumeUrgentChange() {
        if (!this.flag) {
            return false;
        } else {
            this.flag = false;
            return true;
        }
    }

    public final void trackPacket(PacketEvent var1) {
        if (!var1.isSend()) {
            if (var1.getPacket() instanceof BlockBreakingProgressS2CPacket blockbreakingprogresss2cpacket) {
                BlockPos blockpos = blockbreakingprogresss2cpacket.getPos().toImmutable();
                int i = blockbreakingprogresss2cpacket.getProgress();
                if (i >= 0 && i <= 9) {
                    this.map3.put(blockpos, new AuraModule.Data_ru(blockbreakingprogresss2cpacket.getEntityId(), i, System.currentTimeMillis()));
                } else {
                    this.map3.remove(blockpos);
                }
            } else if (var1.getPacket() instanceof BlockUpdateS2CPacket blockupdates2cpacket) {
                this.priv_odg(blockupdates2cpacket.getPos(), blockupdates2cpacket.getState());
            } else if (var1.getPacket() instanceof ChunkDeltaUpdateS2CPacket chunkdeltaupdates2cpacket) {
                chunkdeltaupdates2cpacket.visitUpdates(this::priv_odg);
            }
        }
    }

    public abstract List<BlockPos> plannedCells();

    public final boolean validTarget(PlayerEntity var1) {
        double d0 = (double)this.range.getValue().floatValue();
        return var1 != mc.player
            && var1.isAlive()
            && mc.player.squaredDistanceTo(var1) <= d0 * d0
            && (!this.ignoreSpectators.getValue() || !var1.isSpectator())
            && (this.includeInvisibles.getValue() || !var1.isInvisible())
            && (!this.ignoreMoving.getValue() || var1.getEntityPos().squaredDistanceTo(var1.lastX, var1.lastY, var1.lastZ) < 0.0025)
            && (!this.ignoreFriends.getValue() || !Client.get().friendManager().isFriend(var1.getName().getString()));
    }

    public Hand placementHand() {
        return Hand.MAIN_HAND;
    }

    public final void updatePlacement(boolean var1) {
        if (nativeModuleGate) {
            if (!var1 && this.ready()) {
                Hand hand = this.placementHand();
                int i = hand == Hand.MAIN_HAND ? this.priv_bdh() : -1;
                ItemStack itemstack = hand == Hand.OFF_HAND
                    ? mc.player.getOffHandStack()
                    : (i >= 0 ? mc.player.getInventory().getStack(i) : ItemStack.EMPTY);
                if (this.usable(itemstack) && itemstack.getItem() instanceof BlockItem blockitem) {
                    int i1 = mc.player.age;
                    long j = System.currentTimeMillis();
                    this.priv_gdg(i1, j);
                    int k = this.priv_idg() ? this.delayPerAction.getValue().intValue() : 0;
                    if (k <= 0 || i1 - this.intValue > k) {
                        List list = this.plannedCells();
                        if (list.isEmpty()) {
                            this.priv_vdg();
                        } else {
                            int l = this.priv_idg() ? Math.clamp((long)this.blocksPerAction.getValue().intValue(), 1, 20) : 1;
                            if (!mc.player.getAbilities().creativeMode) {
                                l = Math.min(l, itemstack.getCount());
                            }

                            boolean flagx = this.placeMode.is("Packet");
                            boolean flag1 = this.rotate.getValue() && this.priv_idg();
                            boolean flag2 = this.rotate.getValue() && !this.priv_idg();
                            LinkedHashSet linkedhashset = new LinkedHashSet<>(this.map2.keySet());
                            if (this.dataOr != null) {
                                AuraModule.Data_or auramodule$data_or = this.dataOr;
                                this.priv_vdg();
                                BlockHitResult blockhitresult = list.contains(auramodule$data_or.cell()) && this.priv_fdg(auramodule$data_or.cell(), blockitem)
                                    ? this.priv_wdg(auramodule$data_or.cell(), linkedhashset, flagx)
                                    : null;
                                if (blockhitresult != null && flag2) {
                                    if (this.priv_ndg(blockhitresult)) {
                                        AuraModule.Inner_re auramodule$inner_re = new AuraModule.Inner_re(hand, i, flag1, flagx);

                                        try {
                                            if (this.priv_adh(auramodule$inner_re, auramodule$data_or.cell(), blockhitresult, j)) {
                                                linkedhashset.add(auramodule$data_or.cell().toImmutable());
                                                l--;
                                            }
                                        } finally {
                                            auramodule$inner_re.close();
                                        }
                                    } else {
                                        if (i1 - auramodule$data_or.age() < 3) {
                                            this.dataOr = auramodule$data_or;
                                            CrystalUtil.aimAt(blockhitresult.getPos());
                                            return;
                                        }

                                        this.map.put(auramodule$data_or.cell(), i1 + 1);
                                    }
                                }
                            }

                            int j1 = this.priv_idg() ? 6 : 1;
                            AuraModule.Inner_re auramodule$inner_re1 = new AuraModule.Inner_re(hand, i, flag1, flagx);

                            try {
                                for (int k1 = 0; k1 < j1 && l > 0; k1++) {
                                    boolean flag3 = false;
                                    Iterator iterator = list.iterator();

                                    while (true) {
                                        if (iterator.hasNext()) {
                                            BlockPos blockpos = (BlockPos)iterator.next();
                                            if (l > 0) {
                                                if (this.map.containsKey(blockpos) || !this.priv_pdg(blockpos)) {
                                                    continue;
                                                }

                                                AuraModule.Data_qu auramodule$data_qu = this.map2.get(blockpos);
                                                if (auramodule$data_qu != null && !auramodule$data_qu.seenSolid()) {
                                                    continue;
                                                }

                                                BlockHitResult blockhitresult1 = this.priv_wdg(blockpos, linkedhashset, flagx);
                                                if (blockhitresult1 == null) {
                                                    continue;
                                                }

                                                List list1 = mc.world.getEntitiesByClass(EndCrystalEntity.class, new Box(blockpos), Entity::isAlive);
                                                if (!list1.isEmpty()) {
                                                    EndCrystalEntity endcrystalentity = (EndCrystalEntity)list1.getFirst();
                                                    if (!(mc.player.squaredDistanceTo(endcrystalentity) <= 9.0) || !this.canBreakCrystal(endcrystalentity)) {
                                                        continue;
                                                    }

                                                    mc.interactionManager.attackEntity(mc.player, endcrystalentity);
                                                    if (this.swing.getValue()) {
                                                        mc.player.swingHand(Hand.MAIN_HAND);
                                                    }

                                                    this.intValue = i1;
                                                }

                                                if (!this.priv_fdg(blockpos, blockitem)) {
                                                    continue;
                                                }

                                                if (this.rotate.getValue()) {
                                                    if (flag2 && !this.priv_ndg(blockhitresult1)) {
                                                        if (this.intValue != i1) {
                                                            this.dataOr = new AuraModule.Data_or(blockpos, i1);
                                                            CrystalUtil.aimAt(blockhitresult1.getPos());
                                                            return;
                                                        }
                                                        continue;
                                                    }

                                                    if (!flag1) {
                                                        CrystalUtil.aimAt(blockhitresult1.getPos());
                                                    }
                                                }

                                                if (this.priv_adh(auramodule$inner_re1, blockpos, blockhitresult1, j)) {
                                                    linkedhashset.add(blockpos.toImmutable());
                                                    l--;
                                                    flag3 = true;
                                                    continue;
                                                }

                                                if (this.priv_idg()) {
                                                    continue;
                                                }
                                            }
                                        }

                                        if (!flag3) {
                                            return;
                                        }
                                        break;
                                    }
                                }

                                return;
                            } finally {
                                auramodule$inner_re1.close();
                            }
                        }
                    }
                } else {
                    this.priv_vdg();
                }
            } else {
                this.priv_vdg();
            }
        }
    }

    public boolean canBreakCrystal(EndCrystalEntity var1) {
        return true;
    }

    public final void tryPrePlaceFloor(List<BlockPos> var1) {
        if (!var1.isEmpty() && this.ready()) {
            Hand hand = this.placementHand();
            int i = hand == Hand.MAIN_HAND ? this.priv_bdh() : -1;
            ItemStack itemstack = hand == Hand.OFF_HAND
                ? mc.player.getOffHandStack()
                : (i >= 0 ? mc.player.getInventory().getStack(i) : ItemStack.EMPTY);
            if (this.usable(itemstack) && itemstack.getItem() instanceof BlockItem) {
                boolean flagx = this.rotate.getValue();
                AuraModule.Inner_re auramodule$inner_re = new AuraModule.Inner_re(hand, i, flagx, true);

                try {
                    for (BlockPos blockpos : var1) {
                        if (!mc.world.getBlockState(blockpos).isReplaceable()
                            && mc.world.getEntitiesByClass(PlayerEntity.class, new Box(blockpos), LivingEntity::isAlive).isEmpty()) {
                            BlockHitResult blockhitresult = this.priv_wdg(blockpos, Set.of(), false);
                            if (blockhitresult != null && !blockhitresult.getBlockPos().equals(blockpos)) {
                                if (!auramodule$inner_re.ensureSlot()) {
                                    return;
                                }

                                if (!this.usable(mc.player.getStackInHand(auramodule$inner_re.hand))) {
                                    return;
                                }

                                auramodule$inner_re.ensureLook(blockhitresult);
                                boolean flag1 = !mc.player.isSneaking()
                                    && priv_aadg(mc.world.getBlockState(blockhitresult.getBlockPos()).getBlock());
                                if (flag1) {
                                    CrystalUtil.sendSneak(true);
                                }

                                try {
                                    CrystalUtil.withPlacer(
                                        this,
                                        () -> mc.interactionManager
                                                .sendSequencedPacket(mc.world, var2x -> new PlayerInteractBlockC2SPacket(auramodule$inner_re.hand, blockhitresult, var2x))
                                    );
                                } finally {
                                    if (flag1) {
                                        CrystalUtil.sendSneak(false);
                                    }
                                }
                            }
                        }
                    }

                    return;
                } finally {
                    auramodule$inner_re.close();
                }
            }
        }
    }

    public final void renderPlacement(RenderEvent var1) {
        if (!this.priv_udg()) {
            this.blockEffects.clear();
        } else {
            int i = this.syncColors.getValue() ? ThemeColors.getColor1() : this.fillColor.getValue();
            int j = this.syncColors.getValue() ? ThemeColors.getColor1() : this.outlineColor.getValue();
            this.blockEffects.render(var1, this.render.getValue(), this.animation.getValue(), i, j);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.resetPlacement();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.resetPlacement();
    }

    static {
        PreLaunch.confirmNativeTrust(AuraModule.class);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_or(BlockPos cell, int age) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_qu(long timeMs, boolean seenSolid) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ru(int entityId, int progress, long timeMs) {
    }

    @Environment(EnvType.CLIENT)
    private final class Inner_re {
        public final Hand hand;
        public final int slot;
        public final boolean useTempLook;
        public final boolean packetMode;
        public final int originalSelected;
        public final float originalYaw;
        public final float originalPitch;
        public boolean slotAcquired;
        public boolean inventorySwap;
        public int screenSlot;
        public boolean tempLookActive;
        public float lastTempYaw;
        public float lastTempPitch;

        public Inner_re(Hand var2, int var3, boolean var4, boolean var5) {
            this.hand = var2;
            this.slot = var3;
            this.useTempLook = var4;
            this.packetMode = var5;
            this.originalSelected = IMinecraft.mc.player.getInventory().getSelectedSlot();
            this.originalYaw = IMinecraft.mc.player.lastYawClient;
            this.originalPitch = IMinecraft.mc.player.lastPitchClient;
        }

        public void close() {
            if (this.tempLookActive) {
                AuraModule.this.priv_bbdg(this.originalYaw, this.originalPitch);
                this.tempLookActive = false;
            }

            if (this.slotAcquired) {
                if (this.inventorySwap) {
                    AuraModule.this.priv_cdh(this.screenSlot, this.originalSelected);
                } else if (this.hand == Hand.MAIN_HAND && !AuraModule.this.switchMode.is("Normal")) {
                    AuraModule.this.priv_jdh(this.originalSelected);
                }

                this.slotAcquired = false;
            }
        }

        public void ensureLook(BlockHitResult var1) {
            if (this.useTempLook && (!this.tempLookActive || !CrystalUtil.rayHitsBlock(var1.getBlockPos(), this.lastTempYaw, this.lastTempPitch))) {
                float[] afloat = CrystalUtil.snappedAnglesTo(var1.getPos());
                AuraModule.this.priv_bbdg(afloat[0], afloat[1]);
                this.lastTempYaw = afloat[0];
                this.lastTempPitch = afloat[1];
                this.tempLookActive = true;
            }
        }

        public boolean ensureSlot() {
            if (this.slotAcquired) {
                return true;
            } else {
                if (this.hand == Hand.MAIN_HAND && this.slot != this.originalSelected) {
                    this.inventorySwap = this.slot >= 9 || AuraModule.this.switchMode.is("Alternative");
                    this.screenSlot = this.slot < 9 ? this.slot + 36 : this.slot;
                    if (this.inventorySwap) {
                        if (!AuraModule.this.priv_tdh()) {
                            return false;
                        }

                        AuraModule.this.priv_cdh(this.screenSlot, this.originalSelected);
                    } else {
                        AuraModule.this.priv_jdh(this.slot);
                    }
                }

                this.slotAcquired = true;
                return true;
            }
        }
    }
}
