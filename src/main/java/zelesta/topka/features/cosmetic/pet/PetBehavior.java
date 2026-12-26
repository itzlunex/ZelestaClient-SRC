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
    private static final float FLOAT_VALUE_2 = 0.0625F;
    private static final float FLOAT_VALUE_3 = 1.25F;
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
    private final AngleTracker angleTracker13 = this.channel(false);
    private final AngleTracker angleTracker14 = this.channel(false);
    private final AngleTracker angleTracker15 = this.channel(false);
    private LivingEntity prey;
    private PetBehavior.AttackPhase none = PetBehavior.AttackPhase.NONE;
    private long longValue;
    private long lastTime3;
    private long maxValue;
    private long lastTime4;
    private boolean flag2;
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
    private boolean flag3;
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
        this.none = PetBehavior.AttackPhase.NONE;
        this.list.forEach(angleTracker -> angleTracker.snap(0.0F));
        this.bodyYaw.snap(mc.player == null ? 0.0F : mc.player.getYaw());
        this.nextRollAt = System.currentTimeMillis() + 1500L;
    }

    public AngleTracker channel(boolean var1) {
        AngleTracker angleTracker = new AngleTracker(var1);
        this.list.add(angleTracker);
        return angleTracker;
    }

    public final void tick() {
        AnimatedPet animatedPet = AnimatedPet.get();
        if (mc.player != null && mc.world != null && animatedPet != null) {
            this.age++;
            this.list.forEach(AngleTracker::begin);
            long now = System.currentTimeMillis();
            Vec3d entityPos = mc.player.getEntityPos();
            if (this.pos == null) {
                this.teleportBehindPlayer(entityPos);
                this.nextRollAt = now + 1500L;
            }

            this.prevPos = this.pos;
            if (this.pos.distanceTo(entityPos) > (double)animatedPet.maxDistance.getValue().floatValue()) {
                this.teleportBehindPlayer(entityPos);
                this.onTeleport();
                this.nextRollAt = now + 2000L;
            }

            this.behave(animatedPet, entityPos, now);
            this.limbTick();
            this.motion = new Vec3d(this.motion.x * 0.86, 0.0, this.motion.z * 0.86);
        }
    }

    public float getLatch(float tickDelta) {
        return this.angleTracker14.get(tickDelta);
    }

    public void settle(long now) {
        this.nextRollAt = now + 2500L + this.random.nextLong(4000L);
    }

    private boolean isPreyLost(AnimatedPet animatedPet, Vec3d pos, long now) {
        return this.prey == null
            || !this.prey.isAlive()
            || this.prey.isRemoved()
            || now >= this.longValue
            || this.prey.getEntityPos().distanceTo(pos) > (double)animatedPet.biteRange.getValue().floatValue() + 4.0;
    }

    private void tickLatched(AnimatedPet animatedPet, Vec3d entityPos, long now) {
        PetBehavior.LatchShape latchShape = this.latchShape();
        float scale = animatedPet.scale.getValue();
        Vec3d vec = new Vec3d(entityPos.x - this.pos.x, 0.0, entityPos.z - this.pos.z);
        Vec3d motion = vec.lengthSquared() < 1.0E-4
            ? new Vec3d(-Math.sin(Math.toRadians((double)this.bodyYaw.get())), 0.0, Math.cos(Math.toRadians((double)this.bodyYaw.get())))
            : vec.normalize();
        double d0 = (double)(this.prey.getHeight() * latchShape.heightFraction());
        this.attachPoint = new Vec3d(
            entityPos.x - motion.x * (double)this.prey.getWidth() * 0.5,
            entityPos.y + d0,
            entityPos.z - motion.z * (double)this.prey.getWidth() * 0.5
        );
        double d1 = (double)(latchShape.hangLength() * 0.0625F * scale);
        double clamped = MathHelper.clamp((d0 - 0.03) / d1, -1.0, 1.0);
        float clamped2 = MathHelper.clamp((float)Math.asin(clamped) - latchShape.hangAngle(), 0.0F, latchShape.maxPitch());
        this.angleTracker15.approach(clamped2, 0.35F);
        double d3 = Math.max(entityPos.y, this.attachPoint.y - (double)(latchShape.pivotUp() * 0.0625F * scale));
        Vec3d zero = new Vec3d(
            this.attachPoint.x - motion.x * (double)latchShape.pivotForward() * 0.0625 * (double)scale,
            d3,
            this.attachPoint.z - motion.z * (double)latchShape.pivotForward() * 0.0625 * (double)scale
        );
        this.pos = lerpVec(this.pos, zero, 0.55);
        this.smoothVel = Vec3d.ZERO;
        this.motion = Vec3d.ZERO;
        this.velY = 0.0;
        this.onGround = false;
        this.bodyYaw.approachAngle(yawOf(motion), 0.5F);
        this.headYaw.approach(0.0F, 0.4F);
        this.headPitch.approach(0.0F, 0.4F);
        if (now >= this.lastTime4) {
            this.lastTime4 = now + 190L;
            this.flag2 = true;
        }

        if (now >= this.maxValue) {
            this.smoothVel = new Vec3d(-motion.x * 0.18, 0.0, -motion.z * 0.18);
            this.velY = 0.18;
            this.setAttackPhase(PetBehavior.AttackPhase.DROP, now, now + 650L);
        }
    }

    private double distanceToPrey(Vec3d pos) {
        double length = Math.hypot(pos.x - this.pos.x, pos.z - this.pos.z);
        return length - (double)this.prey.getWidth() * 0.5;
    }

    public abstract void behave(AnimatedPet animatedPet, Vec3d entityPos, long now);

    public boolean isEngaged() {
        return this.none != PetBehavior.AttackPhase.NONE;
    }

    private void tickLeap(Vec3d pos, long now) {
        this.steer(this.heading(pos, 0.3), 0.3);
        this.faceTowards(pos);
        if (this.distanceToPrey(pos) < 0.35) {
            this.setAttackPhase(PetBehavior.AttackPhase.LATCH, now, now + 700L + this.random.nextLong(500L));
            this.lastTime4 = now;
        } else if (this.onGround && now - this.lastTime3 > 200L || now >= this.maxValue) {
            this.setAttackPhase(PetBehavior.AttackPhase.CHASE, now, Long.MAX_VALUE);
        }
    }

    private void tickDrop(Vec3d pos, long now) {
        this.steer(Vec3d.ZERO, 0.08);
        this.faceTowards(pos);
        if (this.onGround && now >= this.maxValue) {
            this.setAttackPhase(PetBehavior.AttackPhase.CHASE, now, Long.MAX_VALUE);
        }
    }

    public double moveSpeed(AnimatedPet animatedPet, double distance) {
        double d0 = distance > 7.0 ? 0.46 : 0.34;
        return d0 * (double)animatedPet.speed.getValue().floatValue();
    }

    public static Vec3d lerpVec(Vec3d smoothVel, Vec3d zero, double var2) {
        return new Vec3d(
            smoothVel.x + (zero.x - smoothVel.x) * var2,
            smoothVel.y + (zero.y - smoothVel.y) * var2,
            smoothVel.z + (zero.z - smoothVel.z) * var2
        );
    }

    public float getLeap(float tickDelta) {
        return this.angleTracker13.get(tickDelta);
    }

    private static Vec3d rotateY(Vec3d vec, double var1) {
        double d0 = Math.toRadians(var1);
        double cos = Math.cos(d0);
        double sin = Math.sin(d0);
        return new Vec3d(vec.x * cos - vec.z * sin, 0.0, vec.x * sin + vec.z * cos);
    }

    public Vec3d getPos() {
        return this.pos == null ? Vec3d.ZERO : this.pos;
    }

    public Vec3d getPos(float tickDelta) {
        if (this.pos == null) {
            return Vec3d.ZERO;
        } else {
            Vec3d vec = this.prevPos == null ? this.pos : this.prevPos;
            return new Vec3d(
                MathHelper.lerp((double)tickDelta, vec.x, this.pos.x),
                MathHelper.lerp((double)tickDelta, vec.y, this.pos.y),
                MathHelper.lerp((double)tickDelta, vec.z, this.pos.z)
            );
        }
    }

    private static double jumpHeightFor(double var0) {
        double d0 = 0.0;

        for (double d1 = (var0 - 0.08) * 0.98; d1 > 0.0; d1 = (d1 - 0.08) * 0.98) {
            d0 += d1;
        }

        return d0;
    }

    public boolean grounded() {
        return this.onGround;
    }

    private static double jumpVelocityFor(double var0) {
        double d0 = 0.5;

        while (jumpHeightFor(d0) < var0 && d0 < 0.75) {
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
            this.flag3 = this.onGround && this.limbSwingAmount.get() > 0.2F;
        }
    }

    public boolean isSolid(double x, double var3, double z) {
        if (mc.world == null) {
            return false;
        } else {
            BlockPos pos = BlockPos.ofFloored(x, var3, z);
            VoxelShape collisionShape = mc.world.getBlockState(pos).getCollisionShape(mc.world, pos);
            return !collisionShape.isEmpty() && var3 < (double)pos.getY() + collisionShape.getMax(Axis.Y) - 1.0E-4;
        }
    }

    private boolean hasSpaceAt(double x, double y, double z) {
        return mc.world == null
            ? true
            : !this.isSolid(x, y + 0.1, z)
                && !this.isSolid(x, y + 0.55, z)
                && !this.isSolid(x + 0.32, y + 0.1, z + 0.32)
                && !this.isSolid(x - 0.32, y + 0.1, z - 0.32)
                && !this.isSolid(x + 0.32, y + 0.1, z - 0.32)
                && !this.isSolid(x - 0.32, y + 0.1, z + 0.32);
    }

    private double obstacleAhead(double x, double z) {
        double length = Math.hypot(x, z);
        if (length < 1.0E-6) {
            return -999.0;
        } else {
            double d1 = -999.0;

            for (double d2 = 0.4; d2 <= 0.72; d2 += 0.16) {
                double d3 = this.groundHeightAt(this.pos.x + x / length * d2, this.pos.y, this.pos.z + z / length * d2, 2.0);
                d1 = Math.max(d1, d3);
            }

            return d1;
        }
    }

    public static float yawOf(Vec3d motion) {
        return (float)Math.toDegrees(Math.atan2(-motion.x, motion.z));
    }

    private void teleportBehindPlayer(Vec3d entityPos) {
        Vec3d vec = this.behindPlayer(entityPos, 1.2);
        this.pos = this.hasSpaceAt(vec.x, vec.y, vec.z) ? vec : entityPos;
        this.prevPos = this.pos;
        this.motion = Vec3d.ZERO;
        this.smoothVel = Vec3d.ZERO;
        this.velY = 0.0;
        this.onGround = false;
    }

    public void holdHead(float target, float factor) {
        this.headPitch.approach(target, factor);
        this.headYaw.approach(0.0F, factor);
    }

    private double groundHeightAround(double x, double y, double z) {
        double d0 = this.groundHeightAt(x, y, z, 1.0);
        d0 = Math.max(d0, this.groundHeightAt(x + 0.24, y, z + 0.24, 1.0));
        d0 = Math.max(d0, this.groundHeightAt(x - 0.24, y, z - 0.24, 1.0));
        d0 = Math.max(d0, this.groundHeightAt(x + 0.24, y, z - 0.24, 1.0));
        return Math.max(d0, this.groundHeightAt(x - 0.24, y, z + 0.24, 1.0));
    }

    public void faceMotion() {
        if (this.motion.horizontalLength() > 0.01) {
            this.bodyYaw.approachAngle(yawOf(this.motion), 0.18F);
        }

        this.trackHead();
    }

    private double groundHeightAt(double x, double y, double z, double var7) {
        if (mc.world == null) {
            return -999.0;
        } else {
            for (double d0 = -var7 - 0.25; d0 <= 4.0; d0 += 0.25) {
                BlockPos pos = BlockPos.ofFloored(x, y - d0 - 0.1, z);
                VoxelShape collisionShape = mc.world.getBlockState(pos).getCollisionShape(mc.world, pos);
                if (!collisionShape.isEmpty()) {
                    double d1 = (double)pos.getY() + collisionShape.getMax(Axis.Y);
                    if (d1 <= y + var7 + 0.06 && !this.isSolid(x, d1 + 0.1, z) && !this.isSolid(x, d1 + 0.55, z)) {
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

    public void engage(LivingEntity prey) {
        if (this.pos != null) {
            long now = System.currentTimeMillis();
            boolean flagx = this.none == PetBehavior.AttackPhase.NONE || this.prey != prey;
            this.prey = prey;
            this.longValue = now + 4000L;
            if (flagx) {
                this.setAttackPhase(PetBehavior.AttackPhase.CHASE, now, Long.MAX_VALUE);
                this.onEngage();
            }
        }
    }

    private void jump(double velY) {
        if (this.onGround) {
            this.velY = velY;
            this.onGround = false;
        }
    }

    public void steer(Vec3d zero, double var2) {
        this.steer(zero, var2, false);
    }

    public void steer(Vec3d zero, double var2, boolean var4) {
        this.smoothVel = lerpVec(this.smoothVel, zero, var2);
        this.motion = new Vec3d(this.smoothVel.x, 0.0, this.smoothVel.z);
        this.moveHorizontal(var4);
        this.moveVertical(var4);
    }

    public void trackHead() {
        if (mc.player != null) {
            Vec3d vec = mc.options.getPerspective().isFirstPerson() ? mc.player.getEyePos() : mc.gameRenderer.getCamera().getCameraPos();
            Vec3d vec2 = this.pos.add(0.0, 0.55, 0.0);
            double deltaX = vec.x - vec2.x;
            double deltaY = vec.y - vec2.y;
            double deltaZ = vec.z - vec2.z;
            float angle = (float)Math.toDegrees(Math.atan2(-deltaX, deltaZ));
            float target = (float)(-Math.toDegrees(Math.atan2(deltaY, Math.sqrt(deltaX * deltaX + deltaZ * deltaZ))));
            float target2 = MathHelper.wrapDegrees(this.bodyYaw.get() - angle);
            target2 = MathHelper.clamp(target2, -this.headYawLimit(), this.headYawLimit());
            target = MathHelper.clamp(target, -30.0F, 30.0F);
            this.headYaw.approach(target2, 0.18F);
            this.headPitch.approach(target, 0.18F);
        }
    }

    public void startJump() {
        this.jump(0.3);
    }

    public Vec3d heading(Vec3d pos, double var2) {
        Vec3d vec = new Vec3d(pos.x - this.pos.x, 0.0, pos.z - this.pos.z);
        if (vec.lengthSquared() < 1.0E-6) {
            return Vec3d.ZERO;
        } else {
            Vec3d vec2 = vec.normalize();
            return new Vec3d(vec2.x * var2, 0.0, vec2.z * var2);
        }
    }

    public float getBodyYaw(float tickDelta) {
        return this.bodyYaw.get(tickDelta);
    }

    public float getBodyYaw() {
        return this.bodyYaw.get();
    }

    public abstract PetBehavior.LatchShape latchShape();

    private void setAttackPhase(PetBehavior.AttackPhase attackPhase, long now, long maxValue) {
        this.none = attackPhase;
        this.lastTime3 = now;
        this.maxValue = maxValue;
    }

    private void tickChase(AnimatedPet animatedPet, Vec3d pos, long now) {
        this.steer(this.heading(pos, this.moveSpeed(animatedPet, 8.0) * 1.8), 0.3);
        this.faceTowards(pos);
        if (this.onGround && this.distanceToPrey(pos) < 1.4 * (double)animatedPet.scale.getValue().floatValue()) {
            this.velY = 0.42;
            this.onGround = false;
            this.smoothVel = this.heading(pos, 0.3);
            this.setAttackPhase(PetBehavior.AttackPhase.LEAP, now, now + 1200L);
        }
    }

    public float getHeadYaw(float tickDelta) {
        return this.headYaw.get(tickDelta);
    }

    public Vec3d getSmoothVel() {
        return this.smoothVel;
    }

    public boolean updateAttack(AnimatedPet animatedPet, Vec3d pos, long now) {
        if (this.none != PetBehavior.AttackPhase.NONE && this.isPreyLost(animatedPet, pos, now)) {
            this.prey = null;
            this.none = PetBehavior.AttackPhase.NONE;
            this.settle(now);
        }

        boolean flagx = this.none != PetBehavior.AttackPhase.NONE;
        this.angleTracker13.approach(!this.onGround && this.none != PetBehavior.AttackPhase.LATCH ? 1.0F : 0.0F, 0.35F);
        this.angleTracker14.approach(this.none == PetBehavior.AttackPhase.LATCH ? 1.0F : 0.0F, 0.45F);
        if (!flagx) {
            this.angleTracker15.approach(0.0F, 0.3F);
            return false;
        } else {
            Vec3d entityPos = this.prey.getEntityPos();
            switch (this.none) {
                case CHASE:
                    this.tickChase(animatedPet, entityPos, now);
                    break;
                case LEAP:
                    this.tickLeap(entityPos, now);
                    break;
                case LATCH:
                    this.tickLatched(animatedPet, entityPos, now);
                    break;
                case DROP:
                    this.tickDrop(entityPos, now);
            }

            return true;
        }
    }

    public void faceMotionOrPlayer() {
        if (this.motion.horizontalLength() > 0.015) {
            this.bodyYaw.approachAngle(yawOf(this.motion), 0.16F);
        } else if (mc.player != null) {
            Vec3d motion = mc.player.getEntityPos().subtract(this.pos);
            if (motion.horizontalLength() > 0.5) {
                this.bodyYaw.approachAngle(yawOf(motion), 0.05F);
            }
        }

        this.trackHead();
    }

    public float getHeadPitch(float tickDelta) {
        return this.headPitch.get(tickDelta);
    }

    public Vec3d followVelocity(AnimatedPet animatedPet, Vec3d entityPos) {
        Vec3d pos = this.followAnchor(entityPos);
        double distance = this.pos.distanceTo(pos);
        double clamped = MathHelper.clamp((distance - 0.4) / 1.1, 0.0, 1.0);
        Vec3d vec = this.heading(pos, this.moveSpeed(animatedPet, distance) * clamped);
        if (distance < 0.8) {
            this.intValue3 = 0;
        }

        if (this.intValue2 > 0) {
            this.intValue2--;
            return rotateY(vec, this.doubleValue * 70.0);
        } else {
            boolean flagx = vec.lengthSquared() > 0.0025 && this.motion.horizontalLength() < 0.02;
            this.intValue = flagx ? this.intValue + 1 : 0;
            if (this.intValue > 12) {
                this.intValue = 0;
                this.intValue2 = 24;
                this.doubleValue = -this.doubleValue;
                this.intValue3++;
                if (this.intValue3 > 2 && this.pos.distanceTo(entityPos) > 3.0) {
                    this.teleportBehindPlayer(entityPos);
                    this.intValue3 = 0;
                    this.intValue2 = 0;
                }
            }

            return vec;
        }
    }

    public float headYawLimit() {
        return 70.0F;
    }

    public void moveHorizontal(boolean var1) {
        double x = this.motion.x;
        double z = this.motion.z;
        boolean isSolid = this.isSolid(this.pos.x, this.pos.y + 0.2, this.pos.z);
        if (!var1 && !isSolid && !this.hasSpaceAt(this.pos.x + x, this.pos.y, this.pos.z + z)) {
            double d2 = this.obstacleAhead(x, z);
            if (d2 > this.pos.y + 1.0E-4) {
                this.jump(jumpVelocityFor(d2 - this.pos.y + 0.3));
                x = 0.0;
                z = 0.0;
                this.motion = Vec3d.ZERO;
            } else if (this.hasSpaceAt(this.pos.x + x, this.pos.y, this.pos.z)) {
                z = 0.0;
                this.motion = new Vec3d(this.motion.x, 0.0, 0.0);
            } else if (this.hasSpaceAt(this.pos.x, this.pos.y, this.pos.z + z)) {
                x = 0.0;
                this.motion = new Vec3d(0.0, 0.0, this.motion.z);
            } else {
                x = 0.0;
                z = 0.0;
                this.motion = Vec3d.ZERO;
            }
        }

        this.pos = new Vec3d(this.pos.x + x, this.pos.y, this.pos.z + z);
    }

    public Vec3d openSpotNear(Vec3d pos, double var2) {
        for (int i = 0; i < 10; i++) {
            float f = this.random.nextFloat() * 360.0F;
            double d0 = var2 * (0.7 + this.random.nextDouble() * 0.5);
            double x = pos.x + Math.cos(Math.toRadians((double)f)) * d0;
            double z = pos.z + Math.sin(Math.toRadians((double)f)) * d0;
            if (this.hasSpaceAt(x, pos.y, z)) {
                return new Vec3d(x, pos.y, z);
            }
        }

        float f1 = this.random.nextFloat() * 360.0F;
        return new Vec3d(
            pos.x + Math.cos(Math.toRadians((double)f1)) * var2, pos.y, pos.z + Math.sin(Math.toRadians((double)f1)) * var2
        );
    }

    public boolean consumeStrike() {
        boolean flagx = this.flag2;
        this.flag2 = false;
        return flagx;
    }

    public void faceTowards(Vec3d pos) {
        Vec3d motion = pos.subtract(this.pos);
        if (motion.horizontalLength() > 0.05) {
            this.bodyYaw.approachAngle(yawOf(motion), 0.3F);
        }

        this.trackHead();
    }

    public Vec3d getAttachPoint() {
        return this.attachPoint;
    }

    public PetBehavior.AttackPhase getAttackPhase() {
        return this.none;
    }

    public float getLatchPitch(float tickDelta) {
        return this.angleTracker15.get(tickDelta);
    }

    public double fixedHeight() {
        return Double.NaN;
    }

    public float getLimbSwing(float tickDelta) {
        return this.limbSwing.get(tickDelta);
    }

    public boolean idleRollDue(AnimatedPet animatedPet, long now) {
        if (now < this.nextRollAt) {
            return false;
        } else {
            this.nextRollAt = now + (long)(animatedPet.idleInterval.getValue() * 1000.0F) + this.random.nextLong(4000L);
            return true;
        }
    }

    public void moveVertical(boolean var1) {
        AnimatedPet animatedPet = AnimatedPet.get();
        double d0 = this.groundHeightAround(this.pos.x, this.pos.y, this.pos.z);
        double y = (d0 > -900.0 ? d0 : mc.player.getY()) + (double)animatedPet.hoverHeight.getValue().floatValue();
        double fixedHeight = this.fixedHeight();
        if (!Double.isNaN(fixedHeight)) {
            y = fixedHeight;
        }

        if (var1) {
            this.pos = new Vec3d(this.pos.x, MathHelper.lerp(0.25, this.pos.y, y), this.pos.z);
            this.velY = 0.0;
            this.onGround = true;
        } else {
            this.velY = (this.velY - 0.08) * 0.98;
            double y2 = this.pos.y + this.velY;
            if (this.velY > 0.0 && this.isSolid(this.pos.x, y2 + 0.6, this.pos.z)) {
                this.velY = 0.0;
                y2 = this.pos.y;
            }

            this.onGround = y2 <= y;
            if (this.onGround) {
                y2 = y;
                this.velY = 0.0;
            }

            this.pos = new Vec3d(this.pos.x, y2, this.pos.z);
        }
    }

    public boolean consumeStep() {
        boolean flagx = this.flag3;
        this.flag3 = false;
        return flagx;
    }

    public float getLimbSwingAmount(float tickDelta) {
        return this.limbSwingAmount.get(tickDelta);
    }

    public Vec3d followAnchor(Vec3d entityPos) {
        float yaw = (float)Math.toRadians((double)mc.player.getYaw());
        double d0 = Math.sin((double)this.age * 0.008) * 0.9;
        double d1 = 0.9 + Math.sin((double)this.age * 0.005) * 0.3;
        double d2 = -Math.sin((double)yaw) * d1 + Math.cos((double)yaw) * d0;
        double d3 = Math.cos((double)yaw) * d1 + Math.sin((double)yaw) * d0;
        return new Vec3d(entityPos.x + d2, entityPos.y, entityPos.z + d3);
    }

    public float strideLength() {
        return 3.6F;
    }

    public Vec3d behindPlayer(Vec3d entityPos, double var2) {
        float f = (float)Math.toRadians((double)(mc.player.getYaw() + 140.0F));
        return new Vec3d(entityPos.x + Math.cos((double)f) * var2, entityPos.y, entityPos.z + Math.sin((double)f) * var2);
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
