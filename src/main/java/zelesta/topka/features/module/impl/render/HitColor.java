package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.NativeImage.Format;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "Hit Color",
    desc = "Custom hurt flash color",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class HitColor extends Module {
    private static final int INT_VALUE_126 = 16;
    private static final int INT_VALUE_127 = 8;
    private static NativeImageBackedTexture texture;
    private static NativeImage nativeImage;
    private static NativeImageBackedTexture texture2;
    private static boolean flag131;
    private final ModeSetting color = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom");
    private final ColorSetting customColor = new ColorSetting(this, "Custom color", -45747).setVisible(() -> this.color.is("Custom"));
    private final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.color.is("Rainbow"));
    private final ModeSetting style = new ModeSetting(this, "Style", "Solid", "Pulse", "Fade");
    private final NumberSetting intensity = new NumberSetting(this, "Intensity", 0.8F, 0.05F, 1.0F, 0.05F);
    private final NumberSetting pulseSpeed = new NumberSetting(this, "Pulse speed", 6.0F, 1.0F, 15.0F, 0.5F).setVisible(() -> this.style.is("Pulse"));

    public static HitColor get() {
        return Modules.get(HitColor.class);
    }

    public static void onOverlayCreated(NativeImageBackedTexture texture2) {
        texture = texture2;
        flag131 = false;
    }

    @Subscribe
    public void onRender(DisplayEvent displayEvent) {
        if (mc.player != null && mc.world != null) {
            this.updateOverlay(texture);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.restoreOverlay();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.updateOverlay(texture);
    }

    private void restoreOverlay() {
        NativeImageBackedTexture texture3 = texture;
        if (texture3 != null && flag131 && texture2 == texture3) {
            NativeImage image = texture3.getImage();
            if (image != null) {
                for (int i = 0; i < 16; i++) {
                    for (int j = 0; j < 16; j++) {
                        image.setColorArgb(j, i, nativeImage.getColorArgb(j, i));
                    }
                }

                texture3.upload();
                flag131 = false;
            }
        } else {
            flag131 = false;
        }
    }

    private void updateOverlay(NativeImageBackedTexture texture) {
        if (texture != null) {
            NativeImage image = texture.getImage();
            if (image != null) {
                if (!flag131 || texture2 != texture) {
                    this.saveOriginal(image, texture);
                }

                int currentColor = this.currentColor();
                long now = System.currentTimeMillis();

                for (int k = 0; k < 8; k++) {
                    float f = this.style.is("Fade") ? 1.0F - (float)k / 7.0F * 0.7F : 1.0F;
                    float alpha = f * this.intensity.getValue() * this.pulseFactor(now);

                    for (int l = 0; l < 16; l++) {
                        image.setColorArgb(l, k, ColorUtil.replAlpha(currentColor, alpha));
                    }
                }

                texture.upload();
            }
        }
    }

    private void saveOriginal(NativeImage image, NativeImageBackedTexture texture) {
        nativeImage = new NativeImage(Format.RGBA, 16, 16, false);

        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                nativeImage.setColorArgb(j, i, image.getColorArgb(j, i));
            }
        }

        texture2 = texture;
        flag131 = true;
    }

    private int currentColor() {
        String color = this.color.getValue();

        return switch (color) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> ColorUtil.getClientColor1(1);
        };
    }

    private float pulseFactor(long now) {
        if (!this.style.is("Pulse")) {
            return 1.0F;
        } else {
            float f = 1000.0F / this.pulseSpeed.getValue();
            float f1 = (float)(now % (long)f) / f * 2.0F;
            return 0.35F + 0.65F * (0.5F + 0.5F * (float)Math.sin((double)f1 * Math.PI));
        }
    }
}
