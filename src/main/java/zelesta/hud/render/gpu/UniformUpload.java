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

    public static void upload(KawaseBlur var0, String var1, Gradient var2) {
        int i = var2.stopCount();

        for (int j = 0; j < 4; j++) {
            FLOAT_VALUES[j] = j < i ? var2.done(j) : 1.0F;
        }

        double d0 = Math.toRadians((double)(var2.angle() + var2.startServer() * Paint.startTime()));
        var0.safeGetUniform(var1 + "Type").setter(var2.type().ordinal());
        var0.safeGetUniform(var1 + "Count").setter(i);
        var0.safeGetUniform(var1 + "Lab").setter(var2.lab());
        var0.safeGetUniform(var1 + "Pos").setter(FLOAT_VALUES[0], FLOAT_VALUES[1], FLOAT_VALUES[2], FLOAT_VALUES[3]);
        var0.safeGetUniform(var1 + "Dir").setter((float)Math.cos(d0), (float)Math.sin(d0));
        var0.safeGetUniform(var1 + "Center").setter(var2.minX(), var2.centerY());
        var0.safeGetUniform(var1 + "Radius").setter(var2.radius());
    }
}
