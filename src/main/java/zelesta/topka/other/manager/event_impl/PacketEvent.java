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

    public void setPacket(Packet<?> packet) {
        this.packet = packet;
    }

    public void setType(PacketEvent.Mode_hf type) {
        this.type = type;
    }

    public PacketEvent(Packet<?> packet, PacketEvent.Mode_hf type) {
        this.packet = packet;
        this.type = type;
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_hf {
        SEND,
        RECEIVE;
    }
}
