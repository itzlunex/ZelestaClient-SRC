package zelesta.topka.features.module.impl.render.cars;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class CarDrive {
    private float yaw;
    private float yaw2;
    private float yaw3;
    private float speed2;
    private float speed;
    private float speed3;
    private float signedDistance;
    private float floatValue6;
    private final float[] floatValues = new float[4];
    private final float[] floatValues2 = new float[4];
    private float floatValue7;
    private float floatValue8;

    public float steering(float partialTick) {
        return lerpClamped(this.speed2, this.yaw3, partialTick);
    }

    private static float wrapAngle(float var0) {
        float f = (float) (Math.PI * 2);
        return var0 % f;
    }

    public float crank(float partialTick) {
        return lerpAngle(this.floatValue8, this.floatValue7, partialTick);
    }

    public float spin(int var1, float partialTick) {
        return lerpAngle(this.floatValues2[var1], this.floatValues[var1], partialTick);
    }

    public float speedKmh(float partialTick) {
        return lerpClamped(this.speed3, this.speed, partialTick) * 3.6F;
    }

    private static float lerpAngle(float var0, float var1, float partialTick) {
        float f = (float) (Math.PI * 2);
        float f1 = (var1 - var0) % f;
        if ((double)f1 > Math.PI) {
            f1 -= f;
        }

        if ((double)f1 < -Math.PI) {
            f1 += f;
        }

        return var0 + f1 * Math.clamp(partialTick, 0.0F, 1.0F);
    }

    private static float effectiveWheelbase(NamesHelper.Spec spec) {
        return spec.bike() ? spec.wheelbase() * 1.25F : spec.wheelbase();
    }

    private static float maxTurnAngle(NamesHelper.Spec spec) {
        return (float)Math.toRadians((double)spec.turnAngle());
    }

    private static float lerpClamped(float yaw, float speed, float lastTickProgress) {
        return yaw + (speed - yaw) * Math.clamp(lastTickProgress, 0.0F, 1.0F);
    }

    public void reset(float yaw) {
        this.yaw = this.yaw2 = Float.isFinite(yaw) ? yaw : 0.0F;
        this.yaw3 = this.speed2 = this.speed = this.speed3 = this.signedDistance = this.floatValue6 = 0.0F;

        for (int i = 0; i < 4; i++) {
            this.floatValues[i] = this.floatValues2[i] = 0.0F;
        }

        this.floatValue7 = this.floatValue8 = 0.0F;
    }

    public CarDrive.Input input(float y, float yaw) {
        if (Float.isFinite(y) && Float.isFinite(yaw)) {
            double d0 = Math.toRadians((double)CarRiders.wrap(this.yaw - (float)Math.toDegrees((double)this.floatValue6) - yaw));
            return new CarDrive.Input((float)(-Math.sin(d0) * (double)y), (float)(Math.cos(d0) * (double)y));
        } else {
            return new CarDrive.Input(0.0F, 0.0F);
        }
    }

    public void tick(float var1, double x, double z, float var6, boolean var7, boolean var8, NamesHelper.Spec spec) {
        if (Float.isFinite(var1) && !(var1 <= 0.0F)) {
            float f = Math.min(var1, 0.1F);
            this.yaw2 = this.yaw;
            this.speed2 = this.yaw3;
            this.speed3 = this.speed;
            this.floatValue8 = this.floatValue7;
            System.arraycopy(this.floatValues, 0, this.floatValues2, 0, 4);
            double length = Math.hypot(x, z);
            if (Double.isFinite(length) && !(length > 8.0)) {
                this.speed = Math.min(40.0F, (float)length / f);
                double yaw = Math.toRadians((double)this.yaw);
                this.signedDistance = Math.clamp((float)(-Math.sin(yaw) * x + Math.cos(yaw) * z), -40.0F * f, 40.0F * f);
                float clamped = var8 && Float.isFinite(var6) ? Math.clamp(var6, -1.0F, 1.0F) : 0.0F;
                float f2 = CarController.scale(spec);
                float f3 = 11.0F;
                if (spec.car()) {
                    float f4 = this.speed / (5.6F * f2);
                    clamped /= 1.0F + 0.38F * f4 * f4;
                    f3 = clamped == 0.0F ? 10.0F : (spec.x5() ? 5.5F : 7.0F);
                }

                this.yaw3 = this.yaw3 + (clamped - this.yaw3) * (1.0F - (float)Math.exp((double)(-f * f3)));
                if (Math.abs(this.yaw3) < 1.0E-4F) {
                    this.yaw3 = 0.0F;
                }

                float f7 = this.yaw3 * maxTurnAngle(spec);
                this.floatValue6 = (float)Math.atan(0.5 * Math.tan((double)f7));
                if (var7 && var8 && Math.abs(this.signedDistance) > 0.001F) {
                    float f5 = Math.max(1.1F, f2 * effectiveWheelbase(spec));
                    this.yaw = this.yaw
                        - (float)Math.toDegrees((double)this.signedDistance * Math.cos((double)this.floatValue6) / (double)f5 * Math.tan((double)f7));
                }

                float f8 = spec.car() ? (float)Math.tan((double)f7) / spec.wheelbase() : 0.0F;

                for (int i = 0; i < 4; i++) {
                    NamesHelper.Wheel wheel = spec.wheels()[i];
                    if (wheel != null) {
                        float length2 = 1.0F - wheel.center().x * f8;
                        if (i < 2 && f8 != 0.0F) {
                            length2 = (float)Math.hypot((double)length2, (double)(f8 * spec.wheelbase()));
                        }

                        this.floatValues[i] = wrapAngle(this.floatValues[i] + this.signedDistance * length2 / (f2 * wheel.radius()));
                    }
                }

                if (spec.crank() != null) {
                    this.floatValue7 = wrapAngle(this.floatValue7 + this.signedDistance / spec.wheels()[2].radius() * spec.crank().ratio());
                }
            } else {
                this.speed = this.signedDistance = 0.0F;
            }
        }
    }

    public void heading(float yaw) {
        this.yaw = this.yaw2 = Float.isFinite(yaw) ? yaw : 0.0F;
        this.yaw3 = this.speed2 = 0.0F;
    }

    public float speed() {
        return this.speed;
    }

    public float angleRadians(NamesHelper.Spec spec, float lastTickProgress) {
        return this.steering(lastTickProgress) * (float)Math.toRadians(spec.car() ? (double)spec.turnAngle() : (double)spec.steerVisual());
    }

    public float signedDistance() {
        return this.signedDistance;
    }

    public float yaw(float partialTick) {
        return lerpClamped(this.yaw2, this.yaw, partialTick);
    }

    @Environment(EnvType.CLIENT)
    public static record Input(float sideways, float forward) {
    }
}
