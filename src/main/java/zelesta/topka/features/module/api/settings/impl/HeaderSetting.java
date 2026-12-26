package zelesta.topka.features.module.api.settings.impl;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.Setting;

@Environment(EnvType.CLIENT)
public class HeaderSetting extends Setting<String> {
    public HeaderSetting(Module var1, String var2) {
        super(var1, var2, "");
    }

    public String getValue() {
        return (String)super.getValue();
    }

    public HeaderSetting onSetVisible(Runnable var1) {
        return (HeaderSetting)super.onSetVisible(var1);
    }

    public HeaderSetting setVisible(Supplier<Boolean> var1) {
        return (HeaderSetting)super.setVisible(var1);
    }

    public HeaderSetting onAction(Runnable var1) {
        return (HeaderSetting)super.onAction(var1);
    }
}
