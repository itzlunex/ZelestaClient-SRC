package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.utils.other.HitSoundPlayer;

@ModuleInfo(
    name = "Totem Sound",
    desc = "Custom totem sound",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class TotemSound extends Module {
    private final ModeSetting trigger = new ModeSetting(this, "Trigger", "Everyone", "Self", "Others");
    private final ModeSetting sound = new ModeSetting(this, "Sound", "Aura", "Bonk", "Bonk 2", "Oplata", "Screenshot", "Screenshot 2", "Signal", "Uwu");
    private final NumberSetting volume = new NumberSetting(this, "Volume", 100.0F, 10.0F, 200.0F, 5.0F);
    private final NumberSetting pitch = new NumberSetting(this, "Pitch", 1.0F, 0.5F, 2.0F, 0.05F);

    public static TotemSound get() {
        return Modules.get(TotemSound.class);
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (!packetEvent.isSend()
            && mc.world != null
            && mc.player != null
            && packetEvent.getPacket() instanceof EntityStatusS2CPacket entityStatusS2CPacket
            && entityStatusS2CPacket.getStatus() == 35
            && entityStatusS2CPacket.getEntity(mc.world) instanceof PlayerEntity player) {
            boolean flag = player == mc.player;
            if ((!flag || !this.trigger.is("Others")) && (flag || !this.trigger.is("Self"))) {
                HitSoundPlayer.playHitSound(HitSoundPlayer.hitFile(this.sound.getValue()), this.volume.getValue() / 100.0F, this.pitch.getValue());
            }
        }
    }
}
