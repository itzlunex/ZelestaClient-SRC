package zelesta.topka.features.cosmetic.geo;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class GeoQuad {
    public final float[] positions;
    public final float[] u;
    public final float[] v;
    public final float normalX;
    public final float normalY;
    public final float normalZ;

    public GeoQuad(float[] var1, float[] var2, float[] var3, float var4, float var5, float var6) {
        this.positions = var1;
        this.u = var2;
        this.v = var3;
        this.normalX = var4;
        this.normalY = var5;
        this.normalZ = var6;
    }
}
