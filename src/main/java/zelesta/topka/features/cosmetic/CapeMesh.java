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

    private static float priv_qbm(int var0, boolean var1) {
        long i = System.currentTimeMillis() / (long)(var1 ? 9 : 3) % 360L;
        float f = (float)(var0 + 1) / 16.0F;
        return (float)(Math.sin(Math.toRadians((double)(f * 360.0F - (float)i))) * 1.5);
    }

    public CapeMesh() {
        for (int i = 0; i < 16; i++) {
            this.matrix4fs[i] = new Matrix4f();
        }
    }

    public void buildSegments(Matrix4f var1, CapeSimulation var2, float var3, boolean var4) {
        for (int i = 0; i < 16; i++) {
            this.matrixStack.loadIdentity();
            this.matrixStack.peek().getPositionMatrix().set(var1);
            priv_kbm(this.matrixStack, var2, var3, i, var4);
            this.matrix4fs[i].set(this.matrixStack.peek().getPositionMatrix());
        }
    }

    public void emitTextured(VertexConsumer var1, int var2, TextureStrip var3) {
        boolean flag = var2 == 15728880;
        float f = var3.vScale();
        float f1 = var3.vOffset();

        for (int i = 0; i < 16; i++) {
            int j = Math.max(i - 1, 0);
            this.vector3fs[i] = priv_zbm(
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
            this.vector3fs2[i] = priv_zbm(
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
            Matrix4f matrix4f1 = this.matrix4fs[k];
            Matrix4f matrix4f = this.matrix4fs[Math.max(k - 1, 0)];
            if (k == 0) {
                Vector3f vector3f = priv_zbm(
                    this.matrix4fs[0], this.matrix4fs[0], this.matrix4fs[0], 0.3125F, 0.0F, 0.0F, -0.3125F, 0.0F, 0.0F, 0.3125F, 0.0F, 0.0625F, flag
                );
                priv_xbm(var1, this.matrix4fs[0], 0.3125F, 0.0F, 0.0F, 0.171875F, 0.03125F, var2, vector3f, f, f1);
                priv_xbm(var1, this.matrix4fs[0], -0.3125F, 0.0F, 0.0F, 0.015625F, 0.03125F, var2, vector3f, f, f1);
                priv_xbm(var1, this.matrix4fs[0], -0.3125F, 0.0F, -0.0625F, 0.015625F, 0.0F, var2, vector3f, f, f1);
                priv_xbm(var1, this.matrix4fs[0], 0.3125F, 0.0F, -0.0625F, 0.171875F, 0.0F, var2, vector3f, f, f1);
            }

            if (k == 15) {
                Vector3f vector3f7 = priv_zbm(matrix4f1, matrix4f1, matrix4f1, 0.3125F, 1.0F, -0.0625F, -0.3125F, 1.0F, -0.0625F, 0.3125F, 1.0F, 0.0F, flag);
                priv_xbm(var1, matrix4f1, 0.3125F, 1.0F, -0.0625F, 0.328125F, 0.0F, var2, vector3f7, f, f1);
                priv_xbm(var1, matrix4f1, -0.3125F, 1.0F, -0.0625F, 0.171875F, 0.0F, var2, vector3f7, f, f1);
                priv_xbm(var1, matrix4f1, -0.3125F, 1.0F, 0.0F, 0.171875F, 0.03125F, var2, vector3f7, f, f1);
                priv_xbm(var1, matrix4f1, 0.3125F, 1.0F, 0.0F, 0.328125F, 0.03125F, var2, vector3f7, f, f1);
            }

            float f5 = 0.03125F * (float)(k + 1);
            float f2 = f5 + 0.03125F;
            float f3 = (float)(k + 1) * 0.0625F;
            float f4 = (float)k * 0.0625F;
            Vector3f vector3f1 = priv_zbm(matrix4f1, matrix4f1, matrix4f, -0.3125F, f3, 0.0F, -0.3125F, f3, -0.0625F, -0.3125F, f4, 0.0F, flag);
            priv_xbm(var1, matrix4f1, -0.3125F, f3, 0.0F, 0.0F, f2, var2, vector3f1, f, f1);
            priv_xbm(var1, matrix4f1, -0.3125F, f3, -0.0625F, 0.015625F, f2, var2, vector3f1, f, f1);
            priv_xbm(var1, matrix4f, -0.3125F, f4, -0.0625F, 0.015625F, f5, var2, vector3f1, f, f1);
            priv_xbm(var1, matrix4f, -0.3125F, f4, 0.0F, 0.0F, f5, var2, vector3f1, f, f1);
            Vector3f vector3f2 = priv_zbm(matrix4f1, matrix4f1, matrix4f, 0.3125F, f3, -0.0625F, 0.3125F, f3, 0.0F, 0.3125F, f4, -0.0625F, flag);
            priv_xbm(var1, matrix4f1, 0.3125F, f3, -0.0625F, 0.171875F, f2, var2, vector3f2, f, f1);
            priv_xbm(var1, matrix4f1, 0.3125F, f3, 0.0F, 0.1875F, f2, var2, vector3f2, f, f1);
            priv_xbm(var1, matrix4f, 0.3125F, f4, 0.0F, 0.1875F, f5, var2, vector3f2, f, f1);
            priv_xbm(var1, matrix4f, 0.3125F, f4, -0.0625F, 0.171875F, f5, var2, vector3f2, f, f1);
            Vector3f vector3f3 = priv_rbm(this.vector3fs[k], this.vector3fs[Math.max(k - 1, 0)]);
            Vector3f vector3f4 = priv_rbm(this.vector3fs[k], this.vector3fs[Math.min(k + 1, 15)]);
            priv_xbm(var1, matrix4f, 0.3125F, f4, -0.0625F, 0.171875F, f5, var2, vector3f3, f, f1);
            priv_xbm(var1, matrix4f, -0.3125F, f4, -0.0625F, 0.015625F, f5, var2, vector3f3, f, f1);
            priv_xbm(var1, matrix4f1, -0.3125F, f3, -0.0625F, 0.015625F, f2, var2, vector3f4, f, f1);
            priv_xbm(var1, matrix4f1, 0.3125F, f3, -0.0625F, 0.171875F, f2, var2, vector3f4, f, f1);
            Vector3f vector3f5 = priv_rbm(this.vector3fs2[k], this.vector3fs2[Math.max(k - 1, 0)]);
            Vector3f vector3f6 = priv_rbm(this.vector3fs2[k], this.vector3fs2[Math.min(k + 1, 15)]);
            priv_xbm(var1, matrix4f, 0.3125F, f4, 0.0F, 0.1875F, f5, var2, vector3f5, f, f1);
            priv_xbm(var1, matrix4f, -0.3125F, f4, 0.0F, 0.34375F, f5, var2, vector3f5, f, f1);
            priv_xbm(var1, matrix4f1, -0.3125F, f3, 0.0F, 0.34375F, f2, var2, vector3f6, f, f1);
            priv_xbm(var1, matrix4f1, 0.3125F, f3, 0.0F, 0.1875F, f2, var2, vector3f6, f, f1);
        }
    }

    public void emitShape(VertexConsumer var1) {
        for (int i = 0; i < 16; i++) {
            Matrix4f matrix4f = this.matrix4fs[i];
            Matrix4f matrix4f1 = this.matrix4fs[Math.max(i - 1, 0)];
            if (i == 0) {
                priv_ebm(var1, matrix4f, 0.3125F, 0.0F, 0.0F);
                priv_ebm(var1, matrix4f, -0.3125F, 0.0F, 0.0F);
                priv_ebm(var1, matrix4f, -0.3125F, 0.0F, -0.0625F);
                priv_ebm(var1, matrix4f, 0.3125F, 0.0F, -0.0625F);
            }

            float f = (float)(i + 1) * 0.0625F;
            float f1 = (float)i * 0.0625F;
            priv_ebm(var1, matrix4f, -0.3125F, f, 0.0F);
            priv_ebm(var1, matrix4f, -0.3125F, f, -0.0625F);
            priv_ebm(var1, matrix4f1, -0.3125F, f1, -0.0625F);
            priv_ebm(var1, matrix4f1, -0.3125F, f1, 0.0F);
            priv_ebm(var1, matrix4f, 0.3125F, f, -0.0625F);
            priv_ebm(var1, matrix4f, 0.3125F, f, 0.0F);
            priv_ebm(var1, matrix4f1, 0.3125F, f1, 0.0F);
            priv_ebm(var1, matrix4f1, 0.3125F, f1, -0.0625F);
            priv_ebm(var1, matrix4f1, 0.3125F, f1, -0.0625F);
            priv_ebm(var1, matrix4f1, -0.3125F, f1, -0.0625F);
            priv_ebm(var1, matrix4f, -0.3125F, f, -0.0625F);
            priv_ebm(var1, matrix4f, 0.3125F, f, -0.0625F);
            priv_ebm(var1, matrix4f1, 0.3125F, f1, 0.0F);
            priv_ebm(var1, matrix4f1, -0.3125F, f1, 0.0F);
            priv_ebm(var1, matrix4f, -0.3125F, f, 0.0F);
            priv_ebm(var1, matrix4f, 0.3125F, f, 0.0F);
        }

        Matrix4f matrix4f2 = this.matrix4fs[15];
        priv_ebm(var1, matrix4f2, 0.3125F, 1.0F, -0.0625F);
        priv_ebm(var1, matrix4f2, -0.3125F, 1.0F, -0.0625F);
        priv_ebm(var1, matrix4f2, -0.3125F, 1.0F, 0.0F);
        priv_ebm(var1, matrix4f2, 0.3125F, 1.0F, 0.0F);
    }

    private static float priv_dbm(CapeSimulation var0, float var1, int var2) {
        int i = var2 == 15 ? var2 - 1 : var2;
        float f = var0.lerpX(i, var1);
        float f1 = var0.lerpY(i, var1);
        float f2 = var0.lerpX(i + 1, var1);
        float f3 = var0.lerpY(i + 1, var1);
        return (float)(Math.toDegrees(Math.atan2((double)(f2 - f), (double)(f3 - f1))) + 180.0);
    }

    private static Vector3f priv_zbm(
        Matrix4f var0,
        Matrix4f var1,
        Matrix4f var2,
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
        Vector3f vector3f = priv_sbm(var0, var3, var4, var5);
        Vector3f vector3f1 = priv_sbm(var1, var6, var7, var8).sub(vector3f);
        Vector3f vector3f2 = priv_sbm(var2, var9, var10, var11).sub(vector3f);
        vector3f1.cross(vector3f2).normalize();
        return var12 ? vector3f1.mul(-1.0F) : vector3f1;
    }

    private static void priv_ebm(VertexConsumer var0, Matrix4f var1, float var2, float var3, float var4) {
        var0.vertex(var1, var2, var3, var4).color(-1);
    }

    private static void priv_kbm(MatrixStack var0, CapeSimulation var1, float var2, int var3, boolean var4) {
        var0.translate(0.0F, 0.0F, 0.125F);
        float f = Math.min(var1.lerpX(var3, var2) - var1.lerpX(0, var2), 0.0F);
        float f1 = var1.lerpY(0, var2) - (float)var3 - var1.lerpY(var3, var2);
        float f2 = var1.lerpZ(0, var2) - var1.lerpZ(var3, var2);
        float f3 = priv_dbm(var1, var2, var3);
        float f4 = priv_qbm(var3, var4);
        var0.multiply(RotationAxis.POSITIVE_X.rotationDegrees(6.0F + f4));
        var0.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
        var0.translate(-f2 / 16.0F, f1 / 16.0F, f / 16.0F);
        var0.translate(0.0F, 0.03F, -0.03F);
        var0.translate(0.0F, (float)var3 / 16.0F, 0.0F);
        var0.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-f3));
        var0.translate(0.0F, (float)(-var3) / 16.0F, 0.0F);
        var0.translate(0.0F, -0.03F, 0.03F);
    }

    private static Vector3f priv_sbm(Matrix4f var0, float var1, float var2, float var3) {
        Vector4f vector4f = var0.transform(new Vector4f(var1, var2, var3, 1.0F));
        return new Vector3f(vector4f.x, vector4f.y, vector4f.z);
    }

    private static void priv_xbm(
        VertexConsumer var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, int var7, Vector3f var8, float var9, float var10
    ) {
        var0.vertex(var1, var2, var3, var4)
            .color(1.0F, 1.0F, 1.0F, 1.0F)
            .texture(var5, var6 * var9 + var10)
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(var7)
            .normal(var8.x, var8.y, var8.z);
    }

    private static Vector3f priv_rbm(Vector3f var0, Vector3f var1) {
        return new Vector3f((var0.x + var1.x) / 2.0F, (var0.y + var1.y) / 2.0F, (var0.z + var1.z) / 2.0F);
    }
}
