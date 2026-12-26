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

    public static void render(DrawContext var0, ItemStack var1, int var2, int var3, float var4) {
        float f = selection;
        selection = Math.clamp(var4, 0.0F, 1.0F);

        try {
            var0.drawItem(var1, var2, var3);
        } finally {
            selection = f;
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
