package zelesta.topka.other.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import zelesta.topka.other.manager.CancellableEvent;

@Environment(EnvType.CLIENT)
public class CloseEvent extends CancellableEvent {
    private Screen screen;
    private int windowId;

    public Screen getScreen() {
        return this.screen;
    }

    public int getWindowId() {
        return this.windowId;
    }

    public CloseEvent(Screen screen, int windowId) {
        this.screen = screen;
        this.windowId = windowId;
    }
}
