package zelesta.topka.features.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BindSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.KeyEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;

@ModuleInfo(
    name = "Click TP",
    desc = "Click-to-teleport",
    category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class ClickTP extends Module {
    private static final double DOUBLE_VALUE_64 = 8.5;
    private final BindSetting teleportKey = new BindSetting(this, "Teleport key");
    private final BindSetting backKey = new BindSetting(this, "Back key");
    private final NumberSetting maxDistance = new NumberSetting(this, "Max distance", 50.0F, 5.0F, 100.0F, 1.0F);
    private Vec3d teleportTarget;

    private Vec3d findTeleportTarget() {
        HitResult hitResult = mc.player.raycast((double)this.maxDistance.getValue().floatValue(), 1.0F, false);
        if (hitResult instanceof BlockHitResult hit && hitResult.getType() == Type.BLOCK) {
            BlockPos pos = hit.getBlockPos().up();
            return mc.world.getBlockState(pos).getCollisionShape(mc.world, pos).isEmpty()
                    && mc.world.getBlockState(pos.up()).getCollisionShape(mc.world, pos.up()).isEmpty()
                ? new Vec3d((double)pos.getX() + 0.5, (double)pos.getY(), (double)pos.getZ() + 0.5)
                : null;
        }

        return null;
    }

    private boolean teleportTo(Vec3d teleportTarget) {
        Vec3d entityPos = mc.player.getEntityPos();
        double distance = entityPos.distanceTo(teleportTarget);
        if (distance > (double)this.maxDistance.getValue().floatValue() + 2.0) {
            return false;
        } else {
            int i = Math.max(1, (int)Math.ceil(distance / 8.5));

            for (int j = 1; j <= i; j++) {
                Vec3d vec = entityPos.lerp(teleportTarget, (double)j / (double)i);
                mc.player.networkHandler.sendPacket(new PositionAndOnGround(vec.x, vec.y, vec.z, j == i, false));
            }

            mc.player.setPosition(teleportTarget);
            mc.player.setVelocity(Vec3d.ZERO);
            return true;
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.teleportTarget = null;
    }

    @Subscribe
    public void onKey(KeyEvent keyEvent) {
        if (mc.player != null && mc.world != null && mc.currentScreen == null) {
            int i = keyEvent.getKey();
            if (i != -1) {
                if (i == this.teleportKey.getValue()) {
                    Vec3d teleportTarget = this.findTeleportTarget();
                    if (teleportTarget != null) {
                        Vec3d entityPos = mc.player.getEntityPos();
                        if (this.teleportTo(teleportTarget)) {
                            this.teleportTarget = entityPos;
                        }
                    }
                } else if (i == this.backKey.getValue() && this.teleportTarget != null && this.teleportTo(this.teleportTarget)) {
                    this.teleportTarget = null;
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.teleportTarget = null;
    }
}
