package zelesta.topka.features.module.impl.combat;

import java.util.Iterator;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.hit.BlockHitResult;
import zelesta.engine.PreLaunch;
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
import zelesta.topka.other.utils.other.StopwatchTimer;

@ModuleInfo(
    name = "Crystal Aura",
    desc = "Auto end crystals",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class CrystalAura extends Module {
    private static volatile boolean nativeModuleGate = true;
    private final InteractionSettings interactionSettings5 = new InteractionSettings(this);
    private final CrystalSettings crystalSettings = new CrystalSettings(this, this.interactionSettings5);
    private final TargetFinder targetFinder2 = new TargetFinder(this);
    private final SafetySettings safetySettings3 = new SafetySettings(this, 8.0F);
    private static final int INT_VALUE_23 = 4;
    private static final int INT_VALUE_24 = 2;
    private static final int INT_VALUE_25 = 3;
    private static final double DOUBLE_VALUE_28 = 1.0;
    private final NumberSetting range = new NumberSetting(this, "Range", 5.0F, 1.0F, 10.0F, 0.5F);
    private final NumberSetting placeDelayMs = new NumberSetting(this, "Place delay (ms)", 50.0F, 0.0F, 1000.0F, 25.0F);
    private final NumberSetting breakDelayMs = new NumberSetting(this, "Break delay (ms)", 50.0F, 0.0F, 1000.0F, 25.0F);
    private final BooleanSetting aimAtBlock = new BooleanSetting(this, "Aim at block", true);
    private final NumberSetting enemyRange = new NumberSetting(this, "Enemy range", 8.0F, 1.0F, 15.0F, 0.5F);
    private final BooleanSetting onlyObsidian = new BooleanSetting(this, "Only obsidian", false);
    private final NumberSetting minDamage = new NumberSetting(this, "Min damage", 4.0F, 1.0F, 20.0F, 0.5F);
    private final BooleanSetting facePlace = new BooleanSetting(this, "Face place", true);
    private final NumberSetting facePlaceHP = new NumberSetting(this, "Face place HP", 8.0F, 1.0F, 36.0F, 0.5F).setVisible(this.facePlace::getValue);
    private final NumberSetting facePlaceDamage = new NumberSetting(this, "Face place damage", 1.5F, 0.0F, 20.0F, 0.5F).setVisible(this.facePlace::getValue);
    private final BooleanSetting placeFromOffhand = new BooleanSetting(this, "Place from offhand", false);
    private final BooleanSetting autoObsidian = new BooleanSetting(this, "Auto obsidian", true);
    private final NumberSetting delayJitterMs = new NumberSetting(this, "Delay jitter (ms)", 0.0F, 0.0F, 150.0F, 5.0F);
    private final StopwatchTimer stopwatchTimer2 = new StopwatchTimer();
    private final StopwatchTimer stopwatchTimer3 = new StopwatchTimer();
    private BlockPos placePosition;
    private long randomJitter;
    private long randomJitter2;

    public PlayerEntity currentTarget() {
        PlayerEntity player;
        if (this.isEnabled() && mc.player != null && mc.world != null) {
            player = this.targetFinder2.find(this.enemyRange.getValue());
        } else {
            player = null;
        }

        return player;
    }

    @Subscribe
    public void update(UpdateEvent updateEvent) {
        if (nativeModuleGate && !this.safetySettings3.paused() && !AntiAnchor.get().isShielding()) {
            PlayerEntity currentTarget = this.currentTarget();
            if (currentTarget != null && !this.isAuraAboutToAttack()) {
                if (this.crystalSettings.breaking()) {
                    long time = this.stopwatchTimer3.getTime();
                    long j = this.interactionSettings5.delay(this.breakDelayMs.getValue().longValue() + this.randomJitter2);
                    if (time == j || time > j) {
                        EndCrystalEntity crystal = this.findCrystal(currentTarget);
                        if (crystal != null) {
                            if (!this.crystalSettings.attack(crystal, this.aimAtBlock.getValue())) {
                                return;
                            }

                            this.stopwatchTimer3.reset();
                            this.randomJitter2 = this.randomJitter();
                            if (this.interactionSettings5.singleAction() || crystal.isAlive()) {
                                return;
                            }
                        }
                    }
                }

                if (this.crystalSettings.placing()) {
                    long time = this.stopwatchTimer2.getTime();
                    long l = this.interactionSettings5.delay(this.placeDelayMs.getValue().longValue() + this.randomJitter);
                    if (time == l || time > l) {
                        boolean flag;
                        if (this.placeFromOffhand.getValue() && mc.player.getOffHandStack().isOf(Items.END_CRYSTAL)) {
                            flag = true;
                        } else {
                            flag = false;
                        }

                        int slot;
                        if (!flag) {
                            Item[] items = new Item[]{Items.END_CRYSTAL};
                            slot = CrystalUtil.findHotbarSlot(items);
                        } else {
                            slot = -1;
                        }

                        if (flag || slot != -1) {
                            BlockPos placePosition = this.findPlacePosition(currentTarget);
                            this.placePosition = placePosition;
                            if (placePosition != null) {
                                BlockHitResult hit = this.interactHit(placePosition);
                                if (hit != null
                                    && this.interactionSettings5.aim(hit, this.aimAtBlock.getValue())
                                    && this.placeCrystal(hit, slot, flag)) {
                                    this.onCrystalPlaced();
                                }
                            } else {
                                this.placeObsidian(currentTarget);
                            }
                        }
                    }
                }
            }
        }
    }

    public static CrystalAura get() {
        return Modules.get(CrystalAura.class);
    }

    private boolean isCrystalBase(Block block) {
        boolean flag;
        if (block != Blocks.OBSIDIAN && (this.onlyObsidian.getValue() || block != Blocks.BEDROCK)) {
            flag = false;
        } else {
            flag = true;
        }

        return flag;
    }

    private void onCrystalBroken() {
        this.onCrystalPlaced();
        this.stopwatchTimer3.reset();
        this.randomJitter2 = this.randomJitter();
        this.placePosition = null;
    }

    private double scorePosition(BlockPos placePosition, PlayerEntity currentTarget, Vec3d eyePos, double var4) {
        if (this.isCrystalBase(mc.world.getBlockState(placePosition).getBlock()) && mc.world.getBlockState(placePosition.up()).isAir()) {
            Vec3d entityPos = placePosition.toCenterPos().add(0.0, 0.5, 0.0);
            if (!(eyePos.squaredDistanceTo(entityPos) > var4)
                && this.interactionSettings5.reachable(this.interactHit(placePosition), (double)this.range.getValue().floatValue())
                && CrystalSettings.fits(placePosition)
                && this.safetySettings3.crystal(entityPos)) {
                return (double)ExplosionUtil.damage(entityPos, 6.0F, currentTarget, null);
            }
        }

        return -1.0;
    }

    private boolean placeCrystal(BlockHitResult hit, int slot, boolean var3) {
        boolean isAccepted;
        if (!var3) {
            isAccepted = CrystalUtil.place(hit, slot, true);
        } else {
            boolean isAccepted2 = mc.interactionManager.interactBlock(mc.player, Hand.OFF_HAND, hit).isAccepted();
            if (isAccepted2) {
                mc.player.swingHand(Hand.OFF_HAND);
            }

            isAccepted = isAccepted2;
        }

        return isAccepted;
    }

    private long randomJitter() {
        long delayJitterMs = this.delayJitterMs.getValue().longValue();
        long j;
        if (delayJitterMs != 0L && delayJitterMs > 0L) {
            j = ThreadLocalRandom.current().nextLong(delayJitterMs + 1L);
        } else {
            j = 0L;
        }

        return j;
    }

    private BlockHitResult interactHit(BlockPos blockPos) {
        BlockHitResult hit;
        if (!this.interactionSettings5.singleAction()) {
            hit = new BlockHitResult(blockPos.toCenterPos().add(0.0, 0.5, 0.0), Direction.UP, blockPos, false);
        } else {
            hit = this.interactionSettings5.interact(blockPos);
        }

        return hit;
    }

    private void placeObsidian(PlayerEntity player) {
        if (this.autoObsidian.getValue()) {
            Item[] items = new Item[]{Items.OBSIDIAN};
            int hotbarSlot = CrystalUtil.findHotbarSlot(items);
            if (hotbarSlot != -1) {
                BlockHitResult obsidianHit = this.findObsidianHit(player);
                if (obsidianHit != null
                    && this.interactionSettings5.aim(obsidianHit, this.aimAtBlock.getValue())
                    && CrystalUtil.place(obsidianHit, hotbarSlot, true)) {
                    this.onCrystalPlaced();
                }
            }
        }
    }

    private void onCrystalPlaced() {
        this.stopwatchTimer2.reset();
        this.randomJitter = this.randomJitter();
    }

    private EndCrystalEntity findCrystal(PlayerEntity player) {
        float f = this.requiredDamageFor(player);
        Iterator iterator = mc.world
            .getEntitiesByClass(EndCrystalEntity.class, mc.player.getBoundingBox().expand(this.crystalSettings.range()), Entity::isAlive)
            .iterator();
        Object crystal = null;
        float f1 = f;

        while (iterator.hasNext()) {
            Object crystal2 = iterator.next();
            Object crystal3;
            float f2;
            if (!this.crystalSettings.eligible((EndCrystalEntity)crystal2)) {
                crystal3 = crystal;
                f2 = f1;
            } else {
                Vec3d entityPos = ((EndCrystalEntity)crystal2).getEntityPos();
                float f3 = ExplosionUtil.damage(entityPos, 6.0F, player, null);
                if (!(f3 > f1) && f3 != f1 && f1 > f3) {
                    crystal3 = crystal;
                    f2 = f1;
                } else if (!this.safetySettings3.crystal(entityPos)) {
                    crystal3 = crystal;
                    f2 = f1;
                } else {
                    crystal3 = crystal2;
                    f2 = f3;
                }
            }

            crystal = crystal3;
            f1 = f2;
        }

        return (EndCrystalEntity)crystal;
    }

    private BlockPos findPlacePosition(PlayerEntity player) {
        float range = this.range.getValue();
        float range2 = this.range.getValue();
        Vec3d eyePos = mc.player.getEyePos();
        float f2 = this.requiredDamageFor(player);
        double d0;
        if (this.placePosition != null) {
            d0 = this.scorePosition(this.placePosition, player, eyePos, (double)(range2 * range));
        } else {
            d0 = -1.0;
        }

        BlockPos blockPos = player.getBlockPos();
        Iterator iterator = BlockPos.iterate(blockPos.add(-4, -2, -4), blockPos.add(4, 1, 4)).iterator();
        double d1 = 0.0;
        BlockPos placePosition = null;

        while (iterator.hasNext()) {
            Object blockPos2 = iterator.next();
            double d2 = this.scorePosition((BlockPos)blockPos2, player, eyePos, (double)(range2 * range));
            double d3;
            BlockPos placePosition2;
            if (!(d2 > (double)f2) && d2 != (double)f2 && (double)f2 > d2 || !(d2 > d1) && (d2 == d1 || d1 > d2)) {
                d3 = d1;
                placePosition2 = placePosition;
            } else {
                BlockPos placePosition3 = ((BlockPos)blockPos2).toImmutable();
                d3 = d2;
                placePosition2 = placePosition3;
            }

            d1 = d3;
            placePosition = placePosition2;
        }

        BlockPos placePosition2;
        if (!(d0 > (double)f2) && d0 != (double)f2 || !(d0 > d1 - 1.0) && d0 != d1 - 1.0) {
            placePosition2 = placePosition;
        } else {
            placePosition2 = this.placePosition;
        }

        return placePosition2;
    }

    private float requiredDamageFor(PlayerEntity player) {
        return ChargeDamage.requiredDamage(
            this.minDamage.getValue(), SafetySettings.health(player), this.facePlace.getValue(), this.facePlaceHP.getValue(), this.facePlaceDamage.getValue()
        );
    }

    private boolean isAuraAboutToAttack() {
        AttackAura attackAura = AttackAura.get();
        boolean flag;
        if (attackAura.isEnabled() && attackAura.canAttackIn(AttackAura.target, 3)) {
            flag = true;
        } else {
            flag = false;
        }

        return flag;
    }

    private BlockHitResult findObsidianHit(PlayerEntity player) {
        float range = this.range.getValue();
        float range2 = this.range.getValue();
        float f = this.requiredDamageFor(player);
        BlockPos blockPos = player.getBlockPos();
        Iterator iterator = BlockPos.iterate(blockPos.add(-2, -1, -2), blockPos.add(2, 0, 2)).iterator();
        double d0 = 0.0;
        BlockHitResult crosshair = null;

        while (iterator.hasNext()) {
            Object object = iterator.next();
            Vec3d entityPos = ((BlockPos)object).toCenterPos().add(0.0, 0.5, 0.0);
            double d1;
            BlockHitResult hit;
            if (!(mc.player.getEyePos().squaredDistanceTo(entityPos) > (double)(range2 * range))) {
                float f3 = ExplosionUtil.damage(entityPos, 6.0F, player, 1.0F);
                double d2 = Math.max((double)f, d0);
                if (!((double)f3 > d2) && (double)f3 != d2 && d2 > (double)f3) {
                    d1 = d0;
                    hit = crosshair;
                } else {
                    BlockPos pos = ((BlockPos)object).toImmutable();
                    if (CrystalUtil.canPlaceAt(pos) && CrystalSettings.fits(pos)) {
                        BlockHitResult crosshair2 = this.interactionSettings5.placement(pos);
                        double d3;
                        BlockHitResult hit2;
                        if (!this.interactionSettings5.reachable(crosshair2, (double)this.range.getValue().floatValue())) {
                            d3 = d0;
                            hit2 = crosshair;
                        } else if (!this.safetySettings3.crystal(entityPos)) {
                            d3 = d0;
                            hit2 = crosshair;
                        } else {
                            float f4 = ExplosionUtil.damage(entityPos, 6.0F, player, null);
                            if (!(f4 > f) && f4 != f && f > f4) {
                                d3 = d0;
                                hit2 = crosshair;
                            } else {
                                label70: {
                                    if (!((double)f4 > d0)) {
                                        if ((double)f4 == d0) {
                                            d3 = d0;
                                            hit2 = crosshair;
                                            break label70;
                                        }

                                        if (d0 > (double)f4) {
                                            d3 = d0;
                                            hit2 = crosshair;
                                            break label70;
                                        }
                                    }

                                    d3 = (double)f4;
                                    hit2 = crosshair2;
                                }
                            }
                        }

                        d1 = d3;
                        hit = hit2;
                    } else {
                        d1 = d0;
                        hit = crosshair;
                    }
                }
            } else {
                d1 = d0;
                hit = crosshair;
            }

            d0 = d1;
            crosshair = hit;
        }

        return crosshair;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.onCrystalBroken();
    }

    @Override
    public void onDisable() {
        this.onCrystalBroken();
        super.onDisable();
    }

    static {
        PreLaunch.confirmNativeTrust(CrystalAura.class);
    }
}
