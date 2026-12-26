package zelesta.topka.features.cosmetic;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import zelesta.topka.features.cosmetic.geo.GeoBone;
import zelesta.topka.features.cosmetic.geo.GeoModel;

@Environment(EnvType.CLIENT)
public final class SkinPartFilter {
    private static final String[] TEXTS = new String[]{"Tail", "tailseg1"};
    private final SkinPartFilter.Inner_gy[][] innerGys = new SkinPartFilter.Inner_gy[TEXTS.length][];
    private final SkinPartFilter.Inner_gy innerGy = new SkinPartFilter.Inner_gy(0.1F, 0.8F);
    private final SkinPartFilter.Inner_gy innerGy2 = new SkinPartFilter.Inner_gy(0.1F, 0.8F);
    private final SkinPartFilter.Inner_gy innerGy3 = new SkinPartFilter.Inner_gy(0.1F, 0.8F);
    private float floatValue;
    private boolean flag;
    private long longValue;

    public SkinPartFilter() {
        for (int i = 0; i < this.innerGys.length; i++) {
            this.innerGys[i] = new SkinPartFilter.Inner_gy[]{new SkinPartFilter.Inner_gy(0.005F, 0.9F), new SkinPartFilter.Inner_gy(0.005F, 0.9F)};
        }
    }

    public void apply(GeoModel var1, AbstractClientPlayerEntity var2) {
        float f = this.priv_nby();
        Vec3d vec3d = var2.getVelocity();
        double d0 = priv_lby(var2, vec3d);
        double d1 = vec3d.y;
        double d2 = priv_mby(var2, vec3d);
        float f1 = var2.getBodyYaw();
        float f2 = MathHelper.clamp(MathHelper.wrapDegrees(f1 - this.floatValue), -20.0F, 20.0F);
        this.floatValue = f1;
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        long i = minecraftclient.world != null ? minecraftclient.world.getTime() : (long)var2.age;
        boolean flagx = var2.isGliding() || var2.isInSwimmingPose();
        this.priv_fby(var1, f, i, d0, d1, d2, f2, flagx);
        this.priv_pby(var1, f, var2, d0, d1, d2);
    }

    private void priv_fby(GeoModel var1, float var2, long var3, double var5, double var7, double var9, float var11, boolean var12) {
        float f = (float)(2.0 / (Math.abs(var7 * 30.0) + var5 * 30.0 + 1.0));

        for (int i = 1; i <= TEXTS.length; i++) {
            float f1 = (float)Math.sin((double)((float)var3 * 1.2F) / 10.0 - (double)i);
            float f2 = (float)(Math.sin((double)((float)var3) / 10.0 - (double)i) * 8.0);
            f1 += var11 * f + (float)(var9 * (double)f * 40.0);
            f2 += (float)(var7 * 15.0 * (double)f);
            if (i == 1 && var12) {
                f2 = 90.0F;
            }

            SkinPartFilter.Inner_gy[] askinpartfilter$inner_gy = this.innerGys[i - 1];
            float f3 = askinpartfilter$inner_gy[1].step(f2, var2);
            float f4 = askinpartfilter$inner_gy[0].step(f1, var2);
            priv_wby(var1, TEXTS[i - 1], f3, f4, 0.0F);
        }
    }

    private float priv_nby() {
        long i = System.nanoTime();
        if (this.longValue == 0L) {
            this.longValue = i;
            return 1.0F;
        } else {
            float f = MathHelper.clamp((float)(i - this.longValue) / 5.0E7F, 0.05F, 2.0F);
            this.longValue = i;
            return f;
        }
    }

    private static double priv_mby(AbstractClientPlayerEntity var0, Vec3d var1) {
        double d0 = Math.toRadians((double)var0.getYaw());
        return var1.x * Math.cos(d0) - var1.z * Math.sin(d0);
    }

    private static void priv_wby(GeoModel var0, String var1, float var2, float var3, float var4) {
        GeoBone geobone = var0.bone(var1);
        if (geobone != null) {
            float[] afloat = var0.basePose(geobone);
            geobone.rotX = afloat[0] + (float)Math.toRadians((double)(-var2));
            geobone.rotY = afloat[1] + (float)Math.toRadians((double)(-var3));
            geobone.rotZ = afloat[2] + (float)Math.toRadians((double)var4);
        }
    }

    private static double priv_lby(AbstractClientPlayerEntity var0, Vec3d var1) {
        Vec3d vec3d = var0.getRotationVector();
        double d0 = Math.sqrt(vec3d.x * vec3d.x + vec3d.z * vec3d.z);
        return d0 < 1.0E-6 ? 0.0 : (var1.x * vec3d.x + var1.z * vec3d.z) / d0;
    }

    public static boolean applies(GeoModel var0) {
        return var0.bone("Tail") != null || var0.bone("LeftEar") != null;
    }

    private void priv_pby(GeoModel var1, float var2, AbstractClientPlayerEntity var3, double var4, double var6, double var8) {
        float f = (float)MathHelper.clamp(var4, -0.75, 0.75);
        float f1 = (float)(MathHelper.clamp(var6, -1.5, 1.5) * 5.0);
        float f2 = (float)MathHelper.clamp(var8, -0.5, 0.5);
        float f3 = MathHelper.wrapDegrees(var3.getPitch());
        float f4 = MathHelper.wrapDegrees(var3.getHeadYaw() - var3.getBodyYaw());
        boolean flagx = var3.isSneaking();
        if (flagx && !this.flag) {
            this.innerGy.floatValue4 += 20.0F;
        } else if (!flagx && this.flag) {
            this.innerGy.floatValue4 -= 20.0F;
        }

        this.flag = flagx;
        float f5 = f3 < -22.5F ? -4.0F : 4.0F;
        float f6 = f3 + 2.0F * f5 * (f1 + f * 15.0F);
        float f7 = f4 - f2 * 400.0F;
        float f8 = this.innerGy.step(f6, var2);
        float f9 = this.innerGy2.step(f7, var2);
        float f10 = this.innerGy3.step(f7, var2);
        priv_wby(var1, "LeftEar", f8, f9 / 4.0F, f9 / 4.0F);
        priv_wby(var1, "RightEar", f8, f10 / 4.0F, f10 / 4.0F);
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_gy {
        private final float floatValue;
        private final float floatValue2;
        private float floatValue3;
        private float floatValue4;

        public Inner_gy(float var1, float var2) {
            this.floatValue = var1;
            this.floatValue2 = var2;
        }

        public float step(float var1, float var2) {
            float f = var1 - this.floatValue3;
            this.floatValue4 = this.floatValue4 + f * Math.min(this.floatValue, 1.0F) * var2;
            this.floatValue3 = this.floatValue3 + (f * (1.0F - Math.min(this.floatValue2, 1.0F)) + this.floatValue4) * var2;
            return this.floatValue3;
        }
    }
}
