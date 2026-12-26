package zelesta.topka.features.cosmetic.wings;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import zelesta.topka.features.cosmetic.geo.GeoBone;
import zelesta.topka.features.cosmetic.geo.GeoModel;

@Environment(EnvType.CLIENT)
public final class WingAnimator {
    private static final float[] FLOAT_VALUES = new float[]{0.9F, 1.0F, 1.0F};
    private static final Map<Integer, float[]> MAP = new HashMap<>();

    private WingAnimator() {
    }

    public static void angel(GeoModel var0, AbstractClientPlayerEntity var1) {
        float f = priv_jcf(var1) * 200.0F;
        var0.resetToBasePose();
        priv_hcf(var0, 0.6F, 0.6F, 0.6F);
        priv_dcf(var0, "Left_Wing", -18.2468F + priv_rcf(10.0F + f) * 10.0F, -36.3088F + priv_zcf(10.0F + f) * 15.0F, 18.01613F, -0.0288F, 0.20524F, 1.18197F);
        priv_dcf(var0, "Right_Wing", -18.2468F + priv_rcf(10.0F + f) * 10.0F, 36.3088F - priv_zcf(10.0F + f) * 15.0F, -18.01609F, -0.0288F, 0.2052F, 1.18197F);
        priv_dcf(var0, "bone6", 1.1552F - priv_rcf(10.0F + f) * 10.0F, -0.543F - priv_rcf(f) * 25.0F, 3.16854F, -0.90088F, 0.04987F, -0.43119F);
        priv_dcf(var0, "bone4", 1.1552F - priv_rcf(10.0F + f) * 10.0F, 0.543F + priv_rcf(f) * 25.0F, -3.1685F, 0.9009F, 0.04987F, -0.43119F);
        priv_kcf(var0, "bone7", priv_rcf(10.0F + f) * 5.0F, -priv_zcf(10.0F + f) * 15.0F, -priv_zcf(10.0F + f) * 15.0F);
        priv_kcf(var0, "bone5", priv_rcf(10.0F + f) * 5.0F, priv_zcf(10.0F + f) * 15.0F, priv_zcf(10.0F + f) * 15.0F);
        priv_dcf(var0, "bone3", -0.0082F + priv_rcf(f) * 10.0F, 12.49978F, -7.57475F, -0.87628F, 1.75491F, 0.39042F);
        priv_dcf(var0, "bone8", -0.0082F + priv_rcf(f) * 10.0F, -12.4998F, 7.5748F, 0.8763F, 1.75491F, 0.39042F);
        priv_kcf(var0, "bone2", 6.4724F - priv_rcf(60.0F + f) * 5.0F, 5.1344F + priv_zcf(60.0F + f) * 5.0F, -12.5338F);
        priv_kcf(var0, "bone9", 6.4724F - priv_rcf(60.0F + f) * 5.0F, -5.1344F - priv_zcf(60.0F + f) * 5.0F, 12.5338F);
        priv_dcf(
            var0,
            "bone10",
            6.4876F + priv_rcf(200.0F + f) * 5.0F,
            -0.97F + priv_zcf(300.0F + f) * 5.0F,
            -6.9044F - priv_zcf(220.0F + f) * 7.0F,
            -0.89933F,
            -0.02767F,
            -0.01524F
        );
        priv_dcf(
            var0,
            "bone11",
            6.4876F + priv_rcf(200.0F + f) * 5.0F,
            0.97F - priv_zcf(300.0F + f) * 5.0F,
            6.9044F + priv_zcf(220.0F + f) * 7.0F,
            0.8993F,
            -0.0277F,
            -0.0152F
        );
    }

    private static float priv_jcf(AbstractClientPlayerEntity var0) {
        if (var0 == null) {
            return (float)(System.currentTimeMillis() % 360000L) / 1000.0F;
        } else {
            float f = MinecraftClient.getInstance().getRenderTickCounter().getTickProgress(false);
            return ((float)var0.age + f) / 20.0F % 360.0F;
        }
    }

    private static float priv_rcf(float var0) {
        return (float)Math.cos(Math.toRadians((double)var0));
    }

    private static float priv_zcf(float var0) {
        return (float)Math.sin(Math.toRadians((double)var0));
    }

    private static void priv_dcf(GeoModel var0, String var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        priv_kcf(var0, var1, var2, var3, var4);
        GeoBone geobone = var0.bone(var1);
        if (geobone != null) {
            float[] afloat = var0.basePose(geobone);
            geobone.offsetX = afloat[3] + var5;
            geobone.offsetY = afloat[4] + var6;
            geobone.offsetZ = afloat[5] + var7;
        }
    }

    private static void priv_hcf(GeoModel var0, float var1, float var2, float var3) {
        for (GeoBone geobone : var0.roots) {
            float[] afloat = var0.basePose(geobone);
            geobone.scaleX = afloat[6] * var1;
            geobone.scaleY = afloat[7] * var2;
            geobone.scaleZ = afloat[8] * var3;
        }
    }

    private static void priv_kcf(GeoModel var0, String var1, float var2, float var3, float var4) {
        GeoBone geobone = var0.bone(var1);
        if (geobone != null) {
            float[] afloat = var0.basePose(geobone);
            geobone.rotX = afloat[0] + (float)Math.toRadians((double)(-var2));
            geobone.rotY = afloat[1] + (float)Math.toRadians((double)(-var3));
            geobone.rotZ = afloat[2] + (float)Math.toRadians((double)var4);
        }
    }

    public static void demon(GeoModel var0, AbstractClientPlayerEntity var1) {
        float f = priv_jcf(var1) * 200.0F;
        var0.resetToBasePose();
        priv_hcf(var0, 0.6F, 0.6F, 0.6F);
        priv_kcf(var0, "Wing3", priv_rcf(f) * 15.0F + 10.0F, 45.0F - priv_rcf(f) * 15.0F, 0.0F);
        priv_kcf(var0, "Wing2", priv_rcf(f) * 15.0F + 10.0F, -45.0F + priv_rcf(f) * 15.0F, 0.0F);
        priv_kcf(var0, "bone8", 0.0F, -priv_rcf(50.0F - f) * 20.0F, 0.0F);
        priv_kcf(var0, "bone2", 0.0F, priv_rcf(50.0F - f) * 20.0F, 0.0F);
        priv_kcf(var0, "bone9", 0.0F, -priv_rcf(80.0F - f) * 25.0F, 0.0F);
        priv_kcf(var0, "bone3", 0.0F, priv_rcf(80.0F - f) * 25.0F, 0.0F);
    }

    private static float[] priv_tcf(AbstractClientPlayerEntity var0) {
        if (var0 == null) {
            return new float[]{1.0F, 0.0F, 0.0F};
        } else {
            if (MAP.size() > 128) {
                MAP.clear();
            }

            float[] afloat = MAP.computeIfAbsent(var0.getId(), var0x -> new float[]{1.0F, 0.0F, 0.0F});
            int i = var0.isGliding() ? 2 : (var0.getAbilities().flying ? 1 : 0);
            float f = 0.0F;

            for (int j = 0; j < afloat.length; j++) {
                afloat[j] += ((j == i ? 1.0F : 0.0F) - afloat[j]) * 0.1F;
                f += afloat[j];
            }

            float[] afloat1 = new float[afloat.length];

            for (int k = 0; k < afloat.length; k++) {
                afloat1[k] = afloat[k] / f;
            }

            return afloat1;
        }
    }

    public static void dragon(GeoModel var0, AbstractClientPlayerEntity var1) {
        float f = priv_jcf(var1);
        float[] afloat = priv_tcf(var1);
        float f1 = FLOAT_VALUES[0] * afloat[0] + FLOAT_VALUES[1] * afloat[1] + FLOAT_VALUES[2] * afloat[2];
        var0.resetToBasePose();
        priv_hcf(var0, f1, f1, f1);
        float[] afloat1 = priv_ccf(
            afloat,
            new float[]{1.2F + priv_rcf(90.0F + f * 300.0F) * 0.2F, 1.0F, 1.1F},
            new float[]{1.2F + priv_rcf(90.0F + f * 600.0F) * 0.2F, 1.0F, 1.1F},
            new float[]{1.4F, 1.0F, 1.1F}
        );
        priv_qcf(
            var0,
            "left_wing",
            priv_ccf(
                afloat,
                new float[]{priv_rcf(-60.0F + f * 300.0F) * 10.0F, -30.0F + priv_rcf(f * 300.0F) * 20.0F, 0.0F},
                new float[]{7.8279F + priv_rcf(-60.0F + f * 600.0F) * 10.0F, -27.5839F + priv_rcf(f * 600.0F) * 20.0F, -12.46225F},
                new float[]{priv_rcf(f * 2200.0F) * -2.0F, priv_rcf(f * 120.0F) * -5.0F, priv_rcf(30.0F + f * 120.0F) * -5.0F}
            ),
            afloat1
        );
        priv_qcf(
            var0,
            "right_wing",
            priv_ccf(
                afloat,
                new float[]{priv_rcf(-60.0F + f * 300.0F) * 10.0F, 30.0F + priv_rcf(f * 300.0F) * -20.0F, 0.0F},
                new float[]{7.8279F + priv_rcf(-60.0F + f * 600.0F) * 10.0F, 27.5839F + priv_rcf(f * 600.0F) * -20.0F, 12.46225F},
                new float[]{priv_rcf(30.0F + f * 2500.0F) * -2.0F, priv_rcf(f * 120.0F) * 5.0F, priv_rcf(30.0F + f * 120.0F) * 5.0F}
            ),
            afloat1
        );
        priv_qcf(
            var0,
            "left_tip",
            priv_ccf(
                afloat,
                new float[]{0.0F, priv_rcf(90.0F + f * 300.0F) * -20.0F, 0.0F},
                new float[]{0.0F, priv_rcf(90.0F + f * 600.0F) * -20.0F, 0.0F},
                new float[]{0.0F, priv_rcf(-90.0F + f * 120.0F) * -10.0F, 0.0F}
            ),
            null
        );
        priv_qcf(
            var0,
            "right_tip",
            priv_ccf(
                afloat,
                new float[]{0.0F, priv_rcf(90.0F + f * 300.0F) * 20.0F, 0.0F},
                new float[]{0.0F, priv_rcf(90.0F + f * 600.0F) * 20.0F, 0.0F},
                new float[]{0.0F, priv_rcf(f * 120.0F) * 10.0F, 0.0F}
            ),
            null
        );
    }

    private static float[] priv_ccf(float[] var0, float[] var1, float[] var2, float[] var3) {
        return new float[]{
            var1[0] * var0[0] + var2[0] * var0[1] + var3[0] * var0[2],
            var1[1] * var0[0] + var2[1] * var0[1] + var3[1] * var0[2],
            var1[2] * var0[0] + var2[2] * var0[1] + var3[2] * var0[2]
        };
    }

    private static void priv_qcf(GeoModel var0, String var1, float[] var2, float[] var3) {
        priv_kcf(var0, var1, var2[0], var2[1], var2[2]);
        GeoBone geobone = var0.bone(var1);
        if (geobone != null && var3 != null) {
            float[] afloat = var0.basePose(geobone);
            geobone.scaleX = afloat[6] * var3[0];
            geobone.scaleY = afloat[7] * var3[1];
            geobone.scaleZ = afloat[8] * var3[2];
        }
    }
}
