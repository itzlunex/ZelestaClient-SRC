package zelesta.topka.other.utils.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import zelesta.engine.Client;
import zelesta.topka.features.module.impl.render.Animations;

@Environment(EnvType.CLIENT)
public final class PanelTransform {
    public static final float SCALE_MIN = 0.9F;
    public static final float SLIDE_OFFSET = 24.0F;
    private static float floatValue = -1.0F;
    private static float floatValue2 = -1.0F;

    private static Animations priv_qqy() {
        return Client.get() != null ? Client.get().moduleManager().get(Animations.class) : null;
    }

    public static float centerX() {
        return floatValue >= 0.0F ? floatValue : (float)MinecraftClient.getInstance().getWindow().getScaledWidth() / 2.0F;
    }

    public static float centerY() {
        return floatValue2 >= 0.0F ? floatValue2 : (float)MinecraftClient.getInstance().getWindow().getScaledHeight() / 2.0F;
    }

    private PanelTransform() {
    }

    public static float scale() {
        return 0.9F + 0.100000024F * eased();
    }

    public static float[] transform(float var0, float var1) {
        float f = scale();
        float f1 = slideY();
        float f2 = centerX();
        float f3 = centerY();
        return new float[]{f2 + (var0 - f2) * f, f3 + (var1 - f3) * f + f1};
    }

    public static boolean active() {
        Animations animations = priv_qqy();
        if (animations != null && animations.isEnabled() && animations.inventory.getValue()) {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            return minecraftclient != null && minecraftclient.world != null;
        } else {
            return false;
        }
    }

    public static float eased() {
        Animations animations = priv_qqy();
        return animations != null ? animations.inventory() : 0.0F;
    }

    public static float slideY() {
        return (1.0F - eased()) * 24.0F;
    }

    public static void setCenter(float var0, float var1) {
        floatValue = var0;
        floatValue2 = var1;
    }
}
