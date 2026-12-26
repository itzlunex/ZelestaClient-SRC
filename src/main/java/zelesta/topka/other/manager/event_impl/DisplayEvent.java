package zelesta.topka.other.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import zelesta.topka.other.manager.Event;

@Environment(EnvType.CLIENT)
public class DisplayEvent extends Event {
    private DrawContext drawContext;
    private float partialTicks;

    public DrawContext getDrawContext() {
        return this.drawContext;
    }

    public float getPartialTicks() {
        return this.partialTicks;
    }

    public DisplayEvent(DrawContext var1, float var2) {
        this.drawContext = var1;
        this.partialTicks = var2;
    }
}
