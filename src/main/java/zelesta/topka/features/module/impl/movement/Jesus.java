package zelesta.topka.features.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.utils.player.MovementUtil;

@ModuleInfo(
    name = "Jesus",
    desc = "Walk on water surface",
    category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class Jesus extends Module {
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Matrix", "MetaHVH", "FunTime", "Solid", "Grim Old");
    public final NumberSetting funtimeSpeed = new NumberSetting(this, "FT speed", 0.08F, 0.01F, 0.2F, 0.01F).setVisible(() -> this.mode.is("FunTime"));
    public final NumberSetting grimOldSpeed = new NumberSetting(this, "GO speed", 1.0F, 0.5F, 1.5F, 0.05F).setVisible(() -> this.mode.is("Grim Old"));
    private int intValue;

    public static Jesus get() {
        return Modules.get(Jesus.class);
    }

    private void priv_gfk() {
        if (!MovementUtil.isMoving()) {
            mc.player.setVelocity(Vec3d.ZERO);
        } else {
            this.intValue = (this.intValue + 1) % 3;
            double d0 = (double)this.funtimeSpeed.getValue().floatValue();
            double d1 = Math.toRadians((double)mc.player.getYaw());
            double d2 = -Math.sin(d1) * d0;
            double d3 = Math.cos(d1) * d0;

            double d4 = switch (this.intValue) {
                case 0 -> 0.05;
                case 2 -> -0.05;
                default -> 0.0;
            };
            mc.player.setVelocity(d2, d4, d3);
        }
    }

    private int priv_pfk(RegistryEntry<StatusEffect> var1) {
        StatusEffectInstance statuseffectinstance = mc.player.getStatusEffect(var1);
        return statuseffectinstance == null ? 0 : statuseffectinstance.getAmplifier() + 1;
    }

    private void priv_vfk() {
        float f = this.priv_ofk(0.47F);
        if (MovementUtil.isMoving()) {
            MovementUtil.setSpeed((double)f);
        } else {
            Vec3d vec3d = mc.player.getVelocity();
            mc.player.setVelocity(0.0, vec3d.y, 0.0);
        }

        float f1 = mc.options.jumpKey.isPressed() ? 0.025F : 0.005F;
        this.priv_ffk(f1);
    }

    private float priv_ofk(float var1) {
        int i = this.priv_pfk(StatusEffects.SPEED);
        float f;
        if (this.priv_wfk() && i >= 2) {
            f = 0.49254498F;
        } else if (i >= 2) {
            f = var1 * 1.15F;
        } else if (i == 1) {
            f = var1;
        } else {
            f = var1 * 0.68F;
        }

        if (mc.player.hasStatusEffect(StatusEffects.SLOWNESS)) {
            f *= 0.85F;
        }

        return f;
    }

    private void priv_ffk(float var1) {
        Vec3d vec3d = mc.player.getVelocity();
        mc.player.setVelocity(vec3d.x, (double)var1, vec3d.z);
    }

    private boolean priv_wfk() {
        String s = mc.player.getOffHandStack().getName().getString();
        return s.contains("Ломтик Дыни") || s.contains("Melon Slice");
    }

    private void priv_efk() {
        Vec3d vec3d = mc.player.getVelocity();
        float f = this.grimOldSpeed.getValue();
        mc.player.setVelocity(vec3d.x * (double)f, 0.01, vec3d.z * (double)f);
        vec3d = mc.player.getVelocity();
        mc.player.setVelocity(vec3d.x * (double)f, 0.0, vec3d.z * (double)f);
        vec3d = mc.player.getVelocity();
        mc.player.setVelocity(vec3d.x * (double)f, -0.1, vec3d.z * (double)f);
        vec3d = mc.player.getVelocity();
        mc.player.setVelocity(vec3d.x * (double)f, 0.035, vec3d.z * (double)f);
        mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
        mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.STOP_SPRINTING));
    }

    private void priv_ufk() {
        float f = this.priv_ofk(0.44F);
        if (MovementUtil.isMoving()) {
            MovementUtil.setSpeed((double)f);
        } else {
            Vec3d vec3d = mc.player.getVelocity();
            mc.player.setVelocity(0.0, vec3d.y, 0.0);
        }

        float f1 = mc.options.jumpKey.isPressed() ? 0.019F : 0.003F;
        this.priv_ffk(f1);
    }

    private void priv_ifk() {
        if (!mc.player.isInLava() && !mc.options.sneakKey.isPressed()) {
            Vec3d vec3d = mc.player.getVelocity();
            if (mc.options.jumpKey.isPressed()) {
                mc.player.setVelocity(vec3d.x, 0.28, vec3d.z);
            } else if (mc.player.isTouchingWater()) {
                mc.player.setVelocity(vec3d.x, vec3d.y > 0.0 ? vec3d.y : 0.0, vec3d.z);
                mc.player.setOnGround(true);
                mc.player.fallDistance = 0.0;
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null) {
            boolean flag = mc.player.isTouchingWater() || mc.player.isInLava();
            if (!flag) {
                this.intValue = 0;
            } else if (this.mode.is("Solid")) {
                this.priv_ifk();
            } else {
                String s = this.mode.getValue();
                switch (s) {
                    case "Matrix":
                        this.priv_ufk();
                        break;
                    case "MetaHVH":
                        this.priv_vfk();
                        break;
                    case "FunTime":
                        this.priv_gfk();
                        break;
                    case "Grim Old":
                        this.priv_efk();
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.intValue = 0;
    }
}
