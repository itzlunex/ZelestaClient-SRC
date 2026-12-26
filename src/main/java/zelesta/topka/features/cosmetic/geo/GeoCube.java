package zelesta.topka.features.cosmetic.geo;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class GeoCube {
    public final float sizeX;
    public final float sizeY;
    public final float sizeZ;
    public final float pivotX;
    public final float pivotY;
    public final float pivotZ;
    public final float rotX;
    public final float rotY;
    public final float rotZ;
    public final GeoQuad[] quads;

    public GeoCube(float[] var1, float[] var2, float[] var3, GeoQuad[] var4) {
        this.sizeX = var1[0];
        this.sizeY = var1[1];
        this.sizeZ = var1[2];
        this.pivotX = var2[0];
        this.pivotY = var2[1];
        this.pivotZ = var2[2];
        this.rotX = var3[0];
        this.rotY = var3[1];
        this.rotZ = var3[2];
        this.quads = var4;
    }

    public float faceNormalZ(GeoQuad var1) {
        return this.sizeX != 0.0F && this.sizeY != 0.0F ? var1.normalZ : Math.abs(var1.normalZ);
    }

    public float faceNormalY(GeoQuad var1) {
        return this.sizeX != 0.0F && this.sizeZ != 0.0F ? var1.normalY : Math.abs(var1.normalY);
    }

    public float faceNormalX(GeoQuad var1) {
        return this.sizeY != 0.0F && this.sizeZ != 0.0F ? var1.normalX : Math.abs(var1.normalX);
    }
}
