package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.utils.render.SaturationPipeline;

@ModuleInfo(
    name = "Saturation",
    desc = "Screen color grading",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class Saturation extends Module {
    public final NumberSetting saturation = new NumberSetting(this, "Saturation", 1.0F, 0.0F, 3.0F, 0.05F);
    public final NumberSetting brightness = new NumberSetting(this, "Brightness", 0.0F, -0.4F, 0.4F, 0.01F);
    public final NumberSetting contrast = new NumberSetting(this, "Contrast", 1.0F, 0.0F, 2.0F, 0.05F);
    public final NumberSetting redTint = new NumberSetting(this, "Red tint", 1.0F, 0.0F, 2.0F, 0.05F);
    public final NumberSetting greenTint = new NumberSetting(this, "Green tint", 1.0F, 0.0F, 2.0F, 0.05F);
    public final NumberSetting blueTint = new NumberSetting(this, "Blue tint", 1.0F, 0.0F, 2.0F, 0.05F);
    private final SaturationPipeline saturationPipeline = new SaturationPipeline();

    public static Saturation get() {
        return Modules.get(Saturation.class);
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null) {
            this.saturationPipeline
                .draw(
                    this.saturation.getValue(),
                    this.brightness.getValue(),
                    this.contrast.getValue(),
                    this.redTint.getValue(),
                    this.greenTint.getValue(),
                    this.blueTint.getValue()
                );
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.saturationPipeline.close();
    }
}
