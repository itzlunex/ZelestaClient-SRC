package zelesta.topka.features.module.impl.combat.aura.neuro;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public final class NeuroFeatures {
    public static final int COUNT = 54;
    public static final float REF_HEIGHT = 0.9F;
    public static final float MAX_RAY = 6.0F;
    private static final int INT_VALUE = 4;
    private static final int INT_VALUE_2 = 3;
    private static final int INT_VALUE_3 = 20;
    private static final int INT_VALUE_4 = 40;
    private static final float FLOAT_VALUE = 89.5F;
    private static final float FLOAT_VALUE_2 = 8.0F;
    private static final double DOUBLE_VALUE = 1.0E-4;
    private NeuroFrame neuroFrame;
    private final float[] floatValues = new float[4];
    private final float[] floatValues2 = new float[4];
    private final float[] floatValues3 = new float[2];
    private final float[] floatValues4 = new float[2];
    private final float[] floatValues5 = new float[3];
    private final float[] floatValues6 = new float[3];
    private float floatValue;
    private float floatValue2;
    private float errorYaw;
    private float errorPitch;
    private double doubleValue;
    private double doubleValue2;
    private double doubleValue3;
    private double doubleValue4;
    private double distance;
    private double doubleValue5;
    private int intValue = 40;
    private int intValue2;
    private boolean flag;

    public void reset() {
        this.neuroFrame = null;
        this.flag = false;
    }

    public static float wrap(float var0) {
        return MathHelper.wrapDegrees(var0);
    }

    public double distance() {
        return this.distance;
    }

    private static float priv_wej(NeuroFrame var0, int var1) {
        return var0.has(var1) ? 1.0F : 0.0F;
    }

    public static float speedNorm(float var0, float var1) {
        return Math.clamp(var0 / Math.max(1.0E-4F, var1), 0.0F, 1.0F);
    }

    public static float[] aimAngles(NeuroFrame var0, float var1) {
        double d0 = var0.targetX() - var0.playerX();
        double d1 = var0.targetZ() - var0.playerZ();
        double d2 = var0.targetY() + (double)(var0.targetHeight() * var1) - (var0.playerY() + (double)var0.eyeHeight());
        return new float[]{
            wrap((float)(Math.toDegrees(Math.atan2(d1, d0)) - 90.0)), Math.clamp((float)(-Math.toDegrees(Math.atan2(d2, Math.hypot(d0, d1)))), -89.5F, 89.5F)
        };
    }

    public static float unsquash(float var0) {
        float c = Math.clamp(var0, -6.0F, 6.0F);
        return (float)((double)Math.signum(c) * Math.expm1((double)Math.abs(c)));
    }

    public static float angleDiff(float var0, float var1) {
        return MathHelper.wrapDegrees(var1 - var0);
    }

    public static float distNorm(float var0, float var1) {
        return Math.clamp(var0 / Math.max(1.0E-4F, var1), 0.0F, 1.0F);
    }

    public float[] policyInputs() {
        NeuroFrame neuroframe = this.neuroFrame;
        double d0 = neuroframe.targetX() - neuroframe.playerX();
        double d1 = neuroframe.targetY() + (double)(neuroframe.targetHeight() * 0.9F) - (neuroframe.playerY() + (double)neuroframe.eyeHeight());
        double d2 = neuroframe.targetZ() - neuroframe.playerZ();
        double d3 = Math.hypot(d0, d2);
        float[] afloat = aimAngles(neuroframe, 0.9F);
        float f = afloat[0];
        float f1 = afloat[1];
        this.errorYaw = wrap(f - neuroframe.yaw());
        this.errorPitch = f1 - neuroframe.pitch();
        if (!this.flag) {
            Arrays.fill(this.floatValues3, this.errorYaw);
            Arrays.fill(this.floatValues4, this.errorPitch);
            Arrays.fill(this.floatValues5, 0.0F);
            Arrays.fill(this.floatValues6, 0.0F);
            this.flag = true;
        } else {
            for (int i = 2; i > 0; i--) {
                this.floatValues5[i] = this.floatValues5[i - 1];
                this.floatValues6[i] = this.floatValues6[i - 1];
            }

            this.floatValues5[0] = wrap(f - this.floatValue);
            this.floatValues6[0] = f1 - this.floatValue2;
        }

        this.floatValue = f;
        this.floatValue2 = f1;
        double d7 = d3 < 1.0E-4 ? 0.0 : d0 / d3;
        double d4 = d3 < 1.0E-4 ? 1.0 : d2 / d3;
        double d5 = -d4;
        float[] afloat1 = new float[54];
        int j = 0;
        afloat1[j++] = squash(this.errorYaw);
        afloat1[j++] = squash(this.errorPitch);
        afloat1[j++] = squash(this.floatValues3[0]);
        afloat1[j++] = squash(this.floatValues4[0]);
        afloat1[j++] = squash(this.floatValues3[1]);
        afloat1[j++] = squash(this.floatValues4[1]);

        for (int k = 0; k < 4; k++) {
            afloat1[j++] = squash(this.floatValues[k]);
            afloat1[j++] = squash(this.floatValues2[k]);
        }

        for (int l = 0; l < 3; l++) {
            afloat1[j++] = squash(this.floatValues5[l]);
            afloat1[j++] = squash(this.floatValues6[l]);
        }

        afloat1[j++] = (float)this.distance;
        afloat1[j++] = (float)this.doubleValue4;
        afloat1[j++] = (float)this.doubleValue5;
        afloat1[j++] = (float)d1;
        afloat1[j++] = (float)(this.doubleValue * d7 + this.doubleValue3 * d4);
        afloat1[j++] = (float)(this.doubleValue * d5 + this.doubleValue3 * d7);
        afloat1[j++] = (float)this.doubleValue2;
        afloat1[j++] = (float)((double)neuroframe.velocityX() * d7 + (double)neuroframe.velocityZ() * d4);
        afloat1[j++] = (float)((double)neuroframe.velocityX() * d5 + (double)neuroframe.velocityZ() * d7);
        afloat1[j++] = neuroframe.velocityY();
        afloat1[j++] = Math.min(neuroframe.fallDistance(), 8.0F);
        afloat1[j++] = neuroframe.cooldown();
        afloat1[j++] = priv_wej(neuroframe, 1);
        afloat1[j++] = priv_wej(neuroframe, 512);
        afloat1[j++] = (float)neuroframe.hurt() / 10.0F;
        afloat1[j++] = (float)neuroframe.targetHurt() / 10.0F;
        afloat1[j++] = priv_wej(neuroframe, 2);
        afloat1[j++] = priv_wej(neuroframe, 4);
        afloat1[j++] = priv_wej(neuroframe, 8);
        afloat1[j++] = priv_wej(neuroframe, 16);
        afloat1[j++] = priv_wej(neuroframe, 32);
        afloat1[j++] = priv_wej(neuroframe, 64);
        afloat1[j++] = priv_wej(neuroframe, 128);
        afloat1[j++] = (float)this.intValue / 20.0F;
        afloat1[j++] = (float)this.intValue2 / 10.0F;
        afloat1[j++] = priv_wej(neuroframe, 1024);
        afloat1[j++] = priv_wej(neuroframe, 2048);
        afloat1[j++] = priv_wej(neuroframe, 4096);
        afloat1[j++] = priv_wej(neuroframe, 8192);
        afloat1[j++] = priv_wej(neuroframe, 16384);
        afloat1[j++] = priv_wej(neuroframe, 32768);
        boolean flagx = neuroframe.has(65536);
        double d6 = Math.toRadians((double)wrap(neuroframe.targetYaw() - (f + 180.0F)));
        afloat1[j++] = flagx ? (float)Math.sin(d6) : 0.0F;
        afloat1[j++] = flagx ? (float)Math.cos(d6) : 0.0F;
        afloat1[j] = flagx ? 1.0F : 0.0F;
        this.floatValues3[1] = this.floatValues3[0];
        this.floatValues4[1] = this.floatValues4[0];
        this.floatValues3[0] = this.errorYaw;
        this.floatValues4[0] = this.errorPitch;
        return afloat1;
    }

    public float errorPitch() {
        return this.errorPitch;
    }

    public static float squash(float var0) {
        return (float)((double)Math.signum(var0) * Math.log1p((double)Math.abs(var0)));
    }

    public float errorYaw() {
        return this.errorYaw;
    }

    public void observe(NeuroFrame var1) {
        NeuroFrame neuroframe = this.neuroFrame;
        if (neuroframe == null) {
            Arrays.fill(this.floatValues, 0.0F);
            Arrays.fill(this.floatValues2, 0.0F);
            this.doubleValue = this.doubleValue2 = this.doubleValue3 = 0.0;
            this.doubleValue5 = 0.0;
            this.intValue = 40;
            this.intValue2 = 0;
            this.flag = false;
        } else {
            for (int i = 3; i > 0; i--) {
                this.floatValues[i] = this.floatValues[i - 1];
                this.floatValues2[i] = this.floatValues2[i - 1];
            }

            this.floatValues[0] = wrap(var1.yaw() - neuroframe.yaw());
            this.floatValues2[0] = var1.pitch() - neuroframe.pitch();
            this.doubleValue = var1.targetX() - neuroframe.targetX();
            this.doubleValue2 = var1.targetY() - neuroframe.targetY();
            this.doubleValue3 = var1.targetZ() - neuroframe.targetZ();
        }

        double d3 = var1.targetX() - var1.playerX();
        double d0 = var1.targetZ() - var1.playerZ();
        double d1 = Math.hypot(d3, d0);
        double d2 = var1.targetY() + (double)var1.targetHeight() * 0.5 - (var1.playerY() + (double)var1.eyeHeight());
        if (neuroframe != null) {
            this.doubleValue5 = this.doubleValue4 - d1;
        }

        this.doubleValue4 = d1;
        this.distance = Math.sqrt(d1 * d1 + d2 * d2);
        this.intValue = var1.has(256) ? 0 : Math.min(this.intValue + 1, 40);
        this.intValue2 = var1.has(1) ? 0 : Math.min(this.intValue2 + 1, 20);
        this.neuroFrame = var1;
    }

    public static float[] rayHit(NeuroFrame var0) {
        double d0 = Math.toRadians((double)var0.yaw());
        double d1 = Math.toRadians((double)var0.pitch());
        double d2 = Math.cos(d1);
        double[] adouble = new double[]{-Math.sin(d0) * d2, -Math.sin(d1), Math.cos(d0) * d2};
        double[] adouble1 = new double[]{var0.playerX(), var0.playerY() + (double)var0.eyeHeight(), var0.playerZ()};
        double d3 = (double)var0.targetWidth() / 2.0;
        double[] adouble2 = new double[]{var0.targetX() - d3, var0.targetY(), var0.targetZ() - d3};
        double[] adouble3 = new double[]{var0.targetX() + d3, var0.targetY() + (double)var0.targetHeight(), var0.targetZ() + d3};
        double d4 = 0.0;
        double d5 = 6.0;

        for (int i = 0; i < 3; i++) {
            if (Math.abs(adouble[i]) < 1.0E-9) {
                if (adouble1[i] < adouble2[i] || adouble1[i] > adouble3[i]) {
                    return null;
                }
            } else {
                double d6 = (adouble2[i] - adouble1[i]) / adouble[i];
                double d8 = (adouble3[i] - adouble1[i]) / adouble[i];
                d4 = Math.max(d4, Math.min(d6, d8));
                d5 = Math.min(d5, Math.max(d6, d8));
                if (d4 > d5) {
                    return null;
                }
            }
        }

        if (d4 <= 0.0) {
            return null;
        } else {
            double d12 = var0.targetX() - var0.playerX();
            double d7 = var0.targetZ() - var0.playerZ();
            double d9 = Math.max(1.0E-4, Math.hypot(d12, d7));
            double d10 = adouble1[0] + adouble[0] * d4 - var0.targetX();
            double d11 = adouble1[2] + adouble[2] * d4 - var0.targetZ();
            float f = (float)((-d10 * d7 + d11 * d12) / d9 / (double)Math.max(var0.targetWidth(), 0.1F));
            float f1 = (float)((adouble1[1] + adouble[1] * d4 - var0.targetY()) / (double)var0.targetHeight());
            return new float[]{f, f1};
        }
    }
}
