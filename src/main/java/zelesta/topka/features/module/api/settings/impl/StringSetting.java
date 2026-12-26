package zelesta.topka.features.module.api.settings.impl;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.Setting;

@Environment(EnvType.CLIENT)
public class StringSetting extends Setting<String> {
    private final boolean onlyNumber;
    private String cachedValue;

    public StringSetting(Module parent, String name, String cachedValue) {
        super(parent, name, cachedValue);
        this.onlyNumber = false;
        this.cachedValue = cachedValue;
    }

    public StringSetting(Module parent, String name, String cachedValue, boolean onlyNumber) {
        super(parent, name, cachedValue);
        this.onlyNumber = onlyNumber;
        this.cachedValue = cachedValue;
    }

    public String getValue() {
        if (this.cachedValue == null) {
            this.cachedValue = (String)super.getValue();
        }

        return this.cachedValue;
    }

    public StringSetting set(String text) {
        StringSetting stringSetting = (StringSetting)super.set(text);
        this.cachedValue = (String)super.getValue();
        return stringSetting;
    }

    public boolean isOnlyNumber() {
        return this.onlyNumber;
    }

    public String getCachedValue() {
        return this.cachedValue;
    }

    public StringSetting onSetVisible(Runnable onSetVisible) {
        return (StringSetting)super.onSetVisible(onSetVisible);
    }

    public StringSetting setVisible(Supplier<Boolean> visible) {
        return (StringSetting)super.setVisible(visible);
    }

    public StringSetting onAction(Runnable onAction) {
        return (StringSetting)super.onAction(() -> {
            onAction.run();
            this.cachedValue = (String)super.getValue();
        });
    }
}
