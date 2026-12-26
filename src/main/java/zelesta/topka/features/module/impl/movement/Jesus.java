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
    private int intValue51;

    public static Jesus get() {
        return Modules.get(Jesus.class);
    }

    private void tickFunTime() {
        if (!MovementUtil.isMoving()) {
            mc.player.setVelocity(Vec3d.ZERO);
        } else {
            this.intValue51 = (this.intValue51 + 1) % 3;
            double funtimeSpeed = (double)this.funtimeSpeed.getValue().floatValue();
            double yaw = Math.toRadians((double)mc.player.getYaw());
            double d2 = -Math.sin(yaw) * funtimeSpeed;
            double d3 = Math.cos(yaw) * funtimeSpeed;

            double d4 = switch (this.intValue51) {
                case 0 -> 0.05;
                case 2 -> -0.05;
                default -> 0.0;
            };
            mc.player.setVelocity(d2, d4, d3);
        }
    }

    private int effectLevel(RegistryEntry<StatusEffect> speed) {
        StatusEffectInstance statusEffect = mc.player.getStatusEffect(speed);
        return statusEffect == null ? 0 : statusEffect.getAmplifier() + 1;
    }

    private void tickMetaHvh() {
        float speed = this.liquidSpeed(0.47F);
        if (MovementUtil.isMoving()) {
            MovementUtil.setSpeed((double)speed);
        } else {
            Vec3d velocity = mc.player.getVelocity();
            mc.player.setVelocity(0.0, velocity.y, 0.0);
        }

        float verticalVelocity = mc.options.jumpKey.isPressed() ? 0.025F : 0.005F;
        this.setVerticalVelocity(verticalVelocity);
    }

    private float liquidSpeed(float var1) {
        int i = this.effectLevel(StatusEffects.SPEED);
        float f;
        if (this.isHoldingMelonSlice() && i >= 2) {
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

    private void setVerticalVelocity(float verticalVelocity) {
        Vec3d velocity = mc.player.getVelocity();
        mc.player.setVelocity(velocity.x, (double)verticalVelocity, velocity.z);
    }

    private boolean isHoldingMelonSlice() {
        String s = mc.player.getOffHandStack().getName().getString();
        return s.contains("Ломтик Дыни") || s.contains("Melon Slice");
    }

    private void tickGrimOld() {
        Vec3d velocity = mc.player.getVelocity();
        float grimOldSpeed = this.grimOldSpeed.getValue();
        mc.player.setVelocity(velocity.x * (double)grimOldSpeed, 0.01, velocity.z * (double)grimOldSpeed);
        velocity = mc.player.getVelocity();
        mc.player.setVelocity(velocity.x * (double)grimOldSpeed, 0.0, velocity.z * (double)grimOldSpeed);
        velocity = mc.player.getVelocity();
        mc.player.setVelocity(velocity.x * (double)grimOldSpeed, -0.1, velocity.z * (double)grimOldSpeed);
        velocity = mc.player.getVelocity();
        mc.player.setVelocity(velocity.x * (double)grimOldSpeed, 0.035, velocity.z * (double)grimOldSpeed);
        mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
        mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.STOP_SPRINTING));
    }

    private void tickMatrix() {
        float speed = this.liquidSpeed(0.44F);
        if (MovementUtil.isMoving()) {
            MovementUtil.setSpeed((double)speed);
        } else {
            Vec3d velocity = mc.player.getVelocity();
            mc.player.setVelocity(0.0, velocity.y, 0.0);
        }

        float verticalVelocity = mc.options.jumpKey.isPressed() ? 0.019F : 0.003F;
        this.setVerticalVelocity(verticalVelocity);
    }

    private void tickSolid() {
        if (!mc.player.isInLava() && !mc.options.sneakKey.isPressed()) {
            Vec3d velocity = mc.player.getVelocity();
            if (mc.options.jumpKey.isPressed()) {
                mc.player.setVelocity(velocity.x, 0.28, velocity.z);
            } else if (mc.player.isTouchingWater()) {
                mc.player.setVelocity(velocity.x, velocity.y > 0.0 ? velocity.y : 0.0, velocity.z);
                mc.player.setOnGround(true);
                mc.player.fallDistance = 0.0;
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null) {
            boolean flag = mc.player.isTouchingWater() || mc.player.isInLava();
            if (!flag) {
                this.intValue51 = 0;
            } else if (this.mode.is("Solid")) {
                this.tickSolid();
            } else {
                String mode = this.mode.getValue();
                switch (mode) {
                    case "Matrix":
                        this.tickMatrix();
                        break;
                    case "MetaHVH":
                        this.tickMetaHvh();
                        break;
                    case "FunTime":
                        this.tickFunTime();
                        break;
                    case "Grim Old":
                        this.tickGrimOld();
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.intValue51 = 0;
    }
}
