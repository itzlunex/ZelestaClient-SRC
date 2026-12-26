package zelesta.topka.features.module.impl.render;

import java.time.LocalTime;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;

@ModuleInfo(
    name = "Ambience",
    desc = "Time & weather look",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class Ambience extends Module {
    public final ModeSetting weather = new ModeSetting(this, "Weather", "Default", "Clear", "Rain", "Snow", "Thunder");
    public final BooleanSetting changeTime = new BooleanSetting(this, "Change time", true);
    public final ModeSetting timeMode = new ModeSetting(this, "Time mode", "Slider", "Dawn", "Morning", "Day", "Evening", "Sunset", "Night", "Real time")
        .setVisible(() -> this.changeTime.getValue());
    public final NumberSetting customTime = new NumberSetting(this, "Custom time", 12.0F, 0.0F, 24.0F, 0.5F)
        .setVisible(() -> this.changeTime.getValue() && this.timeMode.is("Slider"));
    private static final int INT_VALUE = 86400;

    public static Ambience get() {
        return Modules.get(Ambience.class);
    }

    public long getTicks() {
        String s = this.timeMode.getValue();

        return switch (s) {
            case "Dawn" -> 23000L;
            case "Morning" -> 1000L;
            case "Day" -> 6000L;
            case "Evening" -> 12000L;
            case "Sunset" -> 13000L;
            case "Night" -> 18000L;
            case "Real time" -> this.priv_ekr();
            default -> (long)(this.customTime.getValue() * 1000.0F);
        };
    }

    private long priv_ekr() {
        LocalTime localtime = LocalTime.now();
        int i = localtime.getHour() * 3600 + localtime.getMinute() * 60 + localtime.getSecond();
        int j = (i - 21600) % 86400;
        if (j < 0) {
            j += 86400;
        }

        return (long)((double)j / 86400.0 * 24000.0);
    }
}
