package zelesta.hud.module.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import zelesta.hud.hud.PieceStyle;
import zelesta.hud.module.Category;
import zelesta.hud.module.HudModule;
import zelesta.hud.render.Backdrop;
import zelesta.hud.render.CornerShape;
import zelesta.hud.render.Corners;
import zelesta.hud.render.GlassMaterial;
import zelesta.hud.render.Gradient;
import zelesta.hud.render.HudDraw;
import zelesta.hud.render.Paint;
import zelesta.hud.render.Shadow;
import zelesta.hud.render.gpu.GaussianBlur;
import zelesta.hud.render.gpu.ShapeBatch;

@Environment(EnvType.CLIENT)
public final class GlassTabModule extends HudModule {
    public void drawPanel(DrawContext context, float var2, float var3, float var4, float var5, boolean var6, boolean var7) {
        boolean isLiquidGlass = PieceStyle.isLiquidGlass();
        float f = 3.0F;
        float x = var2 - f;
        float y = var3 - (var6 ? f : 0.0F);
        float width = var4 - var2 + f * 2.0F;
        float height = var5 - var3 + (var6 ? f : 0.0F) + (var7 ? f : 0.0F);
        Corners corners = isLiquidGlass ? Corners.round(8.0F) : Corners.themed(10.0F);
        Corners corners2 = new Corners(
            var6 ? corners.topLeft() : CornerShape.NONE,
            var6 ? corners.topRight() : CornerShape.NONE,
            var7 ? corners.bottomRight() : CornerShape.NONE,
            var7 ? corners.bottomLeft() : CornerShape.NONE
        );
        if (isLiquidGlass) {
            float f5 = var6 ? 0.0F : 1.0F;
            GaussianBlur.request(context, x, y - f5, width, height + f5, corners2);
        } else {
            Backdrop.handleEvents();
            GlassMaterial glass = Paint.glass().copy();
            glass.tint = Gradient.solid(-1609560044);
            if (var6) {
                HudDraw.shadow(context, x, y + 2.0F, width, height, corners2, new Shadow(1073741824, 8.0F, 0.0F, 0.0F, 2.0F), 1.0F);
            }

            ShapeBatch.renderPreparedDraws(context, x, y, width, height, corners2, glass, 1.0F);
        }
    }

    public GlassTabModule() {
        super("glass_tab", Category.HUD, false);
    }

    @Override
    public int icon() {
        return 57764;
    }
}
