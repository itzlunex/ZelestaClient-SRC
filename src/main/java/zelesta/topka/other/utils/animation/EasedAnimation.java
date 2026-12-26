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

    public EasedAnimation run(double target, double seconds, Easing easing, boolean skipIfSame) {
        if (this.check(skipIfSame, target)) {
            if (this.isDebug()) {
                System.out.println("Animate cancelled due to target val equals from val");
            }
        } else {
            this.setEasing(easing).setDuration(seconds * 1000.0).setStart(Util.getMeasuringTimeMs()).setFromValue(this.getValue()).setToValue(target);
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

    public EasedAnimation run(double target, double seconds, boolean easing) {
        return this.run(target, seconds, Easings.LINEAR, easing);
    }

    public EasedAnimation run(double target, double seconds, Easing easing) {
        return this.run(target, seconds, easing, false);
    }

    public EasedAnimation run(double target, double seconds) {
        return this.run(target, seconds, Easings.LINEAR, false);
    }

    public boolean update() {
        this.setPrevValue(this.getValue());
        boolean isAlive = this.isAlive();
        if (isAlive) {
            this.setValue(this.interpolate(this.getFromValue(), this.getToValue(), this.getEasing().ease(this.calculatePart())));
        } else {
            this.setStart(0L);
            this.setValue(this.getToValue());
            if (this.finishAction != null) {
                this.finishAction.run();
                this.finishAction = null;
            }
        }

        return isAlive;
    }

    public double getValue() {
        return this.value;
    }

    public float get() {
        return (float)this.getValue();
    }

    public void set(double target) {
        this.run(target, 0.0);
        this.update();
        this.setValue(target);
    }

    public boolean isAlive() {
        return !this.isFinished();
    }

    public EasedAnimation setValue(double toValue) {
        this.value = toValue;
        return this;
    }

    public boolean check(boolean skipIfSame, double target) {
        return skipIfSame && this.isAlive() && (target == this.getFromValue() || target == this.getToValue() || target == this.getValue());
    }

    public boolean isDebug() {
        return this.debug;
    }

    public double getDuration() {
        return this.duration;
    }

    public EasedAnimation setStart(long start) {
        this.start = start;
        return this;
    }

    public double interpolate(double fromValue, double toValue, double var5) {
        return fromValue + (toValue - fromValue) * var5;
    }

    public double getFromValue() {
        return this.fromValue;
    }

    public EasedAnimation setPrevValue(double prevValue) {
        this.prevValue = prevValue;
        return this;
    }

    public double getPrevValue() {
        return this.prevValue;
    }

    public double calculatePart() {
        return (double)(Util.getMeasuringTimeMs() - this.getStart()) / this.getDuration();
    }

    public EasedAnimation setDuration(double duration) {
        this.duration = duration;
        return this;
    }

    public Runnable getFinishAction() {
        return this.finishAction;
    }

    public EasedAnimation setFromValue(double fromValue) {
        this.fromValue = fromValue;
        return this;
    }

    public EasedAnimation setEasing(Easing easing) {
        this.easing = easing;
        return this;
    }

    public EasedAnimation setToValue(double toValue) {
        this.toValue = toValue;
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

    public EasedAnimation setDebug(boolean debug) {
        this.debug = debug;
        return this;
    }

    public EasedAnimation onFinished(Runnable finishAction) {
        this.finishAction = finishAction;
        return this;
    }

    public float getPrev() {
        return (float)this.getPrevValue();
    }
}
