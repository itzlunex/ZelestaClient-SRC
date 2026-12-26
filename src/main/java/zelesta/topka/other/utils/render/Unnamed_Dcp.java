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
    private long longValue;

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

    public void push(double var1, double var3, double var5, long var7, long var9, int var11) {
        int i = Math.max(2, Math.min(var11, this.doubleValues.length));
        if (this.size > 0) {
            int j = this.size - 1;
            double d0 = var1 - this.doubleValues[j];
            double d1 = var3 - this.doubleValues2[j];
            double d2 = var5 - this.doubleValues3[j];
            if (d0 * d0 + d1 * d1 + d2 * d2 > 2.25) {
                this.size = 0;
            }
        }

        if (this.size > 1 && var7 - this.longValue < var9) {
            this.priv_prw(this.size - 1, var1, var3, var5, var7);
        } else {
            this.longValue = var7;
            if (this.size >= i) {
                int k = this.size - i + 1;
                System.arraycopy(this.doubleValues, k, this.doubleValues, 0, this.size - k);
                System.arraycopy(this.doubleValues2, k, this.doubleValues2, 0, this.size - k);
                System.arraycopy(this.doubleValues3, k, this.doubleValues3, 0, this.size - k);
                System.arraycopy(this.longValues, k, this.longValues, 0, this.size - k);
                this.size -= k;
            }

            this.priv_prw(this.size, var1, var3, var5, var7);
            this.size++;
        }
    }

    private void priv_prw(int var1, double var2, double var4, double var6, long var8) {
        this.doubleValues[var1] = var2;
        this.doubleValues2[var1] = var4;
        this.doubleValues3[var1] = var6;
        this.longValues[var1] = var8;
    }
}
