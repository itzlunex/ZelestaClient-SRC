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
    private static final double DOUBLE_VALUE = 4.0;
    private static final Set<Block> SET = Set.of(
        Blocks.CRAFTING_TABLE, Blocks.CARTOGRAPHY_TABLE, Blocks.SMITHING_TABLE, Blocks.LOOM, Blocks.NOTE_BLOCK, Blocks.RESPAWN_ANCHOR
    );
    private final InteractionSettings interactionSettings = new InteractionSettings(this);
    private final CrystalSettings crystalSettings = new CrystalSettings(this, this.interactionSettings);
    private final SafetySettings safetySettings = new SafetySettings(this, 8.0F);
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
    private final StopwatchTimer stopwatchTimer = new StopwatchTimer();
    private final StopwatchTimer stopwatchTimer2 = new StopwatchTimer();
    private final Map<BlockPos, Long> map = new ConcurrentHashMap<>();
    private long longValue;
    private long longValue2;

    public static CrystalMacro get() {
        return Modules.get(CrystalMacro.class);
    }

    private boolean priv_vdk(Block var1) {
        return var1 == Blocks.OBSIDIAN || !this.onlyObsidian.getValue() && var1 == Blocks.BEDROCK;
    }

    private boolean priv_idk(BlockHitResult var1) {
        if (this.placeObsidian.getValue() && var1.getSide() == Direction.UP) {
            BlockPos blockpos = var1.getBlockPos();
            BlockState blockstate = mc.world.getBlockState(blockpos);
            if (blockstate.isSolidBlock(mc.world, blockpos) && !blockstate.hasBlockEntity() && !SET.contains(blockstate.getBlock())) {
                BlockPos blockpos1 = blockpos.up();
                if (CrystalUtil.canPlaceAt(blockpos1)
                    && CrystalSettings.fits(blockpos1)
                    && this.safetySettings.crystal(blockpos1.toCenterPos().add(0.0, 0.5, 0.0))
                    && this.interactionSettings.aim(var1, false)) {
                    int i = CrystalUtil.findHotbarSlot(Items.OBSIDIAN);
                    return i != -1 && CrystalUtil.place(var1, i, true);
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

    private void priv_odk() {
        this.stopwatchTimer.reset();
        this.longValue = this.priv_gdk();
    }

    private void priv_zdk() {
        this.priv_odk();
        this.stopwatchTimer2.reset();
        this.longValue2 = this.priv_gdk();
        this.map.clear();
    }

    private boolean priv_edk() {
        for (PlayerEntity playerentity : mc.world.getPlayers()) {
            if (playerentity != mc.player
                && !playerentity.isAlive()
                && !(playerentity.squaredDistanceTo(mc.player) > 100.0)
                && !Client.get().friendManager().isFriend(playerentity.getName().getString())) {
                return true;
            }
        }

        return false;
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (mc.player != null
            && var1.isSend()
            && var1.getPacket() instanceof PlayerInteractBlockC2SPacket playerinteractblockc2spacket
            && mc.player.getStackInHand(playerinteractblockc2spacket.getHand()).isOf(Items.END_CRYSTAL)) {
            this.map.put(playerinteractblockc2spacket.getBlockHitResult().getBlockPos().toImmutable(), System.currentTimeMillis());
        }
    }

    private boolean priv_sdk() {
        return !this.allowInAir.getValue() && !mc.player.isOnGround() ? true : this.pauseOnKill.getValue() && this.priv_edk();
    }

    private static double priv_fdk(double var0) {
        return var0 * var0;
    }

    private long priv_gdk() {
        long i = this.delayJitterMs.getValue().longValue();
        return i <= 0L ? 0L : ThreadLocalRandom.current().nextLong(i + 1L);
    }

    private EndCrystalEntity priv_udk(long var1) {
        EndCrystalEntity endcrystalentity = null;
        int i = -1;
        double d0 = Double.MAX_VALUE;

        for (EndCrystalEntity endcrystalentity1 : mc.world
            .getEntitiesByClass(EndCrystalEntity.class, mc.player.getBoundingBox().expand(this.crystalSettings.range()), Entity::isAlive)) {
            Long olong = this.map.get(endcrystalentity1.getBlockPos().down());
            boolean flag = this.crystalSettings.lookingAt(endcrystalentity1);
            if ((olong != null || !this.onlyOwnCrystals.getValue() && flag) && this.crystalSettings.eligible(endcrystalentity1)) {
                int j = this.instantBreak.getValue() && olong != null && var1 - olong <= 500L ? 2 : (flag ? 1 : 0);
                double d1 = mc.player.squaredDistanceTo(endcrystalentity1);
                if (j >= i && (j != i || !(d1 >= d0)) && this.safetySettings.crystal(endcrystalentity1.getEntityPos())) {
                    endcrystalentity = endcrystalentity1;
                    i = j;
                    d0 = d1;
                }
            }
        }

        return endcrystalentity;
    }

    private boolean priv_xdk() {
        if (!this.breakOnDamageTick.getValue()) {
            return true;
        } else {
            PlayerEntity playerentity = CrystalUtil.findTarget(10.0F);
            return playerentity == null || playerentity.hurtTime == 0;
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_zdk();
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (!this.safetySettings.paused() && !this.priv_sdk() && !AntiAnchor.get().isShielding()) {
            long i = System.currentTimeMillis();
            double d0 = priv_fdk(Math.max((double)this.range.getValue().floatValue(), this.crystalSettings.range()) + 4.0);
            this.map
                .entrySet()
                .removeIf(var4x -> i - var4x.getValue() > 3000L || mc.player.squaredDistanceTo(Vec3d.ofCenter((Vec3i)var4x.getKey())) > d0);
            boolean flag = mc.options.useKey.isPressed();
            if (this.crystalSettings.breaking()
                && (flag || !this.holdRMBToBreak.getValue())
                && this.priv_xdk()
                && this.stopwatchTimer2.getTime() >= this.interactionSettings.delay(this.breakDelayMs.getValue().longValue() + this.longValue2)) {
                EndCrystalEntity endcrystalentity = this.priv_udk(i);
                if (endcrystalentity != null) {
                    if (!this.crystalSettings.attack(endcrystalentity, !this.crystalSettings.lookingAt(endcrystalentity))) {
                        return;
                    }

                    this.map.remove(endcrystalentity.getBlockPos().down());
                    this.stopwatchTimer2.reset();
                    this.longValue2 = this.priv_gdk();
                    if (this.interactionSettings.singleAction() || endcrystalentity.isAlive()) {
                        return;
                    }
                }
            }

            if (flag
                && this.crystalSettings.placing()
                && this.stopwatchTimer.getTime() >= this.interactionSettings.delay(this.placeDelayMs.getValue().longValue() + this.longValue)) {
                BlockHitResult blockhitresult = this.interactionSettings.crosshair();
                if (this.interactionSettings.reachable(blockhitresult, (double)this.range.getValue().floatValue())) {
                    Hand hand = mc.player.getMainHandStack().isOf(Items.END_CRYSTAL)
                        ? Hand.MAIN_HAND
                        : (mc.player.getOffHandStack().isOf(Items.END_CRYSTAL) ? Hand.OFF_HAND : null);
                    int j = hand == null && this.silentSwap.getValue() ? CrystalUtil.findHotbarSlot(Items.END_CRYSTAL) : -1;
                    if (hand != null || j != -1) {
                        BlockPos blockpos = blockhitresult.getBlockPos();
                        if (!this.priv_vdk(mc.world.getBlockState(blockpos).getBlock())) {
                            if (this.priv_idk(blockhitresult)) {
                                this.priv_odk();
                            }
                        } else if (CrystalSettings.fits(blockpos)
                            && this.safetySettings.crystal(blockpos.toCenterPos().add(0.0, 0.5, 0.0))
                            && this.interactionSettings.aim(blockhitresult, false)) {
                            if (hand == null) {
                                if (!CrystalUtil.place(blockhitresult, j, true)) {
                                    return;
                                }
                            } else {
                                if (!mc.interactionManager.interactBlock(mc.player, hand, blockhitresult).isAccepted()) {
                                    return;
                                }

                                mc.player.swingHand(hand);
                            }

                            this.priv_odk();
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        this.priv_zdk();
        super.onDisable();
    }
}
