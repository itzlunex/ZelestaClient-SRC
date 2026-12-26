package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;

@ModuleInfo(
    name = "BabyMod",
    desc = "Tiny player models",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class BabyMod extends Module {
    public final BooleanSetting self = new BooleanSetting(this, "On self", true);
    public final BooleanSetting players = new BooleanSetting(this, "On players", false);
    public final NumberSetting scale = new NumberSetting(this, "Scale", 1.0F, 0.1F, 2.0F, 0.05F);

    public static BabyMod get() {
        return Modules.get(BabyMod.class);
    }

    public static float scaleFor(boolean var0) {
        BabyMod babymod = get();
        boolean flag = babymod != null && babymod.isEnabled() && (var0 ? babymod.self.getValue() : babymod.players.getValue());
        return flag ? babymod.getScale() : 1.0F;
    }

    public float getScale() {
        return this.scale.getValue();
    }
}
