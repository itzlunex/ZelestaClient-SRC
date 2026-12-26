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
    private Entity entity;
    private boolean flag;

    public static BoatFly get() {
        return Modules.get(BoatFly.class);
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (mc.player != null) {
            if (this.cancelVehiclePackets.getValue() && !var1.isSend()) {
                Entity entityx = mc.player.getVehicle();
                if (entityx != null) {
                    if (var1.getPacket() instanceof VehicleMoveS2CPacket || var1.getPacket() instanceof EntityAttachS2CPacket) {
                        var1.cancel();
                        return;
                    }

                    if (var1.getPacket() instanceof EntityS2CPacket entitys2cpacket && entitys2cpacket.getEntity(mc.world) == entityx) {
                        var1.cancel();
                        return;
                    }
                }
            }

            if (this.mode.is("Packet") && var1.isSend() && var1.getPacket() instanceof VehicleMoveC2SPacket && !this.flag) {
                Entity entity1 = mc.player.getVehicle();
                if (entity1 != null) {
                    var1.cancel();
                    this.flag = true;

                    try {
                        mc.player.networkHandler.sendPacket(VehicleMoveC2SPacket.fromVehicle(entity1));
                    } finally {
                        this.flag = false;
                    }
                }
            }
        }
    }

    private boolean priv_nfb(Entity var1) {
        return var1.getY() < -60.0
            ? true
            : !mc.world.isChunkLoaded(ChunkSectionPos.getSectionCoord(var1.getX()), ChunkSectionPos.getSectionCoord(var1.getZ()));
    }

    private void priv_mfb() {
        if (mc.interactionManager != null) {
            Iterator iterator = mc.world
                .getEntitiesByClass(BoatEntity.class, mc.player.getBoundingBox().expand(5.0), var0 -> !var0.hasPassengers())
                .iterator();
            if (iterator.hasNext()) {
                BoatEntity boatentity = (BoatEntity)iterator.next();
                mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.interact(boatentity, mc.player.isSneaking(), Hand.MAIN_HAND));
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null) {
            Entity entityx = mc.player.getVehicle();
            if (entityx == null) {
                if (this.autoMount.getValue() && mc.player.age % 10 == 0) {
                    this.priv_mfb();
                }

                if (this.remount.getValue()
                    && this.entity != null
                    && this.entity.isAlive()
                    && this.entity.getEntityWorld() == mc.world
                    && mc.player.squaredDistanceTo(this.entity) < 9.0
                    && mc.player.age % 10 == 0) {
                    mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.interact(this.entity, mc.player.isSneaking(), Hand.MAIN_HAND));
                }
            } else {
                this.entity = entityx;
                entityx.fallDistance = 0.0;
                mc.player.fallDistance = 0.0;
                entityx.noClip = this.phase.getValue();
                if (this.stopUnloaded.getValue() && this.priv_nfb(entityx)) {
                    entityx.setVelocity(0.0, entityx.getVelocity().y, 0.0);
                } else {
                    Vec2f vec2f = mc.player.input.getMovementInput();
                    double d0 = (double)vec2f.y;
                    double d1 = (double)vec2f.x;
                    double d2 = Math.sqrt(d0 * d0 + d1 * d1);
                    double d3 = 0.0;
                    if (mc.options.jumpKey.isPressed()) {
                        d3 = (double)this.verticalSpeed.getValue().floatValue();
                    } else if (mc.options.sneakKey.isPressed()) {
                        d3 = (double)(-this.verticalSpeed.getValue());
                    }

                    if (this.mode.is("Packet")) {
                        double d4 = 0.0;
                        double d5 = 0.0;
                        if (d2 > 1.0E-4) {
                            d0 /= d2;
                            d1 /= d2;
                            double d6 = Math.toRadians((double)mc.player.getYaw());
                            d4 = (-d0 * Math.sin(d6) + d1 * Math.cos(d6)) * (double)this.speed.getValue().floatValue();
                            d5 = (d0 * Math.cos(d6) + d1 * Math.sin(d6)) * (double)this.speed.getValue().floatValue();
                        }

                        entityx.setPosition(entityx.getX() + d4, entityx.getY() + d3, entityx.getZ() + d5);
                        entityx.setVelocity(0.0, 0.0, 0.0);
                    } else if (d2 > 1.0E-4) {
                        d0 /= d2;
                        d1 /= d2;
                        double d7 = Math.toRadians((double)mc.player.getYaw());
                        double d8 = -d0 * Math.sin(d7) + d1 * Math.cos(d7);
                        double d9 = d0 * Math.cos(d7) + d1 * Math.sin(d7);
                        entityx.setVelocity(d8 * (double)this.speed.getValue().floatValue(), d3, d9 * (double)this.speed.getValue().floatValue());
                    } else {
                        entityx.setVelocity(0.0, d3, 0.0);
                    }

                    if (this.antiKick.getValue() && mc.player.age % 40 == 0) {
                        entityx.setPosition(entityx.getX(), entityx.getY() - 0.04, entityx.getZ());
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        this.entity = null;
        if (mc.player != null && mc.player.getVehicle() != null) {
            mc.player.getVehicle().noClip = false;
        }

        super.onDisable();
    }
}
