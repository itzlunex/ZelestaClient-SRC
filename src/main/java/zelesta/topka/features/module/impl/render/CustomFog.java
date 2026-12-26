package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.Camera;
import net.minecraft.block.enums.CameraSubmersionType;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.FogPostPipeline;

@ModuleInfo(
    name = "Custom Fog",
    desc = "Custom world fog",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class CustomFog extends Module {
    public final ModeSetting style = new ModeSetting(this, "Style", "Haze", "Blur", "Liquid").alias("Solid", "Haze");
    public final NumberSetting startDistance = new NumberSetting(this, "Start distance", 10.0F, 0.0F, 100.0F, 1.0F);
    public final NumberSetting distance = new NumberSetting(this, "Distance", 75.0F, 5.0F, 300.0F, 1.0F);
    public final NumberSetting blurStrength = new NumberSetting(this, "Blur strength", 8.0F, 1.0F, 20.0F, 1.0F).setVisible(this::post);
    public final NumberSetting tint = new NumberSetting(this, "Tint", 0.2F, 0.0F, 1.0F, 0.05F).setVisible(this::post);
    public final NumberSetting refraction = new NumberSetting(this, "Refraction", 1.0F, 0.0F, 3.0F, 0.05F).setVisible(this::liquid);
    public final NumberSetting liquidScale = new NumberSetting(this, "Liquid scale", 1.0F, 0.3F, 3.0F, 0.05F).setVisible(this::liquid);
    public final NumberSetting liquidFlow = new NumberSetting(this, "Liquid flow", 1.0F, 0.0F, 4.0F, 0.1F).setVisible(this::liquid);
    public final NumberSetting shine = new NumberSetting(this, "Shine", 0.6F, 0.0F, 2.0F, 0.05F).setVisible(this::liquid);
    public final BooleanSetting affectSky = new BooleanSetting(this, "Affect Sky", true);
    public final NumberSetting skyFog = new NumberSetting(this, "Sky fog", 0.5F, 0.0F, 1.0F, 0.05F).setVisible(this.affectSky::getValue);
    public final BooleanSetting followDaylight = new BooleanSetting(this, "Follow daylight", false);
    public final ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom");
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final ColorSetting fogColor = new ColorSetting(this, "Fog color", -8351489).setVisible(() -> this.colorMode.is("Custom"));
    public final ColorSetting fogColor2 = new ColorSetting(this, "Fog color 2", -4664065).setVisible(() -> this.colorMode.is("Custom") && this.liquid());
    private static final long LAST_TIME = System.currentTimeMillis();
    private final FogPostPipeline fogPostPipeline = new FogPostPipeline();
    private final float[] floatValues3 = new float[44];
    private final Matrix4f matrix4f = new Matrix4f();
    private final Vector4f lastFogColor = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private float floatValue15 = 1.0F;

    public float domeZenith() {
        return 0.55F + 0.4F * this.skyFog.getValue();
    }

    public static CustomFog get() {
        return Modules.get(CustomFog.class);
    }

    public boolean post() {
        return !this.haze();
    }

    public Vector4f applyToVanilla(Vector4f vector4f) {
        int resolvedFogColor = this.getResolvedFogColor();
        float f = 0.299F * vector4f.x + 0.587F * vector4f.y + 0.114F * vector4f.z;
        this.floatValue15 = Math.max(0.08F, Math.min(1.0F, f / 0.6F));
        float f1 = this.followDaylight.getValue() ? this.floatValue15 : 1.0F;
        this.lastFogColor.set((float)(resolvedFogColor >> 16 & 0xFF) / 255.0F * f1, (float)(resolvedFogColor >> 8 & 0xFF) / 255.0F * f1, (float)(resolvedFogColor & 0xFF) / 255.0F * f1, vector4f.w);
        return new Vector4f(this.lastFogColor);
    }

    public boolean overridesColor() {
        return this.paintsVanilla();
    }

    public Vector4f lastFogColor() {
        return this.lastFogColor;
    }

    public boolean liquid() {
        return this.style.is("Liquid");
    }

    public boolean haze() {
        return this.style.is("Haze");
    }

    public float fogStart(float distance, float distance2) {
        return Math.min(this.startDistance.getValue(), distance2 - 1.0F) * (distance / distance2);
    }

    public float skyEnd(float distance) {
        return distance * (float)Math.pow(4.0, 1.0 - 2.0 * (double)this.skyFog.getValue().floatValue());
    }

    private float daylightFactor() {
        double d0 = (double)(mc.world.getTimeOfDay() % 24000L) / 24000.0 * Math.PI * 2.0;
        return (float)Math.clamp(0.55 + 0.45 * Math.sin(d0), 0.12, 1.0);
    }

    private int currentColor() {
        String colorMode = this.colorMode.getValue();

        return switch (colorMode) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue(), 1500L);
            case "Custom" -> this.fogColor2.getValue();
            default -> ColorUtil.interpolateColor(GlassTheme.getVisualColor(), -1, 0.45F);
        };
    }

    private void storeColor(int var1, int resolvedFogColor, float daylightFactor) {
        this.floatValues3[var1] = (float)(resolvedFogColor >> 16 & 0xFF) / 255.0F * daylightFactor;
        this.floatValues3[var1 + 1] = (float)(resolvedFogColor >> 8 & 0xFF) / 255.0F * daylightFactor;
        this.floatValues3[var1 + 2] = (float)(resolvedFogColor & 0xFF) / 255.0F * daylightFactor;
    }

    public int getResolvedFogColor() {
        String colorMode = this.colorMode.getValue();

        return switch (colorMode) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.fogColor.getValue();
            default -> GlassTheme.getVisualColor();
        };
    }

    @Subscribe
    public void onRender3D(RenderEvent renderEvent) {
        if (this.post() && mc.world != null && mc.getFramebuffer() != null) {
            Camera camera = mc.gameRenderer.getCamera();
            if (camera.getSubmersionType() == CameraSubmersionType.NONE) {
                Framebuffer framebuffer = mc.getFramebuffer();
                Matrix4f projectionMatrix = renderEvent.getProjectionMatrix();
                this.matrix4f.rotation(camera.getRotation()).get(this.floatValues3);
                float daylightFactor = this.followDaylight.getValue() ? this.daylightFactor() : 1.0F;
                float f1 = Math.max(192.0F, (float)((Integer)mc.options.getViewDistance().getValue() + 1) * 16.0F);
                float f2 = Math.min(this.startDistance.getValue(), this.distance.getValue() - 1.0F);
                this.floatValues3[16] = (float)framebuffer.textureWidth;
                this.floatValues3[17] = (float)framebuffer.textureHeight;
                this.floatValues3[18] = (float)((System.currentTimeMillis() - LAST_TIME) % 3600000L) / 1000.0F;
                this.floatValues3[19] = this.liquid() ? 1.0F : 0.0F;
                this.floatValues3[20] = 1.0F / projectionMatrix.m00();
                this.floatValues3[21] = 1.0F / projectionMatrix.m11();
                this.floatValues3[22] = projectionMatrix.m22();
                this.floatValues3[23] = projectionMatrix.m32();
                this.floatValues3[24] = Math.max(0.0F, f2);
                this.floatValues3[25] = Math.max(f2 + 1.0F, this.distance.getValue());
                this.floatValues3[26] = 0.0F;
                this.floatValues3[27] = f1;
                this.floatValues3[28] = this.affectSky.getValue() ? this.skyFog.getValue() : 0.0F;
                this.floatValues3[29] = this.tint.getValue();
                this.floatValues3[30] = this.refraction.getValue();
                this.floatValues3[31] = this.shine.getValue();
                this.storeColor(32, this.getResolvedFogColor(), daylightFactor);
                this.floatValues3[35] = this.liquidFlow.getValue();
                this.storeColor(36, this.currentColor(), daylightFactor);
                this.floatValues3[39] = this.liquidScale.getValue();
                this.floatValues3[40] = 0.35F;
                this.floatValues3[41] = 0.55F;
                this.fogPostPipeline.apply(framebuffer, this.floatValues3, this.blurStrength.getValue());
            }
        }
    }

    public boolean paintsVanilla() {
        return this.isEnabled() && this.haze();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.fogPostPipeline.reset();
    }
}
