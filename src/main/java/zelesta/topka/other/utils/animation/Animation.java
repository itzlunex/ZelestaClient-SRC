package zelesta.topka.other.utils.animation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class Animation {
    public AnimationTimer timerUtil = new AnimationTimer();
    public int duration;
    public double endPoint;
    public Direction direction;

    public Animation(int var1, double var2) {
        this.duration = var1;
        this.endPoint = var2;
        this.direction = Direction.FORWARDS;
    }

    public Animation(int var1, double var2, Direction var4) {
        this.duration = var1;
        this.endPoint = var2;
        this.direction = var4;
    }

    public void reset() {
        this.timerUtil.reset();
    }

    public boolean isDone() {
        return this.timerUtil.hasReached((double)this.duration);
    }

    public boolean finished(Direction var1) {
        return this.isDone() && this.direction.equals(var1);
    }

    public Direction getDirection() {
        return this.direction;
    }

    public long getTimePassed() {
        return this.timerUtil.getTimePassed();
    }

    public float getOutput() {
        if (this.direction == Direction.FORWARDS) {
            return this.isDone() ? (float)this.endPoint : (float)(this.getEquation((double)this.timerUtil.getTimePassed()) * this.endPoint);
        } else if (this.isDone()) {
            return 0.0F;
        } else if (this.correctOutput()) {
            double d0 = (double)Math.min((long)this.duration, Math.max(0L, (long)this.duration - this.timerUtil.getTimePassed()));
            return (float)(this.getEquation(d0) * this.endPoint);
        } else {
            return (float)((1.0 - this.getEquation((double)this.timerUtil.getTimePassed())) * this.endPoint);
        }
    }

    public void changeDirection() {
        this.setDirection(this.direction.opposite());
    }

    public void setEndPoint(double var1) {
        this.endPoint = var1;
    }

    public boolean correctOutput() {
        return false;
    }

    public abstract double getEquation(double var1);

    public double getEndPoint() {
        return this.endPoint;
    }

    public double getLinearOutput() {
        return 1.0 - (double)this.timerUtil.getTimePassed() / (double)this.duration * this.endPoint;
    }

    public void setDirection(Direction var1) {
        if (this.direction != var1) {
            this.direction = var1;
            this.timerUtil.setTime(System.currentTimeMillis() - ((long)this.duration - Math.min((long)this.duration, this.timerUtil.getTimePassed())));
        }
    }

    public void setDuration(int var1) {
        this.duration = var1;
    }
}
