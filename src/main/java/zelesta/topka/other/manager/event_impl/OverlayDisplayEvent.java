package zelesta.topka.other.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;

@Environment(EnvType.CLIENT)
public class OverlayDisplayEvent extends DisplayEvent {
    public OverlayDisplayEvent(DrawContext var1, float var2) {
        super(var1, var2);
    }
}
