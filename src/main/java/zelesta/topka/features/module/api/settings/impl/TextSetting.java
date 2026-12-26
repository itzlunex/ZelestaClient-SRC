package zelesta.topka.features.module.api.settings.impl;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.Setting;

@Environment(EnvType.CLIENT)
public class TextSetting extends Setting<Boolean> {
    private Boolean booleanValue;

    public TextSetting(String var1, Boolean var2) {
        super(var1, var2);
        this.booleanValue = var2;
    }

    public TextSetting(Module var1, String var2, Boolean var3) {
        super(var1, var2, var3);
        this.booleanValue = var3;
    }

    public Boolean getValue() {
        if (this.booleanValue == null) {
            this.booleanValue = (Boolean)super.getValue();
        }

        return this.booleanValue && this.getVisible().get();
    }

    public static TextSetting of(String var0, Boolean var1) {
        return new TextSetting(var0, var1);
    }

    public TextSetting set(Boolean var1) {
        TextSetting textsetting = (TextSetting)super.set(var1);
        this.booleanValue = (Boolean)super.getValue() && this.getVisible().get();
        return textsetting;
    }

    public BooleanSetting onSetVisible(Runnable var1) {
        return (BooleanSetting)super.onSetVisible(var1);
    }

    public TextSetting setVisible(Supplier<Boolean> var1) {
        return (TextSetting)super.setVisible(var1);
    }

    public TextSetting onAction(Runnable var1) {
        return (TextSetting)super.onAction(() -> {
            var1.run();
            this.booleanValue = (Boolean)super.getValue() && this.getVisible().get();
        });
    }
}
