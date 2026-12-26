package zelesta.hud.anim;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class Spring {
    private static final double DOUBLE_VALUE = 0.004166666666666667;
    private static final double DOUBLE_VALUE_2 = 0.1;
    private double doubleValue;
    private double doubleValue2;
    private double doubleValue3;
    private double owner;
    private double doubleValue4;
    private double doubleValue5;
    private double doubleValue6;
    private long longValue = System.nanoTime();

    public Spring(double var1, double var3, double var5) {
        this.doubleValue = this.owner = this.doubleValue2 = var1;
        this.configure(var3, var5);
    }

    public float getFloat() {
        return (float)this.get();
    }

    public double get() {
        this.priv_sa();
        return this.doubleValue2 + (this.doubleValue - this.doubleValue2) * (this.doubleValue6 / 0.004166666666666667);
    }

    public double owner() {
        return this.owner;
    }

    public void push(double var1) {
        this.priv_sa();
        this.doubleValue3 += var1;
    }

    public Spring setOwner(double var1) {
        this.priv_sa();
        this.owner = var1;
        return this;
    }

    public Spring configure(double var1, double var3) {
        double d0 = (Math.PI * 2) / Math.max(var1, 0.01);
        this.doubleValue4 = d0 * d0;
        this.doubleValue5 = 2.0 * var3 * d0;
        return this;
    }

    public void snap(double var1) {
        this.priv_sa();
        this.doubleValue = this.owner = this.doubleValue2 = var1;
        this.doubleValue3 = 0.0;
    }

    public double velocity() {
        this.priv_sa();
        return this.doubleValue3;
    }

    private void priv_sa() {
        long i = System.nanoTime();
        this.doubleValue6 = this.doubleValue6 + Math.min((double)(i - this.longValue) / 1.0E9, 0.1);

        for (this.longValue = i; this.doubleValue6 >= 0.004166666666666667; this.doubleValue6 -= 0.004166666666666667) {
            this.doubleValue2 = this.doubleValue;
            double d0 = -this.doubleValue4 * (this.doubleValue - this.owner) - this.doubleValue5 * this.doubleValue3;
            this.doubleValue3 += d0 * 0.004166666666666667;
            this.doubleValue = this.doubleValue + this.doubleValue3 * 0.004166666666666667;
        }
    }
}
