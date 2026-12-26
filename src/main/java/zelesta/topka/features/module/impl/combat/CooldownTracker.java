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

    public void recordAttack(int var1, int var2, int var3, boolean var4) {
        int i = Math.clamp((long)var2, 1, 20);
        int j = Math.clamp((long)var3, i, 20);
        ThreadLocalRandom threadlocalrandom = ThreadLocalRandom.current();
        if (this.intValue3 == 0 || this.intValue2 < i || this.intValue2 > j || var1 >= this.intValue + 20) {
            double d0 = (threadlocalrandom.nextDouble() + threadlocalrandom.nextDouble()) / 2.0;
            this.intValue2 = i + (int)Math.round((double)(j - i) * d0);
            this.intValue3 = this.intValue2;
        }

        this.intValue3--;
        double d1 = 20.0 / (double)this.intValue2;
        if (var4) {
            d1 += threadlocalrandom.nextDouble(-1.0, 1.0) * Math.min(1.0, d1 - 1.0);
        }

        if (var1 == this.intValue) {
            d1 += this.doubleValue;
        }

        this.intValue = Math.max(1, (int)Math.round(d1));
        this.doubleValue = d1 - (double)this.intValue;
    }

    public int ticksUntilAttack(int var1) {
        return Math.max(0, this.intValue - var1);
    }
}
