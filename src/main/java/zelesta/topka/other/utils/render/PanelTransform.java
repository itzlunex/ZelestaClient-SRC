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

    private static Animations animations() {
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
        float scale = scale();
        float slideY = slideY();
        float centerX = centerX();
        float centerY = centerY();
        return new float[]{centerX + (var0 - centerX) * scale, centerY + (var1 - centerY) * scale + slideY};
    }

    public static boolean active() {
        Animations animations = animations();
        if (animations != null && animations.isEnabled() && animations.inventory.getValue()) {
            MinecraftClient client = MinecraftClient.getInstance();
            return client != null && client.world != null;
        } else {
            return false;
        }
    }

    public static float eased() {
        Animations animations = animations();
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
