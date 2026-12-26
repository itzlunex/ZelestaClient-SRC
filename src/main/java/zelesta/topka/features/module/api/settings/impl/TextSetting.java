package zelesta.topka.features.module.api.settings.impl;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.Setting;

@Environment(EnvType.CLIENT)
public class TextSetting extends Setting<Boolean> {
    private Boolean red5;

    public TextSetting(String name, Boolean cachedValue) {
        super(name, cachedValue);
        this.red5 = cachedValue;
    }

    public TextSetting(Module parent, String name, Boolean cachedValue) {
        super(parent, name, cachedValue);
        this.red5 = cachedValue;
    }

    public Boolean getValue() {
        if (this.red5 == null) {
            this.red5 = (Boolean)super.getValue();
        }

        return this.red5 && this.getVisible().get();
    }

    public static TextSetting of(String name, Boolean red) {
        return new TextSetting(name, red);
    }

    public TextSetting set(Boolean var1) {
        TextSetting textSetting = (TextSetting)super.set(var1);
        this.red5 = (Boolean)super.getValue() && this.getVisible().get();
        return textSetting;
    }

    public BooleanSetting onSetVisible(Runnable onSetVisible) {
        return (BooleanSetting)super.onSetVisible(onSetVisible);
    }

    public TextSetting setVisible(Supplier<Boolean> visible) {
        return (TextSetting)super.setVisible(visible);
    }

    public TextSetting onAction(Runnable onAction) {
        return (TextSetting)super.onAction(() -> {
            onAction.run();
            this.red5 = (Boolean)super.getValue() && this.getVisible().get();
        });
    }
}
