package zelesta.hud.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import org.joml.Matrix4f;
import org.joml.Vector4f;

@Environment(EnvType.CLIENT)
public final class ScreenProjection {
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static final Vector4f VECTOR4F = new Vector4f();
    private static boolean flag;

    private ScreenProjection() {
    }

    public static void capture(Matrix4f var0, Matrix4f var1) {
        var1.mul(var0, MATRIX4F);
        flag = true;
    }

    public static boolean isInFront(Vec3d var0) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (flag && minecraftclient.gameRenderer != null) {
            Vec3d vec3d = minecraftclient.gameRenderer.getCamera().getCameraPos();
            Vector4f vector4f = new Vector4f(
                (float)(var0.x - vec3d.x), (float)(var0.y - vec3d.y), (float)(var0.z - vec3d.z), 1.0F
            );
            MATRIX4F.transform(vector4f);
            return vector4f.w > 0.0F;
        } else {
            return false;
        }
    }

    public static float[] project(Vec3d var0, float var1, float var2) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (flag && minecraftclient.gameRenderer != null) {
            Vec3d vec3d = minecraftclient.gameRenderer.getCamera().getCameraPos();
            VECTOR4F.set(
                (float)(var0.x - vec3d.x), (float)(var0.y - vec3d.y), (float)(var0.z - vec3d.z), 1.0F
            );
            MATRIX4F.transform(VECTOR4F);
            if (VECTOR4F.w <= 0.0F) {
                return null;
            } else {
                float f = VECTOR4F.x / VECTOR4F.w;
                float f1 = VECTOR4F.y / VECTOR4F.w;
                return new float[]{(f * 0.5F + 0.5F) * var1, (0.5F - f1 * 0.5F) * var2};
            }
        } else {
            return null;
        }
    }
}
