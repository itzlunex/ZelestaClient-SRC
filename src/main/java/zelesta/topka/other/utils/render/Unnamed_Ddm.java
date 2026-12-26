package zelesta.topka.other.utils.render;

import java.awt.Color;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.joml.Matrix4f;
import zelesta.engine.Client;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public final class Unnamed_Ddm implements IMinecraft {
    private Unnamed_Ddm() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_eb {
        private Inner_eb() {
            throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
        }

        public static void glass(
            float panelX, float panelY, float scaledWidth, float scaledHeight, float alpha, float var5, int rectColor, float var7, float var8, float var9, float var10
        ) {
            Draw.blur(panelX, panelY, scaledWidth, scaledHeight, alpha, var5, rectColor);
        }

        public static void glass(float panelX, float panelY, float scaledWidth, float scaledHeight, float alpha, float var5, float var6, float var7) {
            Draw.blur(panelX, panelY, scaledWidth, scaledHeight, alpha, var5, 0);
        }

        public static void glass(
            float var0,
            float var1,
            float var2,
            float var3,
            float var4,
            float var5,
            float var6,
            float var7,
            float var8,
            int rectColor,
            float var10,
            float var11,
            float var12,
            float var13
        ) {
            Draw.glass(var0, var1, var2, var3, var4, var5, var6, var7, var8, rectColor);
        }

        public static void blur(float panelX, float panelY, float scaledWidth, float scaledHeight, float alpha, float var5, float var6, float var7, float var8, int rectColor) {
            Draw.blur(panelX, panelY, scaledWidth, scaledHeight, alpha, var5, var6, var7, var8, rectColor);
        }

        public static void blur(float x, float y, float w, float contentHeight, float alpha, float var5, int rectColor) {
            Draw.blur(x, y, w, contentHeight, alpha, var5, rectColor);
        }

        public static void blur(float panelX, float panelY, float scaledWidth, float scaledHeight, float alpha, int rectColor) {
            Draw.blur(panelX, panelY, scaledWidth, scaledHeight, alpha, rectColor);
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_et {
        private Inner_et() {
            throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
        }

        public static void icon(Identifier texture, float x, float y, float width, float radius, int color) {
            if (MinecraftClient.getInstance().getResourceManager().getResource(texture).isPresent()) {
                texture(texture, x, y, width, width, 1.0F, radius, color);
            } else {
                float f = width * 0.3F;
                Unnamed_Ddm.Inner_fn.rect(x + f, y + f, width - f * 2.0F, width - f * 2.0F, color, radius * 0.5F);
            }
        }

        public static void drawTexture(
            DrawContext context,
            Identifier texture,
            float x,
            float y,
            float width,
            float height,
            float var6,
            float var7,
            float var8,
            float var9,
            float var10,
            float var11,
            int color
        ) {
            drawTexture(context, texture, x, y, width, height, var6, var7, var8, var9, var10, var11, color, 0.0F);
        }

        public static void drawTexture(
            DrawContext context,
            Identifier texture,
            float x,
            float y,
            float width,
            float height,
            float var6,
            float var7,
            float var8,
            float var9,
            float var10,
            float var11,
            int color,
            float radius
        ) {
            float u1 = var6 / var10;
            float v1 = var7 / var11;
            float u2 = (var6 + var8) / var10;
            float v2 = (var7 + var9) / var11;
            Draw.texture(texture, x, y, width, height, u1, v1, u2, v2, color, 1.0F, radius);
        }

        public static void texture(Identifier texture, float x, float y, float width, float height, int color) {
            Draw.texture(texture, x, y, width, height, 0.0F, 0.0F, 1.0F, 1.0F, color, 1.0F, 0.0F);
        }

        public static void texture(
            Identifier texture, float x, float y, float width, float height, float u1, float v1, float u2, float v2, int color, float alpha, float radius
        ) {
            Draw.texture(texture, x, y, width, height, u1, v1, u2, v2, color, alpha, radius);
        }

        public static void texture(Identifier texture, float x, float y, float width, float height, float alpha, int color) {
            Draw.texture(texture, x, y, width, height, 0.0F, 0.0F, 1.0F, 1.0F, color, alpha, 0.0F);
        }

        public static void texture(Identifier texture, float x, float y, float width, float height, float alpha, float radius, int color) {
            Draw.texture(texture, x, y, width, height, 0.0F, 0.0F, 1.0F, 1.0F, color, alpha, radius);
        }

        public static void texture(Identifier texture, float x, float y, float width, float height, float u1, float v1, float u2, float v2, int color) {
            Draw.texture(texture, x, y, width, height, u1, v1, u2, v2, color, 1.0F, 0.0F);
        }

        public static void texture(
            Identifier texture, float x, float y, float width, float height, float u1, float v1, float u2, float v2, int color, float radius
        ) {
            Draw.texture(texture, x, y, width, height, u1, v1, u2, v2, color, 1.0F, radius);
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_fn {
        public static void rect(float x, float y, float width, float height, int color, float radiusTopLeft, float radiusTopRight, float radiusBottomRight, float radiusBottomLeft) {
            Draw.rect(x, y, width, height, color, radiusTopLeft, radiusTopRight, radiusBottomRight, radiusBottomLeft);
        }

        public static void rect(float x, float y, float halfFramebufferWidth, float halfFramebufferHeight, int color) {
            Draw.rect(x, y, halfFramebufferWidth, halfFramebufferHeight, color);
        }

        public static void rect(float x, float y, float w, float height, int color, float var5) {
            Draw.rect(x, y, w, height, color, var5);
        }

        public static void outline(float x, float y, float width, float height, float thickness, int color) {
            Draw.outline(x, y, width, height, thickness, color);
        }

        public static void outline(float var0, float var1, float var2, float var3, float var4, int var5, float var6, float var7, float var8, float var9) {
            Draw.outline(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9);
        }

        public static void outline(float x, float y, float w, float height, float thickness, int color, float radius) {
            Draw.outline(x, y, w, height, thickness, color, radius);
        }

        private Inner_fn() {
            throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
        }

        public static void clientRect(float x, float y, float width, float height, float alpha, float radius) {
            int color = ColorUtil.getColor(255, alpha);
            gradientRect(
                x,
                y,
                width,
                height,
                new int[]{
                    new Color(24, 25, 31, ColorUtil.alpha(color)).getRGB(),
                    new Color(30, 32, 37, ColorUtil.alpha(color)).getRGB(),
                    new Color(14, 15, 21, ColorUtil.alpha(color)).getRGB(),
                    new Color(13, 14, 20, ColorUtil.alpha(color)).getRGB()
                },
                radius
            );
        }

        public static void gradientRect(float x, float y, float halfFramebufferWidth, float halfFramebufferHeight, int[] colors, float radius) {
            Draw.gradientRect(x, y, halfFramebufferWidth, halfFramebufferHeight, colors, radius);
        }

        public static void gradientRect(float x, float y, float width, float height, int[] colors, float radius, float radius2, float radius3, float radius4) {
            Draw.gradientRect(x, y, width, height, colors, radius, radius2, radius3, radius4);
        }

        public static void glassOutline(
            float x, float y, float width, float var3, float var4, float halfWidth, float halfWidth2, float halfWidth3, float halfWidth4, float var9, float progress
        ) {
            Draw.glassOutline(x, y, width, var3, var4, halfWidth, halfWidth2, halfWidth3, halfWidth4, var9, progress);
        }

        public static void glassOutline(float x, float y, float width, float var3, float var4, float halfWidth, float var6, float progress) {
            Draw.glassOutline(x, y, width, var3, var4, halfWidth, var6, progress);
        }

        public static void roundedCircleProgress(DrawContext context, float var1, float var2, float var3, float var4, float var5, int var6, int from, int to) {
            var5 = Math.max(0.0F, Math.min(1.0F, var5));
            if (!(var3 <= 0.0F) && !(var4 <= 0.0F)) {
                Render2D render2D = Client.get().render2D();
                render2D.flushAll();
                render2D.getCircleProgressPipeline().draw(var1, var2, var3, var4, 1.0F, var6);
                if (var5 > 0.0F) {
                    render2D.getCircleProgressPipeline().draw(var1, var2, var3, var4, var5, ColorUtil.overCol(from, to, 0.65F));
                }

                render2D.getCircleProgressPipeline().flush();
            }
        }

        public static void glow(float x, float y, float w, float var3, int color, float var5, float var6, float var7) {
        }

        public static void glow(
            float var0, float var1, float var2, float var3, int var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11
        ) {
        }

        public static void glow(float var0, float var1, float var2, float var3, int var4, float var5, float var6, float var7, float var8) {
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_fo {
        public static final Matrix4f lastProjMat = new Matrix4f();
        public static final Matrix4f lastModMat = new Matrix4f();
        public static final Matrix4f lastWorldSpaceMatrix = new Matrix4f();

        private Inner_fo() {
            throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_oo {
        private Inner_oo() {
            throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
        }
    }
}
