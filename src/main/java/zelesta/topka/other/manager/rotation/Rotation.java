package zelesta.topka.other.manager.rotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import org.joml.Vector2f;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public class Rotation implements IMinecraft {
    public float yaw;
    public float pitch;

    public Rotation(Entity player) {
        this.yaw = player.getYaw();
        this.pitch = player.getPitch();
    }

    public Rotation(float yaw, float pitch) {
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public static Rotation between(Vec3d eyePos, Vec3d point) {
        Vec3d vec = point.subtract(eyePos);
        return new Rotation(
            (float)MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(vec.z, vec.x)) - 90.0),
            (float)MathHelper.clamp(-Math.toDegrees(Math.atan2(vec.y, Math.hypot(vec.x, vec.z))), -89.5, 89.5)
        );
    }

    public float getDelta(Rotation rotation) {
        float deltaYaw = MathHelper.wrapDegrees(rotation.yaw - this.yaw);
        float deltaPitch = rotation.pitch - this.pitch;
        return (float)Math.hypot((double)Math.abs(deltaYaw), (double)Math.abs(deltaPitch));
    }

    public double getDeltaDouble(Rotation rotation) {
        double deltaYaw = (double)MathHelper.wrapDegrees(rotation.yaw - this.yaw);
        double deltaPitch = (double)MathHelper.wrapDegrees(rotation.pitch - this.pitch);
        return Math.hypot(deltaYaw, deltaPitch);
    }

    public static Vector2f camera() {
        return new Vector2f(cameraYaw(), cameraPitch());
    }

    public static float cameraYaw() {
        return MathHelper.wrapDegrees(mc.gameRenderer.getCamera().getYaw() + (float)(mc.options.getPerspective().isFrontView() ? 180 : 0));
    }

    public static float cameraPitch() {
        return (float)(mc.options.getPerspective().isFrontView() ? -1 : 1) * mc.gameRenderer.getCamera().getPitch();
    }

    public float getYaw() {
        return this.yaw;
    }

    public float getPitch() {
        return this.pitch;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }
}
