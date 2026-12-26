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

    public Rotation(Entity var1) {
        this.yaw = var1.getYaw();
        this.pitch = var1.getPitch();
    }

    public Rotation(float var1, float var2) {
        this.yaw = var1;
        this.pitch = var2;
    }

    public static Rotation between(Vec3d var0, Vec3d var1) {
        Vec3d vec3d = var1.subtract(var0);
        return new Rotation(
            (float)MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(vec3d.z, vec3d.x)) - 90.0),
            (float)MathHelper.clamp(-Math.toDegrees(Math.atan2(vec3d.y, Math.hypot(vec3d.x, vec3d.z))), -89.5, 89.5)
        );
    }

    public float getDelta(Rotation var1) {
        float f = MathHelper.wrapDegrees(var1.yaw - this.yaw);
        float f1 = var1.pitch - this.pitch;
        return (float)Math.hypot((double)Math.abs(f), (double)Math.abs(f1));
    }

    public double getDeltaDouble(Rotation var1) {
        double d0 = (double)MathHelper.wrapDegrees(var1.yaw - this.yaw);
        double d1 = (double)MathHelper.wrapDegrees(var1.pitch - this.pitch);
        return Math.hypot(d0, d1);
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

    public void setYaw(float var1) {
        this.yaw = var1;
    }

    public void setPitch(float var1) {
        this.pitch = var1;
    }
}
