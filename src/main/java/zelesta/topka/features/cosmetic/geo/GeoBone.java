package zelesta.topka.features.cosmetic.geo;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class GeoBone {
    public final String name;
    public final float pivotX;
    public final float pivotY;
    public final float pivotZ;
    public final List<GeoCube> cubes = new ArrayList<>();
    public final List<GeoBone> children = new ArrayList<>();
    public GeoBone parent;
    public boolean hidden;
    public float rotX;
    public float rotY;
    public float rotZ;
    public float offsetX;
    public float offsetY;
    public float offsetZ;
    public float scaleX = 1.0F;
    public float scaleY = 1.0F;
    public float scaleZ = 1.0F;

    public GeoBone(String name, float pivotX, float pivotY, float pivotZ) {
        this.name = name;
        this.pivotX = pivotX;
        this.pivotY = pivotY;
        this.pivotZ = pivotZ;
    }

    public float[] capture() {
        return new float[]{this.rotX, this.rotY, this.rotZ, this.offsetX, this.offsetY, this.offsetZ, this.scaleX, this.scaleY, this.scaleZ};
    }

    public void restore(float[] var1) {
        this.rotX = var1[0];
        this.rotY = var1[1];
        this.rotZ = var1[2];
        this.offsetX = var1[3];
        this.offsetY = var1[4];
        this.offsetZ = var1[5];
        this.scaleX = var1[6];
        this.scaleY = var1[7];
        this.scaleZ = var1[8];
    }
}
