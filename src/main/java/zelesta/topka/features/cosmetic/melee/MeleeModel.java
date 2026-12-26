package zelesta.topka.features.cosmetic.melee;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import zelesta.topka.features.cosmetic.geo.GeoBone;
import zelesta.topka.features.cosmetic.geo.GeoCube;
import zelesta.topka.features.cosmetic.geo.GeoModel;
import zelesta.topka.features.cosmetic.geo.GeoQuad;

@Environment(EnvType.CLIENT)
public final class MeleeModel {
    public static final int VERTEX_STRIDE = 8;
    private final int[] intValues;
    private final float[] floatValues;
    private final float[] floatValues2;
    private final float[][] floatValues3;
    private final Map<String, Integer> map;
    private final Map<String, MeleeClip> map2;
    public final int rightHandBone;
    public final int leftHandBone;
    public final int cameraBone;
    public final int viewAnchorBone;

    private MeleeModel(int[] var1, float[] var2, float[] var3, float[][] var4, Map<String, Integer> var5, Map<String, MeleeClip> var6) {
        this.intValues = var1;
        this.floatValues = var2;
        this.floatValues2 = var3;
        this.floatValues3 = var4;
        this.map = var5;
        this.map2 = var6;
        this.rightHandBone = var5.getOrDefault("righthand_pos", -1);
        this.leftHandBone = var5.getOrDefault("lefthand_pos", -1);
        this.cameraBone = var5.getOrDefault("camera", -1);
        this.viewAnchorBone = var5.getOrDefault("idle_view", this.cameraBone);
    }

    public int parentOf(int var1) {
        return this.intValues[var1];
    }

    public float pivotX(int var1) {
        return this.floatValues[var1 * 3];
    }

    public float pivotY(int var1) {
        return this.floatValues[var1 * 3 + 1];
    }

    public float pivotZ(int var1) {
        return this.floatValues[var1 * 3 + 2];
    }

    public int boneCount() {
        return this.intValues.length;
    }

    public boolean hasClip(String var1) {
        return this.map2.containsKey(var1);
    }

    public static MeleeModel bake(GeoModel var0, String var1) {
        List list = var0.bones();
        int i = list.size();
        HashMap<String, Integer> hashmap = new HashMap<>(i);

        for (int j = 0; j < i; j++) {
            hashmap.put(((GeoBone)list.get(j)).name, j);
        }

        int[] aint = new int[i];
        float[] afloat = new float[i * 3];
        float[] afloat1 = new float[i * 3];
        float[][] afloat2 = new float[i][];

        for (int k = 0; k < i; k++) {
            GeoBone geobone = (GeoBone)list.get(k);
            aint[k] = geobone.parent == null ? -1 : hashmap.getOrDefault(geobone.parent.name, -1);
            afloat[k * 3] = geobone.pivotX;
            afloat[k * 3 + 1] = geobone.pivotY;
            afloat[k * 3 + 2] = geobone.pivotZ;
            afloat1[k * 3] = geobone.rotX;
            afloat1[k * 3 + 1] = geobone.rotY;
            afloat1[k * 3 + 2] = geobone.rotZ;
            afloat2[k] = priv_nbq(geobone);
        }

        return new MeleeModel(aint, afloat, afloat1, afloat2, Map.copyOf(hashmap), MeleeClip.parseAll(var1, hashmap));
    }

    private static float[] priv_nbq(GeoBone var0) {
        int i = 0;

        for (GeoCube geocube : var0.cubes) {
            i += geocube.quads.length;
        }

        if (i == 0) {
            return null;
        } else {
            float[] afloat = new float[i * 4 * 8];
            Quaternionf quaternionf = new Quaternionf();
            Vector3f vector3f = new Vector3f();
            int b0 = 0;

            for (GeoCube geocube1 : var0.cubes) {
                quaternionf.rotationZ(geocube1.rotZ).rotateY(geocube1.rotY).rotateX(geocube1.rotX);
                float f = geocube1.pivotX / 16.0F;
                float f1 = geocube1.pivotY / 16.0F;
                float f2 = geocube1.pivotZ / 16.0F;

                for (GeoQuad geoquad : geocube1.quads) {
                    quaternionf.transform(vector3f.set(geocube1.faceNormalX(geoquad), geocube1.faceNormalY(geoquad), geocube1.faceNormalZ(geoquad)));
                    float f3 = vector3f.x;
                    float f4 = vector3f.y;
                    float f5 = vector3f.z;

                    for (int j = 0; j < 4; j++) {
                        quaternionf.transform(vector3f.set(geoquad.positions[j * 3] - f, geoquad.positions[j * 3 + 1] - f1, geoquad.positions[j * 3 + 2] - f2));
                        afloat[b0] = vector3f.x + f;
                        afloat[b0 + 1] = vector3f.y + f1;
                        afloat[b0 + 2] = vector3f.z + f2;
                        afloat[b0 + 3] = geoquad.u[j];
                        afloat[b0 + 4] = geoquad.v[j];
                        afloat[b0 + 5] = f3;
                        afloat[b0 + 6] = f4;
                        afloat[b0 + 7] = f5;
                        b0 += 8;
                    }
                }
            }

            return afloat;
        }
    }

    public float[] mesh(int var1) {
        return this.floatValues3[var1];
    }

    public Integer boneIndex(String var1) {
        return this.map.get(var1);
    }

    public boolean markBranches(List<String> var1, boolean[] var2) {
        Arrays.fill(var2, false);
        boolean flag = false;

        for (String s : var1) {
            Integer integer = this.map.get(s);
            if (integer != null) {
                var2[integer] = true;
                flag = true;
            }
        }

        if (!flag) {
            return false;
        } else {
            for (int i = 0; i < var2.length; i++) {
                int j = this.intValues[i];
                if (j >= 0 && var2[j]) {
                    var2[i] = true;
                }
            }

            return true;
        }
    }

    public float restRotation(int var1, int var2) {
        return this.floatValues2[var1 * 3 + var2];
    }

    public MeleeClip clip(String var1) {
        return this.map2.get(var1);
    }
}
