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
    private final InteractionSettings interactionSettings = new InteractionSettings(this);
    private final CrystalSettings crystalSettings = new CrystalSettings(this, this.interactionSettings);
    private final TargetFinder targetFinder = new TargetFinder(this);
    private final SafetySettings safetySettings = new SafetySettings(this, 8.0F);
    private static final int INT_VALUE = 4;
    private static final int INT_VALUE_2 = 2;
    private static final int INT_VALUE_3 = 3;
    private static final double DOUBLE_VALUE = 1.0;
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
    private final StopwatchTimer stopwatchTimer = new StopwatchTimer();
    private final StopwatchTimer stopwatchTimer2 = new StopwatchTimer();
    private BlockPos blockPos;
    private long longValue;
    private long longValue2;

    public PlayerEntity currentTarget() {
        PlayerEntity playerentity;
        if (this.isEnabled() && mc.player != null && mc.world != null) {
            playerentity = this.targetFinder.find(this.enemyRange.getValue());
        } else {
            playerentity = null;
        }

        return playerentity;
    }

    @Subscribe
    public void update(UpdateEvent var1) {
        if (nativeModuleGate && !this.safetySettings.paused() && !AntiAnchor.get().isShielding()) {
            PlayerEntity playerentity = this.currentTarget();
            if (playerentity != null && !this.priv_jdj()) {
                if (this.crystalSettings.breaking()) {
                    long i = this.stopwatchTimer2.getTime();
                    long j = this.interactionSettings.delay(this.breakDelayMs.getValue().longValue() + this.longValue2);
                    if (i == j || i > j) {
                        EndCrystalEntity endcrystalentity = this.priv_qdj(playerentity);
                        if (endcrystalentity != null) {
                            if (!this.crystalSettings.attack(endcrystalentity, this.aimAtBlock.getValue())) {
                                return;
                            }

                            this.stopwatchTimer2.reset();
                            this.longValue2 = this.priv_kdj();
                            if (this.interactionSettings.singleAction() || endcrystalentity.isAlive()) {
                                return;
                            }
                        }
                    }
                }

                if (this.crystalSettings.placing()) {
                    long k = this.stopwatchTimer.getTime();
                    long l = this.interactionSettings.delay(this.placeDelayMs.getValue().longValue() + this.longValue);
                    if (k == l || k > l) {
                        boolean flag;
                        if (this.placeFromOffhand.getValue() && mc.player.getOffHandStack().isOf(Items.END_CRYSTAL)) {
                            flag = true;
                        } else {
                            flag = false;
                        }

                        int i1;
                        if (!flag) {
                            Item[] aitem = new Item[]{Items.END_CRYSTAL};
                            i1 = CrystalUtil.findHotbarSlot(aitem);
                        } else {
                            i1 = -1;
                        }

                        if (flag || i1 != -1) {
                            BlockPos blockpos = this.priv_rdj(playerentity);
                            this.blockPos = blockpos;
                            if (blockpos != null) {
                                BlockHitResult blockhitresult = this.priv_tdj(blockpos);
                                if (blockhitresult != null
                                    && this.interactionSettings.aim(blockhitresult, this.aimAtBlock.getValue())
                                    && this.priv_ddj(blockhitresult, i1, flag)) {
                                    this.priv_cdj();
                                }
                            } else {
                                this.priv_hdj(playerentity);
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

    private boolean priv_xdj(Block var1) {
        boolean flag;
        if (var1 != Blocks.OBSIDIAN && (this.onlyObsidian.getValue() || var1 != Blocks.BEDROCK)) {
            flag = false;
        } else {
            flag = true;
        }

        return flag;
    }

    private void priv_idj() {
        this.priv_cdj();
        this.stopwatchTimer2.reset();
        this.longValue2 = this.priv_kdj();
        this.blockPos = null;
    }

    private double priv_zdj(BlockPos var1, PlayerEntity var2, Vec3d var3, double var4) {
        if (this.priv_xdj(mc.world.getBlockState(var1).getBlock()) && mc.world.getBlockState(var1.up()).isAir()) {
            Vec3d vec3d = var1.toCenterPos().add(0.0, 0.5, 0.0);
            if (!(var3.squaredDistanceTo(vec3d) > var4)
                && this.interactionSettings.reachable(this.priv_tdj(var1), (double)this.range.getValue().floatValue())
                && CrystalSettings.fits(var1)
                && this.safetySettings.crystal(vec3d)) {
                return (double)ExplosionUtil.damage(vec3d, 6.0F, var2, null);
            }
        }

        return -1.0;
    }

    private boolean priv_ddj(BlockHitResult var1, int var2, boolean var3) {
        boolean flag;
        if (!var3) {
            flag = CrystalUtil.place(var1, var2, true);
        } else {
            boolean flag1 = mc.interactionManager.interactBlock(mc.player, Hand.OFF_HAND, var1).isAccepted();
            if (flag1) {
                mc.player.swingHand(Hand.OFF_HAND);
            }

            flag = flag1;
        }

        return flag;
    }

    private long priv_kdj() {
        long i = this.delayJitterMs.getValue().longValue();
        long j;
        if (i != 0L && i > 0L) {
            j = ThreadLocalRandom.current().nextLong(i + 1L);
        } else {
            j = 0L;
        }

        return j;
    }

    private BlockHitResult priv_tdj(BlockPos var1) {
        BlockHitResult blockhitresult;
        if (!this.interactionSettings.singleAction()) {
            blockhitresult = new BlockHitResult(var1.toCenterPos().add(0.0, 0.5, 0.0), Direction.UP, var1, false);
        } else {
            blockhitresult = this.interactionSettings.interact(var1);
        }

        return blockhitresult;
    }

    private void priv_hdj(PlayerEntity var1) {
        if (this.autoObsidian.getValue()) {
            Item[] aitem = new Item[]{Items.OBSIDIAN};
            int i = CrystalUtil.findHotbarSlot(aitem);
            if (i != -1) {
                BlockHitResult blockhitresult = this.priv_sdj(var1);
                if (blockhitresult != null
                    && this.interactionSettings.aim(blockhitresult, this.aimAtBlock.getValue())
                    && CrystalUtil.place(blockhitresult, i, true)) {
                    this.priv_cdj();
                }
            }
        }
    }

    private void priv_cdj() {
        this.stopwatchTimer.reset();
        this.longValue = this.priv_kdj();
    }

    private EndCrystalEntity priv_qdj(PlayerEntity var1) {
        float f = this.priv_edj(var1);
        Iterator iterator = mc.world
            .getEntitiesByClass(EndCrystalEntity.class, mc.player.getBoundingBox().expand(this.crystalSettings.range()), Entity::isAlive)
            .iterator();
        Object object = null;
        float f1 = f;

        while (iterator.hasNext()) {
            Object object1 = iterator.next();
            Object object2;
            float f2;
            if (!this.crystalSettings.eligible((EndCrystalEntity)object1)) {
                object2 = object;
                f2 = f1;
            } else {
                Vec3d vec3d = ((EndCrystalEntity)object1).getEntityPos();
                float f3 = ExplosionUtil.damage(vec3d, 6.0F, var1, null);
                if (!(f3 > f1) && f3 != f1 && f1 > f3) {
                    object2 = object;
                    f2 = f1;
                } else if (!this.safetySettings.crystal(vec3d)) {
                    object2 = object;
                    f2 = f1;
                } else {
                    object2 = object1;
                    f2 = f3;
                }
            }

            object = object2;
            f1 = f2;
        }

        return (EndCrystalEntity)object;
    }

    private BlockPos priv_rdj(PlayerEntity var1) {
        float f = this.range.getValue();
        float f1 = this.range.getValue();
        Vec3d vec3d = mc.player.getEyePos();
        float f2 = this.priv_edj(var1);
        double d0;
        if (this.blockPos != null) {
            d0 = this.priv_zdj(this.blockPos, var1, vec3d, (double)(f1 * f));
        } else {
            d0 = -1.0;
        }

        BlockPos blockpos = var1.getBlockPos();
        Iterator iterator = BlockPos.iterate(blockpos.add(-4, -2, -4), blockpos.add(4, 1, 4)).iterator();
        double d1 = 0.0;
        BlockPos blockpos1 = null;

        while (iterator.hasNext()) {
            Object object = iterator.next();
            double d2 = this.priv_zdj((BlockPos)object, var1, vec3d, (double)(f1 * f));
            double d3;
            BlockPos blockpos2;
            if (!(d2 > (double)f2) && d2 != (double)f2 && (double)f2 > d2 || !(d2 > d1) && (d2 == d1 || d1 > d2)) {
                d3 = d1;
                blockpos2 = blockpos1;
            } else {
                BlockPos blockpos4 = ((BlockPos)object).toImmutable();
                d3 = d2;
                blockpos2 = blockpos4;
            }

            d1 = d3;
            blockpos1 = blockpos2;
        }

        BlockPos blockpos3;
        if (!(d0 > (double)f2) && d0 != (double)f2 || !(d0 > d1 - 1.0) && d0 != d1 - 1.0) {
            blockpos3 = blockpos1;
        } else {
            blockpos3 = this.blockPos;
        }

        return blockpos3;
    }

    private float priv_edj(PlayerEntity var1) {
        return ChargeDamage.requiredDamage(
            this.minDamage.getValue(), SafetySettings.health(var1), this.facePlace.getValue(), this.facePlaceHP.getValue(), this.facePlaceDamage.getValue()
        );
    }

    private boolean priv_jdj() {
        AttackAura attackaura = AttackAura.get();
        boolean flag;
        if (attackaura.isEnabled() && attackaura.canAttackIn(AttackAura.target, 3)) {
            flag = true;
        } else {
            flag = false;
        }

        return flag;
    }

    private BlockHitResult priv_sdj(PlayerEntity var1) {
        float f1 = this.range.getValue();
        float f2 = this.range.getValue();
        float f = this.priv_edj(var1);
        BlockPos blockpos = var1.getBlockPos();
        Iterator iterator = BlockPos.iterate(blockpos.add(-2, -1, -2), blockpos.add(2, 0, 2)).iterator();
        double d0 = 0.0;
        BlockHitResult blockhitresult = null;

        while (iterator.hasNext()) {
            Object object = iterator.next();
            Vec3d vec3d = ((BlockPos)object).toCenterPos().add(0.0, 0.5, 0.0);
            double d1;
            BlockHitResult blockhitresult1;
            if (!(mc.player.getEyePos().squaredDistanceTo(vec3d) > (double)(f2 * f1))) {
                float f3 = ExplosionUtil.damage(vec3d, 6.0F, var1, 1.0F);
                double d2 = Math.max((double)f, d0);
                if (!((double)f3 > d2) && (double)f3 != d2 && d2 > (double)f3) {
                    d1 = d0;
                    blockhitresult1 = blockhitresult;
                } else {
                    BlockPos blockpos1 = ((BlockPos)object).toImmutable();
                    if (CrystalUtil.canPlaceAt(blockpos1) && CrystalSettings.fits(blockpos1)) {
                        BlockHitResult blockhitresult2 = this.interactionSettings.placement(blockpos1);
                        double d3;
                        BlockHitResult blockhitresult3;
                        if (!this.interactionSettings.reachable(blockhitresult2, (double)this.range.getValue().floatValue())) {
                            d3 = d0;
                            blockhitresult3 = blockhitresult;
                        } else if (!this.safetySettings.crystal(vec3d)) {
                            d3 = d0;
                            blockhitresult3 = blockhitresult;
                        } else {
                            float f4 = ExplosionUtil.damage(vec3d, 6.0F, var1, null);
                            if (!(f4 > f) && f4 != f && f > f4) {
                                d3 = d0;
                                blockhitresult3 = blockhitresult;
                            } else {
                                label70: {
                                    if (!((double)f4 > d0)) {
                                        if ((double)f4 == d0) {
                                            d3 = d0;
                                            blockhitresult3 = blockhitresult;
                                            break label70;
                                        }

                                        if (d0 > (double)f4) {
                                            d3 = d0;
                                            blockhitresult3 = blockhitresult;
                                            break label70;
                                        }
                                    }

                                    d3 = (double)f4;
                                    blockhitresult3 = blockhitresult2;
                                }
                            }
                        }

                        d1 = d3;
                        blockhitresult1 = blockhitresult3;
                    } else {
                        d1 = d0;
                        blockhitresult1 = blockhitresult;
                    }
                }
            } else {
                d1 = d0;
                blockhitresult1 = blockhitresult;
            }

            d0 = d1;
            blockhitresult = blockhitresult1;
        }

        return blockhitresult;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_idj();
    }

    @Override
    public void onDisable() {
        this.priv_idj();
        super.onDisable();
    }

    static {
        PreLaunch.confirmNativeTrust(CrystalAura.class);
    }
}
