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

    public StringSetting(Module var1, String var2, String var3) {
        super(var1, var2, var3);
        this.onlyNumber = false;
        this.cachedValue = var3;
    }

    public StringSetting(Module var1, String var2, String var3, boolean var4) {
        super(var1, var2, var3);
        this.onlyNumber = var4;
        this.cachedValue = var3;
    }

    public String getValue() {
        if (this.cachedValue == null) {
            this.cachedValue = (String)super.getValue();
        }

        return this.cachedValue;
    }

    public StringSetting set(String var1) {
        StringSetting stringsetting = (StringSetting)super.set(var1);
        this.cachedValue = (String)super.getValue();
        return stringsetting;
    }

    public boolean isOnlyNumber() {
        return this.onlyNumber;
    }

    public String getCachedValue() {
        return this.cachedValue;
    }

    public StringSetting onSetVisible(Runnable var1) {
        return (StringSetting)super.onSetVisible(var1);
    }

    public StringSetting setVisible(Supplier<Boolean> var1) {
        return (StringSetting)super.setVisible(var1);
    }

    public StringSetting onAction(Runnable var1) {
        return (StringSetting)super.onAction(() -> {
            var1.run();
            this.cachedValue = (String)super.getValue();
        });
    }
}
