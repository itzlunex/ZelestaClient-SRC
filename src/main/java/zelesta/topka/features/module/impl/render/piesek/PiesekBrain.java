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
    private static final long LONG_VALUE_3 = 3000L;
    private static final float FLOAT_VALUE_4 = 0.06F;
    private static final float FLOAT_VALUE_5 = 0.05F;
    private static final float FLOAT_VALUE_6 = 0.36F;
    private static final float FLOAT_VALUE_7 = 0.42F;
    private static final PetBehavior.LatchShape LATCH_SHAPE_2 = new PetBehavior.LatchShape(12.3F, 16.5F, 24.8F, 0.52F, 0.9F, 0.62F);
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
    private final AngleTracker angleTracker16 = this.channel(false);
    private final AngleTracker angleTracker17 = this.channel(false);
    private final AngleTracker angleTracker18 = this.channel(false);
    private final AngleTracker angleTracker19 = this.channel(false);
    private final AngleTracker angleTracker20 = this.channel(false);
    private final AngleTracker angleTracker21 = this.channel(false);
    private final AngleTracker angleTracker22 = this.channel(false);
    private final AngleTracker angleTracker23 = this.channel(false);
    private final AngleTracker angleTracker24 = this.channel(false);
    private final AngleTracker angleTracker25 = this.channel(false);
    private final AngleTracker angleTracker26 = this.channel(false);
    private Vec3d pos3 = null;
    private Vec3d pos4 = null;
    private Vec3d pos5 = null;
    private float target11;
    private float target12;
    private float target13;
    private float target14;
    private float target15;
    private float target16;
    private float floatValue7 = 0.12F;
    private float target17 = 0.28F;
    private long longValue4;
    private long longValue8;
    private long longValue9;
    private long longValue10;
    private long longValue11;
    private long lastTime5;
    private long lastTime6;
    private long longValue12;
    private int intValue5;
    private int intValue6;
    private long longValue13;
    private boolean carrying;
    private PiesekBrain.PiesekState state = PiesekBrain.PiesekState.FOLLOW;
    private LivingEntity player;
    private PetBone bone;
    private boolean flag4;
    private boolean flag5;
    private boolean flag6;

    @Override
    public void reset() {
        super.reset();
        this.resetBehaviour();
        this.intValue6 = 2;
        this.longValue13 = System.currentTimeMillis() + 8000L;
    }

    public PiesekBrain.PiesekState getState() {
        return this.state;
    }

    @Override
    public void behave(AnimatedPet animatedPet, Vec3d pos, long now) {
        if (this.player != null && (!this.player.isAlive() || this.player.isRemoved())) {
            this.player = null;
            if (this.state == PiesekBrain.PiesekState.BARK_ANGRY) {
                this.enterState(PiesekBrain.PiesekState.FOLLOW, 0L);
            }
        }

        if (this.updateAttack(animatedPet, pos, now)) {
            this.applyAttackPose();
        } else {
            switch (this.state) {
                case FOLLOW:
                    this.tickFollow(animatedPet, pos, now);
                    break;
                case FLEE:
                    this.tickFlee(animatedPet, now);
                    break;
                case LAY:
                    this.tickLay(now);
                    break;
                case SIT_HIDE:
                    this.tickSitHide(animatedPet, pos, now);
                    break;
                case DIG:
                    this.tickDig(now);
                    break;
                case BARK:
                    this.tickBark(pos, now);
                    break;
                case BARK_ANGRY:
                    this.tickBarkAngry(now);
                    break;
                case SNIFF:
                    this.tickSniff(animatedPet, now);
                    break;
                case FETCH_GO:
                    this.tickFetchGo(animatedPet, now);
                    break;
                case FETCH_RETURN:
                    this.tickFetchReturn(animatedPet, pos, now);
                    break;
                case BELLY:
                    this.tickBelly(now);
                    break;
                case BOW:
                    this.tickBow(now);
                    break;
                case SHAKE:
                    this.tickShake(now);
            }
        }

        this.angleTracker16.approach(this.target11, 0.14F);
        this.angleTracker17.approach(this.target12, 0.14F);
        this.angleTracker18.approach(this.target13, 0.12F);
        this.angleTracker19.approach(this.target14, 0.14F);
        this.angleTracker20.approach(this.target15, 0.3F);
        this.angleTracker22.approach(this.target16, 0.12F);
        this.angleTracker24.approach(this.target17, 0.15F);
        this.angleTracker26.approach(this.canInterrupt(now) ? 1.0F : 0.0F, 0.18F);
        this.angleTracker21.set(this.angleTracker21.get() * 0.78F);
        this.angleTracker25.set(this.angleTracker25.get() * 0.72F);
        if (this.isEngaged()) {
            this.angleTracker21.set(Math.max(this.angleTracker21.get(), this.getAttackPhase() == PetBehavior.AttackPhase.LATCH ? 0.45F : 0.95F));
        }

        if (this.flag5) {
            this.angleTracker25.set(1.0F);
        }

        this.angleTracker23.set(this.angleTracker23.get() + this.floatValue7);
        if (this.angleTracker24.get() > 0.22F
            && Math.sin((double)(this.angleTracker23.get() - this.floatValue7)) * Math.sin((double)this.angleTracker23.get()) < 0.0) {
            this.flag4 = true;
        }
    }

    public boolean onPetted() {
        AnimatedPet animatedPet = AnimatedPet.get();
        if (this.isEngaged()) {
            return false;
        } else if (this.state == PiesekBrain.PiesekState.BELLY) {
            this.longValue11 = System.currentTimeMillis() + 6000L;
            return true;
        } else if (this.state != PiesekBrain.PiesekState.FOLLOW && this.state != PiesekBrain.PiesekState.LAY) {
            return false;
        } else {
            this.player = null;
            if (this.random.nextInt(100) < animatedPet.bellyChance.getValue().intValue()) {
                this.floatValue7 = 0.55F;
                this.target17 = 0.5F;
                this.enterState(PiesekBrain.PiesekState.BELLY, 6000L);
                return true;
            } else {
                this.angleTracker21.set(0.7F);
                this.flag5 = true;
                this.longValue10 = System.currentTimeMillis() + 3000L;
                this.floatValue7 = 0.45F;
                this.target17 = 0.45F;
                this.state = PiesekBrain.PiesekState.FOLLOW;
                this.nextRollAt = System.currentTimeMillis() + 2500L;
                return false;
            }
        }
    }

    private void enterState(PiesekBrain.PiesekState follow, long var2) {
        this.state = follow;
        this.longValue11 = var2 > 0L ? System.currentTimeMillis() + var2 : Long.MAX_VALUE;
        if (follow == PiesekBrain.PiesekState.FOLLOW) {
            this.clearPoseTargets();
        }
    }

    @Override
    public void onTeleport() {
        this.resetBehaviour();
    }

    private void resetBehaviour() {
        this.state = PiesekBrain.PiesekState.FOLLOW;
        this.player = null;
        this.bone = null;
        this.carrying = false;
        this.clearPoseTargets();
    }

    @Override
    public void onEngage() {
        this.resetBehaviour();
    }

    private void clearPoseTargets() {
        this.target11 = 0.0F;
        this.target12 = 0.0F;
        this.target13 = 0.0F;
        this.target14 = 0.0F;
        this.target15 = 0.0F;
        this.target16 = 0.0F;
    }

    @Override
    public PetBehavior.LatchShape latchShape() {
        return LATCH_SHAPE_2;
    }

    @Override
    public float headYawLimit() {
        return this.angleTracker16.get() > 0.5F ? 90.0F : 70.0F;
    }

    @Override
    public double fixedHeight() {
        return this.state == PiesekBrain.PiesekState.SIT_HIDE && this.pos4 != null && this.pos.distanceTo(this.pos4) < 1.2
            ? this.pos4.y
            : Double.NaN;
    }

    public float getEarLoose(float tickDelta) {
        return this.angleTracker22.get(tickDelta);
    }

    public float getBarkKick(float tickDelta) {
        return this.angleTracker25.get(tickDelta);
    }

    public void requestFetch(PetBone bone) {
        this.bone = bone;
        this.carrying = false;
        this.enterState(PiesekBrain.PiesekState.FETCH_GO, 0L);
    }

    public float getWagPhase(float tickDelta) {
        return this.angleTracker23.get(tickDelta);
    }

    public boolean isBeingPetted() {
        return this.state == PiesekBrain.PiesekState.BELLY;
    }

    public boolean consumePoof() {
        boolean flagx = this.flag6;
        this.flag6 = false;
        return flagx;
    }

    public Vec3d mouthWorldPos() {
        float bodyYaw = (float)Math.toRadians((double)this.bodyYaw.get());
        Vec3d pos = this.getPos();
        return new Vec3d(pos.x - Math.sin((double)bodyYaw) * 0.55, pos.y + 0.42, pos.z + Math.cos((double)bodyYaw) * 0.55);
    }

    public float getMouthOpen(float tickDelta) {
        return this.angleTracker21.get(tickDelta);
    }

    public boolean consumeBarkPulse() {
        boolean flagx = this.flag5;
        this.flag5 = false;
        return flagx;
    }

    private void applyAttackPose() {
        this.clearPoseTargets();
        this.target16 = 0.5F;
        this.floatValue7 = 0.5F;
        this.target17 = 0.3F;
        this.longValue10 = 0L;
    }

    private void tickShake(long now) {
        this.clearPoseTargets();
        this.target15 = 1.0F;
        this.target16 = 0.8F;
        this.floatValue7 = 0.3F;
        this.target17 = 0.3F;
        this.steer(Vec3d.ZERO, 0.3);
        this.holdHead(8.0F, 0.2F);
        if (now >= this.longValue11) {
            this.enterState(PiesekBrain.PiesekState.FOLLOW, 0L);
            this.settle(now);
        }
    }

    public float getWagAmp(float tickDelta) {
        return this.angleTracker24.get(tickDelta);
    }

    private static int effectiveChance(BooleanSetting booleanSetting, NumberSetting numberSetting) {
        return booleanSetting.getValue() ? numberSetting.getValue().intValue() : 0;
    }

    public void sniffAt(Vec3d pos) {
        this.pos5 = pos;
        this.lastTime6 = 0L;
        this.enterState(PiesekBrain.PiesekState.SNIFF, 8000L);
    }

    public boolean consumeTap() {
        boolean flagx = this.flag4;
        this.flag4 = false;
        return flagx;
    }

    public PetBone getBone() {
        return this.bone;
    }

    public float getTongue(float tickDelta) {
        return this.angleTracker26.get(tickDelta);
    }

    private Vec3d findHidingSpot(Vec3d pos) {
        for (int i = 0; i < 12; i++) {
            float f = this.random.nextFloat() * 360.0F;
            double d0 = 1.5 + this.random.nextDouble() * 2.5;
            double x = pos.x + Math.cos(Math.toRadians((double)f)) * d0;
            double z = pos.z + Math.sin(Math.toRadians((double)f)) * d0;
            BlockPos pos2 = BlockPos.ofFloored(x, pos.y + 0.5, z);
            if (this.isSolid(x, pos.y + 0.5, z)) {
                return new Vec3d((double)pos2.getX() + 0.5, (double)pos2.getY() + 0.15, (double)pos2.getZ() + 0.5);
            }
        }

        return null;
    }

    public float getSit(float tickDelta) {
        return this.angleTracker17.get(tickDelta);
    }

    public float getBelly(float tickDelta) {
        return this.angleTracker18.get(tickDelta);
    }

    private void tickDig(long now) {
        this.clearPoseTargets();
        this.target14 = 0.45F;
        this.target16 = 0.3F;
        this.floatValue7 = 0.2F;
        this.target17 = 0.24F;
        this.steer(Vec3d.ZERO, 0.3);
        this.holdHead(52.0F, 0.2F);
        if (now >= this.longValue11) {
            this.enterState(PiesekBrain.PiesekState.FOLLOW, 0L);
            this.settle(now);
        }
    }

    public float getShake(float tickDelta) {
        return this.angleTracker20.get(tickDelta);
    }

    public void openMouth(float var1) {
        this.angleTracker21.set(Math.max(this.angleTracker21.get(), var1));
    }

    private void tickBow(long now) {
        this.clearPoseTargets();
        this.target14 = 1.0F;
        this.floatValue7 = 0.5F;
        this.target17 = 0.5F;
        this.steer(Vec3d.ZERO, 0.3);
        this.faceMotionOrPlayer();
        if (now >= this.longValue11) {
            this.flag5 = true;
            this.angleTracker21.set(1.0F);
            this.enterState(PiesekBrain.PiesekState.FOLLOW, 0L);
            this.settle(now);
        }
    }

    private void tickFollow(AnimatedPet animatedPet, Vec3d entityPos, long now) {
        this.clearPoseTargets();
        this.tickBlink(now);
        if (this.idleRollDue(animatedPet, now)) {
            this.pickRandomState(animatedPet, entityPos);
            if (this.state != PiesekBrain.PiesekState.FOLLOW) {
                return;
            }
        }

        this.tickBarkTimer(animatedPet, now);
        if (now >= this.longValue4) {
            this.longValue4 = now + 1000L;
            if (animatedPet.jumping.getValue()
                && this.grounded()
                && this.pos.distanceTo(entityPos) < 5.0
                && this.random.nextInt(100) < animatedPet.jumpChance.getValue().intValue()) {
                this.startJump();
            }
        }

        this.steer(this.followVelocity(animatedPet, entityPos), 0.16);
        this.faceMotionOrPlayer();
    }

    private void tickSitHide(AnimatedPet animatedPet, Vec3d pos, long now) {
        this.floatValue7 = 0.03F;
        this.target17 = 0.1F;
        this.target16 = 1.0F;
        this.target11 = 0.0F;
        if (this.pos4 == null) {
            this.enterState(PiesekBrain.PiesekState.FOLLOW, 0L);
        } else {
            double distance = this.pos.distanceTo(this.pos4);
            if (distance > 0.35) {
                this.target12 = 0.0F;
                this.steer(this.heading(this.pos4, this.moveSpeed(animatedPet, distance) * 1.2), 0.2, true);
                this.faceMotion();
            } else {
                this.target12 = 1.0F;
                this.steer(Vec3d.ZERO, 0.35, true);
                this.faceTowards(pos);
                if (now >= this.longValue11) {
                    this.flag6 = true;
                    this.target12 = 0.0F;
                    this.pos3 = this.openSpotNear(pos, 3.0 + this.random.nextDouble() * 2.0);
                    this.state = PiesekBrain.PiesekState.FLEE;
                    this.longValue11 = now + 2600L;
                    this.nextRollAt = now + 6000L + this.random.nextLong(6000L);
                }
            }
        }
    }

    private boolean canInterrupt(long now) {
        if (now >= this.longValue10) {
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

    private static int stateChance(AnimatedPet animatedPet, PiesekBrain.PiesekState piesekState) {
        return switch (piesekState) {
            case FLEE -> effectiveChance(animatedPet.flee, animatedPet.fleeChance);
            case LAY -> effectiveChance(animatedPet.lieDown, animatedPet.lieChance);
            case SIT_HIDE -> effectiveChance(animatedPet.hideInBlock, animatedPet.hideChance);
            case DIG -> effectiveChance(animatedPet.dig, animatedPet.digChance);
            case BARK -> effectiveChance(animatedPet.bark, animatedPet.barkChance);
            default -> 0;
            case SNIFF -> effectiveChance(animatedPet.sniff, animatedPet.sniffChance);
            case BOW -> effectiveChance(animatedPet.playBow, animatedPet.playBowChance);
            case SHAKE -> effectiveChance(animatedPet.shake, animatedPet.shakeChance);
        };
    }

    private void tickBarkAngry(long now) {
        if (this.player == null) {
            this.enterState(PiesekBrain.PiesekState.FOLLOW, 0L);
            this.nextRollAt = now + 3000L;
        } else {
            this.steer(Vec3d.ZERO, 0.3);
            this.clearPoseTargets();
            this.floatValue7 = 0.5F;
            this.target17 = 0.14F;
            this.faceTowards(this.player.getEntityPos());
            if (now >= this.lastTime5) {
                this.lastTime5 = now + 240L + this.random.nextLong(120L);
                this.angleTracker21.set(1.0F);
                this.flag5 = true;
                this.intValue5--;
            }

            if (this.intValue5 <= 0 || now >= this.longValue11 || this.pos.distanceTo(this.player.getEntityPos()) > 9.0) {
                this.player = null;
                this.enterState(PiesekBrain.PiesekState.FOLLOW, 0L);
                this.nextRollAt = now + 3000L;
            }
        }
    }

    private void tickFetchReturn(AnimatedPet animatedPet, Vec3d pos, long now) {
        if (this.bone != null && !this.bone.isDone()) {
            this.floatValue7 = 0.4F;
            this.target17 = 0.45F;
            if (this.carrying) {
                this.bone.hold(this.mouthWorldPos());
            }

            double distance = this.pos.distanceTo(pos);
            if (distance < 1.15) {
                this.bone.deliver(mc.player.getEyePos());
                this.bone = null;
                this.carrying = false;
                this.angleTracker21.set(0.8F);
                this.flag5 = true;
                this.enterState(PiesekBrain.PiesekState.FOLLOW, 0L);
                this.nextRollAt = now + 3000L;
            } else {
                this.steer(this.heading(pos, this.moveSpeed(animatedPet, distance) * 1.35), 0.2);
                this.faceMotion();
                if (now >= this.longValue11) {
                    this.bone = null;
                    this.carrying = false;
                    this.enterState(PiesekBrain.PiesekState.FOLLOW, 0L);
                }
            }
        } else {
            this.bone = null;
            this.carrying = false;
            this.enterState(PiesekBrain.PiesekState.FOLLOW, 0L);
            this.nextRollAt = now + 2500L;
        }
    }

    private void pickRandomState(AnimatedPet animatedPet, Vec3d pos) {
        int i = 0;

        for (PiesekBrain.PiesekState piesekState : PIESEK_STATES) {
            i += stateChance(animatedPet, piesekState);
        }

        if (i > 0) {
            int j = this.random.nextInt(i);

            for (PiesekBrain.PiesekState piesekState : PIESEK_STATES) {
                j -= stateChance(animatedPet, piesekState);
                if (j < 0) {
                    this.startState(piesekState, pos);
                    return;
                }
            }
        }
    }

    private void tickBelly(long now) {
        this.clearPoseTargets();
        this.target11 = 1.0F;
        this.target13 = 1.0F;
        this.target16 = 1.0F;
        this.floatValue7 = 0.5F;
        this.target17 = 0.48F;
        this.steer(Vec3d.ZERO, 0.3);
        this.holdHead(10.0F, 0.15F);
        if (now >= this.longValue11) {
            this.enterState(PiesekBrain.PiesekState.FOLLOW, 0L);
            this.settle(now);
        }
    }

    private void tickBarkTimer(AnimatedPet animatedPet, long now) {
        if (animatedPet.bark.getValue() && now >= this.longValue13) {
            this.angleTracker21.set(1.0F);
            this.flag5 = true;
            if (--this.intValue6 > 0) {
                this.longValue13 = now + 420L;
            } else {
                this.intValue6 = 1 + this.random.nextInt(3);
                this.longValue13 = now + 14000L + this.random.nextLong(20000L);
            }
        }
    }

    private void tickSniff(AnimatedPet animatedPet, long now) {
        this.target11 = 0.0F;
        this.target12 = 0.0F;
        if (this.pos5 == null) {
            this.pos5 = this.pos.add(0.3, 0.0, 0.0);
        }

        if (now >= this.longValue11) {
            this.enterState(PiesekBrain.PiesekState.FOLLOW, 0L);
            this.settle(now);
        } else {
            double distance = this.pos.distanceTo(this.pos5);
            if (distance > 0.75) {
                this.lastTime6 = 0L;
                this.target16 = 0.4F;
                this.floatValue7 = 0.25F;
                this.target17 = 0.3F;
                this.steer(this.heading(this.pos5, this.moveSpeed(animatedPet, distance) * 1.1), 0.2);
                this.faceMotion();
            } else {
                if (this.lastTime6 == 0L) {
                    this.lastTime6 = now;
                    this.longValue12 = 1000L + this.random.nextLong(2000L);
                }

                this.steer(Vec3d.ZERO, 0.3);
                this.target16 = 1.0F;
                this.floatValue7 = 0.035F;
                this.target17 = 0.2F;
                this.faceTowards(this.pos5);
                this.holdHead(58.0F, 0.2F);
                if (now - this.lastTime6 >= this.longValue12) {
                    this.enterState(PiesekBrain.PiesekState.FOLLOW, 0L);
                    this.settle(now);
                }
            }
        }
    }

    public float getBow(float tickDelta) {
        return this.angleTracker19.get(tickDelta);
    }

    private void tickFlee(AnimatedPet animatedPet, long now) {
        this.floatValue7 = 0.05F;
        this.target17 = 0.12F;
        this.clearPoseTargets();
        if (this.pos3 != null && !(this.pos.distanceTo(this.pos3) < 0.7) && now < this.longValue11) {
            this.steer(this.heading(this.pos3, this.moveSpeed(animatedPet, 8.0) * 1.65), 0.22);
            this.faceMotion();
        } else {
            this.enterState(PiesekBrain.PiesekState.FOLLOW, 0L);
            this.nextRollAt = now + 3000L + this.random.nextLong(4000L);
        }
    }

    private void tickLay(long now) {
        this.clearPoseTargets();
        this.target11 = 1.0F;
        this.target16 = 0.6F;
        this.floatValue7 = 0.05F;
        this.target17 = 0.18F;
        this.steer(Vec3d.ZERO, 0.3);
        this.holdHead(25.0F, 0.1F);
        if (now >= this.longValue11) {
            this.enterState(PiesekBrain.PiesekState.FOLLOW, 0L);
            this.settle(now);
        }
    }

    private void tickFetchGo(AnimatedPet animatedPet, long now) {
        if (this.bone != null && !this.bone.isDone()) {
            this.floatValue7 = 0.35F;
            this.target17 = 0.42F;
            this.target11 = 0.0F;
            this.target12 = 0.0F;
            if (this.bone.isFlying()) {
                this.steer(Vec3d.ZERO, 0.25);
                this.faceTowards(this.bone.getPos());
            } else {
                Vec3d pos = this.bone.getPos();
                double distance = this.pos.distanceTo(pos);
                if (this.bone.canBeFetched() && distance < 0.6) {
                    this.bone.hold(this.mouthWorldPos());
                    this.carrying = true;
                    this.state = PiesekBrain.PiesekState.FETCH_RETURN;
                    this.longValue11 = now + 12000L;
                } else {
                    this.steer(this.heading(pos, this.moveSpeed(animatedPet, distance) * 1.45), 0.22);
                    this.faceMotion();
                }
            }
        } else {
            this.bone = null;
            this.carrying = false;
            this.enterState(PiesekBrain.PiesekState.FOLLOW, 0L);
            this.nextRollAt = now + 2500L;
        }
    }

    private void tickBlink(long now) {
        if (now >= this.longValue8) {
            this.longValue9 = now + 1500L + this.random.nextLong(2000L);
            this.longValue8 = this.longValue9 + 4000L + this.random.nextLong(8000L);
        }

        boolean flagx = now < this.longValue9;
        this.floatValue7 = flagx ? 0.36F : 0.06F;
        this.target17 = flagx ? 0.42F : 0.05F;
    }

    private void tickBark(Vec3d pos, long now) {
        this.steer(Vec3d.ZERO, 0.3);
        this.clearPoseTargets();
        this.floatValue7 = 0.24F;
        this.target17 = 0.34F;
        this.faceTowards(pos);
        if (now >= this.lastTime5) {
            this.lastTime5 = now + 460L + this.random.nextLong(160L);
            this.angleTracker21.set(1.0F);
            this.flag5 = true;
            this.intValue5--;
        }

        if (this.intValue5 <= 0 || now >= this.longValue11) {
            this.enterState(PiesekBrain.PiesekState.FOLLOW, 0L);
            this.settle(now);
        }
    }

    private long randomDuration(PiesekBrain.PiesekState follow) {
        return switch (follow) {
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

    public float getLay(float tickDelta) {
        return this.angleTracker16.get(tickDelta);
    }

    public void aggroAt(LivingEntity player) {
        this.player = player;
        this.intValue5 = 6 + this.random.nextInt(4);
        this.lastTime5 = System.currentTimeMillis();
        this.enterState(PiesekBrain.PiesekState.BARK_ANGRY, 6000L);
    }

    public void forceState(PiesekBrain.PiesekState follow) {
        this.player = null;
        this.bone = null;
        this.carrying = false;
        if (this.pos != null && mc.player != null) {
            this.startState(follow, mc.player.getEntityPos());
        }
    }

    private void startState(PiesekBrain.PiesekState follow, Vec3d entityPos) {
        long now = System.currentTimeMillis();
        switch (follow) {
            case FLEE:
                this.pos3 = this.openSpotNear(entityPos, (double)AnimatedPet.get().fleeDistance.getValue().floatValue() + this.random.nextDouble() * 2.0);
            case LAY:
            case DIG:
            case BARK_ANGRY:
            default:
                break;
            case SIT_HIDE:
                this.pos4 = this.findHidingSpot(entityPos);
                if (this.pos4 == null) {
                    return;
                }

                this.flag6 = true;
                break;
            case BARK:
                this.intValue5 = 3 + this.random.nextInt(3);
                this.lastTime5 = now;
                break;
            case SNIFF:
                this.pos5 = this.openSpotNear(this.pos, 1.5 + this.random.nextDouble() * 1.5);
                this.lastTime6 = 0L;
        }

        this.enterState(follow, this.randomDuration(follow));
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
