package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.utils.other.HitSoundPlayer;

@ModuleInfo(
    name = "Death Sound",
    desc = "Plays a sound when you die",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class DeathSound extends Module {
    private final ModeSetting sound = new ModeSetting(this, "Sound", "Aura", "Bonk", "Bonk 2", "Oplata", "Screenshot", "Screenshot 2", "Signal", "Uwu");
    private final NumberSetting volume = new NumberSetting(this, "Volume", 100.0F, 10.0F, 200.0F, 5.0F);
    private final NumberSetting pitch = new NumberSetting(this, "Pitch", 1.0F, 0.5F, 2.0F, 0.05F);
    private boolean isDead;

    public static DeathSound get() {
        return Modules.get(DeathSound.class);
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null) {
            boolean isDead = mc.player.isDead();
            if (isDead && !this.isDead) {
                HitSoundPlayer.playHitSound(HitSoundPlayer.hitFile(this.sound.getValue()), this.volume.getValue() / 100.0F, this.pitch.getValue());
            }

            this.isDead = isDead;
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.isDead = false;
    }
}
