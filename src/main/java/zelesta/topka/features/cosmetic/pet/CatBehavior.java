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
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private float floatValue4;
    private float floatValue5;
    private float floatValue6;
    private float floatValue7;
    private float floatValue8;
    private float floatValue9;
    private float floatValue10;
    private CatBehavior.Mode_nm state = CatBehavior.Mode_nm.FOLLOW;
    private Vec3d vec3d;
    private Vec3d vec3d2 = Vec3d.ZERO;
    private long longValue;
    private long longValue2;
    private long longValue3;
    private long longValue4;
    private float floatValue11 = 1.0F;
    private boolean flag;
    private long longValue5;
    private long longValue6;
    private long longValue7;

    @Override
    public void reset() {
        super.reset();
        this.priv_mlq();
        this.longValue5 = System.currentTimeMillis() + 6000L + this.random.nextLong(8000L);
    }

    public void trigger(CatBehavior.Mode_nm var1) {
        this.priv_xlr(var1, this.priv_slr(var1));
    }

    public CatBehavior.Mode_nm getState() {
        return this.state;
    }

    public float getArch(float var1) {
        return this.angleTracker4.get(var1);
    }

    public boolean consumeMeow() {
        boolean flagx = this.flag;
        this.flag = false;
        return flagx;
    }

    public float getWrap(float var1) {
        return this.angleTracker9.get(var1);
    }

    public float getMouth(float var1) {
        return this.angleTracker8.get(var1);
    }

    public float getGroom(float var1) {
        return this.angleTracker6.get(var1);
    }

    public float getCrouch(float var1) {
        return this.angleTracker5.get(var1);
    }

    public float getBliss(float var1) {
        return this.angleTracker7.get(var1);
    }

    public float getLoaf(float var1) {
        return this.angleTracker2.get(var1);
    }

    public float getTailWag(float var1) {
        return this.angleTracker12.get(var1);
    }

    public float getPuff(float var1) {
        return this.angleTracker10.get(var1);
    }

    public float getWiggle(float var1) {
        return this.angleTracker11.get(var1);
    }

    public float getStretch(float var1) {
        return this.angleTracker3.get(var1);
    }

    private void priv_bblq(AnimatedPet var1, Vec3d var2, long var3) {
        this.priv_aalq();
        if (this.idleRollDue(var1, var3)) {
            this.priv_rlr(var1, var2);
            if (this.state != CatBehavior.Mode_nm.FOLLOW) {
                return;
            }
        }

        this.steer(this.followVelocity(var1, var2), 0.14);
        this.faceMotionOrPlayer();
    }

    private void priv_alr(long var1) {
        this.priv_aalq();
        this.steer(Vec3d.ZERO, 0.3);
        float f = this.priv_elr(var1);
        if (f < 0.58F) {
            this.floatValue3 = 1.0F;
            if (f > 0.2F) {
                this.angleTracker8.set(Math.max(this.angleTracker8.get(), 0.9F));
            }
        } else if (f < 0.85F) {
            this.floatValue4 = 1.0F;
        }

        this.holdHead(f < 0.58F ? 14.0F : 0.0F, 0.12F);
        this.priv_ilr(var1 >= this.longValue2, var1);
    }

    private void priv_blr(Vec3d var1, long var2) {
        this.priv_aalq();
        this.floatValue = 1.0F;
        this.floatValue8 = 1.0F;
        this.steer(Vec3d.ZERO, 0.3);
        this.faceTowards(var1);
        this.priv_ilr(var2 >= this.longValue2, var2);
    }

    private void priv_tlr(long var1) {
        this.priv_aalq();
        this.floatValue = 1.0F;
        this.floatValue6 = 1.0F;
        this.steer(Vec3d.ZERO, 0.3);
        this.holdHead(34.0F, 0.12F);
        this.priv_ilr(var1 >= this.longValue2, var1);
    }

    private long priv_slr(CatBehavior.Mode_nm var1) {
        return switch (var1) {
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

    private void priv_jlr(long var1) {
        this.priv_aalq();
        this.floatValue8 = 1.0F;
        this.floatValue9 = 0.6F;
        this.steer(Vec3d.ZERO, 0.3);
        this.bodyYaw.set(this.bodyYaw.get() + 11.0F * this.floatValue11);
        this.headYaw.approach(55.0F * this.floatValue11, 0.2F);
        this.headPitch.approach(18.0F, 0.2F);
        this.priv_ilr(var1 >= this.longValue2, var1);
    }

    private void priv_clr(long var1) {
        this.priv_aalq();
        this.floatValue2 = 1.0F;
        this.floatValue8 = 1.0F;
        this.floatValue7 = 1.0F;
        this.steer(Vec3d.ZERO, 0.3);
        this.holdHead(38.0F, 0.08F);
        this.priv_ilr(var1 >= this.longValue2, var1);
    }

    private void priv_hlr(long var1) {
        this.priv_aalq();
        if (this.longValue3 == 0L) {
            this.floatValue5 = 1.0F;
            this.floatValue10 = 1.0F;
            this.steer(Vec3d.ZERO, 0.3);
            this.faceTowards(this.pos.add(this.vec3d2));
            if (var1 >= this.longValue2) {
                this.longValue3 = var1 + 700L;
                this.smoothVel = new Vec3d(this.vec3d2.x * 0.36, 0.0, this.vec3d2.z * 0.36);
                this.startJump();
            }
        } else {
            this.floatValue9 = 0.3F;
            this.steer(Vec3d.ZERO, 0.12);
            this.faceMotion();
            this.priv_ilr(var1 >= this.longValue3, var1);
        }
    }

    private void priv_qlr(Vec3d var1, long var2) {
        this.priv_aalq();
        this.floatValue = 1.0F;
        this.floatValue8 = 0.6F;
        this.floatValue7 = 1.0F;
        this.steer(Vec3d.ZERO, 0.3);
        this.faceTowards(var1);
        this.holdHead(-16.0F, 0.1F);
        this.priv_ilr(var2 >= this.longValue2, var2);
    }

    private void priv_ilr(boolean var1, long var2) {
        if (var1) {
            this.priv_xlr(CatBehavior.Mode_nm.FOLLOW, 0L);
            this.settle(var2);
        }
    }

    private void priv_zlr(List<CatBehavior.Mode_nm> var1, AnimatedPet var2, String var3, CatBehavior.Mode_nm var4) {
        if (var2.catBehaviors.getValue(var3)) {
            var1.add(var4);
        }
    }

    private float priv_elr(long var1) {
        return Math.min(1.0F, (float)(var1 - this.longValue) / (float)(this.longValue2 - this.longValue));
    }

    private boolean priv_nlq(long var1) {
        if (this.state == CatBehavior.Mode_nm.PURR) {
            return true;
        } else {
            boolean flagx = this.state == CatBehavior.Mode_nm.FOLLOW
                || this.state == CatBehavior.Mode_nm.SIT
                || this.state == CatBehavior.Mode_nm.GROOM
                || this.state == CatBehavior.Mode_nm.MEOW;
            if (flagx && var1 >= this.longValue6) {
                this.longValue7 = var1 + 1400L + this.random.nextLong(2200L);
                this.longValue6 = this.longValue7 + 4000L + this.random.nextLong(8000L);
            }

            return flagx && var1 < this.longValue7;
        }
    }

    private void priv_klr(Vec3d var1, long var2) {
        this.priv_aalq();
        this.steer(Vec3d.ZERO, 0.3);
        this.faceTowards(var1);
        this.holdHead(-14.0F, 0.2F);
        if (var2 >= this.longValue4) {
            this.longValue4 = var2 + 1100L + this.random.nextLong(500L);
            this.angleTracker8.set(1.0F);
            this.flag = true;
        }

        this.priv_ilr(var2 >= this.longValue2, var2);
    }

    private void priv_rlr(AnimatedPet var1, Vec3d var2) {
        ArrayList arraylist = new ArrayList();
        this.priv_zlr(arraylist, var1, "Stretch", CatBehavior.Mode_nm.STRETCH);
        this.priv_zlr(arraylist, var1, "Sit", CatBehavior.Mode_nm.SIT);
        this.priv_zlr(arraylist, var1, "Groom", CatBehavior.Mode_nm.GROOM);
        this.priv_zlr(arraylist, var1, "Sleep", CatBehavior.Mode_nm.SLEEP);
        this.priv_zlr(arraylist, var1, "Chase tail", CatBehavior.Mode_nm.CHASE_TAIL);
        this.priv_zlr(arraylist, var1, "Pounce", CatBehavior.Mode_nm.POUNCE);
        this.priv_zlr(arraylist, var1, "Meow", CatBehavior.Mode_nm.MEOW);
        this.priv_zlr(arraylist, var1, "Zoomies", CatBehavior.Mode_nm.ZOOM);
        if (!arraylist.isEmpty()) {
            CatBehavior.Mode_nm catbehavior$mode_nm = (CatBehavior.Mode_nm)arraylist.get(this.random.nextInt(arraylist.size()));
            this.priv_xlr(catbehavior$mode_nm, this.priv_slr(catbehavior$mode_nm));
        }
    }

    private void priv_dlr(AnimatedPet var1, Vec3d var2, long var3) {
        this.priv_aalq();
        this.floatValue9 = 1.0F;
        if (this.vec3d == null || this.pos.distanceTo(this.vec3d) < 0.8) {
            this.vec3d = this.openSpotNear(var2, 3.0 + this.random.nextDouble() * 3.0);
        }

        this.steer(this.heading(this.vec3d, this.moveSpeed(var1, 8.0) * 1.7), 0.22);
        this.faceMotion();
        this.priv_ilr(var3 >= this.longValue2, var3);
    }

    public boolean isPurring() {
        return this.state == CatBehavior.Mode_nm.PURR || this.state == CatBehavior.Mode_nm.SLEEP;
    }

    private void priv_aalq() {
        this.floatValue = 0.0F;
        this.floatValue2 = 0.0F;
        this.floatValue3 = 0.0F;
        this.floatValue4 = 0.0F;
        this.floatValue5 = 0.0F;
        this.floatValue6 = 0.0F;
        this.floatValue7 = 0.0F;
        this.floatValue8 = 0.0F;
        this.floatValue9 = 0.0F;
        this.floatValue10 = 0.0F;
    }

    private void priv_mlq() {
        this.state = CatBehavior.Mode_nm.FOLLOW;
        this.vec3d = null;
        this.longValue3 = 0L;
        this.priv_aalq();
    }

    private void priv_xlr(CatBehavior.Mode_nm var1, long var2) {
        long i = System.currentTimeMillis();
        this.state = var1;
        this.longValue = i;
        this.longValue2 = var2 > 0L ? i + var2 : Long.MAX_VALUE;
        this.vec3d = null;
        this.longValue3 = 0L;
        if (var1 == CatBehavior.Mode_nm.CHASE_TAIL) {
            this.floatValue11 = this.random.nextBoolean() ? 1.0F : -1.0F;
        }

        if (var1 == CatBehavior.Mode_nm.POUNCE) {
            float f = this.random.nextFloat() * (float) (Math.PI * 2);
            this.vec3d2 = new Vec3d(Math.cos((double)f), 0.0, Math.sin((double)f));
        }

        if (var1 == CatBehavior.Mode_nm.MEOW) {
            this.longValue4 = i;
        }

        if (var1 == CatBehavior.Mode_nm.FOLLOW) {
            this.priv_aalq();
        }
    }

    private void priv_ylq(AnimatedPet var1, long var2) {
        boolean flagx = this.state == CatBehavior.Mode_nm.FOLLOW || this.state == CatBehavior.Mode_nm.SIT;
        if (flagx && var2 >= this.longValue5 && var1.catBehaviors.getValue("Meow")) {
            this.angleTracker8.set(1.0F);
            this.flag = true;
            this.longValue5 = var2 + 15000L + this.random.nextLong(25000L);
        }
    }

    @Override
    public void behave(AnimatedPet var1, Vec3d var2, long var3) {
        if (this.updateAttack(var1, var2, var3)) {
            this.priv_aalq();
            this.floatValue9 = 1.0F;
            this.floatValue5 = this.getAttackPhase() == PetBehavior.AttackPhase.CHASE ? 0.35F : 0.0F;
            this.angleTracker8.set(Math.max(this.angleTracker8.get(), 0.7F));
        } else {
            this.priv_ylq(var1, var3);
            switch (this.state) {
                case FOLLOW:
                    this.priv_bblq(var1, var2, var3);
                    break;
                case STRETCH:
                    this.priv_alr(var3);
                    break;
                case SIT:
                    this.priv_blr(var2, var3);
                    break;
                case GROOM:
                    this.priv_tlr(var3);
                    break;
                case SLEEP:
                    this.priv_clr(var3);
                    break;
                case CHASE_TAIL:
                    this.priv_jlr(var3);
                    break;
                case POUNCE:
                    this.priv_hlr(var3);
                    break;
                case MEOW:
                    this.priv_klr(var2, var3);
                    break;
                case ZOOM:
                    this.priv_dlr(var1, var2, var3);
                    break;
                case PURR:
                    this.priv_qlr(var2, var3);
            }
        }

        this.angleTracker.approach(this.floatValue, 0.12F);
        this.angleTracker2.approach(this.floatValue2, 0.08F);
        this.angleTracker3.approach(this.floatValue3, 0.1F);
        this.angleTracker4.approach(this.floatValue4, 0.14F);
        this.angleTracker5.approach(this.floatValue5, 0.16F);
        this.angleTracker6.approach(this.floatValue6, 0.14F);
        this.angleTracker7.approach(this.floatValue7, 0.14F);
        this.angleTracker9.approach(this.floatValue8, 0.08F);
        this.angleTracker10.approach(this.floatValue9, 0.14F);
        this.angleTracker11.approach(this.floatValue10, 0.2F);
        this.angleTracker12.approach(this.priv_nlq(var3) ? 1.0F : 0.0F, 0.15F);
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
            this.priv_xlr(CatBehavior.Mode_nm.PURR, 5000L);
            return true;
        }
    }

    @Override
    public void onTeleport() {
        this.priv_mlq();
    }

    @Override
    public void onEngage() {
        this.priv_mlq();
    }

    @Override
    public PetBehavior.LatchShape latchShape() {
        return LATCH_SHAPE;
    }

    public float getSit(float var1) {
        return this.angleTracker.get(var1);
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
