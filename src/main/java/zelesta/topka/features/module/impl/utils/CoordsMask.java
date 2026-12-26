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
    public void onText(TextEvent textEvent) {
        String text = textEvent.getText();
        if (text != null) {
            if (!text.startsWith("XYZ:")) {
                if (!text.startsWith("Block:")) {
                    if (!text.startsWith("Chunk:")) {
                        if (this.targeted.getValue() && text.startsWith("Targeted Block:")) {
                            textEvent.setText("Targeted Block: ***, ***, ***");
                        } else if (this.targeted.getValue() && text.startsWith("Targeted Fluid:")) {
                            textEvent.setText("Targeted Fluid: ***, ***, ***");
                        }
                    } else {
                        textEvent.setText("Chunk: *** *** ***");
                    }
                } else {
                    textEvent.setText("Block: *** *** ***");
                }
            } else {
                textEvent.setText("XYZ: *** / *** / ***");
            }
        }
    }
}
