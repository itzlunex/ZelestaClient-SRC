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

    public void setTime(long var1) {
        this.lastMS = var1;
    }

    public boolean finished(double var1) {
        return (double)System.currentTimeMillis() - var1 >= (double)this.startTime;
    }

    public boolean finished(long var1) {
        return System.currentTimeMillis() - this.lastMS >= var1;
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

    public boolean hasTimeElapsed(long var1) {
        return System.currentTimeMillis() - this.lastMS > var1;
    }

    public long getTimePassed() {
        return System.currentTimeMillis() - this.lastMS;
    }

    public long setTimePassed(int var1) {
        return System.currentTimeMillis() + (long)var1;
    }

    public void setLastMS(long var1) {
        this.lastMS = System.currentTimeMillis() + var1;
    }

    public long getLastMS() {
        return this.lastMS;
    }

    public void setLastMC() {
        this.lastMS = System.currentTimeMillis();
    }

    public boolean isReached(long var1) {
        return System.currentTimeMillis() - this.lastMS > var1;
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

    public void setMs(long var1) {
        this.startTime = System.currentTimeMillis() - var1;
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

        public void setLastMS(long var1) {
            this.lastMS = var1;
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
