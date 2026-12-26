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
    public Animation animation = new DecelerateAnimation(300, 1.0);
    private Integer integer;

    public BindSetting(Module var1, String var2, Integer var3, boolean var4) {
        super(var1, var2, var3);
        this.allowMouse = var4;
        this.integer = var3;
    }

    public BindSetting(Module var1, String var2, Integer var3) {
        super(var1, var2, var3);
        this.allowMouse = true;
        this.integer = var3;
    }

    public BindSetting(Module var1, String var2, boolean var3) {
        super(var1, var2, -1);
        this.allowMouse = var3;
        this.integer = -1;
    }

    public BindSetting(Module var1, String var2) {
        super(var1, var2, -1);
        this.allowMouse = true;
        this.integer = -1;
    }

    public Integer getValue() {
        if (this.integer == null) {
            this.integer = (Integer)super.getValue();
        }

        return this.integer;
    }

    public Integer get() {
        if (this.integer == null) {
            this.integer = (Integer)super.getValue();
        }

        return this.integer;
    }

    public BindSetting set(Integer var1) {
        BindSetting bindsetting = (BindSetting)super.set(var1);
        this.integer = (Integer)super.getValue();
        return bindsetting;
    }

    public BindSetting onSetVisible(Runnable var1) {
        return (BindSetting)super.onSetVisible(var1);
    }

    public BindSetting setVisible(Supplier<Boolean> var1) {
        return (BindSetting)super.setVisible(var1);
    }

    public BindSetting onAction(Runnable var1) {
        return (BindSetting)super.onAction(() -> {
            var1.run();
            this.integer = (Integer)super.getValue();
        });
    }
}
