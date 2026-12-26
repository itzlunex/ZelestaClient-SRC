package zelesta.topka.features.module.impl.render.cars;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class BikeStunts {
    private boolean flag;
    private NamesHelper.Spec spec;
    private int gear = 1;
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
    private float floatValue11;
    private float floatValue12;
    private float floatValue13;
    private float floatValue14;
    private float floatValue15;
    private float floatValue16;
    private float floatValue17;
    private float floatValue18;
    private float floatValue19;
    private float floatValue20;
    private float floatValue21;
    private float floatValue22;
    private float cooldown;
    private float floatValue23 = -1.0F;
    private float speed;
    private float demand;
    private float floatValue26;

    public void enter(NamesHelper.Spec spec) {
        this.reset();
        this.spec = spec;
        this.flag = true;
    }

    public void reset() {
        this.flag = false;
        this.gear = 1;
        this.floatValue = this.floatValue2 = this.floatValue3 = this.floatValue4 = this.floatValue5 = this.floatValue6 = this.floatValue7 = this.floatValue8 = this.floatValue9 = this.floatValue10 = this.floatValue11 = 0.0F;
        this.floatValue12 = this.floatValue13 = this.floatValue14 = this.floatValue15 = this.floatValue16 = this.floatValue17 = this.floatValue18 = this.floatValue19 = this.floatValue20 = 0.0F;
        this.floatValue21 = this.floatValue22 = this.cooldown = this.speed = this.demand = this.floatValue26 = 0.0F;
        this.floatValue23 = -1.0F;
    }

    public boolean action() {
        if (this.flag && !(this.floatValue < 0.7F) && !(this.cooldown > 0.0F)) {
            this.floatValue23 = 0.0F;
            this.cooldown = this.spec != null && this.spec.kind() == NamesHelper.CarKind.MOTORBIKE ? 2.6F : 1.5F;
            return true;
        } else {
            return false;
        }
    }

    public boolean shift(int var1) {
        if (this.flag && this.spec != null && this.spec.hasEngine() && !(this.floatValue < 0.8F) && !(this.floatValue21 > 0.0F) && var1 != 0) {
            int clamped = Math.clamp((long)(this.gear + Integer.signum(var1)), 1, this.gearCount());
            if (clamped == this.gear) {
                return false;
            } else {
                this.shiftTo(clamped);
                return true;
            }
        } else {
            return false;
        }
    }

    public void tick(float var1, boolean var2, NamesHelper.Spec spec, float demand, float speed, float var6, float var7, float acceleration, boolean manualGearbox, float var10) {
        if (Float.isFinite(var1) && !(var1 <= 0.0F)) {
            var1 = Math.min(0.1F, var1);
            this.flag = var2;
            this.spec = spec;
            this.gear = Math.min(this.gear, this.gearCount());
            this.storePreviousState();
            demand = Float.isFinite(demand) ? Math.clamp(demand, -1.0F, 1.0F) : 0.0F;
            speed = Float.isFinite(speed) ? Math.clamp(speed, 0.0F, 40.0F) : 0.0F;
            var7 = Float.isFinite(var7) ? Math.clamp(var7, -1.0F, 1.0F) : 0.0F;
            acceleration = Float.isFinite(acceleration) ? Math.clamp(acceleration, 0.4F, 5.0F) : 1.6F;
            this.floatValue21 = Math.max(0.0F, this.floatValue21 - var1);
            this.floatValue22 = Math.max(0.0F, this.floatValue22 - var1);
            this.cooldown = Math.max(0.0F, this.cooldown - var1);
            boolean hasEngine = spec.hasEngine();
            this.floatValue = approachLinear(this.floatValue, this.flag ? 1.0F : 0.0F, var1 / (hasEngine ? 1.05F : 0.25F));
            float demand2 = this.flag ? Math.abs(demand) : 0.0F;
            boolean flag1 = this.flag && Math.abs(var6) > 0.12F && demand * var6 < 0.0F;
            if (spec.car()) {
                float clamped = Math.clamp(var6 / 5.6F, -1.0F, 1.0F);
                if (!this.flag || flag1) {
                    this.floatValue26 = this.floatValue3 = 0.0F;
                    demand2 = 0.0F;
                } else if (demand2 > 0.01F) {
                    this.floatValue26 = clamped;
                    this.floatValue3 = Math.max(this.floatValue3, Math.abs(clamped) * 0.82F);
                } else {
                    this.floatValue26 = approachLinear(this.floatValue26, 0.0F, var1 * (spec.x5() ? 0.84F : 1.08F));
                    if (this.floatValue26 * clamped <= 0.0F) {
                        this.floatValue26 = 0.0F;
                    }

                    this.floatValue26 = Math.copySign(Math.min(Math.abs(this.floatValue26), Math.abs(clamped)), this.floatValue26);
                }
            }

            if (demand2 > 0.01F && this.demand != 0.0F && Math.signum(demand) != this.demand) {
                this.floatValue3 = 0.0F;
            }

            if (demand2 > 0.01F) {
                this.demand = Math.signum(demand);
            }

            if (this.flag && demand2 > 0.01F && this.floatValue > 0.7F) {
                this.floatValue3 = Math.min(1.0F, this.floatValue3 + var1 / (acceleration * (spec.x5() ? 1.22F : 1.0F)));
            } else {
                this.floatValue3 = Math.max(0.0F, this.floatValue3 - var1 * 2.8F);
            }

            this.floatValue2 = approachExp(this.floatValue2, demand2 * smoothStep(this.floatValue), var1, demand2 > this.floatValue2 ? 8.0F : 13.0F);
            this.floatValue11 = approachExp(this.floatValue11, flag1 ? 1.0F : 0.0F, var1, flag1 ? 16.0F : 11.0F);
            if (this.floatValue23 >= 0.0F && this.flag) {
                this.floatValue23 += var1;
                float f13 = spec.kind() == NamesHelper.CarKind.MOTORBIKE ? 2.4F : 1.15F;
                float f2 = this.floatValue23 / f13;
                this.floatValue8 = f2 < 0.26F ? smoothStep(f2 / 0.26F) : (f2 < 0.51F ? 1.0F : 1.0F - smoothStep((f2 - 0.51F) / 0.49F));
                if (f2 >= 1.0F) {
                    this.floatValue8 = 0.0F;
                    this.floatValue23 = -1.0F;
                }
            } else {
                this.floatValue8 = approachExp(this.floatValue8, 0.0F, var1, 12.0F);
                if (this.floatValue8 < 0.001F) {
                    this.floatValue8 = 0.0F;
                }

                if (!this.flag) {
                    this.floatValue23 = -1.0F;
                }
            }

            float f14 = 5.6F;
            float f15 = speed / f14;
            float f3 = 0.14F + Math.min(1.0F, f15 / (0.22F + (float)this.gear * 0.16F)) * 0.68F + this.floatValue2 * 0.14F;
            boolean flag2 = var6 < -0.12F || demand < 0.0F && Math.abs(var6) <= 0.12F;
            if (spec.car()) {
                float f4 = flag2 ? 0.5F : this.gearRatio(this.gear);
                f3 = 0.11F + Math.min(1.0F, f15 / f4) * 0.73F + this.floatValue2 * 0.14F;
            }

            if (!manualGearbox && this.flag && hasEngine && this.floatValue >= 0.99F && this.floatValue22 <= 0.0F) {
                if (!spec.car() || !flag2 && !(speed < 0.2F)) {
                    if (f3 > 0.88F && f15 > 0.12F && this.gear < this.gearCount()) {
                        this.shiftTo(this.gear + 1);
                    } else if (f3 < 0.32F && this.gear > 1) {
                        this.shiftTo(this.gear - 1);
                    }
                } else {
                    this.gear = 1;
                }
            }

            float f16 = 1.0F - 0.38F * (this.floatValue21 / 0.25F);
            f3 = (f3 * f16 + (hasEngine ? this.floatValue8 * 0.72F : 0.0F)) * smoothStep(this.floatValue);
            this.floatValue4 = approachExp(this.floatValue4, this.flag ? Math.clamp(f3, 0.0F, 1.0F) : 0.0F, var1, 10.0F);
            float f5 = (speed - this.speed) / var1;
            this.speed = speed;
            boolean bike = spec.bike();
            float f6 = bike ? 0.024F : 0.006F;
            float f7 = bike ? 0.075F : 0.02F;
            this.floatValue5 = approachExp(
                this.floatValue5,
                this.flag ? Math.clamp(-f5 * f6 * Math.signum(var6 == 0.0F ? 1.0F : var6), -f7, f7) + this.floatValue11 * (bike ? 0.05F : 0.012F) : 0.0F,
                var1,
                8.0F
            );
            float f8 = var7 * Math.min(1.0F, f15 * f15 * 1.25F);
            this.floatValue6 = approachExp(this.floatValue6, this.flag && !bike ? -f8 * (spec.x5() ? 0.049F : 0.033F) : 0.0F, var1, 7.0F);
            float f9 = 0.0F;
            if (this.flag && bike) {
                float f10 = Math.max(
                    1.6F, spec.wheelbase() * 1.25F / (float)Math.tan(Math.max(0.02F, Math.toRadians((double)spec.turnAngle()) * (double)Math.abs(var7)))
                );
                float angle = (float)Math.atan2((double)(speed * speed), (double)(f10 * 9.8F));
                float f12 = spec.kind() == NamesHelper.CarKind.MOTORBIKE ? 0.62F : 0.16F;
                f9 = Math.signum(var7) * Math.min(f12, angle) * (float)(Math.abs(var7) > 0.02F ? 1 : 0);
            }

            this.floatValue7 = approachExp(this.floatValue7, f9, var1, 6.0F);
            float f17 = 170.0F;
            float f18 = 15.0F;
            this.floatValue10 = this.floatValue10 + (-f17 * this.floatValue9 - f18 * this.floatValue10) * var1;
            this.floatValue10 -= var10 * (bike ? 2.2F : 0.31F) * var1 * 20.0F;
            this.floatValue9 = Math.clamp(this.floatValue9 + this.floatValue10 * var1, bike ? -0.09F : -0.03F, bike ? 0.06F : 0.025F);
        }
    }

    public float startup(float lastTickProgress) {
        return lerp(this.floatValue12, this.floatValue, lastTickProgress);
    }

    public float stunt(float lastTickProgress) {
        return lerp(this.floatValue18, this.floatValue8, lastTickProgress);
    }

    private static float approachLinear(float var0, float var1, float var2) {
        return var0 < var1 ? Math.min(var1, var0 + var2) : Math.max(var1, var0 - var2);
    }

    private float gearRatio(int gear) {
        return 0.29F + 0.77F * (float)(gear - 1) / (float)(this.gearCount() - 1);
    }

    public float heave(float lastTickProgress) {
        return lerp(this.floatValue19, this.floatValue9, lastTickProgress);
    }

    public void leave() {
        this.flag = false;
        this.floatValue23 = -1.0F;
        this.floatValue26 = this.floatValue3 = 0.0F;
    }

    public int gear() {
        return this.gear;
    }

    public float inputScale(boolean manualGearbox) {
        if (!this.flag) {
            return 1.0F;
        } else {
            float f;
            if (manualGearbox) {
                switch (this.gear) {
                    case 1:
                        f = 0.3F;
                        break;
                    case 2:
                        f = 0.48F;
                        break;
                    case 3:
                        f = 0.67F;
                        break;
                    case 4:
                        f = 0.84F;
                        break;
                    default:
                        f = 1.0F;
                }
            } else {
                f = 1.0F;
            }

            return Math.clamp(
                (0.045F + 0.955F * (float)Math.pow((double)smoothStep(this.floatValue3), 1.35))
                    * f
                    * smoothStep((this.floatValue - 0.55F) / 0.45F)
                    * (1.0F - 0.32F * this.floatValue21 / 0.25F),
                0.0F,
                1.0F
            );
        }
    }

    public float brake(float lastTickProgress) {
        return lerp(this.floatValue20, this.floatValue11, lastTickProgress);
    }

    private static float approachExp(float var0, float var1, float var2, float var3) {
        return var0 + (var1 - var0) * (1.0F - (float)Math.exp((double)(-var2 * var3)));
    }

    private int gearCount() {
        if (this.spec == null) {
            return 5;
        } else {
            return switch (this.spec.kind()) {
                case BICYCLE -> 1;
                case QUAD -> 4;
                case CAR -> this.spec.x5() ? 8 : 6;
                case MOTORBIKE -> 6;
            };
        }
    }

    private static float lerp(float var0, float var1, float partialTick) {
        return var0 + (var1 - var0) * Math.clamp(partialTick, 0.0F, 1.0F);
    }

    public float throttle(float lastTickProgress) {
        return lerp(this.floatValue13, this.floatValue2, lastTickProgress);
    }

    private void storePreviousState() {
        this.floatValue12 = this.floatValue;
        this.floatValue13 = this.floatValue2;
        this.floatValue14 = this.floatValue4;
        this.floatValue15 = this.floatValue5;
        this.floatValue16 = this.floatValue6;
        this.floatValue17 = this.floatValue7;
        this.floatValue18 = this.floatValue8;
        this.floatValue19 = this.floatValue9;
        this.floatValue20 = this.floatValue11;
    }

    private void shiftTo(int gear) {
        this.gear = gear;
        this.floatValue21 = 0.25F;
        this.floatValue22 = this.spec.car() ? 0.36F : 0.9F;
    }

    public float pedal(float var1, boolean manualGearbox) {
        if (!this.flag || this.spec == null) {
            return 0.0F;
        } else if (var1 == 0.0F) {
            return this.floatValue26;
        } else if (this.demand == var1 && !(this.floatValue11 > 0.3F)) {
            float f = var1 < 0.0F ? 0.46F : (manualGearbox ? this.gearRatio(this.gear) : 1.0F);
            float f1 = (0.055F + 0.945F * smoothStep(this.floatValue3)) * smoothStep((this.floatValue - 0.55F) / 0.45F);
            return var1 * Math.min(f, f1) * (1.0F - 0.09F * this.floatValue21 / 0.25F);
        } else {
            return 0.0F;
        }
    }

    public float rpm(float lastTickProgress) {
        return lerp(this.floatValue14, this.floatValue4, lastTickProgress);
    }

    private static float smoothStep(float var0) {
        var0 = Math.clamp(var0, 0.0F, 1.0F);
        return var0 * var0 * (3.0F - 2.0F * var0);
    }

    public float bank(float lastTickProgress) {
        return lerp(this.floatValue16, this.floatValue6, lastTickProgress);
    }

    public float lean(float lastTickProgress) {
        return lerp(this.floatValue17, this.floatValue7, lastTickProgress);
    }

    public float pitch(float lastTickProgress) {
        return lerp(this.floatValue15, this.floatValue5, lastTickProgress);
    }

    public float cooldown() {
        return this.cooldown;
    }
}
