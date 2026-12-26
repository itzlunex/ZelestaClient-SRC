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
        } else if (!flag && runGuarded(Backdrop::captureBackdrop)) {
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

    public static GpuTextureView blurTexture(Backdrop.Mode_l mode) {
        if (flag) {
            return null;
        } else {
            int i = mode.ordinal();
            if (LONG_VALUES[i] != FrameEndHook.ticksSinceOpened()) {
                if (!runGuarded(() -> blurBackdrop(mode))) {
                    return null;
                }

                LONG_VALUES[i] = FrameEndHook.ticksSinceOpened();
            }

            return RENDER_TARGET_HOLDERS_3[i].view();
        }
    }

    public static boolean handleEvents() {
        return flag ? false : longValue == FrameEndHook.ticksSinceOpened() || runGuarded(Backdrop::captureBackdrop);
    }

    public static boolean profiles() {
        return !flag && HudPipelines.kawaseDown().ready(BlendMode.REPLACE) && HudPipelines.kawaseUp().ready(BlendMode.REPLACE);
    }

    private static void captureBackdrop() {
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        renderTargetHolder = RenderTargetHolder.ensure(renderTargetHolder, "backdrop", framebuffer.textureWidth, framebuffer.textureHeight, false);
        RenderSystem.getDevice()
            .createCommandEncoder()
            .copyTextureToTexture(framebuffer.getColorAttachment(), renderTargetHolder.texture(), 0, 0, 0, 0, 0, framebuffer.textureWidth, framebuffer.textureHeight);
        longValue = FrameEndHook.ticksSinceOpened();
    }

    private static boolean runGuarded(Runnable action) {
        if (!profiles()) {
            return false;
        } else {
            try {
                action.run();
                return true;
            } catch (RuntimeException runtimeException) {
                flag = true;
                ZelestaHud.LOGGER.error("[zelesta] backdrop disabled", runtimeException);
                return false;
            }
        }
    }

    private static void blurBackdrop(Backdrop.Mode_l mode) {
        if (longValue != FrameEndHook.ticksSinceOpened()) {
            captureBackdrop();
        }

        int width = renderTargetHolder.getWidth();
        int height = renderTargetHolder.getHeight();
        if (longValue2 != FrameEndHook.ticksSinceOpened()) {
            GpuTextureView view = renderTargetHolder.view();
            int width2 = width;
            int height2 = height;

            for (int i1 = 1; i1 <= 6; i1++) {
                RENDER_TARGET_HOLDERS[i1] = RenderTargetHolder.ensure(RENDER_TARGET_HOLDERS[i1], "backdrop down " + i1, width >> i1, height >> i1, true);
                drawBlurPass(HudPipelines.kawaseDown(), view, width2, height2, RENDER_TARGET_HOLDERS[i1], i1 == 1);
                view = RENDER_TARGET_HOLDERS[i1].view();
                width2 = RENDER_TARGET_HOLDERS[i1].getWidth();
                height2 = RENDER_TARGET_HOLDERS[i1].getHeight();
            }

            longValue2 = FrameEndHook.ticksSinceOpened();
        }

        int l1 = mode.ordinal();
        RENDER_TARGET_HOLDERS_3[l1] = RenderTargetHolder.ensure(RENDER_TARGET_HOLDERS_3[l1], "backdrop " + mode, width >> 1, height >> 1, true);
        RenderTargetHolder renderTargetHolder = RENDER_TARGET_HOLDERS[mode.passes];
        GpuTextureView view = renderTargetHolder.view();
        int width2 = renderTargetHolder.getWidth();
        int height2 = renderTargetHolder.getHeight();

        for (int k1 = mode.passes - 1; k1 >= 1; k1--) {
            RenderTargetHolder renderTargetHolder2 = k1 == 1
                ? RENDER_TARGET_HOLDERS_3[l1]
                : (RENDER_TARGET_HOLDERS_2[k1] = RenderTargetHolder.ensure(RENDER_TARGET_HOLDERS_2[k1], "backdrop up " + k1, width >> k1, height >> k1, true));
            drawBlurPass(HudPipelines.kawaseUp(), view, width2, height2, renderTargetHolder2, false);
            view = renderTargetHolder2.view();
            width2 = renderTargetHolder2.getWidth();
            height2 = renderTargetHolder2.getHeight();
        }
    }

    private static void drawBlurPass(KawaseBlur kawaseUp, GpuTextureView view, int width, int height, RenderTargetHolder renderTargetHolder, boolean var5) {
        kawaseUp.setSampler("DiffuseSampler", view, RenderTargetHolder.linear());
        kawaseUp.safeGetUniform("HalfPixel").setter(0.5F / (float)width, 0.5F / (float)height);
        kawaseUp.safeGetUniform("Offset").setter(Paint.blurSpread);
        kawaseUp.safeGetUniform("Linearize").setter(var5 ? 1.0F : 0.0F);
        ScreenPass.screen(kawaseUp, BlendMode.REPLACE, renderTargetHolder.view(), false);
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_l {
        LIGHT(2),
        MEDIUM(4),
        STRONG(6);

        public final int passes;

        private Mode_l(int passes) {
            this.passes = passes;
        }
    }
}
