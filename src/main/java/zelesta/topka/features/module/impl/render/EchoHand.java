package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.HandEffectsPipeline;

@ModuleInfo(
    name = "Echo Hand",
    desc = "Fire outline on hands",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class EchoHand extends Module {
    public final ModeSetting colorMode = new ModeSetting(this, "Color Mode", "Theme", "Rainbow", "Custom");
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final ColorSetting customColor = new ColorSetting(this, "Color", -424649473).setVisible(() -> this.colorMode.is("Custom"));
    public final NumberSetting strength = new NumberSetting(this, "Strength", 2.3F, 1.55F, 3.0F, 0.05F);
    public final NumberSetting duration = new NumberSetting(this, "Duration", 0.95F, 0.65F, 1.25F, 0.01F);
    public final NumberSetting blur = new NumberSetting(this, "Blur", 9.0F, 6.0F, 12.0F, 0.5F);
    public final NumberSetting speed = new NumberSetting(this, "Speed", 2.25F, 1.5F, 3.0F, 0.05F);
    public final NumberSetting scale = new NumberSetting(this, "Scale", 9.1F, 6.2F, 12.0F, 0.1F);
    public final NumberSetting swirl = new NumberSetting(this, "Swirl", 2.25F, 1.5F, 3.0F, 0.05F);
    public final NumberSetting density = new NumberSetting(this, "Density", 1.9F, 1.35F, 2.5F, 0.05F);
    public final NumberSetting outline = new NumberSetting(this, "Fire outline", 1.5F, 1.0F, 2.0F, 0.05F);
    public final NumberSetting outlineWidth = new NumberSetting(this, "Fire width", 6.1F, 4.2F, 8.0F, 0.1F);
    public final NumberSetting wind = new NumberSetting(this, "Wind", 2.25F, 1.5F, 3.0F, 0.05F);
    private float yaw12;
    private float pitch9;
    private long lastTime31;
    private float floatValue16;
    private float floatValue17;

    public static EchoHand get() {
        return Modules.get(EchoHand.class);
    }

    private void updateSway() {
        Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        long now = System.nanoTime();
        float f = (float)(now - this.lastTime31) / 1.0E9F;
        float yaw = camera.getYaw();
        float pitch = camera.getPitch();
        float f3 = 0.0F;
        float f4 = 0.0F;
        if (f > 0.0F && f < 0.25F) {
            f3 = Math.clamp(-MathHelper.wrapDegrees(yaw - this.yaw12) / f / 90.0F, -4.0F, 4.0F) * this.wind.getValue();
            f4 = Math.clamp((pitch - this.pitch9) / f / 90.0F, -4.0F, 4.0F) * this.wind.getValue();
        }

        float f5 = 1.0F - (float)Math.exp((double)(-Math.max(f, 0.0F) * 9.0F));
        this.floatValue16 = this.floatValue16 + (f3 - this.floatValue16) * f5;
        this.floatValue17 = this.floatValue17 + (f4 - this.floatValue17) * f5;
        this.yaw12 = yaw;
        this.pitch9 = pitch;
        this.lastTime31 = now;
    }

    public void drawPostEffect() {
        this.updateSway();
        HandEffectsPipeline.drawEcho(
            this.currentColor(),
            this.strength.getValue(),
            this.duration.getValue(),
            this.blur.getValue(),
            this.speed.getValue(),
            this.scale.getValue(),
            this.swirl.getValue(),
            this.density.getValue(),
            this.floatValue16,
            this.floatValue17,
            this.outline.getValue(),
            this.outlineWidth.getValue()
        );
    }

    private int currentColor() {
        String colorMode = this.colorMode.getValue();

        return switch (colorMode) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue()) | 0xFF000000;
            case "Custom" -> this.customColor.getValue();
            default -> GlassTheme.getVisualColor() | 0xFF000000;
        };
    }
}
