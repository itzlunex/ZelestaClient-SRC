package zelesta.topka.features.module.impl.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import zelesta.hud.gui.ModuleToast;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.other.ChatUtil;

@ModuleInfo(
    name = "FlagDetector",
    category = Category.OTHER,
    desc = "Notifies on server setbacks"
)
@Environment(EnvType.CLIENT)
public class FlagDetector extends Module {
    private final BooleanSetting chatMessage = new BooleanSetting(this, "Chat Message", true);
    private final BooleanSetting notification = new BooleanSetting(this, "Notification", true);
    private final BooleanSetting showOffset = new BooleanSetting(this, "Show Offset", true);
    private final NumberSetting maxOffset = new NumberSetting(this, "Max Offset", 8.0F, 1.0F, 64.0F, 0.5F);
    private final NumberSetting notifyCooldown = new NumberSetting(this, "Notify Cooldown", 1.0F, 0.0F, 10.0F, 0.5F);
    private long lastTime70;
    private int intValue128;

    public static FlagDetector get() {
        return Modules.get(FlagDetector.class);
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (!packetEvent.isSend() && mc.player != null) {
            if (packetEvent.getPacket() instanceof PlayerPositionLookS2CPacket posPacket) {
                Vec3d pos = posPacket.change().position();
                double offset = mc.player.getEntityPos().distanceTo(pos);
                if (Double.isFinite(offset) && !(offset < 0.01) && !(offset > (double)this.maxOffset.getValue().floatValue())) {
                    long now = System.currentTimeMillis();
                    long cooldownMs = (long)(this.notifyCooldown.getValue() * 1000.0F);
                    if (cooldownMs > 0L && now - this.lastTime70 < cooldownMs) {
                        this.intValue128++;
                    } else {
                        this.lastTime70 = now;
                        this.notifySetback(offset);
                        this.intValue128 = 0;
                    }
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.lastTime70 = 0L;
        this.intValue128 = 0;
    }

    private void notifySetback(double offset) {
        String text = "Setback detected";
        String text2;
        if (!this.showOffset.getValue()) {
            text2 = text;
        } else {
            String s2 = " (offset %.1fm)";
            Object[] objects = new Object[]{offset};
            text2 = text + String.format(s2, objects);
        }

        String text3;
        if (this.intValue128 <= 0) {
            text3 = text2;
        } else {
            int i = this.intValue128;
            String s4 = ", ";
            String s5 = " more suppressed";
            text3 = text2 + s4 + i + s5;
        }

        if (this.chatMessage.getValue()) {
            ChatUtil.addChatMessage(text3);
        }

        if (this.notification.getValue()) {
            ModuleToast.show(ModuleToast.Kind.WARNING, "FlagDetector", text3);
        }
    }
}
