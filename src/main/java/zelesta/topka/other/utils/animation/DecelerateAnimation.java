package zelesta.topka.other.utils.animation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.other.utils.render.Easings;

@Environment(EnvType.CLIENT)
public class DecelerateAnimation extends Animation {
    private static final float FLOAT_VALUE = 1.5F;

    public DecelerateAnimation(int var1, double var2) {
        super(Math.round((float)var1 * 1.5F), var2);
    }

    public DecelerateAnimation(int var1, double var2, Direction var4) {
        super(Math.round((float)var1 * 1.5F), var2, var4);
    }

    @Override
    public boolean correctOutput() {
        return true;
    }

    @Override
    public double getEquation(double var1) {
        return Easings.IOS.ease(Math.min(var1 / (double)this.duration, 1.0));
    }
}
