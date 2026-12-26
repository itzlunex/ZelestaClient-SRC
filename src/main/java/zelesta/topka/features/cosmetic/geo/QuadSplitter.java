package zelesta.topka.features.cosmetic.geo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class QuadSplitter {
    private static final float FLOAT_VALUE = 0.9999F;
    private static final float FLOAT_VALUE_2 = 2.0E-4F;
    private static final float FLOAT_VALUE_3 = 1.0E-6F;
    private static final float FLOAT_VALUE_4 = 2.0E-4F;
    private static final int INT_VALUE = 6;

    private QuadSplitter() {
    }

    public static void separate(GeoModel geoModel) {
        List list = collectWorldQuads(geoModel);
        int[] aint = new int[list.size()];
        boolean[] aboolean = new boolean[list.size()];

        for (int i = 1; i < list.size(); i++) {
            QuadSplitter.Data_gx data = (QuadSplitter.Data_gx)list.get(i);

            for (int j = 0; j < i; j++) {
                QuadSplitter.Data_gx data2 = (QuadSplitter.Data_gx)list.get(j);
                float f = data.normal().dot(data2.normal());
                if (!(Math.abs(f) < 0.9999F)) {
                    boolean flag = f > 0.0F;
                    float f1 = Math.abs(
                        flag
                            ? data.distance() - data2.distance()
                            : data.distance() + data2.distance()
                    );
                    if (!(f1 > 2.0E-4F) && !(overlapAmount(data, data2) < 1.0E-6F)) {
                        if (flag) {
                            aint[i]++;
                        } else {
                            aboolean[i] = true;
                            aboolean[j] = true;
                        }
                    }
                }
            }
        }

        for (int k = 0; k < list.size(); k++) {
            int l = Math.min(aint[k] + (aboolean[k] ? 1 : 0), 6);
            if (l > 0) {
                offsetQuad((QuadSplitter.Data_gx)list.get(k), (float)l * 2.0E-4F);
            }
        }
    }

    private static Vector3f quadNormal(float[] world) {
        Vector3f vector3f = new Vector3f(world[3] - world[0], world[4] - world[1], world[5] - world[2]);
        Vector3f vector3f2 = new Vector3f(world[9] - world[0], world[10] - world[1], world[11] - world[2]);
        Vector3f vector3f3 = vector3f.cross(vector3f2);
        return vector3f3.lengthSquared() < 1.0E-12F ? null : vector3f3.normalize();
    }

    private static void offsetQuad(QuadSplitter.Data_gx data, float var1) {
        float[] positions = data.quad().positions;

        for (int i = 0; i < 4; i++) {
            positions[i * 3] = positions[i * 3] + data.localNormal().x * var1;
            positions[i * 3 + 1] = positions[i * 3 + 1] + data.localNormal().y * var1;
            positions[i * 3 + 2] = positions[i * 3 + 2] + data.localNormal().z * var1;
        }
    }

    private static List<QuadSplitter.Data_gx> collectWorldQuads(GeoModel geoModel) {
        HashMap map = new HashMap();
        Quaternionf quaternionf = new Quaternionf();
        ArrayList list = new ArrayList();

        for (GeoBone bone : geoModel.bones()) {
            Matrix4f matrix = new Matrix4f();
            if (bone.parent != null) {
                matrix.set((Matrix4fc)map.get(bone.parent));
            }

            matrix.translate(bone.pivotX / 16.0F, bone.pivotY / 16.0F, bone.pivotZ / 16.0F)
                .rotate(quaternionf.rotationZ(bone.rotZ).rotateY(bone.rotY).rotateX(bone.rotX))
                .translate(-bone.pivotX / 16.0F, -bone.pivotY / 16.0F, -bone.pivotZ / 16.0F);
            map.put(bone, matrix);

            for (GeoCube cube : bone.cubes) {
                Matrix4f matrix2 = new Matrix4f(matrix)
                    .translate(cube.pivotX / 16.0F, cube.pivotY / 16.0F, cube.pivotZ / 16.0F)
                    .rotate(quaternionf.rotationZ(cube.rotZ).rotateY(cube.rotY).rotateX(cube.rotX))
                    .translate(-cube.pivotX / 16.0F, -cube.pivotY / 16.0F, -cube.pivotZ / 16.0F);

                for (GeoQuad quad : cube.quads) {
                    QuadSplitter.Data_gx data = toWorldQuad(quad, matrix2);
                    if (data != null) {
                        list.add(data);
                    }
                }
            }
        }

        return list;
    }

    private static float overlapAmount(QuadSplitter.Data_gx data, QuadSplitter.Data_gx data2) {
        Vector3f vector3f = new Vector3f(data.world()[3] - data.world()[0], data.world()[4] - data.world()[1], data.world()[5] - data.world()[2]).normalize();
        Vector3f vector3f2 = new Vector3f(data.normal()).cross(vector3f);
        float[] afloat = projectBounds(data.world(), vector3f, vector3f2);
        float[] afloat1 = projectBounds(data2.world(), vector3f, vector3f2);
        float f = Math.min(afloat[1], afloat1[1]) - Math.max(afloat[0], afloat1[0]);
        float f1 = Math.min(afloat[3], afloat1[3]) - Math.max(afloat[2], afloat1[2]);
        return f > 0.0F && f1 > 0.0F ? f * f1 : 0.0F;
    }

    private static QuadSplitter.Data_gx toWorldQuad(GeoQuad quad, Matrix4f matrix) {
        float[] world = new float[12];
        Vector3f vector3f = new Vector3f();

        for (int i = 0; i < 4; i++) {
            matrix.transformPosition(vector3f.set(quad.positions[i * 3], quad.positions[i * 3 + 1], quad.positions[i * 3 + 2]));
            world[i * 3] = vector3f.x;
            world[i * 3 + 1] = vector3f.y;
            world[i * 3 + 2] = vector3f.z;
        }

        Vector3f localNormal = quadNormal(quad.positions);
        if (localNormal == null) {
            return null;
        } else {
            if (localNormal.dot(quad.normalX, quad.normalY, quad.normalZ) < 0.0F) {
                localNormal.negate();
            }

            Vector3f normal = quadNormal(world);
            if (normal.dot(matrix.transformDirection(new Vector3f(localNormal))) < 0.0F) {
                normal.negate();
            }

            float distance = normal.x * world[0] + normal.y * world[1] + normal.z * world[2];
            return new QuadSplitter.Data_gx(quad, world, normal, distance, localNormal);
        }
    }

    private static float[] projectBounds(float[] var0, Vector3f vector3f, Vector3f vector3f2) {
        float[] afloat = new float[]{Float.MAX_VALUE, -Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE};

        for (int i = 0; i < 4; i++) {
            float f = var0[i * 3];
            float f1 = var0[i * 3 + 1];
            float f2 = var0[i * 3 + 2];
            float f3 = vector3f.dot(f, f1, f2);
            float f4 = vector3f2.dot(f, f1, f2);
            afloat[0] = Math.min(afloat[0], f3);
            afloat[1] = Math.max(afloat[1], f3);
            afloat[2] = Math.min(afloat[2], f4);
            afloat[3] = Math.max(afloat[3], f4);
        }

        return afloat;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_gx(GeoQuad quad, float[] world, Vector3f normal, float distance, Vector3f localNormal) {
    }
}
