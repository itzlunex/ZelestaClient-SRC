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
    private static final float[][] EAR_OUTLINE = createEarOutline();
    private static final float[] FLOAT_VALUES_2 = centroid(EAR_OUTLINE);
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

    public static void render(HatMesh hatMesh, CatColor catColor, float var2, AbstractClientPlayerEntity player) {
        HatRenderer.Inner_qq inner = stateFor(player);
        float id = (float)player.getId();
        float clamped = MathHelper.clamp(inner.speed * 3.0F, 0.0F, 0.45F);
        float clamped2 = MathHelper.clamp(-inner.headTurn * 0.012F, -0.25F, 0.25F);
        float f3 = earTwitch(var2, id);
        float f4 = (float)Math.sin((double)(var2 * 0.9F + id)) * 0.02F;
        float f5 = blink(var2, id);
        float f6 = (long)((var2 + id * 1.9F) / blinkInterval(id)) % 2L == 0L ? 1.0F : -1.0F;

        for (float f7 : FLOAT_VALUES_3) {
            float f8 = f7 == f6 ? f5 : 0.0F;
            float f9 = -f7 * (0.3F + f4 * f7 + f8 * 0.55F) + clamped2 + f3;
            float f10 = 0.16F - clamped - f8 * 0.25F + (float)Math.sin((double)(var2 * 1.3F + id + f7)) * 0.012F;
            addEar(hatMesh, f7, catColor, f9, f10);
        }
    }

    private static float earTwitch(float var0, float id) {
        float f = 30.0F + (float)(Math.abs((int)id) % 21);
        float f1 = (var0 + id * 5.3F) % f;
        float f2 = f1 / 1.1F;
        return f2 >= 1.0F ? 0.0F : (float)(Math.sin((double)f2 * Math.PI * 7.0) * Math.sin(Math.PI * (double)f2) * 0.38);
    }

    private static void addEar(HatMesh hatMesh, float var1, CatColor catColor, float var3, float var4) {
        Matrix4f matrix = new Matrix4f(hatMesh.matrix()).translate(var1 * 0.16F, -0.015F, -0.02F).rotateZ(var3).rotateX(var4);
        HatMesh hatMesh2 = hatMesh.with(matrix);
        int i = HatMesh.mix(catColor.fur, catColor.pink, 0.25F);
        int j = HatMesh.mix(catColor.fur, catColor.pink, 0.6F);
        int color = HatMesh.mix(catColor.fur, catColor.pink, 0.9F);
        HatMesh.Data_hr data = HatMesh.p(var1 * FLOAT_VALUES_2[0], FLOAT_VALUES_2[1], headCurve(0.0F), color);
        HatMesh.Data_hr data2 = HatMesh.p(var1 * FLOAT_VALUES_2[0], FLOAT_VALUES_2[1], -0.048F, HatMesh.shade(catColor.furDark, 0.9F));
        int earOutlineLength = EAR_OUTLINE.length;

        for (int i1 = 0; i1 < earOutlineLength; i1++) {
            int j1 = (i1 + 1) % earOutlineLength;
            HatMesh.Data_hr data3 = earPoint(i1, var1, 1.0F, 0.016F, catColor.fur);
            HatMesh.Data_hr data4 = earPoint(j1, var1, 1.0F, 0.016F, catColor.fur);
            HatMesh.Data_hr data5 = earPoint(i1, var1, 1.0F, -0.016F, catColor.furDark);
            HatMesh.Data_hr data6 = earPoint(j1, var1, 1.0F, -0.016F, catColor.furDark);
            hatMesh2.quad(data5, data6, data4, data3);
            hatMesh2.tri(data6, data5, data2);
            HatMesh.Data_hr data7 = earPoint(i1, var1, 0.8F, headCurve(0.8F), i);
            HatMesh.Data_hr data8 = earPoint(j1, var1, 0.8F, headCurve(0.8F), i);
            HatMesh.Data_hr data9 = earPoint(i1, var1, 0.5F, headCurve(0.5F), j);
            HatMesh.Data_hr data10 = earPoint(j1, var1, 0.5F, headCurve(0.5F), j);
            hatMesh2.quad(data3, data4, data8, data7);
            hatMesh2.quad(data7, data8, data10, data9);
            hatMesh2.tri(data9, data10, data);
        }

        addWhiskers(hatMesh2, var1, catColor);
    }

    private static float blink(float var0, float id) {
        float f = blinkInterval(id);
        float f1 = (var0 + id * 1.9F) % f;
        float f2 = f1 / 0.28F;
        return f2 < 1.0F ? (float)Math.sin(Math.PI * (double)f2) : 0.0F;
    }

    private static float headCurve(float var0) {
        return 0.016F - 0.03F * (1.0F - var0 * var0);
    }

    private static HatMesh.Data_hr earPoint(int var0, float var1, float var2, float z, int furDark) {
        float f = FLOAT_VALUES_2[0] + (EAR_OUTLINE[var0][0] - FLOAT_VALUES_2[0]) * var2;
        float y = FLOAT_VALUES_2[1] + (EAR_OUTLINE[var0][1] - FLOAT_VALUES_2[1]) * var2;
        return HatMesh.p(var1 * f, y, z, furDark);
    }

    private static HatRenderer.Inner_qq stateFor(AbstractClientPlayerEntity player) {
        if (MAP.size() > 128) {
            MAP.clear();
        }

        HatRenderer.Inner_qq ifAbsent = MAP.computeIfAbsent(player.getId(), var0x -> new HatRenderer.Inner_qq());
        long now = System.nanoTime();
        double clamped = MathHelper.clamp((double)(now - ifAbsent.lastNanos) / 1.0E9, 0.0, 0.5);
        ifAbsent.lastNanos = now;
        float f = (float)(1.0 - Math.exp(-8.0 * clamped));
        ifAbsent.speed = ifAbsent.speed + ((float)player.getVelocity().horizontalLength() - ifAbsent.speed) * f;
        ifAbsent.headTurn = ifAbsent.headTurn
            + (MathHelper.wrapDegrees(player.headYaw - player.lastHeadYaw) - ifAbsent.headTurn) * f;
        return ifAbsent;
    }

    private static void addWhiskers(HatMesh hatMesh, float var1, CatColor catColor) {
        float z = headCurve(0.45F) + 0.004F;

        for (int i = 0; i < 5; i++) {
            float f1 = ((float)i + 0.5F) / 5.0F;
            float f2 = MathHelper.lerp(f1, -0.055F, 0.06F);
            float y = 0.08F + 0.05F * (1.0F - Math.abs(f1 - 0.5F) * 2.0F);
            hatMesh.line(
                HatMesh.p(var1 * f2, 0.012F, z, HatMesh.alpha(catColor.tuft, 0.0F)),
                HatMesh.p(var1 * (f2 * 0.7F + 0.01F), y, z - 0.002F, HatMesh.alpha(catColor.tuft, 0.85F))
            );
        }
    }

    private static float[][] createEarOutline() {
        ArrayList list = new ArrayList();
        appendCurve(list, -0.095F, 0.0F, -0.025F, 0.1F, 0.012F, 0.235F);
        appendCurve(list, 0.012F, 0.235F, 0.095F, 0.15F, 0.115F, 0.0F);
        appendCurve(list, 0.115F, 0.0F, 0.01F, -0.025F, -0.095F, 0.0F);
        float[][] afloat = new float[list.size() * 2][];

        for (int i = 0; i < list.size(); i++) {
            float[] afloat1 = (float[])list.get(i);
            float[] afloat2 = (float[])list.get((i + 1) % list.size());
            afloat[i * 2] = new float[]{afloat1[0] * 0.75F + afloat2[0] * 0.25F, afloat1[1] * 0.75F + afloat2[1] * 0.25F};
            afloat[i * 2 + 1] = new float[]{afloat1[0] * 0.25F + afloat2[0] * 0.75F, afloat1[1] * 0.25F + afloat2[1] * 0.75F};
        }

        return afloat;
    }

    private static void appendCurve(List<float[]> list, float var1, float var2, float var3, float var4, float var5, float var6) {
        byte b0 = 10;

        for (int i = 0; i < b0; i++) {
            float f = (float)i / (float)b0;
            float f1 = 1.0F - f;
            list.add(new float[]{f1 * f1 * var1 + 2.0F * f1 * f * var3 + f * f * var5, f1 * f1 * var2 + 2.0F * f1 * f * var4 + f * f * var6});
        }
    }

    private static float blinkInterval(float id) {
        return 7.0F + (float)(Math.abs((int)id) % 5) * 1.3F;
    }

    private static float[] centroid(float[][] earOutline) {
        float f = 0.0F;
        float f1 = 0.0F;

        for (float[] afloat : earOutline) {
            f += afloat[0];
            f1 += afloat[1];
        }

        return new float[]{f / (float)earOutline.length, f1 / (float)earOutline.length};
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_qq {
        public float speed;
        public float headTurn;
        public long lastNanos = System.nanoTime();
    }
}
