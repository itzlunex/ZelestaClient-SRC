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
    private UUID uuid;
    private int intValue;
    private int intValue2;

    public static NoServerPack get() {
        return Modules.get(NoServerPack.class);
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.player.networkHandler != null && this.uuid != null) {
            if (this.intValue <= 0) {
                if (this.intValue2 > 0) {
                    this.intValue2--;
                    if (this.intValue2 == 0) {
                        mc.player.networkHandler.sendPacket(new ResourcePackStatusC2SPacket(this.uuid, Status.DOWNLOADED));
                        mc.player.networkHandler.sendPacket(new ResourcePackStatusC2SPacket(this.uuid, Status.SUCCESSFULLY_LOADED));
                        this.uuid = null;
                    }
                }
            } else {
                this.intValue--;
                if (this.intValue == 0) {
                    mc.player.networkHandler.sendPacket(new ResourcePackStatusC2SPacket(this.uuid, Status.ACCEPTED));
                }
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (!var1.isSend() && mc.player != null && mc.player.networkHandler != null) {
            Packet packet = var1.getPacket();
            if (packet instanceof ResourcePackSendS2CPacket && (!this.onlyRequired.getValue() || ((ResourcePackSendS2CPacket)packet).required())) {
                if (this.spoofStatus.getValue()) {
                    if (!this.delayedConfirm.getValue()) {
                        mc.player.networkHandler.sendPacket(new ResourcePackStatusC2SPacket(((ResourcePackSendS2CPacket)packet).id(), Status.ACCEPTED));
                        mc.player.networkHandler.sendPacket(new ResourcePackStatusC2SPacket(((ResourcePackSendS2CPacket)packet).id(), Status.DOWNLOADED));
                        mc.player.networkHandler.sendPacket(new ResourcePackStatusC2SPacket(((ResourcePackSendS2CPacket)packet).id(), Status.SUCCESSFULLY_LOADED));
                    } else {
                        this.uuid = ((ResourcePackSendS2CPacket)packet).id();
                        this.intValue = ThreadLocalRandom.current().nextInt(16) + 15;
                        this.intValue2 = ThreadLocalRandom.current().nextInt(21) + 40;
                    }
                }

                var1.cancel();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.uuid = null;
    }
}
