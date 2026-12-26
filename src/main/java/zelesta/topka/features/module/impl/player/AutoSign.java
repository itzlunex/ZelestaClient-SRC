package zelesta.topka.features.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.s2c.play.SignEditorOpenS2CPacket;
import net.minecraft.network.packet.c2s.play.UpdateSignC2SPacket;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.StringSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.PacketEvent;

@ModuleInfo(
    name = "AutoSign",
    desc = "Auto-fills placed signs",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class AutoSign extends Module {
    private static final int INT_VALUE_77 = 90;
    private final StringSetting line1 = new StringSetting(this, "Line 1", "");
    private final StringSetting line2 = new StringSetting(this, "Line 2", "");
    private final StringSetting line3 = new StringSetting(this, "Line 3", "");
    private final StringSetting line4 = new StringSetting(this, "Line 4", "");

    public static AutoSign get() {
        return Modules.get(AutoSign.class);
    }

    private String truncate(String text) {
        return text.length() <= 90 ? text : text.substring(0, 90);
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (!packetEvent.isSend() && packetEvent.getPacket() instanceof SignEditorOpenS2CPacket signEditorOpenS2CPacket) {
            String[] astring = new String[]{
                this.truncate(this.line1.getValue()),
                this.truncate(this.line2.getValue()),
                this.truncate(this.line3.getValue()),
                this.truncate(this.line4.getValue())
            };
            if (!astring[0].isEmpty() || !astring[1].isEmpty() || !astring[2].isEmpty() || !astring[3].isEmpty()) {
                packetEvent.cancel();
                mc.execute(
                    () -> {
                        if (this.isEnabled() && mc.player != null && mc.player.networkHandler != null) {
                            mc.player
                                .networkHandler
                                .sendPacket(
                                    new UpdateSignC2SPacket(
                                        signEditorOpenS2CPacket.getPos(),
                                        signEditorOpenS2CPacket.isFront(),
                                        astring[0],
                                        astring[1],
                                        astring[2],
                                        astring[3]
                                    )
                                );
                        }
                    }
                );
            }
        }
    }
}
