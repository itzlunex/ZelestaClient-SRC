package zelesta.topka.features.module.impl.combat;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.hit.BlockHitResult;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.combat.CrystalUtil;
import zelesta.topka.other.utils.other.StopwatchTimer;

@ModuleInfo(
    name = "Crystal Macro",
    desc = "Hold RMB crystal macro",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class CrystalMacro extends Module {
    private static final double DOUBLE_VALUE_29 = 4.0;
    private static final Set<Block> SET = Set.of(
        Blocks.CRAFTING_TABLE, Blocks.CARTOGRAPHY_TABLE, Blocks.SMITHING_TABLE, Blocks.LOOM, Blocks.NOTE_BLOCK, Blocks.RESPAWN_ANCHOR
    );
    private final InteractionSettings interactionSettings6 = new InteractionSettings(this);
    private final CrystalSettings crystalSettings2 = new CrystalSettings(this, this.interactionSettings6);
    private final SafetySettings safetySettings4 = new SafetySettings(this, 8.0F);
    private final BooleanSetting holdRMBToBreak = new BooleanSetting(this, "Hold RMB to break", true);
    private final BooleanSetting onlyOwnCrystals = new BooleanSetting(this, "Only own crystals", false);
    private final NumberSetting range = new NumberSetting(this, "Range", 5.0F, 1.0F, 10.0F, 0.5F);
    private final NumberSetting placeDelayMs = new NumberSetting(this, "Place delay (ms)", 50.0F, 0.0F, 1000.0F, 25.0F);
    private final NumberSetting breakDelayMs = new NumberSetting(this, "Break delay (ms)", 50.0F, 0.0F, 1000.0F, 25.0F);
    private final NumberSetting delayJitterMs = new NumberSetting(this, "Delay jitter (ms)", 0.0F, 0.0F, 150.0F, 5.0F);
    private final BooleanSetting onlyObsidian = new BooleanSetting(this, "Only obsidian", false);
    private final BooleanSetting placeObsidian = new BooleanSetting(this, "Place obsidian", true);
    private final BooleanSetting instantBreak = new BooleanSetting(this, "Instant break", true);
    private final BooleanSetting silentSwap = new BooleanSetting(this, "Silent swap", true);
    private final BooleanSetting allowInAir = new BooleanSetting(this, "Allow in air", true);
    private final BooleanSetting breakOnDamageTick = new BooleanSetting(this, "Break on damage tick", false);
    private final BooleanSetting pauseOnKill = new BooleanSetting(this, "Pause on kill", false);
    private final StopwatchTimer stopwatchTimer4 = new StopwatchTimer();
    private final StopwatchTimer stopwatchTimer5 = new StopwatchTimer();
    private final Map<BlockPos, Long> map9 = new ConcurrentHashMap<>();
    private long randomJitter3;
    private long randomJitter4;

    public static CrystalMacro get() {
        return Modules.get(CrystalMacro.class);
    }

    private boolean isCrystalBase(Block block) {
        return block == Blocks.OBSIDIAN || !this.onlyObsidian.getValue() && block == Blocks.BEDROCK;
    }

    private boolean tryPlaceObsidian(BlockHitResult hit) {
        if (this.placeObsidian.getValue() && hit.getSide() == Direction.UP) {
            BlockPos blockPos = hit.getBlockPos();
            BlockState blockState = mc.world.getBlockState(blockPos);
            if (blockState.isSolidBlock(mc.world, blockPos) && !blockState.hasBlockEntity() && !SET.contains(blockState.getBlock())) {
                BlockPos pos = blockPos.up();
                if (CrystalUtil.canPlaceAt(pos)
                    && CrystalSettings.fits(pos)
                    && this.safetySettings4.crystal(pos.toCenterPos().add(0.0, 0.5, 0.0))
                    && this.interactionSettings6.aim(hit, false)) {
                    int hotbarSlot = CrystalUtil.findHotbarSlot(Items.OBSIDIAN);
                    return hotbarSlot != -1 && CrystalUtil.place(hit, hotbarSlot, true);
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

    private void onPlaced() {
        this.stopwatchTimer4.reset();
        this.randomJitter3 = this.randomJitter();
    }

    private void resetState() {
        this.onPlaced();
        this.stopwatchTimer5.reset();
        this.randomJitter4 = this.randomJitter();
        this.map9.clear();
    }

    private boolean hasNearbyDeadEnemy() {
        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player != mc.player
                && !player.isAlive()
                && !(player.squaredDistanceTo(mc.player) > 100.0)
                && !Client.get().friendManager().isFriend(player.getName().getString())) {
                return true;
            }
        }

        return false;
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (mc.player != null
            && packetEvent.isSend()
            && packetEvent.getPacket() instanceof PlayerInteractBlockC2SPacket playerInteractBlockC2SPacket
            && mc.player.getStackInHand(playerInteractBlockC2SPacket.getHand()).isOf(Items.END_CRYSTAL)) {
            this.map9.put(playerInteractBlockC2SPacket.getBlockHitResult().getBlockPos().toImmutable(), System.currentTimeMillis());
        }
    }

    private boolean shouldPause() {
        return !this.allowInAir.getValue() && !mc.player.isOnGround() ? true : this.pauseOnKill.getValue() && this.hasNearbyDeadEnemy();
    }

    private static double square(double var0) {
        return var0 * var0;
    }

    private long randomJitter() {
        long delayJitterMs = this.delayJitterMs.getValue().longValue();
        return delayJitterMs <= 0L ? 0L : ThreadLocalRandom.current().nextLong(delayJitterMs + 1L);
    }

    private EndCrystalEntity findCrystal(long now) {
        EndCrystalEntity crystal = null;
        int i = -1;
        double maxValue = Double.MAX_VALUE;

        for (EndCrystalEntity crystal2 : mc.world
            .getEntitiesByClass(EndCrystalEntity.class, mc.player.getBoundingBox().expand(this.crystalSettings2.range()), Entity::isAlive)) {
            Long olong = this.map9.get(crystal2.getBlockPos().down());
            boolean flag = this.crystalSettings2.lookingAt(crystal2);
            if ((olong != null || !this.onlyOwnCrystals.getValue() && flag) && this.crystalSettings2.eligible(crystal2)) {
                int j = this.instantBreak.getValue() && olong != null && now - olong <= 500L ? 2 : (flag ? 1 : 0);
                double squaredDistance = mc.player.squaredDistanceTo(crystal2);
                if (j >= i && (j != i || !(squaredDistance >= maxValue)) && this.safetySettings4.crystal(crystal2.getEntityPos())) {
                    crystal = crystal2;
                    i = j;
                    maxValue = squaredDistance;
                }
            }
        }

        return crystal;
    }

    private boolean isDamageTickReady() {
        if (!this.breakOnDamageTick.getValue()) {
            return true;
        } else {
            PlayerEntity target = CrystalUtil.findTarget(10.0F);
            return target == null || target.hurtTime == 0;
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (!this.safetySettings4.paused() && !this.shouldPause() && !AntiAnchor.get().isShielding()) {
            long now = System.currentTimeMillis();
            double d0 = square(Math.max((double)this.range.getValue().floatValue(), this.crystalSettings2.range()) + 4.0);
            this.map9
                .entrySet()
                .removeIf(entry -> now - entry.getValue() > 3000L || mc.player.squaredDistanceTo(Vec3d.ofCenter((Vec3i)entry.getKey())) > d0);
            boolean isPressed = mc.options.useKey.isPressed();
            if (this.crystalSettings2.breaking()
                && (isPressed || !this.holdRMBToBreak.getValue())
                && this.isDamageTickReady()
                && this.stopwatchTimer5.getTime() >= this.interactionSettings6.delay(this.breakDelayMs.getValue().longValue() + this.randomJitter4)) {
                EndCrystalEntity crystal = this.findCrystal(now);
                if (crystal != null) {
                    if (!this.crystalSettings2.attack(crystal, !this.crystalSettings2.lookingAt(crystal))) {
                        return;
                    }

                    this.map9.remove(crystal.getBlockPos().down());
                    this.stopwatchTimer5.reset();
                    this.randomJitter4 = this.randomJitter();
                    if (this.interactionSettings6.singleAction() || crystal.isAlive()) {
                        return;
                    }
                }
            }

            if (isPressed
                && this.crystalSettings2.placing()
                && this.stopwatchTimer4.getTime() >= this.interactionSettings6.delay(this.placeDelayMs.getValue().longValue() + this.randomJitter3)) {
                BlockHitResult crosshair = this.interactionSettings6.crosshair();
                if (this.interactionSettings6.reachable(crosshair, (double)this.range.getValue().floatValue())) {
                    Hand hand = mc.player.getMainHandStack().isOf(Items.END_CRYSTAL)
                        ? Hand.MAIN_HAND
                        : (mc.player.getOffHandStack().isOf(Items.END_CRYSTAL) ? Hand.OFF_HAND : null);
                    int hotbarSlot = hand == null && this.silentSwap.getValue() ? CrystalUtil.findHotbarSlot(Items.END_CRYSTAL) : -1;
                    if (hand != null || hotbarSlot != -1) {
                        BlockPos blockPos = crosshair.getBlockPos();
                        if (!this.isCrystalBase(mc.world.getBlockState(blockPos).getBlock())) {
                            if (this.tryPlaceObsidian(crosshair)) {
                                this.onPlaced();
                            }
                        } else if (CrystalSettings.fits(blockPos)
                            && this.safetySettings4.crystal(blockPos.toCenterPos().add(0.0, 0.5, 0.0))
                            && this.interactionSettings6.aim(crosshair, false)) {
                            if (hand == null) {
                                if (!CrystalUtil.place(crosshair, hotbarSlot, true)) {
                                    return;
                                }
                            } else {
                                if (!mc.interactionManager.interactBlock(mc.player, hand, crosshair).isAccepted()) {
                                    return;
                                }

                                mc.player.swingHand(hand);
                            }

                            this.onPlaced();
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        this.resetState();
        super.onDisable();
    }
}
