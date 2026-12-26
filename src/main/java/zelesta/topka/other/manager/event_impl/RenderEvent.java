package zelesta.topka.other.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import zelesta.topka.other.manager.Event;

@Environment(EnvType.CLIENT)
public class RenderEvent extends Event {
    private final MatrixStack matrixStack;
    private final Matrix4f matrix4f;
    private final Matrix3f matrix3f;
    private final Matrix4f projectionMatrix;
    private final float tickDelta;

    public RenderEvent(MatrixStack var1, Matrix4f var2, float var3) {
        this.matrixStack = var1;
        this.matrix4f = new Matrix4f(var1.peek().getPositionMatrix());
        this.matrix3f = new Matrix3f(var1.peek().getNormalMatrix());
        this.projectionMatrix = var2;
        this.tickDelta = var3;
    }

    public MatrixStack getMatrixStack() {
        return this.matrixStack;
    }

    public Matrix4f getProjectionMatrix() {
        return this.projectionMatrix;
    }

    public float getTickDelta() {
        return this.tickDelta;
    }

    @Override
    public void afterListener() {
        while (!this.matrixStack.isEmpty()) {
            this.matrixStack.pop();
        }

        this.matrixStack.peek().getPositionMatrix().set(this.matrix4f);
        this.matrixStack.peek().getNormalMatrix().set(this.matrix3f);
    }
}
