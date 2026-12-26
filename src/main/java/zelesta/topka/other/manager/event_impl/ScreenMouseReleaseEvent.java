package zelesta.topka.other.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import zelesta.topka.other.manager.Event;

@Environment(EnvType.CLIENT)
public class ScreenMouseReleaseEvent extends Event {
    private final double mouseX;
    private final double mouseY;
    private final int button;
    private final Screen screen3;

    public ScreenMouseReleaseEvent(double mouseX, double mouseY, int button, Screen screen) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        this.button = button;
        this.screen3 = screen;
    }

    public double getMouseX() {
        return this.mouseX;
    }

    public double getMouseY() {
        return this.mouseY;
    }

    public int getButton() {
        return this.button;
    }

    public Screen getScreen() {
        return this.screen3;
    }
}
