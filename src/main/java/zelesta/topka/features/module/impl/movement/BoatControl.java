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
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null) {
            this.boatEntity = null;
            Iterator iterator = mc.world.getEntitiesByClass(BoatEntity.class, mc.player.getBoundingBox().expand(3.0), var0 -> true).iterator();
            if (iterator.hasNext()) {
                BoatEntity boatentity = (BoatEntity)iterator.next();
                this.boatEntity = boatentity;
            }

            if (this.boatEntity != null) {
                mc.player.fallDistance = 1.0;
            }
        } else {
            this.boatEntity = null;
        }
    }

    @Subscribe
    public void onMove(MoveEvent var1) {
        if (mc.player != null && this.boatEntity != null && !((double)mc.player.distanceTo(this.boatEntity) <= 2.5)) {
            Vec3d vec3d = var1.getMovement();
            Vec3d vec3d1 = mc.player.getEntityPos().add(vec3d);
            if (vec3d1.distanceTo(this.boatEntity.getEntityPos()) > (double)mc.player.distanceTo(this.boatEntity)) {
                var1.setMovement(Vec3d.ZERO);
            }
        }
    }

    @Subscribe
    public void onAttack(AttackEvent var1) {
        if (mc.player != null && this.boatEntity != null) {
            double d0 = mc.player.getX();
            double d1 = mc.player.getY();
            double d2 = mc.player.getZ();
            mc.player
                .networkHandler
                .sendPacket(new Full(d0, d1 + 0.1, d2, mc.player.getYaw(), mc.player.getPitch(), false, mc.player.horizontalCollision));
            mc.player
                .networkHandler
                .sendPacket(new Full(d0, d1, d2, mc.player.getYaw(), mc.player.getPitch(), false, mc.player.horizontalCollision));
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.boatEntity = null;
    }
}
