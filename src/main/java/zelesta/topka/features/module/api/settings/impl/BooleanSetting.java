package zelesta.topka.features.module.api.settings.impl;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.Setting;
import zelesta.topka.other.utils.animation.Animation;
import zelesta.topka.other.utils.animation.DecelerateAnimation;

@Environment(EnvType.CLIENT)
public class BooleanSetting extends Setting<Boolean> {
    private Boolean booleanValue;
    public Animation animation = new DecelerateAnimation(300, 1.0);
    public Animation animation2 = new DecelerateAnimation(300, 1.0);
    public Animation animation3 = new DecelerateAnimation(300, 1.0);

    public BooleanSetting(String var1, Boolean var2) {
        super(var1, var2);
        this.booleanValue = var2;
    }

    public BooleanSetting(Module var1, String var2, Boolean var3) {
        super(var1, var2, var3);
        this.booleanValue = var3;
    }

    public Boolean getValue() {
        if (this.booleanValue == null) {
            this.booleanValue = (Boolean)super.getValue();
        }

        return this.booleanValue && this.getVisible().get();
    }

    public static BooleanSetting of(String var0, Boolean var1) {
        return new BooleanSetting(var0, var1);
    }

    public BooleanSetting set(Boolean var1) {
        this.booleanValue = var1;
        return (BooleanSetting)super.set(var1);
    }

    public boolean rawValue() {
        if (this.booleanValue == null) {
            this.booleanValue = (Boolean)super.getValue();
        }

        return this.booleanValue;
    }

    public BooleanSetting onSetVisible(Runnable var1) {
        return (BooleanSetting)super.onSetVisible(var1);
    }

    public BooleanSetting setVisible(Supplier<Boolean> var1) {
        return (BooleanSetting)super.setVisible(var1);
    }

    public BooleanSetting onAction(Runnable var1) {
        return (BooleanSetting)super.onAction(() -> {
            var1.run();
            this.booleanValue = (Boolean)super.getValue();
        });
    }
}
