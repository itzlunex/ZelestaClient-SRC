package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;

@ModuleInfo(
    name = "Aspect Ratio",
    desc = "Game view aspect ratio",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class AspectRatio extends Module {
    public final BooleanSetting usePreset = new BooleanSetting(this, "Use preset", false);
    public final ModeSetting preset = new ModeSetting(this, "Preset", "16:9", "16:10", "5:4", "4:3", "21:9").setVisible(this.usePreset::getValue);
    public final NumberSetting factor = new NumberSetting(this, "Factor", 1.0F, 0.5F, 3.0F, 0.01F).setVisible(() -> !this.usePreset.getValue());

    public static AspectRatio get() {
        return Modules.get(AspectRatio.class);
    }

    public float getRatio() {
        if (this.usePreset.getValue()) {
            String preset = this.preset.getValue();

            return switch (preset) {
                case "16:10" -> 1.6F;
                case "5:4" -> 1.25F;
                case "4:3" -> 1.3333334F;
                case "21:9" -> 2.3333333F;
                default -> 1.7777778F;
            };
        } else {
            return this.factor.getValue();
        }
    }
}
