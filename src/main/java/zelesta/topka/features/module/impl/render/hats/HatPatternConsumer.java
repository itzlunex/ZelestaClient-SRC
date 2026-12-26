package zelesta.topka.features.module.impl.render.hats;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4fc;

@Environment(EnvType.CLIENT)
public final class HatPatternConsumer implements VertexConsumer {
    private static final float FLOAT_VALUE = 16.0F;
    private final VertexConsumer vertexConsumer;
    private final int intValue;
    private Matrix4fc matrix4fc;
    private float floatValue;
    private float floatValue2;
    private float floatValue3;

    public HatPatternConsumer(VertexConsumer var1, int var2) {
        this.vertexConsumer = var1;
        this.intValue = var2;
    }

    public VertexConsumer normal(float var1, float var2, float var3) {
        return this;
    }

    public VertexConsumer vertex(Matrix4fc var1, float var2, float var3, float var4) {
        this.matrix4fc = var1;
        this.floatValue = var2;
        this.floatValue2 = var3;
        this.floatValue3 = var4;
        return this;
    }

    public VertexConsumer vertex(float var1, float var2, float var3) {
        return this.vertex((Matrix4fc)null, var1, var2, var3);
    }

    public VertexConsumer overlay(int var1, int var2) {
        return this;
    }

    public VertexConsumer lineWidth(float var1) {
        return this;
    }

    public VertexConsumer light(int var1, int var2) {
        return this;
    }

    public VertexConsumer color(int var1, int var2, int var3, int var4) {
        return this.color(var4 << 24 | var1 << 16 | var2 << 8 | var3);
    }

    public VertexConsumer texture(float var1, float var2) {
        return this;
    }

    public VertexConsumer color(int var1) {
        if (this.matrix4fc == null) {
            this.vertexConsumer.vertex(this.floatValue, this.floatValue2, this.floatValue3);
        } else {
            this.vertexConsumer.vertex(this.matrix4fc, this.floatValue, this.floatValue2, this.floatValue3);
        }

        this.vertexConsumer
            .color(var1)
            .texture(this.floatValue * 16.0F, this.floatValue3 * 16.0F)
            .overlay(Math.round(this.floatValue2 * 16.0F * 16.0F), 0)
            .light(this.intValue)
            .normal(0.0F, 1.0F, 0.0F);
        return this;
    }
}
