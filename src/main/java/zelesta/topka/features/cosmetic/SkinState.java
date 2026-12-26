package zelesta.topka.features.cosmetic;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.AbstractClientPlayerEntity;

@Environment(EnvType.CLIENT)
public enum SkinState {
    CROUCH,
    GLIDE,
    SWIM,
    FALL,
    JUMP,
    SPRINT,
    WALK_BACK,
    WALK;

    public static SkinState of(AbstractClientPlayerEntity var0) {
        if (var0.isGliding()) {
            return GLIDE;
        } else if (var0.isSwimming() || var0.isTouchingWater()) {
            return SWIM;
        } else if (var0.isInSneakingPose()) {
            return CROUCH;
        } else {
            Vec3d vec3d = var0.getVelocity();
            if (!var0.isOnGround()) {
                return vec3d.y < -0.12F ? FALL : JUMP;
            } else if (vec3d.x * vec3d.x + vec3d.z * vec3d.z < 0.0025F) {
                return null;
            } else if (var0.isSprinting()) {
                return SPRINT;
            } else {
                float f = var0.getBodyYaw() * (float) (Math.PI / 180.0);
                double d0 = -vec3d.x * (double)MathHelper.sin((double)f) + vec3d.z * (double)MathHelper.cos((double)f);
                return d0 < -0.02F ? WALK_BACK : WALK;
            }
        }
    }
}
