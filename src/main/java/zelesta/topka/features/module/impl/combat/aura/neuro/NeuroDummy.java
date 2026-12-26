package zelesta.topka.features.module.impl.combat.aura.neuro;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.OtherClientPlayerEntity;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public final class NeuroDummy extends OtherClientPlayerEntity implements IMinecraft {
    private static final int INT_VALUE = 160;
    private static final double DOUBLE_VALUE = 0.26;
    private static final double DOUBLE_VALUE_2 = 0.35;
    private static final double DOUBLE_VALUE_3 = 0.05;
    private static final double DOUBLE_VALUE_4 = 0.42;
    private static final double DOUBLE_VALUE_5 = 0.08;
    private static final int INT_VALUE_2 = 18;
    private static final int INT_VALUE_3 = 25;
    private static final float FLOAT_VALUE = 24.0F;
    private static final int INT_VALUE_4 = 11;
    private static NeuroDummy neuroDummy;
    private final Vec3d vec3d;
    private int intValue = 20;
    private int intValue2;

    private NeuroDummy(ClientWorld world, Vec3d vec, float yaw) {
        super(world, new GameProfile(UUID.randomUUID(), "NeuroDummy"));
        this.vec3d = vec;
        this.noClip = false;
        this.setId(-this.getId());
        this.setInvulnerable(true);
        this.refreshPositionAndAngles(vec, yaw, 0.0F);
        this.setHeadYaw(yaw);
        this.setBodyYaw(yaw);
    }

    public static void remove() {
        if (neuroDummy != null) {
            neuroDummy.discard();
            neuroDummy = null;
        }
    }

    public static NeuroDummy get() {
        NeuroDummy neuroDummy2;
        if (neuroDummy != null && !neuroDummy.isRemoved() && neuroDummy.getEntityWorld() == mc.world) {
            neuroDummy2 = neuroDummy;
        } else {
            neuroDummy2 = null;
        }

        return neuroDummy2;
    }

    public void hit(PlayerEntity player) {
        if (this == get() && !player.isSpectator() && player.canInteractWithEntity(this, 0.0)) {
            NeuroRecorder.onDummyHit(this);
            boolean flag;
            if (!(player.getAttackCooldownProgress(0.5F) > 0.9F)) {
                flag = false;
            } else {
                flag = true;
            }

            boolean flag1;
            if (flag && player.isCriticalHit(this)) {
                flag1 = true;
            } else {
                flag1 = false;
            }

            boolean flag2;
            if (flag && player.isSprinting()) {
                flag2 = true;
            } else {
                flag2 = false;
            }

            player.resetTicksSince();
            if (this.hurtTime <= 0) {
                this.maxHurtTime = 10;
                this.hurtTime = this.maxHurtTime;
                float f;
                if (!flag) {
                    f = 0.2F;
                } else {
                    f = 0.4F;
                }

                float f1;
                if (!flag2) {
                    f1 = 0.0F;
                } else {
                    f1 = 0.5F;
                }

                float yaw = player.getYaw();
                this.pushTowards(
                    (double)(f + f1),
                    (double)MathHelper.sin((double)(yaw * (float) (Math.PI / 180.0))),
                    (double)(-MathHelper.cos((double)(yaw * (float) (Math.PI / 180.0))))
                );
                if (flag2) {
                    player.setVelocity(player.getVelocity().multiply(0.6, 1.0, 0.6));
                    player.setSprinting(false);
                    player.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_KNOCKBACK, 1.0F, 0.0F);
                }

                if (!flag1) {
                    if (!flag2) {
                        SoundEvent entityPlayerAttackWeak;
                        if (!flag) {
                            entityPlayerAttackWeak = SoundEvents.ENTITY_PLAYER_ATTACK_WEAK;
                        } else {
                            entityPlayerAttackWeak = SoundEvents.ENTITY_PLAYER_ATTACK_STRONG;
                        }

                        player.playSound(entityPlayerAttackWeak, 1.0F, 0.0F);
                    }
                } else {
                    player.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, 1.0F, 0.0F);
                    player.addCritParticles(this);
                }
            }
        }
    }

    public void pushAwayFrom(Entity entity) {
    }

    public void tickMovement() {
        this.tickHandSwing();
        Vec3d velocity = this.getVelocity();
        Vec3d vec = this.wanderPoint(this.age + 8);
        Vec3d vec2 = new Vec3d(vec.x - this.getX(), 0.0, vec.z - this.getZ());
        double d0 = vec2.lengthSquared();
        Vec3d zero;
        if (!(d0 > 0.0025) && d0 != 0.0025 && 0.0025 > d0) {
            zero = Vec3d.ZERO;
        } else {
            zero = vec2.normalize().multiply(0.26);
        }

        boolean isOnGround = this.isOnGround();
        float f;
        if (this.intValue2 <= 0) {
            if (!isOnGround) {
                f = -1.5881868E-23F;
            } else {
                f = 2.720083E23F;
            }
        } else {
            f = 0.0F;
        }

        double x = velocity.x;
        double x2 = zero.x;
        double x3 = velocity.x;
        double z = velocity.z;
        double z2 = zero.z;
        double z3 = velocity.z;
        double y = velocity.y;
        double y2;
        if (!isOnGround) {
            y2 = y;
        } else if (this.intValue2 != 0) {
            y2 = y;
        } else if (this.age < this.intValue) {
            y2 = y;
        } else {
            this.intValue = this.age + 18 + this.random.nextInt(25);
            y2 = 0.42;
        }

        if (this.intValue2 > 0) {
            this.intValue2 += -1;
        }

        this.setVelocity((x2 - x3) * (double)f + x, y2, (z2 - z3) * (double)f + z);
        this.move(MovementType.SELF, this.getVelocity());
        Vec3d velocity2 = this.getVelocity();
        float f1;
        if (!this.isOnGround()) {
            f1 = 1.2644384E11F;
        } else {
            f1 = -4.0493603E37F;
        }

        float f2;
        if (this.intValue2 != 0) {
            f2 = f1;
        } else if (!this.isOnGround()) {
            f2 = f1;
        } else {
            f2 = 0.0F;
        }

        this.setVelocity(velocity2.x * (double)f2, (velocity2.y - 0.08) * 0.98, velocity2.z * (double)f2);
        if (this.isOnGround()) {
            double y3 = this.getVelocity().y;
            if (!(y3 > 0.0) && y3 != 0.0 && 0.0 > y3) {
                this.setVelocity(this.getVelocity().x, 0.0, this.getVelocity().z);
            }
        }

        float yaw = this.getYaw();
        float angle;
        if (mc.player == null) {
            angle = yaw;
        } else {
            double squaredDistance = this.squaredDistanceTo(mc.player);
            if (!(squaredDistance > 576.0)) {
                if (squaredDistance != 576.0) {
                    if (576.0 > squaredDistance) {
                        angle = (float)Math.toDegrees(
                            Math.atan2(-(mc.player.getX() - this.getX()), mc.player.getZ() - this.getZ())
                        );
                    } else {
                        angle = yaw;
                    }
                } else {
                    angle = yaw;
                }
            } else {
                angle = yaw;
            }
        }

        float yaw2 = this.getYaw();
        float deltaYaw = MathHelper.clamp(MathHelper.wrapDegrees(angle - this.getYaw()), -24.0F, 0.0F);
        this.setYaw(deltaYaw + yaw2);
        this.setHeadYaw(deltaYaw + yaw2);
        this.setBodyYaw(deltaYaw + yaw2);
        if (mc.player != null) {
            double squaredDistance = this.squaredDistanceTo(mc.player);
            if (!(squaredDistance > 10.240000000000002) && squaredDistance != 10.240000000000002 && 10.240000000000002 > squaredDistance) {
                int age = this.age;
                if (age == age / 11 * 11) {
                    this.swingHand(Hand.MAIN_HAND);
                }
            }
        }
    }

    public boolean isPushable() {
        return false;
    }

    public void takeKnockback(double var1, double var3, double var5) {
    }

    public static boolean spawn(Vec3d vec) {
        if (mc.world != null && mc.player != null && mc.player.isAlive() && !mc.player.isSpectator()) {
            float yaw = mc.player.getYaw();
            ClientWorld world = mc.world;
            NeuroDummy neuroDummy2 = new NeuroDummy(world, vec, yaw);
            if (mc.world.isSpaceEmpty(neuroDummy2)) {
                mc.world.addEntity(neuroDummy2);
                neuroDummy = neuroDummy2;
                return true;
            }
        }

        return false;
    }

    public static boolean spawn() {
        boolean flag;
        if (mc.world != null && mc.player != null && mc.player.isAlive() && !mc.player.isSpectator()) {
            float yaw = mc.player.getYaw();
            flag = spawn(mc.player.getEntityPos().add(Vec3d.fromPolar(0.0F, yaw).multiply(2.5)));
        } else {
            flag = false;
        }

        return flag;
    }

    private Vec3d wanderPoint(int var1) {
        double x = this.vec3d.x;
        double sin = Math.sin((double)(var1 - (var1 / 160 + var1 / 160 * 4 << 5)) * 0.039269908169872414);
        double y = this.getY();
        double z = this.vec3d.z;
        double sin2 = Math.sin(
            (double)(var1 - (var1 / 160 + var1 / 160 * 4 << 5)) * 0.039269908169872414
                + (double)(var1 - (var1 / 160 + var1 / 160 * 4 << 5)) * 0.039269908169872414
        );
        return new Vec3d(x + sin * 4.0, y, z + sin2 + sin2);
    }

    private void pushTowards(double var1, double sin, double var5) {
        Vec3d vec = new Vec3d(sin, 0.0, var5).normalize().multiply(var1);
        Vec3d velocity = this.getVelocity();
        double x = velocity.x;
        double x2 = vec.x;
        double y;
        if (!this.isOnGround()) {
            y = velocity.y;
        } else {
            y = Math.min(0.4, velocity.y * 0.5 + var1);
        }

        this.setVelocity(x * 0.5 - x2, y, velocity.z * 0.5 - vec.z);
        this.intValue2 = 8;
    }
}
