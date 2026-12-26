package zelesta.topka.other.utils.other;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class CooldownTimer {
    private long startTime;

    public CooldownTimer() {
        this.reset();
    }

    public void reset() {
        this.startTime = System.currentTimeMillis();
    }

    public boolean finished(double delay) {
        return (double)System.currentTimeMillis() - delay >= (double)this.startTime;
    }

    public long getStartTime() {
        return this.startTime;
    }

    public long elapsedTime() {
        return System.currentTimeMillis() - this.startTime;
    }

    public boolean every(double delay) {
        boolean flag = this.finished(delay);
        if (flag) {
            this.reset();
        }

        return flag;
    }

    public void setMs(long ms) {
        this.startTime = System.currentTimeMillis() - ms;
    }
}
