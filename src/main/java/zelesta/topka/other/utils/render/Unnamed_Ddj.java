package zelesta.topka.other.utils.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.Vector2f;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.client.util.math.MatrixStack.Entry;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

@Environment(EnvType.CLIENT)
public record Unnamed_Ddj(VertexConsumer delegate, int color, int code) implements VertexConsumer {
    private static final int INT_VALUE = -32768;
    public static final float SURFACE_SUBTEXELS = 16.0F;
    private static final float FLOAT_VALUE = 256.0F;

    public VertexConsumer normal(float var1, float var2, float var3) {
        return this;
    }

    public VertexConsumer vertex(float var1, float var2, float var3) {
        this.delegate
            .vertex(var1, var2, var3)
            .color(this.color)
            .light(this.code)
            .overlay(-32768, -32768)
            .normal(0.0F, 1.0F, 0.0F);
        return this;
    }

    public VertexConsumer overlay(int var1, int var2) {
        return this;
    }

    public void quad(Entry entry, BakedQuad bakedQuad, float[] var3, float var4, float var5, float var6, float var7, int[] var8, int var9) {
        Matrix4f positionMatrix = entry.getPositionMatrix();
        Axis axis = bakedQuad.face().getAxis();
        Vector3f vector3f = new Vector3f();

        for (int i = 0; i < 4; i++) {
            Vector3fc position = bakedQuad.getPosition(i);
            long texcoords = bakedQuad.getTexcoords(i);
            positionMatrix.transformPosition(position, vector3f);
            float f = axis == Axis.X ? position.z() : position.x();
            float f1 = axis == Axis.Y ? position.z() : position.y();
            this.delegate
                .vertex(vector3f.x(), vector3f.y(), vector3f.z())
                .color(this.color)
                .texture(Vector2f.getX(texcoords), Vector2f.getY(texcoords))
                .overlay(Math.round(f * 256.0F), Math.round(f1 * 256.0F))
                .light(this.code)
                .normal(0.0F, 1.0F, 0.0F);
        }
    }

    public VertexConsumer lineWidth(float var1) {
        return this;
    }

    public VertexConsumer light(int var1, int var2) {
        return this;
    }

    public VertexConsumer color(int var1, int var2, int var3, int var4) {
        return this;
    }

    public VertexConsumer texture(float var1, float var2) {
        this.delegate.texture(var1, var2);
        return this;
    }

    public VertexConsumer color(int var1) {
        return this;
    }
}
