package zelesta.topka.features.module.impl.render.cars;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

@Environment(EnvType.CLIENT)
public final class CarJump {
    private static final float FLOAT_VALUE = 12.0F;
    private static final float FLOAT_VALUE_2 = 11.0F;
    private static final float FLOAT_VALUE_3 = 0.03F;
    private static final float FLOAT_VALUE_4 = 0.06F;
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private float floatValue4;
    private float floatValue5;
    private float floatValue6;
    private float floatValue7;
    private float floatValue8;
    private final float[] floatValues = new float[4];
    private final float[] floatValues2 = new float[4];
    private boolean airborne;
    private boolean ready;

    public boolean ready() {
        return this.ready;
    }

    public float landing(float var1) {
        return this.floatValue8 + (this.floatValue7 - this.floatValue8) * Math.clamp(var1, 0.0F, 1.0F);
    }

    public boolean airborne() {
        return this.airborne;
    }

    public void reset() {
        this.ready = false;
        this.airborne = false;
        this.floatValue = this.floatValue2 = this.floatValue3 = this.floatValue4 = this.floatValue5 = this.floatValue6 = this.floatValue7 = this.floatValue8 = 0.0F;

        for (int i = 0; i < 4; i++) {
            this.floatValues[i] = this.floatValues2[i] = 0.0F;
        }
    }

    public float y(float partialTick) {
        return this.floatValue2 + (this.floatValue - this.floatValue2) * Math.clamp(partialTick, 0.0F, 1.0F);
    }

    public void tick(MinecraftClient client, NamesHelper.Spec spec, Vec3d zero, float var4, double var5, boolean riding) {
        this.floatValue2 = this.floatValue;
        this.floatValue4 = this.floatValue3;
        this.floatValue6 = this.floatValue5;
        this.floatValue8 = this.floatValue7;
        System.arraycopy(this.floatValues, 0, this.floatValues2, 0, 4);
        float f = 0.05F;
        if (!this.ready) {
            this.floatValue = this.floatValue2 = (float)var5;
            this.ready = true;
        }

        float f1 = CarController.scale(spec);
        double d0 = Math.toRadians((double)var4);
        double cos = Math.cos(d0);
        double sin = Math.sin(d0);
        float[] afloat = new float[4];
        boolean[] aboolean = new boolean[4];
        float f2 = 0.0F;
        int i = 0;

        for (int j = 0; j < 4; j++) {
            NamesHelper.Wheel wheel = spec.wheels()[j];
            if (wheel != null) {
                double d3 = zero.x + (double)f1 * (cos * (double)wheel.center().x - sin * (double)wheel.center().z);
                double d4 = zero.z + (double)f1 * (sin * (double)wheel.center().x + cos * (double)wheel.center().z);
                Vec3d vec = new Vec3d(d3, var5 + 1.15, d4);
                BlockHitResult hit = client.world
                    .raycast(new RaycastContext(vec, vec.add(0.0, -3.4, 0.0), ShapeType.COLLIDER, FluidHandling.NONE, client.player));
                if (hit.getType() == Type.BLOCK) {
                    afloat[j] = (float)hit.getPos().y;
                    aboolean[j] = true;
                    f2 += afloat[j];
                    i++;
                }
            }
        }

        boolean flag1 = i == 0;
        float f13 = flag1 ? (float)var5 : f2 / (float)i;

        for (int l = 0; l < 4; l++) {
            if (!aboolean[l]) {
                afloat[l] = f13;
            }
        }

        boolean flag2 = spec.wheels()[1] != null;
        float f3 = flag2 ? (afloat[0] + afloat[1]) / 2.0F : afloat[0];
        float f14 = flag2 ? (afloat[2] + afloat[3]) / 2.0F : afloat[2];
        float f4 = flag2 ? (afloat[0] + afloat[2]) / 2.0F : f13;
        float f15 = flag2 ? (afloat[1] + afloat[3]) / 2.0F : f13;
        float f16 = (f3 + f14) / 2.0F;
        boolean flag = flag1 || riding && var5 - (double)f16 > 2.4;
        float f5 = flag ? (float)var5 : f16;
        if (flag) {
            this.floatValue = f5;
            this.airborne = true;
        } else {
            this.floatValue = this.floatValue + (f5 - this.floatValue) * (1.0F - (float)Math.exp((double)(-f * 12.0F)));
            if (Math.abs(f5 - this.floatValue) < 0.002F) {
                this.floatValue = f5;
            }

            if (this.airborne) {
                this.floatValue7 = 1.0F;
                this.airborne = false;
            }
        }

        this.floatValue7 = Math.max(0.0F, this.floatValue7 - f / 0.34F);
        float angle = flag ? 0.0F : (float)Math.atan2((double)(f3 - f14), (double)(f1 * spec.wheelbase()));
        float angle2 = !flag && flag2 ? (float)Math.atan2((double)(f4 - f15), (double)Math.max(0.5F, f1 * spec.track())) : 0.0F;
        angle = Math.clamp(angle, -0.3F, 0.3F);
        angle2 = Math.clamp(angle2, -0.22F, 0.22F);
        float f8 = 1.0F - (float)Math.exp((double)(-f * 11.0F));
        this.floatValue3 = this.floatValue3 + (angle - this.floatValue3) * f8;
        this.floatValue5 = this.floatValue5 + (angle2 - this.floatValue5) * f8;

        for (int k = 0; k < 4; k++) {
            NamesHelper.Wheel wheel = spec.wheels()[k];
            if (wheel != null) {
                float f9 = wheel.center().z / Math.max(0.5F, spec.wheelbase() / 2.0F);
                float f10 = flag2 ? wheel.center().x / Math.max(0.3F, spec.track() / 2.0F) : 0.0F;
                float f11 = f16 + (f3 - f14) / 2.0F * f9 + (f4 - f15) / 2.0F * f10;
                if (spec.car()) {
                    f11 = this.floatValue
                        + f1
                            * (
                                wheel.center().z * (float)Math.sin((double)this.floatValue3)
                                    + wheel.center().x * (float)Math.sin((double)this.floatValue5)
                            );
                }

                float clamped = flag ? -0.06F : Math.clamp((afloat[k] - f11) / f1, -0.06F, spec.car() ? 0.065F : 0.03F);
                this.floatValues[k] = this.floatValues[k] + (clamped - this.floatValues[k]) * (1.0F - (float)Math.exp((double)(-f * 26.0F)));
            }
        }
    }

    public float roll(float lastTickProgress) {
        return this.floatValue6 + (this.floatValue5 - this.floatValue6) * Math.clamp(lastTickProgress, 0.0F, 1.0F);
    }

    public float travel(int var1, float lastTickProgress) {
        return this.floatValues2[var1] + (this.floatValues[var1] - this.floatValues2[var1]) * Math.clamp(lastTickProgress, 0.0F, 1.0F);
    }

    public float pitch(float lastTickProgress) {
        return this.floatValue4 + (this.floatValue3 - this.floatValue4) * Math.clamp(lastTickProgress, 0.0F, 1.0F);
    }
}
