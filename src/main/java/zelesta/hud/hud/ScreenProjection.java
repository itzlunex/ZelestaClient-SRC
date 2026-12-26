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

    public static void capture(Matrix4f matrix, Matrix4f matrix2) {
        matrix2.mul(matrix, MATRIX4F);
        flag = true;
    }

    public static boolean isInFront(Vec3d vec) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (flag && client.gameRenderer != null) {
            Vec3d cameraPos = client.gameRenderer.getCamera().getCameraPos();
            Vector4f vector4f = new Vector4f(
                (float)(vec.x - cameraPos.x), (float)(vec.y - cameraPos.y), (float)(vec.z - cameraPos.z), 1.0F
            );
            MATRIX4F.transform(vector4f);
            return vector4f.w > 0.0F;
        } else {
            return false;
        }
    }

    public static float[] project(Vec3d vec, float width, float scaledWindowHeight) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (flag && client.gameRenderer != null) {
            Vec3d cameraPos = client.gameRenderer.getCamera().getCameraPos();
            VECTOR4F.set(
                (float)(vec.x - cameraPos.x), (float)(vec.y - cameraPos.y), (float)(vec.z - cameraPos.z), 1.0F
            );
            MATRIX4F.transform(VECTOR4F);
            if (VECTOR4F.w <= 0.0F) {
                return null;
            } else {
                float f = VECTOR4F.x / VECTOR4F.w;
                float f1 = VECTOR4F.y / VECTOR4F.w;
                return new float[]{(f * 0.5F + 0.5F) * width, (0.5F - f1 * 0.5F) * scaledWindowHeight};
            }
        } else {
            return null;
        }
    }
}
