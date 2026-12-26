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

    public static void angel(GeoModel geoModel, AbstractClientPlayerEntity player) {
        float f = animationSeconds(player) * 200.0F;
        geoModel.resetToBasePose();
        scaleRoots(geoModel, 0.6F, 0.6F, 0.6F);
        poseBoneFull(geoModel, "Left_Wing", -18.2468F + cosDegrees(10.0F + f) * 10.0F, -36.3088F + sinDegrees(10.0F + f) * 15.0F, 18.01613F, -0.0288F, 0.20524F, 1.18197F);
        poseBoneFull(geoModel, "Right_Wing", -18.2468F + cosDegrees(10.0F + f) * 10.0F, 36.3088F - sinDegrees(10.0F + f) * 15.0F, -18.01609F, -0.0288F, 0.2052F, 1.18197F);
        poseBoneFull(geoModel, "bone6", 1.1552F - cosDegrees(10.0F + f) * 10.0F, -0.543F - cosDegrees(f) * 25.0F, 3.16854F, -0.90088F, 0.04987F, -0.43119F);
        poseBoneFull(geoModel, "bone4", 1.1552F - cosDegrees(10.0F + f) * 10.0F, 0.543F + cosDegrees(f) * 25.0F, -3.1685F, 0.9009F, 0.04987F, -0.43119F);
        poseBone(geoModel, "bone7", cosDegrees(10.0F + f) * 5.0F, -sinDegrees(10.0F + f) * 15.0F, -sinDegrees(10.0F + f) * 15.0F);
        poseBone(geoModel, "bone5", cosDegrees(10.0F + f) * 5.0F, sinDegrees(10.0F + f) * 15.0F, sinDegrees(10.0F + f) * 15.0F);
        poseBoneFull(geoModel, "bone3", -0.0082F + cosDegrees(f) * 10.0F, 12.49978F, -7.57475F, -0.87628F, 1.75491F, 0.39042F);
        poseBoneFull(geoModel, "bone8", -0.0082F + cosDegrees(f) * 10.0F, -12.4998F, 7.5748F, 0.8763F, 1.75491F, 0.39042F);
        poseBone(geoModel, "bone2", 6.4724F - cosDegrees(60.0F + f) * 5.0F, 5.1344F + sinDegrees(60.0F + f) * 5.0F, -12.5338F);
        poseBone(geoModel, "bone9", 6.4724F - cosDegrees(60.0F + f) * 5.0F, -5.1344F - sinDegrees(60.0F + f) * 5.0F, 12.5338F);
        poseBoneFull(
            geoModel,
            "bone10",
            6.4876F + cosDegrees(200.0F + f) * 5.0F,
            -0.97F + sinDegrees(300.0F + f) * 5.0F,
            -6.9044F - sinDegrees(220.0F + f) * 7.0F,
            -0.89933F,
            -0.02767F,
            -0.01524F
        );
        poseBoneFull(
            geoModel,
            "bone11",
            6.4876F + cosDegrees(200.0F + f) * 5.0F,
            0.97F - sinDegrees(300.0F + f) * 5.0F,
            6.9044F + sinDegrees(220.0F + f) * 7.0F,
            0.8993F,
            -0.0277F,
            -0.0152F
        );
    }

    private static float animationSeconds(AbstractClientPlayerEntity player) {
        if (player == null) {
            return (float)(System.currentTimeMillis() % 360000L) / 1000.0F;
        } else {
            float tickProgress = MinecraftClient.getInstance().getRenderTickCounter().getTickProgress(false);
            return ((float)player.age + tickProgress) / 20.0F % 360.0F;
        }
    }

    private static float cosDegrees(float var0) {
        return (float)Math.cos(Math.toRadians((double)var0));
    }

    private static float sinDegrees(float var0) {
        return (float)Math.sin(Math.toRadians((double)var0));
    }

    private static void poseBoneFull(GeoModel geoModel, String text, float var2, float var3, float var4, float var5, float var6, float var7) {
        poseBone(geoModel, text, var2, var3, var4);
        GeoBone root = geoModel.bone(text);
        if (root != null) {
            float[] afloat = geoModel.basePose(root);
            root.offsetX = afloat[3] + var5;
            root.offsetY = afloat[4] + var6;
            root.offsetZ = afloat[5] + var7;
        }
    }

    private static void scaleRoots(GeoModel geoModel, float var1, float var2, float var3) {
        for (GeoBone root : geoModel.roots) {
            float[] afloat = geoModel.basePose(root);
            root.scaleX = afloat[6] * var1;
            root.scaleY = afloat[7] * var2;
            root.scaleZ = afloat[8] * var3;
        }
    }

    private static void poseBone(GeoModel geoModel, String text, float var2, float var3, float var4) {
        GeoBone root = geoModel.bone(text);
        if (root != null) {
            float[] afloat = geoModel.basePose(root);
            root.rotX = afloat[0] + (float)Math.toRadians((double)(-var2));
            root.rotY = afloat[1] + (float)Math.toRadians((double)(-var3));
            root.rotZ = afloat[2] + (float)Math.toRadians((double)var4);
        }
    }

    public static void demon(GeoModel geoModel, AbstractClientPlayerEntity player) {
        float f = animationSeconds(player) * 200.0F;
        geoModel.resetToBasePose();
        scaleRoots(geoModel, 0.6F, 0.6F, 0.6F);
        poseBone(geoModel, "Wing3", cosDegrees(f) * 15.0F + 10.0F, 45.0F - cosDegrees(f) * 15.0F, 0.0F);
        poseBone(geoModel, "Wing2", cosDegrees(f) * 15.0F + 10.0F, -45.0F + cosDegrees(f) * 15.0F, 0.0F);
        poseBone(geoModel, "bone8", 0.0F, -cosDegrees(50.0F - f) * 20.0F, 0.0F);
        poseBone(geoModel, "bone2", 0.0F, cosDegrees(50.0F - f) * 20.0F, 0.0F);
        poseBone(geoModel, "bone9", 0.0F, -cosDegrees(80.0F - f) * 25.0F, 0.0F);
        poseBone(geoModel, "bone3", 0.0F, cosDegrees(80.0F - f) * 25.0F, 0.0F);
    }

    private static float[] stateWeights(AbstractClientPlayerEntity player) {
        if (player == null) {
            return new float[]{1.0F, 0.0F, 0.0F};
        } else {
            if (MAP.size() > 128) {
                MAP.clear();
            }

            float[] ifAbsent = MAP.computeIfAbsent(player.getId(), var0x -> new float[]{1.0F, 0.0F, 0.0F});
            int i = player.isGliding() ? 2 : (player.getAbilities().flying ? 1 : 0);
            float f = 0.0F;

            for (int j = 0; j < ifAbsent.length; j++) {
                ifAbsent[j] += ((j == i ? 1.0F : 0.0F) - ifAbsent[j]) * 0.1F;
                f += ifAbsent[j];
            }

            float[] afloat1 = new float[ifAbsent.length];

            for (int k = 0; k < ifAbsent.length; k++) {
                afloat1[k] = ifAbsent[k] / f;
            }

            return afloat1;
        }
    }

    public static void dragon(GeoModel geoModel, AbstractClientPlayerEntity player) {
        float f = animationSeconds(player);
        float[] afloat = stateWeights(player);
        float f1 = FLOAT_VALUES[0] * afloat[0] + FLOAT_VALUES[1] * afloat[1] + FLOAT_VALUES[2] * afloat[2];
        geoModel.resetToBasePose();
        scaleRoots(geoModel, f1, f1, f1);
        float[] afloat1 = blendWeights(
            afloat,
            new float[]{1.2F + cosDegrees(90.0F + f * 300.0F) * 0.2F, 1.0F, 1.1F},
            new float[]{1.2F + cosDegrees(90.0F + f * 600.0F) * 0.2F, 1.0F, 1.1F},
            new float[]{1.4F, 1.0F, 1.1F}
        );
        poseBoneFrom(
            geoModel,
            "left_wing",
            blendWeights(
                afloat,
                new float[]{cosDegrees(-60.0F + f * 300.0F) * 10.0F, -30.0F + cosDegrees(f * 300.0F) * 20.0F, 0.0F},
                new float[]{7.8279F + cosDegrees(-60.0F + f * 600.0F) * 10.0F, -27.5839F + cosDegrees(f * 600.0F) * 20.0F, -12.46225F},
                new float[]{cosDegrees(f * 2200.0F) * -2.0F, cosDegrees(f * 120.0F) * -5.0F, cosDegrees(30.0F + f * 120.0F) * -5.0F}
            ),
            afloat1
        );
        poseBoneFrom(
            geoModel,
            "right_wing",
            blendWeights(
                afloat,
                new float[]{cosDegrees(-60.0F + f * 300.0F) * 10.0F, 30.0F + cosDegrees(f * 300.0F) * -20.0F, 0.0F},
                new float[]{7.8279F + cosDegrees(-60.0F + f * 600.0F) * 10.0F, 27.5839F + cosDegrees(f * 600.0F) * -20.0F, 12.46225F},
                new float[]{cosDegrees(30.0F + f * 2500.0F) * -2.0F, cosDegrees(f * 120.0F) * 5.0F, cosDegrees(30.0F + f * 120.0F) * 5.0F}
            ),
            afloat1
        );
        poseBoneFrom(
            geoModel,
            "left_tip",
            blendWeights(
                afloat,
                new float[]{0.0F, cosDegrees(90.0F + f * 300.0F) * -20.0F, 0.0F},
                new float[]{0.0F, cosDegrees(90.0F + f * 600.0F) * -20.0F, 0.0F},
                new float[]{0.0F, cosDegrees(-90.0F + f * 120.0F) * -10.0F, 0.0F}
            ),
            null
        );
        poseBoneFrom(
            geoModel,
            "right_tip",
            blendWeights(
                afloat,
                new float[]{0.0F, cosDegrees(90.0F + f * 300.0F) * 20.0F, 0.0F},
                new float[]{0.0F, cosDegrees(90.0F + f * 600.0F) * 20.0F, 0.0F},
                new float[]{0.0F, cosDegrees(f * 120.0F) * 10.0F, 0.0F}
            ),
            null
        );
    }

    private static float[] blendWeights(float[] var0, float[] var1, float[] var2, float[] var3) {
        return new float[]{
            var1[0] * var0[0] + var2[0] * var0[1] + var3[0] * var0[2],
            var1[1] * var0[0] + var2[1] * var0[1] + var3[1] * var0[2],
            var1[2] * var0[0] + var2[2] * var0[1] + var3[2] * var0[2]
        };
    }

    private static void poseBoneFrom(GeoModel geoModel, String text, float[] var2, float[] var3) {
        poseBone(geoModel, text, var2[0], var2[1], var2[2]);
        GeoBone root = geoModel.bone(text);
        if (root != null && var3 != null) {
            float[] afloat = geoModel.basePose(root);
            root.scaleX = afloat[6] * var3[0];
            root.scaleY = afloat[7] * var3[1];
            root.scaleZ = afloat[8] * var3[2];
        }
    }
}
