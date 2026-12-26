package zelesta.hud.module.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import zelesta.hud.module.Category;
import zelesta.hud.module.HudModule;
import zelesta.hud.module.setting.HudBooleanSetting;
import zelesta.hud.render.Backdrop;
import zelesta.hud.render.Corners;
import zelesta.hud.render.GlassMaterial;
import zelesta.hud.render.Gradient;
import zelesta.hud.render.HudColors;
import zelesta.hud.render.HudDraw;
import zelesta.hud.render.Paint;
import zelesta.hud.render.Shadow;
import zelesta.hud.render.gpu.ShapeBatch;

@Environment(EnvType.CLIENT)
public final class GlassTooltipsModule extends HudModule {
    private final HudBooleanSetting accentLine = this.add(new HudBooleanSetting("accent_line", true));

    public GlassTooltipsModule() {
        super("glass_tooltips", Category.VISUALS, false);
    }

    @Override
    public int icon() {
        return 58741;
    }

    public void renderBackground(DrawContext context, int var2, int var3, int var4, int var5, int var6) {
        Backdrop.handleEvents();
        context.getMatrices().pushMatrix();
        context.getMatrices().translate(0.0F, 0.0F);
        float x = (float)(var2 - 4);
        float y = (float)(var3 - 4);
        float width = (float)(var4 + 8);
        float height = (float)(var5 + 8);
        Corners corners = Corners.themed(7.0F);
        GlassMaterial glass = Paint.glass().copy();
        glass.tint = Gradient.solid(-938471402);
        glass.refraction = 4.0F;
        glass.bevel = 5.0F;
        HudDraw.shadow(context, x, y + 2.0F, width, height, corners, new Shadow(1610612736, 8.0F, 0.0F, 0.0F, 3.0F), 1.0F);
        ShapeBatch.renderPreparedDraws(context, x, y, width, height, corners, glass, 1.0F);
        if (this.accentLine.isOn()) {
            int accent = Paint.accent();
            HudDraw.border(
                context, x, y, width, height, corners, 0.8F, Gradient.linear(90.0F, HudColors.withAlpha(accent, 192), HudColors.withAlpha(Paint.accent2(), 64)), 1.0F
            );
        }

        context.getMatrices().popMatrix();
    }
}
