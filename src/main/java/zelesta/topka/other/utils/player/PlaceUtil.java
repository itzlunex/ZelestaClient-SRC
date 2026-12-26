package zelesta.topka.other.utils.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.BlockHitResult;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.combat.CrystalUtil;

@Environment(EnvType.CLIENT)
public final class PlaceUtil implements IMinecraft {
    public static boolean place(BlockPos var0, int var1, boolean var2, boolean var3) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            BlockHitResult blockhitresult = CrystalUtil.buildPlacementHit(var0);
            if (blockhitresult == null) {
                return false;
            } else {
                if (var2) {
                    CrystalUtil.aimAt(blockhitresult.getPos());
                }

                return CrystalUtil.place(blockhitresult, var1, var3);
            }
        } else {
            return false;
        }
    }

    private PlaceUtil() {
    }

    public static void aimAt(Vec3d var0) {
        if (mc.player != null) {
            Vec3d vec3d = var0.subtract(mc.player.getEyePos());
            float f = (float)Math.toDegrees(Math.atan2(vec3d.z, vec3d.x)) - 90.0F;
            float f1 = (float)MathHelper.clamp(
                -Math.toDegrees(Math.atan2(vec3d.y, Math.hypot(vec3d.x, vec3d.z))), -90.0, 90.0
            );
            RotationComponent.update(new Rotation(MathHelper.wrapDegrees(f), f1), 180.0F, 180.0F, 0, 3);
        }
    }

    public static Direction sideTowardsPlayer(BlockPos var0) {
        Vec3d vec3d = mc.player.getEyePos();
        Vec3d vec3d1 = Vec3d.ofCenter(var0);
        double d0 = vec3d.x - vec3d1.x;
        double d1 = vec3d.y - vec3d1.y;
        double d2 = vec3d.z - vec3d1.z;
        if (Math.abs(d0) > Math.abs(d1) && Math.abs(d0) > Math.abs(d2)) {
            return d0 > 0.0 ? Direction.EAST : Direction.WEST;
        } else if (Math.abs(d2) > Math.abs(d1)) {
            return d2 > 0.0 ? Direction.SOUTH : Direction.NORTH;
        } else {
            return d1 > 0.0 ? Direction.UP : Direction.DOWN;
        }
    }
}
