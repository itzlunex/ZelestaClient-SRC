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

    public static SkinState of(AbstractClientPlayerEntity player) {
        if (player.isGliding()) {
            return GLIDE;
        } else if (player.isSwimming() || player.isTouchingWater()) {
            return SWIM;
        } else if (player.isInSneakingPose()) {
            return CROUCH;
        } else {
            Vec3d velocity = player.getVelocity();
            if (!player.isOnGround()) {
                return velocity.y < -0.12F ? FALL : JUMP;
            } else if (velocity.x * velocity.x + velocity.z * velocity.z < 0.0025F) {
                return null;
            } else if (player.isSprinting()) {
                return SPRINT;
            } else {
                float f = player.getBodyYaw() * (float) (Math.PI / 180.0);
                double d0 = -velocity.x * (double)MathHelper.sin((double)f) + velocity.z * (double)MathHelper.cos((double)f);
                return d0 < -0.02F ? WALK_BACK : WALK;
            }
        }
    }
}
