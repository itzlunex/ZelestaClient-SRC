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
    private static final double DOUBLE_VALUE = 8.5;
    private final BindSetting teleportKey = new BindSetting(this, "Teleport key");
    private final BindSetting backKey = new BindSetting(this, "Back key");
    private final NumberSetting maxDistance = new NumberSetting(this, "Max distance", 50.0F, 5.0F, 100.0F, 1.0F);
    private Vec3d vec3d;

    private Vec3d priv_tfc() {
        HitResult hitresult = mc.player.raycast((double)this.maxDistance.getValue().floatValue(), 1.0F, false);
        if (hitresult instanceof BlockHitResult blockhitresult && hitresult.getType() == Type.BLOCK) {
            BlockPos blockpos = blockhitresult.getBlockPos().up();
            return mc.world.getBlockState(blockpos).getCollisionShape(mc.world, blockpos).isEmpty()
                    && mc.world.getBlockState(blockpos.up()).getCollisionShape(mc.world, blockpos.up()).isEmpty()
                ? new Vec3d((double)blockpos.getX() + 0.5, (double)blockpos.getY(), (double)blockpos.getZ() + 0.5)
                : null;
        }

        return null;
    }

    private boolean priv_cfc(Vec3d var1) {
        Vec3d vec3dx = mc.player.getEntityPos();
        double d0 = vec3dx.distanceTo(var1);
        if (d0 > (double)this.maxDistance.getValue().floatValue() + 2.0) {
            return false;
        } else {
            int i = Math.max(1, (int)Math.ceil(d0 / 8.5));

            for (int j = 1; j <= i; j++) {
                Vec3d vec3d1 = vec3dx.lerp(var1, (double)j / (double)i);
                mc.player.networkHandler.sendPacket(new PositionAndOnGround(vec3d1.x, vec3d1.y, vec3d1.z, j == i, false));
            }

            mc.player.setPosition(var1);
            mc.player.setVelocity(Vec3d.ZERO);
            return true;
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.vec3d = null;
    }

    @Subscribe
    public void onKey(KeyEvent var1) {
        if (mc.player != null && mc.world != null && mc.currentScreen == null) {
            int i = var1.getKey();
            if (i != -1) {
                if (i == this.teleportKey.getValue()) {
                    Vec3d vec3dx = this.priv_tfc();
                    if (vec3dx != null) {
                        Vec3d vec3d1 = mc.player.getEntityPos();
                        if (this.priv_cfc(vec3dx)) {
                            this.vec3d = vec3d1;
                        }
                    }
                } else if (i == this.backKey.getValue() && this.vec3d != null && this.priv_cfc(this.vec3d)) {
                    this.vec3d = null;
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.vec3d = null;
    }
}
