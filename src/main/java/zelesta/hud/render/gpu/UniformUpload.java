package zelesta.hud.render.gpu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.render.Gradient;
import zelesta.hud.render.Paint;
import zelesta.topka.other.utils.render.KawaseBlur;

@Environment(EnvType.CLIENT)
public final class UniformUpload {
    private static final float[] FLOAT_VALUES = new float[4];

    private UniformUpload() {
    }

    public static void upload(KawaseBlur surface, String text, Gradient tint) {
        int stopCount = tint.stopCount();

        for (int j = 0; j < 4; j++) {
            FLOAT_VALUES[j] = j < stopCount ? tint.done(j) : 1.0F;
        }

        double d0 = Math.toRadians((double)(tint.angle() + tint.startServer() * Paint.startTime()));
        surface.safeGetUniform(text + "Type").setter(tint.type().ordinal());
        surface.safeGetUniform(text + "Count").setter(stopCount);
        surface.safeGetUniform(text + "Lab").setter(tint.lab());
        surface.safeGetUniform(text + "Pos").setter(FLOAT_VALUES[0], FLOAT_VALUES[1], FLOAT_VALUES[2], FLOAT_VALUES[3]);
        surface.safeGetUniform(text + "Dir").setter((float)Math.cos(d0), (float)Math.sin(d0));
        surface.safeGetUniform(text + "Center").setter(tint.minX(), tint.centerY());
        surface.safeGetUniform(text + "Radius").setter(tint.radius());
    }
}
