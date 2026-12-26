package zelesta.hud.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import zelesta.topka.other.utils.render.Unnamed_Dm;

@Environment(EnvType.CLIENT)
public final class Shapes {
    public static void circle(DrawContext context, float var1, float var2, float radius, int var4) {
        HudDraw.fill(context, var1 - radius, var2 - radius, radius * 2.0F, radius * 2.0F, Corners.round(radius), var4, var4, var4, var4, 1.0F);
    }

    public static void rect(DrawContext context, float x, float y, float width, float height, float boxR, int var6) {
        HudDraw.fill(context, x, y, width, height, Corners.themed(boxR), var6, var6, var6, var6, 1.0F);
    }

    public static void quad(DrawContext penalizedPathLength, float x0, float y0, float x1, float y1, int getColor) {
        if (!(x1 <= x0) && !(y1 <= y0) && getColor >>> 24 != 0) {
            Unnamed_Dm.add(penalizedPathLength, x0, y0, x1, y1, getColor);
        }
    }

    private Shapes() {
    }

    public static void shadow(DrawContext context, float x, float y, float width, float height, float boxR, float var6, int getColor) {
        HudDraw.shadow(context, x, y, width, height, Corners.themed(boxR), new Shadow(getColor, var6 * 0.5F, 0.0F, 0.0F, 0.0F), 1.0F);
    }

    public static void getAffectedOutline(DrawContext context, float x, float y, float width, float height, float boxR, float thickness, int color) {
        HudDraw.border(context, x, y, width, height, Corners.themed(boxR), thickness, color, 1.0F);
    }

    public static void gradientH(DrawContext context, float x, float y, float width, float height, float boxR, int color4, int color3) {
        HudDraw.fill(context, x, y, width, height, Corners.themed(boxR), color4, color3, color3, color4, 1.0F);
    }

    public static void gradientV(DrawContext context, float x, float y, float width, float height, float boxR, int color2, int color4) {
        HudDraw.fill(context, x, y, width, height, Corners.themed(boxR), color2, color2, color4, color4, 1.0F);
    }
}
