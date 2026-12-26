package zelesta.topka.other.utils.animation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class AnimationTimer {
    private long lastMS = -1L;

    public AnimationTimer() {
        this.lastMS = System.currentTimeMillis();
    }

    public void reset() {
        this.lastMS = System.currentTimeMillis();
    }

    public void setTime(long time) {
        this.lastMS = time;
    }

    public long getTimePassed() {
        return System.currentTimeMillis() - this.lastMS;
    }

    public long getCurrentTime() {
        return System.nanoTime() / 1000000L;
    }

    public long getLastMS() {
        return this.lastMS;
    }

    public boolean hasReached(boolean var1, double duration) {
        return var1 || this.hasReached(duration);
    }

    public boolean hasReached(double duration) {
        return (double)(System.currentTimeMillis() - this.lastMS) >= duration;
    }
}
