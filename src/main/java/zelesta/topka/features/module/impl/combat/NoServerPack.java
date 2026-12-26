package zelesta.topka.features.module.impl.combat;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.common.ResourcePackSendS2CPacket;
import net.minecraft.network.packet.c2s.common.ResourcePackStatusC2SPacket;
import net.minecraft.network.packet.c2s.common.ResourcePackStatusC2SPacket.Status;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;

@ModuleInfo(
    name = "No Server Pack",
    desc = "Blocks server packs",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class NoServerPack extends Module {
    public final BooleanSetting onlyRequired = new BooleanSetting(this, "Only required packs", false);
    public final BooleanSetting spoofStatus = new BooleanSetting(this, "Spoof load status", true);
    public final BooleanSetting delayedConfirm = new BooleanSetting(this, "Delayed confirm", false);
    private UUID uuid2;
    private int intValue24;
    private int intValue25;

    public static NoServerPack get() {
        return Modules.get(NoServerPack.class);
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.player.networkHandler != null && this.uuid2 != null) {
            if (this.intValue24 <= 0) {
                if (this.intValue25 > 0) {
                    this.intValue25--;
                    if (this.intValue25 == 0) {
                        mc.player.networkHandler.sendPacket(new ResourcePackStatusC2SPacket(this.uuid2, Status.DOWNLOADED));
                        mc.player.networkHandler.sendPacket(new ResourcePackStatusC2SPacket(this.uuid2, Status.SUCCESSFULLY_LOADED));
                        this.uuid2 = null;
                    }
                }
            } else {
                this.intValue24--;
                if (this.intValue24 == 0) {
                    mc.player.networkHandler.sendPacket(new ResourcePackStatusC2SPacket(this.uuid2, Status.ACCEPTED));
                }
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (!packetEvent.isSend() && mc.player != null && mc.player.networkHandler != null) {
            Packet packet = packetEvent.getPacket();
            if (packet instanceof ResourcePackSendS2CPacket && (!this.onlyRequired.getValue() || ((ResourcePackSendS2CPacket)packet).required())) {
                if (this.spoofStatus.getValue()) {
                    if (!this.delayedConfirm.getValue()) {
                        mc.player.networkHandler.sendPacket(new ResourcePackStatusC2SPacket(((ResourcePackSendS2CPacket)packet).id(), Status.ACCEPTED));
                        mc.player.networkHandler.sendPacket(new ResourcePackStatusC2SPacket(((ResourcePackSendS2CPacket)packet).id(), Status.DOWNLOADED));
                        mc.player.networkHandler.sendPacket(new ResourcePackStatusC2SPacket(((ResourcePackSendS2CPacket)packet).id(), Status.SUCCESSFULLY_LOADED));
                    } else {
                        this.uuid2 = ((ResourcePackSendS2CPacket)packet).id();
                        this.intValue24 = ThreadLocalRandom.current().nextInt(16) + 15;
                        this.intValue25 = ThreadLocalRandom.current().nextInt(21) + 40;
                    }
                }

                packetEvent.cancel();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.uuid2 = null;
    }
}
