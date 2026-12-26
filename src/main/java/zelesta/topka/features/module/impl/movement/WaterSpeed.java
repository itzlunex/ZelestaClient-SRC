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
    private final TimerUtil timerUtil = new TimerUtil();
    private final TimerUtil timerUtil2 = new TimerUtil();
    private boolean flag;
    private double doubleValue = 1.12;

    public static WaterSpeed get() {
        return Modules.get(WaterSpeed.class);
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.world != null) {
            if (this.mode.is("Dolphin's Grace")) {
                if (mc.player.isTouchingWater()) {
                    mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.DOLPHINS_GRACE, 40, this.graceAmplifier.getValue().intValue(), false, false, false));
                } else if (mc.player.hasStatusEffect(StatusEffects.DOLPHINS_GRACE)) {
                    mc.player.removeStatusEffect(StatusEffects.DOLPHINS_GRACE);
                }
            } else if (mc.player.isTouchingWater() || mc.player.isInLava()) {
                String s = this.mode.getValue();
                switch (s) {
                    case "Matrix":
                        this.priv_lfy();
                        break;
                    case "FunTime":
                        this.priv_mfy();
                        break;
                    case "Intave":
                        this.priv_nfy();
                        break;
                    case "HVH":
                        this.priv_yfy();
                        break;
                    case "MetaHvH":
                        this.priv_aafy();
                        break;
                    case "MetaHvH2":
                        this.priv_bfz();
                        break;
                    default:
                        Vec3d vec3d = mc.player.getVelocity();
                        mc.player
                            .setVelocity(
                                vec3d.x * (double)this.multiplier.getValue().floatValue(),
                                vec3d.y + (double)this.verticalBoost.getValue().floatValue(),
                                vec3d.z * (double)this.multiplier.getValue().floatValue()
                            );
                }
            }
        }
    }

    private void priv_nfy() {
        if (mc.player.hurtTime > 0) {
            Vec3d vec3d = mc.player.getVelocity();
            mc.player.setVelocity(vec3d.x * 1.02, vec3d.y, vec3d.z * 1.02);
        }
    }

    private void priv_yfy() {
        if (MovementUtil.isMoving()) {
            Vec2f vec2f = mc.player.input.getMovementInput();
            float f = vec2f.y;
            float f1 = vec2f.x;
            float f2 = mc.player.getYaw();
            if (f < 0.0F) {
                f2 += 180.0F;
            }

            float f3 = f < 0.0F ? -0.5F : (f > 0.0F ? 0.5F : 1.0F);
            if (f1 > 0.0F) {
                f2 -= 90.0F * f3;
            } else if (f1 < 0.0F) {
                f2 += 90.0F * f3;
            }

            double d0 = Math.toRadians((double)f2);
            double d1 = this.hvhSpeed.getValue().doubleValue();
            mc.player.setVelocity(-Math.sin(d0) * d1, mc.player.getVelocity().y, Math.cos(d0) * d1);
        }
    }

    private void priv_aafy() {
        if (mc.player.isAlive() && mc.player.isTouchingWater()) {
            double d0 = this.waterBoost.getValue() ? this.doubleValue : 1.188;
            if (this.waterBoost.getValue() && MovementUtil.isMoving()) {
                if (this.boostMode.is("Auto")) {
                    if (this.timerUtil2.isReached(1000L)) {
                        this.doubleValue = 1.1;
                        this.flag = true;
                        this.timerUtil2.reset();
                    }

                    if (this.flag) {
                        double d1 = this.priv_bbfy();
                        d0 *= d1;
                        this.flag = false;
                        this.doubleValue = 1.12;
                    }
                } else if (this.timerUtil.isReached((long)(this.boostInterval.getValue() * 1000.0F))) {
                    double d2 = this.priv_bbfy();
                    d0 *= d2;
                    this.timerUtil.reset();
                    this.doubleValue = 1.12;
                } else {
                    d0 *= this.priv_afz();
                }
            }

            Vec3d vec3d = mc.player.getVelocity();
            mc.player.setVelocity(vec3d.x * d0, vec3d.y, vec3d.z * d0);
        }
    }

    private void priv_bfz() {
        if ((mc.player.isTouchingWater() || mc.player.isInLava()) && MovementUtil.isMoving()) {
            String s = mc.player.getMainHandStack().getName().getString();
            String s1 = mc.player.getOffHandStack().getName().getString();
            boolean flagx = s.contains("Талисман Венома") || s1.contains("Талисман Венома");
            boolean flag1 = s.contains("Шар Геракла 2") || s1.contains("Шар Геракла 2");
            boolean flag2 = s.contains("Ломтик Дыни") || s1.contains("Ломтик Дыни");
            StatusEffectInstance statuseffectinstance = mc.player.getStatusEffect(StatusEffects.SPEED);
            StatusEffectInstance statuseffectinstance1 = mc.player.getStatusEffect(StatusEffects.SLOWNESS);
            float f = 0.59F;
            if (statuseffectinstance != null) {
                int i = statuseffectinstance.getAmplifier();
                if (flag2 && i == 1) {
                    f = 0.6837F;
                } else if (i >= 2) {
                    f = 0.6962F;
                    if (flagx) {
                        f *= 1.25F;
                    }

                    if (flag1) {
                        f *= 1.2F;
                    }
                } else if (i == 1) {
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

            if (statuseffectinstance1 != null) {
                f *= 0.85F;
            }

            double d0 = Math.toRadians((double)mc.player.getYaw());
            mc.player.setVelocity(-Math.sin(d0) * (double)f, mc.player.getVelocity().y, Math.cos(d0) * (double)f);
        }
    }

    private void priv_mfy() {
        if (mc.player.hurtTime <= 0) {
            Vec3d vec3d = mc.player.getVelocity();
            mc.player.setVelocity(vec3d.x * 1.011, vec3d.y, vec3d.z * 1.011);
            if (mc.player.hasStatusEffect(StatusEffects.SPEED)) {
                vec3d = mc.player.getVelocity();
                mc.player.setVelocity(vec3d.x * 1.1270499974489212, vec3d.y, vec3d.z * 1.1270499974489212);
            }
        }
    }

    private void priv_lfy() {
        if (!this.withSpeedPotion.getValue() || mc.player.hasStatusEffect(StatusEffects.SPEED)) {
            MovementUtil.setSpeed((double)this.matrixSpeed.getValue().floatValue());
            double d0 = mc.player.age % 2 == 0 ? 0.01 : -0.001;
            Vec3d vec3d = mc.player.getVelocity();
            mc.player.setVelocity(vec3d.x, vec3d.y + d0, vec3d.z);
        }
    }

    private double priv_bbfy() {
        StatusEffectInstance statuseffectinstance = mc.player.getStatusEffect(StatusEffects.SPEED);
        if (statuseffectinstance == null) {
            return 4.0;
        } else {
            int i = statuseffectinstance.getAmplifier();
            if (i >= 2) {
                return 4.0;
            } else {
                return i == 1 ? 3.0 : 2.0;
            }
        }
    }

    private double priv_afz() {
        StatusEffectInstance statuseffectinstance = mc.player.getStatusEffect(StatusEffects.SPEED);
        if (statuseffectinstance == null) {
            return 1.0;
        } else {
            int i = statuseffectinstance.getAmplifier();
            if (i >= 2) {
                return 1.07;
            } else {
                return i == 1 ? 1.09 : 1.02;
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (mc.player != null && mc.player.hasStatusEffect(StatusEffects.DOLPHINS_GRACE)) {
            mc.player.removeStatusEffect(StatusEffects.DOLPHINS_GRACE);
        }

        this.flag = false;
        this.doubleValue = 1.12;
    }
}
