package zelesta.topka.other.utils.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class Unnamed_Dcp {
    private static final double DOUBLE_VALUE = 2.25;
    private final double[] doubleValues;
    private final double[] doubleValues2;
    private final double[] doubleValues3;
    private final long[] longValues;
    private int size;
    private long seenMs;

    public Unnamed_Dcp(int var1) {
        this.doubleValues = new double[var1];
        this.doubleValues2 = new double[var1];
        this.doubleValues3 = new double[var1];
        this.longValues = new long[var1];
    }

    public int size() {
        return this.size;
    }

    public void clear() {
        this.size = 0;
    }

    public double x(int var1) {
        return this.doubleValues[var1];
    }

    public long time(int var1) {
        return this.longValues[var1];
    }

    public double z(int var1) {
        return this.doubleValues3[var1];
    }

    public double y(int var1) {
        return this.doubleValues2[var1];
    }

    public void push(double x, double var3, double z, long seenMs, long var9, int var11) {
        int i = Math.max(2, Math.min(var11, this.doubleValues.length));
        if (this.size > 0) {
            int j = this.size - 1;
            double d0 = x - this.doubleValues[j];
            double d1 = var3 - this.doubleValues2[j];
            double d2 = z - this.doubleValues3[j];
            if (d0 * d0 + d1 * d1 + d2 * d2 > 2.25) {
                this.size = 0;
            }
        }

        if (this.size > 1 && seenMs - this.seenMs < var9) {
            this.setPoint(this.size - 1, x, var3, z, seenMs);
        } else {
            this.seenMs = seenMs;
            if (this.size >= i) {
                int k = this.size - i + 1;
                System.arraycopy(this.doubleValues, k, this.doubleValues, 0, this.size - k);
                System.arraycopy(this.doubleValues2, k, this.doubleValues2, 0, this.size - k);
                System.arraycopy(this.doubleValues3, k, this.doubleValues3, 0, this.size - k);
                System.arraycopy(this.longValues, k, this.longValues, 0, this.size - k);
                this.size -= k;
            }

            this.setPoint(this.size, x, var3, z, seenMs);
            this.size++;
        }
    }

    private void setPoint(int size, double x, double var4, double z, long seenMs) {
        this.doubleValues[size] = x;
        this.doubleValues2[size] = var4;
        this.doubleValues3[size] = z;
        this.longValues[size] = seenMs;
    }
}
