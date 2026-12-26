package zelesta.topka.features.module.impl.render.hats;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public final class HatMesh {
    private static final float FLOAT_VALUE = 0.36F;
    private static final float FLOAT_VALUE_2 = 0.8F;
    private static final float FLOAT_VALUE_3 = 0.48F;
    private final VertexConsumer vertexConsumer;
    private final VertexConsumer vertexConsumer2;
    private final Matrix4f matrix;

    public void quad(HatMesh.Data_hr var1, HatMesh.Data_hr var2, HatMesh.Data_hr var3, HatMesh.Data_hr var4) {
        this.tri(var1, var2, var3);
        this.tri(var1, var3, var4);
    }

    public HatMesh(VertexConsumer var1, VertexConsumer var2, Matrix4f var3) {
        this.vertexConsumer = var1;
        this.vertexConsumer2 = var2;
        this.matrix = var3;
    }

    public void line(HatMesh.Data_hr var1, HatMesh.Data_hr var2) {
        this.vertexConsumer2.vertex(this.matrix, var1.x, var1.y, var1.z).color(var1.color);
        this.vertexConsumer2.vertex(this.matrix, var2.x, var2.y, var2.z).color(var2.color);
    }

    public static HatMesh.Data_hr p(float var0, float var1, float var2, int var3) {
        return new HatMesh.Data_hr(var0, var1, var2, var3);
    }

    public HatMesh with(Matrix4f var1) {
        return new HatMesh(this.vertexConsumer, this.vertexConsumer2, var1);
    }

    public HatMesh with(Matrix4f var1, VertexConsumer var2) {
        return new HatMesh(var2, this.vertexConsumer2, var1);
    }

    public static int mix(int var0, int var1, float var2) {
        var2 = MathHelper.clamp(var2, 0.0F, 1.0F);
        int i = (int)((float)(var0 >> 24 & 0xFF) + (float)((var1 >> 24 & 0xFF) - (var0 >> 24 & 0xFF)) * var2);
        int j = (int)((float)(var0 >> 16 & 0xFF) + (float)((var1 >> 16 & 0xFF) - (var0 >> 16 & 0xFF)) * var2);
        int k = (int)((float)(var0 >> 8 & 0xFF) + (float)((var1 >> 8 & 0xFF) - (var0 >> 8 & 0xFF)) * var2);
        int l = (int)((float)(var0 & 0xFF) + (float)((var1 & 0xFF) - (var0 & 0xFF)) * var2);
        return i << 24 | j << 16 | k << 8 | l;
    }

    public static int alpha(int var0, float var1) {
        return MathHelper.clamp((int)(var1 * 255.0F), 0, 255) << 24 | var0 & 16777215;
    }

    public void tri(HatMesh.Data_hr var1, HatMesh.Data_hr var2, HatMesh.Data_hr var3) {
        float f = var2.x - var1.x;
        float f1 = var2.y - var1.y;
        float f2 = var2.z - var1.z;
        float f3 = var3.x - var1.x;
        float f4 = var3.y - var1.y;
        float f5 = var3.z - var1.z;
        float f6 = f1 * f5 - f2 * f4;
        float f7 = f2 * f3 - f * f5;
        float f8 = f * f4 - f1 * f3;
        float f9 = (float)Math.sqrt((double)(f6 * f6 + f7 * f7 + f8 * f8));
        float f10 = f9 < 1.0E-8F ? 1.0F : 0.58F + 0.42F * Math.abs((f6 * 0.36F + f7 * 0.8F + f8 * 0.48F) / f9);
        this.priv_wlo(var1, f10);
        this.priv_wlo(var2, f10);
        this.priv_wlo(var3, f10);
    }

    private void priv_wlo(HatMesh.Data_hr var1, float var2) {
        this.vertexConsumer.vertex(this.matrix, var1.x, var1.y, var1.z).color(var2 == 1.0F ? var1.color : shade(var1.color, var2));
    }

    public void diamond(float var1, float var2, float var3, float var4, float var5, int var6, int var7) {
        HatMesh.Data_hr hatmesh$data_hr = p(var1, var2 + var5, var3, var7);
        HatMesh.Data_hr hatmesh$data_hr1 = p(var1, var2 - var5, var3, shade(var6, 0.7F));
        HatMesh.Data_hr[] ahatmesh$data_hr = new HatMesh.Data_hr[]{
            p(var1 + var4, var2, var3, var6), p(var1, var2, var3 + var4, var6), p(var1 - var4, var2, var3, var6), p(var1, var2, var3 - var4, var6)
        };

        for (int i = 0; i < 4; i++) {
            HatMesh.Data_hr hatmesh$data_hr2 = ahatmesh$data_hr[(i + 1) % 4];
            this.tri(hatmesh$data_hr, ahatmesh$data_hr[i], hatmesh$data_hr2);
            this.tri(hatmesh$data_hr1, hatmesh$data_hr2, ahatmesh$data_hr[i]);
        }
    }

    private static HatMesh.Data_hr priv_plo(float var0, float var1, float var2, float var3, float var4, float var5, int var6) {
        float f = (float)Math.cos((double)var4);
        return p(
            var0 + var3 * f * (float)Math.cos((double)var5), var1 + var3 * (float)Math.sin((double)var4), var2 + var3 * f * (float)Math.sin((double)var5), var6
        );
    }

    public void sphere(float var1, float var2, float var3, float var4, int var5, int var6, int var7) {
        for (int i = 0; i < var5; i++) {
            float f = (float) Math.PI * (float)i / (float)var5 - (float) (Math.PI / 2);
            float f1 = (float) Math.PI * (float)(i + 1) / (float)var5 - (float) (Math.PI / 2);

            for (int j = 0; j < var6; j++) {
                float f2 = (float)((Math.PI * 2) * (double)j / (double)var6);
                float f3 = (float)((Math.PI * 2) * (double)(j + 1) / (double)var6);
                HatMesh.Data_hr hatmesh$data_hr = priv_plo(var1, var2, var3, var4, f, f2, var7);
                HatMesh.Data_hr hatmesh$data_hr1 = priv_plo(var1, var2, var3, var4, f, f3, var7);
                HatMesh.Data_hr hatmesh$data_hr2 = priv_plo(var1, var2, var3, var4, f1, f3, var7);
                HatMesh.Data_hr hatmesh$data_hr3 = priv_plo(var1, var2, var3, var4, f1, f2, var7);
                this.quad(hatmesh$data_hr, hatmesh$data_hr1, hatmesh$data_hr2, hatmesh$data_hr3);
            }
        }
    }

    public void rawTri(HatMesh.Data_hr var1, HatMesh.Data_hr var2, HatMesh.Data_hr var3) {
        this.priv_wlo(var1, 1.0F);
        this.priv_wlo(var2, 1.0F);
        this.priv_wlo(var3, 1.0F);
    }

    public void rawQuad(HatMesh.Data_hr var1, HatMesh.Data_hr var2, HatMesh.Data_hr var3, HatMesh.Data_hr var4) {
        this.rawTri(var1, var2, var3);
        this.rawTri(var1, var3, var4);
    }

    public void star(float var1, float var2, float var3, float var4, int var5) {
        int i = alpha(var5, 0.0F);
        float f = var4 * 0.28F;
        this.rawQuad(p(var1, var2 + var4, var3, i), p(var1 - f, var2, var3, var5), p(var1, var2 - var4, var3, i), p(var1 + f, var2, var3, var5));
        this.rawQuad(p(var1 - var4, var2, var3, i), p(var1, var2 + f, var3, var5), p(var1 + var4, var2, var3, i), p(var1, var2 - f, var3, var5));
        this.rawQuad(p(var1, var2 + var4, var3, i), p(var1, var2, var3 - f, var5), p(var1, var2 - var4, var3, i), p(var1, var2, var3 + f, var5));
        this.rawQuad(p(var1, var2, var3 - var4, i), p(var1, var2 + f, var3, var5), p(var1, var2, var3 + var4, i), p(var1, var2 - f, var3, var5));
    }

    public static int shade(int var0, float var1) {
        int i = MathHelper.clamp((int)((float)(var0 >> 16 & 0xFF) * var1), 0, 255);
        int j = MathHelper.clamp((int)((float)(var0 >> 8 & 0xFF) * var1), 0, 255);
        int k = MathHelper.clamp((int)((float)(var0 & 0xFF) * var1), 0, 255);
        return var0 & 0xFF000000 | i << 16 | j << 8 | k;
    }

    public Matrix4f matrix() {
        return this.matrix;
    }

    @Environment(EnvType.CLIENT)
    public static record Data_hr(float x, float y, float z, int color) {
    }
}
