package zelesta.topka.other.event;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface Cancellable {
    void setCancelled(boolean cancelled);

    default void cancel() {
        this.setCancelled(true);
    }

    boolean isCancelled();
}
