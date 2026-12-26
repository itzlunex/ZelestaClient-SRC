package zelesta.topka.features.module.impl.render;

import java.time.LocalTime;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;

@ModuleInfo(
    name = "Time",
    desc = "World time control",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class Time extends Module {
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Slider", "Dawn", "Morning", "Day", "Evening", "Sunset", "Night", "Real time");
    public final NumberSetting time = new NumberSetting(this, "Time", 12.0F, 0.0F, 24.0F, 0.5F).setVisible(() -> this.mode.is("Slider"));
    private static final int INT_VALUE_180 = 86400;

    public static Time get() {
        return Modules.get(Time.class);
    }

    private long realTimeTicks() {
        LocalTime localTime = LocalTime.now();
        int i = localTime.getHour() * 3600 + localTime.getMinute() * 60 + localTime.getSecond();
        int j = (i - 21600) % 86400;
        if (j < 0) {
            j += 86400;
        }

        return (long)((double)j / 86400.0 * 24000.0);
    }

    public long getTicks() {
        String mode = this.mode.getValue();

        return switch (mode) {
            case "Dawn" -> 23000L;
            case "Morning" -> 1000L;
            case "Day" -> 6000L;
            case "Evening" -> 12000L;
            case "Sunset" -> 13000L;
            case "Night" -> 18000L;
            case "Real time" -> this.realTimeTicks();
            default -> (long)(this.time.getValue() * 1000.0F);
        };
    }
}
