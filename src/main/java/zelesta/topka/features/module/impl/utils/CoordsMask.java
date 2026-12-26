package zelesta.topka.features.module.impl.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TextEvent;

@ModuleInfo(
    name = "Coords Mask",
    category = Category.OTHER,
    desc = "Hides F3 coordinates"
)
@Environment(EnvType.CLIENT)
public class CoordsMask extends Module {
    public final BooleanSetting targeted = new BooleanSetting(this, "Hide targeted info", true);

    public static CoordsMask get() {
        return Modules.get(CoordsMask.class);
    }

    @Subscribe
    public void onText(TextEvent var1) {
        String s = var1.getText();
        if (s != null) {
            if (!s.startsWith("XYZ:")) {
                if (!s.startsWith("Block:")) {
                    if (!s.startsWith("Chunk:")) {
                        if (this.targeted.getValue() && s.startsWith("Targeted Block:")) {
                            var1.setText("Targeted Block: ***, ***, ***");
                        } else if (this.targeted.getValue() && s.startsWith("Targeted Fluid:")) {
                            var1.setText("Targeted Fluid: ***, ***, ***");
                        }
                    } else {
                        var1.setText("Chunk: *** *** ***");
                    }
                } else {
                    var1.setText("Block: *** *** ***");
                }
            } else {
                var1.setText("XYZ: *** / *** / ***");
            }
        }
    }
}
