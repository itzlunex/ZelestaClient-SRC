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
            float var0, float var1, float var2, float var3, float var4, float var5, int var6, float var7, float var8, float var9, float var10
        ) {
            Draw.blur(var0, var1, var2, var3, var4, var5, var6);
        }

        public static void glass(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7) {
            Draw.blur(var0, var1, var2, var3, var4, var5, 0);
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
            int var9,
            float var10,
            float var11,
            float var12,
            float var13
        ) {
            Draw.glass(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9);
        }

        public static void blur(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9) {
            Draw.blur(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9);
        }

        public static void blur(float var0, float var1, float var2, float var3, float var4, float var5, int var6) {
            Draw.blur(var0, var1, var2, var3, var4, var5, var6);
        }

        public static void blur(float var0, float var1, float var2, float var3, float var4, int var5) {
            Draw.blur(var0, var1, var2, var3, var4, var5);
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_et {
        private Inner_et() {
            throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
        }

        public static void icon(Identifier var0, float var1, float var2, float var3, float var4, int var5) {
            if (MinecraftClient.getInstance().getResourceManager().getResource(var0).isPresent()) {
                texture(var0, var1, var2, var3, var3, 1.0F, var4, var5);
            } else {
                float f = var3 * 0.3F;
                Unnamed_Ddm.Inner_fn.rect(var1 + f, var2 + f, var3 - f * 2.0F, var3 - f * 2.0F, var5, var4 * 0.5F);
            }
        }

        public static void drawTexture(
            DrawContext var0,
            Identifier var1,
            float var2,
            float var3,
            float var4,
            float var5,
            float var6,
            float var7,
            float var8,
            float var9,
            float var10,
            float var11,
            int var12
        ) {
            drawTexture(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, 0.0F);
        }

        public static void drawTexture(
            DrawContext var0,
            Identifier var1,
            float var2,
            float var3,
            float var4,
            float var5,
            float var6,
            float var7,
            float var8,
            float var9,
            float var10,
            float var11,
            int var12,
            float var13
        ) {
            float f = var6 / var10;
            float f1 = var7 / var11;
            float f2 = (var6 + var8) / var10;
            float f3 = (var7 + var9) / var11;
            Draw.texture(var1, var2, var3, var4, var5, f, f1, f2, f3, var12, 1.0F, var13);
        }

        public static void texture(Identifier var0, float var1, float var2, float var3, float var4, int var5) {
            Draw.texture(var0, var1, var2, var3, var4, 0.0F, 0.0F, 1.0F, 1.0F, var5, 1.0F, 0.0F);
        }

        public static void texture(
            Identifier var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9, float var10, float var11
        ) {
            Draw.texture(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11);
        }

        public static void texture(Identifier var0, float var1, float var2, float var3, float var4, float var5, int var6) {
            Draw.texture(var0, var1, var2, var3, var4, 0.0F, 0.0F, 1.0F, 1.0F, var6, var5, 0.0F);
        }

        public static void texture(Identifier var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7) {
            Draw.texture(var0, var1, var2, var3, var4, 0.0F, 0.0F, 1.0F, 1.0F, var7, var5, var6);
        }

        public static void texture(Identifier var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9) {
            Draw.texture(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, 1.0F, 0.0F);
        }

        public static void texture(
            Identifier var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9, float var10
        ) {
            Draw.texture(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, 1.0F, var10);
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_fn {
        public static void rect(float var0, float var1, float var2, float var3, int var4, float var5, float var6, float var7, float var8) {
            Draw.rect(var0, var1, var2, var3, var4, var5, var6, var7, var8);
        }

        public static void rect(float var0, float var1, float var2, float var3, int var4) {
            Draw.rect(var0, var1, var2, var3, var4);
        }

        public static void rect(float var0, float var1, float var2, float var3, int var4, float var5) {
            Draw.rect(var0, var1, var2, var3, var4, var5);
        }

        public static void outline(float var0, float var1, float var2, float var3, float var4, int var5) {
            Draw.outline(var0, var1, var2, var3, var4, var5);
        }

        public static void outline(float var0, float var1, float var2, float var3, float var4, int var5, float var6, float var7, float var8, float var9) {
            Draw.outline(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9);
        }

        public static void outline(float var0, float var1, float var2, float var3, float var4, int var5, float var6) {
            Draw.outline(var0, var1, var2, var3, var4, var5, var6);
        }

        private Inner_fn() {
            throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
        }

        public static void clientRect(float var0, float var1, float var2, float var3, float var4, float var5) {
            int i = ColorUtil.getColor(255, var4);
            gradientRect(
                var0,
                var1,
                var2,
                var3,
                new int[]{
                    new Color(24, 25, 31, ColorUtil.alpha(i)).getRGB(),
                    new Color(30, 32, 37, ColorUtil.alpha(i)).getRGB(),
                    new Color(14, 15, 21, ColorUtil.alpha(i)).getRGB(),
                    new Color(13, 14, 20, ColorUtil.alpha(i)).getRGB()
                },
                var5
            );
        }

        public static void gradientRect(float var0, float var1, float var2, float var3, int[] var4, float var5) {
            Draw.gradientRect(var0, var1, var2, var3, var4, var5);
        }

        public static void gradientRect(float var0, float var1, float var2, float var3, int[] var4, float var5, float var6, float var7, float var8) {
            Draw.gradientRect(var0, var1, var2, var3, var4, var5, var6, var7, var8);
        }

        public static void glassOutline(
            float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10
        ) {
            Draw.glassOutline(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10);
        }

        public static void glassOutline(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7) {
            Draw.glassOutline(var0, var1, var2, var3, var4, var5, var6, var7);
        }

        public static void roundedCircleProgress(DrawContext var0, float var1, float var2, float var3, float var4, float var5, int var6, int var7, int var8) {
            var5 = Math.max(0.0F, Math.min(1.0F, var5));
            if (!(var3 <= 0.0F) && !(var4 <= 0.0F)) {
                Render2D render2d = Client.get().render2D();
                render2d.flushAll();
                render2d.getCircleProgressPipeline().draw(var1, var2, var3, var4, 1.0F, var6);
                if (var5 > 0.0F) {
                    render2d.getCircleProgressPipeline().draw(var1, var2, var3, var4, var5, ColorUtil.overCol(var7, var8, 0.65F));
                }

                render2d.getCircleProgressPipeline().flush();
            }
        }

        public static void glow(float var0, float var1, float var2, float var3, int var4, float var5, float var6, float var7) {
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
