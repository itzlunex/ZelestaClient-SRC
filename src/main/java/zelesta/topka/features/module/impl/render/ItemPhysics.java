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
    name = "Item Physics",
    desc = "Dropped item physics",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class ItemPhysics extends Module {
    public final ModeSetting mode = new ModeSetting(this, "Pose", "Full", "Spin 360", "Laying");
    public final NumberSetting spinSpeed = new NumberSetting(this, "Spin speed", 1.0F, 0.1F, 3.0F, 0.05F)
        .setVisible(() -> this.mode.is("Full") || this.mode.is("Spin 360"));
    public final BooleanSetting reduceSize = new BooleanSetting(this, "Reduce item size", false);
    public final NumberSetting groundScale = new NumberSetting(this, "Laying size", 0.5F, 0.1F, 1.0F, 0.05F).setVisible(this.reduceSize::getValue);

    public static ItemPhysics get() {
        return Modules.get(ItemPhysics.class);
    }

    public boolean laysOnGround() {
        return this.mode.is("Full") || this.mode.is("Laying");
    }

    public boolean spinsInAir() {
        return this.mode.is("Full") || this.mode.is("Spin 360");
    }
}
