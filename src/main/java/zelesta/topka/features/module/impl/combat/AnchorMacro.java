package zelesta.topka.features.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.util.hit.HitResult.Type;
import zelesta.hud.notify.Notifications;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.combat.CrystalUtil;
import zelesta.topka.other.utils.combat.ExplosionUtil;
import zelesta.topka.other.utils.other.CooldownTimer;

@ModuleInfo(
    name = "Anchor Macro",
    desc = "Auto anchor combo",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class AnchorMacro extends Module {
    private final InteractionSettings interactionSettings = new InteractionSettings(this);
    private final SafetySettings safetySettings = new SafetySettings(this, 12.0F);
    private final BooleanSetting holdRMB = new BooleanSetting(this, "Hold RMB", false);
    private final BooleanSetting autoDetonate = new BooleanSetting(this, "Auto detonate", true);
    private final NumberSetting extraDetonateDelayMs = new NumberSetting(this, "Extra detonate delay (ms)", 0.0F, 0.0F, 500.0F, 25.0F)
        .setVisible(this.autoDetonate::getValue);
    public final NumberSetting switchDelay = new NumberSetting(this, "Switch delay", 2.0F, 0.0F, 10.0F, 1.0F);
    public final NumberSetting detonateAt = new NumberSetting(this, "Detonate at charges", 4.0F, 1.0F, 4.0F, 1.0F);
    public final BooleanSetting shield = new BooleanSetting(this, "Glowstone shield", true);
    public final NumberSetting shieldBlocks = new NumberSetting(this, "Shield blocks", 1.0F, 1.0F, 4.0F, 1.0F).setVisible(this.shield::getValue);
    public final BooleanSetting rotate = new BooleanSetting(this, "Rotate", true);
    public final BooleanSetting swing = new BooleanSetting(this, "Swing", true);
    public final BooleanSetting silent = new BooleanSetting(this, "Silent swap", true);
    private static final float FLOAT_VALUE = 4.5F;
    private static final float FLOAT_VALUE_2 = 1.0F;
    private static final long LONG_VALUE = 2000L;
    private AnchorMacro.Mode_kf stage;
    private BlockPos blockPos;
    private BlockHitResult shieldHit;
    private int intValue;
    private boolean flag;
    private boolean flag2;
    private final CooldownTimer cooldownTimer = new CooldownTimer();
    private final CooldownTimer cooldownTimer2 = new CooldownTimer();
    private final CooldownTimer cooldownTimer3 = new CooldownTimer();

    public static AnchorMacro get() {
        return Modules.get(AnchorMacro.class);
    }

    public boolean busy() {
        return this.isEnabled() && this.stage != null;
    }

    public boolean isShieldingAnchor(BlockPos enemyAnchor) {
        return this.isEnabled() && this.shield.getValue() && enemyAnchor.equals(this.blockPos);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        this.flag = false;
        if (!this.safetySettings.paused()
            && ExplosionUtil.anchorsExplode(mc.player.getBlockPos())
            && (!this.holdRMB.getValue() || mc.options.useKey.isPressed())) {
            if (this.stage != null || this.begin()) {
                if (mc.world.getBlockState(this.blockPos).getBlock() instanceof RespawnAnchorBlock
                    && !this.cooldownTimer2.finished(2000.0)
                    && !(mc.player.getEyePos().distanceTo(this.shieldHit.getPos()) > 4.5)) {
                    if (this.interactionSettings.legit()) {
                        this.shieldHit = this.interactionSettings.interact(this.blockPos);
                        if (this.shieldHit == null) {
                            this.resetState();
                            return;
                        }
                    }

                    for (int i = 0; i < 10 && this.stage != null; i++) {
                        long shieldDelayMs = this.switchDelay.getValue().longValue() * 50L;
                        if (this.stage == AnchorMacro.Mode_kf.DETONATE) {
                            shieldDelayMs += this.extraDetonateDelayMs.getValue().longValue();
                        }

                        if (!this.cooldownTimer.finished((double)this.interactionSettings.delay(shieldDelayMs))) {
                            return;
                        }

                        if (!this.tickStage() || this.interactionSettings.singleAction()) {
                            return;
                        }
                    }

                    return;
                }

                this.resetState();
            }
        } else {
            this.resetState();
        }
    }

    private int findShieldSlot() {
        int selectedSlot = mc.player.getInventory().getSelectedSlot();
        return mc.player.getInventory().getStack(selectedSlot).isOf(Items.GLOWSTONE) ? selectedSlot : CrystalUtil.findHotbarSlot(Items.GLOWSTONE);
    }

    private void warn(String text) {
        if (this.cooldownTimer3.every(5000.0)) {
            Notifications.send(text, Notifications.Mode_nr.WARNING, 3000L);
        }
    }

    private boolean aimAtAnchor() {
        if (CrystalUtil.sentLookHits(this.blockPos)) {
            return true;
        } else if (this.flag) {
            return false;
        } else {
            this.flag = true;
            return CrystalUtil.aimInTick(this.shieldHit);
        }
    }

    private boolean placeShield(int var1) {
        BlockHitResult crosshair = this.interactionSettings.grim() ? this.interactionSettings.interact(this.blockPos) : this.shieldHit;
        if (!this.interactionSettings.reachable(crosshair, 4.5)) {
            return false;
        } else {
            if (this.interactionSettings.custom()) {
                if (this.rotate.getValue() && !this.aimAtAnchor()) {
                    return false;
                }
            } else if (!this.interactionSettings.aim(crosshair, this.rotate.getValue())) {
                return false;
            }

            int selectedSlot = mc.player.getInventory().getSelectedSlot();
            boolean flagx = var1 != selectedSlot;

            boolean isAccepted;
            try {
                if (flagx) {
                    mc.player.getInventory().setSelectedSlot(var1);
                    mc.interactionManager.syncSelectedSlot();
                }

                boolean isAccepted2 = mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, crosshair).isAccepted();
                if (isAccepted2 && this.swing.getValue()) {
                    mc.player.swingHand(Hand.MAIN_HAND);
                }

                isAccepted = isAccepted2;
            } finally {
                if (flagx && this.silent.getValue()) {
                    mc.player.getInventory().setSelectedSlot(selectedSlot);
                    mc.interactionManager.syncSelectedSlot();
                }
            }

            return isAccepted;
        }
    }

    private void resetState() {
        this.stage = null;
        this.blockPos = null;
        this.shieldHit = null;
        this.intValue = 0;
    }

    private boolean begin() {
        if (!this.interactionSettings.legit() && CrystalUtil.placementRotating()) {
            return false;
        } else {
            if (!(mc.crosshairTarget instanceof BlockHitResult hit) || hit.getType() != Type.BLOCK) {
                return false;
            }

            if (!(mc.world.getBlockState(hit.getBlockPos()).getBlock() instanceof RespawnAnchorBlock)) {
                return false;
            } else if (!this.autoDetonate.getValue()
                && !ChargeDamage.canCharge(
                    (Integer)mc.world.getBlockState(hit.getBlockPos()).get(RespawnAnchorBlock.CHARGES),
                    this.detonateAt.getValue().intValue()
                )) {
                return false;
            } else {
                this.blockPos = hit.getBlockPos().toImmutable();
                this.shieldHit = hit;
                this.stage = this.shield.getValue() && !this.interactionSettings.legit() ? AnchorMacro.Mode_kf.SHIELD : AnchorMacro.Mode_kf.CHARGE;
                this.intValue = 0;
                this.cooldownTimer.setMs(4611686018427387903L);
                this.cooldownTimer2.reset();
                return true;
            }
        }
    }

    private boolean tickStage() {
        if (this.stage == AnchorMacro.Mode_kf.SHIELD) {
            this.flag2 = false;
            boolean needsShield = this.needsShield();
            if (this.flag2) {
                return false;
            } else {
                if (needsShield && this.intValue < this.shieldBlocks.getValue().intValue()) {
                    this.setStage(AnchorMacro.Mode_kf.SHIELD);
                } else {
                    this.setStage(AnchorMacro.Mode_kf.CHARGE);
                }

                return true;
            }
        } else {
            BlockState blockState = mc.world.getBlockState(this.blockPos);
            if (blockState.getBlock() instanceof RespawnAnchorBlock && this.safetySettings.anchor(this.blockPos)) {
                int i = (Integer)blockState.get(RespawnAnchorBlock.CHARGES);
                int detonateAt = this.detonateAt.getValue().intValue();
                boolean canCharge = ChargeDamage.canCharge(i, detonateAt);
                if (canCharge && this.stage == AnchorMacro.Mode_kf.DETONATE) {
                    this.resetState();
                    return false;
                } else if (!canCharge && !this.autoDetonate.getValue()) {
                    this.resetState();
                    return false;
                } else if (!canCharge && this.stage == AnchorMacro.Mode_kf.CHARGE) {
                    this.setStage(AnchorMacro.Mode_kf.DETONATE);
                    return true;
                } else {
                    int k = canCharge ? this.findShieldSlot() : CrystalUtil.detonateSlot();
                    if (k == -1) {
                        this.warn(canCharge ? "No glowstone in hotbar" : "No free hotbar slot to detonate with");
                        this.resetState();
                        return false;
                    } else if (!this.placeShield(k)) {
                        return false;
                    } else if (!canCharge) {
                        this.resetState();
                        return false;
                    } else {
                        this.setStage(ChargeDamage.canCharge(i + 1, detonateAt) ? AnchorMacro.Mode_kf.CHARGE : AnchorMacro.Mode_kf.DETONATE);
                        return true;
                    }
                }
            } else {
                this.resetState();
                return false;
            }
        }
    }

    private boolean needsShield() {
        float f = ExplosionUtil.damage(this.blockPos.toCenterPos(), 5.0F, mc.player, this.blockPos);
        if (f < 1.0F) {
            return false;
        } else {
            int shieldSlot = this.findShieldSlot();
            if (shieldSlot == -1) {
                return false;
            } else {
                Vec3d eyePos = mc.player.getEyePos();
                Vec3d pos = this.shieldHit.getPos();
                BlockHitResult hit = CrystalUtil.blastShieldHit(this.blockPos, pos2 -> new Box(pos2).raycast(eyePos, pos).isEmpty());
                if (hit == null) {
                    return false;
                } else {
                    if (this.interactionSettings.grim()) {
                        if (!this.interactionSettings.reachable(hit, 4.5)) {
                            return false;
                        }

                        if (!this.interactionSettings.aim(hit, true)) {
                            this.flag2 = true;
                            return false;
                        }
                    } else if (this.rotate.getValue() && !this.interactionSettings.instant()) {
                        if (this.flag) {
                            return false;
                        }

                        this.flag = true;
                        if (!CrystalUtil.aimInTick(hit)) {
                            return false;
                        }
                    }

                    if (!CrystalUtil.place(hit, shieldSlot, this.swing.getValue())) {
                        return false;
                    } else {
                        this.intValue++;
                        return true;
                    }
                }
            }
        }
    }

    private void setStage(AnchorMacro.Mode_kf stage) {
        this.stage = stage;
        this.cooldownTimer.reset();
        this.cooldownTimer2.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.resetState();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.resetState();
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_kf {
        SHIELD,
        CHARGE,
        DETONATE;
    }
}
