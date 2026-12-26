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
    private AnchorMacro.Mode_kf modeKf;
    private BlockPos blockPos;
    private BlockHitResult blockHitResult;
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
        return this.isEnabled() && this.modeKf != null;
    }

    public boolean isShieldingAnchor(BlockPos var1) {
        return this.isEnabled() && this.shield.getValue() && var1.equals(this.blockPos);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_vdl();
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        this.flag = false;
        if (!this.safetySettings.paused()
            && ExplosionUtil.anchorsExplode(mc.player.getBlockPos())
            && (!this.holdRMB.getValue() || mc.options.useKey.isPressed())) {
            if (this.modeKf != null || this.priv_rdl()) {
                if (mc.world.getBlockState(this.blockPos).getBlock() instanceof RespawnAnchorBlock
                    && !this.cooldownTimer2.finished(2000.0)
                    && !(mc.player.getEyePos().distanceTo(this.blockHitResult.getPos()) > 4.5)) {
                    if (this.interactionSettings.legit()) {
                        this.blockHitResult = this.interactionSettings.interact(this.blockPos);
                        if (this.blockHitResult == null) {
                            this.priv_vdl();
                            return;
                        }
                    }

                    for (int i = 0; i < 10 && this.modeKf != null; i++) {
                        long j = this.switchDelay.getValue().longValue() * 50L;
                        if (this.modeKf == AnchorMacro.Mode_kf.DETONATE) {
                            j += this.extraDetonateDelayMs.getValue().longValue();
                        }

                        if (!this.cooldownTimer.finished((double)this.interactionSettings.delay(j))) {
                            return;
                        }

                        if (!this.priv_zdl() || this.interactionSettings.singleAction()) {
                            return;
                        }
                    }

                    return;
                }

                this.priv_vdl();
            }
        } else {
            this.priv_vdl();
        }
    }

    private int priv_edl() {
        int i = mc.player.getInventory().getSelectedSlot();
        return mc.player.getInventory().getStack(i).isOf(Items.GLOWSTONE) ? i : CrystalUtil.findHotbarSlot(Items.GLOWSTONE);
    }

    private void priv_odl(String var1) {
        if (this.cooldownTimer3.every(5000.0)) {
            Notifications.send(var1, Notifications.Mode_nr.WARNING, 3000L);
        }
    }

    private boolean priv_idl() {
        if (CrystalUtil.sentLookHits(this.blockPos)) {
            return true;
        } else if (this.flag) {
            return false;
        } else {
            this.flag = true;
            return CrystalUtil.aimInTick(this.blockHitResult);
        }
    }

    private boolean priv_udl(int var1) {
        BlockHitResult blockhitresult = this.interactionSettings.grim() ? this.interactionSettings.interact(this.blockPos) : this.blockHitResult;
        if (!this.interactionSettings.reachable(blockhitresult, 4.5)) {
            return false;
        } else {
            if (this.interactionSettings.custom()) {
                if (this.rotate.getValue() && !this.priv_idl()) {
                    return false;
                }
            } else if (!this.interactionSettings.aim(blockhitresult, this.rotate.getValue())) {
                return false;
            }

            int i = mc.player.getInventory().getSelectedSlot();
            boolean flagx = var1 != i;

            boolean flag2x;
            try {
                if (flagx) {
                    mc.player.getInventory().setSelectedSlot(var1);
                    mc.interactionManager.syncSelectedSlot();
                }

                boolean flag1 = mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, blockhitresult).isAccepted();
                if (flag1 && this.swing.getValue()) {
                    mc.player.swingHand(Hand.MAIN_HAND);
                }

                flag2x = flag1;
            } finally {
                if (flagx && this.silent.getValue()) {
                    mc.player.getInventory().setSelectedSlot(i);
                    mc.interactionManager.syncSelectedSlot();
                }
            }

            return flag2x;
        }
    }

    private void priv_vdl() {
        this.modeKf = null;
        this.blockPos = null;
        this.blockHitResult = null;
        this.intValue = 0;
    }

    private boolean priv_rdl() {
        if (!this.interactionSettings.legit() && CrystalUtil.placementRotating()) {
            return false;
        } else {
            if (!(mc.crosshairTarget instanceof BlockHitResult blockhitresult) || blockhitresult.getType() != Type.BLOCK) {
                return false;
            }

            if (!(mc.world.getBlockState(blockhitresult.getBlockPos()).getBlock() instanceof RespawnAnchorBlock)) {
                return false;
            } else if (!this.autoDetonate.getValue()
                && !ChargeDamage.canCharge(
                    (Integer)mc.world.getBlockState(blockhitresult.getBlockPos()).get(RespawnAnchorBlock.CHARGES),
                    this.detonateAt.getValue().intValue()
                )) {
                return false;
            } else {
                this.blockPos = blockhitresult.getBlockPos().toImmutable();
                this.blockHitResult = blockhitresult;
                this.modeKf = this.shield.getValue() && !this.interactionSettings.legit() ? AnchorMacro.Mode_kf.SHIELD : AnchorMacro.Mode_kf.CHARGE;
                this.intValue = 0;
                this.cooldownTimer.setMs(4611686018427387903L);
                this.cooldownTimer2.reset();
                return true;
            }
        }
    }

    private boolean priv_zdl() {
        if (this.modeKf == AnchorMacro.Mode_kf.SHIELD) {
            this.flag2 = false;
            boolean flag1 = this.priv_xdl();
            if (this.flag2) {
                return false;
            } else {
                if (flag1 && this.intValue < this.shieldBlocks.getValue().intValue()) {
                    this.priv_sdl(AnchorMacro.Mode_kf.SHIELD);
                } else {
                    this.priv_sdl(AnchorMacro.Mode_kf.CHARGE);
                }

                return true;
            }
        } else {
            BlockState blockstate = mc.world.getBlockState(this.blockPos);
            if (blockstate.getBlock() instanceof RespawnAnchorBlock && this.safetySettings.anchor(this.blockPos)) {
                int i = (Integer)blockstate.get(RespawnAnchorBlock.CHARGES);
                int j = this.detonateAt.getValue().intValue();
                boolean flagx = ChargeDamage.canCharge(i, j);
                if (flagx && this.modeKf == AnchorMacro.Mode_kf.DETONATE) {
                    this.priv_vdl();
                    return false;
                } else if (!flagx && !this.autoDetonate.getValue()) {
                    this.priv_vdl();
                    return false;
                } else if (!flagx && this.modeKf == AnchorMacro.Mode_kf.CHARGE) {
                    this.priv_sdl(AnchorMacro.Mode_kf.DETONATE);
                    return true;
                } else {
                    int k = flagx ? this.priv_edl() : CrystalUtil.detonateSlot();
                    if (k == -1) {
                        this.priv_odl(flagx ? "No glowstone in hotbar" : "No free hotbar slot to detonate with");
                        this.priv_vdl();
                        return false;
                    } else if (!this.priv_udl(k)) {
                        return false;
                    } else if (!flagx) {
                        this.priv_vdl();
                        return false;
                    } else {
                        this.priv_sdl(ChargeDamage.canCharge(i + 1, j) ? AnchorMacro.Mode_kf.CHARGE : AnchorMacro.Mode_kf.DETONATE);
                        return true;
                    }
                }
            } else {
                this.priv_vdl();
                return false;
            }
        }
    }

    private boolean priv_xdl() {
        float f = ExplosionUtil.damage(this.blockPos.toCenterPos(), 5.0F, mc.player, this.blockPos);
        if (f < 1.0F) {
            return false;
        } else {
            int i = this.priv_edl();
            if (i == -1) {
                return false;
            } else {
                Vec3d vec3d = mc.player.getEyePos();
                Vec3d vec3d1 = this.blockHitResult.getPos();
                BlockHitResult blockhitresult = CrystalUtil.blastShieldHit(this.blockPos, var2x -> new Box(var2x).raycast(vec3d, vec3d1).isEmpty());
                if (blockhitresult == null) {
                    return false;
                } else {
                    if (this.interactionSettings.grim()) {
                        if (!this.interactionSettings.reachable(blockhitresult, 4.5)) {
                            return false;
                        }

                        if (!this.interactionSettings.aim(blockhitresult, true)) {
                            this.flag2 = true;
                            return false;
                        }
                    } else if (this.rotate.getValue() && !this.interactionSettings.instant()) {
                        if (this.flag) {
                            return false;
                        }

                        this.flag = true;
                        if (!CrystalUtil.aimInTick(blockhitresult)) {
                            return false;
                        }
                    }

                    if (!CrystalUtil.place(blockhitresult, i, this.swing.getValue())) {
                        return false;
                    } else {
                        this.intValue++;
                        return true;
                    }
                }
            }
        }
    }

    private void priv_sdl(AnchorMacro.Mode_kf var1) {
        this.modeKf = var1;
        this.cooldownTimer.reset();
        this.cooldownTimer2.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_vdl();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.priv_vdl();
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_kf {
        SHIELD,
        CHARGE,
        DETONATE;
    }
}
