package zelesta.topka.features.module.impl.render.cars;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class CarDrive {
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private float floatValue4;
    private float speed;
    private float floatValue5;
    private float signedDistance;
    private float floatValue6;
    private final float[] floatValues = new float[4];
    private final float[] floatValues2 = new float[4];
    private float floatValue7;
    private float floatValue8;

    public float steering(float var1) {
        return priv_jkx(this.floatValue4, this.floatValue3, var1);
    }

    private static float priv_ckx(float var0) {
        float f = (float) (Math.PI * 2);
        return var0 % f;
    }

    public float crank(float var1) {
        return priv_hkx(this.floatValue8, this.floatValue7, var1);
    }

    public float spin(int var1, float var2) {
        return priv_hkx(this.floatValues2[var1], this.floatValues[var1], var2);
    }

    public float speedKmh(float var1) {
        return priv_jkx(this.floatValue5, this.speed, var1) * 3.6F;
    }

    private static float priv_hkx(float var0, float var1, float var2) {
        float f = (float) (Math.PI * 2);
        float f1 = (var1 - var0) % f;
        if ((double)f1 > Math.PI) {
            f1 -= f;
        }

        if ((double)f1 < -Math.PI) {
            f1 += f;
        }

        return var0 + f1 * Math.clamp(var2, 0.0F, 1.0F);
    }

    private static float priv_bkx(NamesHelper.Spec var0) {
        return var0.bike() ? var0.wheelbase() * 1.25F : var0.wheelbase();
    }

    private static float priv_tkx(NamesHelper.Spec var0) {
        return (float)Math.toRadians((double)var0.turnAngle());
    }

    private static float priv_jkx(float var0, float var1, float var2) {
        return var0 + (var1 - var0) * Math.clamp(var2, 0.0F, 1.0F);
    }

    public void reset(float var1) {
        this.floatValue = this.floatValue2 = Float.isFinite(var1) ? var1 : 0.0F;
        this.floatValue3 = this.floatValue4 = this.speed = this.floatValue5 = this.signedDistance = this.floatValue6 = 0.0F;

        for (int i = 0; i < 4; i++) {
            this.floatValues[i] = this.floatValues2[i] = 0.0F;
        }

        this.floatValue7 = this.floatValue8 = 0.0F;
    }

    public CarDrive.Input input(float var1, float var2) {
        if (Float.isFinite(var1) && Float.isFinite(var2)) {
            double d0 = Math.toRadians((double)CarRiders.wrap(this.floatValue - (float)Math.toDegrees((double)this.floatValue6) - var2));
            return new CarDrive.Input((float)(-Math.sin(d0) * (double)var1), (float)(Math.cos(d0) * (double)var1));
        } else {
            return new CarDrive.Input(0.0F, 0.0F);
        }
    }

    public void tick(float var1, double var2, double var4, float var6, boolean var7, boolean var8, NamesHelper.Spec var9) {
        if (Float.isFinite(var1) && !(var1 <= 0.0F)) {
            float f = Math.min(var1, 0.1F);
            this.floatValue2 = this.floatValue;
            this.floatValue4 = this.floatValue3;
            this.floatValue5 = this.speed;
            this.floatValue8 = this.floatValue7;
            System.arraycopy(this.floatValues, 0, this.floatValues2, 0, 4);
            double d0 = Math.hypot(var2, var4);
            if (Double.isFinite(d0) && !(d0 > 8.0)) {
                this.speed = Math.min(40.0F, (float)d0 / f);
                double d1 = Math.toRadians((double)this.floatValue);
                this.signedDistance = Math.clamp((float)(-Math.sin(d1) * var2 + Math.cos(d1) * var4), -40.0F * f, 40.0F * f);
                float f1 = var8 && Float.isFinite(var6) ? Math.clamp(var6, -1.0F, 1.0F) : 0.0F;
                float f2 = CarController.scale(var9);
                float f3 = 11.0F;
                if (var9.car()) {
                    float f4 = this.speed / (5.6F * f2);
                    f1 /= 1.0F + 0.38F * f4 * f4;
                    f3 = f1 == 0.0F ? 10.0F : (var9.x5() ? 5.5F : 7.0F);
                }

                this.floatValue3 = this.floatValue3 + (f1 - this.floatValue3) * (1.0F - (float)Math.exp((double)(-f * f3)));
                if (Math.abs(this.floatValue3) < 1.0E-4F) {
                    this.floatValue3 = 0.0F;
                }

                float f7 = this.floatValue3 * priv_tkx(var9);
                this.floatValue6 = (float)Math.atan(0.5 * Math.tan((double)f7));
                if (var7 && var8 && Math.abs(this.signedDistance) > 0.001F) {
                    float f5 = Math.max(1.1F, f2 * priv_bkx(var9));
                    this.floatValue = this.floatValue
                        - (float)Math.toDegrees((double)this.signedDistance * Math.cos((double)this.floatValue6) / (double)f5 * Math.tan((double)f7));
                }

                float f8 = var9.car() ? (float)Math.tan((double)f7) / var9.wheelbase() : 0.0F;

                for (int i = 0; i < 4; i++) {
                    NamesHelper.Wheel nameshelper$wheel = var9.wheels()[i];
                    if (nameshelper$wheel != null) {
                        float f6 = 1.0F - nameshelper$wheel.center().x * f8;
                        if (i < 2 && f8 != 0.0F) {
                            f6 = (float)Math.hypot((double)f6, (double)(f8 * var9.wheelbase()));
                        }

                        this.floatValues[i] = priv_ckx(this.floatValues[i] + this.signedDistance * f6 / (f2 * nameshelper$wheel.radius()));
                    }
                }

                if (var9.crank() != null) {
                    this.floatValue7 = priv_ckx(this.floatValue7 + this.signedDistance / var9.wheels()[2].radius() * var9.crank().ratio());
                }
            } else {
                this.speed = this.signedDistance = 0.0F;
            }
        }
    }

    public void heading(float var1) {
        this.floatValue = this.floatValue2 = Float.isFinite(var1) ? var1 : 0.0F;
        this.floatValue3 = this.floatValue4 = 0.0F;
    }

    public float speed() {
        return this.speed;
    }

    public float angleRadians(NamesHelper.Spec var1, float var2) {
        return this.steering(var2) * (float)Math.toRadians(var1.car() ? (double)var1.turnAngle() : (double)var1.steerVisual());
    }

    public float signedDistance() {
        return this.signedDistance;
    }

    public float yaw(float var1) {
        return priv_jkx(this.floatValue2, this.floatValue, var1);
    }

    @Environment(EnvType.CLIENT)
    public static record Input(float sideways, float forward) {
    }
}
