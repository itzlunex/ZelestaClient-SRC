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

    private NeuroDummy(ClientWorld var1, Vec3d var2, float var3) {
        super(var1, new GameProfile(UUID.randomUUID(), "NeuroDummy"));
        this.vec3d = var2;
        this.noClip = false;
        this.setId(-this.getId());
        this.setInvulnerable(true);
        this.refreshPositionAndAngles(var2, var3, 0.0F);
        this.setHeadYaw(var3);
        this.setBodyYaw(var3);
    }

    public static void remove() {
        if (neuroDummy != null) {
            neuroDummy.discard();
            neuroDummy = null;
        }
    }

    public static NeuroDummy get() {
        NeuroDummy neurodummy;
        if (neuroDummy != null && !neuroDummy.isRemoved() && neuroDummy.getEntityWorld() == mc.world) {
            neurodummy = neuroDummy;
        } else {
            neurodummy = null;
        }

        return neurodummy;
    }

    public void hit(PlayerEntity var1) {
        if (this == get() && !var1.isSpectator() && var1.canInteractWithEntity(this, 0.0)) {
            NeuroRecorder.onDummyHit(this);
            boolean flag;
            if (!(var1.getAttackCooldownProgress(0.5F) > 0.9F)) {
                flag = false;
            } else {
                flag = true;
            }

            boolean flag1;
            if (flag && var1.isCriticalHit(this)) {
                flag1 = true;
            } else {
                flag1 = false;
            }

            boolean flag2;
            if (flag && var1.isSprinting()) {
                flag2 = true;
            } else {
                flag2 = false;
            }

            var1.resetTicksSince();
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

                float f2 = var1.getYaw();
                this.priv_pei(
                    (double)(f + f1),
                    (double)MathHelper.sin((double)(f2 * (float) (Math.PI / 180.0))),
                    (double)(-MathHelper.cos((double)(f2 * (float) (Math.PI / 180.0))))
                );
                if (flag2) {
                    var1.setVelocity(var1.getVelocity().multiply(0.6, 1.0, 0.6));
                    var1.setSprinting(false);
                    var1.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_KNOCKBACK, 1.0F, 0.0F);
                }

                if (!flag1) {
                    if (!flag2) {
                        SoundEvent soundevent;
                        if (!flag) {
                            soundevent = SoundEvents.ENTITY_PLAYER_ATTACK_WEAK;
                        } else {
                            soundevent = SoundEvents.ENTITY_PLAYER_ATTACK_STRONG;
                        }

                        var1.playSound(soundevent, 1.0F, 0.0F);
                    }
                } else {
                    var1.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, 1.0F, 0.0F);
                    var1.addCritParticles(this);
                }
            }
        }
    }

    public void pushAwayFrom(Entity var1) {
    }

    public void tickMovement() {
        this.tickHandSwing();
        Vec3d vec3dx = this.getVelocity();
        Vec3d vec3d1 = this.priv_wei(this.age + 8);
        Vec3d vec3d2 = new Vec3d(vec3d1.x - this.getX(), 0.0, vec3d1.z - this.getZ());
        double d0 = vec3d2.lengthSquared();
        Vec3d vec3d3;
        if (!(d0 > 0.0025) && d0 != 0.0025 && 0.0025 > d0) {
            vec3d3 = Vec3d.ZERO;
        } else {
            vec3d3 = vec3d2.normalize().multiply(0.26);
        }

        boolean flag = this.isOnGround();
        float f;
        if (this.intValue2 <= 0) {
            if (!flag) {
                f = -1.5881868E-23F;
            } else {
                f = 2.720083E23F;
            }
        } else {
            f = 0.0F;
        }

        double d2 = vec3dx.x;
        double d3 = vec3d3.x;
        double d4 = vec3dx.x;
        double d5 = vec3dx.z;
        double d6 = vec3d3.z;
        double d7 = vec3dx.z;
        double d1 = vec3dx.y;
        double d8;
        if (!flag) {
            d8 = d1;
        } else if (this.intValue2 != 0) {
            d8 = d1;
        } else if (this.age < this.intValue) {
            d8 = d1;
        } else {
            this.intValue = this.age + 18 + this.random.nextInt(25);
            d8 = 0.42;
        }

        if (this.intValue2 > 0) {
            this.intValue2 += -1;
        }

        this.setVelocity((d3 - d4) * (double)f + d2, d8, (d6 - d7) * (double)f + d5);
        this.move(MovementType.SELF, this.getVelocity());
        Vec3d vec3d4 = this.getVelocity();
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

        this.setVelocity(vec3d4.x * (double)f2, (vec3d4.y - 0.08) * 0.98, vec3d4.z * (double)f2);
        if (this.isOnGround()) {
            double d9 = this.getVelocity().y;
            if (!(d9 > 0.0) && d9 != 0.0 && 0.0 > d9) {
                this.setVelocity(this.getVelocity().x, 0.0, this.getVelocity().z);
            }
        }

        float f3 = this.getYaw();
        float f4;
        if (mc.player == null) {
            f4 = f3;
        } else {
            double d10 = this.squaredDistanceTo(mc.player);
            if (!(d10 > 576.0)) {
                if (d10 != 576.0) {
                    if (576.0 > d10) {
                        f4 = (float)Math.toDegrees(
                            Math.atan2(-(mc.player.getX() - this.getX()), mc.player.getZ() - this.getZ())
                        );
                    } else {
                        f4 = f3;
                    }
                } else {
                    f4 = f3;
                }
            } else {
                f4 = f3;
            }
        }

        float f5 = this.getYaw();
        float f6 = MathHelper.clamp(MathHelper.wrapDegrees(f4 - this.getYaw()), -24.0F, 0.0F);
        this.setYaw(f6 + f5);
        this.setHeadYaw(f6 + f5);
        this.setBodyYaw(f6 + f5);
        if (mc.player != null) {
            double d11 = this.squaredDistanceTo(mc.player);
            if (!(d11 > 10.240000000000002) && d11 != 10.240000000000002 && 10.240000000000002 > d11) {
                int i = this.age;
                if (i == i / 11 * 11) {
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

    public static boolean spawn(Vec3d var0) {
        if (mc.world != null && mc.player != null && mc.player.isAlive() && !mc.player.isSpectator()) {
            float f = mc.player.getYaw();
            ClientWorld clientworld = mc.world;
            NeuroDummy neurodummy = new NeuroDummy(clientworld, var0, f);
            if (mc.world.isSpaceEmpty(neurodummy)) {
                mc.world.addEntity(neurodummy);
                neuroDummy = neurodummy;
                return true;
            }
        }

        return false;
    }

    public static boolean spawn() {
        boolean flag;
        if (mc.world != null && mc.player != null && mc.player.isAlive() && !mc.player.isSpectator()) {
            float f = mc.player.getYaw();
            flag = spawn(mc.player.getEntityPos().add(Vec3d.fromPolar(0.0F, f).multiply(2.5)));
        } else {
            flag = false;
        }

        return flag;
    }

    private Vec3d priv_wei(int var1) {
        double d1 = this.vec3d.x;
        double d2 = Math.sin((double)(var1 - (var1 / 160 + var1 / 160 * 4 << 5)) * 0.039269908169872414);
        double d3 = this.getY();
        double d4 = this.vec3d.z;
        double d0 = Math.sin(
            (double)(var1 - (var1 / 160 + var1 / 160 * 4 << 5)) * 0.039269908169872414
                + (double)(var1 - (var1 / 160 + var1 / 160 * 4 << 5)) * 0.039269908169872414
        );
        return new Vec3d(d1 + d2 * 4.0, d3, d4 + d0 + d0);
    }

    private void priv_pei(double var1, double var3, double var5) {
        Vec3d vec3dx = new Vec3d(var3, 0.0, var5).normalize().multiply(var1);
        Vec3d vec3d1 = this.getVelocity();
        double d0 = vec3d1.x;
        double d1 = vec3dx.x;
        double d2;
        if (!this.isOnGround()) {
            d2 = vec3d1.y;
        } else {
            d2 = Math.min(0.4, vec3d1.y * 0.5 + var1);
        }

        this.setVelocity(d0 * 0.5 - d1, d2, vec3d1.z * 0.5 - vec3dx.z);
        this.intValue2 = 8;
    }
}
