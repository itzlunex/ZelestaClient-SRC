package zelesta.hud.anim;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class Spring {
    private static final double DOUBLE_VALUE = 0.004166666666666667;
    private static final double DOUBLE_VALUE_2 = 0.1;
    private double width;
    private double index;
    private double doubleValue3;
    private double owner;
    private double doubleValue4;
    private double doubleValue5;
    private double doubleValue6;
    private long lastTime = System.nanoTime();

    public Spring(double index, double stiffness, double damping) {
        this.width = this.owner = this.index = index;
        this.configure(stiffness, damping);
    }

    public float getFloat() {
        return (float)this.get();
    }

    public double get() {
        this.stepSimulation();
        return this.index + (this.width - this.index) * (this.doubleValue6 / 0.004166666666666667);
    }

    public double owner() {
        return this.owner;
    }

    public void push(double var1) {
        this.stepSimulation();
        this.doubleValue3 += var1;
    }

    public Spring setOwner(double owner) {
        this.stepSimulation();
        this.owner = owner;
        return this;
    }

    public Spring configure(double stiffness, double damping) {
        double d0 = (Math.PI * 2) / Math.max(stiffness, 0.01);
        this.doubleValue4 = d0 * d0;
        this.doubleValue5 = 2.0 * damping * d0;
        return this;
    }

    public void snap(double width) {
        this.stepSimulation();
        this.width = this.owner = this.index = width;
        this.doubleValue3 = 0.0;
    }

    public double velocity() {
        this.stepSimulation();
        return this.doubleValue3;
    }

    private void stepSimulation() {
        long now = System.nanoTime();
        this.doubleValue6 = this.doubleValue6 + Math.min((double)(now - this.lastTime) / 1.0E9, 0.1);

        for (this.lastTime = now; this.doubleValue6 >= 0.004166666666666667; this.doubleValue6 -= 0.004166666666666667) {
            this.index = this.width;
            double d0 = -this.doubleValue4 * (this.width - this.owner) - this.doubleValue5 * this.doubleValue3;
            this.doubleValue3 += d0 * 0.004166666666666667;
            this.width = this.width + this.doubleValue3 * 0.004166666666666667;
        }
    }
}
