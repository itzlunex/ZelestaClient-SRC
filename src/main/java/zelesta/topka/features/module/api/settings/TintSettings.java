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

    public TintSettings(Module var1, String var2, String var3, int var4, String... var5) {
        String[] astring = new String[var5.length + 3];
        System.arraycopy(var5, 0, astring, 0, var5.length);
        astring[var5.length] = "Theme";
        astring[var5.length + 1] = "Rainbow";
        astring[var5.length + 2] = "Custom";
        this.mode = new ModeSetting(var1, var2, astring);
        this.rainbowSpeed = new NumberSetting(var1, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.mode.is("Rainbow"));
        this.custom = new ColorSetting(var1, var3, var4).setVisible(() -> this.mode.is("Custom"));
    }

    public int get(long var1) {
        String s = this.mode.getValue();

        return switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue(), var1);
            case "Custom" -> this.custom.getValue();
            default -> ColorUtil.client(var1);
        };
    }

    public int get() {
        String s = this.mode.getValue();

        return switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.custom.getValue();
            default -> GlassTheme.getVisualColor();
        };
    }

    public TintSettings defaultTo(String var1) {
        this.mode.set(var1);
        return this;
    }
}
