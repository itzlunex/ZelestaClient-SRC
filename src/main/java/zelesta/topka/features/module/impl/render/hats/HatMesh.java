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
    private final VertexConsumer buffer;
    private final VertexConsumer buffer2;
    private final Matrix4f matrix;

    public void quad(HatMesh.Data_hr data, HatMesh.Data_hr data2, HatMesh.Data_hr data3, HatMesh.Data_hr data4) {
        this.tri(data, data2, data3);
        this.tri(data, data3, data4);
    }

    public HatMesh(VertexConsumer buffer, VertexConsumer buffer2, Matrix4f matrix) {
        this.buffer = buffer;
        this.buffer2 = buffer2;
        this.matrix = matrix;
    }

    public void line(HatMesh.Data_hr data, HatMesh.Data_hr data2) {
        this.buffer2.vertex(this.matrix, data.x, data.y, data.z).color(data.color);
        this.buffer2.vertex(this.matrix, data2.x, data2.y, data2.z).color(data2.color);
    }

    public static HatMesh.Data_hr p(float x, float y, float z, int color) {
        return new HatMesh.Data_hr(x, y, z, color);
    }

    public HatMesh with(Matrix4f matrix) {
        return new HatMesh(this.buffer, this.buffer2, matrix);
    }

    public HatMesh with(Matrix4f matrix, VertexConsumer buffer) {
        return new HatMesh(buffer, this.buffer2, matrix);
    }

    public static int mix(int fur, int pink, float var2) {
        var2 = MathHelper.clamp(var2, 0.0F, 1.0F);
        int i = (int)((float)(fur >> 24 & 0xFF) + (float)((pink >> 24 & 0xFF) - (fur >> 24 & 0xFF)) * var2);
        int j = (int)((float)(fur >> 16 & 0xFF) + (float)((pink >> 16 & 0xFF) - (fur >> 16 & 0xFF)) * var2);
        int k = (int)((float)(fur >> 8 & 0xFF) + (float)((pink >> 8 & 0xFF) - (fur >> 8 & 0xFF)) * var2);
        int l = (int)((float)(fur & 0xFF) + (float)((pink & 0xFF) - (fur & 0xFF)) * var2);
        return i << 24 | j << 16 | k << 8 | l;
    }

    public static int alpha(int tuft, float var1) {
        return MathHelper.clamp((int)(var1 * 255.0F), 0, 255) << 24 | tuft & 16777215;
    }

    public void tri(HatMesh.Data_hr data, HatMesh.Data_hr data2, HatMesh.Data_hr data3) {
        float deltaX = data2.x - data.x;
        float deltaY = data2.y - data.y;
        float deltaZ = data2.z - data.z;
        float deltaX2 = data3.x - data.x;
        float deltaY2 = data3.y - data.y;
        float deltaZ2 = data3.z - data.z;
        float f6 = deltaY * deltaZ2 - deltaZ * deltaY2;
        float f7 = deltaZ * deltaX2 - deltaX * deltaZ2;
        float f8 = deltaX * deltaY2 - deltaY * deltaX2;
        float length = (float)Math.sqrt((double)(f6 * f6 + f7 * f7 + f8 * f8));
        float f10 = length < 1.0E-8F ? 1.0F : 0.58F + 0.42F * Math.abs((f6 * 0.36F + f7 * 0.8F + f8 * 0.48F) / length);
        this.putVertex(data, f10);
        this.putVertex(data2, f10);
        this.putVertex(data3, f10);
    }

    private void putVertex(HatMesh.Data_hr data, float var2) {
        this.buffer.vertex(this.matrix, data.x, data.y, data.z).color(var2 == 1.0F ? data.color : shade(data.color, var2));
    }

    public void diamond(float x, float y, float z, float var4, float var5, int color, int color2) {
        HatMesh.Data_hr data = p(x, y + var5, z, color2);
        HatMesh.Data_hr data2 = p(x, y - var5, z, shade(color, 0.7F));
        HatMesh.Data_hr[] data_hrs = new HatMesh.Data_hr[]{
            p(x + var4, y, z, color), p(x, y, z + var4, color), p(x - var4, y, z, color), p(x, y, z - var4, color)
        };

        for (int i = 0; i < 4; i++) {
            HatMesh.Data_hr data3 = data_hrs[(i + 1) % 4];
            this.tri(data, data_hrs[i], data3);
            this.tri(data2, data3, data_hrs[i]);
        }
    }

    private static HatMesh.Data_hr pointOnSphere(float var0, float var1, float var2, float var3, float var4, float var5, int color) {
        float cos = (float)Math.cos((double)var4);
        return p(
            var0 + var3 * cos * (float)Math.cos((double)var5), var1 + var3 * (float)Math.sin((double)var4), var2 + var3 * cos * (float)Math.sin((double)var5), color
        );
    }

    public void sphere(float var1, float var2, float var3, float var4, int var5, int var6, int color) {
        for (int i = 0; i < var5; i++) {
            float f = (float) Math.PI * (float)i / (float)var5 - (float) (Math.PI / 2);
            float f1 = (float) Math.PI * (float)(i + 1) / (float)var5 - (float) (Math.PI / 2);

            for (int j = 0; j < var6; j++) {
                float f2 = (float)((Math.PI * 2) * (double)j / (double)var6);
                float f3 = (float)((Math.PI * 2) * (double)(j + 1) / (double)var6);
                HatMesh.Data_hr data = pointOnSphere(var1, var2, var3, var4, f, f2, color);
                HatMesh.Data_hr data2 = pointOnSphere(var1, var2, var3, var4, f, f3, color);
                HatMesh.Data_hr data3 = pointOnSphere(var1, var2, var3, var4, f1, f3, color);
                HatMesh.Data_hr data4 = pointOnSphere(var1, var2, var3, var4, f1, f2, color);
                this.quad(data, data2, data3, data4);
            }
        }
    }

    public void rawTri(HatMesh.Data_hr data, HatMesh.Data_hr data2, HatMesh.Data_hr data3) {
        this.putVertex(data, 1.0F);
        this.putVertex(data2, 1.0F);
        this.putVertex(data3, 1.0F);
    }

    public void rawQuad(HatMesh.Data_hr data, HatMesh.Data_hr data2, HatMesh.Data_hr data3, HatMesh.Data_hr data4) {
        this.rawTri(data, data2, data3);
        this.rawTri(data, data3, data4);
    }

    public void star(float x, float y, float z, float var4, int color) {
        int color2 = alpha(color, 0.0F);
        float f = var4 * 0.28F;
        this.rawQuad(p(x, y + var4, z, color2), p(x - f, y, z, color), p(x, y - var4, z, color2), p(x + f, y, z, color));
        this.rawQuad(p(x - var4, y, z, color2), p(x, y + f, z, color), p(x + var4, y, z, color2), p(x, y - f, z, color));
        this.rawQuad(p(x, y + var4, z, color2), p(x, y, z - f, color), p(x, y - var4, z, color2), p(x, y, z + f, color));
        this.rawQuad(p(x, y, z - var4, color2), p(x, y + f, z, color), p(x, y, z + var4, color2), p(x, y - f, z, color));
    }

    public static int shade(int color, float var1) {
        int clamped = MathHelper.clamp((int)((float)(color >> 16 & 0xFF) * var1), 0, 255);
        int clamped2 = MathHelper.clamp((int)((float)(color >> 8 & 0xFF) * var1), 0, 255);
        int clamped3 = MathHelper.clamp((int)((float)(color & 0xFF) * var1), 0, 255);
        return color & 0xFF000000 | clamped << 16 | clamped2 << 8 | clamped3;
    }

    public Matrix4f matrix() {
        return this.matrix;
    }

    @Environment(EnvType.CLIENT)
    public static record Data_hr(float x, float y, float z, int color) {
    }
}
