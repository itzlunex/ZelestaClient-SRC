package zelesta.topka.other.utils.animation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.other.utils.render.Easings;

@Environment(EnvType.CLIENT)
public class DecelerateAnimation extends Animation {
    private static final float FLOAT_VALUE = 1.5F;

    public DecelerateAnimation(int var1, double endPoint) {
        super(Math.round((float)var1 * 1.5F), endPoint);
    }

    public DecelerateAnimation(int var1, double endPoint, Direction direction) {
        super(Math.round((float)var1 * 1.5F), endPoint, direction);
    }

    @Override
    public boolean correctOutput() {
        return true;
    }

    @Override
    public double getEquation(double timePassed) {
        return Easings.IOS.ease(Math.min(timePassed / (double)this.duration, 1.0));
    }
}
