package zelesta.topka.features.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.PacketEvent;

@ModuleInfo(
    name = "X Carry",
    category = Category.PLAYER,
    desc = "Keeps items in crafting grid"
)
@Environment(EnvType.CLIENT)
public class XCarry extends Module {
    public static XCarry get() {
        return Modules.get(XCarry.class);
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (packetEvent.isSend()
            && mc.player != null
            && packetEvent.getPacket() instanceof CloseHandledScreenC2SPacket closeHandledScreenC2SPacket
            && closeHandledScreenC2SPacket.getSyncId() == 0) {
            packetEvent.cancel();
        }
    }
}
