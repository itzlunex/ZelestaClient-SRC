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

    public static HeadFit of(GeoBone headBone) {
        float[] afloat = null;
        float f = 0.0F;
        ArrayDeque arrayDeque = new ArrayDeque();
        arrayDeque.add(headBone);

        while (!arrayDeque.isEmpty()) {
            GeoBone geoBone = (GeoBone)arrayDeque.poll();
            arrayDeque.addAll(geoBone.children);

            for (GeoCube cube : geoBone.cubes) {
                if (cube.quads.length != 0) {
                    float[] afloat1 = cubeBounds(cube);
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

    private static float[] cubeBounds(GeoCube cube) {
        float[] afloat = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};

        for (GeoQuad quad : cube.quads) {
            for (int b0 = 0; b0 < quad.positions.length; b0 += 3) {
                for (int i = 0; i < 3; i++) {
                    afloat[i] = Math.min(afloat[i], quad.positions[b0 + i]);
                    afloat[i + 3] = Math.max(afloat[i + 3], quad.positions[b0 + i]);
                }
            }
        }

        return afloat;
    }
}
