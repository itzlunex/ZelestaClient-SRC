package zelesta.hud.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import zelesta.topka.other.utils.render.Unnamed_Dm;

@Environment(EnvType.CLIENT)
public final class Shapes {
    public static void circle(DrawContext var0, float var1, float var2, float var3, int var4) {
        HudDraw.fill(var0, var1 - var3, var2 - var3, var3 * 2.0F, var3 * 2.0F, Corners.round(var3), var4, var4, var4, var4, 1.0F);
    }

    public static void rect(DrawContext var0, float var1, float var2, float var3, float var4, float var5, int var6) {
        HudDraw.fill(var0, var1, var2, var3, var4, Corners.themed(var5), var6, var6, var6, var6, 1.0F);
    }

    public static void quad(DrawContext var0, float var1, float var2, float var3, float var4, int var5) {
        if (!(var3 <= var1) && !(var4 <= var2) && var5 >>> 24 != 0) {
            Unnamed_Dm.add(var0, var1, var2, var3, var4, var5);
        }
    }

    private Shapes() {
    }

    public static void shadow(DrawContext var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7) {
        HudDraw.shadow(var0, var1, var2, var3, var4, Corners.themed(var5), new Shadow(var7, var6 * 0.5F, 0.0F, 0.0F, 0.0F), 1.0F);
    }

    public static void getAffectedOutline(DrawContext var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7) {
        HudDraw.border(var0, var1, var2, var3, var4, Corners.themed(var5), var6, var7, 1.0F);
    }

    public static void gradientH(DrawContext var0, float var1, float var2, float var3, float var4, float var5, int var6, int var7) {
        HudDraw.fill(var0, var1, var2, var3, var4, Corners.themed(var5), var6, var7, var7, var6, 1.0F);
    }

    public static void gradientV(DrawContext var0, float var1, float var2, float var3, float var4, float var5, int var6, int var7) {
        HudDraw.fill(var0, var1, var2, var3, var4, Corners.themed(var5), var6, var6, var7, var7, 1.0F);
    }
}
