package zelesta.topka.features.module.api.settings;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.utils.render.JumpWavesRenderer;

@Environment(EnvType.CLIENT)
public class GlassSettings {
    private static final float FLOAT_VALUE = 26.0F;
    private static final String[] TEXTS = new String[]{"Liquid Glass", "Blur", "Tint Glass", "Mirage Glass"};
    public final ModeSetting style;
    public final ModeSetting animation;
    public final NumberSetting refraction;
    public final NumberSetting blur;
    public final NumberSetting tintAmount;

    public GlassSettings(Module var1, Supplier<Boolean> var2, String var3, String... var4) {
        this.style = new ModeSetting(var1, "Glass style", TEXTS).setVisible(var2);
        this.animation = new ModeSetting(var1, var3, var4).setVisible(var2);
        this.refraction = new NumberSetting(var1, "Refraction", 1.0F, 0.0F, 3.0F, 0.1F).setVisible(var2);
        this.blur = new NumberSetting(var1, "Glass blur", 1.0F, 0.1F, 3.0F, 0.1F).setVisible(var2);
        this.tintAmount = new NumberSetting(var1, "Tint amount", 0.35F, 0.05F, 1.0F, 0.05F).setVisible(() -> this.style.is("Tint Glass"));
    }

    public JumpWavesRenderer.Look look(int var1) {
        return new JumpWavesRenderer.Look(this.style.getIndex(), this.refraction.getValue(), this.blur.getValue() * 26.0F, var1, this.tintAmount.getValue());
    }
}
