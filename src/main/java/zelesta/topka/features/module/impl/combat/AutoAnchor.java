package zelesta.topka.features.module.impl.combat;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.combat.CrystalUtil;
import zelesta.topka.other.utils.combat.ExplosionUtil;
import zelesta.topka.other.utils.other.CooldownTimer;

@ModuleInfo(
    name = "Auto Anchor",
    desc = "Auto anchor combat",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class AutoAnchor extends Module {
    private static final int INT_VALUE = 3;
    private static final long LONG_VALUE = 400L;
    private final InteractionSettings interactionSettings = new InteractionSettings(this);
    private final SafetySettings safetySettings = new SafetySettings(this, 10.0F);
    private final TargetFinder targetFinder = new TargetFinder(this);
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Auto", "Exploder");
    public final NumberSetting range = new NumberSetting(this, "Range", 4.5F, 2.0F, 6.0F, 0.1F);
    public final NumberSetting targetRange = new NumberSetting(this, "Target range", 10.0F, 4.0F, 16.0F, 0.5F).setVisible(() -> this.mode.is("Auto"));
    public final NumberSetting minDamage = new NumberSetting(this, "Min damage", 6.0F, 1.0F, 36.0F, 0.5F).setVisible(() -> this.mode.is("Auto"));
    private final BooleanSetting useExistingAnchors = new BooleanSetting(this, "Use existing anchors", false).setVisible(() -> this.mode.is("Auto"));
    private final BooleanSetting facePlace = new BooleanSetting(this, "Face place", false).setVisible(() -> this.mode.is("Auto"));
    private final NumberSetting facePlaceHP = new NumberSetting(this, "Face place HP", 8.0F, 1.0F, 36.0F, 0.5F).setVisible(this.facePlace::getValue);
    private final NumberSetting facePlaceDamage = new NumberSetting(this, "Face place damage", 2.0F, 0.0F, 20.0F, 0.5F).setVisible(this.facePlace::getValue);
    public final NumberSetting cooldown = new NumberSetting(this, "Cooldown (ms)", 50.0F, 0.0F, 2000.0F, 25.0F);
    public final BooleanSetting instant = new BooleanSetting(this, "Instant detonate", true).setVisible(() -> this.mode.is("Auto"));
    public final BooleanSetting autoCharge = new BooleanSetting(this, "Auto charge", true).setVisible(() -> this.mode.is("Exploder"));
    public final BooleanSetting rotate = new BooleanSetting(this, "Rotate", true);
    public final BooleanSetting swing = new BooleanSetting(this, "Swing", true);
    private final NumberSetting chargeDelayMs = new NumberSetting(this, "Charge delay (ms)", 0.0F, 0.0F, 500.0F, 25.0F);
    private final CooldownTimer cooldownTimer = new CooldownTimer();
    private BlockPos blockPos;
    private final Set<BlockPos> set = new HashSet<>();
    private final Map<BlockPos, Long> map = new HashMap<>();
    private final CooldownTimer cooldownTimer2 = new CooldownTimer();

    public static AutoAnchor get() {
        return Modules.get(AutoAnchor.class);
    }

    public boolean owns(BlockPos var1) {
        return this.isEnabled() && this.set.contains(var1);
    }

    private AutoAnchor.Data_ia priv_qcr(PlayerEntity var1, int var2) {
        AutoAnchor.Data_ia autoanchor$data_ia = null;
        float f = this.priv_dcr(var1);
        int i = (int)Math.ceil(this.interactionSettings.reach((double)this.range.getValue().floatValue()) + 1.0);

        for (BlockPos blockpos : this.useExistingAnchors.getValue() ? BlockPos.iterateOutwards(mc.player.getBlockPos(), i, i, i) : this.set) {
            if (mc.world.getBlockState(blockpos).isOf(Blocks.RESPAWN_ANCHOR)) {
                BlockPos blockpos1 = blockpos.toImmutable();
                BlockHitResult blockhitresult = this.interactionSettings.interact(blockpos1);
                if (this.priv_xcr(blockhitresult) && this.priv_jcr(blockpos1, var2)) {
                    float f1 = ExplosionUtil.damage(blockpos1.toCenterPos(), 5.0F, var1, blockpos1);
                    if (!(f1 < f)) {
                        f = f1;
                        autoanchor$data_ia = new AutoAnchor.Data_ia(blockpos1, blockhitresult, false);
                    }
                }
            }
        }

        return autoanchor$data_ia;
    }

    private float priv_dcr(PlayerEntity var1) {
        return ChargeDamage.requiredDamage(
            this.minDamage.getValue(), SafetySettings.health(var1), this.facePlace.getValue(), this.facePlaceHP.getValue(), this.facePlaceDamage.getValue()
        );
    }

    private void priv_ccr() {
        this.set.clear();
        this.map.clear();
        this.blockPos = null;
        this.cooldownTimer2.reset();
    }

    private boolean priv_xcr(BlockHitResult var1) {
        return this.interactionSettings.reachable(var1, (double)this.range.getValue().floatValue());
    }

    private void priv_zcr(AutoAnchor.Data_ia var1, int var2, int var3, int var4) {
        if (CrystalUtil.place(var1.hit(), var2, this.swing.getValue()) && mc.world.getBlockState(var1.pos()).isOf(Blocks.RESPAWN_ANCHOR)) {
            this.set.add(var1.pos());
            if (!this.interactionSettings.singleAction() && (this.interactionSettings.instant() || this.instant.getValue())) {
                BlockHitResult blockhitresult = this.rotate.getValue() && !this.interactionSettings.instant()
                    ? CrystalUtil.sentRaycast((double)this.range.getValue().floatValue() + 1.0)
                    : this.interactionSettings.interact(var1.pos());
                if (blockhitresult != null
                    && blockhitresult.getType() == Type.BLOCK
                    && blockhitresult.getBlockPos().equals(var1.pos())
                    && this.priv_xcr(blockhitresult)) {
                    this.priv_scr(var1.pos(), blockhitresult, var3, var4);
                }
            }
        }
    }

    private BlockHitResult priv_hcr() {
        if (mc.crosshairTarget instanceof BlockHitResult blockhitresult
            && blockhitresult.getType() == Type.BLOCK
            && mc.world.getBlockState(blockhitresult.getBlockPos()).isOf(Blocks.RESPAWN_ANCHOR)) {
            return blockhitresult;
        }

        return null;
    }

    private void priv_scr(BlockPos var1, BlockHitResult var2, int var3, int var4) {
        if ((!var1.equals(this.blockPos) || this.cooldownTimer.finished((double)this.interactionSettings.delay(this.chargeDelayMs.getValue().longValue())))
            && this.safetySettings.anchor(var1)) {
            boolean flag = mc.player.isSneaking();
            if (flag) {
                CrystalUtil.sendSneak(false);
            }

            try {
                if (!this.interactionSettings.singleAction()) {
                    AntiAnchor.get().shieldNow(var1, var2.getPos());
                }

                BlockState blockstate = mc.world.getBlockState(var1);
                if (blockstate.isOf(Blocks.RESPAWN_ANCHOR)) {
                    if ((Integer)blockstate.get(RespawnAnchorBlock.CHARGES) == 0) {
                        if (var3 == -1 || !CrystalUtil.place(var2, var3, this.swing.getValue())) {
                            return;
                        }

                        this.blockPos = var1.toImmutable();
                        this.cooldownTimer.reset();
                        if (this.interactionSettings.singleAction() || this.interactionSettings.delay(this.chargeDelayMs.getValue().longValue()) > 0L) {
                            return;
                        }
                    }

                    if (CrystalUtil.place(var2, var4, this.swing.getValue())) {
                        this.map.put(var1.toImmutable(), System.currentTimeMillis());
                        this.blockPos = null;
                        this.cooldownTimer2.reset();
                    }
                }
            } finally {
                if (flag) {
                    CrystalUtil.sendSneak(true);
                }
            }
        }
    }

    private boolean priv_jcr(BlockPos var1, int var2) {
        BlockState blockstate = mc.world.getBlockState(var1);
        if (blockstate.isOf(Blocks.RESPAWN_ANCHOR) && !this.map.containsKey(var1)) {
            return blockstate.get(RespawnAnchorBlock.CHARGES) == 0 && (var2 == -1 || this.mode.is("Exploder") && !this.autoCharge.getValue())
                ? false
                : this.safetySettings.anchor(var1);
        } else {
            return false;
        }
    }

    private BlockHitResult priv_kcr(int var1) {
        Vec3d vec3d = mc.player.getEyePos();
        double d0 = this.interactionSettings.reach((double)this.range.getValue().floatValue());
        int i = (int)Math.ceil(d0);
        BlockPos blockpos = mc.player.getBlockPos();
        BlockHitResult blockhitresult = null;
        double d1 = Double.MAX_VALUE;

        for (BlockPos blockpos1 : BlockPos.iterate(blockpos.add(-i, -i, -i), blockpos.add(i, i, i))) {
            if (this.priv_jcr(blockpos1, var1)) {
                for (Direction direction : Direction.values()) {
                    Vec3d vec3d1 = Vec3d.ofCenter(blockpos1).add(Vec3d.of(direction.getVector()).multiply(0.5));
                    double d2 = vec3d.distanceTo(vec3d1);
                    if (!(d2 > d0) && !(d2 >= d1)) {
                        Vec3d vec3d2 = vec3d1.add(vec3d1.subtract(vec3d).normalize().multiply(0.01));
                        BlockHitResult blockhitresult1 = mc.world
                            .raycast(new RaycastContext(vec3d, vec3d2, ShapeType.OUTLINE, FluidHandling.NONE, mc.player));
                        if (blockhitresult1.getType() == Type.BLOCK
                            && blockhitresult1.getBlockPos().equals(blockpos1)
                            && blockhitresult1.getSide() == direction) {
                            blockhitresult = blockhitresult1;
                            d1 = d2;
                        }
                    }
                }
            }
        }

        return blockhitresult;
    }

    private AutoAnchor.Data_ia priv_rcr(PlayerEntity var1) {
        AutoAnchor.Data_ia autoanchor$data_ia = null;
        float f = this.priv_dcr(var1);
        double d0 = ((double)this.range.getValue().floatValue() + 1.0) * ((double)this.range.getValue().floatValue() + 1.0);
        BlockPos blockpos = var1.getBlockPos();

        for (BlockPos blockpos1 : BlockPos.iterate(blockpos.add(-3, -1, -3), blockpos.add(3, 2, 3))) {
            Vec3d vec3d = blockpos1.toCenterPos();
            if (!(mc.player.getEyePos().squaredDistanceTo(vec3d) > d0) && !(ExplosionUtil.damage(vec3d, 5.0F, var1, 1.0F) < f)) {
                BlockPos blockpos2 = blockpos1.toImmutable();
                if (CrystalUtil.canPlaceAt(blockpos2)) {
                    BlockHitResult blockhitresult = this.interactionSettings.placement(blockpos2);
                    if (blockhitresult != null && this.priv_xcr(blockhitresult)) {
                        float f1 = ExplosionUtil.damage(vec3d, 5.0F, var1, blockpos2);
                        if (!(f1 < f) && this.safetySettings.anchor(blockpos2)) {
                            f = f1;
                            autoanchor$data_ia = new AutoAnchor.Data_ia(blockpos2, blockhitresult, true);
                        }
                    }
                }
            }
        }

        return autoanchor$data_ia;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_ccr();
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (!this.safetySettings.paused() && !AntiAnchor.get().isShielding() && !AnchorMacro.get().busy()) {
            long i = System.currentTimeMillis();
            this.set.removeIf(var0 -> !mc.world.getBlockState(var0).isOf(Blocks.RESPAWN_ANCHOR));
            this.map
                .entrySet()
                .removeIf(var2x -> i - var2x.getValue() > 400L || !mc.world.getBlockState(var2x.getKey()).isOf(Blocks.RESPAWN_ANCHOR));
            if (ExplosionUtil.anchorsExplode(mc.player.getBlockPos())
                && this.cooldownTimer2.finished((double)this.interactionSettings.delay(this.cooldown.getValue().longValue()))) {
                int j = CrystalUtil.findHotbarSlot(Items.GLOWSTONE);
                int k = CrystalUtil.detonateSlot();
                if (k != -1) {
                    if (!this.mode.is("Exploder")) {
                        PlayerEntity playerentity = this.targetFinder.find(this.targetRange.getValue());
                        if (playerentity != null) {
                            int l = CrystalUtil.findHotbarSlot(Items.RESPAWN_ANCHOR);
                            AutoAnchor.Data_ia autoanchor$data_ia = this.priv_qcr(playerentity, j);
                            if (autoanchor$data_ia == null && l != -1 && j != -1) {
                                autoanchor$data_ia = this.priv_rcr(playerentity);
                            }

                            if (autoanchor$data_ia != null && this.interactionSettings.aim(autoanchor$data_ia.hit(), this.rotate.getValue())) {
                                if (autoanchor$data_ia.place()) {
                                    this.priv_zcr(autoanchor$data_ia, l, j, k);
                                } else {
                                    this.priv_scr(autoanchor$data_ia.pos(), autoanchor$data_ia.hit(), j, k);
                                }
                            }
                        }
                    } else {
                        BlockHitResult blockhitresult = this.interactionSettings.legit() || !this.rotate.getValue() && !this.interactionSettings.grim()
                            ? this.priv_hcr()
                            : this.priv_kcr(j);
                        if (blockhitresult != null
                            && this.priv_xcr(blockhitresult)
                            && this.priv_jcr(blockhitresult.getBlockPos(), j)
                            && this.interactionSettings.aim(blockhitresult, this.rotate.getValue())) {
                            this.priv_scr(blockhitresult.getBlockPos(), blockhitresult, j, k);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_ccr();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ia(BlockPos pos, BlockHitResult hit, boolean place) {
    }
}
