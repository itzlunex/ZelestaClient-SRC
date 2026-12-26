package zelesta.topka.features.module.api.settings;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.render.ColorUtil;

@Environment(EnvType.CLIENT)
public final class TintSettings {
    public final ModeSetting mode;
    public final NumberSetting rainbowSpeed;
    public final ColorSetting custom;

    public TintSettings(Module parent, String name, String name2, int red, String... texts) {
        String[] astring = new String[texts.length + 3];
        System.arraycopy(texts, 0, astring, 0, texts.length);
        astring[texts.length] = "Theme";
        astring[texts.length + 1] = "Rainbow";
        astring[texts.length + 2] = "Custom";
        this.mode = new ModeSetting(parent, name, astring);
        this.rainbowSpeed = new NumberSetting(parent, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.mode.is("Rainbow"));
        this.custom = new ColorSetting(parent, name2, red).setVisible(() -> this.mode.is("Custom"));
    }

    public int get(long var1) {
        String mode = this.mode.getValue();

        return switch (mode) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue(), var1);
            case "Custom" -> this.custom.getValue();
            default -> ColorUtil.client(var1);
        };
    }

    public int get() {
        String mode = this.mode.getValue();

        return switch (mode) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.custom.getValue();
            default -> GlassTheme.getVisualColor();
        };
    }

    public TintSettings defaultTo(String red) {
        this.mode.set(red);
        return this;
    }
}
