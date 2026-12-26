package zelesta.topka.other.utils.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.gui.DrawContext;
import zelesta.topka.other.utils.render.font.FontRegistry;
import zelesta.topka.other.utils.render.font.FontRenderer;

@Environment(EnvType.CLIENT)
public class Render2D {
    private final FontRenderer fontRenderer;
    private final RectPipeline rectPipeline;
    private final RoundedWidgetPipeline roundedWidgetPipeline;
    private final CircleProgressPipeline circleProgressPipeline;
    private final RoundedProgressPipeline roundedProgressPipeline;
    private final OutlinePipeline outlinePipeline;
    private final TexturePipeline texturePipeline;
    private final BlurPipeline blurPipeline;
    private final LiquidGlassPipeline liquidGlassPipeline;
    private boolean flag = false;
    public static boolean inOverlayMode = false;

    public Render2D() {
        this.fontRenderer = new FontRenderer();
        this.rectPipeline = new RectPipeline();
        this.roundedWidgetPipeline = new RoundedWidgetPipeline();
        this.circleProgressPipeline = new CircleProgressPipeline();
        this.roundedProgressPipeline = new RoundedProgressPipeline();
        this.outlinePipeline = new OutlinePipeline();
        this.texturePipeline = new TexturePipeline();
        this.blurPipeline = new BlurPipeline();
        this.liquidGlassPipeline = new LiquidGlassPipeline();
    }

    public void close() {
        this.rectPipeline.close();
        this.roundedWidgetPipeline.close();
        this.circleProgressPipeline.close();
        this.roundedProgressPipeline.close();
        this.fontRenderer.close();
        this.texturePipeline.close();
        this.blurPipeline.close();
        this.outlinePipeline.close();
        this.liquidGlassPipeline.close();
        BlurredViewCache.close();
        MirageGlassPipeline.close();
        GlassBlurRenderer.shutdown();
        SceneSnapshot.close();
    }

    private void ensureFontsLoaded() {
        if (!this.flag) {
            this.flag = true;
            this.fontRenderer.loadAllFonts(FontRegistry.getRegistry());
        }
    }

    public void flushAll() {
        Batch2D.flushPending();
        this.blurPipeline.flush();
        this.texturePipeline.flush();
        this.rectPipeline.flush();
        this.roundedWidgetPipeline.flush();
        this.circleProgressPipeline.flush();
        this.roundedProgressPipeline.flush();
        this.fontRenderer.flush();
        GlassBlurRenderer.flush();
        MirageGlassPipeline.flush();
    }

    public static void glass(DrawContext context, float lastX, float var2, float var3, float var4, float var5, float var6, float alpha, float var8, float tintAlpha) {
        glass(lastX, var2, var3, var4, var5, var6, alpha, var8, 0.0F, 0.0F, 0.0F, tintAlpha);
    }

    public static void glass(float lastX, float var1, float var2, float var3, float var4, float var5, float alpha, float var7, float tintAlpha) {
        glass(lastX, var1, var2, var3, var4, var5, alpha, var7, 0.0F, 0.0F, 0.0F, tintAlpha);
    }

    public static void glass(
        float x, float var1, float var2, float var3, float halfWidth, float var5, float alpha, float var7, float red, float green, float blue, float tintAlpha
    ) {
        if (!(alpha <= 0.001F) && !(var2 <= 0.0F) && !(var3 <= 0.0F)) {
            float f = UiScale.get();
            int x2 = Math.round(x * f);
            int y = Math.round(var1 * f);
            int width = Math.max(1, Math.round(var2 * f));
            int height = Math.max(1, Math.round(var3 * f));
            float radius = Math.min(halfWidth * f, (float)Math.min(width, height) / 2.0F);
            GlassBlurRenderer.requestOverlayGlass(
                (float)x2, (float)y, (float)width, (float)height, radius, (var5 > 0.0F ? var5 : 40.0F) * f, alpha, var7 * f, red, green, blue, tintAlpha
            );
        }
    }

    public static void glass(
        DrawContext context,
        float lastX,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float alpha,
        float var8,
        float red,
        float green,
        float blue,
        float tintAlpha
    ) {
        glass(lastX, var2, var3, var4, var5, var6, alpha, var8, red, green, blue, tintAlpha);
    }

    public static void endOverlay() {
        MirageGlassPipeline.flush();
        GlassBlurRenderer.flush();
        Batch2D.setEnabled(false);
        inOverlayMode = false;
    }

    public static void drawSprite(Sprite spriteForStack, float x, float y, float width, float width2, int color, boolean var6) {
        if (spriteForStack != null && width != 0.0F && width2 != 0.0F) {
            float alpha = var6 ? 1.0F : 0.0F;
            Unnamed_Ddm.Inner_et.texture(
                spriteForStack.getAtlasId(), x, y, width, width2, spriteForStack.getMinU(), spriteForStack.getMinV(), spriteForStack.getMaxU(), spriteForStack.getMaxV(), color, alpha, 0.0F
            );
        }
    }

    public RoundedWidgetPipeline getRoundedWidgetPipeline() {
        return this.roundedWidgetPipeline;
    }

    public CircleProgressPipeline getCircleProgressPipeline() {
        return this.circleProgressPipeline;
    }

    public RoundedProgressPipeline getRoundedProgressPipeline() {
        return this.roundedProgressPipeline;
    }

    public LiquidGlassPipeline getLiquidGlassPipeline() {
        return this.liquidGlassPipeline;
    }

    public void separateLayers() {
        if (!this.blurPipeline.hasPending() && !GlassBlurRenderer.hasPending() && !MirageGlassPipeline.hasPending()) {
            Batch2D.barrier();
        } else {
            this.flushAll();
        }
    }

    public RectPipeline getRectPipeline() {
        return this.rectPipeline;
    }

    public BlurPipeline getBlurPipeline() {
        return this.blurPipeline;
    }

    public FontRenderer getFontRenderer() {
        this.ensureFontsLoaded();
        return this.fontRenderer;
    }

    public static void beginOverlay() {
        inOverlayMode = true;
        SceneSnapshot.markNewFrame();
        Batch2D.setEnabled(true);
    }

    public static void beginGuiOverlay() {
        UiScale.useWindowScale();
        beginOverlay();
    }

    public static void endGuiOverlay() {
        try {
            endOverlay();
        } finally {
            UiScale.reset();
        }
    }

    public TexturePipeline getTexturePipeline() {
        return this.texturePipeline;
    }

    public OutlinePipeline getOutlinePipeline() {
        return this.outlinePipeline;
    }
}
