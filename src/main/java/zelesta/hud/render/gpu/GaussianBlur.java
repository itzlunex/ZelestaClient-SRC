package zelesta.hud.render.gpu;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.joml.Matrix3x2fStack;
import org.lwjgl.system.MemoryStack;
import zelesta.hud.ZelestaHud;
import zelesta.hud.hud.PieceStyle;
import zelesta.hud.render.Corners;
import zelesta.topka.other.utils.render.Batch2D;
import zelesta.topka.other.utils.render.GlassBlurRenderer;
import zelesta.topka.other.utils.render.GpuInfo;
import zelesta.topka.other.utils.render.KawaseBlur;
import zelesta.topka.other.utils.render.RenderStateGuard;
import zelesta.topka.other.utils.render.RenderTargetHolder;
import zelesta.topka.other.utils.render.SceneSnapshot;

@Environment(EnvType.CLIENT)
public final class GaussianBlur {
    private static final int INT_VALUE = 64;
    private static final int INT_VALUE_2 = 5;
    private static final float FLOAT_VALUE = 1.25F;
    private static final float FLOAT_VALUE_2 = 4.0F;
    private static final float[] FLOAT_VALUES = new float[256];
    private static final float[] FLOAT_VALUES_2 = new float[256];
    private static final float[] FLOAT_VALUES_3 = new float[64];
    private static final float[] FLOAT_VALUES_4 = new float[64];
    private static final List<GpuBuffer> LIST = new ArrayList<>();
    private static final RenderTargetHolder[] RENDER_TARGET_HOLDERS = new RenderTargetHolder[5];
    private static final List<GaussianBlur.Inner_m> LIST_2 = new ArrayList<>();
    private static final int INT_VALUE_3 = 16;
    private static final int INT_VALUE_4 = 3088;
    private static final ByteBuffer BYTE_BUFFER = ByteBuffer.allocateDirect(3088).order(ByteOrder.nativeOrder());
    private static int intValue;
    private static int intValue2;
    private static RenderPipeline renderPipeline;
    private static GpuBuffer gpuBuffer;
    private static KawaseBlur kawaseBlur;
    private static long longValue = -1L;
    private static GpuTextureView gpuTextureView;
    private static boolean flag;
    private static boolean flag2;
    private static boolean flag3;

    public static void request(float var0, float var1, float var2, float var3, float var4, float var5, float var6) {
        request(var0, var1, var2, var3, var4, var4, var4, var4, var5, var6);
    }

    public static void request(DrawContext var0, float var1, float var2, float var3, float var4, Corners var5) {
        Matrix3x2fStack matrix3x2fstack = var0.getMatrices();
        float f = matrix3x2fstack.m00();
        float f1 = matrix3x2fstack.m11();
        float f2 = f1 * PieceStyle.glassRadius(var3, var4) / 8.0F;
        request(
            matrix3x2fstack.m20() + var1 * f,
            matrix3x2fstack.m21() + var2 * f1,
            var3 * f,
            var4 * f1,
            var5.topLeft().radius() * f2,
            var5.topRight().radius() * f2,
            var5.bottomRight().radius() * f2,
            var5.bottomLeft().radius() * f2,
            1.0F,
            0.0F
        );
    }

    public static void request(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9) {
        if (!(var8 <= 0.004F) && !(var2 <= 0.5F) && !(var3 <= 0.5F)) {
            if (intValue >= 64) {
                flush();
            }

            int i = intValue++;
            int j = i * 4;
            FLOAT_VALUES[j] = var0;
            FLOAT_VALUES[j + 1] = var1;
            FLOAT_VALUES[j + 2] = var2;
            FLOAT_VALUES[j + 3] = var3;
            float f = Math.min(var2, var3) * 0.5F;
            FLOAT_VALUES_2[j] = Math.clamp(var4, 0.0F, f);
            FLOAT_VALUES_2[j + 1] = Math.clamp(var5, 0.0F, f);
            FLOAT_VALUES_2[j + 2] = Math.clamp(var6, 0.0F, f);
            FLOAT_VALUES_2[j + 3] = Math.clamp(var7, 0.0F, f);
            FLOAT_VALUES_3[i] = Math.min(var8, 1.0F);
            FLOAT_VALUES_4[i] = Math.max(var9, 0.0F);
        }
    }

    private static void priv_nc(ByteBuffer var0, int var1) {
        for (int i = var1; i < 64; i++) {
            priv_yc(var0, 0.0F, 0.0F, 0.0F, 0.0F);
        }
    }

    private static void priv_mc(ByteBuffer var0, long var1) {
        int i = 0;

        for (long j = var1; j != 0L; j &= j - 1L) {
            int k = Long.numberOfTrailingZeros(j);
            priv_yc(var0, FLOAT_VALUES_4[k], FLOAT_VALUES_3[k], 0.0F, 0.0F);
            i++;
        }

        priv_nc(var0, i);
    }

    private static void priv_yc(ByteBuffer var0, float var1, float var2, float var3, float var4) {
        var0.putFloat(var1).putFloat(var2).putFloat(var3).putFloat(var4);
    }

    private static GpuBufferSlice priv_ad(GpuBuffer var0) {
        return var0.slice(0L, 16L);
    }

    private static void priv_lc(ByteBuffer var0, long var1) {
        int i = 0;

        for (long j = var1; j != 0L; j &= j - 1L) {
            int k = Long.numberOfTrailingZeros(j) * 4;
            priv_yc(var0, FLOAT_VALUES_2[k], FLOAT_VALUES_2[k + 1], FLOAT_VALUES_2[k + 2], FLOAT_VALUES_2[k + 3]);
            i++;
        }

        priv_nc(var0, i);
    }

    private static void priv_wc(ByteBuffer var0, long var1) {
        int i = 0;

        for (long j = var1; j != 0L; j &= j - 1L) {
            int k = Long.numberOfTrailingZeros(j) * 4;
            priv_yc(var0, FLOAT_VALUES[k], FLOAT_VALUES[k + 1], FLOAT_VALUES[k + 2], FLOAT_VALUES[k + 3]);
            i++;
        }

        priv_nc(var0, i);
    }

    private static GpuBufferSlice priv_bd(GpuBuffer var0) {
        return var0.slice((long)intValue2, 3088L);
    }

    private static GpuBuffer priv_bbc(int var0) {
        while (LIST.size() <= var0) {
            int i = LIST.size();
            LIST.add(RenderSystem.getDevice().createBuffer(() -> "client:hud_glass_uniforms_" + i, 136, (long)(intValue2 + 3088)));
        }

        return LIST.get(var0);
    }

    private static boolean priv_vc(GpuTextureView var0, int var1, int var2) {
        long i = SceneSnapshot.getFrameToken();
        if (longValue == i && gpuTextureView == var0) {
            return flag;
        } else {
            longValue = i;
            gpuTextureView = var0;
            flag = false;

            for (int j = 0; j < 5; j++) {
                RENDER_TARGET_HOLDERS[j] = RenderTargetHolder.ensure(RENDER_TARGET_HOLDERS[j], "hud glass blur " + j, var1 >> j, var2 >> j, false);
            }

            boolean flag1;
            try {
                boolean flagx = priv_oc(var0, RENDER_TARGET_HOLDERS[1], false);

                for (int k = 2; flagx && k < 5; k++) {
                    flagx = priv_oc(RENDER_TARGET_HOLDERS[k - 1].view(), RENDER_TARGET_HOLDERS[k], false);
                }

                for (int l = 3; flagx && l >= 0; l--) {
                    flagx = priv_oc(RENDER_TARGET_HOLDERS[l + 1].view(), RENDER_TARGET_HOLDERS[l], true);
                }

                flag = flagx;
                flag1 = flag;
            } finally {
                kawaseBlur.clearSamplers();
            }

            return flag1;
        }
    }

    private static boolean priv_oc(GpuTextureView var0, RenderTargetHolder var1, boolean var2) {
        kawaseBlur.setSampler("DiffuseSampler", var0, priv_gc());
        kawaseBlur.safeGetUniform("Kernel").setter(1.25F / (float)var1.getWidth(), 1.25F / (float)var1.getHeight(), var2 ? 1.0F : 0.0F);
        return ScreenPass.screen(kawaseBlur, BlendMode.REPLACE, var1.view(), false);
    }

    private static GpuSampler priv_gc() {
        return RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
    }

    private static boolean priv_td() {
        if (renderPipeline != null) {
            return RenderSystem.getDevice().precompilePipeline(renderPipeline).isValid();
        } else if (flag2) {
            return false;
        } else {
            try {
                kawaseBlur = KawaseBlur.create("glass_blur", VertexFormats.POSITION, DrawMode.QUADS);
                renderPipeline = RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[0])
                        .withLocation(Identifier.of("client", "pipeline/hud_glass"))
                        .withVertexShader(Identifier.of("client", "core/hud_glass"))
                        .withFragmentShader(Identifier.of("client", "core/hud_glass"))
                        .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
                        .withUniform("GlassRegion", UniformType.UNIFORM_BUFFER)
                        .withUniform("GlassPanels", UniformType.UNIFORM_BUFFER)
                        .withSampler("Sampler0")
                        .withBlend(BlendFunction.TRANSLUCENT)
                        .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                        .withDepthWrite(false)
                        .withCull(false)
                        .build()
                );
                GpuInfo.logOnce();
                intValue2 = GpuInfo.safeUniformStride(16);
                MemoryStack memorystack = MemoryStack.stackPush();

                try {
                    ByteBuffer bytebuffer = memorystack.malloc(4).putInt(0).flip();
                    gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:hud_glass_vertex", 32, bytebuffer);
                } catch (Throwable var4) {
                    if (memorystack != null) {
                        try {
                            memorystack.close();
                        } catch (Throwable var3) {
                            var4.addSuppressed(var3);
                        }
                    }

                    throw var4;
                }

                if (memorystack != null) {
                    memorystack.close();
                }

                return RenderSystem.getDevice().precompilePipeline(renderPipeline).isValid();
            } catch (RuntimeException var5) {
                flag2 = true;
                ZelestaHud.LOGGER.error("[zelesta] hud glass disabled", var5);
                return false;
            }
        }
    }

    private static void priv_aac(CommandEncoder var0, Framebuffer var1, int var2) {
        RenderPass renderpass = var0.createRenderPass(() -> "client:hud_glass", var1.getColorAttachmentView(), OptionalInt.empty());

        try {
            RenderStateGuard.apply(renderpass);
            renderpass.setPipeline(renderPipeline);
            renderpass.setVertexBuffer(0, gpuBuffer);
            renderpass.bindTexture("Sampler0", RENDER_TARGET_HOLDERS[0].view(), priv_gc());

            for (int i = 0; i < var2; i++) {
                GpuBuffer gpubuffer = LIST.get(i);
                renderpass.setUniform("GlassRegion", priv_ad(gpubuffer));
                renderpass.setUniform("GlassPanels", priv_bd(gpubuffer));
                renderpass.draw(0, 6);
            }
        } catch (Throwable var7) {
            if (renderpass != null) {
                try {
                    renderpass.close();
                } catch (Throwable var6) {
                    var7.addSuppressed(var6);
                }
            }

            throw var7;
        }

        if (renderpass != null) {
            renderpass.close();
        }
    }

    private static void priv_ic(int var0) {
        for (int i = 0; i < var0; i++) {
            int j = i * 4;
            priv_uc(
                FLOAT_VALUES[j],
                FLOAT_VALUES[j + 1],
                FLOAT_VALUES[j + 2],
                FLOAT_VALUES[j + 3],
                FLOAT_VALUES_2[j],
                FLOAT_VALUES_2[j + 1],
                FLOAT_VALUES_2[j + 2],
                FLOAT_VALUES_2[j + 3],
                FLOAT_VALUES_3[i],
                FLOAT_VALUES_4[i]
            );
        }
    }

    private static boolean priv_pc(CommandEncoder var0, GaussianBlur.Inner_m var1, int var2, float var3, float var4) {
        float f = 4.0F + var1.floatValue5;
        float f1 = Math.max(0.0F, var1.floatValue - f);
        float f2 = Math.max(0.0F, var1.floatValue2 - f);
        float f3 = Math.min(var3, var1.floatValue3 + f);
        float f4 = Math.min(var4, var1.floatValue4 + f);
        if (!(f3 <= f1) && !(f4 <= f2)) {
            GpuBuffer gpubuffer = priv_bbc(var2);
            BYTE_BUFFER.clear();
            priv_yc(BYTE_BUFFER, f1 / var3, 1.0F - f2 / var4, f3 / var3, 1.0F - f4 / var4);
            BYTE_BUFFER.flip();
            var0.writeToBuffer(priv_ad(gpubuffer), BYTE_BUFFER);
            BYTE_BUFFER.clear();
            priv_yc(BYTE_BUFFER, var3, var4, (float)Long.bitCount(var1.longValue), 0.0F);
            priv_wc(BYTE_BUFFER, var1.longValue);
            priv_lc(BYTE_BUFFER, var1.longValue);
            priv_mc(BYTE_BUFFER, var1.longValue);
            BYTE_BUFFER.flip();
            var0.writeToBuffer(priv_bd(gpubuffer), BYTE_BUFFER);
            return true;
        } else {
            return false;
        }
    }

    private static void priv_fc(int var0) {
        LIST_2.clear();

        for (int i = 0; i < var0; i++) {
            GaussianBlur.Inner_m gaussianblur$inner_m = new GaussianBlur.Inner_m(i);
            boolean flagx = true;

            while (flagx) {
                flagx = false;

                for (int j = LIST_2.size() - 1; j >= 0; j--) {
                    if (gaussianblur$inner_m.priv_ub(LIST_2.get(j), 8.0F)) {
                        gaussianblur$inner_m.priv_vb(LIST_2.remove(j));
                        flagx = true;
                    }
                }
            }

            LIST_2.add(gaussianblur$inner_m);
        }
    }

    private static void priv_uc(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9) {
        float f = Math.min(Math.min(var4, var5), Math.min(var6, var7));
        GlassBlurRenderer.requestGlass(var0, var1, var2, var3, f, 40.0F, var8, var9, 0.098F, 0.098F, 0.11F, 0.86F);
    }

    private static boolean priv_ec(int var0) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient != null && priv_td()) {
            Framebuffer framebuffer = minecraftclient.getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachmentView() != null) {
                int i = framebuffer.textureWidth;
                int j = framebuffer.textureHeight;
                float f = (float)minecraftclient.getWindow().getScaleFactor();
                float f1 = (float)i / f;
                float f2 = (float)j / f;
                if (i > 0 && j > 0 && !(f1 <= 0.0F) && !(f2 <= 0.0F)) {
                    GpuTextureView gputextureview = SceneSnapshot.ensureSnapshot(minecraftclient);
                    if (gputextureview == null) {
                        return false;
                    } else if (!priv_vc(gputextureview, i, j)) {
                        return false;
                    } else {
                        priv_fc(var0);
                        if (LIST_2.isEmpty()) {
                            return false;
                        } else {
                            CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
                            int k = 0;

                            for (GaussianBlur.Inner_m gaussianblur$inner_m : LIST_2) {
                                if (priv_pc(commandencoder, gaussianblur$inner_m, k, f1, f2)) {
                                    k++;
                                }
                            }

                            if (k == 0) {
                                return false;
                            } else {
                                priv_aac(commandencoder, framebuffer, k);
                                return true;
                            }
                        }
                    }
                } else {
                    return false;
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private GaussianBlur() {
    }

    public static void flush() {
        if (intValue != 0) {
            int i = intValue;
            intValue = 0;
            Batch2D.flushPending();
            boolean flagx = false;

            try {
                flagx = !flag2 && priv_ec(i);
            } catch (RuntimeException var3) {
                flag2 = true;
                ZelestaHud.LOGGER.error("[zelesta] hud glass disabled", var3);
            }

            if (!flagx) {
                if (!flag3) {
                    flag3 = true;
                    ZelestaHud.LOGGER.warn("[zelesta] hud glass pipeline unavailable, panels use the smoke fallback");
                }

                priv_ic(i);
            }
        }
    }

    public static void close() {
        for (int i = 0; i < 5; i++) {
            if (RENDER_TARGET_HOLDERS[i] != null) {
                RENDER_TARGET_HOLDERS[i].close();
                RENDER_TARGET_HOLDERS[i] = null;
            }
        }

        LIST.forEach(GpuBuffer::close);
        LIST.clear();
        if (gpuBuffer != null) {
            gpuBuffer.close();
            gpuBuffer = null;
        }

        gpuTextureView = null;
        longValue = -1L;
        flag = false;
        renderPipeline = null;
        intValue = 0;
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_m {
        private long longValue;
        private float floatValue;
        private float floatValue2;
        private float floatValue3;
        private float floatValue4;
        private float floatValue5;

        private void priv_vb(GaussianBlur.Inner_m var1) {
            this.longValue = this.longValue | var1.longValue;
            this.floatValue = Math.min(this.floatValue, var1.floatValue);
            this.floatValue2 = Math.min(this.floatValue2, var1.floatValue2);
            this.floatValue3 = Math.max(this.floatValue3, var1.floatValue3);
            this.floatValue4 = Math.max(this.floatValue4, var1.floatValue4);
            this.floatValue5 = Math.max(this.floatValue5, var1.floatValue5);
        }

        private boolean priv_ub(GaussianBlur.Inner_m var1, float var2) {
            var2 += Math.max(this.floatValue5, var1.floatValue5);
            return this.floatValue - var2 < var1.floatValue3
                && var1.floatValue - var2 < this.floatValue3
                && this.floatValue2 - var2 < var1.floatValue4
                && var1.floatValue2 - var2 < this.floatValue4;
        }

        private Inner_m(int var1) {
            this.longValue = 1L << var1;
            int i = var1 * 4;
            this.floatValue = GaussianBlur.FLOAT_VALUES[i];
            this.floatValue2 = GaussianBlur.FLOAT_VALUES[i + 1];
            this.floatValue3 = GaussianBlur.FLOAT_VALUES[i] + GaussianBlur.FLOAT_VALUES[i + 2];
            this.floatValue4 = GaussianBlur.FLOAT_VALUES[i + 1] + GaussianBlur.FLOAT_VALUES[i + 3];
            this.floatValue5 = GaussianBlur.FLOAT_VALUES_4[var1];
        }
    }
}
