package zelesta.topka.features.cosmetic.pet;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Direction.Axis;
import zelesta.topka.features.module.impl.render.AnimatedPet;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.math.AngleTracker;

@Environment(EnvType.CLIENT)
public abstract class PetBehavior implements IMinecraft {
    private static final double DOUBLE_VALUE = 0.32;
    private static final double DOUBLE_VALUE_2 = 0.08;
    private static final double DOUBLE_VALUE_3 = 0.98;
    private static final double DOUBLE_VALUE_4 = 0.3;
    private static final double DOUBLE_VALUE_5 = 0.5;
    private static final double DOUBLE_VALUE_6 = 0.6;
    private static final double DOUBLE_VALUE_7 = 1.0E-4;
    private static final double DOUBLE_VALUE_8 = 0.08;
    private static final double DOUBLE_VALUE_9 = 0.72;
    private static final double DOUBLE_VALUE_10 = 0.16;
    private static final double DOUBLE_VALUE_11 = 1.0;
    private static final double DOUBLE_VALUE_12 = 3.0;
    private static final double DOUBLE_VALUE_13 = 2.0;
    private static final double DOUBLE_VALUE_14 = 0.3;
    private static final double DOUBLE_VALUE_15 = 0.75;
    private static final double DOUBLE_VALUE_16 = 0.02;
    private static final double DOUBLE_VALUE_17 = 0.24;
    private static final double DOUBLE_VALUE_18 = 0.8;
    private static final int INT_VALUE = 12;
    private static final int INT_VALUE_2 = 24;
    private static final double DOUBLE_VALUE_19 = 70.0;
    private static final int INT_VALUE_3 = 2;
    private static final float FLOAT_VALUE = 0.0625F;
    private static final float FLOAT_VALUE_2 = 1.25F;
    private static final long LONG_VALUE = 4000L;
    private static final double DOUBLE_VALUE_20 = 1.8;
    private static final double DOUBLE_VALUE_21 = 0.42;
    private static final double DOUBLE_VALUE_22 = 0.3;
    private static final double DOUBLE_VALUE_23 = 1.4;
    private static final double DOUBLE_VALUE_24 = 0.35;
    private static final double DOUBLE_VALUE_25 = 4.0;
    private static final long LONG_VALUE_2 = 190L;
    public final Random random = new Random();
    private final List<AngleTracker> list = new ArrayList<>();
    public final AngleTracker bodyYaw = this.channel(true);
    public final AngleTracker headYaw = this.channel(false);
    public final AngleTracker headPitch = this.channel(false);
    public final AngleTracker limbSwing = this.channel(false);
    public final AngleTracker limbSwingAmount = this.channel(false);
    private final AngleTracker angleTracker = this.channel(false);
    private final AngleTracker angleTracker2 = this.channel(false);
    private final AngleTracker angleTracker3 = this.channel(false);
    private LivingEntity prey;
    private PetBehavior.AttackPhase attackPhase = PetBehavior.AttackPhase.NONE;
    private long longValue;
    private long longValue2;
    private long longValue3;
    private long longValue4;
    private boolean flag;
    private Vec3d attachPoint = Vec3d.ZERO;
    public Vec3d pos;
    public Vec3d prevPos;
    public Vec3d motion = Vec3d.ZERO;
    public Vec3d smoothVel = Vec3d.ZERO;
    public double velY;
    public int age;
    public boolean onGround;
    private int intValue;
    private int intValue2;
    private int intValue3;
    private double doubleValue = 1.0;
    private int intValue4;
    private boolean flag2;
    public long nextRollAt;

    public void reset() {
        this.pos = null;
        this.prevPos = null;
        this.motion = Vec3d.ZERO;
        this.smoothVel = Vec3d.ZERO;
        this.velY = 0.0;
        this.onGround = false;
        this.intValue = 0;
        this.intValue2 = 0;
        this.intValue3 = 0;
        this.intValue4 = 0;
        this.prey = null;
        this.attackPhase = PetBehavior.AttackPhase.NONE;
        this.list.forEach(var0 -> var0.snap(0.0F));
        this.bodyYaw.snap(mc.player == null ? 0.0F : mc.player.getYaw());
        this.nextRollAt = System.currentTimeMillis() + 1500L;
    }

    public AngleTracker channel(boolean var1) {
        AngleTracker angletracker = new AngleTracker(var1);
        this.list.add(angletracker);
        return angletracker;
    }

    public final void tick() {
        AnimatedPet animatedpet = AnimatedPet.get();
        if (mc.player != null && mc.world != null && animatedpet != null) {
            this.age++;
            this.list.forEach(AngleTracker::begin);
            long i = System.currentTimeMillis();
            Vec3d vec3d = mc.player.getEntityPos();
            if (this.pos == null) {
                this.priv_mlu(vec3d);
                this.nextRollAt = i + 1500L;
            }

            this.prevPos = this.pos;
            if (this.pos.distanceTo(vec3d) > (double)animatedpet.maxDistance.getValue().floatValue()) {
                this.priv_mlu(vec3d);
                this.onTeleport();
                this.nextRollAt = i + 2000L;
            }

            this.behave(animatedpet, vec3d, i);
            this.limbTick();
            this.motion = new Vec3d(this.motion.x * 0.86, 0.0, this.motion.z * 0.86);
        }
    }

    public float getLatch(float var1) {
        return this.angleTracker2.get(var1);
    }

    public void settle(long var1) {
        this.nextRollAt = var1 + 2500L + this.random.nextLong(4000L);
    }

    private boolean priv_elu(AnimatedPet var1, Vec3d var2, long var3) {
        return this.prey == null
            || !this.prey.isAlive()
            || this.prey.isRemoved()
            || var3 >= this.longValue
            || this.prey.getEntityPos().distanceTo(var2) > (double)var1.biteRange.getValue().floatValue() + 4.0;
    }

    private void priv_glu(AnimatedPet var1, Vec3d var2, long var3) {
        PetBehavior.LatchShape petbehavior$latchshape = this.latchShape();
        float f = var1.scale.getValue();
        Vec3d vec3d = new Vec3d(var2.x - this.pos.x, 0.0, var2.z - this.pos.z);
        Vec3d vec3d1 = vec3d.lengthSquared() < 1.0E-4
            ? new Vec3d(-Math.sin(Math.toRadians((double)this.bodyYaw.get())), 0.0, Math.cos(Math.toRadians((double)this.bodyYaw.get())))
            : vec3d.normalize();
        double d0 = (double)(this.prey.getHeight() * petbehavior$latchshape.heightFraction());
        this.attachPoint = new Vec3d(
            var2.x - vec3d1.x * (double)this.prey.getWidth() * 0.5,
            var2.y + d0,
            var2.z - vec3d1.z * (double)this.prey.getWidth() * 0.5
        );
        double d1 = (double)(petbehavior$latchshape.hangLength() * 0.0625F * f);
        double d2 = MathHelper.clamp((d0 - 0.03) / d1, -1.0, 1.0);
        float f1 = MathHelper.clamp((float)Math.asin(d2) - petbehavior$latchshape.hangAngle(), 0.0F, petbehavior$latchshape.maxPitch());
        this.angleTracker3.approach(f1, 0.35F);
        double d3 = Math.max(var2.y, this.attachPoint.y - (double)(petbehavior$latchshape.pivotUp() * 0.0625F * f));
        Vec3d vec3d2 = new Vec3d(
            this.attachPoint.x - vec3d1.x * (double)petbehavior$latchshape.pivotForward() * 0.0625 * (double)f,
            d3,
            this.attachPoint.z - vec3d1.z * (double)petbehavior$latchshape.pivotForward() * 0.0625 * (double)f
        );
        this.pos = lerpVec(this.pos, vec3d2, 0.55);
        this.smoothVel = Vec3d.ZERO;
        this.motion = Vec3d.ZERO;
        this.velY = 0.0;
        this.onGround = false;
        this.bodyYaw.approachAngle(yawOf(vec3d1), 0.5F);
        this.headYaw.approach(0.0F, 0.4F);
        this.headPitch.approach(0.0F, 0.4F);
        if (var3 >= this.longValue4) {
            this.longValue4 = var3 + 190L;
            this.flag = true;
        }

        if (var3 >= this.longValue3) {
            this.smoothVel = new Vec3d(-vec3d1.x * 0.18, 0.0, -vec3d1.z * 0.18);
            this.velY = 0.18;
            this.priv_ilu(PetBehavior.AttackPhase.DROP, var3, var3 + 650L);
        }
    }

    private double priv_ulu(Vec3d var1) {
        double d0 = Math.hypot(var1.x - this.pos.x, var1.z - this.pos.z);
        return d0 - (double)this.prey.getWidth() * 0.5;
    }

    public abstract void behave(AnimatedPet var1, Vec3d var2, long var3);

    public boolean isEngaged() {
        return this.attackPhase != PetBehavior.AttackPhase.NONE;
    }

    private void priv_olu(Vec3d var1, long var2) {
        this.steer(this.heading(var1, 0.3), 0.3);
        this.faceTowards(var1);
        if (this.priv_ulu(var1) < 0.35) {
            this.priv_ilu(PetBehavior.AttackPhase.LATCH, var2, var2 + 700L + this.random.nextLong(500L));
            this.longValue4 = var2;
        } else if (this.onGround && var2 - this.longValue2 > 200L || var2 >= this.longValue3) {
            this.priv_ilu(PetBehavior.AttackPhase.CHASE, var2, Long.MAX_VALUE);
        }
    }

    private void priv_flu(Vec3d var1, long var2) {
        this.steer(Vec3d.ZERO, 0.08);
        this.faceTowards(var1);
        if (this.onGround && var2 >= this.longValue3) {
            this.priv_ilu(PetBehavior.AttackPhase.CHASE, var2, Long.MAX_VALUE);
        }
    }

    public double moveSpeed(AnimatedPet var1, double var2) {
        double d0 = var2 > 7.0 ? 0.46 : 0.34;
        return d0 * (double)var1.speed.getValue().floatValue();
    }

    public static Vec3d lerpVec(Vec3d var0, Vec3d var1, double var2) {
        return new Vec3d(
            var0.x + (var1.x - var0.x) * var2,
            var0.y + (var1.y - var0.y) * var2,
            var0.z + (var1.z - var0.z) * var2
        );
    }

    public float getLeap(float var1) {
        return this.angleTracker.get(var1);
    }

    private static Vec3d priv_wlu(Vec3d var0, double var1) {
        double d0 = Math.toRadians(var1);
        double d1 = Math.cos(d0);
        double d2 = Math.sin(d0);
        return new Vec3d(var0.x * d1 - var0.z * d2, 0.0, var0.x * d2 + var0.z * d1);
    }

    public Vec3d getPos() {
        return this.pos == null ? Vec3d.ZERO : this.pos;
    }

    public Vec3d getPos(float var1) {
        if (this.pos == null) {
            return Vec3d.ZERO;
        } else {
            Vec3d vec3d = this.prevPos == null ? this.pos : this.prevPos;
            return new Vec3d(
                MathHelper.lerp((double)var1, vec3d.x, this.pos.x),
                MathHelper.lerp((double)var1, vec3d.y, this.pos.y),
                MathHelper.lerp((double)var1, vec3d.z, this.pos.z)
            );
        }
    }

    private static double priv_aalu(double var0) {
        double d0 = 0.0;

        for (double d1 = (var0 - 0.08) * 0.98; d1 > 0.0; d1 = (d1 - 0.08) * 0.98) {
            d0 += d1;
        }

        return d0;
    }

    public boolean grounded() {
        return this.onGround;
    }

    private static double priv_ylu(double var0) {
        double d0 = 0.5;

        while (priv_aalu(d0) < var0 && d0 < 0.75) {
            d0 += 0.02;
        }

        return d0;
    }

    public void limbTick() {
        float f = (float)this.motion.horizontalLength();
        this.limbSwingAmount.approach(Math.min(1.0F, f * 4.0F), 0.3F);
        this.limbSwing.set(this.limbSwing.get() + Math.min(f * this.strideLength(), 1.25F));
        int i = (int)Math.floor((double)(this.limbSwing.get() / (float) Math.PI));
        if (i != this.intValue4) {
            this.intValue4 = i;
            this.flag2 = this.onGround && this.limbSwingAmount.get() > 0.2F;
        }
    }

    public boolean isSolid(double var1, double var3, double var5) {
        if (mc.world == null) {
            return false;
        } else {
            BlockPos blockpos = BlockPos.ofFloored(var1, var3, var5);
            VoxelShape voxelshape = mc.world.getBlockState(blockpos).getCollisionShape(mc.world, blockpos);
            return !voxelshape.isEmpty() && var3 < (double)blockpos.getY() + voxelshape.getMax(Axis.Y) - 1.0E-4;
        }
    }

    private boolean priv_nlu(double var1, double var3, double var5) {
        return mc.world == null
            ? true
            : !this.isSolid(var1, var3 + 0.1, var5)
                && !this.isSolid(var1, var3 + 0.55, var5)
                && !this.isSolid(var1 + 0.32, var3 + 0.1, var5 + 0.32)
                && !this.isSolid(var1 - 0.32, var3 + 0.1, var5 - 0.32)
                && !this.isSolid(var1 + 0.32, var3 + 0.1, var5 - 0.32)
                && !this.isSolid(var1 - 0.32, var3 + 0.1, var5 + 0.32);
    }

    private double priv_llu(double var1, double var3) {
        double d0 = Math.hypot(var1, var3);
        if (d0 < 1.0E-6) {
            return -999.0;
        } else {
            double d1 = -999.0;

            for (double d2 = 0.4; d2 <= 0.72; d2 += 0.16) {
                double d3 = this.priv_alv(this.pos.x + var1 / d0 * d2, this.pos.y, this.pos.z + var3 / d0 * d2, 2.0);
                d1 = Math.max(d1, d3);
            }

            return d1;
        }
    }

    public static float yawOf(Vec3d var0) {
        return (float)Math.toDegrees(Math.atan2(-var0.x, var0.z));
    }

    private void priv_mlu(Vec3d var1) {
        Vec3d vec3d = this.behindPlayer(var1, 1.2);
        this.pos = this.priv_nlu(vec3d.x, vec3d.y, vec3d.z) ? vec3d : var1;
        this.prevPos = this.pos;
        this.motion = Vec3d.ZERO;
        this.smoothVel = Vec3d.ZERO;
        this.velY = 0.0;
        this.onGround = false;
    }

    public void holdHead(float var1, float var2) {
        this.headPitch.approach(var1, var2);
        this.headYaw.approach(0.0F, var2);
    }

    private double priv_bblu(double var1, double var3, double var5) {
        double d0 = this.priv_alv(var1, var3, var5, 1.0);
        d0 = Math.max(d0, this.priv_alv(var1 + 0.24, var3, var5 + 0.24, 1.0));
        d0 = Math.max(d0, this.priv_alv(var1 - 0.24, var3, var5 - 0.24, 1.0));
        d0 = Math.max(d0, this.priv_alv(var1 + 0.24, var3, var5 - 0.24, 1.0));
        return Math.max(d0, this.priv_alv(var1 - 0.24, var3, var5 + 0.24, 1.0));
    }

    public void faceMotion() {
        if (this.motion.horizontalLength() > 0.01) {
            this.bodyYaw.approachAngle(yawOf(this.motion), 0.18F);
        }

        this.trackHead();
    }

    private double priv_alv(double var1, double var3, double var5, double var7) {
        if (mc.world == null) {
            return -999.0;
        } else {
            for (double d0 = -var7 - 0.25; d0 <= 4.0; d0 += 0.25) {
                BlockPos blockpos = BlockPos.ofFloored(var1, var3 - d0 - 0.1, var5);
                VoxelShape voxelshape = mc.world.getBlockState(blockpos).getCollisionShape(mc.world, blockpos);
                if (!voxelshape.isEmpty()) {
                    double d1 = (double)blockpos.getY() + voxelshape.getMax(Axis.Y);
                    if (d1 <= var3 + var7 + 0.06 && !this.isSolid(var1, d1 + 0.1, var5) && !this.isSolid(var1, d1 + 0.55, var5)) {
                        return d1;
                    }
                }
            }

            return -999.0;
        }
    }

    public boolean isSpawned() {
        return this.pos != null;
    }

    public void onTeleport() {
    }

    public void onEngage() {
    }

    public LivingEntity getPrey() {
        return this.prey;
    }

    public void engage(LivingEntity var1) {
        if (this.pos != null) {
            long i = System.currentTimeMillis();
            boolean flagx = this.attackPhase == PetBehavior.AttackPhase.NONE || this.prey != var1;
            this.prey = var1;
            this.longValue = i + 4000L;
            if (flagx) {
                this.priv_ilu(PetBehavior.AttackPhase.CHASE, i, Long.MAX_VALUE);
                this.onEngage();
            }
        }
    }

    private void priv_plu(double var1) {
        if (this.onGround) {
            this.velY = var1;
            this.onGround = false;
        }
    }

    public void steer(Vec3d var1, double var2) {
        this.steer(var1, var2, false);
    }

    public void steer(Vec3d var1, double var2, boolean var4) {
        this.smoothVel = lerpVec(this.smoothVel, var1, var2);
        this.motion = new Vec3d(this.smoothVel.x, 0.0, this.smoothVel.z);
        this.moveHorizontal(var4);
        this.moveVertical(var4);
    }

    public void trackHead() {
        if (mc.player != null) {
            Vec3d vec3d = mc.options.getPerspective().isFirstPerson() ? mc.player.getEyePos() : mc.gameRenderer.getCamera().getCameraPos();
            Vec3d vec3d1 = this.pos.add(0.0, 0.55, 0.0);
            double d0 = vec3d.x - vec3d1.x;
            double d1 = vec3d.y - vec3d1.y;
            double d2 = vec3d.z - vec3d1.z;
            float f = (float)Math.toDegrees(Math.atan2(-d0, d2));
            float f1 = (float)(-Math.toDegrees(Math.atan2(d1, Math.sqrt(d0 * d0 + d2 * d2))));
            float f2 = MathHelper.wrapDegrees(this.bodyYaw.get() - f);
            f2 = MathHelper.clamp(f2, -this.headYawLimit(), this.headYawLimit());
            f1 = MathHelper.clamp(f1, -30.0F, 30.0F);
            this.headYaw.approach(f2, 0.18F);
            this.headPitch.approach(f1, 0.18F);
        }
    }

    public void startJump() {
        this.priv_plu(0.3);
    }

    public Vec3d heading(Vec3d var1, double var2) {
        Vec3d vec3d = new Vec3d(var1.x - this.pos.x, 0.0, var1.z - this.pos.z);
        if (vec3d.lengthSquared() < 1.0E-6) {
            return Vec3d.ZERO;
        } else {
            Vec3d vec3d1 = vec3d.normalize();
            return new Vec3d(vec3d1.x * var2, 0.0, vec3d1.z * var2);
        }
    }

    public float getBodyYaw(float var1) {
        return this.bodyYaw.get(var1);
    }

    public float getBodyYaw() {
        return this.bodyYaw.get();
    }

    public abstract PetBehavior.LatchShape latchShape();

    private void priv_ilu(PetBehavior.AttackPhase var1, long var2, long var4) {
        this.attackPhase = var1;
        this.longValue2 = var2;
        this.longValue3 = var4;
    }

    private void priv_vlu(AnimatedPet var1, Vec3d var2, long var3) {
        this.steer(this.heading(var2, this.moveSpeed(var1, 8.0) * 1.8), 0.3);
        this.faceTowards(var2);
        if (this.onGround && this.priv_ulu(var2) < 1.4 * (double)var1.scale.getValue().floatValue()) {
            this.velY = 0.42;
            this.onGround = false;
            this.smoothVel = this.heading(var2, 0.3);
            this.priv_ilu(PetBehavior.AttackPhase.LEAP, var3, var3 + 1200L);
        }
    }

    public float getHeadYaw(float var1) {
        return this.headYaw.get(var1);
    }

    public Vec3d getSmoothVel() {
        return this.smoothVel;
    }

    public boolean updateAttack(AnimatedPet var1, Vec3d var2, long var3) {
        if (this.attackPhase != PetBehavior.AttackPhase.NONE && this.priv_elu(var1, var2, var3)) {
            this.prey = null;
            this.attackPhase = PetBehavior.AttackPhase.NONE;
            this.settle(var3);
        }

        boolean flagx = this.attackPhase != PetBehavior.AttackPhase.NONE;
        this.angleTracker.approach(!this.onGround && this.attackPhase != PetBehavior.AttackPhase.LATCH ? 1.0F : 0.0F, 0.35F);
        this.angleTracker2.approach(this.attackPhase == PetBehavior.AttackPhase.LATCH ? 1.0F : 0.0F, 0.45F);
        if (!flagx) {
            this.angleTracker3.approach(0.0F, 0.3F);
            return false;
        } else {
            Vec3d vec3d = this.prey.getEntityPos();
            switch (this.attackPhase) {
                case CHASE:
                    this.priv_vlu(var1, vec3d, var3);
                    break;
                case LEAP:
                    this.priv_olu(vec3d, var3);
                    break;
                case LATCH:
                    this.priv_glu(var1, vec3d, var3);
                    break;
                case DROP:
                    this.priv_flu(vec3d, var3);
            }

            return true;
        }
    }

    public void faceMotionOrPlayer() {
        if (this.motion.horizontalLength() > 0.015) {
            this.bodyYaw.approachAngle(yawOf(this.motion), 0.16F);
        } else if (mc.player != null) {
            Vec3d vec3d = mc.player.getEntityPos().subtract(this.pos);
            if (vec3d.horizontalLength() > 0.5) {
                this.bodyYaw.approachAngle(yawOf(vec3d), 0.05F);
            }
        }

        this.trackHead();
    }

    public float getHeadPitch(float var1) {
        return this.headPitch.get(var1);
    }

    public Vec3d followVelocity(AnimatedPet var1, Vec3d var2) {
        Vec3d vec3d = this.followAnchor(var2);
        double d0 = this.pos.distanceTo(vec3d);
        double d1 = MathHelper.clamp((d0 - 0.4) / 1.1, 0.0, 1.0);
        Vec3d vec3d1 = this.heading(vec3d, this.moveSpeed(var1, d0) * d1);
        if (d0 < 0.8) {
            this.intValue3 = 0;
        }

        if (this.intValue2 > 0) {
            this.intValue2--;
            return priv_wlu(vec3d1, this.doubleValue * 70.0);
        } else {
            boolean flagx = vec3d1.lengthSquared() > 0.0025 && this.motion.horizontalLength() < 0.02;
            this.intValue = flagx ? this.intValue + 1 : 0;
            if (this.intValue > 12) {
                this.intValue = 0;
                this.intValue2 = 24;
                this.doubleValue = -this.doubleValue;
                this.intValue3++;
                if (this.intValue3 > 2 && this.pos.distanceTo(var2) > 3.0) {
                    this.priv_mlu(var2);
                    this.intValue3 = 0;
                    this.intValue2 = 0;
                }
            }

            return vec3d1;
        }
    }

    public float headYawLimit() {
        return 70.0F;
    }

    public void moveHorizontal(boolean var1) {
        double d0 = this.motion.x;
        double d1 = this.motion.z;
        boolean flagx = this.isSolid(this.pos.x, this.pos.y + 0.2, this.pos.z);
        if (!var1 && !flagx && !this.priv_nlu(this.pos.x + d0, this.pos.y, this.pos.z + d1)) {
            double d2 = this.priv_llu(d0, d1);
            if (d2 > this.pos.y + 1.0E-4) {
                this.priv_plu(priv_ylu(d2 - this.pos.y + 0.3));
                d0 = 0.0;
                d1 = 0.0;
                this.motion = Vec3d.ZERO;
            } else if (this.priv_nlu(this.pos.x + d0, this.pos.y, this.pos.z)) {
                d1 = 0.0;
                this.motion = new Vec3d(this.motion.x, 0.0, 0.0);
            } else if (this.priv_nlu(this.pos.x, this.pos.y, this.pos.z + d1)) {
                d0 = 0.0;
                this.motion = new Vec3d(0.0, 0.0, this.motion.z);
            } else {
                d0 = 0.0;
                d1 = 0.0;
                this.motion = Vec3d.ZERO;
            }
        }

        this.pos = new Vec3d(this.pos.x + d0, this.pos.y, this.pos.z + d1);
    }

    public Vec3d openSpotNear(Vec3d var1, double var2) {
        for (int i = 0; i < 10; i++) {
            float f = this.random.nextFloat() * 360.0F;
            double d0 = var2 * (0.7 + this.random.nextDouble() * 0.5);
            double d1 = var1.x + Math.cos(Math.toRadians((double)f)) * d0;
            double d2 = var1.z + Math.sin(Math.toRadians((double)f)) * d0;
            if (this.priv_nlu(d1, var1.y, d2)) {
                return new Vec3d(d1, var1.y, d2);
            }
        }

        float f1 = this.random.nextFloat() * 360.0F;
        return new Vec3d(
            var1.x + Math.cos(Math.toRadians((double)f1)) * var2, var1.y, var1.z + Math.sin(Math.toRadians((double)f1)) * var2
        );
    }

    public boolean consumeStrike() {
        boolean flagx = this.flag;
        this.flag = false;
        return flagx;
    }

    public void faceTowards(Vec3d var1) {
        Vec3d vec3d = var1.subtract(this.pos);
        if (vec3d.horizontalLength() > 0.05) {
            this.bodyYaw.approachAngle(yawOf(vec3d), 0.3F);
        }

        this.trackHead();
    }

    public Vec3d getAttachPoint() {
        return this.attachPoint;
    }

    public PetBehavior.AttackPhase getAttackPhase() {
        return this.attackPhase;
    }

    public float getLatchPitch(float var1) {
        return this.angleTracker3.get(var1);
    }

    public double fixedHeight() {
        return Double.NaN;
    }

    public float getLimbSwing(float var1) {
        return this.limbSwing.get(var1);
    }

    public boolean idleRollDue(AnimatedPet var1, long var2) {
        if (var2 < this.nextRollAt) {
            return false;
        } else {
            this.nextRollAt = var2 + (long)(var1.idleInterval.getValue() * 1000.0F) + this.random.nextLong(4000L);
            return true;
        }
    }

    public void moveVertical(boolean var1) {
        AnimatedPet animatedpet = AnimatedPet.get();
        double d0 = this.priv_bblu(this.pos.x, this.pos.y, this.pos.z);
        double d1 = (d0 > -900.0 ? d0 : mc.player.getY()) + (double)animatedpet.hoverHeight.getValue().floatValue();
        double d2 = this.fixedHeight();
        if (!Double.isNaN(d2)) {
            d1 = d2;
        }

        if (var1) {
            this.pos = new Vec3d(this.pos.x, MathHelper.lerp(0.25, this.pos.y, d1), this.pos.z);
            this.velY = 0.0;
            this.onGround = true;
        } else {
            this.velY = (this.velY - 0.08) * 0.98;
            double d3 = this.pos.y + this.velY;
            if (this.velY > 0.0 && this.isSolid(this.pos.x, d3 + 0.6, this.pos.z)) {
                this.velY = 0.0;
                d3 = this.pos.y;
            }

            this.onGround = d3 <= d1;
            if (this.onGround) {
                d3 = d1;
                this.velY = 0.0;
            }

            this.pos = new Vec3d(this.pos.x, d3, this.pos.z);
        }
    }

    public boolean consumeStep() {
        boolean flagx = this.flag2;
        this.flag2 = false;
        return flagx;
    }

    public float getLimbSwingAmount(float var1) {
        return this.limbSwingAmount.get(var1);
    }

    public Vec3d followAnchor(Vec3d var1) {
        float f = (float)Math.toRadians((double)mc.player.getYaw());
        double d0 = Math.sin((double)this.age * 0.008) * 0.9;
        double d1 = 0.9 + Math.sin((double)this.age * 0.005) * 0.3;
        double d2 = -Math.sin((double)f) * d1 + Math.cos((double)f) * d0;
        double d3 = Math.cos((double)f) * d1 + Math.sin((double)f) * d0;
        return new Vec3d(var1.x + d2, var1.y, var1.z + d3);
    }

    public float strideLength() {
        return 3.6F;
    }

    public Vec3d behindPlayer(Vec3d var1, double var2) {
        float f = (float)Math.toRadians((double)(mc.player.getYaw() + 140.0F));
        return new Vec3d(var1.x + Math.cos((double)f) * var2, var1.y, var1.z + Math.sin((double)f) * var2);
    }

    @Environment(EnvType.CLIENT)
    public static enum AttackPhase {
        NONE,
        CHASE,
        LEAP,
        LATCH,
        DROP;
    }

    @Environment(EnvType.CLIENT)
    public static record LatchShape(float pivotUp, float pivotForward, float hangLength, float hangAngle, float maxPitch, float heightFraction) {
    }
}
