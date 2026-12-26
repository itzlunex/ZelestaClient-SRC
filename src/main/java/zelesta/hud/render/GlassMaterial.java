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
        GlassMaterial glassmaterial = new GlassMaterial();
        glassmaterial.blur = 0.85F;
        glassmaterial.refraction = 6.0F;
        glassmaterial.specular = 0.45F;
        glassmaterial.rim = 0.35F;
        glassmaterial.tint = Gradient.solid(1945301751);
        glassmaterial.getName = -14935010;
        return glassmaterial;
    }

    public static GlassMaterial clear() {
        GlassMaterial glassmaterial = new GlassMaterial();
        glassmaterial.blur = 0.05F;
        glassmaterial.refraction = 9.0F;
        glassmaterial.dispersion = 0.35F;
        glassmaterial.specular = 0.6F;
        glassmaterial.rim = 0.4F;
        glassmaterial.saturation = 1.4F;
        glassmaterial.depth = 0.05F;
        glassmaterial.tint = Gradient.solid(520093696);
        return glassmaterial;
    }

    public GlassMaterial copy() {
        GlassMaterial glassmaterial = new GlassMaterial();
        glassmaterial.blur = this.blur;
        glassmaterial.refraction = this.refraction;
        glassmaterial.bevel = this.bevel;
        glassmaterial.curve = this.curve;
        glassmaterial.magnify = this.magnify;
        glassmaterial.dispersion = this.dispersion;
        glassmaterial.specular = this.specular;
        glassmaterial.sharpness = this.sharpness;
        glassmaterial.specularColor = this.specularColor;
        glassmaterial.rim = this.rim;
        glassmaterial.rimWidth = this.rimWidth;
        glassmaterial.fresnel = this.fresnel;
        glassmaterial.saturation = this.saturation;
        glassmaterial.fs = this.fs;
        glassmaterial.contrast = this.contrast;
        glassmaterial.grain = this.grain;
        glassmaterial.wobble = this.wobble;
        glassmaterial.wobbleScale = this.wobbleScale;
        glassmaterial.wobbleSpeed = this.wobbleSpeed;
        glassmaterial.depth = this.depth;
        glassmaterial.tint = this.tint;
        glassmaterial.getName = this.getName;
        glassmaterial.lightFollowsMouse = this.lightFollowsMouse;
        return glassmaterial;
    }

    private static float priv_abc(float var0, float var1, float var2) {
        return var0 + (var1 - var0) * var2;
    }

    public static GlassMaterial lerp(GlassMaterial var0, GlassMaterial var1, float var2) {
        GlassMaterial glassmaterial = (var2 < 0.5F ? var0 : var1).copy();
        glassmaterial.blur = priv_abc(var0.blur, var1.blur, var2);
        glassmaterial.refraction = priv_abc(var0.refraction, var1.refraction, var2);
        glassmaterial.bevel = priv_abc(var0.bevel, var1.bevel, var2);
        glassmaterial.curve = priv_abc(var0.curve, var1.curve, var2);
        glassmaterial.magnify = priv_abc(var0.magnify, var1.magnify, var2);
        glassmaterial.dispersion = priv_abc(var0.dispersion, var1.dispersion, var2);
        glassmaterial.specular = priv_abc(var0.specular, var1.specular, var2);
        glassmaterial.sharpness = priv_abc(var0.sharpness, var1.sharpness, var2);
        glassmaterial.specularColor = HudColors.lerp(var0.specularColor, var1.specularColor, var2);
        glassmaterial.rim = priv_abc(var0.rim, var1.rim, var2);
        glassmaterial.rimWidth = priv_abc(var0.rimWidth, var1.rimWidth, var2);
        glassmaterial.fresnel = priv_abc(var0.fresnel, var1.fresnel, var2);
        glassmaterial.saturation = priv_abc(var0.saturation, var1.saturation, var2);
        glassmaterial.fs = priv_abc(var0.fs, var1.fs, var2);
        glassmaterial.contrast = priv_abc(var0.contrast, var1.contrast, var2);
        glassmaterial.grain = priv_abc(var0.grain, var1.grain, var2);
        glassmaterial.wobble = priv_abc(var0.wobble, var1.wobble, var2);
        glassmaterial.wobbleScale = priv_abc(var0.wobbleScale, var1.wobbleScale, var2);
        glassmaterial.wobbleSpeed = priv_abc(var0.wobbleSpeed, var1.wobbleSpeed, var2);
        glassmaterial.depth = priv_abc(var0.depth, var1.depth, var2);
        glassmaterial.getName = HudColors.lerp(var0.getName, var1.getName, var2);
        if (var0.tint.type() == Gradient.Mode_v.SOLID && var1.tint.type() == Gradient.Mode_v.SOLID) {
            glassmaterial.tint = Gradient.solid(HudColors.lerp(var0.tint.getColor(0), var1.tint.getColor(0), var2));
        }

        return glassmaterial;
    }

    public static GlassMaterial lens() {
        GlassMaterial glassmaterial = new GlassMaterial();
        glassmaterial.blur = 0.0F;
        glassmaterial.refraction = 5.0F;
        glassmaterial.bevel = 8.0F;
        glassmaterial.dispersion = 0.28F;
        glassmaterial.specular = 0.9F;
        glassmaterial.rim = 0.55F;
        glassmaterial.saturation = 1.15F;
        glassmaterial.tint = Gradient.solid(184549375);
        return glassmaterial;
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
        GlassMaterial glassmaterial = new GlassMaterial();
        glassmaterial.blur = 0.8F;
        glassmaterial.refraction = 6.0F;
        glassmaterial.specular = 0.35F;
        glassmaterial.rim = 0.22F;
        glassmaterial.tint = Gradient.solid(-2146562542);
        return glassmaterial;
    }
}
