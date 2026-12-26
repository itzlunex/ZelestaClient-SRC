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
    private double length;
    private double distance;
    private double deltaLength;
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

    private static float featureFlag(NeuroFrame neuroFrame, int var1) {
        return neuroFrame.has(var1) ? 1.0F : 0.0F;
    }

    public static float speedNorm(float var0, float var1) {
        return Math.clamp(var0 / Math.max(1.0E-4F, var1), 0.0F, 1.0F);
    }

    public static float[] aimAngles(NeuroFrame neuroFrame, float aimHeight) {
        double d0 = neuroFrame.targetX() - neuroFrame.playerX();
        double d1 = neuroFrame.targetZ() - neuroFrame.playerZ();
        double d2 = neuroFrame.targetY() + (double)(neuroFrame.targetHeight() * aimHeight) - (neuroFrame.playerY() + (double)neuroFrame.eyeHeight());
        return new float[]{
            wrap((float)(Math.toDegrees(Math.atan2(d1, d0)) - 90.0)), Math.clamp((float)(-Math.toDegrees(Math.atan2(d2, Math.hypot(d0, d1)))), -89.5F, 89.5F)
        };
    }

    public static float unsquash(float var0) {
        float clamped = Math.clamp(var0, -6.0F, 6.0F);
        return (float)((double)Math.signum(clamped) * Math.expm1((double)Math.abs(clamped)));
    }

    public static float angleDiff(float var0, float var1) {
        return MathHelper.wrapDegrees(var1 - var0);
    }

    public static float distNorm(float var0, float var1) {
        return Math.clamp(var0 / Math.max(1.0E-4F, var1), 0.0F, 1.0F);
    }

    public float[] policyInputs() {
        NeuroFrame neuroFrame = this.neuroFrame;
        double d0 = neuroFrame.targetX() - neuroFrame.playerX();
        double d1 = neuroFrame.targetY() + (double)(neuroFrame.targetHeight() * 0.9F) - (neuroFrame.playerY() + (double)neuroFrame.eyeHeight());
        double d2 = neuroFrame.targetZ() - neuroFrame.playerZ();
        double length = Math.hypot(d0, d2);
        float[] afloat = aimAngles(neuroFrame, 0.9F);
        float f = afloat[0];
        float f1 = afloat[1];
        this.errorYaw = wrap(f - neuroFrame.yaw());
        this.errorPitch = f1 - neuroFrame.pitch();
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
        double d7 = length < 1.0E-4 ? 0.0 : d0 / length;
        double d4 = length < 1.0E-4 ? 1.0 : d2 / length;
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
        afloat1[j++] = (float)this.length;
        afloat1[j++] = (float)this.deltaLength;
        afloat1[j++] = (float)d1;
        afloat1[j++] = (float)(this.doubleValue * d7 + this.doubleValue3 * d4);
        afloat1[j++] = (float)(this.doubleValue * d5 + this.doubleValue3 * d7);
        afloat1[j++] = (float)this.doubleValue2;
        afloat1[j++] = (float)((double)neuroFrame.velocityX() * d7 + (double)neuroFrame.velocityZ() * d4);
        afloat1[j++] = (float)((double)neuroFrame.velocityX() * d5 + (double)neuroFrame.velocityZ() * d7);
        afloat1[j++] = neuroFrame.velocityY();
        afloat1[j++] = Math.min(neuroFrame.fallDistance(), 8.0F);
        afloat1[j++] = neuroFrame.cooldown();
        afloat1[j++] = featureFlag(neuroFrame, 1);
        afloat1[j++] = featureFlag(neuroFrame, 512);
        afloat1[j++] = (float)neuroFrame.hurt() / 10.0F;
        afloat1[j++] = (float)neuroFrame.targetHurt() / 10.0F;
        afloat1[j++] = featureFlag(neuroFrame, 2);
        afloat1[j++] = featureFlag(neuroFrame, 4);
        afloat1[j++] = featureFlag(neuroFrame, 8);
        afloat1[j++] = featureFlag(neuroFrame, 16);
        afloat1[j++] = featureFlag(neuroFrame, 32);
        afloat1[j++] = featureFlag(neuroFrame, 64);
        afloat1[j++] = featureFlag(neuroFrame, 128);
        afloat1[j++] = (float)this.intValue / 20.0F;
        afloat1[j++] = (float)this.intValue2 / 10.0F;
        afloat1[j++] = featureFlag(neuroFrame, 1024);
        afloat1[j++] = featureFlag(neuroFrame, 2048);
        afloat1[j++] = featureFlag(neuroFrame, 4096);
        afloat1[j++] = featureFlag(neuroFrame, 8192);
        afloat1[j++] = featureFlag(neuroFrame, 16384);
        afloat1[j++] = featureFlag(neuroFrame, 32768);
        boolean flagx = neuroFrame.has(65536);
        double d6 = Math.toRadians((double)wrap(neuroFrame.targetYaw() - (f + 180.0F)));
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

    public static float squash(float errorYaw) {
        return (float)((double)Math.signum(errorYaw) * Math.log1p((double)Math.abs(errorYaw)));
    }

    public float errorYaw() {
        return this.errorYaw;
    }

    public void observe(NeuroFrame neuroFrame) {
        NeuroFrame neuroFrame2 = this.neuroFrame;
        if (neuroFrame2 == null) {
            Arrays.fill(this.floatValues, 0.0F);
            Arrays.fill(this.floatValues2, 0.0F);
            this.doubleValue = this.doubleValue2 = this.doubleValue3 = 0.0;
            this.deltaLength = 0.0;
            this.intValue = 40;
            this.intValue2 = 0;
            this.flag = false;
        } else {
            for (int i = 3; i > 0; i--) {
                this.floatValues[i] = this.floatValues[i - 1];
                this.floatValues2[i] = this.floatValues2[i - 1];
            }

            this.floatValues[0] = wrap(neuroFrame.yaw() - neuroFrame2.yaw());
            this.floatValues2[0] = neuroFrame.pitch() - neuroFrame2.pitch();
            this.doubleValue = neuroFrame.targetX() - neuroFrame2.targetX();
            this.doubleValue2 = neuroFrame.targetY() - neuroFrame2.targetY();
            this.doubleValue3 = neuroFrame.targetZ() - neuroFrame2.targetZ();
        }

        double d3 = neuroFrame.targetX() - neuroFrame.playerX();
        double d0 = neuroFrame.targetZ() - neuroFrame.playerZ();
        double length = Math.hypot(d3, d0);
        double d2 = neuroFrame.targetY() + (double)neuroFrame.targetHeight() * 0.5 - (neuroFrame.playerY() + (double)neuroFrame.eyeHeight());
        if (neuroFrame2 != null) {
            this.deltaLength = this.length - length;
        }

        this.length = length;
        this.distance = Math.sqrt(length * length + d2 * d2);
        this.intValue = neuroFrame.has(256) ? 0 : Math.min(this.intValue + 1, 40);
        this.intValue2 = neuroFrame.has(1) ? 0 : Math.min(this.intValue2 + 1, 20);
        this.neuroFrame = neuroFrame;
    }

    public static float[] rayHit(NeuroFrame neuroFrame) {
        double d0 = Math.toRadians((double)neuroFrame.yaw());
        double d1 = Math.toRadians((double)neuroFrame.pitch());
        double cos = Math.cos(d1);
        double[] adouble = new double[]{-Math.sin(d0) * cos, -Math.sin(d1), Math.cos(d0) * cos};
        double[] adouble1 = new double[]{neuroFrame.playerX(), neuroFrame.playerY() + (double)neuroFrame.eyeHeight(), neuroFrame.playerZ()};
        double d3 = (double)neuroFrame.targetWidth() / 2.0;
        double[] adouble2 = new double[]{neuroFrame.targetX() - d3, neuroFrame.targetY(), neuroFrame.targetZ() - d3};
        double[] adouble3 = new double[]{neuroFrame.targetX() + d3, neuroFrame.targetY() + (double)neuroFrame.targetHeight(), neuroFrame.targetZ() + d3};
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
            double d12 = neuroFrame.targetX() - neuroFrame.playerX();
            double d7 = neuroFrame.targetZ() - neuroFrame.playerZ();
            double length = Math.max(1.0E-4, Math.hypot(d12, d7));
            double d10 = adouble1[0] + adouble[0] * d4 - neuroFrame.targetX();
            double d11 = adouble1[2] + adouble[2] * d4 - neuroFrame.targetZ();
            float f = (float)((-d10 * d7 + d11 * d12) / length / (double)Math.max(neuroFrame.targetWidth(), 0.1F));
            float f1 = (float)((adouble1[1] + adouble[1] * d4 - neuroFrame.targetY()) / (double)neuroFrame.targetHeight());
            return new float[]{f, f1};
        }
    }
}
