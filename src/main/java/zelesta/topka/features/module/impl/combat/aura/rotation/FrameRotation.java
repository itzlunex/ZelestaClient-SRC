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
    private int intValue = Integer.MIN_VALUE;
    private Rotation rotation;

    @Override
    public void reset() {
        this.innerTb.reset();
        this.innerSy.reset();
        this.intValue = Integer.MIN_VALUE;
        this.rotation = null;
    }

    @Override
    public void onFrame(AttackAura var1, LivingEntity var2) {
        if (mc.player != null && var2 != null && this.rotation != null && !mc.player.isBlocking()) {
            this.priv_bex(this.rotation, var2);
        }
    }

    private static Rotation priv_tex(Rotation var0, Vec3d var1, Vec3d var2) {
        double d0 = var2.x - var1.x;
        double d1 = var2.y - var1.y;
        double d2 = var2.z - var1.z;
        double d3 = Math.hypot(d0, d2);
        float f = (float)MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(d2, d0)) - 90.0);
        float f1 = (float)MathHelper.clamp(-Math.toDegrees(Math.atan2(d1, Math.max(1.0E-6, d3))), -90.0, 90.0);
        return new Rotation(var0.yaw + MathHelper.wrapDegrees(f - var0.yaw), f1);
    }

    private void priv_bex(Rotation var1, LivingEntity var2) {
        float f = mc.player.isGliding() && var2.isGliding() ? 360.0F : 45.0F;
        RotationComponent.update(var1, 180.0F, 180.0F, f, f, 2, 15, false);
    }

    @Override
    public void onRotation(AttackAura var1, LivingEntity var2, Vec3d var3, boolean var4) {
        if (mc.player != null && var2 != null) {
            if (mc.player.isBlocking()) {
                this.innerSy.onTeleportReset();
                this.rotation = null;
            } else {
                if (this.intValue != var2.getId()) {
                    this.innerTb.reset();
                    this.intValue = var2.getId();
                }

                int i = mc.player.age;
                Vec3d vec3d = mc.player.getEyePos();
                double d0 = Math.max(0.5, (double)Math.max(var1.range.getValue(), var1.aimRange.getValue()));
                boolean flag = var1.throughWalls.getValue();
                Rotation rotationx = new Rotation(mc.player.getYaw(), mc.player.getPitch());
                Vec3d vec3d1 = this.innerTb.selectAimPoint(i, var2.getId(), var2.getBoundingBox(), vec3d, d0);
                Rotation rotation1 = priv_tex(rotationx, vec3d, vec3d1);
                if (!AuraRaycast.hits(vec3d, var2, rotation1.yaw, rotation1.pitch, d0, flag)) {
                    Rotation rotation2 = AuraRaycast.nearestHitRotation(var2, vec3d, rotationx.yaw, rotationx.pitch, d0, flag, 0.08);
                    if (rotation2 != null) {
                        rotation1 = rotation2;
                    } else if (var3 != null) {
                        rotation1 = priv_tex(rotationx, vec3d, var3);
                    }
                }

                double d1 = Math.hypot(var2.getX() - vec3d.x, var2.getZ() - vec3d.z);
                float f = Math.max(0.1F, var1.shardSpeed.getValue()) * (mc.player.isGliding() ? 3.0F : 1.0F);
                Rotation rotation3 = this.innerSy.step(i, rotationx, rotation1, d1, f, var4);
                this.rotation = rotation3;
                this.priv_bex(rotation3, var2);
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
        private static final double DOUBLE_VALUE = 0.2;
        private static final double DOUBLE_VALUE_2 = 1.25;
        private static final int INT_VALUE = 4;
        private final Random random;
        private boolean flag;
        private int intValue = Integer.MIN_VALUE;
        private Rotation rotation = new Rotation(0.0F, 0.0F);
        private float floatValue;
        private float floatValue2;
        private float floatValue3;
        private float floatValue4;
        private float floatValue5;
        private float floatValue6;
        private float floatValue7;
        private float floatValue8;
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

        public Inner_sy(Random var1) {
            this.random = var1;
        }

        public void reset() {
            this.flag = false;
            this.intValue = Integer.MIN_VALUE;
            this.rotation = new Rotation(0.0F, 0.0F);
            this.priv_few();
            this.doubleValue = 1.0;
            this.doubleValue4 = 0.0;
            this.intValue4 = 0;
        }

        public Rotation step(int var1, Rotation var2, Rotation var3, double var4, float var6, boolean var7) {
            if (this.flag && var1 == this.intValue) {
                return this.rotation;
            } else {
                double d0 = Math.max(1.0E-4, (double)GcdUtil.getGCDValue());
                if (this.flag && var1 >= this.intValue && var1 - this.intValue <= 2) {
                    if (var1 - this.intValue == 2) {
                        this.floatValue *= 0.45F;
                        this.floatValue2 *= 0.45F;
                        this.floatValue3 *= 0.35F;
                        this.floatValue4 *= 0.35F;
                        this.floatValue9 *= 0.55F;
                        this.floatValue10 *= 0.55F;
                    }

                    float f = Math.abs(MathHelper.wrapDegrees(var2.yaw - this.rotation.yaw));
                    float f1 = Math.abs(var2.pitch - this.rotation.pitch);
                    float f2 = Math.max((float)(d0 * 4.0), 4.0F);
                    if (f > 38.0F || f1 > 28.0F) {
                        this.priv_few();
                    } else if (f > f2 || f1 > f2) {
                        this.floatValue *= 0.65F;
                        this.floatValue2 *= 0.65F;
                        this.floatValue3 *= 0.5F;
                        this.floatValue4 *= 0.5F;
                    }
                } else {
                    this.priv_few();
                }

                this.doubleValue = MathHelper.clamp(this.doubleValue + 0.2 * (1.0 - this.doubleValue) + this.random.nextGaussian() * 0.03, 0.88, 1.14);
                this.doubleValue2 = this.doubleValue2 * 0.6 + this.random.nextGaussian() * 0.02;
                this.doubleValue3 = this.doubleValue3 * 0.6 + this.random.nextGaussian() * 0.016;
                this.doubleValue4 = MathHelper.clamp(this.doubleValue4 * 0.78 + this.random.nextGaussian() * 0.02, -0.1, 0.1);
                float f27 = MathHelper.wrapDegrees(var3.yaw - var2.yaw);
                float f28 = MathHelper.clamp(var3.pitch, -90.0F, 90.0F) - MathHelper.clamp(var2.pitch, -90.0F, 90.0F);
                float f29 = (float)Math.hypot((double)f27, (double)f28);
                double d1 = Double.isFinite(var4) ? Math.max(0.0, var4) : 2.5;
                double d2 = (double)priv_uew((float)d1);
                if (d1 < 0.7 && Math.abs(f27) > 45.0F) {
                    d2 *= 0.75;
                }

                double d3 = this.doubleValue * (double)var6;
                float f3 = (0.72F + 0.16F * priv_lew(Math.abs(f27))) * (float)this.doubleValue;
                float f4 = (0.68F + 0.16F * priv_lew(Math.abs(f28))) * (float)this.doubleValue;
                if (var7) {
                    f3 *= 1.06F;
                    f4 *= 1.06F;
                }

                if (this.intValue4 > 0) {
                    this.intValue4--;
                    f3 *= 0.96F;
                    f4 *= 0.96F;
                }

                if (this.flag2) {
                    float f5 = MathHelper.wrapDegrees(var3.yaw - this.floatValue7);
                    float f6 = var3.pitch - this.floatValue8;
                    if (Math.abs(f5) < 32.0F && Math.abs(f6) < 24.0F) {
                        float f7 = MathHelper.clamp(f5, -22.0F, 22.0F);
                        float f8 = MathHelper.clamp(f6, -14.0F, 14.0F);
                        this.floatValue9 = f7 * this.floatValue9 < 0.0F && Math.abs(f7) > 1.8F ? f7 * 0.55F : this.floatValue9 * 0.35F + f7 * 0.65F;
                        this.floatValue10 = f8 * this.floatValue10 < 0.0F && Math.abs(f8) > 1.5F ? f8 * 0.55F : this.floatValue10 * 0.35F + f8 * 0.65F;
                    } else {
                        this.floatValue9 *= 0.35F;
                        this.floatValue10 *= 0.35F;
                    }
                }

                this.floatValue7 = var3.yaw;
                this.floatValue8 = var3.pitch;
                this.flag2 = true;
                float f30 = priv_vew((float)d2, (float)d3, (float)d1, var6);
                float f31 = priv_oew((float)d2, (float)d3, var6);
                float f32 = (float)MathHelper.clamp(0.68 + 0.22 * d2, 0.64, 0.9);
                float f33 = MathHelper.clamp(f27 * f3 + this.floatValue9 * f32, -f30, f30);
                float f9 = MathHelper.clamp(f28 * f4 + this.floatValue10 * f32, -f31, f31);
                float f10 = Math.abs(f27) > 30.0F ? 0.86F : 0.94F;
                float f11 = Math.abs(f28) > 24.0F ? 0.85F : 0.93F;
                float f12 = this.floatValue * f27 < 0.0F ? 1.38F : 1.0F;
                float f13 = this.floatValue2 * f28 < 0.0F ? 1.38F : 1.0F;
                float f14 = (f33 - this.floatValue) * f10 * f12;
                float f15 = (f9 - this.floatValue2) * f11 * f13;
                float f16 = Math.min((float)((4.8 + 6.4 * d2) * d3), 11.4F * var6);
                float f17 = Math.min((float)((3.5 + 4.4 * d2) * d3), 8.0F * var6);
                float f18 = priv_gew(f14, this.floatValue3, f16);
                float f19 = priv_gew(f15, this.floatValue4, f17);
                this.floatValue3 = f18;
                this.floatValue4 = f19;
                this.floatValue = MathHelper.clamp(this.floatValue + f18, -f30, f30);
                this.floatValue2 = MathHelper.clamp(this.floatValue2 + f19, -f31, f31);
                double d4 = f29 < 0.8F ? MathHelper.clamp((double)f29 * 1.5, 0.05, 0.35) : MathHelper.clamp((double)f29 / 8.0, 0.35, 1.0);
                float f20 = this.floatValue + (float)(this.doubleValue2 * d4);
                float f21 = this.floatValue2 + (float)(this.doubleValue3 * d4) + (float)((double)this.floatValue * this.doubleValue4 * 0.045);
                if ((double)Math.abs(f20) < d0 * 0.18 && (double)Math.abs(f27) < d0 * 0.45) {
                    this.floatValue5 *= 0.65F;
                } else if (f20 * this.floatValue5 < 0.0F && (double)Math.abs(f20) > d0) {
                    this.floatValue5 *= 0.45F;
                }

                if ((double)Math.abs(f21) < d0 * 0.18 && (double)Math.abs(f28) < d0 * 0.45) {
                    this.floatValue6 *= 0.65F;
                } else if (f21 * this.floatValue6 < 0.0F && (double)Math.abs(f21) > d0) {
                    this.floatValue6 *= 0.45F;
                }

                boolean flagx = (double)Math.abs(f20 + this.floatValue5) >= d0 * 0.55;
                boolean flag1 = (double)Math.abs(f21 + this.floatValue6) >= d0 * 0.55;
                if (this.intValue2 >= 4 && flag1 && d0 <= 0.75) {
                    float f22 = f27 != 0.0F ? Math.signum(f27) : (this.doubleValue2 >= 0.0 ? 1.0F : -1.0F);
                    f20 += f22 * (float)(d0 * 0.6);
                }

                if (this.intValue3 >= 4 && flagx && Math.abs(var2.pitch) < 88.0F && d0 <= 0.75) {
                    float f34 = f28 != 0.0F ? Math.signum(f28) : (this.doubleValue3 >= 0.0 ? 1.0F : -1.0F);
                    f21 += f34 * (float)(d0 * 0.6);
                }

                float f35 = priv_pew(var2.yaw, f20 + this.floatValue5, d0);
                float f23 = priv_wew(var2.pitch, f21 + this.floatValue6, d0);
                float f24 = f35 - var2.yaw;
                float f25 = f23 - var2.pitch;
                float f26 = (float)(d0 * 2.25);
                this.floatValue5 = MathHelper.clamp(f20 + this.floatValue5 - f24, -f26, f26);
                if (Math.abs(f23) >= 89.999F) {
                    this.floatValue6 = 0.0F;
                    this.floatValue2 = 0.0F;
                } else {
                    this.floatValue6 = MathHelper.clamp(f21 + this.floatValue6 - f25, -f26, f26);
                }

                this.intValue2 = f24 == 0.0F ? this.intValue2 + 1 : 0;
                this.intValue3 = f25 == 0.0F ? this.intValue3 + 1 : 0;
                this.intValue = var1;
                this.flag = true;
                this.rotation = new Rotation(f35, f23);
                return this.rotation;
            }
        }

        private static float priv_vew(float var0, float var1, float var2, float var3) {
            float base = (18.0F + 26.0F * var0) * var1 * (var2 < 0.8F ? 0.85F : 1.0F);
            return MathHelper.clamp(base, 4.0F * var3, 45.0F * var3);
        }

        private static float priv_lew(float var0) {
            return MathHelper.clamp(var0 / 35.0F, 0.0F, 1.0F);
        }

        private static float priv_gew(float var0, float var1, float var2) {
            float maxStep = Math.max(0.0F, var2);
            return MathHelper.clamp(var0, var1 - maxStep, var1 + maxStep);
        }

        private static float priv_pew(float var0, float var1, double var2) {
            return var0 + (float)((double)Math.round((double)var1 / var2) * var2);
        }

        private void priv_few() {
            this.floatValue = this.floatValue2 = 0.0F;
            this.floatValue3 = this.floatValue4 = 0.0F;
            this.floatValue5 = this.floatValue6 = 0.0F;
            this.floatValue9 = this.floatValue10 = 0.0F;
            this.flag2 = false;
            this.doubleValue2 = this.doubleValue3 = 0.0;
            this.intValue2 = this.intValue3 = 0;
        }

        private static float priv_wew(float var0, float var1, double var2) {
            long i = Math.round((double)var1 / var2);

            while (i != 0L && Math.abs((double)var0 + (double)i * var2) > 90.0) {
                i -= (long)Long.signum(i);
            }

            return var0 + (float)((double)i * var2);
        }

        private static float priv_oew(float var0, float var1, float var2) {
            float base = (12.0F + 18.0F * var0) * var1;
            return MathHelper.clamp(base, 3.0F * var2, 32.0F * var2);
        }

        private static float priv_uew(float var0) {
            return MathHelper.clamp((var0 - 0.5F) / 3.0F, 0.15F, 1.0F);
        }

        public void onTeleportReset() {
            this.priv_few();
            this.intValue = Integer.MIN_VALUE;
            this.flag = false;
        }

        public void onAttack() {
            this.intValue4 = 2;
            this.doubleValue2 = this.doubleValue2 + this.random.nextGaussian() * 0.015;
            this.doubleValue3 = this.doubleValue3 + this.random.nextGaussian() * 0.012;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_tb {
        private static final double DOUBLE_VALUE = 0.08;
        private static final double DOUBLE_VALUE_2 = 0.36;
        private static final double DOUBLE_VALUE_3 = 0.82;
        private final Random random;
        private int intValue = Integer.MIN_VALUE;
        private int intValue2 = Integer.MIN_VALUE;
        private double doubleValue;
        private double doubleValue2 = 0.1;
        private double doubleValue3;
        private double doubleValue4;
        private double doubleValue5 = 0.1;
        private double doubleValue6;
        private int intValue3;

        public Inner_tb(Random var1) {
            this.random = var1;
        }

        public void reset() {
            this.intValue = Integer.MIN_VALUE;
            this.intValue2 = Integer.MIN_VALUE;
            this.doubleValue = this.priv_oev(-0.14, 0.14);
            this.doubleValue2 = this.priv_oev(-0.1, 0.22);
            this.doubleValue3 = this.priv_oev(-0.14, 0.14);
            this.doubleValue4 = this.doubleValue;
            this.doubleValue5 = this.doubleValue2;
            this.doubleValue6 = this.doubleValue3;
            this.intValue3 = 7 + this.random.nextInt(10);
        }

        private static Vec3d priv_vev(Vec3d var0, Vec3d var1, Box var2, double var3) {
            if (var0.distanceTo(var1) <= var3) {
                return var1;
            } else {
                Vec3d vec3d = new Vec3d(
                    MathHelper.clamp(var0.x, var2.minX, var2.maxX),
                    MathHelper.clamp(var0.y, var2.minY, var2.maxY),
                    MathHelper.clamp(var0.z, var2.minZ, var2.maxZ)
                );
                if (var0.distanceTo(vec3d) > var3) {
                    return vec3d;
                } else {
                    double d0 = 0.0;
                    double d1 = 1.0;

                    for (int i = 0; i < 12; i++) {
                        double d2 = (d0 + d1) * 0.5;
                        if (var0.distanceTo(vec3d.lerp(var1, d2)) <= var3) {
                            d0 = d2;
                        } else {
                            d1 = d2;
                        }
                    }

                    return vec3d.lerp(var1, d0);
                }
            }
        }

        private static Box priv_uev(Box var0) {
            double d0 = var0.getLengthX();
            double d1 = var0.getLengthY();
            double d2 = var0.getLengthZ();
            double d3 = Math.min(Math.max(0.08, d0 * 0.16), d0 * 0.36);
            double d4 = Math.min(Math.max(0.08, d2 * 0.16), d2 * 0.36);
            double d5 = var0.minX + d3;
            double d6 = var0.maxX - d3;
            if (d5 > d6) {
                d5 = d6 = (var0.minX + var0.maxX) * 0.5;
            }

            double d7 = var0.minZ + d4;
            double d8 = var0.maxZ - d4;
            if (d7 > d8) {
                d7 = d8 = (var0.minZ + var0.maxZ) * 0.5;
            }

            double d9 = Math.min(0.06, d1 * 0.15);
            double d10 = Math.max(var0.minY + d9, var0.minY + d1 * 0.36);
            double d11 = Math.min(var0.maxY - d9, var0.minY + d1 * 0.82);
            if (d10 > d11) {
                d10 = d11 = var0.minY + d1 * 0.62;
            }

            return new Box(d5, d10, d7, d6, d11, d8);
        }

        private double priv_oev(double var1, double var3) {
            return var1 + (var3 - var1) * this.random.nextDouble();
        }

        private static float priv_iev(float var0) {
            return MathHelper.clamp(var0 / 3.0F, 0.2F, 1.0F);
        }

        public Vec3d selectAimPoint(int var1, int var2, Box var3, Vec3d var4, double var5) {
            if (var2 != this.intValue2 || var1 < this.intValue || this.intValue != Integer.MIN_VALUE && var1 - this.intValue > 5) {
                this.reset();
                this.intValue2 = var2;
            }

            if (var1 != this.intValue) {
                if (this.intValue3 <= 0) {
                    this.doubleValue4 = this.priv_oev(-0.28, 0.28);
                    this.doubleValue5 = this.priv_oev(-0.48, 0.48);
                    this.doubleValue6 = this.priv_oev(-0.28, 0.28);
                    this.intValue3 = 8 + this.random.nextInt(12);
                } else {
                    this.intValue3--;
                }

                double d0 = 0.24;
                this.doubleValue = MathHelper.clamp(
                    this.doubleValue + d0 * (this.doubleValue4 - this.doubleValue) + this.random.nextGaussian() * 0.022, -0.36, 0.36
                );
                this.doubleValue2 = MathHelper.clamp(
                    this.doubleValue2 + d0 * (this.doubleValue5 - this.doubleValue2) + this.random.nextGaussian() * 0.034, -0.58, 0.58
                );
                this.doubleValue3 = MathHelper.clamp(
                    this.doubleValue3 + d0 * (this.doubleValue6 - this.doubleValue3) + this.random.nextGaussian() * 0.022, -0.36, 0.36
                );
                this.intValue = var1;
            }

            Box box = priv_uev(var3);
            Vec3d vec3d = box.getCenter();
            double d1 = Math.hypot(vec3d.x - var4.x, vec3d.z - var4.z);
            double d2 = (double)priv_iev((float)d1);
            double d3 = MathHelper.clamp(vec3d.x + this.doubleValue * d2 * box.getLengthX() * 0.5, box.minX, box.maxX);
            double d4 = MathHelper.clamp(vec3d.y + this.doubleValue2 * d2 * box.getLengthY() * 0.5, box.minY, box.maxY);
            double d5 = MathHelper.clamp(vec3d.z + this.doubleValue3 * d2 * box.getLengthZ() * 0.5, box.minZ, box.maxZ);
            return priv_vev(var4, new Vec3d(d3, d4, d5), box, Math.max(0.4, var5 - 0.04));
        }

        public void onAttack() {
            this.doubleValue4 = MathHelper.clamp(this.doubleValue4 + this.random.nextGaussian() * 0.1, -0.38, 0.38);
            this.doubleValue5 = MathHelper.clamp(this.doubleValue5 + this.random.nextGaussian() * 0.1, -0.36, 0.38);
            this.doubleValue6 = MathHelper.clamp(this.doubleValue6 + this.random.nextGaussian() * 0.1, -0.38, 0.38);
            this.intValue3 = 5 + this.random.nextInt(10);
        }
    }
}
