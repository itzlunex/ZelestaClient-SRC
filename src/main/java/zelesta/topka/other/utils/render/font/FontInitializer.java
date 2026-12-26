package zelesta.topka.other.utils.render.font;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zelesta.engine.Client;

@Environment(EnvType.CLIENT)
public class FontInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("client/FontInitializer");
    private static boolean flag = false;
    private static boolean initialized = false;

    public static void register() {
        if (!flag) {
            flag = true;
            ClientTickEvents.END_CLIENT_TICK.register((EndTick)var0 -> {
                if (!initialized && var0.getResourceManager() != null && var0.getWindow() != null) {
                    try {
                        FontRenderer fontrenderer = Client.get().render2D().getFontRenderer();
                        if (fontrenderer != null && !fontrenderer.isInitialized()) {
                            fontrenderer.initialize();
                            initialized = true;
                            LOGGER.info("Fonts initialized successfully");
                        }
                    } catch (Exception var2) {
                        LOGGER.error("Failed to initialize fonts", var2);
                    }
                }
            });
        }
    }

    public static boolean isInitialized() {
        return initialized;
    }
}
