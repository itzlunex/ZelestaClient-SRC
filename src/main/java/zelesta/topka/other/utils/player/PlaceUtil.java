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
    public static boolean place(BlockPos blockPos, int slot, boolean var2, boolean swing) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            BlockHitResult placementHit = CrystalUtil.buildPlacementHit(blockPos);
            if (placementHit == null) {
                return false;
            } else {
                if (var2) {
                    CrystalUtil.aimAt(placementHit.getPos());
                }

                return CrystalUtil.place(placementHit, slot, swing);
            }
        } else {
            return false;
        }
    }

    private PlaceUtil() {
    }

    public static void aimAt(Vec3d pos) {
        if (mc.player != null) {
            Vec3d vec = pos.subtract(mc.player.getEyePos());
            float f = (float)Math.toDegrees(Math.atan2(vec.z, vec.x)) - 90.0F;
            float clamped = (float)MathHelper.clamp(
                -Math.toDegrees(Math.atan2(vec.y, Math.hypot(vec.x, vec.z))), -90.0, 90.0
            );
            RotationComponent.update(new Rotation(MathHelper.wrapDegrees(f), clamped), 180.0F, 180.0F, 0, 3);
        }
    }

    public static Direction sideTowardsPlayer(BlockPos pos) {
        Vec3d eyePos = mc.player.getEyePos();
        Vec3d vec = Vec3d.ofCenter(pos);
        double deltaX = eyePos.x - vec.x;
        double deltaY = eyePos.y - vec.y;
        double deltaZ = eyePos.z - vec.z;
        if (Math.abs(deltaX) > Math.abs(deltaY) && Math.abs(deltaX) > Math.abs(deltaZ)) {
            return deltaX > 0.0 ? Direction.EAST : Direction.WEST;
        } else if (Math.abs(deltaZ) > Math.abs(deltaY)) {
            return deltaZ > 0.0 ? Direction.SOUTH : Direction.NORTH;
        } else {
            return deltaY > 0.0 ? Direction.UP : Direction.DOWN;
        }
    }
}
