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

    private void priv_xsi() {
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

    public static void glass(DrawContext var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9) {
        glass(var1, var2, var3, var4, var5, var6, var7, var8, 0.0F, 0.0F, 0.0F, var9);
    }

    public static void glass(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        glass(var0, var1, var2, var3, var4, var5, var6, var7, 0.0F, 0.0F, 0.0F, var8);
    }

    public static void glass(
        float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11
    ) {
        if (!(var6 <= 0.001F) && !(var2 <= 0.0F) && !(var3 <= 0.0F)) {
            float f = UiScale.get();
            int i = Math.round(var0 * f);
            int j = Math.round(var1 * f);
            int k = Math.max(1, Math.round(var2 * f));
            int l = Math.max(1, Math.round(var3 * f));
            float f1 = Math.min(var4 * f, (float)Math.min(k, l) / 2.0F);
            GlassBlurRenderer.requestOverlayGlass(
                (float)i, (float)j, (float)k, (float)l, f1, (var5 > 0.0F ? var5 : 40.0F) * f, var6, var7 * f, var8, var9, var10, var11
            );
        }
    }

    public static void glass(
        DrawContext var0,
        float var1,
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
        float var12
    ) {
        glass(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12);
    }

    public static void endOverlay() {
        MirageGlassPipeline.flush();
        GlassBlurRenderer.flush();
        Batch2D.setEnabled(false);
        inOverlayMode = false;
    }

    public static void drawSprite(Sprite var0, float var1, float var2, float var3, float var4, int var5, boolean var6) {
        if (var0 != null && var3 != 0.0F && var4 != 0.0F) {
            float f = var6 ? 1.0F : 0.0F;
            Unnamed_Ddm.Inner_et.texture(
                var0.getAtlasId(), var1, var2, var3, var4, var0.getMinU(), var0.getMinV(), var0.getMaxU(), var0.getMaxV(), var5, f, 0.0F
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
        this.priv_xsi();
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
