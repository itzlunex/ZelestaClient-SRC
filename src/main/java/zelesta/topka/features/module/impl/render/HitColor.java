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
    private static final int INT_VALUE = 16;
    private static final int INT_VALUE_2 = 8;
    private static NativeImageBackedTexture nativeImageBackedTexture;
    private static NativeImage nativeImage;
    private static NativeImageBackedTexture nativeImageBackedTexture2;
    private static boolean flag;
    private final ModeSetting color = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom");
    private final ColorSetting customColor = new ColorSetting(this, "Custom color", -45747).setVisible(() -> this.color.is("Custom"));
    private final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.color.is("Rainbow"));
    private final ModeSetting style = new ModeSetting(this, "Style", "Solid", "Pulse", "Fade");
    private final NumberSetting intensity = new NumberSetting(this, "Intensity", 0.8F, 0.05F, 1.0F, 0.05F);
    private final NumberSetting pulseSpeed = new NumberSetting(this, "Pulse speed", 6.0F, 1.0F, 15.0F, 0.5F).setVisible(() -> this.style.is("Pulse"));

    public static HitColor get() {
        return Modules.get(HitColor.class);
    }

    public static void onOverlayCreated(NativeImageBackedTexture var0) {
        nativeImageBackedTexture = var0;
        flag = false;
    }

    @Subscribe
    public void onRender(DisplayEvent var1) {
        if (mc.player != null && mc.world != null) {
            this.priv_hin(nativeImageBackedTexture);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_kin();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.priv_hin(nativeImageBackedTexture);
    }

    private void priv_kin() {
        NativeImageBackedTexture nativeimagebackedtexture = nativeImageBackedTexture;
        if (nativeimagebackedtexture != null && flag && nativeImageBackedTexture2 == nativeimagebackedtexture) {
            NativeImage nativeimage = nativeimagebackedtexture.getImage();
            if (nativeimage != null) {
                for (int i = 0; i < 16; i++) {
                    for (int j = 0; j < 16; j++) {
                        nativeimage.setColorArgb(j, i, nativeImage.getColorArgb(j, i));
                    }
                }

                nativeimagebackedtexture.upload();
                flag = false;
            }
        } else {
            flag = false;
        }
    }

    private void priv_hin(NativeImageBackedTexture var1) {
        if (var1 != null) {
            NativeImage nativeimage = var1.getImage();
            if (nativeimage != null) {
                if (!flag || nativeImageBackedTexture2 != var1) {
                    this.priv_din(nativeimage, var1);
                }

                int i = this.priv_qin();
                long j = System.currentTimeMillis();

                for (int k = 0; k < 8; k++) {
                    float f = this.style.is("Fade") ? 1.0F - (float)k / 7.0F * 0.7F : 1.0F;
                    float f1 = f * this.intensity.getValue() * this.priv_rin(j);

                    for (int l = 0; l < 16; l++) {
                        nativeimage.setColorArgb(l, k, ColorUtil.replAlpha(i, f1));
                    }
                }

                var1.upload();
            }
        }
    }

    private void priv_din(NativeImage var1, NativeImageBackedTexture var2) {
        nativeImage = new NativeImage(Format.RGBA, 16, 16, false);

        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                nativeImage.setColorArgb(j, i, var1.getColorArgb(j, i));
            }
        }

        nativeImageBackedTexture2 = var2;
        flag = true;
    }

    private int priv_qin() {
        String s = this.color.getValue();

        return switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> ColorUtil.getClientColor1(1);
        };
    }

    private float priv_rin(long var1) {
        if (!this.style.is("Pulse")) {
            return 1.0F;
        } else {
            float f = 1000.0F / this.pulseSpeed.getValue();
            float f1 = (float)(var1 % (long)f) / f * 2.0F;
            return 0.35F + 0.65F * (0.5F + 0.5F * (float)Math.sin((double)f1 * Math.PI));
        }
    }
}
