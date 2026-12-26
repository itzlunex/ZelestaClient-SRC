package zelesta.topka.other.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import zelesta.topka.other.manager.Event;

@Environment(EnvType.CLIENT)
public class ScreenMouseClickEvent extends Event {
    private final int button;
    private final int action;
    private final int modifiers;
    private final Screen screen;
    private double mouseX;
    private double mouseY;

    public ScreenMouseClickEvent(int var1, int var2, int var3, Screen var4, double var5, double var7) {
        this.button = var1;
        this.action = var2;
        this.modifiers = var3;
        this.screen = var4;
        this.mouseX = var5;
        this.mouseY = var7;
    }

    public int getKey() {
        return this.button;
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

    public int getAction() {
        return this.action;
    }

    public int getModifiers() {
        return this.modifiers;
    }

    public Screen getScreen() {
        return this.screen;
    }
}
