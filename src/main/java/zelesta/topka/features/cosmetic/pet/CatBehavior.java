package zelesta.topka.features.cosmetic.pet;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import zelesta.topka.features.module.impl.render.AnimatedPet;
import zelesta.topka.other.utils.math.AngleTracker;

@Environment(EnvType.CLIENT)
public class CatBehavior extends PetBehavior {
    private static final float FLOAT_VALUE = 11.0F;
    private static final PetBehavior.LatchShape LATCH_SHAPE = new PetBehavior.LatchShape(9.0F, 7.0F, 14.2F, 0.69F, 1.2F, 0.62F);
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
    private final AngleTracker angleTracker12 = this.channel(false);
    private float target;
    private float target2;
    private float target3;
    private float target4;
    private float target5;
    private float target6;
    private float target7;
    private float target8;
    private float target9;
    private float target10;
    private CatBehavior.Mode_nm state = CatBehavior.Mode_nm.FOLLOW;
    private Vec3d pos2;
    private Vec3d zero = Vec3d.ZERO;
    private long lastTime;
    private long longValue2;
    private long longValue3;
    private long lastTime2;
    private float floatValue11 = 1.0F;
    private boolean flag;
    private long longValue5;
    private long longValue6;
    private long longValue7;

    @Override
    public void reset() {
        super.reset();
        this.returnToFollow();
        this.longValue5 = System.currentTimeMillis() + 6000L + this.random.nextLong(8000L);
    }

    public void trigger(CatBehavior.Mode_nm state) {
        this.enterState(state, this.durationOf(state));
    }

    public CatBehavior.Mode_nm getState() {
        return this.state;
    }

    public float getArch(float tickDelta) {
        return this.angleTracker4.get(tickDelta);
    }

    public boolean consumeMeow() {
        boolean flagx = this.flag;
        this.flag = false;
        return flagx;
    }

    public float getWrap(float tickDelta) {
        return this.angleTracker9.get(tickDelta);
    }

    public float getMouth(float tickDelta) {
        return this.angleTracker8.get(tickDelta);
    }

    public float getGroom(float tickDelta) {
        return this.angleTracker6.get(tickDelta);
    }

    public float getCrouch(float tickDelta) {
        return this.angleTracker5.get(tickDelta);
    }

    public float getBliss(float tickDelta) {
        return this.angleTracker7.get(tickDelta);
    }

    public float getLoaf(float tickDelta) {
        return this.angleTracker2.get(tickDelta);
    }

    public float getTailWag(float tickDelta) {
        return this.angleTracker12.get(tickDelta);
    }

    public float getPuff(float tickDelta) {
        return this.angleTracker10.get(tickDelta);
    }

    public float getWiggle(float tickDelta) {
        return this.angleTracker11.get(tickDelta);
    }

    public float getStretch(float tickDelta) {
        return this.angleTracker3.get(tickDelta);
    }

    private void tickFollow(AnimatedPet animatedPet, Vec3d entityPos, long now) {
        this.clearTargets();
        if (this.idleRollDue(animatedPet, now)) {
            this.startRandomIdle(animatedPet, entityPos);
            if (this.state != CatBehavior.Mode_nm.FOLLOW) {
                return;
            }
        }

        this.steer(this.followVelocity(animatedPet, entityPos), 0.14);
        this.faceMotionOrPlayer();
    }

    private void tickStretch(long now) {
        this.clearTargets();
        this.steer(Vec3d.ZERO, 0.3);
        float f = this.stateProgress(now);
        if (f < 0.58F) {
            this.target3 = 1.0F;
            if (f > 0.2F) {
                this.angleTracker8.set(Math.max(this.angleTracker8.get(), 0.9F));
            }
        } else if (f < 0.85F) {
            this.target4 = 1.0F;
        }

        this.holdHead(f < 0.58F ? 14.0F : 0.0F, 0.12F);
        this.returnToFollowIf(now >= this.longValue2, now);
    }

    private void tickSit(Vec3d pos, long now) {
        this.clearTargets();
        this.target = 1.0F;
        this.target8 = 1.0F;
        this.steer(Vec3d.ZERO, 0.3);
        this.faceTowards(pos);
        this.returnToFollowIf(now >= this.longValue2, now);
    }

    private void tickGroom(long now) {
        this.clearTargets();
        this.target = 1.0F;
        this.target6 = 1.0F;
        this.steer(Vec3d.ZERO, 0.3);
        this.holdHead(34.0F, 0.12F);
        this.returnToFollowIf(now >= this.longValue2, now);
    }

    private long durationOf(CatBehavior.Mode_nm state) {
        return switch (state) {
            case FOLLOW -> 0L;
            case STRETCH -> 3800L;
            case SIT -> 6000L + this.random.nextLong(4000L);
            case GROOM -> 4500L + this.random.nextLong(2500L);
            case SLEEP -> 9000L + this.random.nextLong(5000L);
            case CHASE_TAIL -> 2800L + this.random.nextLong(1200L);
            case POUNCE -> 1400L;
            case MEOW -> 2600L;
            case ZOOM -> 3600L;
            case PURR -> 5000L;
        };
    }

    private void tickChaseTail(long now) {
        this.clearTargets();
        this.target8 = 1.0F;
        this.target9 = 0.6F;
        this.steer(Vec3d.ZERO, 0.3);
        this.bodyYaw.set(this.bodyYaw.get() + 11.0F * this.floatValue11);
        this.headYaw.approach(55.0F * this.floatValue11, 0.2F);
        this.headPitch.approach(18.0F, 0.2F);
        this.returnToFollowIf(now >= this.longValue2, now);
    }

    private void tickSleep(long now) {
        this.clearTargets();
        this.target2 = 1.0F;
        this.target8 = 1.0F;
        this.target7 = 1.0F;
        this.steer(Vec3d.ZERO, 0.3);
        this.holdHead(38.0F, 0.08F);
        this.returnToFollowIf(now >= this.longValue2, now);
    }

    private void tickPounce(long now) {
        this.clearTargets();
        if (this.longValue3 == 0L) {
            this.target5 = 1.0F;
            this.target10 = 1.0F;
            this.steer(Vec3d.ZERO, 0.3);
            this.faceTowards(this.pos.add(this.zero));
            if (now >= this.longValue2) {
                this.longValue3 = now + 700L;
                this.smoothVel = new Vec3d(this.zero.x * 0.36, 0.0, this.zero.z * 0.36);
                this.startJump();
            }
        } else {
            this.target9 = 0.3F;
            this.steer(Vec3d.ZERO, 0.12);
            this.faceMotion();
            this.returnToFollowIf(now >= this.longValue3, now);
        }
    }

    private void tickPurr(Vec3d pos, long now) {
        this.clearTargets();
        this.target = 1.0F;
        this.target8 = 0.6F;
        this.target7 = 1.0F;
        this.steer(Vec3d.ZERO, 0.3);
        this.faceTowards(pos);
        this.holdHead(-16.0F, 0.1F);
        this.returnToFollowIf(now >= this.longValue2, now);
    }

    private void returnToFollowIf(boolean var1, long now) {
        if (var1) {
            this.enterState(CatBehavior.Mode_nm.FOLLOW, 0L);
            this.settle(now);
        }
    }

    private void addIfEnabled(List<CatBehavior.Mode_nm> list, AnimatedPet animatedPet, String label, CatBehavior.Mode_nm mode) {
        if (animatedPet.catBehaviors.getValue(label)) {
            list.add(mode);
        }
    }

    private float stateProgress(long now) {
        return Math.min(1.0F, (float)(now - this.lastTime) / (float)(this.longValue2 - this.lastTime));
    }

    private boolean shouldCloseEyes(long now) {
        if (this.state == CatBehavior.Mode_nm.PURR) {
            return true;
        } else {
            boolean flagx = this.state == CatBehavior.Mode_nm.FOLLOW
                || this.state == CatBehavior.Mode_nm.SIT
                || this.state == CatBehavior.Mode_nm.GROOM
                || this.state == CatBehavior.Mode_nm.MEOW;
            if (flagx && now >= this.longValue6) {
                this.longValue7 = now + 1400L + this.random.nextLong(2200L);
                this.longValue6 = this.longValue7 + 4000L + this.random.nextLong(8000L);
            }

            return flagx && now < this.longValue7;
        }
    }

    private void tickMeow(Vec3d pos, long now) {
        this.clearTargets();
        this.steer(Vec3d.ZERO, 0.3);
        this.faceTowards(pos);
        this.holdHead(-14.0F, 0.2F);
        if (now >= this.lastTime2) {
            this.lastTime2 = now + 1100L + this.random.nextLong(500L);
            this.angleTracker8.set(1.0F);
            this.flag = true;
        }

        this.returnToFollowIf(now >= this.longValue2, now);
    }

    private void startRandomIdle(AnimatedPet animatedPet, Vec3d entityPos) {
        ArrayList list = new ArrayList();
        this.addIfEnabled(list, animatedPet, "Stretch", CatBehavior.Mode_nm.STRETCH);
        this.addIfEnabled(list, animatedPet, "Sit", CatBehavior.Mode_nm.SIT);
        this.addIfEnabled(list, animatedPet, "Groom", CatBehavior.Mode_nm.GROOM);
        this.addIfEnabled(list, animatedPet, "Sleep", CatBehavior.Mode_nm.SLEEP);
        this.addIfEnabled(list, animatedPet, "Chase tail", CatBehavior.Mode_nm.CHASE_TAIL);
        this.addIfEnabled(list, animatedPet, "Pounce", CatBehavior.Mode_nm.POUNCE);
        this.addIfEnabled(list, animatedPet, "Meow", CatBehavior.Mode_nm.MEOW);
        this.addIfEnabled(list, animatedPet, "Zoomies", CatBehavior.Mode_nm.ZOOM);
        if (!list.isEmpty()) {
            CatBehavior.Mode_nm state = (CatBehavior.Mode_nm)list.get(this.random.nextInt(list.size()));
            this.enterState(state, this.durationOf(state));
        }
    }

    private void tickZoomies(AnimatedPet animatedPet, Vec3d pos, long now) {
        this.clearTargets();
        this.target9 = 1.0F;
        if (this.pos2 == null || this.pos.distanceTo(this.pos2) < 0.8) {
            this.pos2 = this.openSpotNear(pos, 3.0 + this.random.nextDouble() * 3.0);
        }

        this.steer(this.heading(this.pos2, this.moveSpeed(animatedPet, 8.0) * 1.7), 0.22);
        this.faceMotion();
        this.returnToFollowIf(now >= this.longValue2, now);
    }

    public boolean isPurring() {
        return this.state == CatBehavior.Mode_nm.PURR || this.state == CatBehavior.Mode_nm.SLEEP;
    }

    private void clearTargets() {
        this.target = 0.0F;
        this.target2 = 0.0F;
        this.target3 = 0.0F;
        this.target4 = 0.0F;
        this.target5 = 0.0F;
        this.target6 = 0.0F;
        this.target7 = 0.0F;
        this.target8 = 0.0F;
        this.target9 = 0.0F;
        this.target10 = 0.0F;
    }

    private void returnToFollow() {
        this.state = CatBehavior.Mode_nm.FOLLOW;
        this.pos2 = null;
        this.longValue3 = 0L;
        this.clearTargets();
    }

    private void enterState(CatBehavior.Mode_nm state, long var2) {
        long lastTime = System.currentTimeMillis();
        this.state = state;
        this.lastTime = lastTime;
        this.longValue2 = var2 > 0L ? lastTime + var2 : Long.MAX_VALUE;
        this.pos2 = null;
        this.longValue3 = 0L;
        if (state == CatBehavior.Mode_nm.CHASE_TAIL) {
            this.floatValue11 = this.random.nextBoolean() ? 1.0F : -1.0F;
        }

        if (state == CatBehavior.Mode_nm.POUNCE) {
            float f = this.random.nextFloat() * (float) (Math.PI * 2);
            this.zero = new Vec3d(Math.cos((double)f), 0.0, Math.sin((double)f));
        }

        if (state == CatBehavior.Mode_nm.MEOW) {
            this.lastTime2 = lastTime;
        }

        if (state == CatBehavior.Mode_nm.FOLLOW) {
            this.clearTargets();
        }
    }

    private void tryMeow(AnimatedPet animatedPet, long now) {
        boolean flagx = this.state == CatBehavior.Mode_nm.FOLLOW || this.state == CatBehavior.Mode_nm.SIT;
        if (flagx && now >= this.longValue5 && animatedPet.catBehaviors.getValue("Meow")) {
            this.angleTracker8.set(1.0F);
            this.flag = true;
            this.longValue5 = now + 15000L + this.random.nextLong(25000L);
        }
    }

    @Override
    public void behave(AnimatedPet animatedPet, Vec3d pos, long now) {
        if (this.updateAttack(animatedPet, pos, now)) {
            this.clearTargets();
            this.target9 = 1.0F;
            this.target5 = this.getAttackPhase() == PetBehavior.AttackPhase.CHASE ? 0.35F : 0.0F;
            this.angleTracker8.set(Math.max(this.angleTracker8.get(), 0.7F));
        } else {
            this.tryMeow(animatedPet, now);
            switch (this.state) {
                case FOLLOW:
                    this.tickFollow(animatedPet, pos, now);
                    break;
                case STRETCH:
                    this.tickStretch(now);
                    break;
                case SIT:
                    this.tickSit(pos, now);
                    break;
                case GROOM:
                    this.tickGroom(now);
                    break;
                case SLEEP:
                    this.tickSleep(now);
                    break;
                case CHASE_TAIL:
                    this.tickChaseTail(now);
                    break;
                case POUNCE:
                    this.tickPounce(now);
                    break;
                case MEOW:
                    this.tickMeow(pos, now);
                    break;
                case ZOOM:
                    this.tickZoomies(animatedPet, pos, now);
                    break;
                case PURR:
                    this.tickPurr(pos, now);
            }
        }

        this.angleTracker.approach(this.target, 0.12F);
        this.angleTracker2.approach(this.target2, 0.08F);
        this.angleTracker3.approach(this.target3, 0.1F);
        this.angleTracker4.approach(this.target4, 0.14F);
        this.angleTracker5.approach(this.target5, 0.16F);
        this.angleTracker6.approach(this.target6, 0.14F);
        this.angleTracker7.approach(this.target7, 0.14F);
        this.angleTracker9.approach(this.target8, 0.08F);
        this.angleTracker10.approach(this.target9, 0.14F);
        this.angleTracker11.approach(this.target10, 0.2F);
        this.angleTracker12.approach(this.shouldCloseEyes(now) ? 1.0F : 0.0F, 0.15F);
        this.angleTracker8.set(this.angleTracker8.get() * 0.8F);
    }

    public boolean onPetted() {
        if (this.isEngaged()) {
            return false;
        } else if (this.state == CatBehavior.Mode_nm.PURR) {
            this.longValue2 = System.currentTimeMillis() + 5000L;
            return true;
        } else if (this.state != CatBehavior.Mode_nm.FOLLOW
            && this.state != CatBehavior.Mode_nm.SIT
            && this.state != CatBehavior.Mode_nm.SLEEP
            && this.state != CatBehavior.Mode_nm.GROOM) {
            return false;
        } else {
            this.enterState(CatBehavior.Mode_nm.PURR, 5000L);
            return true;
        }
    }

    @Override
    public void onTeleport() {
        this.returnToFollow();
    }

    @Override
    public void onEngage() {
        this.returnToFollow();
    }

    @Override
    public PetBehavior.LatchShape latchShape() {
        return LATCH_SHAPE;
    }

    public float getSit(float tickDelta) {
        return this.angleTracker.get(tickDelta);
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_nm {
        FOLLOW,
        STRETCH,
        SIT,
        GROOM,
        SLEEP,
        CHASE_TAIL,
        POUNCE,
        MEOW,
        ZOOM,
        PURR;
    }
}
