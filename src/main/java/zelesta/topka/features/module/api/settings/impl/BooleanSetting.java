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
    private Boolean red2;
    public Animation animation3 = new DecelerateAnimation(300, 1.0);
    public Animation animation4 = new DecelerateAnimation(300, 1.0);
    public Animation animation5 = new DecelerateAnimation(300, 1.0);

    public BooleanSetting(String label, Boolean glint) {
        super(label, glint);
        this.red2 = glint;
    }

    public BooleanSetting(Module module, String name, Boolean glint) {
        super(module, name, glint);
        this.red2 = glint;
    }

    public Boolean getValue() {
        if (this.red2 == null) {
            this.red2 = (Boolean)super.getValue();
        }

        return this.red2 && this.getVisible().get();
    }

    public static BooleanSetting of(String label, Boolean red) {
        return new BooleanSetting(label, red);
    }

    public BooleanSetting set(Boolean glint) {
        this.red2 = glint;
        return (BooleanSetting)super.set(glint);
    }

    public boolean rawValue() {
        if (this.red2 == null) {
            this.red2 = (Boolean)super.getValue();
        }

        return this.red2;
    }

    public BooleanSetting onSetVisible(Runnable onSetVisible) {
        return (BooleanSetting)super.onSetVisible(onSetVisible);
    }

    public BooleanSetting setVisible(Supplier<Boolean> visible) {
        return (BooleanSetting)super.setVisible(visible);
    }

    public BooleanSetting onAction(Runnable onAction) {
        return (BooleanSetting)super.onAction(() -> {
            onAction.run();
            this.red2 = (Boolean)super.getValue();
        });
    }
}
