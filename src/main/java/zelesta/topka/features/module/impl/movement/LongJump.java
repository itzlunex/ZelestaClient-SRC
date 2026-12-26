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
    private int intValue52;
    private Vec3d entityPos3;
    private double speed;
    private double length;
    private boolean flag62;
    private boolean flag63;

    public static LongJump get() {
        return Modules.get(LongJump.class);
    }

    private void resetState() {
        this.intValue52 = 0;
        this.speed = 0.0;
        this.length = 0.0;
        this.flag63 = false;
        if (mc.player != null) {
            this.entityPos3 = mc.player.getEntityPos();
        }
    }

    private void boostFromEntity() {
        if (mc.player.getVehicle() == null) {
            Box box = mc.player.getBoundingBox().expand(1.0);
            boolean flagx = false;

            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof AbstractBoatEntity abstractBoatEntity
                    && !abstractBoatEntity.hasPassenger(mc.player)
                    && abstractBoatEntity.getBoundingBox().intersects(box)) {
                    flagx = true;
                    break;
                }
            }

            if (mc.player.isOnGround()) {
                if (flagx && mc.options.jumpKey.isPressed() && !this.flag63 && mc.player.isSprinting()) {
                    double boatBoost = (double)this.boatBoost.getValue().floatValue();
                    Vec3d velocity = mc.player.getVelocity();
                    mc.player
                        .setVelocity(
                            velocity.x - Math.sin(Math.toRadians((double)mc.player.getYaw())) * boatBoost,
                            velocity.y,
                            velocity.z + Math.cos(Math.toRadians((double)mc.player.getYaw())) * boatBoost
                        );
                    this.flag63 = true;
                }
            } else {
                this.flag63 = false;
            }
        }
    }

    private void tickStrafeJump() {
        if (!MovementUtil.isMoving()) {
            this.flag62 = false;
        } else {
            if (mc.player.isOnGround()) {
                this.flag62 = false;
            }

            if (mc.player.isOnGround()
                && mc.world.getBlockState(mc.player.getBlockPos().down()).isAir()
                && mc.player.fallDistance < (double)mc.player.getStepHeight()) {
                mc.player.jump();
                this.flag62 = true;
            }

            if (this.flag62 && mc.player.fallDistance < 0.5) {
                Vec3d velocity = mc.player.getVelocity();
                mc.player.setVelocity(velocity.x * 1.05, velocity.y, velocity.z * 1.05);
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (this.mode.is("Staged") && !packetEvent.isSend() && mc.player != null && packetEvent.getPacket() instanceof PlayerPositionLookS2CPacket && this.autoDisable.getValue()) {
            this.setEnabled(false);
        }
    }

    @Subscribe
    public void onJump(JumpEvent jumpEvent) {
        if (mc.player != null && mc.world != null) {
            if (this.mode.is("Staged")) {
                this.resetState();
            } else if (!this.onlySprint.getValue() || mc.player.isSprinting()) {
                Vec3d velocity = mc.player.getVelocity();
                if (!(Math.abs(velocity.x) < 1.0E-4) || !(Math.abs(velocity.z) < 1.0E-4)) {
                    mc.player
                        .setVelocity(
                            velocity.x * (double)this.boost.getValue().floatValue(),
                            velocity.y,
                            velocity.z * (double)this.boost.getValue().floatValue()
                        );
                }
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null) {
            if (this.mode.is("Boat")) {
                this.boostFromEntity();
            } else if (this.mode.is("FunTime")) {
                this.tickStrafeJump();
            } else if (this.mode.is("Staged")) {
                if (!MovementUtil.isMoving()) {
                    this.resetState();
                } else {
                    Vec3d velocity = mc.player.getVelocity();
                    this.length = Math.hypot(
                        mc.player.getX() - mc.player.lastX, mc.player.getZ() - mc.player.lastZ
                    );
                    if (this.entityPos3 != null && mc.player.squaredDistanceTo(this.entityPos3) > (double)(this.maxDistance.getValue() * this.maxDistance.getValue())) {
                        if (this.autoDisable.getValue()) {
                            this.setEnabled(false);
                        }

                        this.resetState();
                    } else if (mc.player.isOnGround() && this.intValue52 >= 3) {
                        if (this.autoDisable.getValue()) {
                            this.setEnabled(false);
                        }

                        this.resetState();
                    } else {
                        switch (this.intValue52) {
                            case 0:
                                this.speed = (double)this.stagedSpeed.getValue().floatValue() * 0.2873;
                                this.intValue52 = 1;
                                break;
                            case 1:
                                double d0 = mc.player.hasStatusEffect(StatusEffects.JUMP_BOOST) ? 0.2 : 0.0;
                                mc.player.setVelocity(velocity.x, 0.42 + d0, velocity.z);
                                this.speed *= 2.149;
                                this.intValue52 = 2;
                                break;
                            case 2:
                                this.speed = this.length - 0.66 * (this.length - 0.2873);
                                this.intValue52 = 3;
                                break;
                            default:
                                this.speed = this.length - this.length / 159.0;
                        }

                        this.speed = Math.max(0.2873, this.speed);
                        MovementUtil.setSpeed(this.speed);
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.resetState();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.resetState();
    }
}
