package zelesta.topka.features.module.impl.combat;

import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class CooldownTracker {
    public static final int TICKS_PER_SECOND = 20;
    private int intValue;
    private double doubleValue;
    private int intValue2;
    private int intValue3;

    public void reset() {
        this.intValue = 0;
        this.doubleValue = 0.0;
        this.intValue3 = 0;
    }

    public void recordAttack(int ticksSinceAttack, int selectedMin, int selectedMax, boolean randomizeClicksTiming) {
        int selectedMin2 = Math.clamp((long)selectedMin, 1, 20);
        int selectedMax2 = Math.clamp((long)selectedMax, selectedMin2, 20);
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        if (this.intValue3 == 0 || this.intValue2 < selectedMin2 || this.intValue2 > selectedMax2 || ticksSinceAttack >= this.intValue + 20) {
            double d0 = (threadLocalRandom.nextDouble() + threadLocalRandom.nextDouble()) / 2.0;
            this.intValue2 = selectedMin2 + (int)Math.round((double)(selectedMax2 - selectedMin2) * d0);
            this.intValue3 = this.intValue2;
        }

        this.intValue3--;
        double d1 = 20.0 / (double)this.intValue2;
        if (randomizeClicksTiming) {
            d1 += threadLocalRandom.nextDouble(-1.0, 1.0) * Math.min(1.0, d1 - 1.0);
        }

        if (ticksSinceAttack == this.intValue) {
            d1 += this.doubleValue;
        }

        this.intValue = Math.max(1, (int)Math.round(d1));
        this.doubleValue = d1 - (double)this.intValue;
    }

    public int ticksUntilAttack(int ticksSinceAttack) {
        return Math.max(0, this.intValue - ticksSinceAttack);
    }
}
