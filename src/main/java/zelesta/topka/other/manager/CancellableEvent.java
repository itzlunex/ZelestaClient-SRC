package zelesta.topka.other.manager;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.other.event.Cancellable;

@Environment(EnvType.CLIENT)
public class CancellableEvent extends Event implements Cancellable {
    private boolean cancelled;

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    @Override
    public void cancel() {
        Cancellable.super.cancel();
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
}
