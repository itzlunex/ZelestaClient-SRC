package zelesta.topka.other.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.Packet;
import zelesta.topka.other.manager.CancellableEvent;

@Environment(EnvType.CLIENT)
public class PacketEvent extends CancellableEvent {
    private Packet<?> packet;
    private PacketEvent.Mode_hf type;

    public boolean isSend() {
        return this.type.equals(PacketEvent.Mode_hf.SEND);
    }

    public Packet<?> getPacket() {
        return this.packet;
    }

    public PacketEvent.Mode_hf getType() {
        return this.type;
    }

    public void setPacket(Packet<?> var1) {
        this.packet = var1;
    }

    public void setType(PacketEvent.Mode_hf var1) {
        this.type = var1;
    }

    public PacketEvent(Packet<?> var1, PacketEvent.Mode_hf var2) {
        this.packet = var1;
        this.type = var2;
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_hf {
        SEND,
        RECEIVE;
    }
}
