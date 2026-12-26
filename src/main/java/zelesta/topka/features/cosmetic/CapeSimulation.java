package zelesta.topka.features.cosmetic;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class CapeSimulation {
    public static final int PART_COUNT = 16;
    private static final int INT_VALUE = 3;
    private static final float FLOAT_VALUE = 20.0F;
    private static final float FLOAT_VALUE_2 = 0.05F;
    private static final int INT_VALUE_2 = 32;
    private static final float FLOAT_VALUE_3 = 1.0E-4F;
    private final float[] floatValues = new float[48];
    private final float[] floatValues2 = new float[48];
    private final float[] floatValues3 = new float[]{0.0F, -1.0F, 0.0F};
    private float gravity;
    private boolean sneaking;
    private boolean flag;

    public boolean init() {
        if (this.flag) {
            return false;
        } else {
            for (int i = 0; i < 16; i++) {
                this.floatValues[i * 3] = (float)(-i);
                this.floatValues[i * 3 + 1] = (float)(-i);
                this.floatValues[i * 3 + 2] = 0.0F;
            }

            this.flag = true;
            return true;
        }
    }

    public void applyMovement(float var1, float var2, float var3) {
        System.arraycopy(this.floatValues, 0, this.floatValues2, 0, 3);
        this.floatValues[0] = this.floatValues[0] + var1;
        this.floatValues[1] = this.floatValues[1] + var2;
        this.floatValues[2] = this.floatValues[2] + var3;
    }

    public void setSneaking(boolean sneaking) {
        this.sneaking = sneaking;
    }

    public void setGravityDirection(float var1, float var2, float var3) {
        this.floatValues3[0] = var1;
        this.floatValues3[1] = var2;
        this.floatValues3[2] = var3;
    }

    public void setGravity(float gravity) {
        this.gravity = gravity;
    }

    public void simulate() {
        this.integrate();
        this.keepBehindAnchor();
        this.resolveSelfCollisions();
        this.solveLengths();
        this.resolveSelfCollisions();
        this.limitBending();
        this.constrainDistances();
    }

    public boolean isSneaking() {
        return this.sneaking;
    }

    public float lerpZ(int var1, float tickProgress) {
        return this.floatValues2[var1 * 3 + 2] + (this.floatValues[var1 * 3 + 2] - this.floatValues2[var1 * 3 + 2]) * tickProgress;
    }

    public float lerpY(int var1, float tickProgress) {
        return this.floatValues2[var1 * 3 + 1] + (this.floatValues[var1 * 3 + 1] - this.floatValues2[var1 * 3 + 1]) * tickProgress;
    }

    public float lerpX(int var1, float tickProgress) {
        return this.floatValues2[var1 * 3] + (this.floatValues[var1 * 3] - this.floatValues2[var1 * 3]) * tickProgress;
    }

    private double angleBetween(int var1, int var2, int var3) {
        float f = this.floatValues[var2 * 3] - this.floatValues[var1 * 3];
        float f1 = this.floatValues[var2 * 3 + 1] - this.floatValues[var1 * 3 + 1];
        float f2 = this.floatValues[var2 * 3] - this.floatValues[var3 * 3];
        float f3 = this.floatValues[var2 * 3 + 1] - this.floatValues[var3 * 3 + 1];
        return Math.toDegrees(Math.atan2((double)(f * f3 - f1 * f2), (double)(f * f2 + f1 * f3)));
    }

    private void integrate() {
        float f = this.gravity * 0.05F;

        for (int i = 1; i < 16; i++) {
            int j = i * 3;
            this.floatValues2[j] = this.floatValues[j];
            this.floatValues2[j + 1] = this.floatValues[j + 1];
            this.floatValues2[j + 2] = this.floatValues[j + 2];
            this.floatValues[j] = this.floatValues[j] + this.floatValues3[0] * f;
            this.floatValues[j + 1] = this.floatValues[j + 1] + this.floatValues3[1] * f;
            this.floatValues[j + 2] = this.floatValues[j + 2] + this.floatValues3[2] * f;
        }
    }

    private void resolveSelfCollisions() {
        int i = 0;

        boolean flagx;
        do {
            flagx = false;

            for (int j = 0; j < 16; j++) {
                for (int k = j + 1; k < 16; k++) {
                    int l = j * 3;
                    int i1 = k * 3;
                    float f = this.floatValues[l] - this.floatValues[i1];
                    float f1 = this.floatValues[l + 1] - this.floatValues[i1 + 1];
                    float f2 = this.floatValues[l + 2] - this.floatValues[i1 + 2];
                    float f3 = f * f + f1 * f1 + f2 * f2;
                    if (!(f3 >= 0.99F)) {
                        flagx = true;
                        i++;
                        float length = (float)Math.sqrt((double)f3);
                        if (length < 1.0E-4F) {
                            f = 0.0F;
                            f1 = 0.0F;
                            f2 = 0.0F;
                        } else {
                            f /= length;
                            f1 /= length;
                            f2 /= length;
                        }

                        float f5 = (this.floatValues[l] + this.floatValues[i1]) * 0.5F;
                        float f6 = (this.floatValues[l + 1] + this.floatValues[i1 + 1]) * 0.5F;
                        float f7 = (this.floatValues[l + 2] + this.floatValues[i1 + 2]) * 0.5F;
                        if (j != 0) {
                            this.floatValues[l] = f5 + f * 0.5F;
                            this.floatValues[l + 1] = f6 + f1 * 0.5F;
                            this.floatValues[l + 2] = f7 + f2 * 0.5F;
                        }

                        this.floatValues[i1] = f5 - f * 0.5F;
                        this.floatValues[i1 + 1] = f6 - f1 * 0.5F;
                        this.floatValues[i1 + 2] = f7 - f2 * 0.5F;
                    }
                }
            }
        } while (flagx && i < 32);
    }

    private void constrainDistances() {
        for (int i = 0; i < 15; i++) {
            int j = i * 3;
            int k = (i + 1) * 3;
            float f = this.floatValues[j] - this.floatValues[k];
            float f1 = this.floatValues[j + 1] - this.floatValues[k + 1];
            float f2 = this.floatValues[j + 2] - this.floatValues[k + 2];
            float length = (float)Math.sqrt((double)(f * f + f1 * f1 + f2 * f2));
            if (length < 1.0E-4F) {
                f = 0.0F;
                f1 = 0.0F;
                f2 = 0.0F;
            } else {
                f /= length;
                f1 /= length;
                f2 /= length;
            }

            this.floatValues[k] = this.floatValues[j] - f;
            this.floatValues[k + 1] = this.floatValues[j + 1] - f1;
            this.floatValues[k + 2] = this.floatValues[j + 2] - f2;
        }
    }

    private void rotateAround(int var1, int var2, int var3, float var4) {
        float f = this.floatValues[var2 * 3] - this.floatValues[var3 * 3];
        float f1 = this.floatValues[var2 * 3 + 1] - this.floatValues[var3 * 3 + 1];
        float f2 = this.floatValues[var2 * 3 + 2] - this.floatValues[var3 * 3 + 2];
        float f3 = (float)Math.toRadians((double)var4);
        float cos = (float)Math.cos((double)f3);
        float sin = (float)Math.sin((double)f3);
        this.floatValues[var1 * 3] = cos * f - sin * f1 + this.floatValues[var2 * 3];
        this.floatValues[var1 * 3 + 1] = sin * f + cos * f1 + this.floatValues[var2 * 3 + 1];
        this.floatValues[var1 * 3 + 2] = f2 + this.floatValues[var2 * 3 + 2];
    }

    private void limitBending() {
        for (int i = 1; i < 14; i++) {
            double d0 = this.angleBetween(i, i - 1, i + 1);
            if (d0 < -20.0) {
                this.rotateAround(i + 1, i, i - 1, -40.0F);
            } else if (d0 > 20.0) {
                this.rotateAround(i + 1, i, i - 1, 40.0F);
            }
        }
    }

    private void keepBehindAnchor() {
        for (int i = 1; i < 16; i++) {
            int j = i * 3;
            if (this.floatValues[j] - this.floatValues[0] > 0.0F) {
                this.floatValues[j] = this.floatValues[0];
            }

            float f = (float)i / 16.0F;
            float f1 = f * f * 5.0F;
            float f2 = this.floatValues[2] - this.floatValues[j + 2];
            if (f2 > f1) {
                this.floatValues[j + 2] = this.floatValues[2] - f1;
            }

            if (f2 < -f1) {
                this.floatValues[j + 2] = this.floatValues[2] + f1;
            }
        }
    }

    private void solveLengths() {
        for (int i = 0; i < 3; i++) {
            for (int j = 14; j >= 0; j--) {
                int k = j * 3;
                int l = (j + 1) * 3;
                float f = (this.floatValues[k] + this.floatValues[l]) * 0.5F;
                float f1 = (this.floatValues[k + 1] + this.floatValues[l + 1]) * 0.5F;
                float f2 = (this.floatValues[k + 2] + this.floatValues[l + 2]) * 0.5F;
                float f3 = this.floatValues[k] - this.floatValues[l];
                float f4 = this.floatValues[k + 1] - this.floatValues[l + 1];
                float f5 = this.floatValues[k + 2] - this.floatValues[l + 2];
                float length = (float)Math.sqrt((double)(f3 * f3 + f4 * f4 + f5 * f5));
                if (length < 1.0E-4F) {
                    f3 = 0.0F;
                    f4 = 0.0F;
                    f5 = 0.0F;
                } else {
                    f3 /= length;
                    f4 /= length;
                    f5 /= length;
                }

                float f7 = f3 * 0.5F;
                float f8 = f4 * 0.5F;
                float f9 = f5 * 0.5F;
                if (j != 0) {
                    this.floatValues[k] = f + f7;
                    this.floatValues[k + 1] = f1 + f8;
                    this.floatValues[k + 2] = f2 + f9;
                }

                this.floatValues[l] = f - f7;
                this.floatValues[l + 1] = f1 - f8;
                this.floatValues[l + 2] = f2 - f9;
            }
        }
    }
}
