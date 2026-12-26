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
    private static final int[][] INT_VALUES_3 = new int[][]{{255, 110, 40}, {25, 60, 190}, {45, 165, 65}, {135, 25, 215}, {215, 150, 75}};

    private static int clampByte(float var0) {
        return (int)Math.max(0.0F, Math.min(255.0F, var0));
    }

    private void drawVignette(float width, float height, float vignetteStr) {
        int alpha = clampByte(vignetteStr * 255.0F);
        int color = ColorUtil.getColor(0, 0, 0, alpha);
        int color2 = ColorUtil.getColor(0, 0, 0, 0);
        float width2 = width * 0.52F;
        float height2 = height * 0.52F;
        Unnamed_Ddm.Inner_fn.gradientRect(0.0F, 0.0F, width, height2, new int[]{color, color, color2, color2}, 0.0F);
        Unnamed_Ddm.Inner_fn.gradientRect(0.0F, height - height2, width, height2, new int[]{color2, color2, color, color}, 0.0F);
        Unnamed_Ddm.Inner_fn.gradientRect(0.0F, 0.0F, width2, height, new int[]{color, color2, color2, color}, 0.0F);
        Unnamed_Ddm.Inner_fn.gradientRect(width - width2, 0.0F, width2, height, new int[]{color2, color, color, color2}, 0.0F);
    }

    @Subscribe(
        priority = 500
    )
    public void onRender3D(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null) {
            float halfFramebufferWidth = (float)mc.getWindow().getFramebufferWidth() / 2.0F;
            float halfFramebufferHeight = (float)mc.getWindow().getFramebufferHeight() / 2.0F;
            String colorMode = this.colorMode.getValue();

            int i = switch (colorMode) {
                case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
                case "Custom" -> this.tintColor.getValue();
                default -> GlassTheme.getVisualColor();
            };
            int red = i >> 16 & 0xFF;
            int green = i >> 8 & 0xFF;
            int blue = i & 0xFF;
            int alpha = clampByte(this.intensity.getValue() * 255.0F);
            Unnamed_Ddm.Inner_fn.rect(0.0F, 0.0F, halfFramebufferWidth, halfFramebufferHeight, ColorUtil.getColor(red, green, blue, alpha));
            float brightness = this.brightness.getValue();
            if (brightness < -0.005F) {
                Unnamed_Ddm.Inner_fn.rect(0.0F, 0.0F, halfFramebufferWidth, halfFramebufferHeight, ColorUtil.getColor(0, 0, 0, clampByte(-brightness * 255.0F)));
            } else if (brightness > 0.005F) {
                Unnamed_Ddm.Inner_fn.rect(0.0F, 0.0F, halfFramebufferWidth, halfFramebufferHeight, ColorUtil.getColor(255, 255, 255, clampByte(brightness * 255.0F)));
            }

            if (this.vignetteOn.getValue()) {
                this.drawVignette(halfFramebufferWidth, halfFramebufferHeight, this.vignetteStr.getValue());
            }
        }
    }
}
