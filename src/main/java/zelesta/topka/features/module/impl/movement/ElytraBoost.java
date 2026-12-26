package zelesta.topka.features.module.impl.movement;

import java.util.Iterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.Hand;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.AttackEvent;
import zelesta.topka.other.manager.event_impl.MotionEvent;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.other.StopwatchTimer;
import zelesta.topka.other.utils.other.TimerSpeedImpl;
import zelesta.topka.other.utils.player.ElytraFlightController;
import zelesta.topka.other.utils.player.InventoryUtil;
import zelesta.topka.other.utils.player.MovementUtil;

@ModuleInfo(
    name = "Elytra Boost",
    category = Category.MOVEMENT,
    desc = "Elytra speed booster"
)
@Environment(EnvType.CLIENT)
public class ElytraBoost extends Module {
    private static volatile boolean nativeModuleGate = true;
    private static final int[] INT_VALUES = new int[]{-45, 45, 135, -135};
    private static final int[] INT_VALUES_2 = new int[]{-45, 45};
    public final NumberSetting boost = new NumberSetting(this, "Firework thrust", 2.0F, 1.0F, 5.0F, 0.1F);
    public final ModeSetting mode = new ModeSetting(
        this, "Mode", "Firework", "Boost", "Packet", "HolyWorld", "ReallyWorld", "Grim", "Spooky", "Bravo", "Custom"
    );
    private final ModeSetting speedMode = new ModeSetting(this, "Speed mode", "Off", "Multiplier", "Capped").setVisible(() -> this.mode.is("Firework"));
    private final NumberSetting multiplier = new NumberSetting(this, "Multiplier", 1.5F, 1.0F, 5.0F, 0.05F)
        .setVisible(() -> this.mode.is("Firework") && !this.speedMode.is("Off"));
    private final BooleanSetting speedLimit = new BooleanSetting(this, "Speed limit", true).setVisible(() -> this.mode.is("Boost"));
    private final NumberSetting maxSpeed = new NumberSetting(this, "Max speed", 5.0F, 0.1F, 20.0F, 0.1F)
        .setVisible(
            () -> this.mode.is("Firework") && (this.speedMode.is("Capped") || this.speedMode.is("Multiplier"))
                    || this.mode.is("Boost") && this.speedLimit.getValue()
        );
    private final NumberSetting fireworkDelay = new NumberSetting(this, "Firework delay", 500.0F, 100.0F, 2000.0F, 50.0F)
        .setVisible(() -> this.mode.is("Firework"));
    private final BooleanSetting doubleTap = new BooleanSetting(this, "Double tap", false).setVisible(() -> this.mode.is("Firework"));
    private final BooleanSetting autoDisable = new BooleanSetting(this, "Auto disable", true);
    private final NumberSetting disableAfter = new NumberSetting(this, "Disable after", 5.0F, 1.0F, 30.0F, 1.0F).setVisible(this.autoDisable::getValue);
    private final NumberSetting xzSpeed = new NumberSetting(this, "XZ speed", 1.55F, 0.1F, 10.0F, 0.05F)
        .setVisible(() -> this.mode.is("Firework") || this.mode.is("Boost") || this.mode.is("Packet") || this.mode.is("Custom"));
    private final NumberSetting ySpeed = new NumberSetting(this, "Y speed", 0.47F, 0.0F, 2.0F, 0.01F)
        .setVisible(() -> this.mode.is("Firework") || this.mode.is("Boost") || this.mode.is("Custom"));
    private final NumberSetting factor = new NumberSetting(this, "Factor", 1.5F, 0.1F, 50.0F, 0.1F).setVisible(() -> this.mode.is("Boost"));
    private final NumberSetting upSpeed = new NumberSetting(this, "Up speed", 1.0F, 0.01F, 5.0F, 0.01F).setVisible(() -> this.mode.is("Boost"));
    private final NumberSetting glide = new NumberSetting(this, "Glide", 1.0F, 0.0F, 2.0F, 0.05F).setVisible(() -> this.mode.is("Boost"));
    private final NumberSetting redeployInterval = new NumberSetting(this, "Redeploy interval", 1.0F, 0.1F, 5.0F, 0.1F).setVisible(() -> this.mode.is("Boost"));
    private final NumberSetting packetSpeed = new NumberSetting(this, "Packet speed", 1.0F, 0.0F, 10.0F, 0.05F).setVisible(() -> this.mode.is("Packet"));
    private final BooleanSetting verticalControl = new BooleanSetting(this, "Vertical control", true).setVisible(() -> this.mode.is("Packet"));
    private final BooleanSetting perAngleSpeed = new BooleanSetting(this, "Per angle speed", false).setVisible(() -> this.mode.is("Custom"));
    private final NumberSetting yaw05 = new NumberSetting(this, "Yaw 0-5°", 1.6F, 1.0F, 3.0F, 0.01F)
        .setVisible(() -> this.mode.is("Custom") && this.perAngleSpeed.getValue());
    private final NumberSetting yaw510 = new NumberSetting(this, "Yaw 5-10°", 1.62F, 1.0F, 3.0F, 0.01F)
        .setVisible(() -> this.mode.is("Custom") && this.perAngleSpeed.getValue());
    private final NumberSetting yaw1015 = new NumberSetting(this, "Yaw 10-15°", 1.65F, 1.0F, 3.0F, 0.01F)
        .setVisible(() -> this.mode.is("Custom") && this.perAngleSpeed.getValue());
    private final NumberSetting yaw1520 = new NumberSetting(this, "Yaw 15-20°", 1.68F, 1.0F, 3.0F, 0.01F)
        .setVisible(() -> this.mode.is("Custom") && this.perAngleSpeed.getValue());
    private final NumberSetting yaw2025 = new NumberSetting(this, "Yaw 20-25°", 1.74F, 1.0F, 3.0F, 0.01F)
        .setVisible(() -> this.mode.is("Custom") && this.perAngleSpeed.getValue());
    private final NumberSetting yaw2530 = new NumberSetting(this, "Yaw 25-30°", 1.8F, 1.0F, 3.0F, 0.01F)
        .setVisible(() -> this.mode.is("Custom") && this.perAngleSpeed.getValue());
    private final NumberSetting yaw3035 = new NumberSetting(this, "Yaw 30-35°", 1.8F, 1.0F, 3.0F, 0.01F)
        .setVisible(() -> this.mode.is("Custom") && this.perAngleSpeed.getValue());
    private final NumberSetting yaw3540 = new NumberSetting(this, "Yaw 35-40°", 1.8F, 1.0F, 3.0F, 0.01F)
        .setVisible(() -> this.mode.is("Custom") && this.perAngleSpeed.getValue());
    private final NumberSetting yaw4045 = new NumberSetting(this, "Yaw 40-45°", 1.82F, 1.0F, 3.0F, 0.01F)
        .setVisible(() -> this.mode.is("Custom") && this.perAngleSpeed.getValue());
    private final NumberSetting pitch05 = new NumberSetting(this, "Pitch 0-5°", 1.59F, 1.0F, 3.0F, 0.01F)
        .setVisible(() -> this.mode.is("Custom") && this.perAngleSpeed.getValue());
    private final NumberSetting pitch510 = new NumberSetting(this, "Pitch 5-10°", 1.6F, 1.0F, 3.0F, 0.01F)
        .setVisible(() -> this.mode.is("Custom") && this.perAngleSpeed.getValue());
    private final NumberSetting pitch1015 = new NumberSetting(this, "Pitch 10-15°", 1.61F, 1.0F, 3.0F, 0.01F)
        .setVisible(() -> this.mode.is("Custom") && this.perAngleSpeed.getValue());
    private final NumberSetting pitch1520 = new NumberSetting(this, "Pitch 15-20°", 1.62F, 1.0F, 3.0F, 0.01F)
        .setVisible(() -> this.mode.is("Custom") && this.perAngleSpeed.getValue());
    private final NumberSetting pitch2025 = new NumberSetting(this, "Pitch 20-25°", 1.68F, 1.0F, 3.0F, 0.01F)
        .setVisible(() -> this.mode.is("Custom") && this.perAngleSpeed.getValue());
    private final NumberSetting pitch2530 = new NumberSetting(this, "Pitch 25-30°", 1.74F, 1.0F, 3.0F, 0.01F)
        .setVisible(() -> this.mode.is("Custom") && this.perAngleSpeed.getValue());
    private final NumberSetting pitch3035 = new NumberSetting(this, "Pitch 30-35°", 1.95F, 1.0F, 3.0F, 0.01F)
        .setVisible(() -> this.mode.is("Custom") && this.perAngleSpeed.getValue());
    private final NumberSetting pitch3540 = new NumberSetting(this, "Pitch 35-40°", 2.0F, 1.0F, 3.0F, 0.01F)
        .setVisible(() -> this.mode.is("Custom") && this.perAngleSpeed.getValue());
    private final NumberSetting pitch4045 = new NumberSetting(this, "Pitch 40-45°", 2.2F, 1.0F, 3.0F, 0.01F)
        .setVisible(() -> this.mode.is("Custom") && this.perAngleSpeed.getValue());
    private final NumberSetting[] numberSettings = new NumberSetting[]{
        this.yaw05, this.yaw510, this.yaw1015, this.yaw1520, this.yaw2025, this.yaw2530, this.yaw3035, this.yaw3540, this.yaw4045
    };
    private final NumberSetting[] numberSettings2 = new NumberSetting[]{
        this.pitch05, this.pitch510, this.pitch1015, this.pitch1520, this.pitch2025, this.pitch2530, this.pitch3035, this.pitch3540, this.pitch4045
    };
    private final ElytraFlightController elytraFlightController = new ElytraFlightController();
    private final StopwatchTimer stopwatchTimer = new StopwatchTimer();
    private final StopwatchTimer stopwatchTimer2 = new StopwatchTimer();
    private int intValue;
    private int intValue2;
    private float floatValue;
    private long longValue;

    public static ElytraBoost get() {
        return Modules.get(ElytraBoost.class);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent var1) {
        if (this.mode.is("HolyWorld") && mc.player != null && this.elytraFlightController.isActive()) {
            PlayerInput playerinput = var1.getInput();
            if (this.elytraFlightController.shouldJump() && !playerinput.jump()) {
                var1.setInput(
                    new PlayerInput(
                        playerinput.forward(),
                        playerinput.backward(),
                        playerinput.left(),
                        playerinput.right(),
                        true,
                        playerinput.sneak(),
                        playerinput.sprint()
                    )
                );
            }

            if (this.elytraFlightController.shouldSprint() && !playerinput.sprint()) {
                PlayerInput playerinput1 = var1.getInput();
                var1.setInput(
                    new PlayerInput(
                        playerinput1.forward(),
                        playerinput1.backward(),
                        playerinput1.left(),
                        playerinput1.right(),
                        playerinput1.jump(),
                        playerinput1.sneak(),
                        true
                    )
                );
            }
        }
    }

    private float priv_bbfd(float var1) {
        float f = Math.abs(var1);
        float f1;
        if (f > 90.0F) {
            f1 = 180.0F - f;
        } else {
            f1 = f;
        }

        float f2;
        if (f1 > 45.0F) {
            f2 = 90.0F - f1;
        } else {
            f2 = f1;
        }

        return f2;
    }

    private float priv_bfe(float var1, boolean var2) {
        int i = priv_cfe(var1, INT_VALUES);
        float f4;
        if (i != -1) {
            float f = Math.abs(MathHelper.wrapDegrees(var1) - (float)INT_VALUES[i]);
            float f1;
            if (!(f > 12.0F)) {
                if (f != 12.0F && !(12.0F > f)) {
                    f1 = 0.0F;
                } else {
                    f1 = 2.2F - f / 12.0F * 0.6F;
                }
            } else {
                f1 = 0.0F;
            }

            float f2 = Math.max(f1, getVariableSpeed(f));
            float f3;
            if (!var2) {
                f3 = f2;
            } else {
                f3 = Math.min(f2, 1.8F);
            }

            f4 = f3;
        } else {
            f4 = 1.6F;
        }

        return f4;
    }

    private float priv_afe(float var1, float var2, boolean var3, boolean var4) {
        float f4;
        if (!(Math.abs(var1) > 55.0F)) {
            float f = this.priv_tfe(var1, this.priv_bfe(var2, var4));
            float f1;
            if (!var3) {
                f1 = 1.6F;
            } else {
                f1 = 1.65F;
            }

            float f2 = Math.max(f1, f);
            float f3;
            if (!var3) {
                f3 = 2.2F;
            } else {
                f3 = 1.9F;
            }

            f4 = Math.min(f2, f3);
        } else {
            f4 = 1.55F;
        }

        return f4;
    }

    private float priv_aafd(float var1) {
        int i;
        if ((int)(var1 / 5.0F) < this.numberSettings2.length) {
            i = (int)(var1 / 5.0F);
        } else {
            i = this.numberSettings2.length + -1;
        }

        return this.numberSettings2[i < 0 ? 0 : i].getValue();
    }

    private float priv_yfd(float var1) {
        int i;
        if ((int)(var1 / 5.0F) < this.numberSettings.length) {
            i = (int)(var1 / 5.0F);
        } else {
            i = this.numberSettings.length + -1;
        }

        return this.numberSettings[i < 0 ? 0 : i].getValue();
    }

    private float priv_tfe(float var1, float var2) {
        int i = priv_cfe(var1, INT_VALUES_2);
        float f;
        if (i == -1) {
            f = var2;
        } else {
            float f1 = Math.abs(Math.abs(var1) - (float)Math.abs(INT_VALUES_2[i]));
            float f2;
            if (!(f1 > 30.0F)) {
                if (f1 != 30.0F) {
                    if (30.0F > f1) {
                        f2 = (1.0F - f1 / 30.0F) * 0.4F + var2;
                    } else {
                        f2 = var2;
                    }
                } else {
                    f2 = var2;
                }
            } else {
                f2 = var2;
            }

            f = f2;
        }

        return f;
    }

    private static int priv_cfe(float var0, int[] var1) {
        float f = Float.MAX_VALUE;
        int i = 0;
        int j = -1;

        while (i < var1.length) {
            float f1 = Math.abs(MathHelper.wrapDegrees(var0) - (float)var1[i]);
            float f2;
            int k;
            if (f1 > f) {
                f2 = f;
                k = 1;
            } else if (f1 == f) {
                f2 = f;
                k = 0;
            } else if (f > f1) {
                int j1 = !(f > f1) ? 1 : -1;
                f2 = f1;
                k = j1;
            } else {
                int l = !(f > f1) ? 1 : -1;
                f2 = f;
                k = l;
            }

            int i1 = k < 0 ? i : j;
            int k1 = i + 1;
            f = f2;
            i = k1;
            j = i1;
        }

        return j;
    }

    @Subscribe
    public void onMotion(MotionEvent var1) {
        if (this.mode.is("Packet") && mc.player != null && mc.player.isGliding()) {
            var1.cancel();
        }
    }

    private Vec3d priv_ife() {
        Vec2f vec2f = mc.player.input.getMovementInput();
        float f = vec2f.x;
        if (!(f > 0.0F) && f == 0.0F) {
            float f1 = vec2f.y;
            if (!(f1 > 0.0F) && f1 == 0.0F) {
                return Vec3d.ZERO;
            }
        }

        float f2 = mc.player.getYaw();
        float f3 = vec2f.y;
        float f5;
        if (!(f3 > 0.0F) && f3 == 0.0F) {
            float f4 = vec2f.x;
            if (!(f4 > 0.0F) && f4 == 0.0F) {
                f5 = f2;
            } else {
                float f6;
                if (!(vec2f.x > 0.0F)) {
                    f6 = 90.0F;
                } else {
                    f6 = -90.0F;
                }

                f5 = f2 + f6;
            }
        } else {
            float f8;
            label66: {
                float f9;
                label65: {
                    label64: {
                        if (!(vec2f.x > 0.0F)) {
                            float f7 = vec2f.x;
                            if (f7 > 0.0F) {
                                f8 = f2;
                                break label66;
                            }

                            if (f7 == 0.0F) {
                                f8 = f2;
                                break label66;
                            }

                            if (!(0.0F > f7)) {
                                f8 = f2;
                                break label66;
                            }

                            if (!(vec2f.y > 0.0F)) {
                                break label64;
                            }
                        } else if (vec2f.y > 0.0F) {
                            break label64;
                        }

                        f9 = 45.0F;
                        break label65;
                    }

                    f9 = -45.0F;
                }

                f8 = f2 + f9;
            }

            float f10 = vec2f.y;
            if (!(f10 > 0.0F)) {
                if (f10 != 0.0F) {
                    if (0.0F > f10) {
                        f5 = f8 + 180.0F;
                    } else {
                        f5 = f8;
                    }
                } else {
                    f5 = f8;
                }
            } else {
                f5 = f8;
            }
        }

        double d0 = Math.toRadians((double)f5);
        return new Vec3d(-Math.sin(d0), 0.0, Math.cos(d0));
    }

    private boolean priv_xfe() {
        return mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA);
    }

    private float priv_ufe() {
        Vec2f vec2f = mc.player.input.getMovementInput();
        float f = mc.player.getYaw();
        float f1 = vec2f.y;
        float f2;
        if (!(f1 > 0.0F)) {
            if (f1 != 0.0F) {
                if (0.0F > f1) {
                    f2 = f + 180.0F;
                } else {
                    f2 = f;
                }
            } else {
                f2 = f;
            }
        } else {
            f2 = f;
        }

        float f3 = vec2f.y;
        float f4;
        if (!(f3 > 0.0F) && f3 != 0.0F && 0.0F > f3) {
            f4 = -0.5F;
        } else if (!(vec2f.y > 0.0F)) {
            f4 = 1.0F;
        } else {
            f4 = 0.5F;
        }

        float f6;
        if (!(vec2f.x > 0.0F)) {
            float f5 = vec2f.x;
            if (!(f5 > 0.0F)) {
                if (f5 != 0.0F) {
                    if (0.0F > f5) {
                        f6 = f2 + f4 * 90.0F;
                    } else {
                        f6 = f2;
                    }
                } else {
                    f6 = f2;
                }
            } else {
                f6 = f2;
            }
        } else {
            f6 = f2 - f4 * 90.0F;
        }

        return f6;
    }

    private void priv_jfe() {
        if (mc.player.isGliding()) {
            this.priv_hfe();
        }
    }

    private void priv_hfe() {
        if (mc.player.isGliding()) {
            if (this.autoDisable.getValue() && this.stopwatchTimer2.finished((double)(this.disableAfter.getValue().longValue() * 1000L))) {
                this.setEnabled(false);
            } else {
                if (!this.speedMode.is("Multiplier")) {
                    if (this.speedMode.is("Capped")) {
                        Vec3d vec3d = mc.player.getVelocity();
                        double d1 = vec3d.x;
                        double d2 = vec3d.x;
                        double d3 = vec3d.z;
                        double d4 = vec3d.z;
                        double d0 = Math.sqrt(d4 * d3 + d2 * d1);
                        if (!(d0 > (double)this.maxSpeed.getValue().floatValue())) {
                            if (d0 > 0.01) {
                                mc.player
                                    .setVelocity(
                                        vec3d.x * (double)this.multiplier.getValue().floatValue(),
                                        vec3d.y,
                                        vec3d.z * (double)this.multiplier.getValue().floatValue()
                                    );
                            }
                        } else {
                            float f = this.maxSpeed.getValue();
                            mc.player.setVelocity(vec3d.x * ((double)f / d0), vec3d.y, vec3d.z * ((double)f / d0));
                        }
                    }
                } else {
                    Vec3d vec3d1 = mc.player.getVelocity();
                    double d6 = vec3d1.x;
                    double d7 = vec3d1.x;
                    double d8 = vec3d1.z;
                    double d9 = vec3d1.z;
                    double d5 = Math.sqrt(d9 * d8 + d7 * d6);
                    float f1 = this.maxSpeed.getValue();
                    if (!(d5 > (double)f1) && d5 != (double)f1 && (double)f1 > d5) {
                        mc.player
                            .setVelocity(
                                vec3d1.x * (double)this.multiplier.getValue().floatValue(),
                                vec3d1.y,
                                vec3d1.z * (double)this.multiplier.getValue().floatValue()
                            );
                    }
                }

                if (this.stopwatchTimer.finished((double)this.fireworkDelay.getValue().longValue())) {
                    this.stopwatchTimer.reset();
                    if (InventoryUtil.getItemInHotBar(Items.FIREWORK_ROCKET) != -1 || mc.player.getOffHandStack().isOf(Items.FIREWORK_ROCKET)) {
                        this.priv_efe();
                        if (this.doubleTap.getValue()) {
                            this.priv_efe();
                        }
                    }
                }
            }
        } else {
            this.stopwatchTimer2.reset();
            this.stopwatchTimer.reset();
        }
    }

    private void priv_dfe() {
        TimerSpeedImpl.setSpeed(1.7F);
        if (this.intValue > 3) {
            int i = this.intValue;
            int j;
            if ((i & -2147483647) >= 0) {
                j = i & -2147483647;
            } else {
                j = ((i & -2147483647) - 1 | -2) + 1;
            }

            float f;
            if (j != 0) {
                f = -3.218644E26F;
            } else {
                mc.player.addVelocity(0.0, 0.03, 0.0);
                float f1;
                if (!mc.player.isOnGround()) {
                    f1 = -3.218644E26F;
                } else {
                    f1 = 1.9023206E17F;
                }

                f = f1;
            }

            Vec3d vec3d = this.priv_ife();
            mc.player.addVelocity(vec3d.x * (double)f, 0.0, vec3d.z * (double)f);
        }

        int k = this.intValue;
        int l;
        if ((k & -2147483647) >= 0) {
            l = k & -2147483647;
        } else {
            l = ((k & -2147483647) - 1 | -2) + 1;
        }

        if (l == 0 && mc.player.networkHandler != null) {
            TimerSpeedImpl.setSpeed(0.3F);
            mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
        }

        this.intValue++;
    }

    private void priv_zfe() {
        if (mc.player.isGliding() && this.priv_xfe()) {
            Vec3d vec3d = mc.player.getVelocity();
            double d0 = Math.hypot(vec3d.x, vec3d.z);
            double d1;
            if (!mc.options.jumpKey.isPressed()) {
                if (!mc.options.sneakKey.isPressed()) {
                    d1 = (double)this.glide.getValue().floatValue() * -0.08;
                } else {
                    d1 = (double)this.glide.getValue().floatValue() * -0.08 * 10.0;
                }
            } else {
                d1 = (double)this.upSpeed.getValue().floatValue();
            }

            double d2;
            if (!MovementUtil.isMoving()) {
                d2 = d0;
            } else {
                d2 = (double)(this.factor.getValue() / 20.0F) + d0;
            }

            double d3;
            if (!this.speedLimit.getValue()) {
                d3 = d2;
            } else if (d2 > (double)this.maxSpeed.getValue().floatValue()) {
                d3 = (double)this.maxSpeed.getValue().floatValue();
            } else {
                d3 = d2;
            }

            if (!MovementUtil.isMoving()) {
                mc.player.setVelocity(vec3d.x, d1, vec3d.z);
            } else {
                double d4 = Math.toRadians((double)mc.player.getYaw());
                mc.player.setVelocity(-Math.sin(d4) * d3, d1, d3 * Math.cos(d4));
            }

            mc.player.fallDistance = 0.0;
            if (!(d1 > 0.0)
                && d1 != 0.0
                && 0.0 > d1
                && mc.player.getPitch() > 0.0F
                && mc.player.age % Math.max(1, (int)(this.redeployInterval.getValue() * 20.0F)) == 0) {
                mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
            }
        }
    }

    private void priv_kfe() {
        this.elytraFlightController.update(mc);
        if (this.elytraFlightController.isActive() && (mc.player.isGliding() || !mc.player.isOnGround())) {
            mc.player.setPitch(this.elytraFlightController.targetPitch());
        }
    }

    private void priv_efe() {
        if (mc.player.getOffHandStack().isOf(Items.FIREWORK_ROCKET)) {
            InventoryUtil.sendSequencedPacket(var0 -> new PlayerInteractItemC2SPacket(Hand.OFF_HAND, var0, mc.player.getYaw(), mc.player.getPitch()));
        } else {
            int i = InventoryUtil.getItemInHotBar(Items.FIREWORK_ROCKET);
            if (i == -1) {
                return;
            }

            int j = mc.player.getInventory().getSelectedSlot();
            if (i != j) {
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(i));
            }

            InventoryUtil.sendSequencedPacket(var0 -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, var0, mc.player.getYaw(), mc.player.getPitch()));
            if (i != j) {
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(j));
            }
        }

        this.longValue = System.currentTimeMillis();
    }

    private void priv_qfe() {
        boolean flag = mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA);
        if (MovementUtil.isMoving()) {
            mc.player.setSprinting(true);
        }

        if (!mc.player.isOnGround() && !mc.player.isGliding() && flag && mc.player.networkHandler != null) {
            mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
            mc.player.startGliding();
        }

        if (mc.player.isOnGround()) {
            this.intValue2 = 16;
        }

        if (MovementUtil.isMoving() && !mc.player.isOnGround() && flag && this.intValue2 > 0) {
            mc.player.setYaw(this.priv_ufe());
            mc.player.setPitch(75.0F);
        }
    }

    private void priv_rfe() {
        double d0 = mc.player.fallDistance;
        if ((d0 > 1.0 || d0 != 1.0 && !(1.0 > d0)) && !mc.player.isGliding() && mc.interactionManager != null && mc.player.networkHandler != null) {
            Iterator i = mc.player.currentScreenHandler.slots.iterator();

            Object object;
            while (true) {
                if (!i.hasNext()) {
                    object = null;
                    break;
                }

                Object object1 = i.next();
                if (((Slot)object1).getStack().isOf(Items.ELYTRA)) {
                    object = object1;
                    break;
                }
            }

            if (object != null) {
                int k2;
                int prevSlot = mc.player.getInventory().getSelectedSlot();
                label34: {
                    int k = ((Slot)object).id;
                    if (k >= 36) {
                        int j1 = ((Slot)object).id;
                        if (j1 <= 44) {
                            int i2 = ((Slot)object).id;
                            k2 = i2 - 36;
                            break label34;
                        }
                    }

                    k2 = prevSlot;
                }

                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(k2));
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                if (mc.player.isSprinting() && MovementUtil.isMoving() && mc.player.checkGliding()) {
                    mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
                }

                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(prevSlot));
            }
        }
    }

    private void priv_sfe() {
        if (mc.player.isGliding() && this.priv_xfe()) {
            double d0;
            if (!this.verticalControl.getValue()) {
                d0 = 0.0;
            } else if (!mc.options.jumpKey.isPressed()) {
                if (!mc.options.sneakKey.isPressed()) {
                    d0 = 0.0;
                } else {
                    d0 = -0.062F;
                }
            } else {
                d0 = 0.062F;
            }

            Vec2f vec2f = mc.player.input.getMovementInput();
            float f = vec2f.y;
            float f1 = vec2f.x;
            double d1 = Math.sqrt((double)f1 * (double)f1 + (double)f * (double)f);
            double d2;
            double d3;
            if (d1 > 1.0E-4) {
                double d4 = Math.toRadians((double)mc.player.getYaw());
                double d5 = Math.sin(d4);
                double d6 = Math.cos(d4);
                float f2 = this.packetSpeed.getValue();
                double d7 = Math.cos(d4);
                double d8 = Math.sin(d4);
                float f3 = this.packetSpeed.getValue();
                double d13 = (double)f2 * (d5 * -((double)f / d1) + (double)f1 / d1 * d6);
                d2 = (double)f3 * ((double)f1 / d1 * d8 + d7 * ((double)f / d1));
                d3 = d13;
            } else {
                d2 = 0.0;
                d3 = 0.0;
            }

            double d9 = mc.player.getX();
            double d10 = mc.player.getY();
            double d11 = mc.player.getZ();
            mc.player.networkHandler.sendPacket(new PositionAndOnGround(d3 + d9, d0 + d10, d2 + d11, false, false));
            double d12 = Math.abs(d0);
            if (!(d12 > 1.0E-4) && d12 != 1.0E-4 && 1.0E-4 > d12) {
                int j = mc.player.age;
                if (j % 40 == 0) {
                    mc.player.networkHandler.sendPacket(new PositionAndOnGround(d3 + d9, d0 + d10 - 0.04, d2 + d11, false, false));
                }
            }

            mc.player.setPosition(d3 + d9, d0 + d10, d2 + d11);
            mc.player.setVelocity(0.0, 0.0, 0.0);
            mc.player.fallDistance = 0.0;
        }
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (nativeModuleGate && mc.player != null && mc.world != null) {
            String s = this.mode.getValue();
            int i = s.hashCode();
            int j;
            if (i <= 64369539) {
                if (i != 64369539) {
                    if (i != -1911998296) {
                        if (i != -1811896501) {
                            if (i != -495240450) {
                                if (i != 2228079) {
                                    j = -1;
                                } else if (!s.equals("Grim")) {
                                    j = -1;
                                } else {
                                    j = 2;
                                }
                            } else if (!s.equals("HolyWorld")) {
                                j = -1;
                            } else {
                                j = 0;
                            }
                        } else if (!s.equals("Spooky")) {
                            j = -1;
                        } else {
                            j = 3;
                        }
                    } else if (!s.equals("Packet")) {
                        j = -1;
                    } else {
                        j = 5;
                    }
                } else if (!s.equals("Boost")) {
                    j = -1;
                } else {
                    j = 4;
                }
            } else if (i != 64445546) {
                if (i != 935423623) {
                    if (i != 2029746065) {
                        j = -1;
                    } else if (!s.equals("Custom")) {
                        j = -1;
                    } else {
                        j = 7;
                    }
                } else if (!s.equals("ReallyWorld")) {
                    j = -1;
                } else {
                    j = 1;
                }
            } else {
                j = !s.equals("Bravo") ? -1 : 6;
            }

            if (Integer.compareUnsigned(j, 7) <= 0) {
                switch (j) {
                    case 0:
                    default:
                        this.priv_kfe();
                        break;
                    case 1:
                        this.priv_dfe();
                        break;
                    case 2:
                        this.priv_qfe();
                        break;
                    case 3:
                        this.priv_rfe();
                        break;
                    case 4:
                        this.priv_zfe();
                        break;
                    case 5:
                        this.priv_sfe();
                        break;
                    case 6:
                    case 7:
                        this.priv_jfe();
                }
            } else {
                this.priv_hfe();
            }
        }
    }

    public static float calcBoostSpeed(float var0, float var1, float var2) {
        return MathHelper.lerp(MathHelper.clamp(var2, 0.0F, 1.0F), var0, var1);
    }

    public static float getVariableSpeed(float var0) {
        return MathHelper.clamp(2.2F - Math.abs(var0) / 12.0F * 0.6F, 1.6F, 2.2F);
    }

    public Vec3d getFireworkBoost(Vec3d var1) {
        Vec3d vec3d;
        if (this.isEnabled() && mc.player != null) {
            float f = mc.player.getYaw();
            float f1 = mc.player.getPitch();
            AttackAura attackaura = AttackAura.get();
            float f2;
            float f3;
            if (attackaura == null) {
                f2 = f;
                f3 = f1;
            } else if (!attackaura.isEnabled()) {
                f2 = f;
                f3 = f1;
            } else if (AttackAura.target == null) {
                f2 = f;
                f3 = f1;
            } else {
                float f4 = attackaura.aimYaw;
                float f5 = attackaura.aimPitch;
                f2 = f4;
                f3 = f5;
            }

            float f6 = this.computeBoost(f2, f3);
            vec3d = new Vec3d(var1.x * (double)f6, var1.y * (double)f6, var1.z * (double)f6);
        } else {
            vec3d = var1;
        }

        return vec3d;
    }

    public float computeBoost(float var1, float var2) {
        float f;
        if (!(var2 > -75.0F) && var2 != -75.0F && -75.0F > var2) {
            f = 1.5F;
        } else if (!this.mode.is("Bravo")) {
            float f9;
            boolean flag;
            if (!this.mode.is("ReallyWorld")) {
                if (!this.mode.is("Custom")) {
                    return this.boost.getValue();
                }

                float f5;
                float f6;
                if (this.perAngleSpeed.getValue()) {
                    float f1 = this.priv_bbfd(MathHelper.wrapDegrees(var1));
                    float f2 = this.priv_bbfd(Math.abs(var2));
                    float f3 = this.priv_yfd(f1);
                    float f4 = this.priv_aafd(f2);
                    f5 = f3;
                    f6 = f4;
                } else {
                    float f7 = this.xzSpeed.getValue();
                    float f8 = this.ySpeed.getValue();
                    f5 = f7;
                    f6 = f8;
                }

                f9 = Math.max(f5, f6);
                flag = false;
            } else {
                f9 = this.priv_afe(var2, var1, false, true);
                flag = false;
            }

            if (!flag) {
                f = f9;
            } else {
                f = 0.0F;
            }
        } else {
            f = 1.8F;
        }

        return f;
    }

    public static float calcBoostPitch(float var0, float var1, float var2) {
        return MathHelper.clamp(MathHelper.lerp(MathHelper.clamp(var2, 0.0F, 1.0F), var0, var1), -90.0F, 90.0F);
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (mc.player != null && !var1.isSend() && var1.getPacket() instanceof PlayerPositionLookS2CPacket) {
            if (!this.mode.is("ReallyWorld")) {
                if (this.mode.is("Firework") || this.mode.is("Boost")) {
                    this.floatValue = 0.0F;
                }
            } else {
                int i = this.intValue;
                int j;
                if ((i & -2147483647) >= 0) {
                    j = i & -2147483647;
                } else {
                    j = ((i & -2147483647) - 1 | -2) + 1;
                }

                if (j == 1) {
                    this.intValue++;
                }

                TimerSpeedImpl.resetSpeed();
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.elytraFlightController.reset();
        TimerSpeedImpl.resetSpeed();
        this.intValue = 0;
        this.intValue2 = 0;
        this.floatValue = 0.0F;
        this.longValue = 0L;
    }

    @Subscribe
    public void onAttack(AttackEvent var1) {
        if (this.autoDisable.getValue() && var1.getTarget() instanceof PlayerEntity) {
            this.setEnabled(false);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.elytraFlightController.reset();
        TimerSpeedImpl.resetSpeed();
        this.intValue = 0;
        this.intValue2 = 0;
        this.floatValue = 0.0F;
        this.longValue = 0L;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.stopwatchTimer.reset();
        this.stopwatchTimer2.reset();
        this.elytraFlightController.reset();
        this.intValue = 0;
        this.intValue2 = 0;
        this.floatValue = 0.0F;
        this.longValue = 0L;
    }
}
