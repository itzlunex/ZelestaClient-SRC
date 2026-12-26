package zelesta.topka.features.module.impl.render;

import java.awt.Color;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Unnamed_Ddm;

@ModuleInfo(
    name = "Color Grade",
    desc = "World color grading (does not affect hands)",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class ColorGrade extends Module {
    public ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom");
    public NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public ColorSetting tintColor = new ColorSetting(this, "Color", new Color(80, 130, 255).getRGB()).setVisible(() -> this.colorMode.is("Custom"));
    public NumberSetting intensity = new NumberSetting(this, "Tint strength", 0.25F, 0.02F, 0.7F, 0.01F);
    public NumberSetting brightness = new NumberSetting(this, "Brightness", 0.0F, -0.4F, 0.4F, 0.01F);
    public BooleanSetting vignetteOn = new BooleanSetting(this, "Vignette", false);
    public NumberSetting vignetteStr = new NumberSetting(this, "Vignette strength", 0.45F, 0.1F, 0.85F, 0.05F).setVisible(() -> this.vignetteOn.getValue());
    private static final int[][] INT_VALUES = new int[][]{{255, 110, 40}, {25, 60, 190}, {45, 165, 65}, {135, 25, 215}, {215, 150, 75}};

    private static int priv_thp(float var0) {
        return (int)Math.max(0.0F, Math.min(255.0F, var0));
    }

    private void priv_bhp(float var1, float var2, float var3) {
        int i = priv_thp(var3 * 255.0F);
        int j = ColorUtil.getColor(0, 0, 0, i);
        int k = ColorUtil.getColor(0, 0, 0, 0);
        float f = var1 * 0.52F;
        float f1 = var2 * 0.52F;
        Unnamed_Ddm.Inner_fn.gradientRect(0.0F, 0.0F, var1, f1, new int[]{j, j, k, k}, 0.0F);
        Unnamed_Ddm.Inner_fn.gradientRect(0.0F, var2 - f1, var1, f1, new int[]{k, k, j, j}, 0.0F);
        Unnamed_Ddm.Inner_fn.gradientRect(0.0F, 0.0F, f, var2, new int[]{j, k, k, j}, 0.0F);
        Unnamed_Ddm.Inner_fn.gradientRect(var1 - f, 0.0F, f, var2, new int[]{k, j, j, k}, 0.0F);
    }

    @Subscribe(
        priority = 500
    )
    public void onRender3D(RenderEvent var1) {
        if (mc.player != null && mc.world != null) {
            float f = (float)mc.getWindow().getFramebufferWidth() / 2.0F;
            float f1 = (float)mc.getWindow().getFramebufferHeight() / 2.0F;
            String s = this.colorMode.getValue();

            int i = switch (s) {
                case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
                case "Custom" -> this.tintColor.getValue();
                default -> GlassTheme.getVisualColor();
            };
            int l = i >> 16 & 0xFF;
            int i1 = i >> 8 & 0xFF;
            int j = i & 0xFF;
            int k = priv_thp(this.intensity.getValue() * 255.0F);
            Unnamed_Ddm.Inner_fn.rect(0.0F, 0.0F, f, f1, ColorUtil.getColor(l, i1, j, k));
            float f2 = this.brightness.getValue();
            if (f2 < -0.005F) {
                Unnamed_Ddm.Inner_fn.rect(0.0F, 0.0F, f, f1, ColorUtil.getColor(0, 0, 0, priv_thp(-f2 * 255.0F)));
            } else if (f2 > 0.005F) {
                Unnamed_Ddm.Inner_fn.rect(0.0F, 0.0F, f, f1, ColorUtil.getColor(255, 255, 255, priv_thp(f2 * 255.0F)));
            }

            if (this.vignetteOn.getValue()) {
                this.priv_bhp(f, f1, this.vignetteStr.getValue());
            }
        }
    }
}
