package zelesta.topka.features.cosmetic;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

@Environment(EnvType.CLIENT)
public final class CapeMesh {
    private static final int INT_VALUE = 16;
    private static final float FLOAT_VALUE = 0.3125F;
    private static final float FLOAT_VALUE_2 = -0.0625F;
    private static final float FLOAT_VALUE_3 = 0.0625F;
    private static final float FLOAT_VALUE_4 = 1.5F;
    private final MatrixStack matrixStack = new MatrixStack();
    private final Matrix4f[] matrix4fs = new Matrix4f[16];
    private final Vector3f[] vector3fs = new Vector3f[16];
    private final Vector3f[] vector3fs2 = new Vector3f[16];

    private static float waveAngle(int var0, boolean isSubmergedInWater) {
        long i = System.currentTimeMillis() / (long)(isSubmergedInWater ? 9 : 3) % 360L;
        float f = (float)(var0 + 1) / 16.0F;
        return (float)(Math.sin(Math.toRadians((double)(f * 360.0F - (float)i))) * 1.5);
    }

    public CapeMesh() {
        for (int i = 0; i < 16; i++) {
            this.matrix4fs[i] = new Matrix4f();
        }
    }

    public void buildSegments(Matrix4f positionMatrix, CapeSimulation simulation, float tickProgress, boolean isSubmergedInWater) {
        for (int i = 0; i < 16; i++) {
            this.matrixStack.loadIdentity();
            this.matrixStack.peek().getPositionMatrix().set(positionMatrix);
            applySegmentTransform(this.matrixStack, simulation, tickProgress, i, isSubmergedInWater);
            this.matrix4fs[i].set(this.matrixStack.peek().getPositionMatrix());
        }
    }

    public void emitTextured(VertexConsumer buffer, int var2, TextureStrip strip) {
        boolean flag = var2 == 15728880;
        float vScale = strip.vScale();
        float vOffset = strip.vOffset();

        for (int i = 0; i < 16; i++) {
            int j = Math.max(i - 1, 0);
            this.vector3fs[i] = segmentNormal(
                this.matrix4fs[j],
                this.matrix4fs[j],
                this.matrix4fs[i],
                0.3125F,
                (float)i * 0.0625F,
                -0.0625F,
                -0.3125F,
                (float)i * 0.0625F,
                -0.0625F,
                0.3125F,
                (float)(i + 1) * 0.0625F,
                -0.0625F,
                flag
            );
            this.vector3fs2[i] = segmentNormal(
                this.matrix4fs[j],
                this.matrix4fs[j],
                this.matrix4fs[i],
                0.3125F,
                (float)(i + 1) * 0.0625F,
                0.0F,
                -0.3125F,
                (float)(i + 1) * 0.0625F,
                0.0F,
                0.3125F,
                (float)i * 0.0625F,
                0.0F,
                flag
            );
        }

        for (int k = 0; k < 16; k++) {
            Matrix4f matrix4f = this.matrix4fs[k];
            Matrix4f matrix4f2 = this.matrix4fs[Math.max(k - 1, 0)];
            if (k == 0) {
                Vector3f vector3f = segmentNormal(
                    this.matrix4fs[0], this.matrix4fs[0], this.matrix4fs[0], 0.3125F, 0.0F, 0.0F, -0.3125F, 0.0F, 0.0F, 0.3125F, 0.0F, 0.0625F, flag
                );
                putVertex(buffer, this.matrix4fs[0], 0.3125F, 0.0F, 0.0F, 0.171875F, 0.03125F, var2, vector3f, vScale, vOffset);
                putVertex(buffer, this.matrix4fs[0], -0.3125F, 0.0F, 0.0F, 0.015625F, 0.03125F, var2, vector3f, vScale, vOffset);
                putVertex(buffer, this.matrix4fs[0], -0.3125F, 0.0F, -0.0625F, 0.015625F, 0.0F, var2, vector3f, vScale, vOffset);
                putVertex(buffer, this.matrix4fs[0], 0.3125F, 0.0F, -0.0625F, 0.171875F, 0.0F, var2, vector3f, vScale, vOffset);
            }

            if (k == 15) {
                Vector3f vector3f = segmentNormal(matrix4f, matrix4f, matrix4f, 0.3125F, 1.0F, -0.0625F, -0.3125F, 1.0F, -0.0625F, 0.3125F, 1.0F, 0.0F, flag);
                putVertex(buffer, matrix4f, 0.3125F, 1.0F, -0.0625F, 0.328125F, 0.0F, var2, vector3f, vScale, vOffset);
                putVertex(buffer, matrix4f, -0.3125F, 1.0F, -0.0625F, 0.171875F, 0.0F, var2, vector3f, vScale, vOffset);
                putVertex(buffer, matrix4f, -0.3125F, 1.0F, 0.0F, 0.171875F, 0.03125F, var2, vector3f, vScale, vOffset);
                putVertex(buffer, matrix4f, 0.3125F, 1.0F, 0.0F, 0.328125F, 0.03125F, var2, vector3f, vScale, vOffset);
            }

            float f5 = 0.03125F * (float)(k + 1);
            float f2 = f5 + 0.03125F;
            float f3 = (float)(k + 1) * 0.0625F;
            float f4 = (float)k * 0.0625F;
            Vector3f vector3f = segmentNormal(matrix4f, matrix4f, matrix4f2, -0.3125F, f3, 0.0F, -0.3125F, f3, -0.0625F, -0.3125F, f4, 0.0F, flag);
            putVertex(buffer, matrix4f, -0.3125F, f3, 0.0F, 0.0F, f2, var2, vector3f, vScale, vOffset);
            putVertex(buffer, matrix4f, -0.3125F, f3, -0.0625F, 0.015625F, f2, var2, vector3f, vScale, vOffset);
            putVertex(buffer, matrix4f2, -0.3125F, f4, -0.0625F, 0.015625F, f5, var2, vector3f, vScale, vOffset);
            putVertex(buffer, matrix4f2, -0.3125F, f4, 0.0F, 0.0F, f5, var2, vector3f, vScale, vOffset);
            Vector3f vector3f2 = segmentNormal(matrix4f, matrix4f, matrix4f2, 0.3125F, f3, -0.0625F, 0.3125F, f3, 0.0F, 0.3125F, f4, -0.0625F, flag);
            putVertex(buffer, matrix4f, 0.3125F, f3, -0.0625F, 0.171875F, f2, var2, vector3f2, vScale, vOffset);
            putVertex(buffer, matrix4f, 0.3125F, f3, 0.0F, 0.1875F, f2, var2, vector3f2, vScale, vOffset);
            putVertex(buffer, matrix4f2, 0.3125F, f4, 0.0F, 0.1875F, f5, var2, vector3f2, vScale, vOffset);
            putVertex(buffer, matrix4f2, 0.3125F, f4, -0.0625F, 0.171875F, f5, var2, vector3f2, vScale, vOffset);
            Vector3f vector3f3 = midpoint(this.vector3fs[k], this.vector3fs[Math.max(k - 1, 0)]);
            Vector3f vector3f4 = midpoint(this.vector3fs[k], this.vector3fs[Math.min(k + 1, 15)]);
            putVertex(buffer, matrix4f2, 0.3125F, f4, -0.0625F, 0.171875F, f5, var2, vector3f3, vScale, vOffset);
            putVertex(buffer, matrix4f2, -0.3125F, f4, -0.0625F, 0.015625F, f5, var2, vector3f3, vScale, vOffset);
            putVertex(buffer, matrix4f, -0.3125F, f3, -0.0625F, 0.015625F, f2, var2, vector3f4, vScale, vOffset);
            putVertex(buffer, matrix4f, 0.3125F, f3, -0.0625F, 0.171875F, f2, var2, vector3f4, vScale, vOffset);
            Vector3f vector3f5 = midpoint(this.vector3fs2[k], this.vector3fs2[Math.max(k - 1, 0)]);
            Vector3f vector3f6 = midpoint(this.vector3fs2[k], this.vector3fs2[Math.min(k + 1, 15)]);
            putVertex(buffer, matrix4f2, 0.3125F, f4, 0.0F, 0.1875F, f5, var2, vector3f5, vScale, vOffset);
            putVertex(buffer, matrix4f2, -0.3125F, f4, 0.0F, 0.34375F, f5, var2, vector3f5, vScale, vOffset);
            putVertex(buffer, matrix4f, -0.3125F, f3, 0.0F, 0.34375F, f2, var2, vector3f6, vScale, vOffset);
            putVertex(buffer, matrix4f, 0.3125F, f3, 0.0F, 0.1875F, f2, var2, vector3f6, vScale, vOffset);
        }
    }

    public void emitShape(VertexConsumer buffer) {
        for (int i = 0; i < 16; i++) {
            Matrix4f matrix4f = this.matrix4fs[i];
            Matrix4f matrix4f2 = this.matrix4fs[Math.max(i - 1, 0)];
            if (i == 0) {
                putPlainVertex(buffer, matrix4f, 0.3125F, 0.0F, 0.0F);
                putPlainVertex(buffer, matrix4f, -0.3125F, 0.0F, 0.0F);
                putPlainVertex(buffer, matrix4f, -0.3125F, 0.0F, -0.0625F);
                putPlainVertex(buffer, matrix4f, 0.3125F, 0.0F, -0.0625F);
            }

            float f = (float)(i + 1) * 0.0625F;
            float f1 = (float)i * 0.0625F;
            putPlainVertex(buffer, matrix4f, -0.3125F, f, 0.0F);
            putPlainVertex(buffer, matrix4f, -0.3125F, f, -0.0625F);
            putPlainVertex(buffer, matrix4f2, -0.3125F, f1, -0.0625F);
            putPlainVertex(buffer, matrix4f2, -0.3125F, f1, 0.0F);
            putPlainVertex(buffer, matrix4f, 0.3125F, f, -0.0625F);
            putPlainVertex(buffer, matrix4f, 0.3125F, f, 0.0F);
            putPlainVertex(buffer, matrix4f2, 0.3125F, f1, 0.0F);
            putPlainVertex(buffer, matrix4f2, 0.3125F, f1, -0.0625F);
            putPlainVertex(buffer, matrix4f2, 0.3125F, f1, -0.0625F);
            putPlainVertex(buffer, matrix4f2, -0.3125F, f1, -0.0625F);
            putPlainVertex(buffer, matrix4f, -0.3125F, f, -0.0625F);
            putPlainVertex(buffer, matrix4f, 0.3125F, f, -0.0625F);
            putPlainVertex(buffer, matrix4f2, 0.3125F, f1, 0.0F);
            putPlainVertex(buffer, matrix4f2, -0.3125F, f1, 0.0F);
            putPlainVertex(buffer, matrix4f, -0.3125F, f, 0.0F);
            putPlainVertex(buffer, matrix4f, 0.3125F, f, 0.0F);
        }

        Matrix4f matrix4f = this.matrix4fs[15];
        putPlainVertex(buffer, matrix4f, 0.3125F, 1.0F, -0.0625F);
        putPlainVertex(buffer, matrix4f, -0.3125F, 1.0F, -0.0625F);
        putPlainVertex(buffer, matrix4f, -0.3125F, 1.0F, 0.0F);
        putPlainVertex(buffer, matrix4f, 0.3125F, 1.0F, 0.0F);
    }

    private static float segmentAngle(CapeSimulation simulation, float tickProgress, int var2) {
        int i = var2 == 15 ? var2 - 1 : var2;
        float f = simulation.lerpX(i, tickProgress);
        float f1 = simulation.lerpY(i, tickProgress);
        float f2 = simulation.lerpX(i + 1, tickProgress);
        float f3 = simulation.lerpY(i + 1, tickProgress);
        return (float)(Math.toDegrees(Math.atan2((double)(f2 - f), (double)(f3 - f1))) + 180.0);
    }

    private static Vector3f segmentNormal(
        Matrix4f matrix4f,
        Matrix4f matrix4f2,
        Matrix4f matrix4f3,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        float var11,
        boolean var12
    ) {
        Vector3f vector3f = transformPoint(matrix4f, var3, var4, var5);
        Vector3f vector3f2 = transformPoint(matrix4f2, var6, var7, var8).sub(vector3f);
        Vector3f vector3f3 = transformPoint(matrix4f3, var9, var10, var11).sub(vector3f);
        vector3f2.cross(vector3f3).normalize();
        return var12 ? vector3f2.mul(-1.0F) : vector3f2;
    }

    private static void putPlainVertex(VertexConsumer buffer, Matrix4f matrix4f, float var2, float var3, float var4) {
        buffer.vertex(matrix4f, var2, var3, var4).color(-1);
    }

    private static void applySegmentTransform(MatrixStack matrices, CapeSimulation simulation, float tickProgress, int var3, boolean isSubmergedInWater) {
        matrices.translate(0.0F, 0.0F, 0.125F);
        float f = Math.min(simulation.lerpX(var3, tickProgress) - simulation.lerpX(0, tickProgress), 0.0F);
        float f1 = simulation.lerpY(0, tickProgress) - (float)var3 - simulation.lerpY(var3, tickProgress);
        float f2 = simulation.lerpZ(0, tickProgress) - simulation.lerpZ(var3, tickProgress);
        float f3 = segmentAngle(simulation, tickProgress, var3);
        float f4 = waveAngle(var3, isSubmergedInWater);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(6.0F + f4));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
        matrices.translate(-f2 / 16.0F, f1 / 16.0F, f / 16.0F);
        matrices.translate(0.0F, 0.03F, -0.03F);
        matrices.translate(0.0F, (float)var3 / 16.0F, 0.0F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-f3));
        matrices.translate(0.0F, (float)(-var3) / 16.0F, 0.0F);
        matrices.translate(0.0F, -0.03F, 0.03F);
    }

    private static Vector3f transformPoint(Matrix4f matrix4f, float var1, float var2, float var3) {
        Vector4f vector4f = matrix4f.transform(new Vector4f(var1, var2, var3, 1.0F));
        return new Vector3f(vector4f.x, vector4f.y, vector4f.z);
    }

    private static void putVertex(
        VertexConsumer buffer, Matrix4f matrix4f, float var2, float var3, float var4, float var5, float var6, int var7, Vector3f vector3f, float vScale, float vOffset
    ) {
        buffer.vertex(matrix4f, var2, var3, var4)
            .color(1.0F, 1.0F, 1.0F, 1.0F)
            .texture(var5, var6 * vScale + vOffset)
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(var7)
            .normal(vector3f.x, vector3f.y, vector3f.z);
    }

    private static Vector3f midpoint(Vector3f vector3f, Vector3f vector3f2) {
        return new Vector3f((vector3f.x + vector3f2.x) / 2.0F, (vector3f.y + vector3f2.y) / 2.0F, (vector3f.z + vector3f2.z) / 2.0F);
    }
}
