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
    private LivingEntity target;
    private ElytraTargetFlight.Mode_nw approach = ElytraTargetFlight.Mode_nw.APPROACH;
    private boolean flag;
    private boolean flag2;
    private boolean flag3;
    private int intValue;
    private int intValue2;
    private Vec3d zero = Vec3d.ZERO;
    private Vec3d zero2 = Vec3d.ZERO;
    private Vec3d zero3 = Vec3d.ZERO;
    private double doubleValue;
    private double doubleValue2;

    public void reset() {
        this.target = null;
        this.pauseLeg();
        this.approach = ElytraTargetFlight.Mode_nw.APPROACH;
        this.flag = false;
        this.flag3 = false;
        this.intValue = 0;
        this.intValue2 = 0;
        this.zero2 = Vec3d.ZERO;
        this.doubleValue = 0.0;
        this.doubleValue2 = 0.0;
    }

    public void move(ClientPlayerEntity player, MoveEvent moveEvent, double var3, double tpAuraRetreat) {
        if (this.flag2) {
            double d0 = this.doubleValue;
            double d1;
            if (this.target == null) {
                d1 = d0 * var3;
            } else {
                label76: {
                    double d2;
                    if (this.approach != ElytraTargetFlight.Mode_nw.RETREAT) {
                        if (this.approach != ElytraTargetFlight.Mode_nw.APPROACH) {
                            d1 = d0 * var3;
                            break label76;
                        }

                        d2 = Math.min(d0 * var3, this.doubleValue2);
                    } else {
                        d2 = this.travelTimeTo(player.getBoundingBox(), this.target.getBoundingBox(), this.zero, d0 * var3, tpAuraRetreat);
                    }

                    d1 = d2;
                }
            }

            Vec3d movement;
            Vec3d approachMotion = this.zero.multiply(d1);
            movement = moveEvent.getMovement();
            label58:
            if (player.hurtTime <= 0 && player.isOnGround() && !(movement.y > 0.0)) {
                Vec3d zero;
                if (this.target == null) {
                    this.zero3 = this.limitAcceleration(this.zero3, approachMotion, 0.17);
                    double d3 = this.zero3.horizontalLength();
                    if (!(d3 > var3) || !(d3 > 1.0E-4)) {
                        break label58;
                    }

                    zero = this.zero3.multiply(var3 / d3);
                } else {
                    zero = this.avoidObstacles(player, approachMotion, d0 * var3, tpAuraRetreat);
                }

                this.zero3 = zero;
            } else {
                Vec3d zero = new Vec3d(movement.x, 0.0, movement.z);
                double d4;
                if (player.hurtTime <= 0) {
                    d4 = 0.1;
                } else {
                    d4 = 0.055;
                }

                this.zero3 = this.limitAcceleration(zero, approachMotion, d4);
            }

            if (this.approach == ElytraTargetFlight.Mode_nw.RETREAT && this.target != null) {
                double d5 = horizontalGap(player.getBoundingBox(), this.target.getBoundingBox(), this.zero3.x, this.zero3.z);
                boolean flagx;
                if (!(d5 > tpAuraRetreat - 0.002) && d5 != tpAuraRetreat - 0.002) {
                    flagx = false;
                } else {
                    flagx = true;
                }

                this.flag3 = flagx;
            }

            player.setVelocity(this.zero3.x, player.getVelocity().y, this.zero3.z);
            moveEvent.setMovement(new Vec3d(this.zero3.x, movement.y, this.zero3.z));
        }
    }

    private static double horizontalGap(Box box, Box box1, double x, double z) {
        return Math.hypot(
            Math.max(0.0, Math.max(box.minX + x - box1.maxX, box1.minX - box.maxX - x)),
            Math.max(0.0, Math.max(box.minZ + z - box1.maxZ, box1.minZ - box.maxZ - z))
        );
    }

    public boolean canStrike(ClientPlayerEntity player, LivingEntity target) {
        if (this.flag2
            && this.target == target
            && (this.approach == ElytraTargetFlight.Mode_nw.APPROACH || this.approach == ElytraTargetFlight.Mode_nw.CONTACT)) {
            double d0 = horizontalGap(player.getBoundingBox(), target.getBoundingBox(), 0.0, 0.0);
            if (!(d0 > 0.11) && (d0 == 0.11 || 0.11 > d0)) {
                return true;
            }
        }

        return false;
    }

    public void pauseLeg() {
        this.flag2 = false;
        this.zero = Vec3d.ZERO;
        this.zero3 = Vec3d.ZERO;
    }

    private double travelTimeTo(Box box, Box box1, Vec3d zero, double var4, double tpAuraRetreat) {
        double d0 = horizontalGap(box, box1, zero.x * var4, zero.z * var4);
        double d1;
        if (d0 > tpAuraRetreat || d0 != tpAuraRetreat && !(tpAuraRetreat > d0)) {
            double d2 = var4;
            double d3 = 0.0;

            while (d2 - d3 > 5.0E-4) {
                double d4 = horizontalGap(box, box1, zero.x * (d3 + d2) * 0.5, zero.z * (d3 + d2) * 0.5);
                double d5;
                double d6;
                if (!(d4 > tpAuraRetreat) && (d4 == tpAuraRetreat || tpAuraRetreat > d4)) {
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

    private static Vec3d limitToFreeMotion(ClientPlayerEntity player, Vec3d approachMotion) {
        int i = 0;
        double d0 = 0.0;
        double d1 = 1.0;

        while (i < 8) {
            double d2;
            double d3;
            if (!canMoveBy(player, approachMotion.multiply((d0 + d1) * 0.5))) {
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

        double d4 = approachMotion.horizontalLength();
        Vec3d zero;
        if (!(d0 * d4 > 0.02) && d0 * d4 != 0.02 && 0.02 > d0 * d4) {
            zero = Vec3d.ZERO;
        } else {
            zero = approachMotion.multiply(d0);
        }

        return zero;
    }

    private static boolean canMoveBy(ClientPlayerEntity player, Vec3d zero) {
        Box box = player.getBoundingBox();
        World entityWorld = player.getEntityWorld();
        double minY = box.minY;
        double minY2;
        if (canMoveWithoutCollision(player, box, zero)) {
            minY2 = minY;
        } else {
            double stepHeight = Math.min(0.125, (double)player.getStepHeight());
            Vec3d zero2 = new Vec3d(0.0, stepHeight, 0.0);
            if (!(stepHeight > 0.0) && (stepHeight == 0.0 || 0.0 > stepHeight) || !canMoveWithoutCollision(player, box, zero2) || !canMoveWithoutCollision(player, box.offset(zero2), zero)) {
                return false;
            }

            minY2 = minY + stepHeight;
        }

        double minY3 = box.minY;
        double minX = box.minX;
        double minZ = box.minZ;
        double maxX = box.maxX;
        double maxZ = box.maxZ;
        Box box1 = new Box(minX + 0.04, minY3 - 0.125 - 0.005, minZ + 0.04, maxX + -0.04, minY2, maxZ + -0.04);
        double d8 = Math.ceil(zero.horizontalLength() / 0.3);

        for (int i = 1; i <= (int)d8; i++) {
            if (!entityWorld.getBlockCollisions(player, box1.offset(zero.multiply((double)i / (double)((int)d8)))).iterator().hasNext()) {
                return false;
            }
        }

        return true;
    }

    private static boolean canMoveWithoutCollision(ClientPlayerEntity player, Box box, Vec3d zero) {
        double squaredDistance = Entity.adjustMovementForCollisions(player, zero, box, player.getEntityWorld(), List.of()).squaredDistanceTo(zero);
        boolean flagx;
        if (!(squaredDistance > 1.0E-10) && (squaredDistance == 1.0E-10 || 1.0E-10 > squaredDistance)) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private static Vec3d rotateY(Vec3d zero, double var1) {
        double d0 = Math.toRadians(var1);
        double cos = Math.cos(d0);
        double sin = Math.sin(d0);
        double x = zero.x;
        double z = zero.z;
        double x2 = zero.x;
        double z2 = zero.z;
        return new Vec3d(x * cos - sin * z, 0.0, z2 * cos + sin * x2);
    }

    private Vec3d limitAcceleration(Vec3d zero, Vec3d approachMotion, double var3) {
        Vec3d vec = approachMotion.subtract(zero);
        double d0 = vec.horizontalLength();
        Vec3d approachMotion2;
        if (!(d0 > var3)) {
            approachMotion2 = approachMotion;
        } else {
            approachMotion2 = zero.add(vec.multiply(var3 / d0));
        }

        return approachMotion2;
    }

    private void updateApproach(ClientPlayerEntity player, LivingEntity target, double tpAuraRetreat) {
        Vec3d vec = new Vec3d(target.getX() - player.getX(), 0.0, target.getZ() - player.getZ());
        double d0 = vec.horizontalLength();
        Vec3d zero;
        if (!(d0 > 1.0E-4)) {
            zero = new Vec3d(0.0, 0.0, 1.0);
        } else {
            zero = vec.multiply(1.0 / d0);
        }

        if (this.target != target) {
            this.target = target;
            this.approach = ElytraTargetFlight.Mode_nw.APPROACH;
            this.flag = true;
            this.intValue = 0;
            this.intValue2 = 0;
        }

        if (this.approach == ElytraTargetFlight.Mode_nw.FAR_PAUSE) {
            if (this.intValue > 0) {
                this.intValue += -1;
                this.zero = Vec3d.ZERO;
                return;
            }

            this.approach = ElytraTargetFlight.Mode_nw.APPROACH;
        }

        if (this.approach == ElytraTargetFlight.Mode_nw.CONTACT) {
            this.approach = ElytraTargetFlight.Mode_nw.RETREAT;
        }

        Box box = player.getBoundingBox();
        Box box1 = target.getBoundingBox();
        if (this.approach != ElytraTargetFlight.Mode_nw.RETREAT) {
            this.doubleValue2 = d0 - this.combinedRadius(box, box1, zero) - 0.08;
            double d1 = this.doubleValue2;
            if (!(d1 > 0.03) && (d1 == 0.03 || 0.03 > d1)) {
                this.pickStrafeDirection(zero);
                return;
            }
        } else {
            double d2 = horizontalGap(box, box1, 0.0, 0.0);
            if (this.flag3 || d2 > tpAuraRetreat - 0.002 || d2 == tpAuraRetreat - 0.002 || !this.flag && player.horizontalCollision) {
                this.resetApproach();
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
        Vec3d zero2;
        if (this.approach != ElytraTargetFlight.Mode_nw.RETREAT) {
            zero2 = zero;
        } else {
            zero2 = this.zero2;
        }

        this.zero = zero2;
    }

    private double combinedRadius(Box box, Box box1, Vec3d zero) {
        double lengthX = box.getLengthX();
        double lengthX2 = box1.getLengthX();
        double lengthZ = box.getLengthZ();
        double lengthZ2 = box1.getLengthZ();
        double x = Math.abs(zero.x);
        double z = Math.abs(zero.z);
        return Math.min((lengthX2 + lengthX) * 0.5 / x, (lengthZ2 + lengthZ) * 0.5 / z);
    }

    private void pickStrafeDirection(Vec3d zero) {
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        double d0 = threadLocalRandom.nextDouble(90.0, 130.0);
        float f;
        if (!threadLocalRandom.nextBoolean()) {
            f = 0.0F;
        } else {
            f = 0.0F;
        }

        this.zero2 = rotateY(zero, (double)f * d0);
        this.approach = ElytraTargetFlight.Mode_nw.CONTACT;
        this.flag = true;
        this.flag3 = false;
        this.intValue2 = 0;
        this.zero = Vec3d.ZERO;
    }

    private void resetApproach() {
        this.approach = ElytraTargetFlight.Mode_nw.FAR_PAUSE;
        this.intValue = ThreadLocalRandom.current().nextInt(2);
        this.flag = true;
        this.intValue2 = 0;
        this.zero = Vec3d.ZERO;
    }

    private Vec3d avoidObstacles(ClientPlayerEntity player, Vec3d approachMotion, double var3, double tpAuraRetreat) {
        double d0 = approachMotion.horizontalLengthSquared();
        Vec3d approachMotion2;
        if ((d0 > 0.0 || d0 != 0.0) && !canMoveBy(player, approachMotion)) {
            boolean flagx;
            if (this.approach != ElytraTargetFlight.Mode_nw.RETREAT) {
                flagx = false;
            } else {
                flagx = true;
            }

            boolean flag1;
            label54: {
                if (!flagx) {
                    double d1 = this.doubleValue2;
                    if (!(d1 > 0.65) && d1 != 0.65 && 0.65 > d1 && Math.abs(player.getY() - this.target.getY()) > 0.6) {
                        flag1 = true;
                        break label54;
                    }
                }

                flag1 = false;
            }

            Vec3d approachMotion3;
            label66: {
                if (!flag1) {
                    int i;
                    if (this.intValue2 == 0) {
                        i = 1;
                    } else {
                        i = this.intValue2;
                    }

                    Vec3d approachMotion4 = this.chooseApproachMotion(player, i, var3, tpAuraRetreat, flagx);
                    if (approachMotion4 != Vec3d.ZERO) {
                        approachMotion3 = approachMotion4;
                        break label66;
                    }

                    Vec3d approachMotion5 = this.chooseApproachMotion(player, 0 - i, var3, tpAuraRetreat, flagx);
                    if (approachMotion5 != Vec3d.ZERO) {
                        approachMotion3 = approachMotion5;
                        break label66;
                    }
                }

                Vec3d approachMotion4 = limitToFreeMotion(player, approachMotion);
                if (approachMotion4 == Vec3d.ZERO) {
                    if (!flagx) {
                        this.pickStrafeDirection(this.zero);
                    } else {
                        this.resetApproach();
                    }

                    return Vec3d.ZERO;
                }

                approachMotion3 = approachMotion4;
            }

            approachMotion2 = approachMotion3;
        } else {
            approachMotion2 = approachMotion;
        }

        return approachMotion2;
    }

    private Vec3d chooseApproachMotion(ClientPlayerEntity player, int var2, double var3, double tpAuraRetreat, boolean var7) {
        Box box = player.getBoundingBox();
        Box box1 = this.target.getBoundingBox();
        double d0 = horizontalGap(box, box1, 0.0, 0.0);
        int[] aint = INT_VALUES;
        int i = aint.length;
        int j = 0;

        Vec3d zero;
        while (true) {
            if (j >= i) {
                zero = Vec3d.ZERO;
                break;
            }

            int k = aint[j];
            Vec3d zero2 = this.zero;
            Vec3d zero3 = rotateY(zero2, (double)(var2 * k));
            double d1;
            if (!var7) {
                d1 = var3;
            } else {
                d1 = this.travelTimeTo(box, box1, zero3, var3, tpAuraRetreat);
            }

            Vec3d zero4 = zero3.multiply(d1);
            label38:
            if (d1 > 0.02 || d1 == 0.02 || !(0.02 > d1)) {
                if (var7) {
                    double d2 = horizontalGap(box, box1, zero4.x, zero4.z);
                    if (!(d2 > d0) && d2 != d0 && d0 > d2) {
                        break label38;
                    }
                }

                if (canMoveBy(player, zero4)) {
                    this.intValue2 = var2;
                    if (var7) {
                        this.zero2 = zero3;
                    }

                    zero = zero4;
                    break;
                }
            }

            j++;
        }

        return zero;
    }

    public Vec2f steer(ClientPlayerEntity player, LivingEntity target, double tpAuraRetreat, float forward, float strafe) {
        double yaw = Math.toRadians((double)player.getYaw());
        Vec3d vec = new Vec3d(-Math.sin(yaw), 0.0, Math.cos(yaw));
        Vec3d vec2 = new Vec3d(Math.cos(yaw), 0.0, Math.sin(yaw));
        double strafe2;
        double forward2;
        if (!((double)Math.abs(forward) > 1.0E-4) && !((double)Math.abs(strafe) > 1.0E-4)) {
            if (target == null) {
                this.reset();
                return Vec2f.ZERO;
            }

            this.updateApproach(player, target, tpAuraRetreat);
            this.flag2 = true;
            double dot = this.zero.dotProduct(vec2);
            double dot2 = this.zero.dotProduct(vec);
            double dot3 = (double)((float)dot2);
            strafe2 = (double)((float)dot);
            forward2 = dot3;
        } else {
            if (this.target != null) {
                this.zero3 = Vec3d.ZERO;
            }

            this.target = null;
            this.zero = vec.multiply((double)forward).add(vec2.multiply((double)strafe)).normalize();
            this.doubleValue = 0.86;
            this.flag2 = true;
            double forward3 = (double)forward;
            strafe2 = (double)strafe;
            forward2 = forward3;
        }

        return new Vec2f((float)strafe2, (float)forward2);
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_nw {
        APPROACH,
        CONTACT,
        RETREAT,
        FAR_PAUSE;
    }
}
