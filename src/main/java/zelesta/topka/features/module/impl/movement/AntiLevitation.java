package zelesta.topka.features.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;

@ModuleInfo(
    name = "Anti Levitation",
    desc = "Blocks levitation",
    category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class AntiLevitation extends Module {
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Cancel", "Control");
    public final NumberSetting upSpeed = new NumberSetting(this, "Up speed", 0.1F, 0.01F, 1.0F, 0.01F).setVisible(() -> this.mode.is("Control"));
    public final NumberSetting downSpeed = new NumberSetting(this, "Down speed", 0.1F, 0.01F, 1.0F, 0.01F).setVisible(() -> this.mode.is("Control"));

    public static AntiLevitation get() {
        return Modules.get(AntiLevitation.class);
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null && mc.player.hasStatusEffect(StatusEffects.LEVITATION) && !mc.player.hasVehicle()) {
            if (this.mode.is("Cancel")) {
                mc.player.setVelocity(mc.player.getVelocity().x, 0.0, mc.player.getVelocity().z);
                mc.player.fallDistance = 0.0;
            } else {
                StatusEffectInstance statuseffectinstance = mc.player.getStatusEffect(StatusEffects.LEVITATION);
                int i = statuseffectinstance == null ? 0 : statuseffectinstance.getAmplifier() + 1;
                double d0 = 0.05 * (double)(i + 1);
                if (mc.options.jumpKey.isPressed()) {
                    mc.player
                        .setVelocity(
                            mc.player.getVelocity().x,
                            d0 * (double)this.upSpeed.getValue().floatValue() * 10.0,
                            mc.player.getVelocity().z
                        );
                } else if (mc.options.sneakKey.isPressed()) {
                    mc.player
                        .setVelocity(
                            mc.player.getVelocity().x,
                            -d0 * (double)this.downSpeed.getValue().floatValue() * 10.0,
                            mc.player.getVelocity().z
                        );
                } else {
                    mc.player.setVelocity(mc.player.getVelocity().x, 0.0, mc.player.getVelocity().z);
                }

                mc.player.fallDistance = 0.0;
            }
        }
    }
}
