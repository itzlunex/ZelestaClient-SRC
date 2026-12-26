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
    private final Map<String, MeleeClip> all;
    public final int rightHandBone;
    public final int leftHandBone;
    public final int cameraBone;
    public final int viewAnchorBone;

    private MeleeModel(int[] var1, float[] var2, float[] var3, float[][] var4, Map<String, Integer> map, Map<String, MeleeClip> all) {
        this.intValues = var1;
        this.floatValues = var2;
        this.floatValues2 = var3;
        this.floatValues3 = var4;
        this.map = map;
        this.all = all;
        this.rightHandBone = map.getOrDefault("righthand_pos", -1);
        this.leftHandBone = map.getOrDefault("lefthand_pos", -1);
        this.cameraBone = map.getOrDefault("camera", -1);
        this.viewAnchorBone = map.getOrDefault("idle_view", this.cameraBone);
    }

    public int parentOf(int viewAnchorBone) {
        return this.intValues[viewAnchorBone];
    }

    public float pivotX(int viewAnchorBone) {
        return this.floatValues[viewAnchorBone * 3];
    }

    public float pivotY(int viewAnchorBone) {
        return this.floatValues[viewAnchorBone * 3 + 1];
    }

    public float pivotZ(int viewAnchorBone) {
        return this.floatValues[viewAnchorBone * 3 + 2];
    }

    public int boneCount() {
        return this.intValues.length;
    }

    public boolean hasClip(String text) {
        return this.all.containsKey(text);
    }

    public static MeleeModel bake(GeoModel geoModel, String text) {
        List bones = geoModel.bones();
        int boneCount = bones.size();
        HashMap<String, Integer> map = new HashMap<>(boneCount);

        for (int j = 0; j < boneCount; j++) {
            map.put(((GeoBone)bones.get(j)).name, j);
        }

        int[] aint = new int[boneCount];
        float[] afloat = new float[boneCount * 3];
        float[] afloat1 = new float[boneCount * 3];
        float[][] afloat2 = new float[boneCount][];

        for (int k = 0; k < boneCount; k++) {
            GeoBone geoBone = (GeoBone)bones.get(k);
            aint[k] = geoBone.parent == null ? -1 : map.getOrDefault(geoBone.parent.name, -1);
            afloat[k * 3] = geoBone.pivotX;
            afloat[k * 3 + 1] = geoBone.pivotY;
            afloat[k * 3 + 2] = geoBone.pivotZ;
            afloat1[k * 3] = geoBone.rotX;
            afloat1[k * 3 + 1] = geoBone.rotY;
            afloat1[k * 3 + 2] = geoBone.rotZ;
            afloat2[k] = bakeBone(geoBone);
        }

        return new MeleeModel(aint, afloat, afloat1, afloat2, Map.copyOf(map), MeleeClip.parseAll(text, map));
    }

    private static float[] bakeBone(GeoBone geoBone) {
        int i = 0;

        for (GeoCube cube : geoBone.cubes) {
            i += cube.quads.length;
        }

        if (i == 0) {
            return null;
        } else {
            float[] afloat = new float[i * 4 * 8];
            Quaternionf quaternionf = new Quaternionf();
            Vector3f vector3f = new Vector3f();
            int b0 = 0;

            for (GeoCube cube : geoBone.cubes) {
                quaternionf.rotationZ(cube.rotZ).rotateY(cube.rotY).rotateX(cube.rotX);
                float f = cube.pivotX / 16.0F;
                float f1 = cube.pivotY / 16.0F;
                float f2 = cube.pivotZ / 16.0F;

                for (GeoQuad quad : cube.quads) {
                    quaternionf.transform(vector3f.set(cube.faceNormalX(quad), cube.faceNormalY(quad), cube.faceNormalZ(quad)));
                    float x = vector3f.x;
                    float y = vector3f.y;
                    float z = vector3f.z;

                    for (int j = 0; j < 4; j++) {
                        quaternionf.transform(vector3f.set(quad.positions[j * 3] - f, quad.positions[j * 3 + 1] - f1, quad.positions[j * 3 + 2] - f2));
                        afloat[b0] = vector3f.x + f;
                        afloat[b0 + 1] = vector3f.y + f1;
                        afloat[b0 + 2] = vector3f.z + f2;
                        afloat[b0 + 3] = quad.u[j];
                        afloat[b0 + 4] = quad.v[j];
                        afloat[b0 + 5] = x;
                        afloat[b0 + 6] = y;
                        afloat[b0 + 7] = z;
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

    public Integer boneIndex(String text) {
        return this.map.get(text);
    }

    public boolean markBranches(List<String> holyBones, boolean[] hidden) {
        Arrays.fill(hidden, false);
        boolean flag = false;

        for (String holyBone : holyBones) {
            Integer integer = this.map.get(holyBone);
            if (integer != null) {
                hidden[integer] = true;
                flag = true;
            }
        }

        if (!flag) {
            return false;
        } else {
            for (int i = 0; i < hidden.length; i++) {
                int j = this.intValues[i];
                if (j >= 0 && hidden[j]) {
                    hidden[i] = true;
                }
            }

            return true;
        }
    }

    public float restRotation(int viewAnchorBone, int var2) {
        return this.floatValues2[viewAnchorBone * 3 + var2];
    }

    public MeleeClip clip(String text) {
        return this.all.get(text);
    }
}
