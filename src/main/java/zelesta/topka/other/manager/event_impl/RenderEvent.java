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

    public RenderEvent(MatrixStack matrixStack, Matrix4f projectionMatrix, float tickDelta) {
        this.matrixStack = matrixStack;
        this.matrix4f = new Matrix4f(matrixStack.peek().getPositionMatrix());
        this.matrix3f = new Matrix3f(matrixStack.peek().getNormalMatrix());
        this.projectionMatrix = projectionMatrix;
        this.tickDelta = tickDelta;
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
