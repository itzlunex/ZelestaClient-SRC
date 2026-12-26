package zelesta.topka.features.module.impl.render.piesek;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import zelesta.topka.features.cosmetic.pet.PetBehavior;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.render.AnimatedPet;
import zelesta.topka.features.module.impl.render.pet.PetBone;
import zelesta.topka.other.utils.math.AngleTracker;

@Environment(EnvType.CLIENT)
public class PiesekBrain extends PetBehavior {
    private static final long LONG_VALUE = 3000L;
    private static final float FLOAT_VALUE = 0.06F;
    private static final float FLOAT_VALUE_2 = 0.05F;
    private static final float FLOAT_VALUE_3 = 0.36F;
    private static final float FLOAT_VALUE_4 = 0.42F;
    private static final PetBehavior.LatchShape LATCH_SHAPE = new PetBehavior.LatchShape(12.3F, 16.5F, 24.8F, 0.52F, 0.9F, 0.62F);
    private static final PiesekBrain.PiesekState[] PIESEK_STATES = new PiesekBrain.PiesekState[]{
        PiesekBrain.PiesekState.FLEE,
        PiesekBrain.PiesekState.LAY,
        PiesekBrain.PiesekState.DIG,
        PiesekBrain.PiesekState.BARK,
        PiesekBrain.PiesekState.BOW,
        PiesekBrain.PiesekState.SHAKE,
        PiesekBrain.PiesekState.SNIFF,
        PiesekBrain.PiesekState.SIT_HIDE
    };
    private final AngleTracker angleTracker = this.channel(false);
    private final AngleTracker angleTracker2 = this.channel(false);
    private final AngleTracker angleTracker3 = this.channel(false);
    private final AngleTracker angleTracker4 = this.channel(false);
    private final AngleTracker angleTracker5 = this.channel(false);
    private final AngleTracker angleTracker6 = this.channel(false);
    private final AngleTracker angleTracker7 = this.channel(false);
    private final AngleTracker angleTracker8 = this.channel(false);
    private final AngleTracker angleTracker9 = this.channel(false);
    private final AngleTracker angleTracker10 = this.channel(false);
    private final AngleTracker angleTracker11 = this.channel(false);
    private Vec3d vec3d = null;
    private Vec3d vec3d2 = null;
    private Vec3d vec3d3 = null;
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private float floatValue4;
    private float floatValue5;
    private float floatValue6;
    private float floatValue7 = 0.12F;
    private float floatValue8 = 0.28F;
    private long longValue;
    private long longValue2;
    private long longValue3;
    private long longValue4;
    private long longValue5;
    private long longValue6;
    private long longValue7;
    private long longValue8;
    private int intValue;
    private int intValue2;
    private long longValue9;
    private boolean carrying;
    private PiesekBrain.PiesekState state = PiesekBrain.PiesekState.FOLLOW;
    private LivingEntity livingEntity;
    private PetBone bone;
    private boolean flag;
    private boolean flag2;
    private boolean flag3;

    @Override
    public void reset() {
        super.reset();
        this.priv_elx();
        this.intValue2 = 2;
        this.longValue9 = System.currentTimeMillis() + 8000L;
    }

    public PiesekBrain.PiesekState getState() {
        return this.state;
    }

    @Override
    public void behave(AnimatedPet var1, Vec3d var2, long var3) {
        if (this.livingEntity != null && (!this.livingEntity.isAlive() || this.livingEntity.isRemoved())) {
            this.livingEntity = null;
            if (this.state == PiesekBrain.PiesekState.BARK_ANGRY) {
                this.priv_zly(PiesekBrain.PiesekState.FOLLOW, 0L);
            }
        }

        if (this.updateAttack(var1, var2, var3)) {
            this.priv_aalx();
        } else {
            switch (this.state) {
                case FOLLOW:
                    this.priv_olx(var1, var2, var3);
                    break;
                case FLEE:
                    this.priv_flx(var1, var3);
                    break;
                case LAY:
                    this.priv_plx(var3);
                    break;
                case SIT_HIDE:
                    this.priv_wlx(var1, var2, var3);
                    break;
                case DIG:
                    this.priv_llx(var3);
                    break;
                case BARK:
                    this.priv_mlx(var2, var3);
                    break;
                case BARK_ANGRY:
                    this.priv_nlx(var3);
                    break;
                case SNIFF:
                    this.priv_ylx(var1, var3);
                    break;
                case FETCH_GO:
                    this.priv_bblx(var1, var3);
                    break;
                case FETCH_RETURN:
                    this.priv_aly(var1, var2, var3);
                    break;
                case BELLY:
                    this.priv_bly(var3);
                    break;
                case BOW:
                    this.priv_tly(var3);
                    break;
                case SHAKE:
                    this.priv_cly(var3);
            }
        }

        this.angleTracker.approach(this.floatValue, 0.14F);
        this.angleTracker2.approach(this.floatValue2, 0.14F);
        this.angleTracker3.approach(this.floatValue3, 0.12F);
        this.angleTracker4.approach(this.floatValue4, 0.14F);
        this.angleTracker5.approach(this.floatValue5, 0.3F);
        this.angleTracker7.approach(this.floatValue6, 0.12F);
        this.angleTracker9.approach(this.floatValue8, 0.15F);
        this.angleTracker11.approach(this.priv_ilx(var3) ? 1.0F : 0.0F, 0.18F);
        this.angleTracker6.set(this.angleTracker6.get() * 0.78F);
        this.angleTracker10.set(this.angleTracker10.get() * 0.72F);
        if (this.isEngaged()) {
            this.angleTracker6.set(Math.max(this.angleTracker6.get(), this.getAttackPhase() == PetBehavior.AttackPhase.LATCH ? 0.45F : 0.95F));
        }

        if (this.flag2) {
            this.angleTracker10.set(1.0F);
        }

        this.angleTracker8.set(this.angleTracker8.get() + this.floatValue7);
        if (this.angleTracker9.get() > 0.22F
            && Math.sin((double)(this.angleTracker8.get() - this.floatValue7)) * Math.sin((double)this.angleTracker8.get()) < 0.0) {
            this.flag = true;
        }
    }

    public boolean onPetted() {
        AnimatedPet animatedpet = AnimatedPet.get();
        if (this.isEngaged()) {
            return false;
        } else if (this.state == PiesekBrain.PiesekState.BELLY) {
            this.longValue5 = System.currentTimeMillis() + 6000L;
            return true;
        } else if (this.state != PiesekBrain.PiesekState.FOLLOW && this.state != PiesekBrain.PiesekState.LAY) {
            return false;
        } else {
            this.livingEntity = null;
            if (this.random.nextInt(100) < animatedpet.bellyChance.getValue().intValue()) {
                this.floatValue7 = 0.55F;
                this.floatValue8 = 0.5F;
                this.priv_zly(PiesekBrain.PiesekState.BELLY, 6000L);
                return true;
            } else {
                this.angleTracker6.set(0.7F);
                this.flag2 = true;
                this.longValue4 = System.currentTimeMillis() + 3000L;
                this.floatValue7 = 0.45F;
                this.floatValue8 = 0.45F;
                this.state = PiesekBrain.PiesekState.FOLLOW;
                this.nextRollAt = System.currentTimeMillis() + 2500L;
                return false;
            }
        }
    }

    private void priv_zly(PiesekBrain.PiesekState var1, long var2) {
        this.state = var1;
        this.longValue5 = var2 > 0L ? System.currentTimeMillis() + var2 : Long.MAX_VALUE;
        if (var1 == PiesekBrain.PiesekState.FOLLOW) {
            this.priv_vlx();
        }
    }

    @Override
    public void onTeleport() {
        this.priv_elx();
    }

    private void priv_elx() {
        this.state = PiesekBrain.PiesekState.FOLLOW;
        this.livingEntity = null;
        this.bone = null;
        this.carrying = false;
        this.priv_vlx();
    }

    @Override
    public void onEngage() {
        this.priv_elx();
    }

    private void priv_vlx() {
        this.floatValue = 0.0F;
        this.floatValue2 = 0.0F;
        this.floatValue3 = 0.0F;
        this.floatValue4 = 0.0F;
        this.floatValue5 = 0.0F;
        this.floatValue6 = 0.0F;
    }

    @Override
    public PetBehavior.LatchShape latchShape() {
        return LATCH_SHAPE;
    }

    @Override
    public float headYawLimit() {
        return this.angleTracker.get() > 0.5F ? 90.0F : 70.0F;
    }

    @Override
    public double fixedHeight() {
        return this.state == PiesekBrain.PiesekState.SIT_HIDE && this.vec3d2 != null && this.pos.distanceTo(this.vec3d2) < 1.2
            ? this.vec3d2.y
            : Double.NaN;
    }

    public float getEarLoose(float var1) {
        return this.angleTracker7.get(var1);
    }

    public float getBarkKick(float var1) {
        return this.angleTracker10.get(var1);
    }

    public void requestFetch(PetBone var1) {
        this.bone = var1;
        this.carrying = false;
        this.priv_zly(PiesekBrain.PiesekState.FETCH_GO, 0L);
    }

    public float getWagPhase(float var1) {
        return this.angleTracker8.get(var1);
    }

    public boolean isBeingPetted() {
        return this.state == PiesekBrain.PiesekState.BELLY;
    }

    public boolean consumePoof() {
        boolean flagx = this.flag3;
        this.flag3 = false;
        return flagx;
    }

    public Vec3d mouthWorldPos() {
        float f = (float)Math.toRadians((double)this.bodyYaw.get());
        Vec3d vec3dx = this.getPos();
        return new Vec3d(vec3dx.x - Math.sin((double)f) * 0.55, vec3dx.y + 0.42, vec3dx.z + Math.cos((double)f) * 0.55);
    }

    public float getMouthOpen(float var1) {
        return this.angleTracker6.get(var1);
    }

    public boolean consumeBarkPulse() {
        boolean flagx = this.flag2;
        this.flag2 = false;
        return flagx;
    }

    private void priv_aalx() {
        this.priv_vlx();
        this.floatValue6 = 0.5F;
        this.floatValue7 = 0.5F;
        this.floatValue8 = 0.3F;
        this.longValue4 = 0L;
    }

    private void priv_cly(long var1) {
        this.priv_vlx();
        this.floatValue5 = 1.0F;
        this.floatValue6 = 0.8F;
        this.floatValue7 = 0.3F;
        this.floatValue8 = 0.3F;
        this.steer(Vec3d.ZERO, 0.3);
        this.holdHead(8.0F, 0.2F);
        if (var1 >= this.longValue5) {
            this.priv_zly(PiesekBrain.PiesekState.FOLLOW, 0L);
            this.settle(var1);
        }
    }

    public float getWagAmp(float var1) {
        return this.angleTracker9.get(var1);
    }

    private static int priv_kly(BooleanSetting var0, NumberSetting var1) {
        return var0.getValue() ? var1.getValue().intValue() : 0;
    }

    public void sniffAt(Vec3d var1) {
        this.vec3d3 = var1;
        this.longValue7 = 0L;
        this.priv_zly(PiesekBrain.PiesekState.SNIFF, 8000L);
    }

    public boolean consumeTap() {
        boolean flagx = this.flag;
        this.flag = false;
        return flagx;
    }

    public PetBone getBone() {
        return this.bone;
    }

    public float getTongue(float var1) {
        return this.angleTracker11.get(var1);
    }

    private Vec3d priv_rly(Vec3d var1) {
        for (int i = 0; i < 12; i++) {
            float f = this.random.nextFloat() * 360.0F;
            double d0 = 1.5 + this.random.nextDouble() * 2.5;
            double d1 = var1.x + Math.cos(Math.toRadians((double)f)) * d0;
            double d2 = var1.z + Math.sin(Math.toRadians((double)f)) * d0;
            BlockPos blockpos = BlockPos.ofFloored(d1, var1.y + 0.5, d2);
            if (this.isSolid(d1, var1.y + 0.5, d2)) {
                return new Vec3d((double)blockpos.getX() + 0.5, (double)blockpos.getY() + 0.15, (double)blockpos.getZ() + 0.5);
            }
        }

        return null;
    }

    public float getSit(float var1) {
        return this.angleTracker2.get(var1);
    }

    public float getBelly(float var1) {
        return this.angleTracker3.get(var1);
    }

    private void priv_llx(long var1) {
        this.priv_vlx();
        this.floatValue4 = 0.45F;
        this.floatValue6 = 0.3F;
        this.floatValue7 = 0.2F;
        this.floatValue8 = 0.24F;
        this.steer(Vec3d.ZERO, 0.3);
        this.holdHead(52.0F, 0.2F);
        if (var1 >= this.longValue5) {
            this.priv_zly(PiesekBrain.PiesekState.FOLLOW, 0L);
            this.settle(var1);
        }
    }

    public float getShake(float var1) {
        return this.angleTracker5.get(var1);
    }

    public void openMouth(float var1) {
        this.angleTracker6.set(Math.max(this.angleTracker6.get(), var1));
    }

    private void priv_tly(long var1) {
        this.priv_vlx();
        this.floatValue4 = 1.0F;
        this.floatValue7 = 0.5F;
        this.floatValue8 = 0.5F;
        this.steer(Vec3d.ZERO, 0.3);
        this.faceMotionOrPlayer();
        if (var1 >= this.longValue5) {
            this.flag2 = true;
            this.angleTracker6.set(1.0F);
            this.priv_zly(PiesekBrain.PiesekState.FOLLOW, 0L);
            this.settle(var1);
        }
    }

    private void priv_olx(AnimatedPet var1, Vec3d var2, long var3) {
        this.priv_vlx();
        this.priv_ulx(var3);
        if (this.idleRollDue(var1, var3)) {
            this.priv_jly(var1, var2);
            if (this.state != PiesekBrain.PiesekState.FOLLOW) {
                return;
            }
        }

        this.priv_glx(var1, var3);
        if (var3 >= this.longValue) {
            this.longValue = var3 + 1000L;
            if (var1.jumping.getValue()
                && this.grounded()
                && this.pos.distanceTo(var2) < 5.0
                && this.random.nextInt(100) < var1.jumpChance.getValue().intValue()) {
                this.startJump();
            }
        }

        this.steer(this.followVelocity(var1, var2), 0.16);
        this.faceMotionOrPlayer();
    }

    private void priv_wlx(AnimatedPet var1, Vec3d var2, long var3) {
        this.floatValue7 = 0.03F;
        this.floatValue8 = 0.1F;
        this.floatValue6 = 1.0F;
        this.floatValue = 0.0F;
        if (this.vec3d2 == null) {
            this.priv_zly(PiesekBrain.PiesekState.FOLLOW, 0L);
        } else {
            double d0 = this.pos.distanceTo(this.vec3d2);
            if (d0 > 0.35) {
                this.floatValue2 = 0.0F;
                this.steer(this.heading(this.vec3d2, this.moveSpeed(var1, d0) * 1.2), 0.2, true);
                this.faceMotion();
            } else {
                this.floatValue2 = 1.0F;
                this.steer(Vec3d.ZERO, 0.35, true);
                this.faceTowards(var2);
                if (var3 >= this.longValue5) {
                    this.flag3 = true;
                    this.floatValue2 = 0.0F;
                    this.vec3d = this.openSpotNear(var2, 3.0 + this.random.nextDouble() * 2.0);
                    this.state = PiesekBrain.PiesekState.FLEE;
                    this.longValue5 = var3 + 2600L;
                    this.nextRollAt = var3 + 6000L + this.random.nextLong(6000L);
                }
            }
        }
    }

    private boolean priv_ilx(long var1) {
        if (var1 >= this.longValue4) {
            switch (this.state) {
                case FLEE:
                case FETCH_GO:
                case FETCH_RETURN:
                case BELLY:
                case BOW:
                    break;
                case LAY:
                case SIT_HIDE:
                case DIG:
                case BARK:
                case BARK_ANGRY:
                case SNIFF:
                default:
                    return false;
            }
        }

        return true;
    }

    public boolean isCarrying() {
        return this.carrying;
    }

    private static int priv_hly(AnimatedPet var0, PiesekBrain.PiesekState var1) {
        return switch (var1) {
            case FLEE -> priv_kly(var0.flee, var0.fleeChance);
            case LAY -> priv_kly(var0.lieDown, var0.lieChance);
            case SIT_HIDE -> priv_kly(var0.hideInBlock, var0.hideChance);
            case DIG -> priv_kly(var0.dig, var0.digChance);
            case BARK -> priv_kly(var0.bark, var0.barkChance);
            default -> 0;
            case SNIFF -> priv_kly(var0.sniff, var0.sniffChance);
            case BOW -> priv_kly(var0.playBow, var0.playBowChance);
            case SHAKE -> priv_kly(var0.shake, var0.shakeChance);
        };
    }

    private void priv_nlx(long var1) {
        if (this.livingEntity == null) {
            this.priv_zly(PiesekBrain.PiesekState.FOLLOW, 0L);
            this.nextRollAt = var1 + 3000L;
        } else {
            this.steer(Vec3d.ZERO, 0.3);
            this.priv_vlx();
            this.floatValue7 = 0.5F;
            this.floatValue8 = 0.14F;
            this.faceTowards(this.livingEntity.getEntityPos());
            if (var1 >= this.longValue6) {
                this.longValue6 = var1 + 240L + this.random.nextLong(120L);
                this.angleTracker6.set(1.0F);
                this.flag2 = true;
                this.intValue--;
            }

            if (this.intValue <= 0 || var1 >= this.longValue5 || this.pos.distanceTo(this.livingEntity.getEntityPos()) > 9.0) {
                this.livingEntity = null;
                this.priv_zly(PiesekBrain.PiesekState.FOLLOW, 0L);
                this.nextRollAt = var1 + 3000L;
            }
        }
    }

    private void priv_aly(AnimatedPet var1, Vec3d var2, long var3) {
        if (this.bone != null && !this.bone.isDone()) {
            this.floatValue7 = 0.4F;
            this.floatValue8 = 0.45F;
            if (this.carrying) {
                this.bone.hold(this.mouthWorldPos());
            }

            double d0 = this.pos.distanceTo(var2);
            if (d0 < 1.15) {
                this.bone.deliver(mc.player.getEyePos());
                this.bone = null;
                this.carrying = false;
                this.angleTracker6.set(0.8F);
                this.flag2 = true;
                this.priv_zly(PiesekBrain.PiesekState.FOLLOW, 0L);
                this.nextRollAt = var3 + 3000L;
            } else {
                this.steer(this.heading(var2, this.moveSpeed(var1, d0) * 1.35), 0.2);
                this.faceMotion();
                if (var3 >= this.longValue5) {
                    this.bone = null;
                    this.carrying = false;
                    this.priv_zly(PiesekBrain.PiesekState.FOLLOW, 0L);
                }
            }
        } else {
            this.bone = null;
            this.carrying = false;
            this.priv_zly(PiesekBrain.PiesekState.FOLLOW, 0L);
            this.nextRollAt = var3 + 2500L;
        }
    }

    private void priv_jly(AnimatedPet var1, Vec3d var2) {
        int i = 0;

        for (PiesekBrain.PiesekState piesekbrain$piesekstate : PIESEK_STATES) {
            i += priv_hly(var1, piesekbrain$piesekstate);
        }

        if (i > 0) {
            int j = this.random.nextInt(i);

            for (PiesekBrain.PiesekState piesekbrain$piesekstate1 : PIESEK_STATES) {
                j -= priv_hly(var1, piesekbrain$piesekstate1);
                if (j < 0) {
                    this.priv_dly(piesekbrain$piesekstate1, var2);
                    return;
                }
            }
        }
    }

    private void priv_bly(long var1) {
        this.priv_vlx();
        this.floatValue = 1.0F;
        this.floatValue3 = 1.0F;
        this.floatValue6 = 1.0F;
        this.floatValue7 = 0.5F;
        this.floatValue8 = 0.48F;
        this.steer(Vec3d.ZERO, 0.3);
        this.holdHead(10.0F, 0.15F);
        if (var1 >= this.longValue5) {
            this.priv_zly(PiesekBrain.PiesekState.FOLLOW, 0L);
            this.settle(var1);
        }
    }

    private void priv_glx(AnimatedPet var1, long var2) {
        if (var1.bark.getValue() && var2 >= this.longValue9) {
            this.angleTracker6.set(1.0F);
            this.flag2 = true;
            if (--this.intValue2 > 0) {
                this.longValue9 = var2 + 420L;
            } else {
                this.intValue2 = 1 + this.random.nextInt(3);
                this.longValue9 = var2 + 14000L + this.random.nextLong(20000L);
            }
        }
    }

    private void priv_ylx(AnimatedPet var1, long var2) {
        this.floatValue = 0.0F;
        this.floatValue2 = 0.0F;
        if (this.vec3d3 == null) {
            this.vec3d3 = this.pos.add(0.3, 0.0, 0.0);
        }

        if (var2 >= this.longValue5) {
            this.priv_zly(PiesekBrain.PiesekState.FOLLOW, 0L);
            this.settle(var2);
        } else {
            double d0 = this.pos.distanceTo(this.vec3d3);
            if (d0 > 0.75) {
                this.longValue7 = 0L;
                this.floatValue6 = 0.4F;
                this.floatValue7 = 0.25F;
                this.floatValue8 = 0.3F;
                this.steer(this.heading(this.vec3d3, this.moveSpeed(var1, d0) * 1.1), 0.2);
                this.faceMotion();
            } else {
                if (this.longValue7 == 0L) {
                    this.longValue7 = var2;
                    this.longValue8 = 1000L + this.random.nextLong(2000L);
                }

                this.steer(Vec3d.ZERO, 0.3);
                this.floatValue6 = 1.0F;
                this.floatValue7 = 0.035F;
                this.floatValue8 = 0.2F;
                this.faceTowards(this.vec3d3);
                this.holdHead(58.0F, 0.2F);
                if (var2 - this.longValue7 >= this.longValue8) {
                    this.priv_zly(PiesekBrain.PiesekState.FOLLOW, 0L);
                    this.settle(var2);
                }
            }
        }
    }

    public float getBow(float var1) {
        return this.angleTracker4.get(var1);
    }

    private void priv_flx(AnimatedPet var1, long var2) {
        this.floatValue7 = 0.05F;
        this.floatValue8 = 0.12F;
        this.priv_vlx();
        if (this.vec3d != null && !(this.pos.distanceTo(this.vec3d) < 0.7) && var2 < this.longValue5) {
            this.steer(this.heading(this.vec3d, this.moveSpeed(var1, 8.0) * 1.65), 0.22);
            this.faceMotion();
        } else {
            this.priv_zly(PiesekBrain.PiesekState.FOLLOW, 0L);
            this.nextRollAt = var2 + 3000L + this.random.nextLong(4000L);
        }
    }

    private void priv_plx(long var1) {
        this.priv_vlx();
        this.floatValue = 1.0F;
        this.floatValue6 = 0.6F;
        this.floatValue7 = 0.05F;
        this.floatValue8 = 0.18F;
        this.steer(Vec3d.ZERO, 0.3);
        this.holdHead(25.0F, 0.1F);
        if (var1 >= this.longValue5) {
            this.priv_zly(PiesekBrain.PiesekState.FOLLOW, 0L);
            this.settle(var1);
        }
    }

    private void priv_bblx(AnimatedPet var1, long var2) {
        if (this.bone != null && !this.bone.isDone()) {
            this.floatValue7 = 0.35F;
            this.floatValue8 = 0.42F;
            this.floatValue = 0.0F;
            this.floatValue2 = 0.0F;
            if (this.bone.isFlying()) {
                this.steer(Vec3d.ZERO, 0.25);
                this.faceTowards(this.bone.getPos());
            } else {
                Vec3d vec3dx = this.bone.getPos();
                double d0 = this.pos.distanceTo(vec3dx);
                if (this.bone.canBeFetched() && d0 < 0.6) {
                    this.bone.hold(this.mouthWorldPos());
                    this.carrying = true;
                    this.state = PiesekBrain.PiesekState.FETCH_RETURN;
                    this.longValue5 = var2 + 12000L;
                } else {
                    this.steer(this.heading(vec3dx, this.moveSpeed(var1, d0) * 1.45), 0.22);
                    this.faceMotion();
                }
            }
        } else {
            this.bone = null;
            this.carrying = false;
            this.priv_zly(PiesekBrain.PiesekState.FOLLOW, 0L);
            this.nextRollAt = var2 + 2500L;
        }
    }

    private void priv_ulx(long var1) {
        if (var1 >= this.longValue2) {
            this.longValue3 = var1 + 1500L + this.random.nextLong(2000L);
            this.longValue2 = this.longValue3 + 4000L + this.random.nextLong(8000L);
        }

        boolean flagx = var1 < this.longValue3;
        this.floatValue7 = flagx ? 0.36F : 0.06F;
        this.floatValue8 = flagx ? 0.42F : 0.05F;
    }

    private void priv_mlx(Vec3d var1, long var2) {
        this.steer(Vec3d.ZERO, 0.3);
        this.priv_vlx();
        this.floatValue7 = 0.24F;
        this.floatValue8 = 0.34F;
        this.faceTowards(var1);
        if (var2 >= this.longValue6) {
            this.longValue6 = var2 + 460L + this.random.nextLong(160L);
            this.angleTracker6.set(1.0F);
            this.flag2 = true;
            this.intValue--;
        }

        if (this.intValue <= 0 || var2 >= this.longValue5) {
            this.priv_zly(PiesekBrain.PiesekState.FOLLOW, 0L);
            this.settle(var2);
        }
    }

    private long priv_qly(PiesekBrain.PiesekState var1) {
        return switch (var1) {
            case FLEE -> 5000L;
            case LAY -> 3500L + this.random.nextLong(4500L);
            case SIT_HIDE -> 6000L;
            case DIG -> 2200L + this.random.nextLong(1800L);
            case BARK -> 4000L;
            default -> 0L;
            case SNIFF -> 8000L;
            case BOW -> 2200L + this.random.nextLong(1200L);
            case SHAKE -> 1400L;
        };
    }

    public float getLay(float var1) {
        return this.angleTracker.get(var1);
    }

    public void aggroAt(LivingEntity var1) {
        this.livingEntity = var1;
        this.intValue = 6 + this.random.nextInt(4);
        this.longValue6 = System.currentTimeMillis();
        this.priv_zly(PiesekBrain.PiesekState.BARK_ANGRY, 6000L);
    }

    public void forceState(PiesekBrain.PiesekState var1) {
        this.livingEntity = null;
        this.bone = null;
        this.carrying = false;
        if (this.pos != null && mc.player != null) {
            this.priv_dly(var1, mc.player.getEntityPos());
        }
    }

    private void priv_dly(PiesekBrain.PiesekState var1, Vec3d var2) {
        long i = System.currentTimeMillis();
        switch (var1) {
            case FLEE:
                this.vec3d = this.openSpotNear(var2, (double)AnimatedPet.get().fleeDistance.getValue().floatValue() + this.random.nextDouble() * 2.0);
            case LAY:
            case DIG:
            case BARK_ANGRY:
            default:
                break;
            case SIT_HIDE:
                this.vec3d2 = this.priv_rly(var2);
                if (this.vec3d2 == null) {
                    return;
                }

                this.flag3 = true;
                break;
            case BARK:
                this.intValue = 3 + this.random.nextInt(3);
                this.longValue6 = i;
                break;
            case SNIFF:
                this.vec3d3 = this.openSpotNear(this.pos, 1.5 + this.random.nextDouble() * 1.5);
                this.longValue7 = 0L;
        }

        this.priv_zly(var1, this.priv_qly(var1));
    }

    @Environment(EnvType.CLIENT)
    public static enum PiesekState {
        FOLLOW,
        FLEE,
        LAY,
        SIT_HIDE,
        DIG,
        BARK,
        BARK_ANGRY,
        SNIFF,
        FETCH_GO,
        FETCH_RETURN,
        BELLY,
        BOW,
        SHAKE;
    }
}
