package zelesta.topka.features.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.JumpEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.utils.player.MovementUtil;

@ModuleInfo(
    name = "Long Jump",
    desc = "Longer horizontal jumps",
    category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class LongJump extends Module {
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Simple", "Staged", "FunTime", "Boat");
    private final NumberSetting boost = new NumberSetting(this, "Boost", 1.4F, 1.0F, 2.5F, 0.05F).setVisible(() -> this.mode.is("Simple"));
    private final BooleanSetting onlySprint = new BooleanSetting(this, "Only Sprint", true).setVisible(() -> this.mode.is("Simple"));
    private final NumberSetting stagedSpeed = new NumberSetting(this, "Staged speed", 1.35F, 0.1F, 10.0F, 0.05F).setVisible(() -> this.mode.is("Staged"));
    private final NumberSetting maxDistance = new NumberSetting(this, "Max distance", 10.0F, 5.0F, 40.0F, 1.0F).setVisible(() -> this.mode.is("Staged"));
    private final BooleanSetting autoDisable = new BooleanSetting(this, "Auto disable", true).setVisible(() -> this.mode.is("Staged"));
    private final NumberSetting boatBoost = new NumberSetting(this, "Boat boost", 0.9F, 0.2F, 2.0F, 0.05F).setVisible(() -> this.mode.is("Boat"));
    private int intValue;
    private Vec3d vec3d;
    private double doubleValue;
    private double doubleValue2;
    private boolean flag;
    private boolean flag2;

    public static LongJump get() {
        return Modules.get(LongJump.class);
    }

    private void priv_kfl() {
        this.intValue = 0;
        this.doubleValue = 0.0;
        this.doubleValue2 = 0.0;
        this.flag2 = false;
        if (mc.player != null) {
            this.vec3d = mc.player.getEntityPos();
        }
    }

    private void priv_qfl() {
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
                if (flagx && mc.options.jumpKey.isPressed() && !this.flag2 && mc.player.isSprinting()) {
                    double d0 = (double)this.boatBoost.getValue().floatValue();
                    Vec3d vec3dx = mc.player.getVelocity();
                    mc.player
                        .setVelocity(
                            vec3dx.x - Math.sin(Math.toRadians((double)mc.player.getYaw())) * d0,
                            vec3dx.y,
                            vec3dx.z + Math.cos(Math.toRadians((double)mc.player.getYaw())) * d0
                        );
                    this.flag2 = true;
                }
            } else {
                this.flag2 = false;
            }
        }
    }

    private void priv_dfl() {
        if (!MovementUtil.isMoving()) {
            this.flag = false;
        } else {
            if (mc.player.isOnGround()) {
                this.flag = false;
            }

            if (mc.player.isOnGround()
                && mc.world.getBlockState(mc.player.getBlockPos().down()).isAir()
                && mc.player.fallDistance < (double)mc.player.getStepHeight()) {
                mc.player.jump();
                this.flag = true;
            }

            if (this.flag && mc.player.fallDistance < 0.5) {
                Vec3d vec3dx = mc.player.getVelocity();
                mc.player.setVelocity(vec3dx.x * 1.05, vec3dx.y, vec3dx.z * 1.05);
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (this.mode.is("Staged") && !var1.isSend() && mc.player != null && var1.getPacket() instanceof PlayerPositionLookS2CPacket && this.autoDisable.getValue()) {
            this.setEnabled(false);
        }
    }

    @Subscribe
    public void onJump(JumpEvent var1) {
        if (mc.player != null && mc.world != null) {
            if (this.mode.is("Staged")) {
                this.priv_kfl();
            } else if (!this.onlySprint.getValue() || mc.player.isSprinting()) {
                Vec3d vec3dx = mc.player.getVelocity();
                if (!(Math.abs(vec3dx.x) < 1.0E-4) || !(Math.abs(vec3dx.z) < 1.0E-4)) {
                    mc.player
                        .setVelocity(
                            vec3dx.x * (double)this.boost.getValue().floatValue(),
                            vec3dx.y,
                            vec3dx.z * (double)this.boost.getValue().floatValue()
                        );
                }
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null) {
            if (this.mode.is("Boat")) {
                this.priv_qfl();
            } else if (this.mode.is("FunTime")) {
                this.priv_dfl();
            } else if (this.mode.is("Staged")) {
                if (!MovementUtil.isMoving()) {
                    this.priv_kfl();
                } else {
                    Vec3d vec3dx = mc.player.getVelocity();
                    this.doubleValue2 = Math.hypot(
                        mc.player.getX() - mc.player.lastX, mc.player.getZ() - mc.player.lastZ
                    );
                    if (this.vec3d != null && mc.player.squaredDistanceTo(this.vec3d) > (double)(this.maxDistance.getValue() * this.maxDistance.getValue())) {
                        if (this.autoDisable.getValue()) {
                            this.setEnabled(false);
                        }

                        this.priv_kfl();
                    } else if (mc.player.isOnGround() && this.intValue >= 3) {
                        if (this.autoDisable.getValue()) {
                            this.setEnabled(false);
                        }

                        this.priv_kfl();
                    } else {
                        switch (this.intValue) {
                            case 0:
                                this.doubleValue = (double)this.stagedSpeed.getValue().floatValue() * 0.2873;
                                this.intValue = 1;
                                break;
                            case 1:
                                double d0 = mc.player.hasStatusEffect(StatusEffects.JUMP_BOOST) ? 0.2 : 0.0;
                                mc.player.setVelocity(vec3dx.x, 0.42 + d0, vec3dx.z);
                                this.doubleValue *= 2.149;
                                this.intValue = 2;
                                break;
                            case 2:
                                this.doubleValue = this.doubleValue2 - 0.66 * (this.doubleValue2 - 0.2873);
                                this.intValue = 3;
                                break;
                            default:
                                this.doubleValue = this.doubleValue2 - this.doubleValue2 / 159.0;
                        }

                        this.doubleValue = Math.max(0.2873, this.doubleValue);
                        MovementUtil.setSpeed(this.doubleValue);
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_kfl();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.priv_kfl();
    }
}
