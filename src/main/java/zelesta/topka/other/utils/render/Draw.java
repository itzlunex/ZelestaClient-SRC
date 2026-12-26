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

    public static void circle(float var0, float var1, float var2, int var3) {
        float f = UiScale.get();
        priv_rrj().getRectPipeline().drawRect((var0 - var2) * f, (var1 - var2) * f, var2 * 2.0F * f, var2 * 2.0F * f, var3, var2 * f);
    }

    public static void rect(float var0, float var1, float var2, float var3, int var4, float var5, float var6, float var7, float var8) {
        int[] aint = ColorUtil.solid(var4);
        float f = UiScale.get();
        float[] afloat = UiScale.of(var5, var6, var7, var8);
        priv_rrj().getRectPipeline().drawRect(var0 * f, var1 * f, var2 * f, var3 * f, aint, afloat);
    }

    public static void rect(float var0, float var1, float var2, float var3, int var4) {
        rect(var0, var1, var2, var3, var4, 0.0F);
    }

    public static void rect(float var0, float var1, float var2, float var3, int var4, float var5) {
        float f = UiScale.get();
        priv_rrj().getRectPipeline().drawRect(var0 * f, var1 * f, var2 * f, var3 * f, var4, var5 * f);
    }

    public static void tintGlass(float var0, float var1, float var2, float var3, float var4, int var5, float var6) {
        float f = (float)(var5 >> 24 & 0xFF) / 255.0F;
        float f1 = (float)(var5 >> 16 & 0xFF) / 255.0F;
        float f2 = (float)(var5 >> 8 & 0xFF) / 255.0F;
        float f3 = (float)(var5 & 0xFF) / 255.0F;
        float f4 = UiScale.get();
        GlassBlurRenderer.requestOverlayGlass(var0 * f4, var1 * f4, var2 * f4, var3 * f4, var4 * f4, 32.0F * f4, var6, 26.0F * f4, f1, f2, f3, f);
        GlassBlurRenderer.flush();
    }

    public static void outline(float var0, float var1, float var2, float var3, float var4, int[] var5, float var6) {
        if (!(var4 <= 0.0F)) {
            float f = UiScale.get();
            float f1 = var4 * f;
            float f2 = var6 * f;
            priv_rrj()
                .getOutlinePipeline()
                .drawOutline(var0 * f, var1 * f, var2 * f, var3 * f, var5, new float[]{f1, f1, f1, f1, f1, f1, f1, f1}, new float[]{f2, f2, f2, f2}, 1.0F);
        }
    }

    public static void outline(float var0, float var1, float var2, float var3, float var4, int var5, float var6, float var7, float var8, float var9) {
        if ((var5 & 0xFF000000) != 0 && !(var4 <= 0.0F)) {
            float f = UiScale.get();
            int[] aint = ColorUtil.solid8(var5);
            float f1 = var4 * f;
            float[] afloat = new float[]{f1, f1, f1, f1, f1, f1, f1, f1};
            float[] afloat1 = UiScale.of(var6, var7, var8, var9);
            priv_rrj().getOutlinePipeline().drawOutline(var0 * f, var1 * f, var2 * f, var3 * f, aint, afloat, afloat1, 1.0F);
        }
    }

    public static void outline(float var0, float var1, float var2, float var3, float var4, int var5, float var6) {
        if ((var5 & 0xFF000000) != 0 && !(var4 <= 0.0F)) {
            float f = UiScale.get();
            priv_rrj().getOutlinePipeline().drawOutline(var0 * f, var1 * f, var2 * f, var3 * f, var4 * f, var5, var6 * f, 1.0F);
        }
    }

    public static void outline(float var0, float var1, float var2, float var3, float var4, int var5) {
        if ((var5 & 0xFF000000) != 0 && !(var4 <= 0.0F)) {
            outline(var0, var1, var2, var3, var4, var5, 0.0F);
        }
    }

    private static Render2D priv_rrj() {
        return Client.get().render2D();
    }

    public static void gradientLR(float var0, float var1, float var2, float var3, int var4, int var5) {
        gradientLR(var0, var1, var2, var3, var4, var5, 0.0F);
    }

    public static void gradientLR(float var0, float var1, float var2, float var3, int var4, int var5, float var6) {
        int[] aint = new int[]{var4, var5, var5, var4};
        gradientRect(var0, var1, var2, var3, aint, var6);
    }

    private static int priv_zrj(float var0) {
        return ColorUtil.getColor(255, Math.min(var0, 1.0F));
    }

    private Draw() {
    }

    public static void flush() {
        priv_rrj().flushAll();
    }

    public static void progress(float var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7, int var8) {
        float f = UiScale.get();
        priv_rrj().getRoundedProgressPipeline().draw(var0 * f, var1 * f, var2 * f, var3 * f, var4 * f, var5 * f, var6, var7, var8);
    }

    public static void gradientRect(float var0, float var1, float var2, float var3, int[] var4, float var5) {
        gradientRect(var0, var1, var2, var3, var4, var5, var5, var5, var5);
    }

    public static void gradientRect(float var0, float var1, float var2, float var3, int[] var4, float var5, float var6, float var7, float var8) {
        float f = UiScale.get();
        float[] afloat = UiScale.of(var5, var6, var7, var8);
        priv_rrj().getRectPipeline().drawRect(var0 * f, var1 * f, var2 * f, var3 * f, var4, afloat);
    }

    public static void roundedWidget(float var0, float var1, float var2, float var3, float var4, int var5, int var6) {
        float f = UiScale.get();
        priv_rrj().getRoundedWidgetPipeline().draw(var0 * f, var1 * f, var2 * f, var3 * f, var4 * f, var5, var6);
    }

    public static void glassOutline(
        float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10
    ) {
        if (GlassUi.hasGlassOutline()) {
            float f = Math.max(0.0F, var9);
            float f1 = Math.max(0.0F, var10);
            int[] aint = new int[]{
                priv_zrj(f * 0.42F),
                priv_zrj(f * (0.55F + f1 * 0.3F)),
                priv_zrj(f * (0.28F + f1 * 0.1F)),
                priv_zrj(f * 0.24F),
                priv_zrj(f * (0.34F + f1 * 0.16F)),
                priv_zrj(f * (0.48F + f1 * 0.24F)),
                priv_zrj(f * 0.3F),
                priv_zrj(f * (0.62F + f1 * 0.38F))
            };
            float f2 = UiScale.get();
            float f3 = var4 * f2;
            float[] afloat = new float[]{f3, f3 + f1 * 0.18F * f2, f3 * 0.86F, f3 * 0.78F, f3 * 0.9F, f3 + f1 * 0.16F * f2, f3 * 0.84F, f3 + f1 * 0.24F * f2};
            float[] afloat1 = UiScale.of(var5, var6, var7, var8);
            priv_rrj().getOutlinePipeline().drawOutline(var0 * f2, var1 * f2, var2 * f2, var3 * f2, aint, afloat, afloat1, 1.35F);
        }
    }

    public static void glassOutline(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        glassOutline(var0, var1, var2, var3, var4, var5, var5, var5, var5, var6, var7);
    }

    public static void liquidGlass(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8, float var9) {
        float f = Math.min(var4, Math.min(var5, Math.min(var6, var7)));
        tintGlass(var0, var1, var2, var3, f, var8, var9);
    }

    public static void liquidGlass(float var0, float var1, float var2, float var3, float var4, int var5, float var6) {
        tintGlass(var0, var1, var2, var3, var4, var5, var6);
    }

    public static void glass(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        Render2D.glass(var0, var1, var2, var3, var4, var5, var6, var7, var8);
    }

    public static void glass(
        float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11
    ) {
        Render2D.glass(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11);
    }

    public static void glass(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9) {
        float f = UiScale.get();
        float[] afloat = UiScale.of(var5, var6, var7, var8);
        priv_rrj().getBlurPipeline().drawGlassBlur(var0 * f, var1 * f, var2 * f, var3 * f, var4, afloat, var9, 125.0F * f, 75.0F * f, 0.0F, 0.0F);
    }

    public static void gradient(float var0, float var1, float var2, float var3, int var4, int var5, int var6, int var7) {
        int[] aint = new int[]{var4, var5, var6, var7};
        gradientRect(var0, var1, var2, var3, aint, 0.0F);
    }

    public static void texture(
        Identifier var0,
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
        FilterMode var12
    ) {
        texture(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, false);
    }

    public static void texture(Identifier var0, float var1, float var2, float var3, float var4, int var5) {
        texture(var0, var1, var2, var3, var4, 0.0F, 0.0F, 1.0F, 1.0F, var5, 1.0F, 0.0F);
    }

    public static void texture(Identifier var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7, boolean var8) {
        texture(var0, var1, var2, var3, var4, 0.0F, 0.0F, 1.0F, 1.0F, var7, var5, var6, FilterMode.LINEAR, var8);
    }

    public static void texture(
        Identifier var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9, float var10, float var11
    ) {
        texture(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, FilterMode.LINEAR, false);
    }

    public static void texture(
        Identifier var0,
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
        FilterMode var12,
        boolean var13
    ) {
        int[] aint = new int[]{var9, var9, var9, var9};
        float f = UiScale.get();
        float[] afloat = new float[]{var11 * f, var11 * f, var11 * f, var11 * f};
        priv_rrj()
            .getTexturePipeline()
            .drawTexture(var0, var1 * f, var2 * f, var3 * f, var4 * f, var5, var6, var7, var8, aint, afloat, var10, 0.0F, var12, var13);
    }

    public static void texture(Identifier var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7) {
        texture(var0, var1, var2, var3, var4, 0.0F, 0.0F, 1.0F, 1.0F, var7, var5, var6);
    }

    public static void blur(float var0, float var1, float var2, float var3, float var4, int var5) {
        blur(var0, var1, var2, var3, var4, 0.0F, 0.0F, 0.0F, 0.0F, var5);
    }

    public static void blur(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9) {
        float f = UiScale.get();
        float[] afloat = UiScale.of(var5, var6, var7, var8);
        BlurPipeline blurpipeline = priv_rrj().getBlurPipeline();
        if (GlassTheme.getDistortion()) {
            blurpipeline.drawGlassBlur(var0 * f, var1 * f, var2 * f, var3 * f, var4, afloat, var9, 125.0F * f, 75.0F * f, 0.0F, 0.0F);
        } else {
            blurpipeline.drawBlur(var0 * f, var1 * f, var2 * f, var3 * f, var4, afloat, var9);
        }
    }

    public static void blur(float var0, float var1, float var2, float var3, float var4, float var5, int var6) {
        blur(var0, var1, var2, var3, var4, var5, var5, var5, var5, var6);
    }

    public static void glow(float var0, float var1, float var2, float var3, int var4, float var5, float var6, float var7, float var8) {
        float f = UiScale.get();
        priv_rrj().getRectPipeline().drawGlow(var0 * f, var1 * f, var2 * f, var3 * f, var4, var5 * f, var6 * f, var7, var8);
    }

    public static void glow(
        float var0, float var1, float var2, float var3, int var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11
    ) {
        float f = UiScale.get();
        float[] afloat = UiScale.of(var5, var6, var7, var8);
        priv_rrj().getRectPipeline().drawGlow(var0 * f, var1 * f, var2 * f, var3 * f, var4, afloat, var9 * f, var10, var11);
    }

    public static void glow(float var0, float var1, float var2, float var3, int var4, float var5, float var6, float var7) {
        glow(var0, var1, var2, var3, var4, var5, var6, var7, 1.0F);
    }
}
