package zelesta.topka.other.utils.animation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Util;
import zelesta.topka.other.utils.render.Easing;
import zelesta.topka.other.utils.render.Easings;

@Environment(EnvType.CLIENT)
public class EasedAnimation {
    private long start;
    private double duration;
    private double fromValue;
    private double toValue;
    private double value;
    private double prevValue;
    private Easing easing = Easings.LINEAR;
    private boolean debug = false;
    private Runnable finishAction;

    public EasedAnimation run(double var1, double var3, Easing var5, boolean var6) {
        if (this.check(var6, var1)) {
            if (this.isDebug()) {
                System.out.println("Animate cancelled due to target val equals from val");
            }
        } else {
            this.setEasing(var5).setDuration(var3 * 1000.0).setStart(Util.getMeasuringTimeMs()).setFromValue(this.getValue()).setToValue(var1);
            if (this.isDebug()) {
                System.out
                    .println(
                        "#animate {\n    to value: "
                            + this.getToValue()
                            + "\n    from value: "
                            + this.getValue()
                            + "\n    duration: "
                            + this.getDuration()
                            + "\n}"
                    );
            }
        }

        return this;
    }

    public EasedAnimation run(double var1, double var3, boolean var5) {
        return this.run(var1, var3, Easings.LINEAR, var5);
    }

    public EasedAnimation run(double var1, double var3, Easing var5) {
        return this.run(var1, var3, var5, false);
    }

    public EasedAnimation run(double var1, double var3) {
        return this.run(var1, var3, Easings.LINEAR, false);
    }

    public boolean update() {
        this.setPrevValue(this.getValue());
        boolean flag = this.isAlive();
        if (flag) {
            this.setValue(this.interpolate(this.getFromValue(), this.getToValue(), this.getEasing().ease(this.calculatePart())));
        } else {
            this.setStart(0L);
            this.setValue(this.getToValue());
            if (this.finishAction != null) {
                this.finishAction.run();
                this.finishAction = null;
            }
        }

        return flag;
    }

    public double getValue() {
        return this.value;
    }

    public float get() {
        return (float)this.getValue();
    }

    public void set(double var1) {
        this.run(var1, 0.0);
        this.update();
        this.setValue(var1);
    }

    public boolean isAlive() {
        return !this.isFinished();
    }

    public EasedAnimation setValue(double var1) {
        this.value = var1;
        return this;
    }

    public boolean check(boolean var1, double var2) {
        return var1 && this.isAlive() && (var2 == this.getFromValue() || var2 == this.getToValue() || var2 == this.getValue());
    }

    public boolean isDebug() {
        return this.debug;
    }

    public double getDuration() {
        return this.duration;
    }

    public EasedAnimation setStart(long var1) {
        this.start = var1;
        return this;
    }

    public double interpolate(double var1, double var3, double var5) {
        return var1 + (var3 - var1) * var5;
    }

    public double getFromValue() {
        return this.fromValue;
    }

    public EasedAnimation setPrevValue(double var1) {
        this.prevValue = var1;
        return this;
    }

    public double getPrevValue() {
        return this.prevValue;
    }

    public double calculatePart() {
        return (double)(Util.getMeasuringTimeMs() - this.getStart()) / this.getDuration();
    }

    public EasedAnimation setDuration(double var1) {
        this.duration = var1;
        return this;
    }

    public Runnable getFinishAction() {
        return this.finishAction;
    }

    public EasedAnimation setFromValue(double var1) {
        this.fromValue = var1;
        return this;
    }

    public EasedAnimation setEasing(Easing var1) {
        this.easing = var1;
        return this;
    }

    public EasedAnimation setToValue(double var1) {
        this.toValue = var1;
        return this;
    }

    public double getToValue() {
        return this.toValue;
    }

    public Easing getEasing() {
        return this.easing;
    }

    public boolean isFinished() {
        return this.calculatePart() >= 1.0;
    }

    public long getStart() {
        return this.start;
    }

    public EasedAnimation setDebug(boolean var1) {
        this.debug = var1;
        return this;
    }

    public EasedAnimation onFinished(Runnable var1) {
        this.finishAction = var1;
        return this;
    }

    public float getPrev() {
        return (float)this.getPrevValue();
    }
}
