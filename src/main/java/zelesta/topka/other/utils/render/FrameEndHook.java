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

            for (Runnable action : LIST) {
                action.run();
            }
        } catch (RuntimeException runtimeException) {
            ZelestaHud.LOGGER.error("[zelesta] frame end failed", runtimeException);
        }
    }

    public static long ticksSinceOpened() {
        return ticksSinceOpened;
    }

    public static void onEnd(Runnable action) {
        LIST.add(action);
    }
}
