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
    private static final float[] LAB = new float[4];

    private HudDraw() {
    }

    public static void fill(DrawContext context, float x, float y, float width, float height, Corners corners, int color1, int color2, int color3, int color4, float alpha) {
        drawShape(context, x, y, width, height, corners, 0, 0.0F, Shadow.NONE, null, color1, color2, color3, color4, alpha, false);
    }

    public static void fill(DrawContext context, float x, float y, float width, float height, Corners corners, Gradient gradient, float alpha) {
        drawShape(context, x, y, width, height, corners, 0, 0.0F, Shadow.NONE, gradient, 0, 0, 0, 0, alpha, false);
    }

    public static void shadow(DrawContext context, float x, float y, float width, float height, Corners corners, Shadow shadow, float alpha) {
        int color = shadow.getColor();
        drawShape(context, x, y, width, height, corners, 2, 0.0F, shadow, null, color, color, color, color, alpha, false);
    }

    public static void fillOutside(
        DrawContext penalizedPathLength, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, Corners corners, int color, float alpha
    ) {
        KawaseBlur surface = HudPipelines.surface();
        if (!(var7 <= 0.0F) && !(var8 <= 0.0F) && !(alpha <= 0.001F)) {
            corners.writeRadii(FLOAT_VALUES, 0);
            corners.writeShapes(LAB, 0);
            surface.safeGetUniform("Size").setter(var7, var8);
            surface.safeGetUniform("Radius").setter(FLOAT_VALUES[0], FLOAT_VALUES[1], FLOAT_VALUES[2], FLOAT_VALUES[3]);
            surface.safeGetUniform("Corner").setter(LAB[0], LAB[1], LAB[2], LAB[3]);
            surface.safeGetUniform("Mode").setter(4);
            surface.safeGetUniform("PaintType").setter(4);
            int i = HudColors.fade(color, alpha);
            Matrix4f matrix = GuiPrimitives.pose(penalizedPathLength);
            float f = var1 + var3;
            float f1 = var2 + var4;
            BufferBuilder bufferBuilder = GuiPrimitives.beginPhase(surface);
            bufferBuilder.vertex(matrix, var1, var2, 0.0F).texture(var1 - var5, var2 - var6).color(i);
            bufferBuilder.vertex(matrix, var1, f1, 0.0F).texture(var1 - var5, f1 - var6).color(i);
            bufferBuilder.vertex(matrix, f, f1, 0.0F).texture(f - var5, f1 - var6).color(i);
            bufferBuilder.vertex(matrix, f, var2, 0.0F).texture(f - var5, var2 - var6).color(i);
            GuiPrimitives.add(penalizedPathLength, surface, BlendMode.NORMAL, bufferBuilder);
        }
    }

    public static void innerShadow(DrawContext context, float x, float y, float width, float height, Corners corners, Shadow none, float alpha) {
        int color = none.getColor();
        drawShape(context, x, y, width, height, corners, 3, 0.0F, none, null, color, color, color, color, alpha, false);
    }

    public static void border(DrawContext context, float x, float y, float width, float height, Corners corners, float thickness, int color, float alpha) {
        drawShape(context, x, y, width, height, corners, 1, thickness, Shadow.NONE, null, color, color, color, color, alpha, false);
    }

    public static void border(DrawContext context, float x, float y, float width, float height, Corners corners, float thickness, Gradient color, float alpha) {
        drawShape(context, x, y, width, height, corners, 1, thickness, Shadow.NONE, color, 0, 0, 0, 0, alpha, false);
    }

    public static void glow(DrawContext context, float x, float y, float width, float height, Corners corners, Shadow none, float alpha) {
        int color = none.getColor();
        drawShape(context, x, y, width, height, corners, 2, 0.0F, none, null, color, color, color, color, alpha, true);
    }

    private static void drawShape(
        DrawContext context,
        float x,
        float y,
        float width,
        float height,
        Corners corners,
        int stopCount,
        float thickness,
        Shadow none,
        Gradient tint,
        int color,
        int color2,
        int color3,
        int color4,
        float alpha,
        boolean var15
    ) {
        KawaseBlur surface = HudPipelines.surface();
        if (!(width <= 0.0F) && !(height <= 0.0F) && !(alpha <= 0.001F)) {
            float f = 1.0F;
            if (stopCount == 2) {
                f += none.blur() * 3.0F + Math.max(0.0F, none.getSpread()) + Math.max(Math.abs(none.x()), Math.abs(none.y()));
            }

            corners.writeRadii(FLOAT_VALUES, 0);
            corners.writeShapes(LAB, 0);
            surface.safeGetUniform("Size").setter(width, height);
            surface.safeGetUniform("Radius").setter(FLOAT_VALUES[0], FLOAT_VALUES[1], FLOAT_VALUES[2], FLOAT_VALUES[3]);
            surface.safeGetUniform("Corner").setter(LAB[0], LAB[1], LAB[2], LAB[3]);
            surface.safeGetUniform("Mode").setter(stopCount);
            surface.safeGetUniform("Thickness").setter(thickness);
            surface.safeGetUniform("Blur").setter(none.blur());
            surface.safeGetUniform("Spread").setter(none.getSpread());
            surface.safeGetUniform("Offset").setter(none.x(), none.y());
            int i;
            int j;
            int k;
            int l;
            if (tint != null) {
                UniformUpload.upload(surface, "Paint", tint);
                i = j = k = l = HudColors.fade(-1, alpha);
            } else {
                surface.safeGetUniform("PaintType").setter(4);
                i = HudColors.fade(color, alpha);
                j = HudColors.fade(color2, alpha);
                k = HudColors.fade(color3, alpha);
                l = HudColors.fade(color4, alpha);
            }

            float f1 = x - f;
            float f2 = y - f;
            float f3 = x + width + f;
            float f4 = y + height + f;
            Matrix4f matrix = GuiPrimitives.pose(context);
            BufferBuilder bufferBuilder = GuiPrimitives.beginPhase(surface);
            bufferBuilder.vertex(matrix, f1, f2, 0.0F).texture(-f, -f).color(i);
            bufferBuilder.vertex(matrix, f1, f4, 0.0F).texture(-f, height + f).color(l);
            bufferBuilder.vertex(matrix, f3, f4, 0.0F).texture(width + f, height + f).color(k);
            bufferBuilder.vertex(matrix, f3, f2, 0.0F).texture(width + f, -f).color(j);
            GuiPrimitives.add(context, surface, var15 ? BlendMode.ADDITIVE : BlendMode.NORMAL, bufferBuilder);
        }
    }
}
