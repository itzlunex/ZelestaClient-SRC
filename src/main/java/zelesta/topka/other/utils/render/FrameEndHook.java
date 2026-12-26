package zelesta.topka.other.utils.render;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.ZelestaHud;

@Environment(EnvType.CLIENT)
public final class FrameEndHook {
    private static final List<Runnable> LIST = new ArrayList<>();
    private static long ticksSinceOpened;

    private FrameEndHook() {
    }

    public static void end() {
        ticksSinceOpened++;

        try {
            KawaseBlur.endFrame();
            GuiPrimitives.endFrame();

            for (Runnable runnable : LIST) {
                runnable.run();
            }
        } catch (RuntimeException var2) {
            ZelestaHud.LOGGER.error("[zelesta] frame end failed", var2);
        }
    }

    public static long ticksSinceOpened() {
        return ticksSinceOpened;
    }

    public static void onEnd(Runnable var0) {
        LIST.add(var0);
    }
}
