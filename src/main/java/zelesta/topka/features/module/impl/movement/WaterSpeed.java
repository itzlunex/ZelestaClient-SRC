package zelesta.topka.features.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.utils.other.TimerUtil;
import zelesta.topka.other.utils.player.MovementUtil;

@ModuleInfo(
    name = "Water Speed",
    category = Category.MOVEMENT,
    desc = "Faster movement in water"
)
@Environment(EnvType.CLIENT)
public class WaterSpeed extends Module {
    private final ModeSetting mode = new ModeSetting(this, "Mode", "Multiplier", "Dolphin's Grace", "Matrix", "FunTime", "Intave", "HVH", "MetaHvH", "MetaHvH2");
    private final NumberSetting multiplier = new NumberSetting(this, "Multiplier", 1.3F, 1.0F, 3.0F, 0.05F).setVisible(() -> this.mode.is("Multiplier"));
    private final NumberSetting verticalBoost = new NumberSetting(this, "Vertical boost", 0.1F, 0.0F, 0.5F, 0.01F).setVisible(() -> this.mode.is("Multiplier"));
    private final NumberSetting graceAmplifier = new NumberSetting(this, "Grace amplifier", 2.0F, 0.0F, 4.0F, 1.0F)
        .setVisible(() -> this.mode.is("Dolphin's Grace"));
    private final NumberSetting matrixSpeed = new NumberSetting(this, "Matrix speed", 1.0F, 0.1F, 5.0F, 0.1F).setVisible(() -> this.mode.is("Matrix"));
    private final BooleanSetting withSpeedPotion = new BooleanSetting(this, "With speed potion", true).setVisible(() -> this.mode.is("Matrix"));
    private final NumberSetting hvhSpeed = new NumberSetting(this, "HVH speed", 0.5F, 0.1F, 2.0F, 0.05F).setVisible(() -> this.mode.is("HVH"));
    private final BooleanSetting waterBoost = new BooleanSetting(this, "Water boost", true).setVisible(() -> this.mode.is("MetaHvH"));
    private final ModeSetting boostMode = new ModeSetting(this, "Boost mode", "Auto", "Manual")
        .setVisible(() -> this.mode.is("MetaHvH") && this.waterBoost.getValue());
    private final NumberSetting boostInterval = new NumberSetting(this, "Boost interval", 0.6F, 0.1F, 1.0F, 0.1F)
        .setVisible(() -> this.mode.is("MetaHvH") && this.waterBoost.getValue());
    private final TimerUtil timerUtil8 = new TimerUtil();
    private final TimerUtil timerUtil9 = new TimerUtil();
    private boolean flag91;
    private double doubleValue16 = 1.12;

    public static WaterSpeed get() {
        return Modules.get(WaterSpeed.class);
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null) {
            if (this.mode.is("Dolphin's Grace")) {
                if (mc.player.isTouchingWater()) {
                    mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.DOLPHINS_GRACE, 40, this.graceAmplifier.getValue().intValue(), false, false, false));
                } else if (mc.player.hasStatusEffect(StatusEffects.DOLPHINS_GRACE)) {
                    mc.player.removeStatusEffect(StatusEffects.DOLPHINS_GRACE);
                }
            } else if (mc.player.isTouchingWater() || mc.player.isInLava()) {
                String mode = this.mode.getValue();
                switch (mode) {
                    case "Matrix":
                        this.tickMatrix();
                        break;
                    case "FunTime":
                        this.tickFunTime();
                        break;
                    case "Intave":
                        this.boostWhenHurt();
                        break;
                    case "HVH":
                        this.tickHvh();
                        break;
                    case "MetaHvH":
                        this.tickMetaHvh();
                        break;
                    case "MetaHvH2":
                        this.tickMetaHvh2();
                        break;
                    default:
                        Vec3d velocity = mc.player.getVelocity();
                        mc.player
                            .setVelocity(
                                velocity.x * (double)this.multiplier.getValue().floatValue(),
                                velocity.y + (double)this.verticalBoost.getValue().floatValue(),
                                velocity.z * (double)this.multiplier.getValue().floatValue()
                            );
                }
            }
        }
    }

    private void boostWhenHurt() {
        if (mc.player.hurtTime > 0) {
            Vec3d velocity = mc.player.getVelocity();
            mc.player.setVelocity(velocity.x * 1.02, velocity.y, velocity.z * 1.02);
        }
    }

    private void tickHvh() {
        if (MovementUtil.isMoving()) {
            Vec2f movementInput = mc.player.input.getMovementInput();
            float y = movementInput.y;
            float x = movementInput.x;
            float yaw = mc.player.getYaw();
            if (y < 0.0F) {
                yaw += 180.0F;
            }

            float f3 = y < 0.0F ? -0.5F : (y > 0.0F ? 0.5F : 1.0F);
            if (x > 0.0F) {
                yaw -= 90.0F * f3;
            } else if (x < 0.0F) {
                yaw += 90.0F * f3;
            }

            double yaw2 = Math.toRadians((double)yaw);
            double hvhSpeed = this.hvhSpeed.getValue().doubleValue();
            mc.player.setVelocity(-Math.sin(yaw2) * hvhSpeed, mc.player.getVelocity().y, Math.cos(yaw2) * hvhSpeed);
        }
    }

    private void tickMetaHvh() {
        if (mc.player.isAlive() && mc.player.isTouchingWater()) {
            double d0 = this.waterBoost.getValue() ? this.doubleValue16 : 1.188;
            if (this.waterBoost.getValue() && MovementUtil.isMoving()) {
                if (this.boostMode.is("Auto")) {
                    if (this.timerUtil9.isReached(1000L)) {
                        this.doubleValue16 = 1.1;
                        this.flag91 = true;
                        this.timerUtil9.reset();
                    }

                    if (this.flag91) {
                        double speedPotionFactor = this.speedPotionFactor();
                        d0 *= speedPotionFactor;
                        this.flag91 = false;
                        this.doubleValue16 = 1.12;
                    }
                } else if (this.timerUtil8.isReached((long)(this.boostInterval.getValue() * 1000.0F))) {
                    double speedPotionFactor = this.speedPotionFactor();
                    d0 *= speedPotionFactor;
                    this.timerUtil8.reset();
                    this.doubleValue16 = 1.12;
                } else {
                    d0 *= this.speedPotionBonus();
                }
            }

            Vec3d velocity = mc.player.getVelocity();
            mc.player.setVelocity(velocity.x * d0, velocity.y, velocity.z * d0);
        }
    }

    private void tickMetaHvh2() {
        if ((mc.player.isTouchingWater() || mc.player.isInLava()) && MovementUtil.isMoving()) {
            String s = mc.player.getMainHandStack().getName().getString();
            String s1 = mc.player.getOffHandStack().getName().getString();
            boolean flagx = s.contains("Талисман Венома") || s1.contains("Талисман Венома");
            boolean flag1 = s.contains("Шар Геракла 2") || s1.contains("Шар Геракла 2");
            boolean flag2 = s.contains("Ломтик Дыни") || s1.contains("Ломтик Дыни");
            StatusEffectInstance statusEffect = mc.player.getStatusEffect(StatusEffects.SPEED);
            StatusEffectInstance statusEffect2 = mc.player.getStatusEffect(StatusEffects.SLOWNESS);
            float f = 0.59F;
            if (statusEffect != null) {
                int amplifier = statusEffect.getAmplifier();
                if (flag2 && amplifier == 1) {
                    f = 0.6837F;
                } else if (amplifier >= 2) {
                    f = 0.6962F;
                    if (flagx) {
                        f *= 1.25F;
                    }

                    if (flag1) {
                        f *= 1.2F;
                    }
                } else if (amplifier == 1) {
                    f = 0.6372F;
                    if (flagx) {
                        f *= 1.25F;
                    }

                    if (flag1) {
                        f *= 1.2F;
                    }
                } else {
                    f = 0.59F;
                    if (flagx) {
                        f *= 1.25F;
                    }
                }
            } else {
                f = 0.4012F;
            }

            if (statusEffect2 != null) {
                f *= 0.85F;
            }

            double yaw = Math.toRadians((double)mc.player.getYaw());
            mc.player.setVelocity(-Math.sin(yaw) * (double)f, mc.player.getVelocity().y, Math.cos(yaw) * (double)f);
        }
    }

    private void tickFunTime() {
        if (mc.player.hurtTime <= 0) {
            Vec3d velocity = mc.player.getVelocity();
            mc.player.setVelocity(velocity.x * 1.011, velocity.y, velocity.z * 1.011);
            if (mc.player.hasStatusEffect(StatusEffects.SPEED)) {
                velocity = mc.player.getVelocity();
                mc.player.setVelocity(velocity.x * 1.1270499974489212, velocity.y, velocity.z * 1.1270499974489212);
            }
        }
    }

    private void tickMatrix() {
        if (!this.withSpeedPotion.getValue() || mc.player.hasStatusEffect(StatusEffects.SPEED)) {
            MovementUtil.setSpeed((double)this.matrixSpeed.getValue().floatValue());
            double d0 = mc.player.age % 2 == 0 ? 0.01 : -0.001;
            Vec3d velocity = mc.player.getVelocity();
            mc.player.setVelocity(velocity.x, velocity.y + d0, velocity.z);
        }
    }

    private double speedPotionFactor() {
        StatusEffectInstance statusEffect = mc.player.getStatusEffect(StatusEffects.SPEED);
        if (statusEffect == null) {
            return 4.0;
        } else {
            int amplifier = statusEffect.getAmplifier();
            if (amplifier >= 2) {
                return 4.0;
            } else {
                return amplifier == 1 ? 3.0 : 2.0;
            }
        }
    }

    private double speedPotionBonus() {
        StatusEffectInstance statusEffect = mc.player.getStatusEffect(StatusEffects.SPEED);
        if (statusEffect == null) {
            return 1.0;
        } else {
            int amplifier = statusEffect.getAmplifier();
            if (amplifier >= 2) {
                return 1.07;
            } else {
                return amplifier == 1 ? 1.09 : 1.02;
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (mc.player != null && mc.player.hasStatusEffect(StatusEffects.DOLPHINS_GRACE)) {
            mc.player.removeStatusEffect(StatusEffects.DOLPHINS_GRACE);
        }

        this.flag91 = false;
        this.doubleValue16 = 1.12;
    }
}
