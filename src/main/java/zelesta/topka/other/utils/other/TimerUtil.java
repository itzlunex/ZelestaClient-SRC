package zelesta.topka.other.utils.other;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TimerUtil {
    private long startTime;
    public long lastMS = System.currentTimeMillis();

    public boolean passed(long var1) {
        return System.currentTimeMillis() - this.lastMS >= var1;
    }

    public void reset() {
        this.lastMS = System.currentTimeMillis();
    }

    public long getTime() {
        return System.currentTimeMillis() - this.lastMS;
    }

    public void setTime(long time) {
        this.lastMS = time;
    }

    public boolean finished(double var1) {
        return (double)System.currentTimeMillis() - var1 >= (double)this.startTime;
    }

    public boolean finished(long delayMs) {
        return System.currentTimeMillis() - this.lastMS >= delayMs;
    }

    public boolean isRunning() {
        return System.currentTimeMillis() - this.lastMS <= 0L;
    }

    public long getStartTime() {
        return this.startTime;
    }

    public long elapsedTime() {
        return System.currentTimeMillis() - this.startTime;
    }

    public boolean hasTimeElapsed() {
        return this.lastMS < System.currentTimeMillis();
    }

    public boolean hasTimeElapsed(long var1, boolean var3) {
        if (System.currentTimeMillis() - this.lastMS > var1) {
            if (var3) {
                this.reset();
            }

            return true;
        } else {
            return false;
        }
    }

    public boolean hasTimeElapsed(long delayMs) {
        return System.currentTimeMillis() - this.lastMS > delayMs;
    }

    public long getTimePassed() {
        return System.currentTimeMillis() - this.lastMS;
    }

    public long setTimePassed(int timePassed) {
        return System.currentTimeMillis() + (long)timePassed;
    }

    public void setLastMS(long lastMS) {
        this.lastMS = System.currentTimeMillis() + lastMS;
    }

    public long getLastMS() {
        return this.lastMS;
    }

    public void setLastMC() {
        this.lastMS = System.currentTimeMillis();
    }

    public boolean isReached(long delay) {
        return System.currentTimeMillis() - this.lastMS > delay;
    }

    public boolean hasReached(double var1) {
        return (double)this.getTimePassed() >= var1;
    }

    public boolean every(double var1) {
        boolean flag = this.finished(var1);
        if (flag) {
            this.reset();
        }

        return flag;
    }

    public boolean every(long var1) {
        if (System.currentTimeMillis() - this.lastMS >= var1) {
            this.reset();
            return true;
        } else {
            return false;
        }
    }

    public void setMs(long ms) {
        this.startTime = System.currentTimeMillis() - ms;
    }

    @Environment(EnvType.CLIENT)
    public static class Inner_fl {
        private long lastMS;

        private Inner_fl() {
            this.reset();
        }

        public void reset() {
            this.lastMS = System.currentTimeMillis();
        }

        public boolean delay(long var1) {
            boolean flag = this.elapsedTime() - var1 >= 0L;
            if (flag) {
                this.reset();
            }

            return flag;
        }

        public static TimerUtil.Inner_fl create() {
            return new TimerUtil.Inner_fl();
        }

        public long elapsedTime() {
            return System.currentTimeMillis() - this.lastMS;
        }

        public void setLastMS(long lastMS) {
            this.lastMS = lastMS;
        }

        public boolean hasReached(long var1, boolean var3) {
            boolean flag = this.elapsedTime() >= var1;
            if (flag && var3) {
                this.reset();
            }

            return flag;
        }

        public boolean hasReached(double var1) {
            return (double)this.elapsedTime() >= var1;
        }

        public boolean hasReached(long var1) {
            return this.elapsedTime() >= var1;
        }
    }
}
