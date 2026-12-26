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
    private static final int INT_VALUE_13 = 3;
    private static final int INT_VALUE_14 = 1;
    private static final long LONG_VALUE_2 = 1500L;
    private static final double[] DOUBLE_VALUES = new double[]{0.2, 0.8};
    public final ModeSetting timing = new ModeSetting(this, "Timing", "Vanilla", "Instant").onAction(this::clearPreview);
    public final NumberSetting blocksPerAction = new NumberSetting(this, "Blocks per action", 6.0F, 2.0F, 20.0F, 1.0F).setVisible(this::isInstant);
    public final NumberSetting delayPerAction = new NumberSetting(this, "Delay per action", 0.0F, 0.0F, 10.0F, 1.0F).setVisible(this::isInstant);
    public final BooleanSetting rotate = new BooleanSetting(this, "Rotate", true).onAction(this::clearPreview);
    public final ModeSetting placeMode = new ModeSetting(this, "Place mode", "Packet", "Normal").set("Normal");
    public final ModeSetting interactMode = new ModeSetting(this, "Interact", "Vanilla", "Strict", "Air Place", "Grim").set("Strict").onAction(this::clearPreview);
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
        .setVisible(this::isRenderEnabled);
    public final BooleanSetting syncColors = new BooleanSetting(this, "Sync colors", false).setVisible(this::isRenderEnabled);
    public final ColorSetting fillColor = new ColorSetting(this, "Fill color", -1).setVisible(() -> this.isRenderEnabled() && !this.syncColors.getValue());
    public final ColorSetting outlineColor = new ColorSetting(this, "Outline color", -1).setVisible(() -> this.isRenderEnabled() && !this.syncColors.getValue());
    public final BooleanSetting useInventory = new BooleanSetting(this, "Use inventory", true).setVisible(() -> !this.switchMode.is("Normal"));
    public final BooleanSetting cancelInScreens = new BooleanSetting(this, "Cancel in screens", false);
    public final BooleanSetting ignoreFriends = new BooleanSetting(this, "Ignore friends", true);
    public final BooleanSetting ignoreSpectators = new BooleanSetting(this, "Ignore spectators", true);
    public final BooleanSetting includeInvisibles = new BooleanSetting(this, "Include invisibles", false);
    public final BooleanSetting ignoreMoving = new BooleanSetting(this, "Ignore moving", false);
    public final BooleanSetting swing = new BooleanSetting(this, "Swing", true);
    private final BlockEffects blockEffects = new BlockEffects();
    private final Map<BlockPos, Integer> map4 = new ConcurrentHashMap<>();
    private final Map<BlockPos, AuraModule.Data_qu> map5 = new ConcurrentHashMap<>();
    private final Map<BlockPos, AuraModule.Data_ru> map6 = new ConcurrentHashMap<>();
    private volatile boolean flag7;
    private AuraModule.Data_or dataOr;
    private int age2 = -1000;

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

    public final int latency(PlayerEntity player) {
        ClientPlayNetworkHandler networkHandler = mc.getNetworkHandler();
        PlayerListEntry playerListEntry = networkHandler == null ? null : networkHandler.getPlayerListEntry(player.getUuid());
        return playerListEntry == null ? 0 : playerListEntry.getLatency();
    }

    private void expirePlacements(int age, long now) {
        this.map4.values().removeIf(var1xx -> var1xx <= age);
        this.map6.values().removeIf(data -> now - data.timeMs() > 1500L);
        long i = (long)this.latency(mc.player);
        long clamped = Math.clamp(i + 50L, 50L, 160L);
        long clamped2 = Math.clamp(i * 2L + 50L, 120L, 450L);
        Iterator iterator = this.map5.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry)iterator.next();
            BlockPos pos = (BlockPos)entry.getKey();
            AuraModule.Data_qu data = (AuraModule.Data_qu)entry.getValue();
            long clamped3 = data.seenSolid() ? clamped2 : clamped;
            if (now - data.timeMs() > clamped3) {
                iterator.remove();
            } else {
                boolean isReplaceable = mc.world.getBlockState(pos).isReplaceable();
                if (!isReplaceable) {
                    if (!data.seenSolid()) {
                        entry.setValue(new AuraModule.Data_qu(data.timeMs(), true));
                    }
                } else if (data.seenSolid()) {
                    iterator.remove();
                    this.map4.remove(pos);
                }
            }
        }
    }

    public final Comparator<PlayerEntity> byView() {
        Vec3d eyePos = mc.player.getEyePos();
        Vec3d vec = Vec3d.fromPolar(mc.player.getPitch(), mc.player.getYaw());
        return Comparator.comparingDouble(player -> -vec.dotProduct(player.getBoundingBox().getCenter().subtract(eyePos).normalize()));
    }

    private void onBlockUpdate(BlockPos pos, BlockState state) {
        if (state.isReplaceable()) {
            boolean flag1 = this.map5.remove(pos) != null;
            boolean flagx = this.map4.remove(pos) != null;
            if (flag1 || flagx) {
                this.flag7 = true;
            }
        } else {
            AuraModule.Data_qu data = this.map5.get(pos);
            if (data != null && !data.seenSolid()) {
                this.map5.put(pos.toImmutable(), new AuraModule.Data_qu(data.timeMs(), true));
            }
        }
    }

    public abstract boolean usable(ItemStack stackInHand);

    private int findBlockSlot() {
        int selectedSlot = mc.player.getInventory().getSelectedSlot();
        if (this.usable(mc.player.getMainHandStack())) {
            return selectedSlot;
        } else {
            int j = this.useInventory.getValue() && this.canUseInventory() ? 36 : 9;

            for (int k = 0; k < j; k++) {
                if (this.usable(mc.player.getInventory().getStack(k))) {
                    return k;
                }
            }

            return -1;
        }
    }

    private boolean canPlaceBlock(BlockPos cell, BlockItem blockItem) {
        return this.isReplaceable(cell) && mc.world.canPlace(blockItem.getBlock().getDefaultState(), cell, ShapeContext.absent());
    }

    private BlockHitResult findPlacementHit(BlockPos trapPosition, Set<BlockPos> set, boolean packetMode) {
        Vec3d eyePos = mc.player.getEyePos();
        double d0 = Math.min((double)this.range.getValue().floatValue(), mc.player.getBlockInteractionRange());
        double d1 = d0 * d0;
        double d2 = Math.min(d0, (double)this.wallRange.getValue().floatValue());
        double d3 = d2 * d2;
        boolean flagx = this.interactMode.is("Vanilla");
        BlockHitResult hit = null;
        double positiveInfinity = Double.POSITIVE_INFINITY;

        for (Direction direction : Direction.values()) {
            BlockPos enemyAnchor = trapPosition.offset(direction.getOpposite());
            boolean flag1 = !mc.world.getBlockState(enemyAnchor).isReplaceable();
            boolean flag2 = !flag1 && packetMode && set.contains(enemyAnchor);
            if (flag1 || flag2) {
                if (flag2) {
                    Vec3d vec = CrystalUtil.faceCenter(enemyAnchor, direction);
                    double squaredDistance = eyePos.squaredDistanceTo(vec);
                    if (!(squaredDistance > d1) && !(squaredDistance >= positiveInfinity) && (flagx || isFaceVisible(enemyAnchor, direction, eyePos))) {
                        BlockHitResult hit2 = mc.world
                            .raycast(new RaycastContext(eyePos, vec, ShapeType.OUTLINE, FluidHandling.NONE, mc.player));
                        if (hit2.getType() == Type.MISS) {
                            hit = new BlockHitResult(vec, direction, enemyAnchor, false);
                            positiveInfinity = squaredDistance;
                        }
                    }
                } else {
                    BlockHitResult hit2 = this.closestVisibleHit(eyePos, enemyAnchor, direction, d1, positiveInfinity);
                    if (hit2 != null) {
                        double squaredDistance = eyePos.squaredDistanceTo(hit2.getPos());
                        hit = hit2;
                        positiveInfinity = squaredDistance;
                    } else {
                        Vec3d vec = CrystalUtil.faceCenter(enemyAnchor, direction);
                        double squaredDistance = eyePos.squaredDistanceTo(vec);
                        if (squaredDistance <= d3 && d2 > 0.0 && squaredDistance < positiveInfinity && (flagx || isFaceVisible(enemyAnchor, direction, eyePos))) {
                            hit = new BlockHitResult(vec, direction, enemyAnchor, false);
                            positiveInfinity = squaredDistance;
                        }
                    }
                }
            }
        }

        return hit == null && this.interactMode.is("Air Place") && eyePos.squaredDistanceTo(trapPosition.toCenterPos()) <= d1
            ? new BlockHitResult(trapPosition.toCenterPos(), Direction.UP, trapPosition, false)
            : hit;
    }

    private boolean isInstant() {
        return this.timing.is("Instant");
    }

    private void clearPreview() {
        this.dataOr = null;
    }

    private boolean isRenderEnabled() {
        return !this.render.is("None");
    }

    public boolean showRange() {
        return true;
    }

    private boolean isReplaceable(BlockPos cell) {
        return mc.world.isInBuildLimit(cell) && mc.world.getWorldBorder().contains(cell) && mc.world.getBlockState(cell).isReplaceable();
    }

    public final boolean hasSupport(BlockPos cell, Set<BlockPos> set) {
        return this.findPlacementHit(cell, set, this.placeMode.is("Packet")) != null;
    }

    public final boolean hasSupport(BlockPos cell) {
        return this.findPlacementHit(cell, Set.of(), this.placeMode.is("Packet")) != null;
    }

    private BlockHitResult closestVisibleHit(Vec3d eyePos, BlockPos enemyAnchor, Direction direction, double var4, double squaredDistance) {
        Vec3d vec = CrystalUtil.faceCenter(enemyAnchor, direction);
        double squaredDistance2 = eyePos.squaredDistanceTo(vec);
        if (squaredDistance2 <= var4 && squaredDistance2 < squaredDistance) {
            BlockHitResult hit = visibleHitAt(eyePos, enemyAnchor, direction, vec);
            if (hit != null) {
                return hit;
            }
        }

        BlockHitResult hit = null;
        double squaredDistance3 = Math.min(squaredDistance, var4 + 1.0E-6);
        Axis axis = direction.getAxis();

        for (double d2 : DOUBLE_VALUES) {
            for (double d3 : DOUBLE_VALUES) {
                Vec3d vec2 = switch (axis) {
                    case X -> new Vec3d(
                    (double)enemyAnchor.getX() + (direction == Direction.EAST ? 1.0 : 0.0),
                    (double)enemyAnchor.getY() + d2,
                    (double)enemyAnchor.getZ() + d3
                );
                    case Y -> new Vec3d(
                    (double)enemyAnchor.getX() + d2,
                    (double)enemyAnchor.getY() + (direction == Direction.UP ? 1.0 : 0.0),
                    (double)enemyAnchor.getZ() + d3
                );
                    case Z -> new Vec3d(
                    (double)enemyAnchor.getX() + d2,
                    (double)enemyAnchor.getY() + d3,
                    (double)enemyAnchor.getZ() + (direction == Direction.SOUTH ? 1.0 : 0.0)
                );
                    default -> throw new MatchException(null, null);
                };
                double squaredDistance4 = eyePos.squaredDistanceTo(vec2);
                if (!(squaredDistance4 > var4) && !(squaredDistance4 >= squaredDistance3)) {
                    BlockHitResult hit2 = visibleHitAt(eyePos, enemyAnchor, direction, vec2);
                    if (hit2 != null) {
                        hit = hit2;
                        squaredDistance3 = squaredDistance4;
                    }
                }
            }
        }

        return hit;
    }

    private boolean canUseInventory() {
        return mc.player.currentScreenHandler == mc.player.playerScreenHandler && mc.player.playerScreenHandler.getCursorStack().isEmpty();
    }

    private void selectSlot(int slot) {
        if (mc.player.getInventory().getSelectedSlot() != slot) {
            mc.player.getInventory().setSelectedSlot(slot);
            mc.interactionManager.syncSelectedSlot();
        }
    }

    private boolean isRotationVerified(BlockHitResult placementHit) {
        return !(this.wallRange.getValue() > 0.0F) && !mc.world.getBlockState(placementHit.getBlockPos()).isReplaceable()
            ? CrystalUtil.verifySentRotation(placementHit)
            : CrystalUtil.sentLookHits(placementHit.getBlockPos());
    }

    private static BlockHitResult visibleHitAt(Vec3d eyePos, BlockPos enemyAnchor, Direction direction, Vec3d vec) {
        Vec3d vec2 = vec.subtract(Vec3d.of(direction.getVector()).multiply(0.001));
        BlockHitResult hit = mc.world.raycast(new RaycastContext(eyePos, vec2, ShapeType.OUTLINE, FluidHandling.NONE, mc.player));
        return hit.getType() == Type.BLOCK && hit.getBlockPos().equals(enemyAnchor) && hit.getSide() == direction
            ? hit
            : null;
    }

    private void swapSlots(int screenSlot, int originalSelected) {
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, screenSlot, originalSelected, SlotActionType.SWAP, mc.player);
    }

    private static boolean isFaceVisible(BlockPos enemyAnchor, Direction direction, Vec3d eyePos) {
        Vec3d vec = eyePos.subtract(CrystalUtil.faceCenter(enemyAnchor, direction));
        return vec.dotProduct(Vec3d.of(direction.getVector())) >= 0.0;
    }

    private void sendRotation(float originalYaw, float originalPitch) {
        mc.player.networkHandler.sendPacket(new LookAndOnGround(originalYaw, originalPitch, mc.player.isOnGround(), mc.player.horizontalCollision));
    }

    private boolean tryPlace(AuraModule.Inner_re inner, BlockPos cell, BlockHitResult placementHit, long now) {
        if (!inner.ensureSlot()) {
            return false;
        } else if (!this.usable(mc.player.getStackInHand(inner.placementHand))) {
            return false;
        } else {
            inner.ensureLook(placementHit);
            boolean flagx = !mc.player.isSneaking()
                && !placementHit.getBlockPos().equals(cell)
                && isInteractive(mc.world.getBlockState(placementHit.getBlockPos()).getBlock());
            if (flagx) {
                CrystalUtil.sendSneak(true);
            }

            boolean[] aboolean = new boolean[]{false};

            try {
                CrystalUtil.withPlacer(this, () -> {
                    if (inner.packetMode) {
                        mc.interactionManager.sendSequencedPacket(mc.world, var2xx -> new PlayerInteractBlockC2SPacket(inner.placementHand, placementHit, var2xx));
                        aboolean[0] = true;
                    } else {
                        aboolean[0] = mc.interactionManager.interactBlock(mc.player, inner.placementHand, placementHit).isAccepted();
                    }
                });
            } finally {
                if (flagx) {
                    CrystalUtil.sendSneak(false);
                }
            }

            BlockPos cell2 = cell.toImmutable();
            if (!aboolean[0]) {
                this.map4.put(cell2, mc.player.age + 1);
                return false;
            } else {
                boolean seenSolid = !inner.packetMode && !mc.world.getBlockState(cell2).isReplaceable();
                this.map5.put(cell2, new AuraModule.Data_qu(now, seenSolid));
                this.map4.remove(cell2);
                this.age2 = mc.player.age;
                if (this.swing.getValue()) {
                    mc.player.swingHand(inner.placementHand);
                }

                if (this.isRenderEnabled()) {
                    this.blockEffects.add(cell2);
                }

                return true;
            }
        }
    }

    private static boolean isInteractive(Block block) {
        return block instanceof BlockWithEntity
            || block == Blocks.CRAFTING_TABLE
            || block instanceof DoorBlock
            || block instanceof TrapdoorBlock
            || block instanceof FenceGateBlock
            || block instanceof LeverBlock
            || block instanceof ButtonBlock
            || block instanceof NoteBlock
            || block instanceof AnvilBlock;
    }

    public final void resetPlacement() {
        this.clearPreview();
        this.map4.clear();
        this.map5.clear();
        this.map6.clear();
        this.flag7 = false;
        this.blockEffects.clear();
        this.age2 = -1000;
    }

    public final int miningProgressByOther(BlockPos pos) {
        if (mc.player == null) {
            return -1;
        } else {
            AuraModule.Data_ru data = this.map6.get(pos);
            if (data == null) {
                return -1;
            } else if (System.currentTimeMillis() - data.timeMs() > 1500L) {
                this.map6.remove(pos);
                return -1;
            } else {
                return data.entityId() == mc.player.getId() ? -1 : data.progress();
            }
        }
    }

    public final boolean isBeingMinedByOther(BlockPos pos) {
        return this.miningProgressByOther(pos) >= 0;
    }

    public final Set<BlockPos> recentPlacedPositions() {
        return (Set<BlockPos>)(this.map5.isEmpty() ? Set.of() : new LinkedHashSet<>(this.map5.keySet()));
    }

    public final boolean consumeUrgentChange() {
        if (!this.flag7) {
            return false;
        } else {
            this.flag7 = false;
            return true;
        }
    }

    public final void trackPacket(PacketEvent packetEvent) {
        if (!packetEvent.isSend()) {
            if (packetEvent.getPacket() instanceof BlockBreakingProgressS2CPacket blockBreakingProgressS2CPacket) {
                BlockPos pos = blockBreakingProgressS2CPacket.getPos().toImmutable();
                int progress = blockBreakingProgressS2CPacket.getProgress();
                if (progress >= 0 && progress <= 9) {
                    this.map6.put(pos, new AuraModule.Data_ru(blockBreakingProgressS2CPacket.getEntityId(), progress, System.currentTimeMillis()));
                } else {
                    this.map6.remove(pos);
                }
            } else if (packetEvent.getPacket() instanceof BlockUpdateS2CPacket blockUpdateS2CPacket) {
                this.onBlockUpdate(blockUpdateS2CPacket.getPos(), blockUpdateS2CPacket.getState());
            } else if (packetEvent.getPacket() instanceof ChunkDeltaUpdateS2CPacket chunkDeltaUpdateS2CPacket) {
                chunkDeltaUpdateS2CPacket.visitUpdates(this::onBlockUpdate);
            }
        }
    }

    public abstract List<BlockPos> plannedCells();

    public final boolean validTarget(PlayerEntity player) {
        double range = (double)this.range.getValue().floatValue();
        return player != mc.player
            && player.isAlive()
            && mc.player.squaredDistanceTo(player) <= range * range
            && (!this.ignoreSpectators.getValue() || !player.isSpectator())
            && (this.includeInvisibles.getValue() || !player.isInvisible())
            && (!this.ignoreMoving.getValue() || player.getEntityPos().squaredDistanceTo(player.lastX, player.lastY, player.lastZ) < 0.0025)
            && (!this.ignoreFriends.getValue() || !Client.get().friendManager().isFriend(player.getName().getString()));
    }

    public Hand placementHand() {
        return Hand.MAIN_HAND;
    }

    public final void updatePlacement(boolean busy) {
        if (nativeModuleGate) {
            if (!busy && this.ready()) {
                Hand placementHand = this.placementHand();
                int blockSlot = placementHand == Hand.MAIN_HAND ? this.findBlockSlot() : -1;
                ItemStack stackInHand = placementHand == Hand.OFF_HAND
                    ? mc.player.getOffHandStack()
                    : (blockSlot >= 0 ? mc.player.getInventory().getStack(blockSlot) : ItemStack.EMPTY);
                if (this.usable(stackInHand) && stackInHand.getItem() instanceof BlockItem blockItem) {
                    int age = mc.player.age;
                    long now = System.currentTimeMillis();
                    this.expirePlacements(age, now);
                    int delayPerAction = this.isInstant() ? this.delayPerAction.getValue().intValue() : 0;
                    if (delayPerAction <= 0 || age - this.age2 > delayPerAction) {
                        List plannedCells = this.plannedCells();
                        if (plannedCells.isEmpty()) {
                            this.clearPreview();
                        } else {
                            int blocksPerAction = this.isInstant() ? Math.clamp((long)this.blocksPerAction.getValue().intValue(), 1, 20) : 1;
                            if (!mc.player.getAbilities().creativeMode) {
                                blocksPerAction = Math.min(blocksPerAction, stackInHand.getCount());
                            }

                            boolean packetMode = this.placeMode.is("Packet");
                            boolean useTempLook = this.rotate.getValue() && this.isInstant();
                            boolean flag2 = this.rotate.getValue() && !this.isInstant();
                            LinkedHashSet linkedHashSet = new LinkedHashSet<>(this.map5.keySet());
                            if (this.dataOr != null) {
                                AuraModule.Data_or data = this.dataOr;
                                this.clearPreview();
                                BlockHitResult placementHit = plannedCells.contains(data.cell()) && this.canPlaceBlock(data.cell(), blockItem)
                                    ? this.findPlacementHit(data.cell(), linkedHashSet, packetMode)
                                    : null;
                                if (placementHit != null && flag2) {
                                    if (this.isRotationVerified(placementHit)) {
                                        AuraModule.Inner_re inner = new AuraModule.Inner_re(placementHand, blockSlot, useTempLook, packetMode);

                                        try {
                                            if (this.tryPlace(inner, data.cell(), placementHit, now)) {
                                                linkedHashSet.add(data.cell().toImmutable());
                                                blocksPerAction--;
                                            }
                                        } finally {
                                            inner.close();
                                        }
                                    } else {
                                        if (age - data.age() < 3) {
                                            this.dataOr = data;
                                            CrystalUtil.aimAt(placementHit.getPos());
                                            return;
                                        }

                                        this.map4.put(data.cell(), age + 1);
                                    }
                                }
                            }

                            int j1 = this.isInstant() ? 6 : 1;
                            AuraModule.Inner_re inner = new AuraModule.Inner_re(placementHand, blockSlot, useTempLook, packetMode);

                            try {
                                for (int k1 = 0; k1 < j1 && blocksPerAction > 0; k1++) {
                                    boolean flag3 = false;
                                    Iterator iterator = plannedCells.iterator();

                                    while (true) {
                                        if (iterator.hasNext()) {
                                            BlockPos cell = (BlockPos)iterator.next();
                                            if (blocksPerAction > 0) {
                                                if (this.map4.containsKey(cell) || !this.isReplaceable(cell)) {
                                                    continue;
                                                }

                                                AuraModule.Data_qu data = this.map5.get(cell);
                                                if (data != null && !data.seenSolid()) {
                                                    continue;
                                                }

                                                BlockHitResult placementHit = this.findPlacementHit(cell, linkedHashSet, packetMode);
                                                if (placementHit == null) {
                                                    continue;
                                                }

                                                List entitiesByClass = mc.world.getEntitiesByClass(EndCrystalEntity.class, new Box(cell), Entity::isAlive);
                                                if (!entitiesByClass.isEmpty()) {
                                                    EndCrystalEntity endCrystalEntity = (EndCrystalEntity)entitiesByClass.getFirst();
                                                    if (!(mc.player.squaredDistanceTo(endCrystalEntity) <= 9.0) || !this.canBreakCrystal(endCrystalEntity)) {
                                                        continue;
                                                    }

                                                    mc.interactionManager.attackEntity(mc.player, endCrystalEntity);
                                                    if (this.swing.getValue()) {
                                                        mc.player.swingHand(Hand.MAIN_HAND);
                                                    }

                                                    this.age2 = age;
                                                }

                                                if (!this.canPlaceBlock(cell, blockItem)) {
                                                    continue;
                                                }

                                                if (this.rotate.getValue()) {
                                                    if (flag2 && !this.isRotationVerified(placementHit)) {
                                                        if (this.age2 != age) {
                                                            this.dataOr = new AuraModule.Data_or(cell, age);
                                                            CrystalUtil.aimAt(placementHit.getPos());
                                                            return;
                                                        }
                                                        continue;
                                                    }

                                                    if (!useTempLook) {
                                                        CrystalUtil.aimAt(placementHit.getPos());
                                                    }
                                                }

                                                if (this.tryPlace(inner, cell, placementHit, now)) {
                                                    linkedHashSet.add(cell.toImmutable());
                                                    blocksPerAction--;
                                                    flag3 = true;
                                                    continue;
                                                }

                                                if (this.isInstant()) {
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
                                inner.close();
                            }
                        }
                    }
                } else {
                    this.clearPreview();
                }
            } else {
                this.clearPreview();
            }
        }
    }

    public boolean canBreakCrystal(EndCrystalEntity endCrystalEntity) {
        return true;
    }

    public final void tryPrePlaceFloor(List<BlockPos> trapPositions) {
        if (!trapPositions.isEmpty() && this.ready()) {
            Hand placementHand = this.placementHand();
            int blockSlot = placementHand == Hand.MAIN_HAND ? this.findBlockSlot() : -1;
            ItemStack stackInHand = placementHand == Hand.OFF_HAND
                ? mc.player.getOffHandStack()
                : (blockSlot >= 0 ? mc.player.getInventory().getStack(blockSlot) : ItemStack.EMPTY);
            if (this.usable(stackInHand) && stackInHand.getItem() instanceof BlockItem) {
                boolean rotate = this.rotate.getValue();
                AuraModule.Inner_re inner = new AuraModule.Inner_re(placementHand, blockSlot, rotate, true);

                try {
                    for (BlockPos trapPosition : trapPositions) {
                        if (!mc.world.getBlockState(trapPosition).isReplaceable()
                            && mc.world.getEntitiesByClass(PlayerEntity.class, new Box(trapPosition), LivingEntity::isAlive).isEmpty()) {
                            BlockHitResult placementHit = this.findPlacementHit(trapPosition, Set.of(), false);
                            if (placementHit != null && !placementHit.getBlockPos().equals(trapPosition)) {
                                if (!inner.ensureSlot()) {
                                    return;
                                }

                                if (!this.usable(mc.player.getStackInHand(inner.placementHand))) {
                                    return;
                                }

                                inner.ensureLook(placementHit);
                                boolean flag1 = !mc.player.isSneaking()
                                    && isInteractive(mc.world.getBlockState(placementHit.getBlockPos()).getBlock());
                                if (flag1) {
                                    CrystalUtil.sendSneak(true);
                                }

                                try {
                                    CrystalUtil.withPlacer(
                                        this,
                                        () -> mc.interactionManager
                                                .sendSequencedPacket(mc.world, var2x -> new PlayerInteractBlockC2SPacket(inner.placementHand, placementHit, var2x))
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
                    inner.close();
                }
            }
        }
    }

    public final void renderPlacement(RenderEvent renderEvent) {
        if (!this.isRenderEnabled()) {
            this.blockEffects.clear();
        } else {
            int i = this.syncColors.getValue() ? ThemeColors.getColor1() : this.fillColor.getValue();
            int j = this.syncColors.getValue() ? ThemeColors.getColor1() : this.outlineColor.getValue();
            this.blockEffects.render(renderEvent, this.render.getValue(), this.animation.getValue(), i, j);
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
        public final Hand placementHand;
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

        public Inner_re(Hand placementHand, int slot, boolean useTempLook, boolean packetMode) {
            this.placementHand = placementHand;
            this.slot = slot;
            this.useTempLook = useTempLook;
            this.packetMode = packetMode;
            this.originalSelected = IMinecraft.mc.player.getInventory().getSelectedSlot();
            this.originalYaw = IMinecraft.mc.player.lastYawClient;
            this.originalPitch = IMinecraft.mc.player.lastPitchClient;
        }

        public void close() {
            if (this.tempLookActive) {
                AuraModule.this.sendRotation(this.originalYaw, this.originalPitch);
                this.tempLookActive = false;
            }

            if (this.slotAcquired) {
                if (this.inventorySwap) {
                    AuraModule.this.swapSlots(this.screenSlot, this.originalSelected);
                } else if (this.placementHand == Hand.MAIN_HAND && !AuraModule.this.switchMode.is("Normal")) {
                    AuraModule.this.selectSlot(this.originalSelected);
                }

                this.slotAcquired = false;
            }
        }

        public void ensureLook(BlockHitResult placementHit) {
            if (this.useTempLook && (!this.tempLookActive || !CrystalUtil.rayHitsBlock(placementHit.getBlockPos(), this.lastTempYaw, this.lastTempPitch))) {
                float[] afloat = CrystalUtil.snappedAnglesTo(placementHit.getPos());
                AuraModule.this.sendRotation(afloat[0], afloat[1]);
                this.lastTempYaw = afloat[0];
                this.lastTempPitch = afloat[1];
                this.tempLookActive = true;
            }
        }

        public boolean ensureSlot() {
            if (this.slotAcquired) {
                return true;
            } else {
                if (this.placementHand == Hand.MAIN_HAND && this.slot != this.originalSelected) {
                    this.inventorySwap = this.slot >= 9 || AuraModule.this.switchMode.is("Alternative");
                    this.screenSlot = this.slot < 9 ? this.slot + 36 : this.slot;
                    if (this.inventorySwap) {
                        if (!AuraModule.this.canUseInventory()) {
                            return false;
                        }

                        AuraModule.this.swapSlots(this.screenSlot, this.originalSelected);
                    } else {
                        AuraModule.this.selectSlot(this.slot);
                    }
                }

                this.slotAcquired = true;
                return true;
            }
        }
    }
}
