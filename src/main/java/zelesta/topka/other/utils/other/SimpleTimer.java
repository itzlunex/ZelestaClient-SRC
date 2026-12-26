package zelesta.topka.other.utils.other;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SimpleTimer {
    private long lastTime = System.currentTimeMillis();

    public void reset() {
        this.lastTime = System.currentTimeMillis();
    }

    public boolean hasTimePassed(long var1) {
        return System.currentTimeMillis() - this.lastTime >= var1;
    }

    public long getPassedTime() {
        return System.currentTimeMillis() - this.lastTime;
    }
}
