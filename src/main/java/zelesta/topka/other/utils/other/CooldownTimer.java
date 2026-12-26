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

    public boolean finished(double var1) {
        return (double)System.currentTimeMillis() - var1 >= (double)this.startTime;
    }

    public long getStartTime() {
        return this.startTime;
    }

    public long elapsedTime() {
        return System.currentTimeMillis() - this.startTime;
    }

    public boolean every(double var1) {
        boolean flag = this.finished(var1);
        if (flag) {
            this.reset();
        }

        return flag;
    }

    public void setMs(long var1) {
        this.startTime = System.currentTimeMillis() - var1;
    }
}
