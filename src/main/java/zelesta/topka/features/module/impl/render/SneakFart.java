package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.util.math.Vec3d;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.utils.other.HitSoundPlayer;

@ModuleInfo(
    name = "SneakFart",
    desc = "Sneak fart effects",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class SneakFart extends Module {
    private final ModeSetting trigger = new ModeSetting(this, "Trigger", "Sneak start", "While sneaking");
    private final NumberSetting interval = new NumberSetting(this, "Interval", 0.5F, 0.1F, 3.0F, 0.1F).setVisible(() -> this.trigger.is("While sneaking"));
    private final ModeSetting particle = new ModeSetting(this, "Particle", "Cloud", "Poof", "Smoke", "Sneeze");
    private final NumberSetting amount = new NumberSetting(this, "Amount", 8.0F, 1.0F, 30.0F, 1.0F);
    private final NumberSetting offset = new NumberSetting(this, "Offset", 0.3F, 0.0F, 1.0F, 0.05F);
    private final NumberSetting volume = new NumberSetting(this, "Volume", 1.0F, 0.0F, 1.0F, 0.05F);
    private final NumberSetting pitch = new NumberSetting(this, "Pitch", 1.0F, 0.5F, 2.0F, 0.05F);
    private static final String PIERD = "pierd";
    private boolean flag;
    private int intValue;

    public static SneakFart get() {
        return Modules.get(SneakFart.class);
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null) {
            boolean flagx = mc.player.isSneaking();
            if (!flagx) {
                this.flag = false;
                this.intValue = 0;
            } else {
                boolean flag1 = this.trigger.is("Sneak start") ? !this.flag : ++this.intValue >= this.priv_dhn();
                if (flag1) {
                    this.intValue = 0;
                    this.priv_qhn();
                }

                this.flag = true;
            }
        } else {
            this.flag = false;
            this.intValue = 0;
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.flag = false;
        this.intValue = 0;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.flag = mc.player != null && mc.player.isSneaking();
        this.intValue = 0;
    }

    private void priv_qhn() {
        HitSoundPlayer.playSound_wav("pierd", this.volume.getValue(), this.pitch.getValue());
        float f = mc.player.getYaw() * (float) (Math.PI / 180.0);
        double d0 = Math.sin((double)f);
        double d1 = -Math.cos((double)f);
        Vec3d vec3d = mc.player.getEntityPos();
        double d2 = (double)this.offset.getValue().floatValue();
        double d3 = vec3d.x + d0 * d2;
        double d4 = vec3d.y + (double)mc.player.getHeight() * 0.35;
        double d5 = vec3d.z + d1 * d2;
        String s = this.particle.getValue();

        SimpleParticleType simpleparticletype = switch (s) {
            case "Poof" -> ParticleTypes.POOF;
            case "Smoke" -> ParticleTypes.SMOKE;
            case "Sneeze" -> ParticleTypes.SNEEZE;
            default -> ParticleTypes.CLOUD;
        };
        int i = this.amount.getValue().intValue();

        for (int j = 0; j < i; j++) {
            mc.particleManager
                .addParticle(
                    simpleparticletype,
                    d3 + (mc.world.random.nextDouble() - 0.5) * 0.2,
                    d4 + (mc.world.random.nextDouble() - 0.5) * 0.2,
                    d5 + (mc.world.random.nextDouble() - 0.5) * 0.2,
                    d0 * 0.05,
                    0.01,
                    d1 * 0.05
                );
        }
    }

    private int priv_dhn() {
        return Math.max(1, (int)(this.interval.getValue() * 20.0F));
    }
}
