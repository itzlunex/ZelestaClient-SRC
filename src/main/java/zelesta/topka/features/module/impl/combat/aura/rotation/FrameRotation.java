package zelesta.topka.features.module.impl.combat.aura.rotation;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.utils.aura.AuraRaycast;
import zelesta.topka.other.utils.math.GcdUtil;

@Environment(EnvType.CLIENT)
public class FrameRotation implements AuraRotation {
    private static final double DOUBLE_VALUE = 0.08;
    private final Random random = new Random();
    private final FrameRotation.Inner_tb innerTb = new FrameRotation.Inner_tb(this.random);
    private final FrameRotation.Inner_sy innerSy = new FrameRotation.Inner_sy(this.random);
    private int minValue = Integer.MIN_VALUE;
    private Rotation rotation;

    @Override
    public void reset() {
        this.innerTb.reset();
        this.innerSy.reset();
        this.minValue = Integer.MIN_VALUE;
        this.rotation = null;
    }

    @Override
    public void onFrame(AttackAura attackAura, LivingEntity target) {
        if (mc.player != null && target != null && this.rotation != null && !mc.player.isBlocking()) {
            this.applyRotation(this.rotation, target);
        }
    }

    private static Rotation rotationTo(Rotation rotation, Vec3d eyePos, Vec3d predictedAimPoint) {
        double deltaX = predictedAimPoint.x - eyePos.x;
        double deltaY = predictedAimPoint.y - eyePos.y;
        double deltaZ = predictedAimPoint.z - eyePos.z;
        double length = Math.hypot(deltaX, deltaZ);
        float f = (float)MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0);
        float clamped = (float)MathHelper.clamp(-Math.toDegrees(Math.atan2(deltaY, Math.max(1.0E-6, length))), -90.0, 90.0);
        return new Rotation(rotation.yaw + MathHelper.wrapDegrees(f - rotation.yaw), clamped);
    }

    private void applyRotation(Rotation rotation, LivingEntity target) {
        float yawReturnSpeed = mc.player.isGliding() && target.isGliding() ? 360.0F : 45.0F;
        RotationComponent.update(rotation, 180.0F, 180.0F, yawReturnSpeed, yawReturnSpeed, 2, 15, false);
    }

    @Override
    public void onRotation(AttackAura attackAura, LivingEntity target, Vec3d predictedAimPoint, boolean isOutOfReach) {
        if (mc.player != null && target != null) {
            if (mc.player.isBlocking()) {
                this.innerSy.onTeleportReset();
                this.rotation = null;
            } else {
                if (this.minValue != target.getId()) {
                    this.innerTb.reset();
                    this.minValue = target.getId();
                }

                int age = mc.player.age;
                Vec3d eyePos = mc.player.getEyePos();
                double range = Math.max(0.5, (double)Math.max(attackAura.range.getValue(), attackAura.aimRange.getValue()));
                boolean throughWalls = attackAura.throughWalls.getValue();
                Rotation rotation = new Rotation(mc.player.getYaw(), mc.player.getPitch());
                Vec3d aimPoint = this.innerTb.selectAimPoint(age, target.getId(), target.getBoundingBox(), eyePos, range);
                Rotation rotation2 = rotationTo(rotation, eyePos, aimPoint);
                if (!AuraRaycast.hits(eyePos, target, rotation2.yaw, rotation2.pitch, range, throughWalls)) {
                    Rotation rotation3 = AuraRaycast.nearestHitRotation(target, eyePos, rotation.yaw, rotation.pitch, range, throughWalls, 0.08);
                    if (rotation3 != null) {
                        rotation2 = rotation3;
                    } else if (predictedAimPoint != null) {
                        rotation2 = rotationTo(rotation, eyePos, predictedAimPoint);
                    }
                }

                double length = Math.hypot(target.getX() - eyePos.x, target.getZ() - eyePos.z);
                float f = Math.max(0.1F, attackAura.shardSpeed.getValue()) * (mc.player.isGliding() ? 3.0F : 1.0F);
                Rotation rotation3 = this.innerSy.step(age, rotation, rotation2, length, f, isOutOfReach);
                this.rotation = rotation3;
                this.applyRotation(rotation3, target);
            }
        }
    }

    @Override
    public void onAttack() {
        this.innerTb.onAttack();
        this.innerSy.onAttack();
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_sy {
        private static final double DOUBLE_VALUE_2 = 0.2;
        private static final double DOUBLE_VALUE_3 = 1.25;
        private static final int INT_VALUE = 4;
        private final Random random2;
        private boolean flag;
        private int minValue2 = Integer.MIN_VALUE;
        private Rotation rotation2 = new Rotation(0.0F, 0.0F);
        private float floatValue;
        private float floatValue2;
        private float floatValue3;
        private float floatValue4;
        private float floatValue5;
        private float floatValue6;
        private float yaw;
        private float pitch;
        private boolean flag2;
        private float floatValue9;
        private float floatValue10;
        private double doubleValue = 1.0;
        private double doubleValue2;
        private double doubleValue3;
        private double doubleValue4;
        private int intValue2;
        private int intValue3;
        private int intValue4;

        public Inner_sy(Random random) {
            this.random2 = random;
        }

        public void reset() {
            this.flag = false;
            this.minValue2 = Integer.MIN_VALUE;
            this.rotation2 = new Rotation(0.0F, 0.0F);
            this.resetState();
            this.doubleValue = 1.0;
            this.doubleValue4 = 0.0;
            this.intValue4 = 0;
        }

        public Rotation step(int minValue, Rotation rotation, Rotation rotation2, double length, float var6, boolean isOutOfReach) {
            if (this.flag && minValue == this.minValue2) {
                return this.rotation2;
            } else {
                double gcdValue = Math.max(1.0E-4, (double)GcdUtil.getGCDValue());
                if (this.flag && minValue >= this.minValue2 && minValue - this.minValue2 <= 2) {
                    if (minValue - this.minValue2 == 2) {
                        this.floatValue *= 0.45F;
                        this.floatValue2 *= 0.45F;
                        this.floatValue3 *= 0.35F;
                        this.floatValue4 *= 0.35F;
                        this.floatValue9 *= 0.55F;
                        this.floatValue10 *= 0.55F;
                    }

                    float deltaYaw = Math.abs(MathHelper.wrapDegrees(rotation.yaw - this.rotation2.yaw));
                    float deltaPitch = Math.abs(rotation.pitch - this.rotation2.pitch);
                    float f2 = Math.max((float)(gcdValue * 4.0), 4.0F);
                    if (deltaYaw > 38.0F || deltaPitch > 28.0F) {
                        this.resetState();
                    } else if (deltaYaw > f2 || deltaPitch > f2) {
                        this.floatValue *= 0.65F;
                        this.floatValue2 *= 0.65F;
                        this.floatValue3 *= 0.5F;
                        this.floatValue4 *= 0.5F;
                    }
                } else {
                    this.resetState();
                }

                this.doubleValue = MathHelper.clamp(this.doubleValue + 0.2 * (1.0 - this.doubleValue) + this.random2.nextGaussian() * 0.03, 0.88, 1.14);
                this.doubleValue2 = this.doubleValue2 * 0.6 + this.random2.nextGaussian() * 0.02;
                this.doubleValue3 = this.doubleValue3 * 0.6 + this.random2.nextGaussian() * 0.016;
                this.doubleValue4 = MathHelper.clamp(this.doubleValue4 * 0.78 + this.random2.nextGaussian() * 0.02, -0.1, 0.1);
                float deltaYaw = MathHelper.wrapDegrees(rotation2.yaw - rotation.yaw);
                float deltaPitch = MathHelper.clamp(rotation2.pitch, -90.0F, 90.0F) - MathHelper.clamp(rotation.pitch, -90.0F, 90.0F);
                float length2 = (float)Math.hypot((double)deltaYaw, (double)deltaPitch);
                double length3 = Double.isFinite(length) ? Math.max(0.0, length) : 2.5;
                double d2 = (double)distanceFactor((float)length3);
                if (length3 < 0.7 && Math.abs(deltaYaw) > 45.0F) {
                    d2 *= 0.75;
                }

                double d3 = this.doubleValue * (double)var6;
                float f3 = (0.72F + 0.16F * turnFactor(Math.abs(deltaYaw))) * (float)this.doubleValue;
                float f4 = (0.68F + 0.16F * turnFactor(Math.abs(deltaPitch))) * (float)this.doubleValue;
                if (isOutOfReach) {
                    f3 *= 1.06F;
                    f4 *= 1.06F;
                }

                if (this.intValue4 > 0) {
                    this.intValue4--;
                    f3 *= 0.96F;
                    f4 *= 0.96F;
                }

                if (this.flag2) {
                    float deltaYaw2 = MathHelper.wrapDegrees(rotation2.yaw - this.yaw);
                    float deltaPitch2 = rotation2.pitch - this.pitch;
                    if (Math.abs(deltaYaw2) < 32.0F && Math.abs(deltaPitch2) < 24.0F) {
                        float deltaYaw3 = MathHelper.clamp(deltaYaw2, -22.0F, 22.0F);
                        float deltaPitch3 = MathHelper.clamp(deltaPitch2, -14.0F, 14.0F);
                        this.floatValue9 = deltaYaw3 * this.floatValue9 < 0.0F && Math.abs(deltaYaw3) > 1.8F ? deltaYaw3 * 0.55F : this.floatValue9 * 0.35F + deltaYaw3 * 0.65F;
                        this.floatValue10 = deltaPitch3 * this.floatValue10 < 0.0F && Math.abs(deltaPitch3) > 1.5F ? deltaPitch3 * 0.55F : this.floatValue10 * 0.35F + deltaPitch3 * 0.65F;
                    } else {
                        this.floatValue9 *= 0.35F;
                        this.floatValue10 *= 0.35F;
                    }
                }

                this.yaw = rotation2.yaw;
                this.pitch = rotation2.pitch;
                this.flag2 = true;
                float f30 = maxStep((float)d2, (float)d3, (float)length3, var6);
                float f31 = maxPitchStep((float)d2, (float)d3, var6);
                float clamped = (float)MathHelper.clamp(0.68 + 0.22 * d2, 0.64, 0.9);
                float clamped2 = MathHelper.clamp(deltaYaw * f3 + this.floatValue9 * clamped, -f30, f30);
                float clamped3 = MathHelper.clamp(deltaPitch * f4 + this.floatValue10 * clamped, -f31, f31);
                float f10 = Math.abs(deltaYaw) > 30.0F ? 0.86F : 0.94F;
                float f11 = Math.abs(deltaPitch) > 24.0F ? 0.85F : 0.93F;
                float f12 = this.floatValue * deltaYaw < 0.0F ? 1.38F : 1.0F;
                float f13 = this.floatValue2 * deltaPitch < 0.0F ? 1.38F : 1.0F;
                float f14 = (clamped2 - this.floatValue) * f10 * f12;
                float f15 = (clamped3 - this.floatValue2) * f11 * f13;
                float f16 = Math.min((float)((4.8 + 6.4 * d2) * d3), 11.4F * var6);
                float f17 = Math.min((float)((3.5 + 4.4 * d2) * d3), 8.0F * var6);
                float f18 = limitChange(f14, this.floatValue3, f16);
                float f19 = limitChange(f15, this.floatValue4, f17);
                this.floatValue3 = f18;
                this.floatValue4 = f19;
                this.floatValue = MathHelper.clamp(this.floatValue + f18, -f30, f30);
                this.floatValue2 = MathHelper.clamp(this.floatValue2 + f19, -f31, f31);
                double clamped4 = length2 < 0.8F ? MathHelper.clamp((double)length2 * 1.5, 0.05, 0.35) : MathHelper.clamp((double)length2 / 8.0, 0.35, 1.0);
                float f20 = this.floatValue + (float)(this.doubleValue2 * clamped4);
                float f21 = this.floatValue2 + (float)(this.doubleValue3 * clamped4) + (float)((double)this.floatValue * this.doubleValue4 * 0.045);
                if ((double)Math.abs(f20) < gcdValue * 0.18 && (double)Math.abs(deltaYaw) < gcdValue * 0.45) {
                    this.floatValue5 *= 0.65F;
                } else if (f20 * this.floatValue5 < 0.0F && (double)Math.abs(f20) > gcdValue) {
                    this.floatValue5 *= 0.45F;
                }

                if ((double)Math.abs(f21) < gcdValue * 0.18 && (double)Math.abs(deltaPitch) < gcdValue * 0.45) {
                    this.floatValue6 *= 0.65F;
                } else if (f21 * this.floatValue6 < 0.0F && (double)Math.abs(f21) > gcdValue) {
                    this.floatValue6 *= 0.45F;
                }

                boolean flagx = (double)Math.abs(f20 + this.floatValue5) >= gcdValue * 0.55;
                boolean flag1 = (double)Math.abs(f21 + this.floatValue6) >= gcdValue * 0.55;
                if (this.intValue2 >= 4 && flag1 && gcdValue <= 0.75) {
                    float f22 = deltaYaw != 0.0F ? Math.signum(deltaYaw) : (this.doubleValue2 >= 0.0 ? 1.0F : -1.0F);
                    f20 += f22 * (float)(gcdValue * 0.6);
                }

                if (this.intValue3 >= 4 && flagx && Math.abs(rotation.pitch) < 88.0F && gcdValue <= 0.75) {
                    float f34 = deltaPitch != 0.0F ? Math.signum(deltaPitch) : (this.doubleValue3 >= 0.0 ? 1.0F : -1.0F);
                    f21 += f34 * (float)(gcdValue * 0.6);
                }

                float yaw = quantizeYaw(rotation.yaw, f20 + this.floatValue5, gcdValue);
                float pitch = quantizePitch(rotation.pitch, f21 + this.floatValue6, gcdValue);
                float deltaYaw2 = yaw - rotation.yaw;
                float deltaPitch2 = pitch - rotation.pitch;
                float f26 = (float)(gcdValue * 2.25);
                this.floatValue5 = MathHelper.clamp(f20 + this.floatValue5 - deltaYaw2, -f26, f26);
                if (Math.abs(pitch) >= 89.999F) {
                    this.floatValue6 = 0.0F;
                    this.floatValue2 = 0.0F;
                } else {
                    this.floatValue6 = MathHelper.clamp(f21 + this.floatValue6 - deltaPitch2, -f26, f26);
                }

                this.intValue2 = deltaYaw2 == 0.0F ? this.intValue2 + 1 : 0;
                this.intValue3 = deltaPitch2 == 0.0F ? this.intValue3 + 1 : 0;
                this.minValue2 = minValue;
                this.flag = true;
                this.rotation2 = new Rotation(yaw, pitch);
                return this.rotation2;
            }
        }

        private static float maxStep(float var0, float var1, float length, float var3) {
            float base = (18.0F + 26.0F * var0) * var1 * (length < 0.8F ? 0.85F : 1.0F);
            return MathHelper.clamp(base, 4.0F * var3, 45.0F * var3);
        }

        private static float turnFactor(float deltaYaw) {
            return MathHelper.clamp(deltaYaw / 35.0F, 0.0F, 1.0F);
        }

        private static float limitChange(float var0, float var1, float var2) {
            float maxStep = Math.max(0.0F, var2);
            return MathHelper.clamp(var0, var1 - maxStep, var1 + maxStep);
        }

        private static float quantizeYaw(float yaw, float var1, double gcdValue) {
            return yaw + (float)((double)Math.round((double)var1 / gcdValue) * gcdValue);
        }

        private void resetState() {
            this.floatValue = this.floatValue2 = 0.0F;
            this.floatValue3 = this.floatValue4 = 0.0F;
            this.floatValue5 = this.floatValue6 = 0.0F;
            this.floatValue9 = this.floatValue10 = 0.0F;
            this.flag2 = false;
            this.doubleValue2 = this.doubleValue3 = 0.0;
            this.intValue2 = this.intValue3 = 0;
        }

        private static float quantizePitch(float pitch, float var1, double gcdValue) {
            long i = Math.round((double)var1 / gcdValue);

            while (i != 0L && Math.abs((double)pitch + (double)i * gcdValue) > 90.0) {
                i -= (long)Long.signum(i);
            }

            return pitch + (float)((double)i * gcdValue);
        }

        private static float maxPitchStep(float var0, float var1, float var2) {
            float base = (12.0F + 18.0F * var0) * var1;
            return MathHelper.clamp(base, 3.0F * var2, 32.0F * var2);
        }

        private static float distanceFactor(float length) {
            return MathHelper.clamp((length - 0.5F) / 3.0F, 0.15F, 1.0F);
        }

        public void onTeleportReset() {
            this.resetState();
            this.minValue2 = Integer.MIN_VALUE;
            this.flag = false;
        }

        public void onAttack() {
            this.intValue4 = 2;
            this.doubleValue2 = this.doubleValue2 + this.random2.nextGaussian() * 0.015;
            this.doubleValue3 = this.doubleValue3 + this.random2.nextGaussian() * 0.012;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_tb {
        private static final double DOUBLE_VALUE_4 = 0.08;
        private static final double DOUBLE_VALUE_5 = 0.36;
        private static final double DOUBLE_VALUE_6 = 0.82;
        private final Random random3;
        private int minValue3 = Integer.MIN_VALUE;
        private int minValue4 = Integer.MIN_VALUE;
        private double doubleValue5;
        private double doubleValue6 = 0.1;
        private double doubleValue7;
        private double doubleValue8;
        private double doubleValue9 = 0.1;
        private double doubleValue10;
        private int intValue5;

        public Inner_tb(Random random) {
            this.random3 = random;
        }

        public void reset() {
            this.minValue3 = Integer.MIN_VALUE;
            this.minValue4 = Integer.MIN_VALUE;
            this.doubleValue5 = this.randomBetween(-0.14, 0.14);
            this.doubleValue6 = this.randomBetween(-0.1, 0.22);
            this.doubleValue7 = this.randomBetween(-0.14, 0.14);
            this.doubleValue8 = this.doubleValue5;
            this.doubleValue9 = this.doubleValue6;
            this.doubleValue10 = this.doubleValue7;
            this.intValue5 = 7 + this.random3.nextInt(10);
        }

        private static Vec3d limitDistance(Vec3d eyePos, Vec3d vec, Box box, double var3) {
            if (eyePos.distanceTo(vec) <= var3) {
                return vec;
            } else {
                Vec3d vec2 = new Vec3d(
                    MathHelper.clamp(eyePos.x, box.minX, box.maxX),
                    MathHelper.clamp(eyePos.y, box.minY, box.maxY),
                    MathHelper.clamp(eyePos.z, box.minZ, box.maxZ)
                );
                if (eyePos.distanceTo(vec2) > var3) {
                    return vec2;
                } else {
                    double d0 = 0.0;
                    double d1 = 1.0;

                    for (int i = 0; i < 12; i++) {
                        double d2 = (d0 + d1) * 0.5;
                        if (eyePos.distanceTo(vec2.lerp(vec, d2)) <= var3) {
                            d0 = d2;
                        } else {
                            d1 = d2;
                        }
                    }

                    return vec2.lerp(vec, d0);
                }
            }
        }

        private static Box hitArea(Box boundingBox) {
            double lengthX = boundingBox.getLengthX();
            double lengthY = boundingBox.getLengthY();
            double lengthZ = boundingBox.getLengthZ();
            double d3 = Math.min(Math.max(0.08, lengthX * 0.16), lengthX * 0.36);
            double d4 = Math.min(Math.max(0.08, lengthZ * 0.16), lengthZ * 0.36);
            double d5 = boundingBox.minX + d3;
            double d6 = boundingBox.maxX - d3;
            if (d5 > d6) {
                d5 = d6 = (boundingBox.minX + boundingBox.maxX) * 0.5;
            }

            double d7 = boundingBox.minZ + d4;
            double d8 = boundingBox.maxZ - d4;
            if (d7 > d8) {
                d7 = d8 = (boundingBox.minZ + boundingBox.maxZ) * 0.5;
            }

            double d9 = Math.min(0.06, lengthY * 0.15);
            double d10 = Math.max(boundingBox.minY + d9, boundingBox.minY + lengthY * 0.36);
            double d11 = Math.min(boundingBox.maxY - d9, boundingBox.minY + lengthY * 0.82);
            if (d10 > d11) {
                d10 = d11 = boundingBox.minY + lengthY * 0.62;
            }

            return new Box(d5, d10, d7, d6, d11, d8);
        }

        private double randomBetween(double var1, double var3) {
            return var1 + (var3 - var1) * this.random3.nextDouble();
        }

        private static float distanceFactor(float length) {
            return MathHelper.clamp(length / 3.0F, 0.2F, 1.0F);
        }

        public Vec3d selectAimPoint(int minValue, int minValue2, Box boundingBox, Vec3d eyePos, double range) {
            if (minValue2 != this.minValue4 || minValue < this.minValue3 || this.minValue3 != Integer.MIN_VALUE && minValue - this.minValue3 > 5) {
                this.reset();
                this.minValue4 = minValue2;
            }

            if (minValue != this.minValue3) {
                if (this.intValue5 <= 0) {
                    this.doubleValue8 = this.randomBetween(-0.28, 0.28);
                    this.doubleValue9 = this.randomBetween(-0.48, 0.48);
                    this.doubleValue10 = this.randomBetween(-0.28, 0.28);
                    this.intValue5 = 8 + this.random3.nextInt(12);
                } else {
                    this.intValue5--;
                }

                double d0 = 0.24;
                this.doubleValue5 = MathHelper.clamp(
                    this.doubleValue5 + d0 * (this.doubleValue8 - this.doubleValue5) + this.random3.nextGaussian() * 0.022, -0.36, 0.36
                );
                this.doubleValue6 = MathHelper.clamp(
                    this.doubleValue6 + d0 * (this.doubleValue9 - this.doubleValue6) + this.random3.nextGaussian() * 0.034, -0.58, 0.58
                );
                this.doubleValue7 = MathHelper.clamp(
                    this.doubleValue7 + d0 * (this.doubleValue10 - this.doubleValue7) + this.random3.nextGaussian() * 0.022, -0.36, 0.36
                );
                this.minValue3 = minValue;
            }

            Box box = hitArea(boundingBox);
            Vec3d center = box.getCenter();
            double length = Math.hypot(center.x - eyePos.x, center.z - eyePos.z);
            double d2 = (double)distanceFactor((float)length);
            double clamped = MathHelper.clamp(center.x + this.doubleValue5 * d2 * box.getLengthX() * 0.5, box.minX, box.maxX);
            double clamped2 = MathHelper.clamp(center.y + this.doubleValue6 * d2 * box.getLengthY() * 0.5, box.minY, box.maxY);
            double clamped3 = MathHelper.clamp(center.z + this.doubleValue7 * d2 * box.getLengthZ() * 0.5, box.minZ, box.maxZ);
            return limitDistance(eyePos, new Vec3d(clamped, clamped2, clamped3), box, Math.max(0.4, range - 0.04));
        }

        public void onAttack() {
            this.doubleValue8 = MathHelper.clamp(this.doubleValue8 + this.random3.nextGaussian() * 0.1, -0.38, 0.38);
            this.doubleValue9 = MathHelper.clamp(this.doubleValue9 + this.random3.nextGaussian() * 0.1, -0.36, 0.38);
            this.doubleValue10 = MathHelper.clamp(this.doubleValue10 + this.random3.nextGaussian() * 0.1, -0.38, 0.38);
            this.intValue5 = 5 + this.random3.nextInt(10);
        }
    }
}
