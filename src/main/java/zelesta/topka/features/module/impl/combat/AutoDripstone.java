package zelesta.topka.features.module.impl.combat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.InteractBlockEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.utils.combat.CrystalUtil;
import zelesta.topka.other.utils.other.CooldownTimer;
import zelesta.topka.other.utils.player.InventoryUtil;
import zelesta.topka.other.utils.player.PlaceFinder;

@ModuleInfo(
    name = "AutoDripstone",
    desc = "Drops dripstone trap",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class AutoDripstone extends Module {
    private static final double DOUBLE_VALUE_21 = 0.8;
    private static final double DOUBLE_VALUE_22 = 8.0;
    private static final double DOUBLE_VALUE_23 = 0.1;
    private static final int INT_VALUE_18 = 4;
    private static final long LONG_VALUE_4 = 50L;
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Auto", "Instant");
    public final NumberSetting delay = new NumberSetting(this, "Delay", 0.0F, 0.0F, 15.0F, 1.0F);
    public final BooleanSetting rotate = new BooleanSetting(this, "Rotate", true).setVisible(() -> this.mode.is("Auto"));
    public final BooleanSetting fastOpen = new BooleanSetting(this, "Fast open", true).setVisible(() -> this.mode.is("Auto"));
    public final BooleanSetting placeTrapdoor = new BooleanSetting(this, "Place trapdoor", true).setVisible(() -> this.mode.is("Auto"));
    public final BooleanSetting armAway = new BooleanSetting(this, "Arm when not below", false).setVisible(() -> this.mode.is("Auto"));
    private final CooldownTimer cooldownTimer6 = new CooldownTimer();
    private long longValue;
    private boolean flag10;

    public static AutoDripstone get() {
        return Modules.get(AutoDripstone.class);
    }

    @Subscribe
    public void onInteractBlock(InteractBlockEvent interactBlockEvent) {
        if (this.mode.is("Instant") && !this.flag10 && interactBlockEvent.getHand() == Hand.MAIN_HAND && this.canPlaceDripstoneAt(interactBlockEvent.getHitResult())) {
            interactBlockEvent.cancel();
        }
    }

    private List<PlayerEntity> collectTargets() {
        ArrayList list = new ArrayList();

        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player != mc.player && player.isAlive() && !player.isSpectator() && !this.isFriend(player)) {
                list.add(player);
            }
        }

        return list;
    }

    private void aimAt(BlockPos trapdoorPos) {
        if (this.rotate.getValue()) {
            CrystalUtil.aimAt(trapdoorPos.toCenterPos());
        }
    }

    private boolean tryPlaceDripstone(BlockPos trapdoorPos, BlockPos pos, boolean var3) {
        int dripstoneSlot = this.findDripstoneSlot();
        if (dripstoneSlot == -1) {
            return false;
        } else {
            float blockInteractionRange = (float)mc.player.getBlockInteractionRange();
            BlockHitResult ceilingHit = PlaceFinder.find(pos, "Strict", blockInteractionRange, blockInteractionRange, pos2 -> false);
            if (ceilingHit == null) {
                return false;
            } else {
                if (this.rotate.getValue()) {
                    CrystalUtil.aimAt(ceilingHit.getPos());
                    if (!CrystalUtil.verifySentRotation(ceilingHit)) {
                        return false;
                    }
                }

                this.placeDripstone(ceilingHit, dripstoneSlot);
                if (var3) {
                    this.openTrapdoor(trapdoorPos);
                }

                return true;
            }
        }
    }

    private void placeDripstone(BlockHitResult ceilingHit, int selectedSlot) {
        int selectedSlot2 = mc.player.getInventory().getSelectedSlot();
        if (selectedSlot2 != selectedSlot) {
            this.selectSlot(selectedSlot);
        }

        CrystalUtil.sendSneak(true);
        InventoryUtil.sendSequencedPacket(var1xx -> new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, ceilingHit, var1xx));
        mc.player.swingHand(Hand.MAIN_HAND);
        CrystalUtil.sendSneak(false);
        if (selectedSlot2 != selectedSlot) {
            this.selectSlot(selectedSlot2);
        }
    }

    private void updatePing() {
        PlayerListEntry playerListEntry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        this.longValue = System.currentTimeMillis() + 50L + (long)(playerListEntry == null ? 0 : Math.max(0, playerListEntry.getLatency()));
        this.cooldownTimer6.reset();
    }

    private double distanceToNearest(BlockPos trapdoorPos, List<PlayerEntity> collectTargets) {
        Vec3d vec = trapdoorPos.toCenterPos();
        double maxValue = Double.MAX_VALUE;

        for (PlayerEntity collectTarget : collectTargets) {
            if (!(collectTarget.getY() >= (double)trapdoorPos.getY())) {
                maxValue = Math.min(maxValue, Math.hypot(vec.x - collectTarget.getX(), vec.z - collectTarget.getZ()));
            }
        }

        return maxValue;
    }

    private boolean isValidTrapdoor(BlockPos trapdoorPos) {
        BlockState blockState = mc.world.getBlockState(trapdoorPos);
        if (blockState.getBlock() instanceof TrapdoorBlock && blockState.get(TrapdoorBlock.HALF) == BlockHalf.BOTTOM) {
            BlockState blockState2 = mc.world.getBlockState(trapdoorPos.down());
            return blockState2.isAir() || blockState2.isOf(Blocks.POINTED_DRIPSTONE);
        } else {
            return false;
        }
    }

    private void openTrapdoor(BlockPos trapdoorPos) {
        this.interactWith(trapdoorPos);
        if (this.fastOpen.getValue()) {
            this.interactWith(trapdoorPos);
        }
    }

    private BlockHitResult findPlacementHit(BlockPos pos, double blockInteractionRange) {
        Vec3d eyePos = mc.player.getEyePos();
        BlockHitResult hit = null;
        double maxValue = Double.MAX_VALUE;

        for (Direction direction : Direction.Type.HORIZONTAL) {
            BlockPos enemyAnchor = pos.offset(direction);
            Direction opposite = direction.getOpposite();
            if (mc.world.getBlockState(enemyAnchor).isSideSolidFullSquare(mc.world, enemyAnchor, opposite)) {
                Vec3d vec = CrystalUtil.faceCenter(enemyAnchor, opposite);
                Vec3d vec2 = new Vec3d(vec.x, (double)pos.getY() + 0.25, vec.z);
                double distance = eyePos.distanceTo(vec2);
                if (!(distance > blockInteractionRange) && !(distance >= maxValue)) {
                    BlockHitResult hit2 = mc.world
                        .raycast(new RaycastContext(eyePos, vec2, ShapeType.COLLIDER, FluidHandling.NONE, mc.player));
                    if (hit2.getType() == Type.BLOCK && hit2.getBlockPos().equals(enemyAnchor)) {
                        maxValue = distance;
                        hit = new BlockHitResult(vec2, opposite, enemyAnchor, false);
                    }
                }
            }
        }

        return hit;
    }

    private boolean isFriend(PlayerEntity player) {
        return Client.get().friendManager().isFriend(player.getName().getString());
    }

    private void selectSlot(int selectedSlot) {
        mc.player.getInventory().setSelectedSlot(selectedSlot);
        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(selectedSlot));
    }

    private boolean tryPlaceTrapdoor(List<PlayerEntity> collectTargets) {
        int trapdoorSlot = this.findTrapdoorSlot();
        if (trapdoorSlot == -1) {
            return false;
        } else {
            double blockInteractionRange = mc.player.getBlockInteractionRange();

            for (PlayerEntity collectTarget : collectTargets) {
                if (!(Math.hypot(collectTarget.getX() - collectTarget.lastX, collectTarget.getZ() - collectTarget.lastZ) > 0.1)) {
                    BlockHitResult ceilingHit = this.findCeilingHit(collectTarget, blockInteractionRange);
                    if (ceilingHit != null) {
                        if (this.rotate.getValue()) {
                            CrystalUtil.aimAt(ceilingHit.getPos());
                            if (!CrystalUtil.verifySentRotation(ceilingHit)) {
                                return false;
                            }
                        }

                        this.placeDripstone(ceilingHit, trapdoorSlot);
                        return true;
                    }
                }
            }

            return false;
        }
    }

    private BlockPos findTrapdoorPos(List<PlayerEntity> collectTargets) {
        double blockInteractionRange = mc.player.getBlockInteractionRange();
        int blockInteractionRange2 = (int)Math.ceil(blockInteractionRange);
        BlockPos blockPos = mc.player.getBlockPos();
        Vec3d eyePos = mc.player.getEyePos();
        BlockPos trapdoorPos = null;
        double d1 = this.armAway.getValue() ? 8.0 : 0.8;

        for (int j = -blockInteractionRange2; j <= blockInteractionRange2; j++) {
            for (int k = -blockInteractionRange2; k <= blockInteractionRange2; k++) {
                for (int l = -blockInteractionRange2; l <= blockInteractionRange2; l++) {
                    BlockPos trapdoorPos2 = blockPos.add(j, k, l);
                    if (this.isValidTrapdoor(trapdoorPos2) && !(eyePos.distanceTo(trapdoorPos2.toCenterPos()) > blockInteractionRange)) {
                        double d2 = this.distanceToNearest(trapdoorPos2, collectTargets);
                        if (d2 < d1) {
                            d1 = d2;
                            trapdoorPos = trapdoorPos2;
                        }
                    }
                }
            }
        }

        return trapdoorPos;
    }

    private int findTrapdoorSlot() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).getItem() instanceof BlockItem blockItem
                && blockItem.getBlock() instanceof TrapdoorBlock
                && blockItem.getBlock() != Blocks.IRON_TRAPDOOR) {
                return i;
            }
        }

        return -1;
    }

    private void placeTrapdoor(BlockHitResult hit, int selectedSlot) {
        int selectedSlot2 = mc.player.getInventory().getSelectedSlot();
        if (selectedSlot2 != selectedSlot) {
            this.selectSlot(selectedSlot);
        }

        if (mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit).isAccepted()) {
            mc.player.swingHand(Hand.MAIN_HAND);
        }

        if (selectedSlot2 != selectedSlot) {
            this.selectSlot(selectedSlot2);
        }
    }

    private boolean canPlaceDripstoneAt(BlockHitResult hitResult) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null && !mc.player.isSpectator()) {
            BlockPos blockPos = hitResult.getBlockPos();
            BlockState blockState = mc.world.getBlockState(blockPos);
            if (blockState.getBlock() instanceof TrapdoorBlock && !(Boolean)blockState.get(TrapdoorBlock.OPEN)) {
                BlockPos pos = blockPos.down();
                Direction direction = (Direction)blockState.get(TrapdoorBlock.FACING);
                BlockPos pos2 = pos.offset(direction.getOpposite());
                if (mc.world.getBlockState(pos).isReplaceable() && !mc.world.getBlockState(pos2).isReplaceable()) {
                    int dripstoneSlot = this.findDripstoneSlot();
                    if (dripstoneSlot != -1 && this.cooldownTimer6.finished((double)this.delayMs())) {
                        Vec3d vec = new Vec3d(
                            (double)pos2.getX() + 0.5 + (double)direction.getOffsetX() * 0.5,
                            (double)pos2.getY() + 0.5,
                            (double)pos2.getZ() + 0.5 + (double)direction.getOffsetZ() * 0.5
                        );
                        double blockInteractionRange = mc.player.getBlockInteractionRange();
                        if (mc.player.getEyePos().squaredDistanceTo(vec) > blockInteractionRange * blockInteractionRange) {
                            return false;
                        } else {
                            this.cooldownTimer6.reset();
                            this.flag10 = true;

                            try {
                                this.placeTrapdoor(new BlockHitResult(vec, direction, pos2, false), dripstoneSlot);
                            } finally {
                                this.flag10 = false;
                            }

                            return true;
                        }
                    } else {
                        return false;
                    }
                } else {
                    return false;
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private BlockHitResult findCeilingHit(PlayerEntity collectTarget, double blockInteractionRange) {
        BlockPos pos = BlockPos.ofFloored(collectTarget.getX(), collectTarget.getEyeY(), collectTarget.getZ());
        BlockHitResult placementHit = null;

        for (int i = 1; i <= 4; i++) {
            BlockPos pos2 = pos.up(i);
            if (!mc.world.getBlockState(pos2).isReplaceable()) {
                break;
            }

            if (i >= 2) {
                BlockHitResult placementHit2 = this.findPlacementHit(pos2, blockInteractionRange);
                if (placementHit2 != null) {
                    placementHit = placementHit2;
                }
            }
        }

        return placementHit;
    }

    private int findDripstoneSlot() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.POINTED_DRIPSTONE)) {
                return i;
            }
        }

        return -1;
    }

    private void interactWith(BlockPos trapdoorPos) {
        double d0 = 0.5 + ThreadLocalRandom.current().nextDouble() * 0.1;
        Vec3d vec = new Vec3d((double)trapdoorPos.getX() + d0, (double)trapdoorPos.getY(), (double)trapdoorPos.getZ() + d0);
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, new BlockHitResult(vec, Direction.DOWN, trapdoorPos, false));
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    private boolean hasDripstoneBelow(BlockPos trapdoorPos, boolean var2) {
        BlockPos pos = trapdoorPos.down();
        boolean isOf = mc.world.getBlockState(pos).isOf(Blocks.POINTED_DRIPSTONE);
        if ((Boolean)mc.world.getBlockState(trapdoorPos).get(TrapdoorBlock.OPEN)) {
            if (!isOf && this.findDripstoneSlot() != -1) {
                this.aimAt(trapdoorPos);
                this.interactWith(trapdoorPos);
                return true;
            } else {
                return false;
            }
        } else if (isOf) {
            if (!var2) {
                return false;
            } else {
                this.aimAt(trapdoorPos);
                this.openTrapdoor(trapdoorPos);
                return true;
            }
        } else {
            return this.tryPlaceDripstone(trapdoorPos, pos, var2);
        }
    }

    private long delayMs() {
        return (long)Math.round(this.delay.getValue()) * 50L;
    }

    @Subscribe
    public void onInstantTick(TickEvent tickEvent) {
        if (this.mode.is("Instant")
            && mc.player != null
            && mc.world != null
            && mc.currentScreen == null
            && mc.options.useKey.isPressed()
            && mc.crosshairTarget instanceof BlockHitResult hitResult) {
            this.canPlaceDripstoneAt(hitResult);
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (this.mode.is("Auto")
            && mc.player != null
            && mc.world != null
            && mc.interactionManager != null
            && this.cooldownTimer6.finished((double)this.delayMs())
            && System.currentTimeMillis() >= this.longValue) {
            List collectTargets = this.collectTargets();
            if (!collectTargets.isEmpty()) {
                BlockPos trapdoorPos = this.findTrapdoorPos(collectTargets);
                boolean flagx = trapdoorPos == null
                    ? this.placeTrapdoor.getValue() && this.tryPlaceTrapdoor(collectTargets)
                    : this.hasDripstoneBelow(trapdoorPos, this.distanceToNearest(trapdoorPos, collectTargets) < 0.8);
                if (flagx) {
                    this.updatePing();
                }
            }
        }
    }
}
