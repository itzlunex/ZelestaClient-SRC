package zelesta.topka.features.module.api.settings.impl;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.Setting;
import zelesta.topka.other.utils.animation.Animation;
import zelesta.topka.other.utils.animation.DecelerateAnimation;

@Environment(EnvType.CLIENT)
public class BindSetting extends Setting<Integer> {
    public final boolean allowMouse;
    public Animation animation2 = new DecelerateAnimation(300, 1.0);
    private Integer red;

    public BindSetting(Module parent, String name, Integer cachedValue, boolean allowMouse) {
        super(parent, name, cachedValue);
        this.allowMouse = allowMouse;
        this.red = cachedValue;
    }

    public BindSetting(Module parent, String name, Integer cachedValue) {
        super(parent, name, cachedValue);
        this.allowMouse = true;
        this.red = cachedValue;
    }

    public BindSetting(Module parent, String name, boolean allowMouse) {
        super(parent, name, -1);
        this.allowMouse = allowMouse;
        this.red = -1;
    }

    public BindSetting(Module parent, String name) {
        super(parent, name, -1);
        this.allowMouse = true;
        this.red = -1;
    }

    public Integer getValue() {
        if (this.red == null) {
            this.red = (Integer)super.getValue();
        }

        return this.red;
    }

    public Integer get() {
        if (this.red == null) {
            this.red = (Integer)super.getValue();
        }

        return this.red;
    }

    public BindSetting set(Integer keybind) {
        BindSetting bindSetting = (BindSetting)super.set(keybind);
        this.red = (Integer)super.getValue();
        return bindSetting;
    }

    public BindSetting onSetVisible(Runnable onSetVisible) {
        return (BindSetting)super.onSetVisible(onSetVisible);
    }

    public BindSetting setVisible(Supplier<Boolean> visible) {
        return (BindSetting)super.setVisible(visible);
    }

    public BindSetting onAction(Runnable onAction) {
        return (BindSetting)super.onAction(() -> {
            onAction.run();
            this.red = (Integer)super.getValue();
        });
    }
}
