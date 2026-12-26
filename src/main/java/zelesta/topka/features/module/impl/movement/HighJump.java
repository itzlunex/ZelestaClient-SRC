package zelesta.topka.features.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TickEvent;

@ModuleInfo(
    name = "High Jump",
    category = Category.MOVEMENT,
    desc = "Higher jump boost"
)
@Environment(EnvType.CLIENT)
public class HighJump extends Module {
    private final ModeSetting mode = new ModeSetting(this, "Mode", "Vertical", "Long", "Jump boost", "Boat");
    private final NumberSetting motion = new NumberSetting(this, "Motion", 1.0F, 0.5F, 2.0F, 0.05F).setVisible(() -> this.mode.is("Vertical"));
    private final NumberSetting boost = new NumberSetting(this, "Boost", 1.5F, 1.0F, 4.0F, 0.05F).setVisible(() -> this.mode.is("Long"));
    private final NumberSetting amplifier = new NumberSetting(this, "Amplifier", 6.0F, 1.0F, 30.0F, 1.0F).setVisible(() -> this.mode.is("Jump boost"));
    private final NumberSetting boatBoost = new NumberSetting(this, "Boat boost", 0.82F, 0.3F, 1.5F, 0.01F).setVisible(() -> this.mode.is("Boat"));
    private int intValue;
    private boolean flag;

    public static HighJump get() {
        return Modules.get(HighJump.class);
    }

    private void priv_sfk() {
        if (mc.player.getVehicle() == null) {
            Box box = mc.player.getBoundingBox().expand(1.0);
            boolean flagx = false;

            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof AbstractBoatEntity abstractboatentity
                    && !abstractboatentity.hasPassenger(mc.player)
                    && abstractboatentity.getBoundingBox().intersects(box)) {
                    flagx = true;
                    break;
                }
            }

            if (mc.player.isOnGround()) {
                if (flagx && mc.options.jumpKey.isPressed() && !this.flag) {
                    mc.player
                        .setVelocity(
                            mc.player.getVelocity().x, (double)this.boatBoost.getValue().floatValue(), mc.player.getVelocity().z
                        );
                    this.flag = true;
                }
            } else {
                this.flag = false;
            }
        }
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.world != null) {
            if (this.mode.is("Boat")) {
                this.priv_sfk();
            } else if (this.mode.is("Jump boost")) {
                StatusEffectInstance statuseffectinstance = mc.player.getStatusEffect(StatusEffects.JUMP_BOOST);
                if (statuseffectinstance == null || statuseffectinstance.getDuration() < 2) {
                    mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 200, this.amplifier.getValue().intValue() - 1, true, false, false));
                }
            } else if (mc.player.isOnGround() && mc.player.fallDistance <= 0.0) {
                this.intValue = 0;
            } else if (this.intValue < 5 && mc.player.getVelocity().y > 0.0) {
                this.intValue++;
                if (this.mode.is("Vertical")) {
                    mc.player
                        .setVelocity(
                            mc.player.getVelocity().x, (double)this.motion.getValue().floatValue(), mc.player.getVelocity().z
                        );
                } else {
                    double d0 = Math.sqrt(
                        mc.player.getVelocity().x * mc.player.getVelocity().x
                            + mc.player.getVelocity().z * mc.player.getVelocity().z
                    );
                    if (d0 < 1.0E-4) {
                        return;
                    }

                    double d1 = d0 * (double)this.boost.getValue().floatValue() / d0;
                    mc.player
                        .setVelocity(
                            mc.player.getVelocity().x * d1, mc.player.getVelocity().y, mc.player.getVelocity().z * d1
                        );
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.intValue = 0;
        this.flag = false;
        if (mc.player != null && this.mode.is("Jump boost")) {
            mc.player.removeStatusEffect(StatusEffects.JUMP_BOOST);
        }
    }
}
