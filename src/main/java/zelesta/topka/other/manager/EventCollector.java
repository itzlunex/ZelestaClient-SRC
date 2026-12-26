package zelesta.topka.other.manager;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class EventCollector {
    public static boolean isEnabled = true;

    private EventCollector() {
    }

    public static void flush() {
    }
}
