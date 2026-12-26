package zelesta.topka.other.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.other.manager.Event;

@Environment(EnvType.CLIENT)
public class KeyEvent extends Event {
    private int key;

    public KeyEvent(int var1) {
        this.key = var1;
    }

    public int getKey() {
        return this.key;
    }

    public void setKey(int var1) {
        this.key = var1;
    }
}
