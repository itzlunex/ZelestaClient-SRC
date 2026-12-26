package zelesta.topka.other.utils.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.OverlayTexture;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public final class CubeBuilder {
    private static final float FLOAT_VALUE = 0.0625F;
    private final float floatValue;
    private final float floatValue2;
    private VertexConsumer vertexConsumer;
    private int intValue;

    public CubeBuilder(float var1, float var2) {
        this.floatValue = var1;
        this.floatValue2 = var2;
    }

    public void begin(VertexConsumer var1, int var2) {
        this.vertexConsumer = var1;
        this.intValue = var2;
    }

    private void priv_rlv(
        Matrix4f var1,
        boolean var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        float var11,
        float var12,
        float var13,
        float var14,
        float var15,
        float var16,
        float var17,
        float var18,
        float var19,
        float var20,
        float var21,
        float var22,
        float var23,
        float var24,
        float var25
    ) {
        if (var2) {
            float f = var6;
            var6 = var11;
            var11 = f;
            float f1 = var16;
            var16 = var21;
            var21 = f1;
        }

        this.priv_zlv(var1, var3, var4, var5, var6, var7, var23, var24, var25);
        this.priv_zlv(var1, var8, var9, var10, var11, var12, var23, var24, var25);
        this.priv_zlv(var1, var13, var14, var15, var16, var17, var23, var24, var25);
        this.priv_zlv(var1, var18, var19, var20, var21, var22, var23, var24, var25);
    }

    private void priv_zlv(Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9) {
        this.vertexConsumer
            .vertex(var1, var2, var3, var4)
            .color(1.0F, 1.0F, 1.0F, 1.0F)
            .texture(var5, var6)
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(this.intValue)
            .normal(var7, var8, var9);
    }

    public void cube(MatrixStack var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8, int var9, boolean var10) {
        float f = var2 * 0.0625F;
        float f1 = (var2 + var5) * 0.0625F;
        float f2 = var3 * 0.0625F;
        float f3 = (var3 + var6) * 0.0625F;
        float f4 = var4 * 0.0625F;
        float f5 = (var4 + var7) * 0.0625F;
        float f6 = (float)var8 / this.floatValue;
        float f7 = ((float)var8 + var7) / this.floatValue;
        float f8 = ((float)var8 + var7 + var5) / this.floatValue;
        float f9 = ((float)var8 + 2.0F * var7 + var5) / this.floatValue;
        float f10 = ((float)var8 + 2.0F * var7 + 2.0F * var5) / this.floatValue;
        float f11 = (float)var9 / this.floatValue2;
        float f12 = ((float)var9 + var7) / this.floatValue2;
        float f13 = ((float)var9 + var7 + var6) / this.floatValue2;
        Matrix4f matrix4f = var1.peek().getPositionMatrix();
        this.priv_rlv(matrix4f, var10, f1, f2, f5, f7, f12, f1, f2, f4, f6, f12, f1, f3, f4, f6, f13, f1, f3, f5, f7, f13, 1.0F, 0.0F, 0.0F);
        this.priv_rlv(matrix4f, var10, f, f2, f4, f9, f12, f, f2, f5, f8, f12, f, f3, f5, f8, f13, f, f3, f4, f9, f13, -1.0F, 0.0F, 0.0F);
        this.priv_rlv(matrix4f, var10, f1, f2, f5, f8, f11, f, f2, f5, f7, f11, f, f2, f4, f7, f12, f1, f2, f4, f8, f12, 0.0F, -1.0F, 0.0F);
        this.priv_rlv(matrix4f, var10, f1, f3, f4, f10, f11, f, f3, f4, f8, f11, f, f3, f5, f8, f12, f1, f3, f5, f10, f12, 0.0F, 1.0F, 0.0F);
        this.priv_rlv(matrix4f, var10, f1, f2, f4, f8, f12, f, f2, f4, f7, f12, f, f3, f4, f7, f13, f1, f3, f4, f8, f13, 0.0F, 0.0F, -1.0F);
        this.priv_rlv(matrix4f, var10, f, f2, f5, f10, f12, f1, f2, f5, f9, f12, f1, f3, f5, f9, f13, f, f3, f5, f10, f13, 0.0F, 0.0F, 1.0F);
    }

    public void triangle(MatrixStack var1, float var2, float var3, float var4, int var5, int var6) {
        float f = var2 * 0.5F * 0.0625F;
        float f1 = -var3 * 0.0625F;
        float f2 = var4 * 0.0625F;
        float f3 = (float)var5 / this.floatValue;
        float f4 = ((float)var5 + var2 * 0.5F) / this.floatValue;
        float f5 = ((float)var5 + var2) / this.floatValue;
        float f6 = ((float)var5 + var2) / this.floatValue;
        float f7 = ((float)var5 + 2.0F * var2) / this.floatValue;
        float f8 = ((float)var5 + 1.5F * var2) / this.floatValue;
        float f9 = (float)var6 / this.floatValue2;
        float f10 = ((float)var6 + var3) / this.floatValue2;
        float f11 = ((float)var5 + 2.0F * var2 + 0.5F) / this.floatValue;
        float f12 = ((float)var6 + 0.5F) / this.floatValue2;
        float f13 = (float)Math.hypot((double)var3, (double)(var2 * 0.5F));
        float f14 = var3 / f13;
        float f15 = -var2 * 0.5F / f13;
        Matrix4f matrix4f = var1.peek().getPositionMatrix();
        this.priv_rlv(matrix4f, false, -f, 0.0F, 0.0F, f3, f10, f, 0.0F, 0.0F, f5, f10, 0.0F, f1, 0.0F, f4, f9, 0.0F, f1, 0.0F, f4, f9, 0.0F, 0.0F, -1.0F);
        this.priv_rlv(matrix4f, false, f, 0.0F, f2, f6, f10, -f, 0.0F, f2, f7, f10, 0.0F, f1, f2, f8, f9, 0.0F, f1, f2, f8, f9, 0.0F, 0.0F, 1.0F);
        this.priv_rlv(matrix4f, false, -f, 0.0F, 0.0F, f11, f12, 0.0F, f1, 0.0F, f11, f12, 0.0F, f1, f2, f11, f12, -f, 0.0F, f2, f11, f12, -f14, f15, 0.0F);
        this.priv_rlv(matrix4f, false, f, 0.0F, 0.0F, f11, f12, 0.0F, f1, 0.0F, f11, f12, 0.0F, f1, f2, f11, f12, f, 0.0F, f2, f11, f12, f14, f15, 0.0F);
        this.priv_rlv(matrix4f, false, -f, 0.0F, 0.0F, f11, f12, f, 0.0F, 0.0F, f11, f12, f, 0.0F, f2, f11, f12, -f, 0.0F, f2, f11, f12, 0.0F, 1.0F, 0.0F);
    }
}
