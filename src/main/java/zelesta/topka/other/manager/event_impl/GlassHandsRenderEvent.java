package zelesta.topka.other.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.math.MatrixStack;
import zelesta.topka.other.manager.CancellableEvent;

@Environment(EnvType.CLIENT)
public class GlassHandsRenderEvent extends CancellableEvent {
    private final GlassHandsRenderEvent.Phase phase;
    private final MatrixStack matrices;
    private final float tickDelta;

    public GlassHandsRenderEvent(GlassHandsRenderEvent.Phase phase, MatrixStack matrices, float tickDelta) {
        this.phase = phase;
        this.matrices = matrices;
        this.tickDelta = tickDelta;
    }

    public GlassHandsRenderEvent.Phase getPhase() {
        return this.phase;
    }

    public MatrixStack getMatrices() {
        return this.matrices;
    }

    public float getTickDelta() {
        return this.tickDelta;
    }

    @Environment(EnvType.CLIENT)
    public static enum Phase {
        PRE,
        POST;
    }
}
