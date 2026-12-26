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
    private static final int INT_VALUE_15 = 3;
    private static final long LONG_VALUE_3 = 400L;
    private final InteractionSettings interactionSettings4 = new InteractionSettings(this);
    private final SafetySettings safetySettings2 = new SafetySettings(this, 10.0F);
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
    private final CooldownTimer cooldownTimer4 = new CooldownTimer();
    private BlockPos blockPos4;
    private final Set<BlockPos> set4 = new HashSet<>();
    private final Map<BlockPos, Long> map7 = new HashMap<>();
    private final CooldownTimer cooldownTimer5 = new CooldownTimer();

    public static AutoAnchor get() {
        return Modules.get(AutoAnchor.class);
    }

    public boolean owns(BlockPos enemyAnchor) {
        return this.isEnabled() && this.set4.contains(enemyAnchor);
    }

    private AutoAnchor.Data_ia findPlacement(PlayerEntity player, int hotbarSlot) {
        AutoAnchor.Data_ia data = null;
        float f = this.requiredDamageFor(player);
        int i = (int)Math.ceil(this.interactionSettings4.reach((double)this.range.getValue().floatValue()) + 1.0);

        for (BlockPos pos : this.useExistingAnchors.getValue() ? BlockPos.iterateOutwards(mc.player.getBlockPos(), i, i, i) : this.set4) {
            if (mc.world.getBlockState(pos).isOf(Blocks.RESPAWN_ANCHOR)) {
                BlockPos pos2 = pos.toImmutable();
                BlockHitResult hit = this.interactionSettings4.interact(pos2);
                if (this.isReachable(hit) && this.isUsableAnchor(pos2, hotbarSlot)) {
                    float f1 = ExplosionUtil.damage(pos2.toCenterPos(), 5.0F, player, pos2);
                    if (!(f1 < f)) {
                        f = f1;
                        data = new AutoAnchor.Data_ia(pos2, hit, false);
                    }
                }
            }
        }

        return data;
    }

    private float requiredDamageFor(PlayerEntity player) {
        return ChargeDamage.requiredDamage(
            this.minDamage.getValue(), SafetySettings.health(player), this.facePlace.getValue(), this.facePlaceHP.getValue(), this.facePlaceDamage.getValue()
        );
    }

    private void resetState() {
        this.set4.clear();
        this.map7.clear();
        this.blockPos4 = null;
        this.cooldownTimer5.reset();
    }

    private boolean isReachable(BlockHitResult hit) {
        return this.interactionSettings4.reachable(hit, (double)this.range.getValue().floatValue());
    }

    private void placeAndDetonate(AutoAnchor.Data_ia placement, int slot, int hotbarSlot, int detonateSlot) {
        if (CrystalUtil.place(placement.hit(), slot, this.swing.getValue()) && mc.world.getBlockState(placement.pos()).isOf(Blocks.RESPAWN_ANCHOR)) {
            this.set4.add(placement.pos());
            if (!this.interactionSettings4.singleAction() && (this.interactionSettings4.instant() || this.instant.getValue())) {
                BlockHitResult hit = this.rotate.getValue() && !this.interactionSettings4.instant()
                    ? CrystalUtil.sentRaycast((double)this.range.getValue().floatValue() + 1.0)
                    : this.interactionSettings4.interact(placement.pos());
                if (hit != null
                    && hit.getType() == Type.BLOCK
                    && hit.getBlockPos().equals(placement.pos())
                    && this.isReachable(hit)) {
                    this.chargeAndDetonate(placement.pos(), hit, hotbarSlot, detonateSlot);
                }
            }
        }
    }

    private BlockHitResult crosshairAnchorHit() {
        if (mc.crosshairTarget instanceof BlockHitResult hit
            && hit.getType() == Type.BLOCK
            && mc.world.getBlockState(hit.getBlockPos()).isOf(Blocks.RESPAWN_ANCHOR)) {
            return hit;
        }

        return null;
    }

    private void chargeAndDetonate(BlockPos blockPos, BlockHitResult hit, int hotbarSlot, int detonateSlot) {
        if ((!blockPos.equals(this.blockPos4) || this.cooldownTimer4.finished((double)this.interactionSettings4.delay(this.chargeDelayMs.getValue().longValue())))
            && this.safetySettings2.anchor(blockPos)) {
            boolean isSneaking = mc.player.isSneaking();
            if (isSneaking) {
                CrystalUtil.sendSneak(false);
            }

            try {
                if (!this.interactionSettings4.singleAction()) {
                    AntiAnchor.get().shieldNow(blockPos, hit.getPos());
                }

                BlockState blockState = mc.world.getBlockState(blockPos);
                if (blockState.isOf(Blocks.RESPAWN_ANCHOR)) {
                    if ((Integer)blockState.get(RespawnAnchorBlock.CHARGES) == 0) {
                        if (hotbarSlot == -1 || !CrystalUtil.place(hit, hotbarSlot, this.swing.getValue())) {
                            return;
                        }

                        this.blockPos4 = blockPos.toImmutable();
                        this.cooldownTimer4.reset();
                        if (this.interactionSettings4.singleAction() || this.interactionSettings4.delay(this.chargeDelayMs.getValue().longValue()) > 0L) {
                            return;
                        }
                    }

                    if (CrystalUtil.place(hit, detonateSlot, this.swing.getValue())) {
                        this.map7.put(blockPos.toImmutable(), System.currentTimeMillis());
                        this.blockPos4 = null;
                        this.cooldownTimer5.reset();
                    }
                }
            } finally {
                if (isSneaking) {
                    CrystalUtil.sendSneak(true);
                }
            }
        }
    }

    private boolean isUsableAnchor(BlockPos blockPos, int hotbarSlot) {
        BlockState blockState = mc.world.getBlockState(blockPos);
        if (blockState.isOf(Blocks.RESPAWN_ANCHOR) && !this.map7.containsKey(blockPos)) {
            return blockState.get(RespawnAnchorBlock.CHARGES) == 0 && (hotbarSlot == -1 || this.mode.is("Exploder") && !this.autoCharge.getValue())
                ? false
                : this.safetySettings2.anchor(blockPos);
        } else {
            return false;
        }
    }

    private BlockHitResult findManualAnchor(int hotbarSlot) {
        Vec3d eyePos = mc.player.getEyePos();
        double d0 = this.interactionSettings4.reach((double)this.range.getValue().floatValue());
        int i = (int)Math.ceil(d0);
        BlockPos blockPos = mc.player.getBlockPos();
        BlockHitResult hit = null;
        double maxValue = Double.MAX_VALUE;

        for (BlockPos blockPos2 : BlockPos.iterate(blockPos.add(-i, -i, -i), blockPos.add(i, i, i))) {
            if (this.isUsableAnchor(blockPos2, hotbarSlot)) {
                for (Direction direction : Direction.values()) {
                    Vec3d vec = Vec3d.ofCenter(blockPos2).add(Vec3d.of(direction.getVector()).multiply(0.5));
                    double distance = eyePos.distanceTo(vec);
                    if (!(distance > d0) && !(distance >= maxValue)) {
                        Vec3d vec2 = vec.add(vec.subtract(eyePos).normalize().multiply(0.01));
                        BlockHitResult hit2 = mc.world
                            .raycast(new RaycastContext(eyePos, vec2, ShapeType.OUTLINE, FluidHandling.NONE, mc.player));
                        if (hit2.getType() == Type.BLOCK
                            && hit2.getBlockPos().equals(blockPos2)
                            && hit2.getSide() == direction) {
                            hit = hit2;
                            maxValue = distance;
                        }
                    }
                }
            }
        }

        return hit;
    }

    private AutoAnchor.Data_ia findExistingAnchor(PlayerEntity player) {
        AutoAnchor.Data_ia data = null;
        float f = this.requiredDamageFor(player);
        double d0 = ((double)this.range.getValue().floatValue() + 1.0) * ((double)this.range.getValue().floatValue() + 1.0);
        BlockPos blockPos = player.getBlockPos();

        for (BlockPos pos : BlockPos.iterate(blockPos.add(-3, -1, -3), blockPos.add(3, 2, 3))) {
            Vec3d entityPos = pos.toCenterPos();
            if (!(mc.player.getEyePos().squaredDistanceTo(entityPos) > d0) && !(ExplosionUtil.damage(entityPos, 5.0F, player, 1.0F) < f)) {
                BlockPos pos2 = pos.toImmutable();
                if (CrystalUtil.canPlaceAt(pos2)) {
                    BlockHitResult hit = this.interactionSettings4.placement(pos2);
                    if (hit != null && this.isReachable(hit)) {
                        float f1 = ExplosionUtil.damage(entityPos, 5.0F, player, pos2);
                        if (!(f1 < f) && this.safetySettings2.anchor(pos2)) {
                            f = f1;
                            data = new AutoAnchor.Data_ia(pos2, hit, true);
                        }
                    }
                }
            }
        }

        return data;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (!this.safetySettings2.paused() && !AntiAnchor.get().isShielding() && !AnchorMacro.get().busy()) {
            long now = System.currentTimeMillis();
            this.set4.removeIf(pos -> !mc.world.getBlockState(pos).isOf(Blocks.RESPAWN_ANCHOR));
            this.map7
                .entrySet()
                .removeIf(entry -> now - entry.getValue() > 400L || !mc.world.getBlockState(entry.getKey()).isOf(Blocks.RESPAWN_ANCHOR));
            if (ExplosionUtil.anchorsExplode(mc.player.getBlockPos())
                && this.cooldownTimer5.finished((double)this.interactionSettings4.delay(this.cooldown.getValue().longValue()))) {
                int hotbarSlot = CrystalUtil.findHotbarSlot(Items.GLOWSTONE);
                int detonateSlot = CrystalUtil.detonateSlot();
                if (detonateSlot != -1) {
                    if (!this.mode.is("Exploder")) {
                        PlayerEntity player = this.targetFinder.find(this.targetRange.getValue());
                        if (player != null) {
                            int hotbarSlot2 = CrystalUtil.findHotbarSlot(Items.RESPAWN_ANCHOR);
                            AutoAnchor.Data_ia placement = this.findPlacement(player, hotbarSlot);
                            if (placement == null && hotbarSlot2 != -1 && hotbarSlot != -1) {
                                placement = this.findExistingAnchor(player);
                            }

                            if (placement != null && this.interactionSettings4.aim(placement.hit(), this.rotate.getValue())) {
                                if (placement.place()) {
                                    this.placeAndDetonate(placement, hotbarSlot2, hotbarSlot, detonateSlot);
                                } else {
                                    this.chargeAndDetonate(placement.pos(), placement.hit(), hotbarSlot, detonateSlot);
                                }
                            }
                        }
                    } else {
                        BlockHitResult hit = this.interactionSettings4.legit() || !this.rotate.getValue() && !this.interactionSettings4.grim()
                            ? this.crosshairAnchorHit()
                            : this.findManualAnchor(hotbarSlot);
                        if (hit != null
                            && this.isReachable(hit)
                            && this.isUsableAnchor(hit.getBlockPos(), hotbarSlot)
                            && this.interactionSettings4.aim(hit, this.rotate.getValue())) {
                            this.chargeAndDetonate(hit.getBlockPos(), hit, hotbarSlot, detonateSlot);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.resetState();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ia(BlockPos pos, BlockHitResult hit, boolean place) {
    }
}
