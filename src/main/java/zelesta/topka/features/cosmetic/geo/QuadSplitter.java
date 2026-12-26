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

    public static void separate(GeoModel var0) {
        List list = priv_xbu(var0);
        int[] aint = new int[list.size()];
        boolean[] aboolean = new boolean[list.size()];

        for (int i = 1; i < list.size(); i++) {
            QuadSplitter.Data_gx quadsplitter$data_gx = (QuadSplitter.Data_gx)list.get(i);

            for (int j = 0; j < i; j++) {
                QuadSplitter.Data_gx quadsplitter$data_gx1 = (QuadSplitter.Data_gx)list.get(j);
                float f = quadsplitter$data_gx.normal().dot(quadsplitter$data_gx1.normal());
                if (!(Math.abs(f) < 0.9999F)) {
                    boolean flag = f > 0.0F;
                    float f1 = Math.abs(
                        flag
                            ? quadsplitter$data_gx.distance() - quadsplitter$data_gx1.distance()
                            : quadsplitter$data_gx.distance() + quadsplitter$data_gx1.distance()
                    );
                    if (!(f1 > 2.0E-4F) && !(priv_ubu(quadsplitter$data_gx, quadsplitter$data_gx1) < 1.0E-6F)) {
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
                priv_obu((QuadSplitter.Data_gx)list.get(k), (float)l * 2.0E-4F);
            }
        }
    }

    private static Vector3f priv_ibu(float[] var0) {
        Vector3f vector3f = new Vector3f(var0[3] - var0[0], var0[4] - var0[1], var0[5] - var0[2]);
        Vector3f vector3f1 = new Vector3f(var0[9] - var0[0], var0[10] - var0[1], var0[11] - var0[2]);
        Vector3f vector3f2 = vector3f.cross(vector3f1);
        return vector3f2.lengthSquared() < 1.0E-12F ? null : vector3f2.normalize();
    }

    private static void priv_obu(QuadSplitter.Data_gx var0, float var1) {
        float[] afloat = var0.quad().positions;

        for (int i = 0; i < 4; i++) {
            afloat[i * 3] = afloat[i * 3] + var0.localNormal().x * var1;
            afloat[i * 3 + 1] = afloat[i * 3 + 1] + var0.localNormal().y * var1;
            afloat[i * 3 + 2] = afloat[i * 3 + 2] + var0.localNormal().z * var1;
        }
    }

    private static List<QuadSplitter.Data_gx> priv_xbu(GeoModel var0) {
        HashMap hashmap = new HashMap();
        Quaternionf quaternionf = new Quaternionf();
        ArrayList arraylist = new ArrayList();

        for (GeoBone geobone : var0.bones()) {
            Matrix4f matrix4f = new Matrix4f();
            if (geobone.parent != null) {
                matrix4f.set((Matrix4fc)hashmap.get(geobone.parent));
            }

            matrix4f.translate(geobone.pivotX / 16.0F, geobone.pivotY / 16.0F, geobone.pivotZ / 16.0F)
                .rotate(quaternionf.rotationZ(geobone.rotZ).rotateY(geobone.rotY).rotateX(geobone.rotX))
                .translate(-geobone.pivotX / 16.0F, -geobone.pivotY / 16.0F, -geobone.pivotZ / 16.0F);
            hashmap.put(geobone, matrix4f);

            for (GeoCube geocube : geobone.cubes) {
                Matrix4f matrix4f1 = new Matrix4f(matrix4f)
                    .translate(geocube.pivotX / 16.0F, geocube.pivotY / 16.0F, geocube.pivotZ / 16.0F)
                    .rotate(quaternionf.rotationZ(geocube.rotZ).rotateY(geocube.rotY).rotateX(geocube.rotX))
                    .translate(-geocube.pivotX / 16.0F, -geocube.pivotY / 16.0F, -geocube.pivotZ / 16.0F);

                for (GeoQuad geoquad : geocube.quads) {
                    QuadSplitter.Data_gx quadsplitter$data_gx = priv_ebu(geoquad, matrix4f1);
                    if (quadsplitter$data_gx != null) {
                        arraylist.add(quadsplitter$data_gx);
                    }
                }
            }
        }

        return arraylist;
    }

    private static float priv_ubu(QuadSplitter.Data_gx var0, QuadSplitter.Data_gx var1) {
        Vector3f vector3f = new Vector3f(var0.world()[3] - var0.world()[0], var0.world()[4] - var0.world()[1], var0.world()[5] - var0.world()[2]).normalize();
        Vector3f vector3f1 = new Vector3f(var0.normal()).cross(vector3f);
        float[] afloat = priv_vbu(var0.world(), vector3f, vector3f1);
        float[] afloat1 = priv_vbu(var1.world(), vector3f, vector3f1);
        float f = Math.min(afloat[1], afloat1[1]) - Math.max(afloat[0], afloat1[0]);
        float f1 = Math.min(afloat[3], afloat1[3]) - Math.max(afloat[2], afloat1[2]);
        return f > 0.0F && f1 > 0.0F ? f * f1 : 0.0F;
    }

    private static QuadSplitter.Data_gx priv_ebu(GeoQuad var0, Matrix4f var1) {
        float[] afloat = new float[12];
        Vector3f vector3f = new Vector3f();

        for (int i = 0; i < 4; i++) {
            var1.transformPosition(vector3f.set(var0.positions[i * 3], var0.positions[i * 3 + 1], var0.positions[i * 3 + 2]));
            afloat[i * 3] = vector3f.x;
            afloat[i * 3 + 1] = vector3f.y;
            afloat[i * 3 + 2] = vector3f.z;
        }

        Vector3f vector3f2 = priv_ibu(var0.positions);
        if (vector3f2 == null) {
            return null;
        } else {
            if (vector3f2.dot(var0.normalX, var0.normalY, var0.normalZ) < 0.0F) {
                vector3f2.negate();
            }

            Vector3f vector3f1 = priv_ibu(afloat);
            if (vector3f1.dot(var1.transformDirection(new Vector3f(vector3f2))) < 0.0F) {
                vector3f1.negate();
            }

            float f = vector3f1.x * afloat[0] + vector3f1.y * afloat[1] + vector3f1.z * afloat[2];
            return new QuadSplitter.Data_gx(var0, afloat, vector3f1, f, vector3f2);
        }
    }

    private static float[] priv_vbu(float[] var0, Vector3f var1, Vector3f var2) {
        float[] afloat = new float[]{Float.MAX_VALUE, -Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE};

        for (int i = 0; i < 4; i++) {
            float f = var0[i * 3];
            float f1 = var0[i * 3 + 1];
            float f2 = var0[i * 3 + 2];
            float f3 = var1.dot(f, f1, f2);
            float f4 = var2.dot(f, f1, f2);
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
