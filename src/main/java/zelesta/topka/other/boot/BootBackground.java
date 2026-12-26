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
    private static float floatValue;
    private static float floatValue2 = -1.0F;
    private static float floatValue3;
    private static float floatValue4 = -1.0F;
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

    public static int color(int var0, float var1) {
        return Math.round(priv_mnv(var1) * 255.0F) << 24 | var0;
    }

    public static float introFrame() {
        float f = INNER_CG.advance();
        if (floatValue2 < 0.0F) {
            floatValue2 = floatValue;
            floatValue3 = Math.max(f, 1000.0F) + 200.0F;
        }

        float f1 = smooth((f - floatValue3) / 1200.0F);
        floatValue = floatValue2 + (1.0F - floatValue2) * f1;
        if (floatValue4 < 0.0F && f1 >= 1.0F) {
            floatValue4 = f;
        }

        return floatValue4 < 0.0F ? -1.0F : f - floatValue4;
    }

    public static float smooth(float var0) {
        float f = priv_mnv(var0);
        return f * f * (3.0F - 2.0F * f);
    }

    public static void background(DrawContext var0, float var1) {
        if (var1 > 0.0F) {
            var0.fill(0, 0, var0.getScaledWindowWidth(), var0.getScaledWindowHeight(), color(855309, var1));
        }
    }

    public static void farewell(DrawContext var0, float var1) {
        priv_onv(var0);
        if (var1 < 1750.0F) {
            float f = priv_lnv((var1 - 1360.0F) / 420.0F);
            BootBackground.Data_bh bootbackground$data_bh = priv_xnv(priv_fnv(), priv_pnv(), (var1 - 100.0F) / 850.0F);
            priv_inv(
                var0,
                new BootBackground.Data_bh(
                    bootbackground$data_bh.x, bootbackground$data_bh.y, bootbackground$data_bh.size * (1.0F + 0.05F * f * f), bootbackground$data_bh.angle
                ),
                smooth((var1 - 100.0F) / 300.0F)
            );
        } else {
            priv_env(var0, (var1 - 1750.0F) / 650.0F, -1.0F, 1.0F);
        }

        priv_gnv(var0);
    }

    public static void intro(DrawContext var0, float var1) {
        priv_onv(var0);
        if (var1 < 0.0F) {
            priv_znv(var0, INNER_CG.floatValue);
        } else {
            priv_vnv(var0, floatValue, 1.0F - smooth((var1 - 350.0F) / 250.0F));
            priv_env(var0, (var1 - 650.0F) / 650.0F, 1.0F, 1.0F);
        }

        priv_gnv(var0);
    }

    private static float priv_pnv() {
        return (float)MinecraftClient.getInstance().getWindow().getFramebufferHeight();
    }

    private static void priv_vnv(DrawContext var0, float var1, float var2) {
        if (!(var2 <= 0.0F)) {
            float f = priv_fnv();
            float f1 = priv_pnv();
            BootBackground.Data_bh bootbackground$data_bh = priv_snv(f, f1);
            float f2 = (float)Math.round(bootbackground$data_bh.size * 0.75F) * 2.0F;
            int i = priv_unv(f1);
            float f3 = (float)Math.round((f - f2) / 2.0F);
            float f4 = (float)Math.round(bootbackground$data_bh.y + bootbackground$data_bh.size * 0.44F);
            GlowSpriteCache.capsule(var0, f3, f4, f2, i, color(2368551, var2));
            float f5 = priv_mnv(var1);
            if (!(f5 <= 0.001F)) {
                float f6 = Math.max((float)i, f2 * f5);
                GlowSpriteCache.halo(var0, f3, f4, f6, i, color(15592943, (0.14F + 0.32F * f5) * var2));
                GlowSpriteCache.capsule(var0, f3, f4, f6, i, color(15592943, var2));
            }
        }
    }

    public static void loading(DrawContext var0, float var1, float var2, boolean var3) {
        background(var0, var1);
        if (!var3 || BootManager.introOn()) {
            priv_onv(var0);
            if (var3) {
                GlowSpriteCache.preload(priv_unv(priv_pnv()));
                if (INNER_CG.advance() >= 1000.0F) {
                    float f = priv_mnv(var2) * 0.85F;
                    floatValue = Math.max(floatValue, floatValue + (f - floatValue) * (1.0F - (float)Math.exp((double)(-INNER_CG.floatValue2 / 160.0F))));
                }

                priv_znv(var0, INNER_CG.floatValue);
            } else {
                priv_vnv(var0, var2, var1);
            }

            priv_gnv(var0);
        }
    }

    private static BootBackground.Data_bh priv_snv(float var0, float var1) {
        return new BootBackground.Data_bh(var0 / 2.0F, var1 * 0.46F, Math.min(var0 * 0.16F, var1 * 0.27F), 0.0F);
    }

    private static float priv_wnv(float var0, float var1, float var2, float var3) {
        float f = 1.0F - var3;
        return f * f * var0 + 2.0F * f * var3 * var1 + var3 * var3 * var2;
    }

    private static int priv_unv(float var0) {
        return Math.max(10, Math.round(var0 * 0.0095F)) & -2;
    }

    private static void priv_gnv(DrawContext var0) {
        var0.getMatrices().popMatrix();
    }

    private static void priv_onv(DrawContext var0) {
        Matrix3x2fStack matrix3x2fstack = var0.getMatrices();
        matrix3x2fstack.pushMatrix();
        matrix3x2fstack.scale(1.0F / (float)MinecraftClient.getInstance().getWindow().getScaleFactor());
    }

    private static float priv_fnv() {
        return (float)MinecraftClient.getInstance().getWindow().getFramebufferWidth();
    }

    private static void priv_znv(DrawContext var0, float var1) {
        priv_inv(var0, priv_xnv(priv_fnv(), priv_pnv(), var1 / 1000.0F), smooth(var1 / 300.0F));
        priv_vnv(var0, floatValue, smooth((var1 - 1000.0F) / 200.0F));
    }

    private static BootBackground.Data_bh priv_xnv(float var0, float var1, float var2) {
        BootBackground.Data_bh bootbackground$data_bh = priv_snv(var0, var1);
        float f = 1.0F - (float)Math.pow((double)(1.0F - priv_mnv(var2)), 3.4F);
        float f1 = priv_wnv(-0.5F * bootbackground$data_bh.size, 0.22F * var0, bootbackground$data_bh.x, f);
        float f2 = priv_wnv(var1 + 0.5F * bootbackground$data_bh.size, bootbackground$data_bh.y, bootbackground$data_bh.y, f);
        return new BootBackground.Data_bh(f1, f2, bootbackground$data_bh.size, -0.38F * (1.0F - f));
    }

    private static void priv_inv(DrawContext var0, BootBackground.Data_bh var1, float var2) {
        GlowSpriteCache.glow(var0, var1.x, var1.y, var1.size, var1.angle, color(15592943, 0.3F * var2));
        GlowSpriteCache.mark(var0, var1.x, var1.y, var1.size, var1.angle, color(15592943, var2));
    }

    private static void priv_env(DrawContext var0, float var1, float var2, float var3) {
        float f = priv_fnv();
        float f1 = priv_pnv();
        BootBackground.Data_bh bootbackground$data_bh = priv_snv(f, f1);
        float f2 = priv_mnv(var1);
        float f3 = f2 * f2 * f2;
        float f4 = bootbackground$data_bh.x + (f / 2.0F + bootbackground$data_bh.size) * f3;
        float f5 = bootbackground$data_bh.y - 0.22F * f1 * f3 * f2 * var2;
        priv_inv(var0, new BootBackground.Data_bh(f4, f5, bootbackground$data_bh.size, 0.55F * f3 * var2), var3 * (1.0F - smooth((f2 - 0.55F) / 0.45F)));
    }

    private static float priv_mnv(float var0) {
        return Math.clamp(var0, 0.0F, 1.0F);
    }

    private static float priv_lnv(float var0) {
        return !(var0 <= 0.0F) && !(var0 >= 1.0F) ? (float)Math.sin((double)var0 * Math.PI) : 0.0F;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_bh(float x, float y, float size, float angle) {
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_cg {
        private final long longValue;
        private long longValue2 = -1L;
        private long longValue3 = -1L;
        private int intValue;
        private float floatValue;
        private float floatValue2;

        public Inner_cg(long var1) {
            this.longValue = var1;
        }

        public float advance() {
            long i = System.nanoTime();
            this.floatValue2 = this.longValue3 < 0L ? 0.0F : Math.min((float)(i - this.longValue3) / 1000000.0F, 34.0F);
            this.longValue3 = i;
            if (this.longValue2 < 0L) {
                this.longValue2 = i;
            }

            if (this.intValue < 4) {
                this.intValue = this.floatValue2 > 0.0F && this.floatValue2 < 34.0F ? this.intValue + 1 : 0;
                if (this.intValue < 4 && i - this.longValue2 < this.longValue) {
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
