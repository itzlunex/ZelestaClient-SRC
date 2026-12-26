package zelesta.topka.other.boot;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.joml.Matrix3x2fStack;
import zelesta.topka.other.utils.render.GlowSpriteCache;

@Environment(EnvType.CLIENT)
public final class BootBackground {
    private static final int INT_VALUE = 855309;
    private static final int INT_VALUE_2 = 15592943;
    private static final int INT_VALUE_3 = 2368551;
    private static final float FLOAT_VALUE = 34.0F;
    private static final int INT_VALUE_4 = 4;
    public static final long SETTLE_NANOS = 2000000000L;
    private static final float FLOAT_VALUE_2 = 1000.0F;
    private static final float FLOAT_VALUE_3 = 200.0F;
    private static final float FLOAT_VALUE_4 = 200.0F;
    private static final float FLOAT_VALUE_5 = 1200.0F;
    private static final float FLOAT_VALUE_6 = 0.85F;
    private static final float FLOAT_VALUE_7 = 0.3F;
    private static final BootBackground.Inner_cg INNER_CG = new BootBackground.Inner_cg(2000000000L);
    private static float progress;
    private static float progress2 = -1.0F;
    private static float floatValue3;
    private static float advance = -1.0F;
    public static final float LAUNCH_AT = 650.0F;
    public static final float LAUNCH_MS = 650.0F;
    public static final float REVEAL_AT = 1050.0F;
    public static final float REVEAL_MS = 500.0F;
    public static final float INTRO_END = 1550.0F;
    public static final float KISS_AT = 1360.0F;
    public static final float LEAVE_AT = 1750.0F;
    public static final float FAREWELL_END = 2450.0F;

    private BootBackground() {
    }

    public static int color(int var0, float progress) {
        return Math.round(clamp01(progress) * 255.0F) << 24 | var0;
    }

    public static float introFrame() {
        float advance2 = INNER_CG.advance();
        if (progress2 < 0.0F) {
            progress2 = progress;
            floatValue3 = Math.max(advance2, 1000.0F) + 200.0F;
        }

        float f1 = smooth((advance2 - floatValue3) / 1200.0F);
        progress = progress2 + (1.0F - progress2) * f1;
        if (advance < 0.0F && f1 >= 1.0F) {
            advance = advance2;
        }

        return advance < 0.0F ? -1.0F : advance2 - advance;
    }

    public static float smooth(float progress) {
        float f = clamp01(progress);
        return f * f * (3.0F - 2.0F * f);
    }

    public static void background(DrawContext context, float progress) {
        if (progress > 0.0F) {
            context.fill(0, 0, context.getScaledWindowWidth(), context.getScaledWindowHeight(), color(855309, progress));
        }
    }

    public static void farewell(DrawContext context, float advance) {
        pushScale(context);
        if (advance < 1750.0F) {
            float f = pulse((advance - 1360.0F) / 420.0F);
            BootBackground.Data_bh data = animatedLogo(windowWidth(), windowHeight(), (advance - 100.0F) / 850.0F);
            drawLogo(
                context,
                new BootBackground.Data_bh(
                    data.x, data.y, data.size * (1.0F + 0.05F * f * f), data.angle
                ),
                smooth((advance - 100.0F) / 300.0F)
            );
        } else {
            drawOutro(context, (advance - 1750.0F) / 650.0F, -1.0F, 1.0F);
        }

        popScale(context);
    }

    public static void intro(DrawContext context, float introFrame) {
        pushScale(context);
        if (introFrame < 0.0F) {
            drawLoading(context, INNER_CG.floatValue);
        } else {
            drawProgressBar(context, progress, 1.0F - smooth((introFrame - 350.0F) / 250.0F));
            drawOutro(context, (introFrame - 650.0F) / 650.0F, 1.0F, 1.0F);
        }

        popScale(context);
    }

    private static float windowHeight() {
        return (float)MinecraftClient.getInstance().getWindow().getFramebufferHeight();
    }

    private static void drawProgressBar(DrawContext context, float progress, float progress2) {
        if (!(progress2 <= 0.0F)) {
            float windowWidth = windowWidth();
            float windowHeight = windowHeight();
            BootBackground.Data_bh data = restingLogo(windowWidth, windowHeight);
            float f2 = (float)Math.round(data.size * 0.75F) * 2.0F;
            int i = progressBarHeight(windowHeight);
            float f3 = (float)Math.round((windowWidth - f2) / 2.0F);
            float f4 = (float)Math.round(data.y + data.size * 0.44F);
            GlowSpriteCache.capsule(context, f3, f4, f2, i, color(2368551, progress2));
            float f5 = clamp01(progress);
            if (!(f5 <= 0.001F)) {
                float f6 = Math.max((float)i, f2 * f5);
                GlowSpriteCache.halo(context, f3, f4, f6, i, color(15592943, (0.14F + 0.32F * f5) * progress2));
                GlowSpriteCache.capsule(context, f3, f4, f6, i, color(15592943, progress2));
            }
        }
    }

    public static void loading(DrawContext context, float progress2, float progress3, boolean var3) {
        background(context, progress2);
        if (!var3 || BootManager.introOn()) {
            pushScale(context);
            if (var3) {
                GlowSpriteCache.preload(progressBarHeight(windowHeight()));
                if (INNER_CG.advance() >= 1000.0F) {
                    float f = clamp01(progress3) * 0.85F;
                    progress = Math.max(progress, progress + (f - progress) * (1.0F - (float)Math.exp((double)(-INNER_CG.floatValue2 / 160.0F))));
                }

                drawLoading(context, INNER_CG.floatValue);
            } else {
                drawProgressBar(context, progress3, progress2);
            }

            popScale(context);
        }
    }

    private static BootBackground.Data_bh restingLogo(float windowWidth, float windowHeight) {
        return new BootBackground.Data_bh(windowWidth / 2.0F, windowHeight * 0.46F, Math.min(windowWidth * 0.16F, windowHeight * 0.27F), 0.0F);
    }

    private static float bezier(float var0, float y, float y2, float var3) {
        float f = 1.0F - var3;
        return f * f * var0 + 2.0F * f * var3 * y + var3 * var3 * y2;
    }

    private static int progressBarHeight(float windowHeight) {
        return Math.max(10, Math.round(windowHeight * 0.0095F)) & -2;
    }

    private static void popScale(DrawContext context) {
        context.getMatrices().popMatrix();
    }

    private static void pushScale(DrawContext context) {
        Matrix3x2fStack matrices = context.getMatrices();
        matrices.pushMatrix();
        matrices.scale(1.0F / (float)MinecraftClient.getInstance().getWindow().getScaleFactor());
    }

    private static float windowWidth() {
        return (float)MinecraftClient.getInstance().getWindow().getFramebufferWidth();
    }

    private static void drawLoading(DrawContext context, float var1) {
        drawLogo(context, animatedLogo(windowWidth(), windowHeight(), var1 / 1000.0F), smooth(var1 / 300.0F));
        drawProgressBar(context, progress, smooth((var1 - 1000.0F) / 200.0F));
    }

    private static BootBackground.Data_bh animatedLogo(float windowWidth, float windowHeight, float progress) {
        BootBackground.Data_bh data = restingLogo(windowWidth, windowHeight);
        float f = 1.0F - (float)Math.pow((double)(1.0F - clamp01(progress)), 3.4F);
        float x = bezier(-0.5F * data.size, 0.22F * windowWidth, data.x, f);
        float y = bezier(windowHeight + 0.5F * data.size, data.y, data.y, f);
        return new BootBackground.Data_bh(x, y, data.size, -0.38F * (1.0F - f));
    }

    private static void drawLogo(DrawContext context, BootBackground.Data_bh data, float progress) {
        GlowSpriteCache.glow(context, data.x, data.y, data.size, data.angle, color(15592943, 0.3F * progress));
        GlowSpriteCache.mark(context, data.x, data.y, data.size, data.angle, color(15592943, progress));
    }

    private static void drawOutro(DrawContext context, float progress, float var2, float var3) {
        float windowWidth = windowWidth();
        float windowHeight = windowHeight();
        BootBackground.Data_bh data = restingLogo(windowWidth, windowHeight);
        float f2 = clamp01(progress);
        float f3 = f2 * f2 * f2;
        float x = data.x + (windowWidth / 2.0F + data.size) * f3;
        float y = data.y - 0.22F * windowHeight * f3 * f2 * var2;
        drawLogo(context, new BootBackground.Data_bh(x, y, data.size, 0.55F * f3 * var2), var3 * (1.0F - smooth((f2 - 0.55F) / 0.45F)));
    }

    private static float clamp01(float progress) {
        return Math.clamp(progress, 0.0F, 1.0F);
    }

    private static float pulse(float var0) {
        return !(var0 <= 0.0F) && !(var0 >= 1.0F) ? (float)Math.sin((double)var0 * Math.PI) : 0.0F;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_bh(float x, float y, float size, float angle) {
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_cg {
        private final long longValue;
        private long lastTime = -1L;
        private long lastTime2 = -1L;
        private int intValue;
        private float floatValue;
        private float floatValue2;

        public Inner_cg(long var1) {
            this.longValue = var1;
        }

        public float advance() {
            long lastTime = System.nanoTime();
            this.floatValue2 = this.lastTime2 < 0L ? 0.0F : Math.min((float)(lastTime - this.lastTime2) / 1000000.0F, 34.0F);
            this.lastTime2 = lastTime;
            if (this.lastTime < 0L) {
                this.lastTime = lastTime;
            }

            if (this.intValue < 4) {
                this.intValue = this.floatValue2 > 0.0F && this.floatValue2 < 34.0F ? this.intValue + 1 : 0;
                if (this.intValue < 4 && lastTime - this.lastTime < this.longValue) {
                    this.floatValue2 = 0.0F;
                } else {
                    this.intValue = 4;
                }
            }

            this.floatValue = this.floatValue + this.floatValue2;
            return this.floatValue;
        }
    }
}
