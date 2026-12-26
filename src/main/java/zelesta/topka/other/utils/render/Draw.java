package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.textures.FilterMode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import zelesta.engine.Client;
import zelesta.topka.other.screen.GlassUi;
import zelesta.topka.other.theme.GlassTheme;

@Environment(EnvType.CLIENT)
public final class Draw {
    private static final float FLOAT_VALUE = 125.0F;
    private static final float FLOAT_VALUE_2 = 75.0F;

    public static void circle(float centerX, float centerY, float radius, int color) {
        float f = UiScale.get();
        renderer().getRectPipeline().drawRect((centerX - radius) * f, (centerY - radius) * f, radius * 2.0F * f, radius * 2.0F * f, color, radius * f);
    }

    public static void rect(float x, float y, float width, float height, int color, float radiusTopLeft, float radiusTopRight, float radiusBottomRight, float radiusBottomLeft) {
        int[] colors = ColorUtil.solid(color);
        float f = UiScale.get();
        float[] afloat = UiScale.of(radiusTopLeft, radiusTopRight, radiusBottomRight, radiusBottomLeft);
        renderer().getRectPipeline().drawRect(x * f, y * f, width * f, height * f, colors, afloat);
    }

    public static void rect(float x, float y, float width, float height, int color) {
        rect(x, y, width, height, color, 0.0F);
    }

    public static void rect(float x, float y, float width, float height, int color, float radius) {
        float f = UiScale.get();
        renderer().getRectPipeline().drawRect(x * f, y * f, width * f, height * f, color, radius * f);
    }

    public static void tintGlass(float var0, float var1, float var2, float var3, float var4, int var5, float alpha) {
        float tintAlpha = (float)(var5 >> 24 & 0xFF) / 255.0F;
        float red = (float)(var5 >> 16 & 0xFF) / 255.0F;
        float green = (float)(var5 >> 8 & 0xFF) / 255.0F;
        float blue = (float)(var5 & 0xFF) / 255.0F;
        float f4 = UiScale.get();
        GlassBlurRenderer.requestOverlayGlass(var0 * f4, var1 * f4, var2 * f4, var3 * f4, var4 * f4, 32.0F * f4, alpha, 26.0F * f4, red, green, blue, tintAlpha);
        GlassBlurRenderer.flush();
    }

    public static void outline(float x, float y, float width, float height, float thickness, int[] color, float radius) {
        if (!(thickness <= 0.0F)) {
            float f = UiScale.get();
            float f1 = thickness * f;
            float f2 = radius * f;
            renderer()
                .getOutlinePipeline()
                .drawOutline(x * f, y * f, width * f, height * f, color, new float[]{f1, f1, f1, f1, f1, f1, f1, f1}, new float[]{f2, f2, f2, f2}, 1.0F);
        }
    }

    public static void outline(float var0, float var1, float var2, float var3, float var4, int var5, float var6, float var7, float var8, float var9) {
        if ((var5 & 0xFF000000) != 0 && !(var4 <= 0.0F)) {
            float f = UiScale.get();
            int[] color = ColorUtil.solid8(var5);
            float f1 = var4 * f;
            float[] afloat = new float[]{f1, f1, f1, f1, f1, f1, f1, f1};
            float[] afloat1 = UiScale.of(var6, var7, var8, var9);
            renderer().getOutlinePipeline().drawOutline(var0 * f, var1 * f, var2 * f, var3 * f, color, afloat, afloat1, 1.0F);
        }
    }

    public static void outline(float x, float y, float width, float height, float thickness, int color, float radius) {
        if ((color & 0xFF000000) != 0 && !(thickness <= 0.0F)) {
            float f = UiScale.get();
            renderer().getOutlinePipeline().drawOutline(x * f, y * f, width * f, height * f, thickness * f, color, radius * f, 1.0F);
        }
    }

    public static void outline(float x, float y, float width, float height, float thickness, int color) {
        if ((color & 0xFF000000) != 0 && !(thickness <= 0.0F)) {
            outline(x, y, width, height, thickness, color, 0.0F);
        }
    }

    private static Render2D renderer() {
        return Client.get().render2D();
    }

    public static void gradientLR(float x, float y, float width, float height, int colorLeft, int colorRight) {
        gradientLR(x, y, width, height, colorLeft, colorRight, 0.0F);
    }

    public static void gradientLR(float x, float y, float width, float height, int colorLeft, int colorRight, float radius) {
        int[] colors = new int[]{colorLeft, colorRight, colorRight, colorLeft};
        gradientRect(x, y, width, height, colors, radius);
    }

    private static int whiteWithAlpha(float var0) {
        return ColorUtil.getColor(255, Math.min(var0, 1.0F));
    }

    private Draw() {
    }

    public static void flush() {
        renderer().flushAll();
    }

    public static void progress(float var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7, int var8) {
        float f = UiScale.get();
        renderer().getRoundedProgressPipeline().draw(var0 * f, var1 * f, var2 * f, var3 * f, var4 * f, var5 * f, var6, var7, var8);
    }

    public static void gradientRect(float x, float y, float width, float height, int[] colors, float radius) {
        gradientRect(x, y, width, height, colors, radius, radius, radius, radius);
    }

    public static void gradientRect(float x, float y, float width, float height, int[] colors, float radius, float radius2, float radius3, float radius4) {
        float f = UiScale.get();
        float[] afloat = UiScale.of(radius, radius2, radius3, radius4);
        renderer().getRectPipeline().drawRect(x * f, y * f, width * f, height * f, colors, afloat);
    }

    public static void roundedWidget(float x, float y, float width, float height, float radius, int var5, int var6) {
        float f = UiScale.get();
        renderer().getRoundedWidgetPipeline().draw(x * f, y * f, width * f, height * f, radius * f, var5, var6);
    }

    public static void glassOutline(
        float x, float y, float width, float var3, float var4, float halfWidth, float halfWidth2, float halfWidth3, float halfWidth4, float var9, float progress
    ) {
        if (GlassUi.hasGlassOutline()) {
            float f = Math.max(0.0F, var9);
            float progress2 = Math.max(0.0F, progress);
            int[] color = new int[]{
                whiteWithAlpha(f * 0.42F),
                whiteWithAlpha(f * (0.55F + progress2 * 0.3F)),
                whiteWithAlpha(f * (0.28F + progress2 * 0.1F)),
                whiteWithAlpha(f * 0.24F),
                whiteWithAlpha(f * (0.34F + progress2 * 0.16F)),
                whiteWithAlpha(f * (0.48F + progress2 * 0.24F)),
                whiteWithAlpha(f * 0.3F),
                whiteWithAlpha(f * (0.62F + progress2 * 0.38F))
            };
            float f2 = UiScale.get();
            float f3 = var4 * f2;
            float[] afloat = new float[]{f3, f3 + progress2 * 0.18F * f2, f3 * 0.86F, f3 * 0.78F, f3 * 0.9F, f3 + progress2 * 0.16F * f2, f3 * 0.84F, f3 + progress2 * 0.24F * f2};
            float[] afloat1 = UiScale.of(halfWidth, halfWidth2, halfWidth3, halfWidth4);
            renderer().getOutlinePipeline().drawOutline(x * f2, y * f2, width * f2, var3 * f2, color, afloat, afloat1, 1.35F);
        }
    }

    public static void glassOutline(float x, float y, float width, float var3, float var4, float halfWidth, float var6, float progress) {
        glassOutline(x, y, width, var3, var4, halfWidth, halfWidth, halfWidth, halfWidth, var6, progress);
    }

    public static void liquidGlass(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8, float alpha) {
        float f = Math.min(var4, Math.min(var5, Math.min(var6, var7)));
        tintGlass(var0, var1, var2, var3, f, var8, alpha);
    }

    public static void liquidGlass(float var0, float var1, float var2, float var3, float var4, int var5, float alpha) {
        tintGlass(var0, var1, var2, var3, var4, var5, alpha);
    }

    public static void glass(float x, float var1, float var2, float var3, float var4, float var5, float alpha, float var7, float tintAlpha) {
        Render2D.glass(x, var1, var2, var3, var4, var5, alpha, var7, tintAlpha);
    }

    public static void glass(
        float lastX, float var1, float var2, float var3, float var4, float var5, float alpha, float var7, float red, float green, float blue, float tintAlpha
    ) {
        Render2D.glass(lastX, var1, var2, var3, var4, var5, alpha, var7, red, green, blue, tintAlpha);
    }

    public static void glass(float var0, float var1, float var2, float var3, float alpha, float var5, float var6, float var7, float var8, int rectColor) {
        float f = UiScale.get();
        float[] afloat = UiScale.of(var5, var6, var7, var8);
        renderer().getBlurPipeline().drawGlassBlur(var0 * f, var1 * f, var2 * f, var3 * f, alpha, afloat, rectColor, 125.0F * f, 75.0F * f, 0.0F, 0.0F);
    }

    public static void gradient(float x, float y, float width, float height, int var4, int var5, int var6, int var7) {
        int[] colors = new int[]{var4, var5, var6, var7};
        gradientRect(x, y, width, height, colors, 0.0F);
    }

    public static void texture(
        Identifier playerSkin,
        float x,
        float y,
        float width,
        float width2,
        float u1,
        float v1,
        float u2,
        float v2,
        int color,
        float alpha,
        float radius,
        FilterMode nearest
    ) {
        texture(playerSkin, x, y, width, width2, u1, v1, u2, v2, color, alpha, radius, nearest, false);
    }

    public static void texture(Identifier texture, float x, float y, float width, float height, int color) {
        texture(texture, x, y, width, height, 0.0F, 0.0F, 1.0F, 1.0F, color, 1.0F, 0.0F);
    }

    public static void texture(Identifier avatarTexture, float x, float y, float width, float width2, float alpha, float radius, int color, boolean var8) {
        texture(avatarTexture, x, y, width, width2, 0.0F, 0.0F, 1.0F, 1.0F, color, alpha, radius, FilterMode.LINEAR, var8);
    }

    public static void texture(
        Identifier texture, float x, float y, float width, float height, float u1, float v1, float u2, float v2, int color, float alpha, float radius
    ) {
        texture(texture, x, y, width, height, u1, v1, u2, v2, color, alpha, radius, FilterMode.LINEAR, false);
    }

    public static void texture(
        Identifier id,
        float x,
        float y,
        float width,
        float width2,
        float u1,
        float v1,
        float u2,
        float v2,
        int color,
        float alpha,
        float radius,
        FilterMode linear,
        boolean var13
    ) {
        int[] aint = new int[]{color, color, color, color};
        float f = UiScale.get();
        float[] afloat = new float[]{radius * f, radius * f, radius * f, radius * f};
        renderer()
            .getTexturePipeline()
            .drawTexture(id, x * f, y * f, width * f, width2 * f, u1, v1, u2, v2, aint, afloat, alpha, 0.0F, linear, var13);
    }

    public static void texture(Identifier textureId, float x, float y, float width, float height, float alpha, float radius, int color) {
        texture(textureId, x, y, width, height, 0.0F, 0.0F, 1.0F, 1.0F, color, alpha, radius);
    }

    public static void blur(float panelX, float panelY, float scaledWidth, float scaledHeight, float alpha, int rectColor) {
        blur(panelX, panelY, scaledWidth, scaledHeight, alpha, 0.0F, 0.0F, 0.0F, 0.0F, rectColor);
    }

    public static void blur(float panelX, float panelY, float scaledWidth, float scaledHeight, float alpha, float var5, float var6, float var7, float var8, int rectColor) {
        float f = UiScale.get();
        float[] afloat = UiScale.of(var5, var6, var7, var8);
        BlurPipeline blurPipeline = renderer().getBlurPipeline();
        if (GlassTheme.getDistortion()) {
            blurPipeline.drawGlassBlur(panelX * f, panelY * f, scaledWidth * f, scaledHeight * f, alpha, afloat, rectColor, 125.0F * f, 75.0F * f, 0.0F, 0.0F);
        } else {
            blurPipeline.drawBlur(panelX * f, panelY * f, scaledWidth * f, scaledHeight * f, alpha, afloat, rectColor);
        }
    }

    public static void blur(float panelX, float panelY, float panelHeight, float contentHeight, float alpha, float var5, int rectColor) {
        blur(panelX, panelY, panelHeight, contentHeight, alpha, var5, var5, var5, var5, rectColor);
    }

    public static void glow(float x, float y, float width, float width2, int var4, float halfWidth, float var6, float var7, float var8) {
        float f = UiScale.get();
        renderer().getRectPipeline().drawGlow(x * f, y * f, width * f, width2 * f, var4, halfWidth * f, var6 * f, var7, var8);
    }

    public static void glow(
        float var0, float var1, float var2, float var3, int var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11
    ) {
        float f = UiScale.get();
        float[] afloat = UiScale.of(var5, var6, var7, var8);
        renderer().getRectPipeline().drawGlow(var0 * f, var1 * f, var2 * f, var3 * f, var4, afloat, var9 * f, var10, var11);
    }

    public static void glow(float x, float y, float width, float width2, int var4, float halfWidth, float var6, float var7) {
        glow(x, y, width, width2, var4, halfWidth, var6, var7, 1.0F);
    }
}
