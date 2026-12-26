package zelesta.topka.features.module.impl.movement;

import java.util.Iterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.AttackEvent;
import zelesta.topka.other.manager.event_impl.MoveEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;

@ModuleInfo(
    name = "Boat Control",
    desc = "Boat motion control",
    category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class BoatControl extends Module {
    private BoatEntity boatEntity;

    public static BoatControl get() {
        return Modules.get(BoatControl.class);
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null) {
            this.boatEntity = null;
            Iterator iterator = mc.world.getEntitiesByClass(BoatEntity.class, mc.player.getBoundingBox().expand(3.0), boatEntity -> true).iterator();
            if (iterator.hasNext()) {
                BoatEntity boatEntity = (BoatEntity)iterator.next();
                this.boatEntity = boatEntity;
            }

            if (this.boatEntity != null) {
                mc.player.fallDistance = 1.0;
            }
        } else {
            this.boatEntity = null;
        }
    }

    @Subscribe
    public void onMove(MoveEvent moveEvent) {
        if (mc.player != null && this.boatEntity != null && !((double)mc.player.distanceTo(this.boatEntity) <= 2.5)) {
            Vec3d movement = moveEvent.getMovement();
            Vec3d vec = mc.player.getEntityPos().add(movement);
            if (vec.distanceTo(this.boatEntity.getEntityPos()) > (double)mc.player.distanceTo(this.boatEntity)) {
                moveEvent.setMovement(Vec3d.ZERO);
            }
        }
    }

    @Subscribe
    public void onAttack(AttackEvent attackEvent) {
        if (mc.player != null && this.boatEntity != null) {
            double x = mc.player.getX();
            double y = mc.player.getY();
            double z = mc.player.getZ();
            mc.player
                .networkHandler
                .sendPacket(new Full(x, y + 0.1, z, mc.player.getYaw(), mc.player.getPitch(), false, mc.player.horizontalCollision));
            mc.player
                .networkHandler
                .sendPacket(new Full(x, y, z, mc.player.getYaw(), mc.player.getPitch(), false, mc.player.horizontalCollision));
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.boatEntity = null;
    }
}
