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
    private float floatValue5;
    private float floatValue6;

    public void applyBoneChain(MatrixStack var1, GeoBone var2) {
        if (var2.parent != null) {
            this.applyBoneChain(var1, var2.parent);
        }

        this.priv_aabt(var1, var2);
    }

    public void render(GeoModel var1, Entry var2, VertexConsumer var3, int var4, float var5, float var6, float var7, float var8, float var9, float var10) {
        this.vertexConsumer = var3;
        this.intValue = var4;
        this.floatValue = var5;
        this.floatValue2 = var6;
        this.floatValue3 = var7;
        this.floatValue4 = var8;
        this.floatValue5 = var9;
        this.floatValue6 = var10;
        this.matrixStack.loadIdentity();
        this.matrixStack.peek().copy(var2);

        for (GeoBone geobone : var1.roots) {
            this.priv_bbbt(geobone);
        }

        this.vertexConsumer = null;
    }

    public void render(GeoModel var1, Entry var2, VertexConsumer var3, int var4, float var5, float var6, float var7, float var8) {
        this.render(var1, var2, var3, var4, var5, var6, var7, var8, 1.0F, 0.0F);
    }

    private void priv_bbbt(GeoBone var1) {
        if (!var1.hidden) {
            this.matrixStack.push();
            this.priv_aabt(this.matrixStack, var1);

            for (GeoCube geocube : var1.cubes) {
                this.priv_abu(geocube);
            }

            for (GeoBone geobone : var1.children) {
                this.priv_bbbt(geobone);
            }

            this.matrixStack.pop();
        }
    }

    private void priv_aabt(MatrixStack var1, GeoBone var2) {
        var1.translate(-var2.offsetX / 16.0F, var2.offsetY / 16.0F, var2.offsetZ / 16.0F);
        var1.translate(var2.pivotX / 16.0F, var2.pivotY / 16.0F, var2.pivotZ / 16.0F);
        this.priv_bbu(var1, var2.rotX, var2.rotY, var2.rotZ);
        var1.scale(var2.scaleX, var2.scaleY, var2.scaleZ);
        var1.translate(-var2.pivotX / 16.0F, -var2.pivotY / 16.0F, -var2.pivotZ / 16.0F);
    }

    private void priv_bbu(MatrixStack var1, float var2, float var3, float var4) {
        if (var4 != 0.0F) {
            var1.multiply(this.quaternionf.rotationZ(var4));
        }

        if (var3 != 0.0F) {
            var1.multiply(this.quaternionf.rotationY(var3));
        }

        if (var2 != 0.0F) {
            var1.multiply(this.quaternionf.rotationX(var2));
        }
    }

    private void priv_abu(GeoCube var1) {
        this.matrixStack.push();
        this.matrixStack.translate(var1.pivotX / 16.0F, var1.pivotY / 16.0F, var1.pivotZ / 16.0F);
        this.priv_bbu(this.matrixStack, var1.rotX, var1.rotY, var1.rotZ);
        this.matrixStack.translate(-var1.pivotX / 16.0F, -var1.pivotY / 16.0F, -var1.pivotZ / 16.0F);
        Entry entry = this.matrixStack.peek();

        for (GeoQuad geoquad : var1.quads) {
            float f = var1.faceNormalX(geoquad);
            float f1 = var1.faceNormalY(geoquad);
            float f2 = var1.faceNormalZ(geoquad);

            for (int i = 0; i < 4; i++) {
                this.vertexConsumer
                    .vertex(entry, geoquad.positions[i * 3], geoquad.positions[i * 3 + 1], geoquad.positions[i * 3 + 2])
                    .color(this.floatValue, this.floatValue2, this.floatValue3, this.floatValue4)
                    .texture(geoquad.u[i], geoquad.v[i] * this.floatValue5 + this.floatValue6)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(this.intValue)
                    .normal(entry, f, f1, f2);
            }
        }

        this.matrixStack.pop();
    }
}
