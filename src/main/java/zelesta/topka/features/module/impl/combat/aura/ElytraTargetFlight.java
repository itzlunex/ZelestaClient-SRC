package zelesta.topka.features.module.impl.combat.aura;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.world.World;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.network.ClientPlayerEntity;
import zelesta.topka.other.manager.event_impl.MoveEvent;

@Environment(EnvType.CLIENT)
public final class ElytraTargetFlight {
    private static final double DOUBLE_VALUE = 0.17;
    private static final double DOUBLE_VALUE_2 = 0.1;
    private static final double DOUBLE_VALUE_3 = 0.055;
    private static final double DOUBLE_VALUE_4 = 0.86;
    private static final double DOUBLE_VALUE_5 = 0.9;
    private static final double DOUBLE_VALUE_6 = 0.08;
    private static final double DOUBLE_VALUE_7 = 0.03;
    private static final double DOUBLE_VALUE_8 = 0.002;
    private static final double DOUBLE_VALUE_9 = 0.125;
    private static final double DOUBLE_VALUE_10 = 0.005;
    private static final double DOUBLE_VALUE_11 = 0.3;
    private static final double DOUBLE_VALUE_12 = 0.02;
    private static final int[] INT_VALUES = new int[]{30, 60, 90, 120};
    private LivingEntity livingEntity;
    private ElytraTargetFlight.Mode_nw modeNw = ElytraTargetFlight.Mode_nw.APPROACH;
    private boolean flag;
    private boolean flag2;
    private boolean flag3;
    private int intValue;
    private int intValue2;
    private Vec3d vec3d = Vec3d.ZERO;
    private Vec3d vec3d2 = Vec3d.ZERO;
    private Vec3d vec3d3 = Vec3d.ZERO;
    private double doubleValue;
    private double doubleValue2;

    public void reset() {
        this.livingEntity = null;
        this.pauseLeg();
        this.modeNw = ElytraTargetFlight.Mode_nw.APPROACH;
        this.flag = false;
        this.flag3 = false;
        this.intValue = 0;
        this.intValue2 = 0;
        this.vec3d2 = Vec3d.ZERO;
        this.doubleValue = 0.0;
        this.doubleValue2 = 0.0;
    }

    public void move(ClientPlayerEntity var1, MoveEvent var2, double var3, double var5) {
        if (this.flag2) {
            double d0 = this.doubleValue;
            double d1;
            if (this.livingEntity == null) {
                d1 = d0 * var3;
            } else {
                label76: {
                    double d2;
                    if (this.modeNw != ElytraTargetFlight.Mode_nw.RETREAT) {
                        if (this.modeNw != ElytraTargetFlight.Mode_nw.APPROACH) {
                            d1 = d0 * var3;
                            break label76;
                        }

                        d2 = Math.min(d0 * var3, this.doubleValue2);
                    } else {
                        d2 = this.priv_xfx(var1.getBoundingBox(), this.livingEntity.getBoundingBox(), this.vec3d, d0 * var3, var5);
                    }

                    d1 = d2;
                }
            }

            Vec3d vec3d1;
            Vec3d vec3dx = this.vec3d.multiply(d1);
            vec3d1 = var2.getMovement();
            label58:
            if (var1.hurtTime <= 0 && var1.isOnGround() && !(vec3d1.y > 0.0)) {
                Vec3d vec3d2x;
                if (this.livingEntity == null) {
                    this.vec3d3 = this.priv_gfx(this.vec3d3, vec3dx, 0.17);
                    double d3 = this.vec3d3.horizontalLength();
                    if (!(d3 > var3) || !(d3 > 1.0E-4)) {
                        break label58;
                    }

                    vec3d2x = this.vec3d3.multiply(var3 / d3);
                } else {
                    vec3d2x = this.priv_efx(var1, vec3dx, d0 * var3, var5);
                }

                this.vec3d3 = vec3d2x;
            } else {
                Vec3d vec3d3x = new Vec3d(vec3d1.x, 0.0, vec3d1.z);
                double d4;
                if (var1.hurtTime <= 0) {
                    d4 = 0.1;
                } else {
                    d4 = 0.055;
                }

                this.vec3d3 = this.priv_gfx(vec3d3x, vec3dx, d4);
            }

            if (this.modeNw == ElytraTargetFlight.Mode_nw.RETREAT && this.livingEntity != null) {
                double d5 = priv_sfx(var1.getBoundingBox(), this.livingEntity.getBoundingBox(), this.vec3d3.x, this.vec3d3.z);
                boolean flagx;
                if (!(d5 > var5 - 0.002) && d5 != var5 - 0.002) {
                    flagx = false;
                } else {
                    flagx = true;
                }

                this.flag3 = flagx;
            }

            var1.setVelocity(this.vec3d3.x, var1.getVelocity().y, this.vec3d3.z);
            var2.setMovement(new Vec3d(this.vec3d3.x, vec3d1.y, this.vec3d3.z));
        }
    }

    private static double priv_sfx(Box var0, Box var1, double var2, double var4) {
        return Math.hypot(
            Math.max(0.0, Math.max(var0.minX + var2 - var1.maxX, var1.minX - var0.maxX - var2)),
            Math.max(0.0, Math.max(var0.minZ + var4 - var1.maxZ, var1.minZ - var0.maxZ - var4))
        );
    }

    public boolean canStrike(ClientPlayerEntity var1, LivingEntity var2) {
        if (this.flag2
            && this.livingEntity == var2
            && (this.modeNw == ElytraTargetFlight.Mode_nw.APPROACH || this.modeNw == ElytraTargetFlight.Mode_nw.CONTACT)) {
            double d0 = priv_sfx(var1.getBoundingBox(), var2.getBoundingBox(), 0.0, 0.0);
            if (!(d0 > 0.11) && (d0 == 0.11 || 0.11 > d0)) {
                return true;
            }
        }

        return false;
    }

    public void pauseLeg() {
        this.flag2 = false;
        this.vec3d = Vec3d.ZERO;
        this.vec3d3 = Vec3d.ZERO;
    }

    private double priv_xfx(Box var1, Box var2, Vec3d var3, double var4, double var6) {
        double d0 = priv_sfx(var1, var2, var3.x * var4, var3.z * var4);
        double d1;
        if (d0 > var6 || d0 != var6 && !(var6 > d0)) {
            double d2 = var4;
            double d3 = 0.0;

            while (d2 - d3 > 5.0E-4) {
                double d4 = priv_sfx(var1, var2, var3.x * (d3 + d2) * 0.5, var3.z * (d3 + d2) * 0.5);
                double d5;
                double d6;
                if (!(d4 > var6) && (d4 == var6 || var6 > d4)) {
                    double d7 = (d3 + d2) * 0.5;
                    d5 = d2;
                    d6 = d7;
                } else {
                    d5 = (d3 + d2) * 0.5;
                    d6 = d3;
                }

                d2 = d5;
                d3 = d6;
            }

            d1 = d3;
        } else {
            d1 = var4;
        }

        return d1;
    }

    private static Vec3d priv_ufx(ClientPlayerEntity var0, Vec3d var1) {
        int i = 0;
        double d0 = 0.0;
        double d1 = 1.0;

        while (i < 8) {
            double d2;
            double d3;
            if (!priv_vfx(var0, var1.multiply((d0 + d1) * 0.5))) {
                double d5 = (d0 + d1) * 0.5;
                d2 = d0;
                d3 = d5;
            } else {
                d2 = (d0 + d1) * 0.5;
                d3 = d1;
            }

            i++;
            d0 = d2;
            d1 = d3;
        }

        double d4 = var1.horizontalLength();
        Vec3d vec3dx;
        if (!(d0 * d4 > 0.02) && d0 * d4 != 0.02 && 0.02 > d0 * d4) {
            vec3dx = Vec3d.ZERO;
        } else {
            vec3dx = var1.multiply(d0);
        }

        return vec3dx;
    }

    private static boolean priv_vfx(ClientPlayerEntity var0, Vec3d var1) {
        Box box = var0.getBoundingBox();
        World world = var0.getEntityWorld();
        double d0 = box.minY;
        double d1;
        if (priv_ofx(var0, box, var1)) {
            d1 = d0;
        } else {
            double d2 = Math.min(0.125, (double)var0.getStepHeight());
            Vec3d vec3dx = new Vec3d(0.0, d2, 0.0);
            if (!(d2 > 0.0) && (d2 == 0.0 || 0.0 > d2) || !priv_ofx(var0, box, vec3dx) || !priv_ofx(var0, box.offset(vec3dx), var1)) {
                return false;
            }

            d1 = d0 + d2;
        }

        double d3 = box.minY;
        double d4 = box.minX;
        double d5 = box.minZ;
        double d6 = box.maxX;
        double d7 = box.maxZ;
        Box box1 = new Box(d4 + 0.04, d3 - 0.125 - 0.005, d5 + 0.04, d6 + -0.04, d1, d7 + -0.04);
        double d8 = Math.ceil(var1.horizontalLength() / 0.3);

        for (int i = 1; i <= (int)d8; i++) {
            if (!world.getBlockCollisions(var0, box1.offset(var1.multiply((double)i / (double)((int)d8)))).iterator().hasNext()) {
                return false;
            }
        }

        return true;
    }

    private static boolean priv_ofx(ClientPlayerEntity var0, Box var1, Vec3d var2) {
        double d0 = Entity.adjustMovementForCollisions(var0, var2, var1, var0.getEntityWorld(), List.of()).squaredDistanceTo(var2);
        boolean flagx;
        if (!(d0 > 1.0E-10) && (d0 == 1.0E-10 || 1.0E-10 > d0)) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private static Vec3d priv_zfx(Vec3d var0, double var1) {
        double d0 = Math.toRadians(var1);
        double d1 = Math.cos(d0);
        double d2 = Math.sin(d0);
        double d3 = var0.x;
        double d4 = var0.z;
        double d5 = var0.x;
        double d6 = var0.z;
        return new Vec3d(d3 * d1 - d2 * d4, 0.0, d6 * d1 + d2 * d5);
    }

    private Vec3d priv_gfx(Vec3d var1, Vec3d var2, double var3) {
        Vec3d vec3dx = var2.subtract(var1);
        double d0 = vec3dx.horizontalLength();
        Vec3d vec3d1;
        if (!(d0 > var3)) {
            vec3d1 = var2;
        } else {
            vec3d1 = var1.add(vec3dx.multiply(var3 / d0));
        }

        return vec3d1;
    }

    private void priv_kfx(ClientPlayerEntity var1, LivingEntity var2, double var3) {
        Vec3d vec3dx = new Vec3d(var2.getX() - var1.getX(), 0.0, var2.getZ() - var1.getZ());
        double d0 = vec3dx.horizontalLength();
        Vec3d vec3d1;
        if (!(d0 > 1.0E-4)) {
            vec3d1 = new Vec3d(0.0, 0.0, 1.0);
        } else {
            vec3d1 = vec3dx.multiply(1.0 / d0);
        }

        if (this.livingEntity != var2) {
            this.livingEntity = var2;
            this.modeNw = ElytraTargetFlight.Mode_nw.APPROACH;
            this.flag = true;
            this.intValue = 0;
            this.intValue2 = 0;
        }

        if (this.modeNw == ElytraTargetFlight.Mode_nw.FAR_PAUSE) {
            if (this.intValue > 0) {
                this.intValue += -1;
                this.vec3d = Vec3d.ZERO;
                return;
            }

            this.modeNw = ElytraTargetFlight.Mode_nw.APPROACH;
        }

        if (this.modeNw == ElytraTargetFlight.Mode_nw.CONTACT) {
            this.modeNw = ElytraTargetFlight.Mode_nw.RETREAT;
        }

        Box box = var1.getBoundingBox();
        Box box1 = var2.getBoundingBox();
        if (this.modeNw != ElytraTargetFlight.Mode_nw.RETREAT) {
            this.doubleValue2 = d0 - this.priv_dfx(box, box1, vec3d1) - 0.08;
            double d1 = this.doubleValue2;
            if (!(d1 > 0.03) && (d1 == 0.03 || 0.03 > d1)) {
                this.priv_qfx(vec3d1);
                return;
            }
        } else {
            double d2 = priv_sfx(box, box1, 0.0, 0.0);
            if (this.flag3 || d2 > var3 - 0.002 || d2 == var3 - 0.002 || !this.flag && var1.horizontalCollision) {
                this.priv_rfx();
                return;
            }
        }

        double d3;
        if (!this.flag) {
            d3 = 1.0;
        } else {
            d3 = 0.9;
        }

        this.doubleValue = d3;
        this.flag = false;
        Vec3d vec3d2x;
        if (this.modeNw != ElytraTargetFlight.Mode_nw.RETREAT) {
            vec3d2x = vec3d1;
        } else {
            vec3d2x = this.vec3d2;
        }

        this.vec3d = vec3d2x;
    }

    private double priv_dfx(Box var1, Box var2, Vec3d var3) {
        double d0 = var1.getLengthX();
        double d1 = var2.getLengthX();
        double d2 = var1.getLengthZ();
        double d3 = var2.getLengthZ();
        double d4 = Math.abs(var3.x);
        double d5 = Math.abs(var3.z);
        return Math.min((d1 + d0) * 0.5 / d4, (d3 + d2) * 0.5 / d5);
    }

    private void priv_qfx(Vec3d var1) {
        ThreadLocalRandom threadlocalrandom = ThreadLocalRandom.current();
        double d0 = threadlocalrandom.nextDouble(90.0, 130.0);
        float f;
        if (!threadlocalrandom.nextBoolean()) {
            f = 0.0F;
        } else {
            f = 0.0F;
        }

        this.vec3d2 = priv_zfx(var1, (double)f * d0);
        this.modeNw = ElytraTargetFlight.Mode_nw.CONTACT;
        this.flag = true;
        this.flag3 = false;
        this.intValue2 = 0;
        this.vec3d = Vec3d.ZERO;
    }

    private void priv_rfx() {
        this.modeNw = ElytraTargetFlight.Mode_nw.FAR_PAUSE;
        this.intValue = ThreadLocalRandom.current().nextInt(2);
        this.flag = true;
        this.intValue2 = 0;
        this.vec3d = Vec3d.ZERO;
    }

    private Vec3d priv_efx(ClientPlayerEntity var1, Vec3d var2, double var3, double var5) {
        double d0 = var2.horizontalLengthSquared();
        Vec3d vec3d4;
        if ((d0 > 0.0 || d0 != 0.0) && !priv_vfx(var1, var2)) {
            boolean flagx;
            if (this.modeNw != ElytraTargetFlight.Mode_nw.RETREAT) {
                flagx = false;
            } else {
                flagx = true;
            }

            boolean flag1;
            label54: {
                if (!flagx) {
                    double d1 = this.doubleValue2;
                    if (!(d1 > 0.65) && d1 != 0.65 && 0.65 > d1 && Math.abs(var1.getY() - this.livingEntity.getY()) > 0.6) {
                        flag1 = true;
                        break label54;
                    }
                }

                flag1 = false;
            }

            Vec3d vec3d1;
            label66: {
                if (!flag1) {
                    int i;
                    if (this.intValue2 == 0) {
                        i = 1;
                    } else {
                        i = this.intValue2;
                    }

                    Vec3d vec3dx = this.priv_ifx(var1, i, var3, var5, flagx);
                    if (vec3dx != Vec3d.ZERO) {
                        vec3d1 = vec3dx;
                        break label66;
                    }

                    Vec3d vec3d2x = this.priv_ifx(var1, 0 - i, var3, var5, flagx);
                    if (vec3d2x != Vec3d.ZERO) {
                        vec3d1 = vec3d2x;
                        break label66;
                    }
                }

                Vec3d vec3d3x = priv_ufx(var1, var2);
                if (vec3d3x == Vec3d.ZERO) {
                    if (!flagx) {
                        this.priv_qfx(this.vec3d);
                    } else {
                        this.priv_rfx();
                    }

                    return Vec3d.ZERO;
                }

                vec3d1 = vec3d3x;
            }

            vec3d4 = vec3d1;
        } else {
            vec3d4 = var2;
        }

        return vec3d4;
    }

    private Vec3d priv_ifx(ClientPlayerEntity var1, int var2, double var3, double var5, boolean var7) {
        Box box = var1.getBoundingBox();
        Box box1 = this.livingEntity.getBoundingBox();
        double d0 = priv_sfx(box, box1, 0.0, 0.0);
        int[] aint = INT_VALUES;
        int i = aint.length;
        int j = 0;

        Vec3d vec3d3x;
        while (true) {
            if (j >= i) {
                vec3d3x = Vec3d.ZERO;
                break;
            }

            int k = aint[j];
            Vec3d vec3d1 = this.vec3d;
            Vec3d vec3dx = priv_zfx(vec3d1, (double)(var2 * k));
            double d1;
            if (!var7) {
                d1 = var3;
            } else {
                d1 = this.priv_xfx(box, box1, vec3dx, var3, var5);
            }

            Vec3d vec3d2x = vec3dx.multiply(d1);
            label38:
            if (d1 > 0.02 || d1 == 0.02 || !(0.02 > d1)) {
                if (var7) {
                    double d2 = priv_sfx(box, box1, vec3d2x.x, vec3d2x.z);
                    if (!(d2 > d0) && d2 != d0 && d0 > d2) {
                        break label38;
                    }
                }

                if (priv_vfx(var1, vec3d2x)) {
                    this.intValue2 = var2;
                    if (var7) {
                        this.vec3d2 = vec3dx;
                    }

                    vec3d3x = vec3d2x;
                    break;
                }
            }

            j++;
        }

        return vec3d3x;
    }

    public Vec2f steer(ClientPlayerEntity var1, LivingEntity var2, double var3, float var5, float var6) {
        double d0 = Math.toRadians((double)var1.getYaw());
        Vec3d vec3dx = new Vec3d(-Math.sin(d0), 0.0, Math.cos(d0));
        Vec3d vec3d1 = new Vec3d(Math.cos(d0), 0.0, Math.sin(d0));
        double d3;
        double d4;
        if (!((double)Math.abs(var5) > 1.0E-4) && !((double)Math.abs(var6) > 1.0E-4)) {
            if (var2 == null) {
                this.reset();
                return Vec2f.ZERO;
            }

            this.priv_kfx(var1, var2, var3);
            this.flag2 = true;
            double d1 = this.vec3d.dotProduct(vec3d1);
            double d2 = this.vec3d.dotProduct(vec3dx);
            double d5 = (double)((float)d2);
            d3 = (double)((float)d1);
            d4 = d5;
        } else {
            if (this.livingEntity != null) {
                this.vec3d3 = Vec3d.ZERO;
            }

            this.livingEntity = null;
            this.vec3d = vec3dx.multiply((double)var5).add(vec3d1.multiply((double)var6)).normalize();
            this.doubleValue = 0.86;
            this.flag2 = true;
            double d6 = (double)var5;
            d3 = (double)var6;
            d4 = d6;
        }

        return new Vec2f((float)d3, (float)d4);
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_nw {
        APPROACH,
        CONTACT,
        RETREAT,
        FAR_PAUSE;
    }
}
