package zelesta.topka.other.utils.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.client.gui.DrawContext;

@Environment(EnvType.CLIENT)
public final class Unnamed_Dj {
    public static float selection = -1.0F;

    private Unnamed_Dj() {
    }

    public static void render(DrawContext penalizedPathLength, ItemStack empty, int var2, int var3, float getAlpha) {
        float selection2 = selection;
        selection = Math.clamp(getAlpha, 0.0F, 1.0F);

        try {
            penalizedPathLength.drawItem(empty, var2, var3);
        } finally {
            selection = selection2;
        }
    }

    public static int blitColor(float var0) {
        int i = Math.round(Math.clamp(var0, 0.0F, 1.0F) * 255.0F);
        return i << 24 | i << 16 | i << 8 | i;
    }

    @Environment(EnvType.CLIENT)
    public interface Callback_az {
        float minee$alpha();
    }
}
