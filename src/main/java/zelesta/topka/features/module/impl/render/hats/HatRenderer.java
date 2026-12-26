package zelesta.topka.features.module.impl.render.hats;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import org.joml.Matrix4f;
import zelesta.topka.features.module.impl.render.pet.CatColor;

@Environment(EnvType.CLIENT)
public final class HatRenderer {
    private static final float[][] FLOAT_VALUES = priv_pln();
    private static final float[] FLOAT_VALUES_2 = priv_fln(FLOAT_VALUES);
    private static final float FLOAT_VALUE = 0.016F;
    private static final float FLOAT_VALUE_2 = 0.03F;
    private static final float FLOAT_VALUE_3 = 0.8F;
    private static final float FLOAT_VALUE_4 = 0.5F;
    private static final float FLOAT_VALUE_5 = 0.16F;
    private static final float FLOAT_VALUE_6 = 0.3F;
    private static final float FLOAT_VALUE_7 = 0.16F;
    private static final float[] FLOAT_VALUES_3 = new float[]{1.0F, -1.0F};
    private static final int INT_VALUE = 5;
    private static final int INT_VALUE_2 = 128;
    private static final double DOUBLE_VALUE = 8.0;
    private static final Map<Integer, HatRenderer.Inner_qq> MAP = new HashMap<>();

    private HatRenderer() {
    }

    public static void render(HatMesh var0, CatColor var1, float var2, AbstractClientPlayerEntity var3) {
        HatRenderer.Inner_qq hatrenderer$inner_qq = priv_sln(var3);
        float f = (float)var3.getId();
        float f1 = MathHelper.clamp(hatrenderer$inner_qq.speed * 3.0F, 0.0F, 0.45F);
        float f2 = MathHelper.clamp(-hatrenderer$inner_qq.headTurn * 0.012F, -0.25F, 0.25F);
        float f3 = priv_iln(var2, f);
        float f4 = (float)Math.sin((double)(var2 * 0.9F + f)) * 0.02F;
        float f5 = priv_eln(var2, f);
        float f6 = (long)((var2 + f * 1.9F) / priv_xln(f)) % 2L == 0L ? 1.0F : -1.0F;

        for (float f7 : FLOAT_VALUES_3) {
            float f8 = f7 == f6 ? f5 : 0.0F;
            float f9 = -f7 * (0.3F + f4 * f7 + f8 * 0.55F) + f2 + f3;
            float f10 = 0.16F - f1 - f8 * 0.25F + (float)Math.sin((double)(var2 * 1.3F + f + f7)) * 0.012F;
            priv_uln(var0, f7, var1, f9, f10);
        }
    }

    private static float priv_iln(float var0, float var1) {
        float f = 30.0F + (float)(Math.abs((int)var1) % 21);
        float f1 = (var0 + var1 * 5.3F) % f;
        float f2 = f1 / 1.1F;
        return f2 >= 1.0F ? 0.0F : (float)(Math.sin((double)f2 * Math.PI * 7.0) * Math.sin(Math.PI * (double)f2) * 0.38);
    }

    private static void priv_uln(HatMesh var0, float var1, CatColor var2, float var3, float var4) {
        Matrix4f matrix4f = new Matrix4f(var0.matrix()).translate(var1 * 0.16F, -0.015F, -0.02F).rotateZ(var3).rotateX(var4);
        HatMesh hatmesh = var0.with(matrix4f);
        int i = HatMesh.mix(var2.fur, var2.pink, 0.25F);
        int j = HatMesh.mix(var2.fur, var2.pink, 0.6F);
        int k = HatMesh.mix(var2.fur, var2.pink, 0.9F);
        HatMesh.Data_hr hatmesh$data_hr = HatMesh.p(var1 * FLOAT_VALUES_2[0], FLOAT_VALUES_2[1], priv_oln(0.0F), k);
        HatMesh.Data_hr hatmesh$data_hr1 = HatMesh.p(var1 * FLOAT_VALUES_2[0], FLOAT_VALUES_2[1], -0.048F, HatMesh.shade(var2.furDark, 0.9F));
        int l = FLOAT_VALUES.length;

        for (int i1 = 0; i1 < l; i1++) {
            int j1 = (i1 + 1) % l;
            HatMesh.Data_hr hatmesh$data_hr2 = priv_gln(i1, var1, 1.0F, 0.016F, var2.fur);
            HatMesh.Data_hr hatmesh$data_hr3 = priv_gln(j1, var1, 1.0F, 0.016F, var2.fur);
            HatMesh.Data_hr hatmesh$data_hr4 = priv_gln(i1, var1, 1.0F, -0.016F, var2.furDark);
            HatMesh.Data_hr hatmesh$data_hr5 = priv_gln(j1, var1, 1.0F, -0.016F, var2.furDark);
            hatmesh.quad(hatmesh$data_hr4, hatmesh$data_hr5, hatmesh$data_hr3, hatmesh$data_hr2);
            hatmesh.tri(hatmesh$data_hr5, hatmesh$data_hr4, hatmesh$data_hr1);
            HatMesh.Data_hr hatmesh$data_hr6 = priv_gln(i1, var1, 0.8F, priv_oln(0.8F), i);
            HatMesh.Data_hr hatmesh$data_hr7 = priv_gln(j1, var1, 0.8F, priv_oln(0.8F), i);
            HatMesh.Data_hr hatmesh$data_hr8 = priv_gln(i1, var1, 0.5F, priv_oln(0.5F), j);
            HatMesh.Data_hr hatmesh$data_hr9 = priv_gln(j1, var1, 0.5F, priv_oln(0.5F), j);
            hatmesh.quad(hatmesh$data_hr2, hatmesh$data_hr3, hatmesh$data_hr7, hatmesh$data_hr6);
            hatmesh.quad(hatmesh$data_hr6, hatmesh$data_hr7, hatmesh$data_hr9, hatmesh$data_hr8);
            hatmesh.tri(hatmesh$data_hr8, hatmesh$data_hr9, hatmesh$data_hr);
        }

        priv_vln(hatmesh, var1, var2);
    }

    private static float priv_eln(float var0, float var1) {
        float f = priv_xln(var1);
        float f1 = (var0 + var1 * 1.9F) % f;
        float f2 = f1 / 0.28F;
        return f2 < 1.0F ? (float)Math.sin(Math.PI * (double)f2) : 0.0F;
    }

    private static float priv_oln(float var0) {
        return 0.016F - 0.03F * (1.0F - var0 * var0);
    }

    private static HatMesh.Data_hr priv_gln(int var0, float var1, float var2, float var3, int var4) {
        float f = FLOAT_VALUES_2[0] + (FLOAT_VALUES[var0][0] - FLOAT_VALUES_2[0]) * var2;
        float f1 = FLOAT_VALUES_2[1] + (FLOAT_VALUES[var0][1] - FLOAT_VALUES_2[1]) * var2;
        return HatMesh.p(var1 * f, f1, var3, var4);
    }

    private static HatRenderer.Inner_qq priv_sln(AbstractClientPlayerEntity var0) {
        if (MAP.size() > 128) {
            MAP.clear();
        }

        HatRenderer.Inner_qq hatrenderer$inner_qq = MAP.computeIfAbsent(var0.getId(), var0x -> new HatRenderer.Inner_qq());
        long i = System.nanoTime();
        double d0 = MathHelper.clamp((double)(i - hatrenderer$inner_qq.lastNanos) / 1.0E9, 0.0, 0.5);
        hatrenderer$inner_qq.lastNanos = i;
        float f = (float)(1.0 - Math.exp(-8.0 * d0));
        hatrenderer$inner_qq.speed = hatrenderer$inner_qq.speed + ((float)var0.getVelocity().horizontalLength() - hatrenderer$inner_qq.speed) * f;
        hatrenderer$inner_qq.headTurn = hatrenderer$inner_qq.headTurn
            + (MathHelper.wrapDegrees(var0.headYaw - var0.lastHeadYaw) - hatrenderer$inner_qq.headTurn) * f;
        return hatrenderer$inner_qq;
    }

    private static void priv_vln(HatMesh var0, float var1, CatColor var2) {
        float f = priv_oln(0.45F) + 0.004F;

        for (int i = 0; i < 5; i++) {
            float f1 = ((float)i + 0.5F) / 5.0F;
            float f2 = MathHelper.lerp(f1, -0.055F, 0.06F);
            float f3 = 0.08F + 0.05F * (1.0F - Math.abs(f1 - 0.5F) * 2.0F);
            var0.line(
                HatMesh.p(var1 * f2, 0.012F, f, HatMesh.alpha(var2.tuft, 0.0F)),
                HatMesh.p(var1 * (f2 * 0.7F + 0.01F), f3, f - 0.002F, HatMesh.alpha(var2.tuft, 0.85F))
            );
        }
    }

    private static float[][] priv_pln() {
        ArrayList arraylist = new ArrayList();
        priv_wln(arraylist, -0.095F, 0.0F, -0.025F, 0.1F, 0.012F, 0.235F);
        priv_wln(arraylist, 0.012F, 0.235F, 0.095F, 0.15F, 0.115F, 0.0F);
        priv_wln(arraylist, 0.115F, 0.0F, 0.01F, -0.025F, -0.095F, 0.0F);
        float[][] afloat = new float[arraylist.size() * 2][];

        for (int i = 0; i < arraylist.size(); i++) {
            float[] afloat1 = (float[])arraylist.get(i);
            float[] afloat2 = (float[])arraylist.get((i + 1) % arraylist.size());
            afloat[i * 2] = new float[]{afloat1[0] * 0.75F + afloat2[0] * 0.25F, afloat1[1] * 0.75F + afloat2[1] * 0.25F};
            afloat[i * 2 + 1] = new float[]{afloat1[0] * 0.25F + afloat2[0] * 0.75F, afloat1[1] * 0.25F + afloat2[1] * 0.75F};
        }

        return afloat;
    }

    private static void priv_wln(List<float[]> var0, float var1, float var2, float var3, float var4, float var5, float var6) {
        byte b0 = 10;

        for (int i = 0; i < b0; i++) {
            float f = (float)i / (float)b0;
            float f1 = 1.0F - f;
            var0.add(new float[]{f1 * f1 * var1 + 2.0F * f1 * f * var3 + f * f * var5, f1 * f1 * var2 + 2.0F * f1 * f * var4 + f * f * var6});
        }
    }

    private static float priv_xln(float var0) {
        return 7.0F + (float)(Math.abs((int)var0) % 5) * 1.3F;
    }

    private static float[] priv_fln(float[][] var0) {
        float f = 0.0F;
        float f1 = 0.0F;

        for (float[] afloat : var0) {
            f += afloat[0];
            f1 += afloat[1];
        }

        return new float[]{f / (float)var0.length, f1 / (float)var0.length};
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_qq {
        public float speed;
        public float headTurn;
        public long lastNanos = System.nanoTime();
    }
}
