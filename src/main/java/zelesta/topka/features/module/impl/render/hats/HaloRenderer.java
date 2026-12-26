package zelesta.topka.features.module.impl.render.hats;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class HaloRenderer {
    private static final int INT_VALUE = 72;
    private static final int INT_VALUE_2 = 8;
    private static final float FLOAT_VALUE = 0.3F;
    private static final float FLOAT_VALUE_2 = 0.335F;
    private static final float FLOAT_VALUE_3 = 0.014F;
    private static final float FLOAT_VALUE_4 = 0.09F;
    private static final float FLOAT_VALUE_5 = 0.18F;
    private static final float FLOAT_VALUE_6 = 0.105F;
    private static final float FLOAT_VALUE_7 = 0.25F;
    private static final float[] FLOAT_VALUES = new float[]{0.321F, 0.22F, 0.11F, 0.0F};
    private static final float[] FLOAT_VALUES_2 = new float[]{0.080000006F, 0.120000005F, 0.14500001F, 0.155F};

    private HaloRenderer() {
    }

    public static void render(HatMesh var0, int var1, int var2) {
        int i = HatMesh.shade(var1, 0.6F);
        int j = HatMesh.mix(var1, -1, 0.4F);
        int k = HatMesh.shade(var2, 0.5F);
        priv_hlo(var0, var1, i, j);
        priv_dlo(var0, k);

        for (int l = 0; l < 8; l++) {
            boolean flag = l % 2 == 0;
            float f = (float)((Math.PI * 2) * (double)l / 8.0);
            priv_qlo(var0, f, flag ? 0.18F : 0.105F, var1, i, j);
            float f1 = 0.3149F;
            float f2 = (float)Math.cos((double)f) * f1;
            float f3 = (float)Math.sin((double)f) * f1;
            if (flag) {
                var0.sphere(f2, 0.292F, f3, 0.026F, 5, 8, var2);
                float f4 = 0.347F;
                var0.diamond((float)Math.cos((double)f) * f4, 0.045F, (float)Math.sin((double)f) * f4, 0.022F, 0.032F, var2, HatMesh.mix(var2, -1, 0.55F));
            } else {
                var0.sphere(f2, 0.21F, f3, 0.017F, 4, 6, j);
            }
        }
    }

    private static void priv_hlo(HatMesh var0, int var1, int var2, int var3) {
        float f = 0.016F;

        for (int i = 0; i < 72; i++) {
            float f1 = (float)((Math.PI * 2) * (double)i / 72.0);
            float f2 = (float)((Math.PI * 2) * (double)(i + 1) / 72.0);
            priv_klo(var0, f1, f2, 0.3F, 0.0F, 0.335F, 0.09F, var2, var1);
            priv_klo(var0, f1, f2, 0.30600002F, 0.0F, 0.30600002F + 0.034999996F * f / 0.09F, f, var3, var3);
            float f3 = 0.09F - f;
            float f4 = 0.3F + 0.034999996F * f3 / 0.09F + 0.006F;
            priv_klo(var0, f1, f2, f4, f3, 0.34100002F, 0.09F, var3, var3);
            priv_klo(var0, f1, f2, 0.286F, 0.0F, 0.321F, 0.09F, HatMesh.shade(var2, 0.8F), var2);
            float f5 = (float)Math.cos((double)f1);
            float f6 = (float)Math.sin((double)f1);
            float f7 = (float)Math.cos((double)f2);
            float f8 = (float)Math.sin((double)f2);
            var0.quad(
                HatMesh.p(f5 * 0.335F, 0.09F, f6 * 0.335F, var3),
                HatMesh.p(f7 * 0.335F, 0.09F, f8 * 0.335F, var3),
                HatMesh.p(f7 * 0.321F, 0.09F, f8 * 0.321F, var3),
                HatMesh.p(f5 * 0.321F, 0.09F, f6 * 0.321F, var3)
            );
        }
    }

    private static void priv_dlo(HatMesh var0, int var1) {
        for (int i = 0; i < FLOAT_VALUES.length - 1; i++) {
            int j = HatMesh.shade(var1, 0.75F + 0.2F * (float)i);
            int k = HatMesh.shade(var1, 0.75F + 0.2F * (float)(i + 1));

            for (int l = 0; l < 36; l++) {
                float f = (float)((Math.PI * 4) * (double)l / 72.0);
                float f1 = (float)((Math.PI * 4) * (double)(l + 1) / 72.0);
                priv_klo(var0, f, f1, FLOAT_VALUES[i], FLOAT_VALUES_2[i], FLOAT_VALUES[i + 1], FLOAT_VALUES_2[i + 1], j, k);
            }
        }
    }

    private static void priv_qlo(HatMesh var0, float var1, float var2, int var3, int var4, int var5) {
        float f = 0.09F;
        float f1 = 0.3149F;
        float f2 = 0.349F;
        HatMesh.Data_hr hatmesh$data_hr = priv_rlo(var1 - 0.25F, 0.335F, f, var3);
        HatMesh.Data_hr hatmesh$data_hr1 = priv_rlo(var1 + 0.25F, 0.335F, f, var3);
        HatMesh.Data_hr hatmesh$data_hr2 = priv_rlo(var1, f2, f + var2 * 0.34F, var5);
        HatMesh.Data_hr hatmesh$data_hr3 = priv_rlo(var1, f1, f + var2, var5);
        float f3 = 0.014F;
        HatMesh.Data_hr hatmesh$data_hr4 = priv_rlo(var1 - 0.25F, 0.335F - f3, f, var4);
        HatMesh.Data_hr hatmesh$data_hr5 = priv_rlo(var1 + 0.25F, 0.335F - f3, f, var4);
        HatMesh.Data_hr hatmesh$data_hr6 = priv_rlo(var1, f1 - f3, f + var2, var4);
        var0.tri(hatmesh$data_hr, hatmesh$data_hr2, hatmesh$data_hr1);
        var0.tri(hatmesh$data_hr, hatmesh$data_hr3, hatmesh$data_hr2);
        var0.tri(hatmesh$data_hr2, hatmesh$data_hr3, hatmesh$data_hr1);
        var0.tri(hatmesh$data_hr4, hatmesh$data_hr5, hatmesh$data_hr6);
        var0.quad(hatmesh$data_hr, hatmesh$data_hr4, hatmesh$data_hr6, hatmesh$data_hr3);
        var0.quad(hatmesh$data_hr1, hatmesh$data_hr3, hatmesh$data_hr6, hatmesh$data_hr5);
    }

    private static void priv_klo(HatMesh var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7, int var8) {
        float f = (float)Math.cos((double)var1);
        float f1 = (float)Math.sin((double)var1);
        float f2 = (float)Math.cos((double)var2);
        float f3 = (float)Math.sin((double)var2);
        var0.quad(
            HatMesh.p(f * var3, var4, f1 * var3, var7),
            HatMesh.p(f2 * var3, var4, f3 * var3, var7),
            HatMesh.p(f2 * var5, var6, f3 * var5, var8),
            HatMesh.p(f * var5, var6, f1 * var5, var8)
        );
    }

    private static HatMesh.Data_hr priv_rlo(float var0, float var1, float var2, int var3) {
        return HatMesh.p((float)Math.cos((double)var0) * var1, var2, (float)Math.sin((double)var0) * var1, var3);
    }
}
