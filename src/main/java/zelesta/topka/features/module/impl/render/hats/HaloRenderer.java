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

    public static void render(HatMesh hatMesh, int color, int color2) {
        int color3 = HatMesh.shade(color, 0.6F);
        int color4 = HatMesh.mix(color, -1, 0.4F);
        int color5 = HatMesh.shade(color2, 0.5F);
        addRing(hatMesh, color, color3, color4);
        addGlow(hatMesh, color5);

        for (int l = 0; l < 8; l++) {
            boolean flag = l % 2 == 0;
            float f = (float)((Math.PI * 2) * (double)l / 8.0);
            addSpike(hatMesh, f, flag ? 0.18F : 0.105F, color, color3, color4);
            float f1 = 0.3149F;
            float f2 = (float)Math.cos((double)f) * f1;
            float f3 = (float)Math.sin((double)f) * f1;
            if (flag) {
                hatMesh.sphere(f2, 0.292F, f3, 0.026F, 5, 8, color2);
                float f4 = 0.347F;
                hatMesh.diamond((float)Math.cos((double)f) * f4, 0.045F, (float)Math.sin((double)f) * f4, 0.022F, 0.032F, color2, HatMesh.mix(color2, -1, 0.55F));
            } else {
                hatMesh.sphere(f2, 0.21F, f3, 0.017F, 4, 6, color4);
            }
        }
    }

    private static void addRing(HatMesh hatMesh, int color, int color2, int color3) {
        float y = 0.016F;

        for (int i = 0; i < 72; i++) {
            float f1 = (float)((Math.PI * 2) * (double)i / 72.0);
            float f2 = (float)((Math.PI * 2) * (double)(i + 1) / 72.0);
            addRingQuad(hatMesh, f1, f2, 0.3F, 0.0F, 0.335F, 0.09F, color2, color);
            addRingQuad(hatMesh, f1, f2, 0.30600002F, 0.0F, 0.30600002F + 0.034999996F * y / 0.09F, y, color3, color3);
            float y2 = 0.09F - y;
            float f4 = 0.3F + 0.034999996F * y2 / 0.09F + 0.006F;
            addRingQuad(hatMesh, f1, f2, f4, y2, 0.34100002F, 0.09F, color3, color3);
            addRingQuad(hatMesh, f1, f2, 0.286F, 0.0F, 0.321F, 0.09F, HatMesh.shade(color2, 0.8F), color2);
            float cos = (float)Math.cos((double)f1);
            float sin = (float)Math.sin((double)f1);
            float cos2 = (float)Math.cos((double)f2);
            float sin2 = (float)Math.sin((double)f2);
            hatMesh.quad(
                HatMesh.p(cos * 0.335F, 0.09F, sin * 0.335F, color3),
                HatMesh.p(cos2 * 0.335F, 0.09F, sin2 * 0.335F, color3),
                HatMesh.p(cos2 * 0.321F, 0.09F, sin2 * 0.321F, color3),
                HatMesh.p(cos * 0.321F, 0.09F, sin * 0.321F, color3)
            );
        }
    }

    private static void addGlow(HatMesh hatMesh, int color) {
        for (int i = 0; i < FLOAT_VALUES.length - 1; i++) {
            int color2 = HatMesh.shade(color, 0.75F + 0.2F * (float)i);
            int color3 = HatMesh.shade(color, 0.75F + 0.2F * (float)(i + 1));

            for (int l = 0; l < 36; l++) {
                float f = (float)((Math.PI * 4) * (double)l / 72.0);
                float f1 = (float)((Math.PI * 4) * (double)(l + 1) / 72.0);
                addRingQuad(hatMesh, f, f1, FLOAT_VALUES[i], FLOAT_VALUES_2[i], FLOAT_VALUES[i + 1], FLOAT_VALUES_2[i + 1], color2, color3);
            }
        }
    }

    private static void addSpike(HatMesh hatMesh, float var1, float var2, int color, int color2, int color3) {
        float y = 0.09F;
        float f1 = 0.3149F;
        float f2 = 0.349F;
        HatMesh.Data_hr data = pointOnRing(var1 - 0.25F, 0.335F, y, color);
        HatMesh.Data_hr data2 = pointOnRing(var1 + 0.25F, 0.335F, y, color);
        HatMesh.Data_hr data3 = pointOnRing(var1, f2, y + var2 * 0.34F, color3);
        HatMesh.Data_hr data4 = pointOnRing(var1, f1, y + var2, color3);
        float f3 = 0.014F;
        HatMesh.Data_hr data5 = pointOnRing(var1 - 0.25F, 0.335F - f3, y, color2);
        HatMesh.Data_hr data6 = pointOnRing(var1 + 0.25F, 0.335F - f3, y, color2);
        HatMesh.Data_hr data7 = pointOnRing(var1, f1 - f3, y + var2, color2);
        hatMesh.tri(data, data3, data2);
        hatMesh.tri(data, data4, data3);
        hatMesh.tri(data3, data4, data2);
        hatMesh.tri(data5, data6, data7);
        hatMesh.quad(data, data5, data7, data4);
        hatMesh.quad(data2, data4, data7, data6);
    }

    private static void addRingQuad(HatMesh hatMesh, float var1, float var2, float var3, float y, float var5, float y2, int color, int color2) {
        float cos = (float)Math.cos((double)var1);
        float sin = (float)Math.sin((double)var1);
        float cos2 = (float)Math.cos((double)var2);
        float sin2 = (float)Math.sin((double)var2);
        hatMesh.quad(
            HatMesh.p(cos * var3, y, sin * var3, color),
            HatMesh.p(cos2 * var3, y, sin2 * var3, color),
            HatMesh.p(cos2 * var5, y2, sin2 * var5, color2),
            HatMesh.p(cos * var5, y2, sin * var5, color2)
        );
    }

    private static HatMesh.Data_hr pointOnRing(float var0, float var1, float y, int color) {
        return HatMesh.p((float)Math.cos((double)var0) * var1, y, (float)Math.sin((double)var0) * var1, color);
    }
}
