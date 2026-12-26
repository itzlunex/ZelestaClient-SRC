package zelesta.hud.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class GlassMaterial {
    public float blur = 0.8F;
    public float refraction = 7.0F;
    public float bevel = 10.0F;
    public float curve = 2.0F;
    public float magnify = 1.0F;
    public float dispersion = 0.2F;
    public float specular = 0.4F;
    public float sharpness = 5.0F;
    public int specularColor = -1;
    public float rim = 0.25F;
    public float rimWidth = 1.5F;
    public float fresnel = 0.0F;
    public float saturation = 1.25F;
    public float fs = 0.0F;
    public float contrast = 1.0F;
    public float grain = 0.0F;
    public float wobble = 0.0F;
    public float wobbleScale = 1.0F;
    public float wobbleSpeed = 1.0F;
    public float depth = 0.08F;
    public Gradient tint = Gradient.solid(-2146562542);
    public int getName = -1;
    public boolean lightFollowsMouse = false;

    public static GlassMaterial light() {
        GlassMaterial glassMaterial = new GlassMaterial();
        glassMaterial.blur = 0.85F;
        glassMaterial.refraction = 6.0F;
        glassMaterial.specular = 0.45F;
        glassMaterial.rim = 0.35F;
        glassMaterial.tint = Gradient.solid(1945301751);
        glassMaterial.getName = -14935010;
        return glassMaterial;
    }

    public static GlassMaterial clear() {
        GlassMaterial glassMaterial = new GlassMaterial();
        glassMaterial.blur = 0.05F;
        glassMaterial.refraction = 9.0F;
        glassMaterial.dispersion = 0.35F;
        glassMaterial.specular = 0.6F;
        glassMaterial.rim = 0.4F;
        glassMaterial.saturation = 1.4F;
        glassMaterial.depth = 0.05F;
        glassMaterial.tint = Gradient.solid(520093696);
        return glassMaterial;
    }

    public GlassMaterial copy() {
        GlassMaterial glassMaterial = new GlassMaterial();
        glassMaterial.blur = this.blur;
        glassMaterial.refraction = this.refraction;
        glassMaterial.bevel = this.bevel;
        glassMaterial.curve = this.curve;
        glassMaterial.magnify = this.magnify;
        glassMaterial.dispersion = this.dispersion;
        glassMaterial.specular = this.specular;
        glassMaterial.sharpness = this.sharpness;
        glassMaterial.specularColor = this.specularColor;
        glassMaterial.rim = this.rim;
        glassMaterial.rimWidth = this.rimWidth;
        glassMaterial.fresnel = this.fresnel;
        glassMaterial.saturation = this.saturation;
        glassMaterial.fs = this.fs;
        glassMaterial.contrast = this.contrast;
        glassMaterial.grain = this.grain;
        glassMaterial.wobble = this.wobble;
        glassMaterial.wobbleScale = this.wobbleScale;
        glassMaterial.wobbleSpeed = this.wobbleSpeed;
        glassMaterial.depth = this.depth;
        glassMaterial.tint = this.tint;
        glassMaterial.getName = this.getName;
        glassMaterial.lightFollowsMouse = this.lightFollowsMouse;
        return glassMaterial;
    }

    private static float lerp(float var0, float var1, float progress) {
        return var0 + (var1 - var0) * progress;
    }

    public static GlassMaterial lerp(GlassMaterial dark, GlassMaterial dark2, float progress) {
        GlassMaterial dark3 = (progress < 0.5F ? dark : dark2).copy();
        dark3.blur = lerp(dark.blur, dark2.blur, progress);
        dark3.refraction = lerp(dark.refraction, dark2.refraction, progress);
        dark3.bevel = lerp(dark.bevel, dark2.bevel, progress);
        dark3.curve = lerp(dark.curve, dark2.curve, progress);
        dark3.magnify = lerp(dark.magnify, dark2.magnify, progress);
        dark3.dispersion = lerp(dark.dispersion, dark2.dispersion, progress);
        dark3.specular = lerp(dark.specular, dark2.specular, progress);
        dark3.sharpness = lerp(dark.sharpness, dark2.sharpness, progress);
        dark3.specularColor = HudColors.lerp(dark.specularColor, dark2.specularColor, progress);
        dark3.rim = lerp(dark.rim, dark2.rim, progress);
        dark3.rimWidth = lerp(dark.rimWidth, dark2.rimWidth, progress);
        dark3.fresnel = lerp(dark.fresnel, dark2.fresnel, progress);
        dark3.saturation = lerp(dark.saturation, dark2.saturation, progress);
        dark3.fs = lerp(dark.fs, dark2.fs, progress);
        dark3.contrast = lerp(dark.contrast, dark2.contrast, progress);
        dark3.grain = lerp(dark.grain, dark2.grain, progress);
        dark3.wobble = lerp(dark.wobble, dark2.wobble, progress);
        dark3.wobbleScale = lerp(dark.wobbleScale, dark2.wobbleScale, progress);
        dark3.wobbleSpeed = lerp(dark.wobbleSpeed, dark2.wobbleSpeed, progress);
        dark3.depth = lerp(dark.depth, dark2.depth, progress);
        dark3.getName = HudColors.lerp(dark.getName, dark2.getName, progress);
        if (dark.tint.type() == Gradient.Mode_v.SOLID && dark2.tint.type() == Gradient.Mode_v.SOLID) {
            dark3.tint = Gradient.solid(HudColors.lerp(dark.tint.getColor(0), dark2.tint.getColor(0), progress));
        }

        return dark3;
    }

    public static GlassMaterial lens() {
        GlassMaterial glassMaterial = new GlassMaterial();
        glassMaterial.blur = 0.0F;
        glassMaterial.refraction = 5.0F;
        glassMaterial.bevel = 8.0F;
        glassMaterial.dispersion = 0.28F;
        glassMaterial.specular = 0.9F;
        glassMaterial.rim = 0.55F;
        glassMaterial.saturation = 1.15F;
        glassMaterial.tint = Gradient.solid(184549375);
        return glassMaterial;
    }

    public float labelBrightness() {
        return (
                (float)HudColors.getRed(this.getName) * 0.2126F
                    + (float)HudColors.getGreen(this.getName) * 0.7152F
                    + (float)HudColors.getBlue(this.getName) * 0.0722F
            )
            / 255.0F;
    }

    public static GlassMaterial dark() {
        GlassMaterial glassMaterial = new GlassMaterial();
        glassMaterial.blur = 0.8F;
        glassMaterial.refraction = 6.0F;
        glassMaterial.specular = 0.35F;
        glassMaterial.rim = 0.22F;
        glassMaterial.tint = Gradient.solid(-2146562542);
        return glassMaterial;
    }
}
