package zelesta.topka.other.utils.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public final class UiScale {
    private static float get = 1.0F;

    private UiScale() {
    }

    public static float size(float var0) {
        return var0 * get;
    }

    public static void reset() {
        get = 1.0F;
    }

    public static float get() {
        return get;
    }

    public static float[] of(float... var0) {
        if (identity()) {
            return var0;
        } else {
            float[] afloat = new float[var0.length];

            for (int i = 0; i < var0.length; i++) {
                afloat[i] = var0[i] * get;
            }

            return afloat;
        }
    }

    public static float of(float var0) {
        return var0 * get;
    }

    public static boolean identity() {
        return get > 0.999F && get < 1.001F;
    }

    public static void use(float var0) {
        get = Math.max(0.01F, var0) / 2.0F;
    }

    public static void useWindowScale() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        use((float)minecraftclient.getWindow().getScaleFactor());
    }
}
