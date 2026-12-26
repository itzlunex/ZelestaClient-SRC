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

    public void renderBackground(DrawContext var1, int var2, int var3, int var4, int var5, int var6) {
        Backdrop.handleEvents();
        var1.getMatrices().pushMatrix();
        var1.getMatrices().translate(0.0F, 0.0F);
        float f = (float)(var2 - 4);
        float f1 = (float)(var3 - 4);
        float f2 = (float)(var4 + 8);
        float f3 = (float)(var5 + 8);
        Corners corners = Corners.themed(7.0F);
        GlassMaterial glassmaterial = Paint.glass().copy();
        glassmaterial.tint = Gradient.solid(-938471402);
        glassmaterial.refraction = 4.0F;
        glassmaterial.bevel = 5.0F;
        HudDraw.shadow(var1, f, f1 + 2.0F, f2, f3, corners, new Shadow(1610612736, 8.0F, 0.0F, 0.0F, 3.0F), 1.0F);
        ShapeBatch.renderPreparedDraws(var1, f, f1, f2, f3, corners, glassmaterial, 1.0F);
        if (this.accentLine.isOn()) {
            int i = Paint.accent();
            HudDraw.border(
                var1, f, f1, f2, f3, corners, 0.8F, Gradient.linear(90.0F, HudColors.withAlpha(i, 192), HudColors.withAlpha(Paint.accent2(), 64)), 1.0F
            );
        }

        var1.getMatrices().popMatrix();
    }
}
