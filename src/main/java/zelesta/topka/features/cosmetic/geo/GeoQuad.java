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

    public GeoQuad(float[] positions, float[] u, float[] v, float normalX, float normalY, float normalZ) {
        this.positions = positions;
        this.u = u;
        this.v = v;
        this.normalX = normalX;
        this.normalY = normalY;
        this.normalZ = normalZ;
    }
}
