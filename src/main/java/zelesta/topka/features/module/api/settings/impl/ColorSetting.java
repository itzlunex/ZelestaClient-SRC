package zelesta.topka.features.module.api.settings.impl;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.Setting;
import zelesta.topka.other.utils.render.ColorUtil;

@Environment(EnvType.CLIENT)
public class ColorSetting extends Setting<Integer> {
    private Integer red3;

    public ColorSetting(Module parent, String name) {
        super(parent, name, ColorUtil.RED);
        this.red3 = ColorUtil.RED;
    }

    public ColorSetting(Module parent, String name, Integer rgb) {
        super(parent, name, rgb);
        this.red3 = rgb;
    }

    public Integer getValue() {
        if (this.red3 == null) {
            this.red3 = (Integer)super.getValue();
        }

        return this.red3;
    }

    public ColorSetting set(Integer color) {
        ColorSetting colorSetting = (ColorSetting)super.set(color);
        this.red3 = (Integer)super.getValue();
        return colorSetting;
    }

    public ColorSetting onSetVisible(Runnable onSetVisible) {
        return (ColorSetting)super.onSetVisible(onSetVisible);
    }

    public ColorSetting setVisible(Supplier<Boolean> visible) {
        return (ColorSetting)super.setVisible(visible);
    }

    public ColorSetting onAction(Runnable onAction) {
        return (ColorSetting)super.onAction(() -> {
            onAction.run();
            this.red3 = (Integer)super.getValue();
        });
    }
}
