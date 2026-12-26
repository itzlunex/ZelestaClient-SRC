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
    private final StopwatchTimer stopwatchTimer6 = new StopwatchTimer();
    private final StopwatchTimer stopwatchTimer7 = new StopwatchTimer();
    private int intValue35;
    private int intValue36;
    private float floatValue5;
    private long lastTime13;

    public static ElytraBoost get() {
        return Modules.get(ElytraBoost.class);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent moveInputEvent) {
        if (this.mode.is("HolyWorld") && mc.player != null && this.elytraFlightController.isActive()) {
            PlayerInput input = moveInputEvent.getInput();
            if (this.elytraFlightController.shouldJump() && !input.jump()) {
                moveInputEvent.setInput(
                    new PlayerInput(
                        input.forward(),
                        input.backward(),
                        input.left(),
                        input.right(),
                        true,
                        input.sneak(),
                        input.sprint()
                    )
                );
            }

            if (this.elytraFlightController.shouldSprint() && !input.sprint()) {
                PlayerInput input2 = moveInputEvent.getInput();
                moveInputEvent.setInput(
                    new PlayerInput(
                        input2.forward(),
                        input2.backward(),
                        input2.left(),
                        input2.right(),
                        input2.jump(),
                        input2.sneak(),
                        true
                    )
                );
            }
        }
    }

    private float foldYaw(float yaw) {
        float yaw2 = Math.abs(yaw);
        float yaw3;
        if (yaw2 > 90.0F) {
            yaw3 = 180.0F - yaw2;
        } else {
            yaw3 = yaw2;
        }

        float yaw4;
        if (yaw3 > 45.0F) {
            yaw4 = 90.0F - yaw3;
        } else {
            yaw4 = yaw3;
        }

        return yaw4;
    }

    private float yawBoost(float yaw, boolean var2) {
        int i = nearestAngleIndex(yaw, INT_VALUES);
        float f4;
        if (i != -1) {
            float f = Math.abs(MathHelper.wrapDegrees(yaw) - (float)INT_VALUES[i]);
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

    private float combinedBoost(float pitch, float yaw, boolean var3, boolean var4) {
        float f4;
        if (!(Math.abs(pitch) > 55.0F)) {
            float f = this.interpolateYawBoost(pitch, this.yawBoost(yaw, var4));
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

    private float pitchSettingAt(float var1) {
        int i;
        if ((int)(var1 / 5.0F) < this.numberSettings2.length) {
            i = (int)(var1 / 5.0F);
        } else {
            i = this.numberSettings2.length + -1;
        }

        return this.numberSettings2[i < 0 ? 0 : i].getValue();
    }

    private float yawSettingAt(float var1) {
        int i;
        if ((int)(var1 / 5.0F) < this.numberSettings.length) {
            i = (int)(var1 / 5.0F);
        } else {
            i = this.numberSettings.length + -1;
        }

        return this.numberSettings[i < 0 ? 0 : i].getValue();
    }

    private float interpolateYawBoost(float yaw, float var2) {
        int i = nearestAngleIndex(yaw, INT_VALUES_2);
        float f;
        if (i == -1) {
            f = var2;
        } else {
            float f1 = Math.abs(Math.abs(yaw) - (float)Math.abs(INT_VALUES_2[i]));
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

    private static int nearestAngleIndex(float yaw, int[] var1) {
        float maxValue = Float.MAX_VALUE;
        int i = 0;
        int j = -1;

        while (i < var1.length) {
            float maxValue2 = Math.abs(MathHelper.wrapDegrees(yaw) - (float)var1[i]);
            float maxValue3;
            int k;
            if (maxValue2 > maxValue) {
                maxValue3 = maxValue;
                k = 1;
            } else if (maxValue2 == maxValue) {
                maxValue3 = maxValue;
                k = 0;
            } else if (maxValue > maxValue2) {
                int j1 = !(maxValue > maxValue2) ? 1 : -1;
                maxValue3 = maxValue2;
                k = j1;
            } else {
                int l = !(maxValue > maxValue2) ? 1 : -1;
                maxValue3 = maxValue;
                k = l;
            }

            int i1 = k < 0 ? i : j;
            int k1 = i + 1;
            maxValue = maxValue3;
            i = k1;
            j = i1;
        }

        return j;
    }

    @Subscribe
    public void onMotion(MotionEvent motionEvent) {
        if (this.mode.is("Packet") && mc.player != null && mc.player.isGliding()) {
            motionEvent.cancel();
        }
    }

    private Vec3d movementDirection() {
        Vec2f movementInput = mc.player.input.getMovementInput();
        float x = movementInput.x;
        if (!(x > 0.0F) && x == 0.0F) {
            float y = movementInput.y;
            if (!(y > 0.0F) && y == 0.0F) {
                return Vec3d.ZERO;
            }
        }

        float yaw = mc.player.getYaw();
        float y = movementInput.y;
        float yaw2;
        if (!(y > 0.0F) && y == 0.0F) {
            float x2 = movementInput.x;
            if (!(x2 > 0.0F) && x2 == 0.0F) {
                yaw2 = yaw;
            } else {
                float f6;
                if (!(movementInput.x > 0.0F)) {
                    f6 = 90.0F;
                } else {
                    f6 = -90.0F;
                }

                yaw2 = yaw + f6;
            }
        } else {
            float yaw3;
            label66: {
                float f9;
                label65: {
                    label64: {
                        if (!(movementInput.x > 0.0F)) {
                            float x2 = movementInput.x;
                            if (x2 > 0.0F) {
                                yaw3 = yaw;
                                break label66;
                            }

                            if (x2 == 0.0F) {
                                yaw3 = yaw;
                                break label66;
                            }

                            if (!(0.0F > x2)) {
                                yaw3 = yaw;
                                break label66;
                            }

                            if (!(movementInput.y > 0.0F)) {
                                break label64;
                            }
                        } else if (movementInput.y > 0.0F) {
                            break label64;
                        }

                        f9 = 45.0F;
                        break label65;
                    }

                    f9 = -45.0F;
                }

                yaw3 = yaw + f9;
            }

            float y2 = movementInput.y;
            if (!(y2 > 0.0F)) {
                if (y2 != 0.0F) {
                    if (0.0F > y2) {
                        yaw2 = yaw3 + 180.0F;
                    } else {
                        yaw2 = yaw3;
                    }
                } else {
                    yaw2 = yaw3;
                }
            } else {
                yaw2 = yaw3;
            }
        }

        double yaw3 = Math.toRadians((double)yaw2);
        return new Vec3d(-Math.sin(yaw3), 0.0, Math.cos(yaw3));
    }

    private boolean isWearingElytra() {
        return mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA);
    }

    private float movementYaw() {
        Vec2f movementInput = mc.player.input.getMovementInput();
        float yaw = mc.player.getYaw();
        float y = movementInput.y;
        float yaw2;
        if (!(y > 0.0F)) {
            if (y != 0.0F) {
                if (0.0F > y) {
                    yaw2 = yaw + 180.0F;
                } else {
                    yaw2 = yaw;
                }
            } else {
                yaw2 = yaw;
            }
        } else {
            yaw2 = yaw;
        }

        float y2 = movementInput.y;
        float f4;
        if (!(y2 > 0.0F) && y2 != 0.0F && 0.0F > y2) {
            f4 = -0.5F;
        } else if (!(movementInput.y > 0.0F)) {
            f4 = 1.0F;
        } else {
            f4 = 0.5F;
        }

        float yaw3;
        if (!(movementInput.x > 0.0F)) {
            float x = movementInput.x;
            if (!(x > 0.0F)) {
                if (x != 0.0F) {
                    if (0.0F > x) {
                        yaw3 = yaw2 + f4 * 90.0F;
                    } else {
                        yaw3 = yaw2;
                    }
                } else {
                    yaw3 = yaw2;
                }
            } else {
                yaw3 = yaw2;
            }
        } else {
            yaw3 = yaw2 - f4 * 90.0F;
        }

        return yaw3;
    }

    private void tickIfGliding() {
        if (mc.player.isGliding()) {
            this.tickBoost();
        }
    }

    private void tickBoost() {
        if (mc.player.isGliding()) {
            if (this.autoDisable.getValue() && this.stopwatchTimer7.finished((double)(this.disableAfter.getValue().longValue() * 1000L))) {
                this.setEnabled(false);
            } else {
                if (!this.speedMode.is("Multiplier")) {
                    if (this.speedMode.is("Capped")) {
                        Vec3d velocity = mc.player.getVelocity();
                        double x = velocity.x;
                        double x2 = velocity.x;
                        double z = velocity.z;
                        double z2 = velocity.z;
                        double length = Math.sqrt(z2 * z + x2 * x);
                        if (!(length > (double)this.maxSpeed.getValue().floatValue())) {
                            if (length > 0.01) {
                                mc.player
                                    .setVelocity(
                                        velocity.x * (double)this.multiplier.getValue().floatValue(),
                                        velocity.y,
                                        velocity.z * (double)this.multiplier.getValue().floatValue()
                                    );
                            }
                        } else {
                            float maxSpeed = this.maxSpeed.getValue();
                            mc.player.setVelocity(velocity.x * ((double)maxSpeed / length), velocity.y, velocity.z * ((double)maxSpeed / length));
                        }
                    }
                } else {
                    Vec3d velocity = mc.player.getVelocity();
                    double x = velocity.x;
                    double x2 = velocity.x;
                    double z = velocity.z;
                    double z2 = velocity.z;
                    double length = Math.sqrt(z2 * z + x2 * x);
                    float maxSpeed = this.maxSpeed.getValue();
                    if (!(length > (double)maxSpeed) && length != (double)maxSpeed && (double)maxSpeed > length) {
                        mc.player
                            .setVelocity(
                                velocity.x * (double)this.multiplier.getValue().floatValue(),
                                velocity.y,
                                velocity.z * (double)this.multiplier.getValue().floatValue()
                            );
                    }
                }

                if (this.stopwatchTimer6.finished((double)this.fireworkDelay.getValue().longValue())) {
                    this.stopwatchTimer6.reset();
                    if (InventoryUtil.getItemInHotBar(Items.FIREWORK_ROCKET) != -1 || mc.player.getOffHandStack().isOf(Items.FIREWORK_ROCKET)) {
                        this.useFirework();
                        if (this.doubleTap.getValue()) {
                            this.useFirework();
                        }
                    }
                }
            }
        } else {
            this.stopwatchTimer7.reset();
            this.stopwatchTimer6.reset();
        }
    }

    private void tickTimerBoost() {
        TimerSpeedImpl.setSpeed(1.7F);
        if (this.intValue35 > 3) {
            int i = this.intValue35;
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

            Vec3d movementDirection = this.movementDirection();
            mc.player.addVelocity(movementDirection.x * (double)f, 0.0, movementDirection.z * (double)f);
        }

        int k = this.intValue35;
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

        this.intValue35++;
    }

    private void tickGlideControl() {
        if (mc.player.isGliding() && this.isWearingElytra()) {
            Vec3d velocity = mc.player.getVelocity();
            double length = Math.hypot(velocity.x, velocity.z);
            double upSpeed;
            if (!mc.options.jumpKey.isPressed()) {
                if (!mc.options.sneakKey.isPressed()) {
                    upSpeed = (double)this.glide.getValue().floatValue() * -0.08;
                } else {
                    upSpeed = (double)this.glide.getValue().floatValue() * -0.08 * 10.0;
                }
            } else {
                upSpeed = (double)this.upSpeed.getValue().floatValue();
            }

            double maxSpeed;
            if (!MovementUtil.isMoving()) {
                maxSpeed = length;
            } else {
                maxSpeed = (double)(this.factor.getValue() / 20.0F) + length;
            }

            double maxSpeed2;
            if (!this.speedLimit.getValue()) {
                maxSpeed2 = maxSpeed;
            } else if (maxSpeed > (double)this.maxSpeed.getValue().floatValue()) {
                maxSpeed2 = (double)this.maxSpeed.getValue().floatValue();
            } else {
                maxSpeed2 = maxSpeed;
            }

            if (!MovementUtil.isMoving()) {
                mc.player.setVelocity(velocity.x, upSpeed, velocity.z);
            } else {
                double yaw = Math.toRadians((double)mc.player.getYaw());
                mc.player.setVelocity(-Math.sin(yaw) * maxSpeed2, upSpeed, maxSpeed2 * Math.cos(yaw));
            }

            mc.player.fallDistance = 0.0;
            if (!(upSpeed > 0.0)
                && upSpeed != 0.0
                && 0.0 > upSpeed
                && mc.player.getPitch() > 0.0F
                && mc.player.age % Math.max(1, (int)(this.redeployInterval.getValue() * 20.0F)) == 0) {
                mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
            }
        }
    }

    private void tickController() {
        this.elytraFlightController.update(mc);
        if (this.elytraFlightController.isActive() && (mc.player.isGliding() || !mc.player.isOnGround())) {
            mc.player.setPitch(this.elytraFlightController.targetPitch());
        }
    }

    private void useFirework() {
        if (mc.player.getOffHandStack().isOf(Items.FIREWORK_ROCKET)) {
            InventoryUtil.sendSequencedPacket(var0 -> new PlayerInteractItemC2SPacket(Hand.OFF_HAND, var0, mc.player.getYaw(), mc.player.getPitch()));
        } else {
            int itemInHotBar = InventoryUtil.getItemInHotBar(Items.FIREWORK_ROCKET);
            if (itemInHotBar == -1) {
                return;
            }

            int selectedSlot = mc.player.getInventory().getSelectedSlot();
            if (itemInHotBar != selectedSlot) {
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(itemInHotBar));
            }

            InventoryUtil.sendSequencedPacket(var0 -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, var0, mc.player.getYaw(), mc.player.getPitch()));
            if (itemInHotBar != selectedSlot) {
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(selectedSlot));
            }
        }

        this.lastTime13 = System.currentTimeMillis();
    }

    private void tickBounce() {
        boolean isOf = mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA);
        if (MovementUtil.isMoving()) {
            mc.player.setSprinting(true);
        }

        if (!mc.player.isOnGround() && !mc.player.isGliding() && isOf && mc.player.networkHandler != null) {
            mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
            mc.player.startGliding();
        }

        if (mc.player.isOnGround()) {
            this.intValue36 = 16;
        }

        if (MovementUtil.isMoving() && !mc.player.isOnGround() && isOf && this.intValue36 > 0) {
            mc.player.setYaw(this.movementYaw());
            mc.player.setPitch(75.0F);
        }
    }

    private void tickAutoFirework() {
        double fallDistance = mc.player.fallDistance;
        if ((fallDistance > 1.0 || fallDistance != 1.0 && !(1.0 > fallDistance)) && !mc.player.isGliding() && mc.interactionManager != null && mc.player.networkHandler != null) {
            Iterator iterator = mc.player.currentScreenHandler.slots.iterator();

            Object object;
            while (true) {
                if (!iterator.hasNext()) {
                    object = null;
                    break;
                }

                Object object2 = iterator.next();
                if (((Slot)object2).getStack().isOf(Items.ELYTRA)) {
                    object = object2;
                    break;
                }
            }

            if (object != null) {
                int prevSlot2;
                int prevSlot = mc.player.getInventory().getSelectedSlot();
                label34: {
                    int id = ((Slot)object).id;
                    if (id >= 36) {
                        int id2 = ((Slot)object).id;
                        if (id2 <= 44) {
                            int id3 = ((Slot)object).id;
                            prevSlot2 = id3 - 36;
                            break label34;
                        }
                    }

                    prevSlot2 = prevSlot;
                }

                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(prevSlot2));
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                if (mc.player.isSprinting() && MovementUtil.isMoving() && mc.player.checkGliding()) {
                    mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
                }

                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(prevSlot));
            }
        }
    }

    private void tickMotionControl() {
        if (mc.player.isGliding() && this.isWearingElytra()) {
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

            Vec2f movementInput = mc.player.input.getMovementInput();
            float y = movementInput.y;
            float x = movementInput.x;
            double length = Math.sqrt((double)x * (double)x + (double)y * (double)y);
            double d2;
            double d3;
            if (length > 1.0E-4) {
                double yaw = Math.toRadians((double)mc.player.getYaw());
                double sin = Math.sin(yaw);
                double cos = Math.cos(yaw);
                float packetSpeed = this.packetSpeed.getValue();
                double cos2 = Math.cos(yaw);
                double sin2 = Math.sin(yaw);
                float packetSpeed2 = this.packetSpeed.getValue();
                double d13 = (double)packetSpeed * (sin * -((double)y / length) + (double)x / length * cos);
                d2 = (double)packetSpeed2 * ((double)x / length * sin2 + cos2 * ((double)y / length));
                d3 = d13;
            } else {
                d2 = 0.0;
                d3 = 0.0;
            }

            double x2 = mc.player.getX();
            double y2 = mc.player.getY();
            double z = mc.player.getZ();
            mc.player.networkHandler.sendPacket(new PositionAndOnGround(d3 + x2, d0 + y2, d2 + z, false, false));
            double d12 = Math.abs(d0);
            if (!(d12 > 1.0E-4) && d12 != 1.0E-4 && 1.0E-4 > d12) {
                int age = mc.player.age;
                if (age % 40 == 0) {
                    mc.player.networkHandler.sendPacket(new PositionAndOnGround(d3 + x2, d0 + y2 - 0.04, d2 + z, false, false));
                }
            }

            mc.player.setPosition(d3 + x2, d0 + y2, d2 + z);
            mc.player.setVelocity(0.0, 0.0, 0.0);
            mc.player.fallDistance = 0.0;
        }
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (nativeModuleGate && mc.player != null && mc.world != null) {
            String mode = this.mode.getValue();
            int i = mode.hashCode();
            int j;
            if (i <= 64369539) {
                if (i != 64369539) {
                    if (i != -1911998296) {
                        if (i != -1811896501) {
                            if (i != -495240450) {
                                if (i != 2228079) {
                                    j = -1;
                                } else if (!mode.equals("Grim")) {
                                    j = -1;
                                } else {
                                    j = 2;
                                }
                            } else if (!mode.equals("HolyWorld")) {
                                j = -1;
                            } else {
                                j = 0;
                            }
                        } else if (!mode.equals("Spooky")) {
                            j = -1;
                        } else {
                            j = 3;
                        }
                    } else if (!mode.equals("Packet")) {
                        j = -1;
                    } else {
                        j = 5;
                    }
                } else if (!mode.equals("Boost")) {
                    j = -1;
                } else {
                    j = 4;
                }
            } else if (i != 64445546) {
                if (i != 935423623) {
                    if (i != 2029746065) {
                        j = -1;
                    } else if (!mode.equals("Custom")) {
                        j = -1;
                    } else {
                        j = 7;
                    }
                } else if (!mode.equals("ReallyWorld")) {
                    j = -1;
                } else {
                    j = 1;
                }
            } else {
                j = !mode.equals("Bravo") ? -1 : 6;
            }

            if (Integer.compareUnsigned(j, 7) <= 0) {
                switch (j) {
                    case 0:
                    default:
                        this.tickController();
                        break;
                    case 1:
                        this.tickTimerBoost();
                        break;
                    case 2:
                        this.tickBounce();
                        break;
                    case 3:
                        this.tickAutoFirework();
                        break;
                    case 4:
                        this.tickGlideControl();
                        break;
                    case 5:
                        this.tickMotionControl();
                        break;
                    case 6:
                    case 7:
                        this.tickIfGliding();
                }
            } else {
                this.tickBoost();
            }
        }
    }

    public static float calcBoostSpeed(float var0, float var1, float var2) {
        return MathHelper.lerp(MathHelper.clamp(var2, 0.0F, 1.0F), var0, var1);
    }

    public static float getVariableSpeed(float var0) {
        return MathHelper.clamp(2.2F - Math.abs(var0) / 12.0F * 0.6F, 1.6F, 2.2F);
    }

    public Vec3d getFireworkBoost(Vec3d fireworkBoost) {
        Vec3d fireworkBoost2;
        if (this.isEnabled() && mc.player != null) {
            float yaw = mc.player.getYaw();
            float pitch = mc.player.getPitch();
            AttackAura attackAura = AttackAura.get();
            float yaw2;
            float pitch2;
            if (attackAura == null) {
                yaw2 = yaw;
                pitch2 = pitch;
            } else if (!attackAura.isEnabled()) {
                yaw2 = yaw;
                pitch2 = pitch;
            } else if (AttackAura.target == null) {
                yaw2 = yaw;
                pitch2 = pitch;
            } else {
                float aimYaw = attackAura.aimYaw;
                float aimPitch = attackAura.aimPitch;
                yaw2 = aimYaw;
                pitch2 = aimPitch;
            }

            float boost = this.computeBoost(yaw2, pitch2);
            fireworkBoost2 = new Vec3d(fireworkBoost.x * (double)boost, fireworkBoost.y * (double)boost, fireworkBoost.z * (double)boost);
        } else {
            fireworkBoost2 = fireworkBoost;
        }

        return fireworkBoost2;
    }

    public float computeBoost(float yaw, float pitch) {
        float f;
        if (!(pitch > -75.0F) && pitch != -75.0F && -75.0F > pitch) {
            f = 1.5F;
        } else if (!this.mode.is("Bravo")) {
            float f9;
            boolean flag;
            if (!this.mode.is("ReallyWorld")) {
                if (!this.mode.is("Custom")) {
                    return this.boost.getValue();
                }

                float xzSpeed;
                float ySpeed;
                if (this.perAngleSpeed.getValue()) {
                    float f1 = this.foldYaw(MathHelper.wrapDegrees(yaw));
                    float f2 = this.foldYaw(Math.abs(pitch));
                    float xzSpeed2 = this.yawSettingAt(f1);
                    float ySpeed2 = this.pitchSettingAt(f2);
                    xzSpeed = xzSpeed2;
                    ySpeed = ySpeed2;
                } else {
                    float xzSpeed2 = this.xzSpeed.getValue();
                    float ySpeed2 = this.ySpeed.getValue();
                    xzSpeed = xzSpeed2;
                    ySpeed = ySpeed2;
                }

                f9 = Math.max(xzSpeed, ySpeed);
                flag = false;
            } else {
                f9 = this.combinedBoost(pitch, yaw, false, true);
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
    public void onPacket(PacketEvent packetEvent) {
        if (mc.player != null && !packetEvent.isSend() && packetEvent.getPacket() instanceof PlayerPositionLookS2CPacket) {
            if (!this.mode.is("ReallyWorld")) {
                if (this.mode.is("Firework") || this.mode.is("Boost")) {
                    this.floatValue5 = 0.0F;
                }
            } else {
                int i = this.intValue35;
                int j;
                if ((i & -2147483647) >= 0) {
                    j = i & -2147483647;
                } else {
                    j = ((i & -2147483647) - 1 | -2) + 1;
                }

                if (j == 1) {
                    this.intValue35++;
                }

                TimerSpeedImpl.resetSpeed();
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.elytraFlightController.reset();
        TimerSpeedImpl.resetSpeed();
        this.intValue35 = 0;
        this.intValue36 = 0;
        this.floatValue5 = 0.0F;
        this.lastTime13 = 0L;
    }

    @Subscribe
    public void onAttack(AttackEvent attackEvent) {
        if (this.autoDisable.getValue() && attackEvent.getTarget() instanceof PlayerEntity) {
            this.setEnabled(false);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.elytraFlightController.reset();
        TimerSpeedImpl.resetSpeed();
        this.intValue35 = 0;
        this.intValue36 = 0;
        this.floatValue5 = 0.0F;
        this.lastTime13 = 0L;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.stopwatchTimer6.reset();
        this.stopwatchTimer7.reset();
        this.elytraFlightController.reset();
        this.intValue35 = 0;
        this.intValue36 = 0;
        this.floatValue5 = 0.0F;
        this.lastTime13 = 0L;
    }
}
