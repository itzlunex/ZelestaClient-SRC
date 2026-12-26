package zelesta.topka.features.cosmetic.hats;

import java.util.ArrayDeque;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.cosmetic.geo.GeoBone;
import zelesta.topka.features.cosmetic.geo.GeoCube;
import zelesta.topka.features.cosmetic.geo.GeoQuad;

@Environment(EnvType.CLIENT)
public record HeadFit(float centerX, float topY, float centerZ, float scale) {
    private static final float FLOAT_VALUE = 0.5F;

    public static HeadFit of(GeoBone var0) {
        float[] afloat = null;
        float f = 0.0F;
        ArrayDeque arraydeque = new ArrayDeque();
        arraydeque.add(var0);

        while (!arraydeque.isEmpty()) {
            GeoBone geobone = (GeoBone)arraydeque.poll();
            arraydeque.addAll(geobone.children);

            for (GeoCube geocube : geobone.cubes) {
                if (geocube.quads.length != 0) {
                    float[] afloat1 = priv_mbw(geocube);
                    float f1 = (afloat1[3] - afloat1[0]) * (afloat1[4] - afloat1[1]) * (afloat1[5] - afloat1[2]);
                    if (f1 > f) {
                        afloat = afloat1;
                        f = f1;
                    }
                }
            }
        }

        if (afloat == null) {
            return null;
        } else {
            float f2 = Math.max(afloat[3] - afloat[0], afloat[5] - afloat[2]);
            return new HeadFit((afloat[0] + afloat[3]) * 0.5F, afloat[4], (afloat[2] + afloat[5]) * 0.5F, f2 / 0.5F);
        }
    }

    private static float[] priv_mbw(GeoCube var0) {
        float[] afloat = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};

        for (GeoQuad geoquad : var0.quads) {
            for (int b0 = 0; b0 < geoquad.positions.length; b0 += 3) {
                for (int i = 0; i < 3; i++) {
                    afloat[i] = Math.min(afloat[i], geoquad.positions[b0 + i]);
                    afloat[i + 3] = Math.max(afloat[i + 3], geoquad.positions[b0 + i]);
                }
            }
        }

        return afloat;
    }
}
