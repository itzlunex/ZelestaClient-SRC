package zelesta.topka.other.utils.other;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class LegacyTimer {
    public long lastMS = System.currentTimeMillis();

    public LegacyTimer() {
        this.reset();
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

    public boolean isRunning() {
        return System.currentTimeMillis() - this.lastMS <= 0L;
    }

    public boolean hasTimeElapsed(long var1, boolean var3) {
        boolean flag = System.currentTimeMillis() - this.lastMS >= var1;
        if (flag && var3) {
            this.reset();
        }

        return flag;
    }

    public boolean hasTimeElapsed() {
        return this.lastMS < System.currentTimeMillis();
    }

    public boolean hasTimeElapsed(long var1) {
        return System.currentTimeMillis() - this.lastMS > var1;
    }

    public void setLastMS(long lastMS) {
        this.lastMS = System.currentTimeMillis() + lastMS;
    }

    public long getLastMS() {
        return this.lastMS;
    }

    public boolean isReached(long delay) {
        return System.currentTimeMillis() - this.lastMS > delay;
    }
}
