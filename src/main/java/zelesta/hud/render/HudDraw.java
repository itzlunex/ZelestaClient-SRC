package zelesta.hud.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.gui.DrawContext;
import org.joml.Matrix4f;
import zelesta.hud.render.gpu.BlendMode;
import zelesta.hud.render.gpu.HudPipelines;
import zelesta.hud.render.gpu.UniformUpload;
import zelesta.topka.other.utils.render.GuiPrimitives;
import zelesta.topka.other.utils.render.KawaseBlur;

@Environment(EnvType.CLIENT)
public final class HudDraw {
    private static final int INT_VALUE = 0;
    private static final int INT_VALUE_2 = 1;
    private static final int INT_VALUE_3 = 2;
    private static final int INT_VALUE_4 = 3;
    private static final int INT_VALUE_5 = 4;
    private static final int INT_VALUE_6 = 4;
    private static final float[] FLOAT_VALUES = new float[4];
    private static final float[] FLOAT_VALUES_2 = new float[4];

    private HudDraw() {
    }

    public static void fill(DrawContext var0, float var1, float var2, float var3, float var4, Corners var5, int var6, int var7, int var8, int var9, float var10) {
        priv_aaw(var0, var1, var2, var3, var4, var5, 0, 0.0F, Shadow.NONE, null, var6, var7, var8, var9, var10, false);
    }

    public static void fill(DrawContext var0, float var1, float var2, float var3, float var4, Corners var5, Gradient var6, float var7) {
        priv_aaw(var0, var1, var2, var3, var4, var5, 0, 0.0F, Shadow.NONE, var6, 0, 0, 0, 0, var7, false);
    }

    public static void shadow(DrawContext var0, float var1, float var2, float var3, float var4, Corners var5, Shadow var6, float var7) {
        int i = var6.getColor();
        priv_aaw(var0, var1, var2, var3, var4, var5, 2, 0.0F, var6, null, i, i, i, i, var7, false);
    }

    public static void fillOutside(
        DrawContext var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, Corners var9, int var10, float var11
    ) {
        KawaseBlur kawaseblur = HudPipelines.surface();
        if (!(var7 <= 0.0F) && !(var8 <= 0.0F) && !(var11 <= 0.001F)) {
            var9.writeRadii(FLOAT_VALUES, 0);
            var9.writeShapes(FLOAT_VALUES_2, 0);
            kawaseblur.safeGetUniform("Size").setter(var7, var8);
            kawaseblur.safeGetUniform("Radius").setter(FLOAT_VALUES[0], FLOAT_VALUES[1], FLOAT_VALUES[2], FLOAT_VALUES[3]);
            kawaseblur.safeGetUniform("Corner").setter(FLOAT_VALUES_2[0], FLOAT_VALUES_2[1], FLOAT_VALUES_2[2], FLOAT_VALUES_2[3]);
            kawaseblur.safeGetUniform("Mode").setter(4);
            kawaseblur.safeGetUniform("PaintType").setter(4);
            int i = HudColors.fade(var10, var11);
            Matrix4f matrix4f = GuiPrimitives.pose(var0);
            float f = var1 + var3;
            float f1 = var2 + var4;
            BufferBuilder bufferbuilder = GuiPrimitives.beginPhase(kawaseblur);
            bufferbuilder.vertex(matrix4f, var1, var2, 0.0F).texture(var1 - var5, var2 - var6).color(i);
            bufferbuilder.vertex(matrix4f, var1, f1, 0.0F).texture(var1 - var5, f1 - var6).color(i);
            bufferbuilder.vertex(matrix4f, f, f1, 0.0F).texture(f - var5, f1 - var6).color(i);
            bufferbuilder.vertex(matrix4f, f, var2, 0.0F).texture(f - var5, var2 - var6).color(i);
            GuiPrimitives.add(var0, kawaseblur, BlendMode.NORMAL, bufferbuilder);
        }
    }

    public static void innerShadow(DrawContext var0, float var1, float var2, float var3, float var4, Corners var5, Shadow var6, float var7) {
        int i = var6.getColor();
        priv_aaw(var0, var1, var2, var3, var4, var5, 3, 0.0F, var6, null, i, i, i, i, var7, false);
    }

    public static void border(DrawContext var0, float var1, float var2, float var3, float var4, Corners var5, float var6, int var7, float var8) {
        priv_aaw(var0, var1, var2, var3, var4, var5, 1, var6, Shadow.NONE, null, var7, var7, var7, var7, var8, false);
    }

    public static void border(DrawContext var0, float var1, float var2, float var3, float var4, Corners var5, float var6, Gradient var7, float var8) {
        priv_aaw(var0, var1, var2, var3, var4, var5, 1, var6, Shadow.NONE, var7, 0, 0, 0, 0, var8, false);
    }

    public static void glow(DrawContext var0, float var1, float var2, float var3, float var4, Corners var5, Shadow var6, float var7) {
        int i = var6.getColor();
        priv_aaw(var0, var1, var2, var3, var4, var5, 2, 0.0F, var6, null, i, i, i, i, var7, true);
    }

    private static void priv_aaw(
        DrawContext var0,
        float var1,
        float var2,
        float var3,
        float var4,
        Corners var5,
        int var6,
        float var7,
        Shadow var8,
        Gradient var9,
        int var10,
        int var11,
        int var12,
        int var13,
        float var14,
        boolean var15
    ) {
        KawaseBlur kawaseblur = HudPipelines.surface();
        if (!(var3 <= 0.0F) && !(var4 <= 0.0F) && !(var14 <= 0.001F)) {
            float f = 1.0F;
            if (var6 == 2) {
                f += var8.blur() * 3.0F + Math.max(0.0F, var8.getSpread()) + Math.max(Math.abs(var8.x()), Math.abs(var8.y()));
            }

            var5.writeRadii(FLOAT_VALUES, 0);
            var5.writeShapes(FLOAT_VALUES_2, 0);
            kawaseblur.safeGetUniform("Size").setter(var3, var4);
            kawaseblur.safeGetUniform("Radius").setter(FLOAT_VALUES[0], FLOAT_VALUES[1], FLOAT_VALUES[2], FLOAT_VALUES[3]);
            kawaseblur.safeGetUniform("Corner").setter(FLOAT_VALUES_2[0], FLOAT_VALUES_2[1], FLOAT_VALUES_2[2], FLOAT_VALUES_2[3]);
            kawaseblur.safeGetUniform("Mode").setter(var6);
            kawaseblur.safeGetUniform("Thickness").setter(var7);
            kawaseblur.safeGetUniform("Blur").setter(var8.blur());
            kawaseblur.safeGetUniform("Spread").setter(var8.getSpread());
            kawaseblur.safeGetUniform("Offset").setter(var8.x(), var8.y());
            int i;
            int j;
            int k;
            int l;
            if (var9 != null) {
                UniformUpload.upload(kawaseblur, "Paint", var9);
                i = j = k = l = HudColors.fade(-1, var14);
            } else {
                kawaseblur.safeGetUniform("PaintType").setter(4);
                i = HudColors.fade(var10, var14);
                j = HudColors.fade(var11, var14);
                k = HudColors.fade(var12, var14);
                l = HudColors.fade(var13, var14);
            }

            float f1 = var1 - f;
            float f2 = var2 - f;
            float f3 = var1 + var3 + f;
            float f4 = var2 + var4 + f;
            Matrix4f matrix4f = GuiPrimitives.pose(var0);
            BufferBuilder bufferbuilder = GuiPrimitives.beginPhase(kawaseblur);
            bufferbuilder.vertex(matrix4f, f1, f2, 0.0F).texture(-f, -f).color(i);
            bufferbuilder.vertex(matrix4f, f1, f4, 0.0F).texture(-f, var4 + f).color(l);
            bufferbuilder.vertex(matrix4f, f3, f4, 0.0F).texture(var3 + f, var4 + f).color(k);
            bufferbuilder.vertex(matrix4f, f3, f2, 0.0F).texture(var3 + f, -f).color(j);
            GuiPrimitives.add(var0, kawaseblur, var15 ? BlendMode.ADDITIVE : BlendMode.NORMAL, bufferbuilder);
        }
    }
}
