package zelesta.topka.features.module.api.settings.impl;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.Setting;

@Environment(EnvType.CLIENT)
public class HeaderSetting extends Setting<String> {
    public HeaderSetting(Module parent, String name) {
        super(parent, name, "");
    }

    public String getValue() {
        return (String)super.getValue();
    }

    public HeaderSetting onSetVisible(Runnable onSetVisible) {
        return (HeaderSetting)super.onSetVisible(onSetVisible);
    }

    public HeaderSetting setVisible(Supplier<Boolean> visible) {
        return (HeaderSetting)super.setVisible(visible);
    }

    public HeaderSetting onAction(Runnable onAction) {
        return (HeaderSetting)super.onAction(onAction);
    }
}
