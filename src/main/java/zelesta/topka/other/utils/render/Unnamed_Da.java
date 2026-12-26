package zelesta.topka.other.utils.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class Unnamed_Da {
    public static final float GRIP_W = 16.0F;
    public static final float GRIP_H = 10.0F;
    private static final float FLOAT_VALUE = 3.0F;

    private Unnamed_Da() {
    }

    public static boolean movesRow(double width, double width2, float width3, float width4) {
        float deltaWidth = Math.abs((float)width - width3);
        float deltaWidth2 = Math.abs((float)width2 - width4);
        return deltaWidth2 > deltaWidth && deltaWidth2 > 3.0F;
    }

    public static float gripY(float[] bounds) {
        return bounds[1] >= 10.0F ? bounds[1] - 10.0F : bounds[1] + bounds[3];
    }

    public static boolean inside(double width, double width2, float[] bounds) {
        return bounds != null
            && bounds.length == 4
            && width >= (double)bounds[0]
            && width <= (double)(bounds[0] + bounds[2])
            && width2 >= (double)bounds[1]
            && width2 <= (double)(bounds[1] + bounds[3]);
    }

    public static boolean onGrip(double width, double width2, float[] bounds) {
        if (bounds != null && bounds.length == 4 && !(bounds[2] <= 0.0F)) {
            float f = gripY(bounds);
            return width >= (double)bounds[0] && width <= (double)(bounds[0] + 16.0F) && width2 >= (double)f && width2 <= (double)(f + 10.0F);
        } else {
            return false;
        }
    }
}
