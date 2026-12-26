package zelesta.topka.features.module.impl.movement;

import java.util.Iterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.util.math.Vec2f;
import net.minecraft.network.packet.s2c.play.EntityS2CPacket;
import net.minecraft.network.packet.s2c.play.VehicleMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAttachS2CPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.util.math.ChunkSectionPos;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;

@ModuleInfo(
    name = "Boat Fly",
    desc = "Fly while riding",
    category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class BoatFly extends Module {
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Motion", "Packet");
    public final NumberSetting speed = new NumberSetting(this, "Speed", 2.5F, 0.5F, 10.0F, 0.1F);
    public final NumberSetting verticalSpeed = new NumberSetting(this, "Vertical speed", 0.8F, 0.1F, 5.0F, 0.05F);
    public final BooleanSetting remount = new BooleanSetting(this, "Remount", true);
    public final BooleanSetting autoMount = new BooleanSetting(this, "Auto mount", false);
    public final BooleanSetting phase = new BooleanSetting(this, "Phase", false);
    public final BooleanSetting antiKick = new BooleanSetting(this, "Anti kick", true);
    public final BooleanSetting stopUnloaded = new BooleanSetting(this, "Stop in unloaded", false);
    public final BooleanSetting cancelVehiclePackets = new BooleanSetting(this, "Cancel vehicle packets", false);
    private Entity vehicle;
    private boolean flag46;

    public static BoatFly get() {
        return Modules.get(BoatFly.class);
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (mc.player != null) {
            if (this.cancelVehiclePackets.getValue() && !packetEvent.isSend()) {
                Entity vehicle = mc.player.getVehicle();
                if (vehicle != null) {
                    if (packetEvent.getPacket() instanceof VehicleMoveS2CPacket || packetEvent.getPacket() instanceof EntityAttachS2CPacket) {
                        packetEvent.cancel();
                        return;
                    }

                    if (packetEvent.getPacket() instanceof EntityS2CPacket entityS2CPacket && entityS2CPacket.getEntity(mc.world) == vehicle) {
                        packetEvent.cancel();
                        return;
                    }
                }
            }

            if (this.mode.is("Packet") && packetEvent.isSend() && packetEvent.getPacket() instanceof VehicleMoveC2SPacket && !this.flag46) {
                Entity vehicle = mc.player.getVehicle();
                if (vehicle != null) {
                    packetEvent.cancel();
                    this.flag46 = true;

                    try {
                        mc.player.networkHandler.sendPacket(VehicleMoveC2SPacket.fromVehicle(vehicle));
                    } finally {
                        this.flag46 = false;
                    }
                }
            }
        }
    }

    private boolean isInUnloadedArea(Entity vehicle) {
        return vehicle.getY() < -60.0
            ? true
            : !mc.world.isChunkLoaded(ChunkSectionPos.getSectionCoord(vehicle.getX()), ChunkSectionPos.getSectionCoord(vehicle.getZ()));
    }

    private void mountNearestBoat() {
        if (mc.interactionManager != null) {
            Iterator iterator = mc.world
                .getEntitiesByClass(BoatEntity.class, mc.player.getBoundingBox().expand(5.0), boatEntity -> !boatEntity.hasPassengers())
                .iterator();
            if (iterator.hasNext()) {
                BoatEntity boatEntity = (BoatEntity)iterator.next();
                mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.interact(boatEntity, mc.player.isSneaking(), Hand.MAIN_HAND));
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null) {
            Entity vehicle = mc.player.getVehicle();
            if (vehicle == null) {
                if (this.autoMount.getValue() && mc.player.age % 10 == 0) {
                    this.mountNearestBoat();
                }

                if (this.remount.getValue()
                    && this.vehicle != null
                    && this.vehicle.isAlive()
                    && this.vehicle.getEntityWorld() == mc.world
                    && mc.player.squaredDistanceTo(this.vehicle) < 9.0
                    && mc.player.age % 10 == 0) {
                    mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.interact(this.vehicle, mc.player.isSneaking(), Hand.MAIN_HAND));
                }
            } else {
                this.vehicle = vehicle;
                vehicle.fallDistance = 0.0;
                mc.player.fallDistance = 0.0;
                vehicle.noClip = this.phase.getValue();
                if (this.stopUnloaded.getValue() && this.isInUnloadedArea(vehicle)) {
                    vehicle.setVelocity(0.0, vehicle.getVelocity().y, 0.0);
                } else {
                    Vec2f movementInput = mc.player.input.getMovementInput();
                    double y = (double)movementInput.y;
                    double x = (double)movementInput.x;
                    double length = Math.sqrt(y * y + x * x);
                    double verticalSpeed = 0.0;
                    if (mc.options.jumpKey.isPressed()) {
                        verticalSpeed = (double)this.verticalSpeed.getValue().floatValue();
                    } else if (mc.options.sneakKey.isPressed()) {
                        verticalSpeed = (double)(-this.verticalSpeed.getValue());
                    }

                    if (this.mode.is("Packet")) {
                        double d4 = 0.0;
                        double d5 = 0.0;
                        if (length > 1.0E-4) {
                            y /= length;
                            x /= length;
                            double yaw = Math.toRadians((double)mc.player.getYaw());
                            d4 = (-y * Math.sin(yaw) + x * Math.cos(yaw)) * (double)this.speed.getValue().floatValue();
                            d5 = (y * Math.cos(yaw) + x * Math.sin(yaw)) * (double)this.speed.getValue().floatValue();
                        }

                        vehicle.setPosition(vehicle.getX() + d4, vehicle.getY() + verticalSpeed, vehicle.getZ() + d5);
                        vehicle.setVelocity(0.0, 0.0, 0.0);
                    } else if (length > 1.0E-4) {
                        y /= length;
                        x /= length;
                        double yaw = Math.toRadians((double)mc.player.getYaw());
                        double d8 = -y * Math.sin(yaw) + x * Math.cos(yaw);
                        double d9 = y * Math.cos(yaw) + x * Math.sin(yaw);
                        vehicle.setVelocity(d8 * (double)this.speed.getValue().floatValue(), verticalSpeed, d9 * (double)this.speed.getValue().floatValue());
                    } else {
                        vehicle.setVelocity(0.0, verticalSpeed, 0.0);
                    }

                    if (this.antiKick.getValue() && mc.player.age % 40 == 0) {
                        vehicle.setPosition(vehicle.getX(), vehicle.getY() - 0.04, vehicle.getZ());
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        this.vehicle = null;
        if (mc.player != null && mc.player.getVehicle() != null) {
            mc.player.getVehicle().noClip = false;
        }

        super.onDisable();
    }
}
