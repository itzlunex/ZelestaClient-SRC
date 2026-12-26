package zelesta.topka.features.cosmetic.geo;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.util.math.MatrixStack.Entry;
import org.joml.Quaternionf;

@Environment(EnvType.CLIENT)
public final class GeoRenderer {
    private final MatrixStack matrixStack = new MatrixStack();
    private final Quaternionf quaternionf = new Quaternionf();
    private VertexConsumer vertexConsumer;
    private int intValue;
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private float floatValue4;
    private float vScale;
    private float vOffset;

    public void applyBoneChain(MatrixStack matrices, GeoBone parent) {
        if (parent.parent != null) {
            this.applyBoneChain(matrices, parent.parent);
        }

        this.applyBoneTransform(matrices, parent);
    }

    public void render(GeoModel model, Entry entry, VertexConsumer consumer, int var4, float var5, float var6, float var7, float var8, float vScale, float vOffset) {
        this.vertexConsumer = consumer;
        this.intValue = var4;
        this.floatValue = var5;
        this.floatValue2 = var6;
        this.floatValue3 = var7;
        this.floatValue4 = var8;
        this.vScale = vScale;
        this.vOffset = vOffset;
        this.matrixStack.loadIdentity();
        this.matrixStack.peek().copy(entry);

        for (GeoBone root : model.roots) {
            this.renderBone(root);
        }

        this.vertexConsumer = null;
    }

    public void render(GeoModel model, Entry entry, VertexConsumer consumer, int var4, float var5, float var6, float var7, float flashAmount) {
        this.render(model, entry, consumer, var4, var5, var6, var7, flashAmount, 1.0F, 0.0F);
    }

    private void renderBone(GeoBone parent) {
        if (!parent.hidden) {
            this.matrixStack.push();
            this.applyBoneTransform(this.matrixStack, parent);

            for (GeoCube cube : parent.cubes) {
                this.renderCube(cube);
            }

            for (GeoBone root : parent.children) {
                this.renderBone(root);
            }

            this.matrixStack.pop();
        }
    }

    private void applyBoneTransform(MatrixStack matrices, GeoBone root) {
        matrices.translate(-root.offsetX / 16.0F, root.offsetY / 16.0F, root.offsetZ / 16.0F);
        matrices.translate(root.pivotX / 16.0F, root.pivotY / 16.0F, root.pivotZ / 16.0F);
        this.applyRotation(matrices, root.rotX, root.rotY, root.rotZ);
        matrices.scale(root.scaleX, root.scaleY, root.scaleZ);
        matrices.translate(-root.pivotX / 16.0F, -root.pivotY / 16.0F, -root.pivotZ / 16.0F);
    }

    private void applyRotation(MatrixStack matrices, float rotX, float rotY, float rotZ) {
        if (rotZ != 0.0F) {
            matrices.multiply(this.quaternionf.rotationZ(rotZ));
        }

        if (rotY != 0.0F) {
            matrices.multiply(this.quaternionf.rotationY(rotY));
        }

        if (rotX != 0.0F) {
            matrices.multiply(this.quaternionf.rotationX(rotX));
        }
    }

    private void renderCube(GeoCube cube) {
        this.matrixStack.push();
        this.matrixStack.translate(cube.pivotX / 16.0F, cube.pivotY / 16.0F, cube.pivotZ / 16.0F);
        this.applyRotation(this.matrixStack, cube.rotX, cube.rotY, cube.rotZ);
        this.matrixStack.translate(-cube.pivotX / 16.0F, -cube.pivotY / 16.0F, -cube.pivotZ / 16.0F);
        Entry entry = this.matrixStack.peek();

        for (GeoQuad quad : cube.quads) {
            float f = cube.faceNormalX(quad);
            float f1 = cube.faceNormalY(quad);
            float f2 = cube.faceNormalZ(quad);

            for (int i = 0; i < 4; i++) {
                this.vertexConsumer
                    .vertex(entry, quad.positions[i * 3], quad.positions[i * 3 + 1], quad.positions[i * 3 + 2])
                    .color(this.floatValue, this.floatValue2, this.floatValue3, this.floatValue4)
                    .texture(quad.u[i], quad.v[i] * this.vScale + this.vOffset)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(this.intValue)
                    .normal(entry, f, f1, f2);
            }
        }

        this.matrixStack.pop();
    }
}
