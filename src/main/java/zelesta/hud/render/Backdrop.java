package zelesta.hud.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.MinecraftClient;
import zelesta.hud.ZelestaHud;
import zelesta.hud.render.gpu.BlendMode;
import zelesta.hud.render.gpu.HudPipelines;
import zelesta.hud.render.gpu.ScreenPass;
import zelesta.topka.other.utils.render.FrameEndHook;
import zelesta.topka.other.utils.render.KawaseBlur;
import zelesta.topka.other.utils.render.RenderTargetHolder;

@Environment(EnvType.CLIENT)
public final class Backdrop {
    private static final int INT_VALUE = 6;
    private static final RenderTargetHolder[] RENDER_TARGET_HOLDERS = new RenderTargetHolder[7];
    private static final RenderTargetHolder[] RENDER_TARGET_HOLDERS_2 = new RenderTargetHolder[7];
    private static final RenderTargetHolder[] RENDER_TARGET_HOLDERS_3 = new RenderTargetHolder[Backdrop.Mode_l.values().length];
    private static final long[] LONG_VALUES = new long[]{-1L, -1L, -1L};
    private static RenderTargetHolder renderTargetHolder;
    private static long longValue = -1L;
    private static long longValue2 = -1L;
    private static boolean flag;

    private Backdrop() {
    }

    public static boolean capture() {
        return profiles();
    }

    public static boolean refreshSharp() {
        if (longValue == FrameEndHook.ticksSinceOpened()) {
            return !flag;
        } else if (!flag && priv_dau(Backdrop::priv_qau)) {
            longValue2 = -1L;

            for (int i = 0; i < LONG_VALUES.length; i++) {
                LONG_VALUES[i] = -1L;
            }

            return true;
        } else {
            return false;
        }
    }

    public static GpuTextureView sharpTexture() {
        return renderTargetHolder.view();
    }

    public static GpuTextureView blurTexture(Backdrop.Mode_l var0) {
        if (flag) {
            return null;
        } else {
            int i = var0.ordinal();
            if (LONG_VALUES[i] != FrameEndHook.ticksSinceOpened()) {
                if (!priv_dau(() -> priv_rau(var0))) {
                    return null;
                }

                LONG_VALUES[i] = FrameEndHook.ticksSinceOpened();
            }

            return RENDER_TARGET_HOLDERS_3[i].view();
        }
    }

    public static boolean handleEvents() {
        return flag ? false : longValue == FrameEndHook.ticksSinceOpened() || priv_dau(Backdrop::priv_qau);
    }

    public static boolean profiles() {
        return !flag && HudPipelines.kawaseDown().ready(BlendMode.REPLACE) && HudPipelines.kawaseUp().ready(BlendMode.REPLACE);
    }

    private static void priv_qau() {
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        renderTargetHolder = RenderTargetHolder.ensure(renderTargetHolder, "backdrop", framebuffer.textureWidth, framebuffer.textureHeight, false);
        RenderSystem.getDevice()
            .createCommandEncoder()
            .copyTextureToTexture(framebuffer.getColorAttachment(), renderTargetHolder.texture(), 0, 0, 0, 0, 0, framebuffer.textureWidth, framebuffer.textureHeight);
        longValue = FrameEndHook.ticksSinceOpened();
    }

    private static boolean priv_dau(Runnable var0) {
        if (!profiles()) {
            return false;
        } else {
            try {
                var0.run();
                return true;
            } catch (RuntimeException var2) {
                flag = true;
                ZelestaHud.LOGGER.error("[zelesta] backdrop disabled", var2);
                return false;
            }
        }
    }

    private static void priv_rau(Backdrop.Mode_l var0) {
        if (longValue != FrameEndHook.ticksSinceOpened()) {
            priv_qau();
        }

        int i = renderTargetHolder.getWidth();
        int j = renderTargetHolder.getHeight();
        if (longValue2 != FrameEndHook.ticksSinceOpened()) {
            GpuTextureView gputextureview = renderTargetHolder.view();
            int k = i;
            int l = j;

            for (int i1 = 1; i1 <= 6; i1++) {
                RENDER_TARGET_HOLDERS[i1] = RenderTargetHolder.ensure(RENDER_TARGET_HOLDERS[i1], "backdrop down " + i1, i >> i1, j >> i1, true);
                priv_zau(HudPipelines.kawaseDown(), gputextureview, k, l, RENDER_TARGET_HOLDERS[i1], i1 == 1);
                gputextureview = RENDER_TARGET_HOLDERS[i1].view();
                k = RENDER_TARGET_HOLDERS[i1].getWidth();
                l = RENDER_TARGET_HOLDERS[i1].getHeight();
            }

            longValue2 = FrameEndHook.ticksSinceOpened();
        }

        int l1 = var0.ordinal();
        RENDER_TARGET_HOLDERS_3[l1] = RenderTargetHolder.ensure(RENDER_TARGET_HOLDERS_3[l1], "backdrop " + var0, i >> 1, j >> 1, true);
        RenderTargetHolder rendertargetholder1 = RENDER_TARGET_HOLDERS[var0.passes];
        GpuTextureView gputextureview1 = rendertargetholder1.view();
        int i2 = rendertargetholder1.getWidth();
        int j1 = rendertargetholder1.getHeight();

        for (int k1 = var0.passes - 1; k1 >= 1; k1--) {
            RenderTargetHolder rendertargetholder = k1 == 1
                ? RENDER_TARGET_HOLDERS_3[l1]
                : (RENDER_TARGET_HOLDERS_2[k1] = RenderTargetHolder.ensure(RENDER_TARGET_HOLDERS_2[k1], "backdrop up " + k1, i >> k1, j >> k1, true));
            priv_zau(HudPipelines.kawaseUp(), gputextureview1, i2, j1, rendertargetholder, false);
            gputextureview1 = rendertargetholder.view();
            i2 = rendertargetholder.getWidth();
            j1 = rendertargetholder.getHeight();
        }
    }

    private static void priv_zau(KawaseBlur var0, GpuTextureView var1, int var2, int var3, RenderTargetHolder var4, boolean var5) {
        var0.setSampler("DiffuseSampler", var1, RenderTargetHolder.linear());
        var0.safeGetUniform("HalfPixel").setter(0.5F / (float)var2, 0.5F / (float)var3);
        var0.safeGetUniform("Offset").setter(Paint.blurSpread);
        var0.safeGetUniform("Linearize").setter(var5 ? 1.0F : 0.0F);
        ScreenPass.screen(var0, BlendMode.REPLACE, var4.view(), false);
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_l {
        LIGHT(2),
        MEDIUM(4),
        STRONG(6);

        public final int passes;

        private Mode_l(int var3) {
            this.passes = var3;
        }
    }
}
