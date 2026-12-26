package zelesta.topka.features.module.api.settings.impl;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.Setting;
import zelesta.topka.other.utils.render.ColorUtil;

@Environment(EnvType.CLIENT)
public class ColorSetting extends Setting<Integer> {
    private Integer integer;

    public ColorSetting(Module var1, String var2) {
        super(var1, var2, ColorUtil.RED);
        this.integer = ColorUtil.RED;
    }

    public ColorSetting(Module var1, String var2, Integer var3) {
        super(var1, var2, var3);
        this.integer = var3;
    }

    public Integer getValue() {
        if (this.integer == null) {
            this.integer = (Integer)super.getValue();
        }

        return this.integer;
    }

    public ColorSetting set(Integer var1) {
        ColorSetting colorsetting = (ColorSetting)super.set(var1);
        this.integer = (Integer)super.getValue();
        return colorsetting;
    }

    public ColorSetting onSetVisible(Runnable var1) {
        return (ColorSetting)super.onSetVisible(var1);
    }

    public ColorSetting setVisible(Supplier<Boolean> var1) {
        return (ColorSetting)super.setVisible(var1);
    }

    public ColorSetting onAction(Runnable var1) {
        return (ColorSetting)super.onAction(() -> {
            var1.run();
            this.integer = (Integer)super.getValue();
        });
    }
}
