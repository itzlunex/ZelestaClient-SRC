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
    private float floatValue24;
    private float floatValue25;
    private float floatValue26;

    public void enter(NamesHelper.Spec var1) {
        this.reset();
        this.spec = var1;
        this.flag = true;
    }

    public void reset() {
        this.flag = false;
        this.gear = 1;
        this.floatValue = this.floatValue2 = this.floatValue3 = this.floatValue4 = this.floatValue5 = this.floatValue6 = this.floatValue7 = this.floatValue8 = this.floatValue9 = this.floatValue10 = this.floatValue11 = 0.0F;
        this.floatValue12 = this.floatValue13 = this.floatValue14 = this.floatValue15 = this.floatValue16 = this.floatValue17 = this.floatValue18 = this.floatValue19 = this.floatValue20 = 0.0F;
        this.floatValue21 = this.floatValue22 = this.cooldown = this.floatValue24 = this.floatValue25 = this.floatValue26 = 0.0F;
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
            int i = Math.clamp((long)(this.gear + Integer.signum(var1)), 1, this.priv_nku());
            if (i == this.gear) {
                return false;
            } else {
                this.priv_yku(i);
                return true;
            }
        } else {
            return false;
        }
    }

    public void tick(float var1, boolean var2, NamesHelper.Spec var3, float var4, float var5, float var6, float var7, float var8, boolean var9, float var10) {
        if (Float.isFinite(var1) && !(var1 <= 0.0F)) {
            var1 = Math.min(0.1F, var1);
            this.flag = var2;
            this.spec = var3;
            this.gear = Math.min(this.gear, this.priv_nku());
            this.priv_bbku();
            var4 = Float.isFinite(var4) ? Math.clamp(var4, -1.0F, 1.0F) : 0.0F;
            var5 = Float.isFinite(var5) ? Math.clamp(var5, 0.0F, 40.0F) : 0.0F;
            var7 = Float.isFinite(var7) ? Math.clamp(var7, -1.0F, 1.0F) : 0.0F;
            var8 = Float.isFinite(var8) ? Math.clamp(var8, 0.4F, 5.0F) : 1.6F;
            this.floatValue21 = Math.max(0.0F, this.floatValue21 - var1);
            this.floatValue22 = Math.max(0.0F, this.floatValue22 - var1);
            this.cooldown = Math.max(0.0F, this.cooldown - var1);
            boolean flagx = var3.hasEngine();
            this.floatValue = priv_tkv(this.floatValue, this.flag ? 1.0F : 0.0F, var1 / (flagx ? 1.05F : 0.25F));
            float f = this.flag ? Math.abs(var4) : 0.0F;
            boolean flag1 = this.flag && Math.abs(var6) > 0.12F && var4 * var6 < 0.0F;
            if (var3.car()) {
                float f1 = Math.clamp(var6 / 5.6F, -1.0F, 1.0F);
                if (!this.flag || flag1) {
                    this.floatValue26 = this.floatValue3 = 0.0F;
                    f = 0.0F;
                } else if (f > 0.01F) {
                    this.floatValue26 = f1;
                    this.floatValue3 = Math.max(this.floatValue3, Math.abs(f1) * 0.82F);
                } else {
                    this.floatValue26 = priv_tkv(this.floatValue26, 0.0F, var1 * (var3.x5() ? 0.84F : 1.08F));
                    if (this.floatValue26 * f1 <= 0.0F) {
                        this.floatValue26 = 0.0F;
                    }

                    this.floatValue26 = Math.copySign(Math.min(Math.abs(this.floatValue26), Math.abs(f1)), this.floatValue26);
                }
            }

            if (f > 0.01F && this.floatValue25 != 0.0F && Math.signum(var4) != this.floatValue25) {
                this.floatValue3 = 0.0F;
            }

            if (f > 0.01F) {
                this.floatValue25 = Math.signum(var4);
            }

            if (this.flag && f > 0.01F && this.floatValue > 0.7F) {
                this.floatValue3 = Math.min(1.0F, this.floatValue3 + var1 / (var8 * (var3.x5() ? 1.22F : 1.0F)));
            } else {
                this.floatValue3 = Math.max(0.0F, this.floatValue3 - var1 * 2.8F);
            }

            this.floatValue2 = priv_ckv(this.floatValue2, f * priv_bkv(this.floatValue), var1, f > this.floatValue2 ? 8.0F : 13.0F);
            this.floatValue11 = priv_ckv(this.floatValue11, flag1 ? 1.0F : 0.0F, var1, flag1 ? 16.0F : 11.0F);
            if (this.floatValue23 >= 0.0F && this.flag) {
                this.floatValue23 += var1;
                float f13 = var3.kind() == NamesHelper.CarKind.MOTORBIKE ? 2.4F : 1.15F;
                float f2 = this.floatValue23 / f13;
                this.floatValue8 = f2 < 0.26F ? priv_bkv(f2 / 0.26F) : (f2 < 0.51F ? 1.0F : 1.0F - priv_bkv((f2 - 0.51F) / 0.49F));
                if (f2 >= 1.0F) {
                    this.floatValue8 = 0.0F;
                    this.floatValue23 = -1.0F;
                }
            } else {
                this.floatValue8 = priv_ckv(this.floatValue8, 0.0F, var1, 12.0F);
                if (this.floatValue8 < 0.001F) {
                    this.floatValue8 = 0.0F;
                }

                if (!this.flag) {
                    this.floatValue23 = -1.0F;
                }
            }

            float f14 = 5.6F;
            float f15 = var5 / f14;
            float f3 = 0.14F + Math.min(1.0F, f15 / (0.22F + (float)this.gear * 0.16F)) * 0.68F + this.floatValue2 * 0.14F;
            boolean flag2 = var6 < -0.12F || var4 < 0.0F && Math.abs(var6) <= 0.12F;
            if (var3.car()) {
                float f4 = flag2 ? 0.5F : this.priv_aaku(this.gear);
                f3 = 0.11F + Math.min(1.0F, f15 / f4) * 0.73F + this.floatValue2 * 0.14F;
            }

            if (!var9 && this.flag && flagx && this.floatValue >= 0.99F && this.floatValue22 <= 0.0F) {
                if (!var3.car() || !flag2 && !(var5 < 0.2F)) {
                    if (f3 > 0.88F && f15 > 0.12F && this.gear < this.priv_nku()) {
                        this.priv_yku(this.gear + 1);
                    } else if (f3 < 0.32F && this.gear > 1) {
                        this.priv_yku(this.gear - 1);
                    }
                } else {
                    this.gear = 1;
                }
            }

            float f16 = 1.0F - 0.38F * (this.floatValue21 / 0.25F);
            f3 = (f3 * f16 + (flagx ? this.floatValue8 * 0.72F : 0.0F)) * priv_bkv(this.floatValue);
            this.floatValue4 = priv_ckv(this.floatValue4, this.flag ? Math.clamp(f3, 0.0F, 1.0F) : 0.0F, var1, 10.0F);
            float f5 = (var5 - this.floatValue24) / var1;
            this.floatValue24 = var5;
            boolean flag3 = var3.bike();
            float f6 = flag3 ? 0.024F : 0.006F;
            float f7 = flag3 ? 0.075F : 0.02F;
            this.floatValue5 = priv_ckv(
                this.floatValue5,
                this.flag ? Math.clamp(-f5 * f6 * Math.signum(var6 == 0.0F ? 1.0F : var6), -f7, f7) + this.floatValue11 * (flag3 ? 0.05F : 0.012F) : 0.0F,
                var1,
                8.0F
            );
            float f8 = var7 * Math.min(1.0F, f15 * f15 * 1.25F);
            this.floatValue6 = priv_ckv(this.floatValue6, this.flag && !flag3 ? -f8 * (var3.x5() ? 0.049F : 0.033F) : 0.0F, var1, 7.0F);
            float f9 = 0.0F;
            if (this.flag && flag3) {
                float f10 = Math.max(
                    1.6F, var3.wheelbase() * 1.25F / (float)Math.tan(Math.max(0.02F, Math.toRadians((double)var3.turnAngle()) * (double)Math.abs(var7)))
                );
                float f11 = (float)Math.atan2((double)(var5 * var5), (double)(f10 * 9.8F));
                float f12 = var3.kind() == NamesHelper.CarKind.MOTORBIKE ? 0.62F : 0.16F;
                f9 = Math.signum(var7) * Math.min(f12, f11) * (float)(Math.abs(var7) > 0.02F ? 1 : 0);
            }

            this.floatValue7 = priv_ckv(this.floatValue7, f9, var1, 6.0F);
            float f17 = 170.0F;
            float f18 = 15.0F;
            this.floatValue10 = this.floatValue10 + (-f17 * this.floatValue9 - f18 * this.floatValue10) * var1;
            this.floatValue10 -= var10 * (flag3 ? 2.2F : 0.31F) * var1 * 20.0F;
            this.floatValue9 = Math.clamp(this.floatValue9 + this.floatValue10 * var1, flag3 ? -0.09F : -0.03F, flag3 ? 0.06F : 0.025F);
        }
    }

    public float startup(float var1) {
        return priv_akv(this.floatValue12, this.floatValue, var1);
    }

    public float stunt(float var1) {
        return priv_akv(this.floatValue18, this.floatValue8, var1);
    }

    private static float priv_tkv(float var0, float var1, float var2) {
        return var0 < var1 ? Math.min(var1, var0 + var2) : Math.max(var1, var0 - var2);
    }

    private float priv_aaku(int var1) {
        return 0.29F + 0.77F * (float)(var1 - 1) / (float)(this.priv_nku() - 1);
    }

    public float heave(float var1) {
        return priv_akv(this.floatValue19, this.floatValue9, var1);
    }

    public void leave() {
        this.flag = false;
        this.floatValue23 = -1.0F;
        this.floatValue26 = this.floatValue3 = 0.0F;
    }

    public int gear() {
        return this.gear;
    }

    public float inputScale(boolean var1) {
        if (!this.flag) {
            return 1.0F;
        } else {
            float f;
            if (var1) {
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
                (0.045F + 0.955F * (float)Math.pow((double)priv_bkv(this.floatValue3), 1.35))
                    * f
                    * priv_bkv((this.floatValue - 0.55F) / 0.45F)
                    * (1.0F - 0.32F * this.floatValue21 / 0.25F),
                0.0F,
                1.0F
            );
        }
    }

    public float brake(float var1) {
        return priv_akv(this.floatValue20, this.floatValue11, var1);
    }

    private static float priv_ckv(float var0, float var1, float var2, float var3) {
        return var0 + (var1 - var0) * (1.0F - (float)Math.exp((double)(-var2 * var3)));
    }

    private int priv_nku() {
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

    private static float priv_akv(float var0, float var1, float var2) {
        return var0 + (var1 - var0) * Math.clamp(var2, 0.0F, 1.0F);
    }

    public float throttle(float var1) {
        return priv_akv(this.floatValue13, this.floatValue2, var1);
    }

    private void priv_bbku() {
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

    private void priv_yku(int var1) {
        this.gear = var1;
        this.floatValue21 = 0.25F;
        this.floatValue22 = this.spec.car() ? 0.36F : 0.9F;
    }

    public float pedal(float var1, boolean var2) {
        if (!this.flag || this.spec == null) {
            return 0.0F;
        } else if (var1 == 0.0F) {
            return this.floatValue26;
        } else if (this.floatValue25 == var1 && !(this.floatValue11 > 0.3F)) {
            float f = var1 < 0.0F ? 0.46F : (var2 ? this.priv_aaku(this.gear) : 1.0F);
            float f1 = (0.055F + 0.945F * priv_bkv(this.floatValue3)) * priv_bkv((this.floatValue - 0.55F) / 0.45F);
            return var1 * Math.min(f, f1) * (1.0F - 0.09F * this.floatValue21 / 0.25F);
        } else {
            return 0.0F;
        }
    }

    public float rpm(float var1) {
        return priv_akv(this.floatValue14, this.floatValue4, var1);
    }

    private static float priv_bkv(float var0) {
        var0 = Math.clamp(var0, 0.0F, 1.0F);
        return var0 * var0 * (3.0F - 2.0F * var0);
    }

    public float bank(float var1) {
        return priv_akv(this.floatValue16, this.floatValue6, var1);
    }

    public float lean(float var1) {
        return priv_akv(this.floatValue17, this.floatValue7, var1);
    }

    public float pitch(float var1) {
        return priv_akv(this.floatValue15, this.floatValue5, var1);
    }

    public float cooldown() {
        return this.cooldown;
    }
}
