package zelesta.topka.other.utils.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.VertexConsumer;

@Environment(EnvType.CLIENT)
public enum Unnamed_Dcb implements VertexConsumer {
    INSTANCE;

    public VertexConsumer normal(float var1, float var2, float var3) {
        return this;
    }

    public VertexConsumer vertex(float var1, float var2, float var3) {
        return this;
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
        return this;
    }

    public VertexConsumer texture(float var1, float var2) {
        return this;
    }

    public VertexConsumer color(int var1) {
        return this;
    }
}
