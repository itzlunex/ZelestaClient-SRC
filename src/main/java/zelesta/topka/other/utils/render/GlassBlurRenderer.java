package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryUtil;
import zelesta.topka.other.screen.GlassUi;

@Environment(EnvType.CLIENT)
public final class GlassBlurRenderer {
    private static final int INT_VALUE = 64;
    private static final int INT_VALUE_2 = 4256;
    private static final int INT_VALUE_3 = 256;
    private static final int INT_VALUE_4 = 2;
    private static final float FLOAT_VALUE = 32.0F;
    private static final float FLOAT_VALUE_2 = 1.0F;
    private static final float FLOAT_VALUE_3 = 0.0F;
    private static final int INT_VALUE_5 = 64;
    private static final float FLOAT_VALUE_4 = 0.35F;
    private static final float FLOAT_VALUE_5 = 1.5F;
    private static RenderPipeline renderPipeline;
    private static RenderPipeline renderPipeline2;
    private static final List<GpuBuffer> LIST = new ArrayList<>();
    private static GpuBuffer gpuBuffer;
    private static GpuBuffer gpuBuffer2;
    private static GpuBuffer gpuBuffer3;
    private static ByteBuffer byteBuffer;
    private static GpuTexture gpuTexture;
    private static GpuTextureView gpuTextureView;
    private static GpuTexture gpuTexture2;
    private static GpuTextureView gpuTextureView2;
    private static int intValue;
    private static int intValue2;
    private static int intValue3;
    private static int intValue4;
    private static boolean flag;
    private static long longValue = -1L;
    private static float floatValue;
    private static final List<GlassBlurRenderer.Data_kx> LIST_2 = new ArrayList<>();

    private static GpuBuffer priv_osr(int var0) {
        while (LIST.size() <= var0) {
            int i = LIST.size();
            LIST.add(RenderSystem.getDevice().createBuffer(() -> "client:tint_glass_uniforms_" + i, 136, 4256L));
        }

        return LIST.get(var0);
    }

    private static void priv_ysr(
        CommandEncoder var0, GpuTextureView var1, GpuSampler var2, int var3, int var4, float var5, List<GlassBlurRenderer.Inner_jg> var6, float var7
    ) {
        if (renderPipeline2 != null && gpuBuffer != null && gpuBuffer2 != null && gpuTextureView != null && gpuTextureView2 != null) {
            float f = Math.max(var5, 0.0F) / 2.0F * (priv_guiScale() / 2.0F);
            if (f < 0.5F) {
                f = 0.5F;
            }

            int i = (int)Math.ceil((double)f) + 1;
            priv_aasr(var0, var1, gpuTextureView, var2, var3, var4, f, 1.0F, 0.0F, gpuBuffer, var6, var7, i);
            priv_aasr(var0, gpuTextureView, gpuTextureView2, var2, var3, var4, f, 0.0F, 1.0F, gpuBuffer2, var6, var7, 0);
        }
    }

    private static List<GlassBlurRenderer.Inner_jg> priv_vsr(List<GlassBlurRenderer.Data_kx> var0, float var1) {
        ArrayList arraylist = new ArrayList();

        for (int i = 0; i < var0.size(); i++) {
            GlassBlurRenderer.Inner_jg glassblurrenderer$inner_jg = new GlassBlurRenderer.Inner_jg(i, var0.get(i));
            boolean flagx = true;

            while (flagx) {
                flagx = false;

                for (int j = arraylist.size() - 1; j >= 0; j--) {
                    if (glassblurrenderer$inner_jg.priv_nsp((GlassBlurRenderer.Inner_jg)arraylist.get(j), var1)) {
                        glassblurrenderer$inner_jg.priv_ysp((GlassBlurRenderer.Inner_jg)arraylist.remove(j));
                        flagx = true;
                    }
                }
            }

            arraylist.add(glassblurrenderer$inner_jg);
        }

        return arraylist;
    }

    private static void priv_usr(int var0, float var1) {
        if (!LIST_2.isEmpty()) {
            Batch2D.flushPending();
            priv_bbsr();
            if (renderPipeline != null && renderPipeline2 != null && gpuBuffer != null && gpuBuffer2 != null && gpuBuffer3 != null) {
                MinecraftClient minecraftclient = MinecraftClient.getInstance();
                Framebuffer framebuffer = minecraftclient.getFramebuffer();
                if (framebuffer != null && framebuffer.getColorAttachment() != null) {
                    int i = framebuffer.textureWidth;
                    int j = framebuffer.textureHeight;
                    if (i > 0 && j > 0) {
                        GpuTextureView gputextureview = SceneSnapshot.ensureSnapshot(minecraftclient);
                        if (gputextureview == null) {
                            LIST_2.clear();
                        } else {
                            int k = Math.max(1, i / 2);
                            int l = Math.max(1, j / 2);
                            priv_msr(k, l);
                            float guiScale = priv_guiScale();
                            float i1 = (float)i / guiScale;
                            float j1 = (float)j / guiScale;
                            Matrix4f matrix4f = new Matrix4f().setOrtho(0.0F, i1, j1, 0.0F, -1000.0F, 1000.0F);
                            GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
                            CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();

                            try {
                                float f = 0.0F;
                                float f1 = 0.0F;

                                for (int k1 = 0; k1 < LIST_2.size(); k1++) {
                                    f = Math.max(f, LIST_2.get(k1).blurRadius());
                                    f1 = Math.max(f1, Math.abs(LIST_2.get(k1).smoothing()));
                                }

                                float f2 = f + 4.0F;
                                List<GlassBlurRenderer.Inner_jg> list = priv_vsr(LIST_2, 2.0F * (f2 + f1));
                                GpuTextureView gputextureview1 = gputextureview;
                                if (f > 0.5F) {
                                    if (longValue != SceneSnapshot.getFrameToken()) {
                                        floatValue = f;
                                        longValue = SceneSnapshot.getFrameToken();
                                    }

                                    priv_ysr(commandencoder, gputextureview, gpusampler, k, l, floatValue, list, f2 + 32.0F);
                                    if (gpuTextureView2 != null) {
                                        gputextureview1 = gpuTextureView2;
                                    }
                                }

                                int l1 = 0;

                                for (GlassBlurRenderer.Inner_jg glassblurrenderer$inner_jg : list) {
                                    if (priv_gsr(commandencoder, priv_osr(l1), matrix4f, i1, j1, LIST_2, glassblurrenderer$inner_jg, f2, f1, var0, var1)) {
                                        l1++;
                                    }
                                }

                                priv_fsr(commandencoder, framebuffer, gputextureview1, gpusampler, l1);
                            } catch (Exception var25) {
                            } finally {
                                LIST_2.clear();
                            }
                        }
                    } else {
                        LIST_2.clear();
                    }
                } else {
                    LIST_2.clear();
                }
            } else {
                LIST_2.clear();
            }
        }
    }

    private static void priv_wsr(ByteBuffer var0, float var1, float var2, float var3, float var4) {
        var0.putFloat(var1).putFloat(var2).putFloat(var3).putFloat(var4);
    }

    public static void drawWindow(
        float var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7, int var8, float var9, float var10
    ) {
        flush();
        requestOverlayGlass(
            var0,
            var1,
            var2,
            var3,
            var4,
            var5,
            var6,
            0.0F,
            (float)(var7 >> 16 & 0xFF) / 255.0F,
            (float)(var7 >> 8 & 0xFF) / 255.0F,
            (float)(var7 & 0xFF) / 255.0F,
            var9
        );
        priv_usr(var8, var10 * priv_overlayToGui());
    }

    private static void priv_msr(int var0, int var1) {
        if (gpuTexture == null || gpuTexture2 == null || var0 != intValue3 || var1 != intValue4) {
            priv_nsr();
            byte b0 = 12;
            gpuTexture = RenderSystem.getDevice().createTexture(() -> "client:tint_blur_sep_a", b0, TextureFormat.RGBA8, var0, var1, 1, 1);
            gpuTextureView = RenderSystem.getDevice().createTextureView(gpuTexture);
            gpuTexture2 = RenderSystem.getDevice().createTexture(() -> "client:tint_blur_sep_b", b0, TextureFormat.RGBA8, var0, var1, 1, 1);
            gpuTextureView2 = RenderSystem.getDevice().createTextureView(gpuTexture2);
            intValue3 = var0;
            intValue4 = var1;
        }
    }

    private static boolean priv_gsr(
        CommandEncoder var0,
        GpuBuffer var1,
        Matrix4f var2,
        float var3,
        float var4,
        List<GlassBlurRenderer.Data_kx> var5,
        GlassBlurRenderer.Inner_jg var6,
        float var7,
        float var8,
        int var9,
        float var10
    ) {
        float f = Math.max(0.0F, var6.floatValue - var7);
        float f1 = Math.max(0.0F, var6.floatValue2 - var7);
        float f2 = Math.min(var3, var6.floatValue3 + var7) - f;
        float f3 = Math.min(var4, var6.floatValue4 + var7) - f1;
        if (!(f2 <= 0.0F) && !(f3 <= 0.0F)) {
            ByteBuffer bytebuffer = priv_lsr(4256);
            bytebuffer.clear();
            var2.get(bytebuffer);
            bytebuffer.position(64);
            bytebuffer.putFloat(f).putFloat(f1).putFloat(f2).putFloat(f3);
            bytebuffer.putFloat(var3).putFloat(var4).putFloat(1.0F / var3).putFloat(1.0F / var4);
            boolean flagx = GlassUi.isSmokeGlass();
            boolean flag1 = !flagx && GlassUi.hasGlassOutline();
            bytebuffer.putFloat(flagx ? 0.35F : 1.0F).putFloat(var8).putFloat(0.0F).putFloat(9.0F);
            bytebuffer.putFloat((float)Long.bitCount(var6.longValue)).putFloat(1.0F).putFloat(0.0F).putFloat(flag1 ? 1.0F : 0.0F);
            bytebuffer.putFloat(1.0F).putFloat(1.0F).putFloat(flagx ? 0.0F : 0.35F).putFloat(flagx ? 1.5F : 0.0F);
            priv_wsr(bytebuffer, (float)(var9 >> 16 & 0xFF) / 255.0F, (float)(var9 >> 8 & 0xFF) / 255.0F, (float)(var9 & 0xFF) / 255.0F, var10);
            long i = var6.longValue;
            priv_psr(bytebuffer, var5, i, var1x -> priv_wsr(bytebuffer, var1x.x(), var1x.y(), var1x.width(), var1x.height()));
            priv_psr(bytebuffer, var5, i, var1x -> priv_wsr(bytebuffer, var1x.multiply(), var1x.blurRadius(), var1x.alpha(), var1x.smoothing()));
            priv_psr(bytebuffer, var5, i, var1x -> priv_wsr(bytebuffer, var1x.red(), var1x.green(), var1x.blue(), var1x.tintAlpha()));
            priv_psr(bytebuffer, var5, i, var1x -> priv_wsr(bytebuffer, var1x.topLeft(), var1x.topRight(), var1x.bottomRight(), var1x.bottomLeft()));
            bytebuffer.flip();
            var0.writeToBuffer(var1.slice(0L, (long)bytebuffer.remaining()), bytebuffer);
            return true;
        } else {
            return false;
        }
    }

    private static void priv_fsr(CommandEncoder var0, Framebuffer var1, GpuTextureView var2, GpuSampler var3, int var4) {
        if (var4 != 0) {
            RenderPass renderpass = var0.createRenderPass(
                () -> "client:tint_glass_pass", var1.getColorAttachmentView(), OptionalInt.empty(), var1.getDepthAttachmentView(), OptionalDouble.empty()
            );

            try {
                RenderStateGuard.apply(renderpass);
                renderpass.setPipeline(renderPipeline);
                renderpass.setVertexBuffer(0, gpuBuffer3);
                renderpass.bindTexture("Sampler0", var2, var3);

                for (int i = 0; i < var4; i++) {
                    renderpass.setUniform("Uniforms", LIST.get(i));
                    renderpass.draw(0, 6);
                }
            } catch (Throwable var9) {
                if (renderpass != null) {
                    try {
                        renderpass.close();
                    } catch (Throwable var8) {
                        var9.addSuppressed(var8);
                    }
                }

                throw var9;
            }

            if (renderpass != null) {
                renderpass.close();
            }
        }
    }

    private static void priv_nsr() {
        if (gpuTextureView != null) {
            gpuTextureView.close();
            gpuTextureView = null;
        }

        if (gpuTextureView2 != null) {
            gpuTextureView2.close();
            gpuTextureView2 = null;
        }

        if (gpuTexture != null) {
            gpuTexture.close();
            gpuTexture = null;
        }

        if (gpuTexture2 != null) {
            gpuTexture2.close();
            gpuTexture2 = null;
        }
    }

    private static void priv_aasr(
        CommandEncoder var0,
        GpuTextureView var1,
        GpuTextureView var2,
        GpuSampler var3,
        int var4,
        int var5,
        float var6,
        float var7,
        float var8,
        GpuBuffer var9,
        List<GlassBlurRenderer.Inner_jg> var10,
        float var11,
        int var12
    ) {
        ByteBuffer bytebuffer = priv_lsr(256);
        bytebuffer.clear();
        bytebuffer.putFloat(1.0F / (float)var4).putFloat(1.0F / (float)var5).putFloat(var7).putFloat(var8);
        bytebuffer.putFloat(var6).putFloat(0.0F).putFloat(0.0F).putFloat(0.0F);
        bytebuffer.flip();
        var0.writeToBuffer(var9.slice(0L, (long)bytebuffer.remaining()), bytebuffer);
        RenderPass renderpass = var0.createRenderPass(() -> "client:tint_separable_blur", var2, OptionalInt.empty());

        try {
            renderpass.setPipeline(renderPipeline2);
            renderpass.setVertexBuffer(0, gpuBuffer3);
            renderpass.setUniform("Uniforms", var9);
            renderpass.bindTexture("Sampler0", var1, var3);

            float scale = priv_guiScale() / 2.0F;

            for (GlassBlurRenderer.Inner_jg glassblurrenderer$inner_jg : var10) {
                int i = Math.clamp((long)((int)Math.floor((double)((glassblurrenderer$inner_jg.floatValue - var11) * scale))), 0, var4);
                int j = Math.clamp((long)((int)Math.ceil((double)((glassblurrenderer$inner_jg.floatValue3 + var11) * scale))), 0, var4);
                int k = Math.clamp((long)((int)Math.floor((double)((glassblurrenderer$inner_jg.floatValue2 - var11) * scale)) - var12), 0, var5);
                int l = Math.clamp((long)((int)Math.ceil((double)((glassblurrenderer$inner_jg.floatValue4 + var11) * scale)) + var12), 0, var5);
                if (j > i && l > k) {
                    renderpass.enableScissor(i, var5 - l, j - i, l - k);
                    renderpass.draw(0, 6);
                }
            }
        } catch (Throwable var22) {
            if (renderpass != null) {
                try {
                    renderpass.close();
                } catch (Throwable var21) {
                    var22.addSuppressed(var21);
                }
            }

            throw var22;
        }

        if (renderpass != null) {
            renderpass.close();
        }
    }

    private static void priv_bbsr() {
        if (!flag) {
            try {
                renderPipeline2 = RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[0])
                        .withLocation(Identifier.of("client", "pipeline/blur_separable"))
                        .withVertexShader(Identifier.of("client", "core/blur_separable"))
                        .withFragmentShader(Identifier.of("client", "core/blur_separable"))
                        .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
                        .withUniform("Uniforms", UniformType.UNIFORM_BUFFER)
                        .withSampler("Sampler0")
                        .withBlend(BlendFunction.TRANSLUCENT)
                        .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                        .withDepthWrite(false)
                        .withCull(false)
                        .build()
                );
                renderPipeline = RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[0])
                        .withLocation(Identifier.of("client", "pipeline/tint_glass"))
                        .withVertexShader(Identifier.of("client", "core/tint_glass"))
                        .withFragmentShader(Identifier.of("client", "core/tint_glass"))
                        .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
                        .withUniform("Uniforms", UniformType.UNIFORM_BUFFER)
                        .withSampler("Sampler0")
                        .withBlend(BlendFunction.TRANSLUCENT)
                        .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                        .withDepthWrite(false)
                        .withCull(false)
                        .build()
                );
                gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:tint_separable_blur_h", 136, 256L);
                gpuBuffer2 = RenderSystem.getDevice().createBuffer(() -> "client:tint_separable_blur_v", 136, 256L);
                ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
                bytebuffer.putInt(0);
                bytebuffer.flip();
                gpuBuffer3 = RenderSystem.getDevice().createBuffer(() -> "client:tint_dummy_vertex", 32, bytebuffer);
                MemoryUtil.memFree(bytebuffer);
                priv_lsr(4256);
                flag = true;
            } catch (Exception var1) {
            }
        }
    }

    private static ByteBuffer priv_lsr(int var0) {
        if (byteBuffer == null || byteBuffer.capacity() < var0) {
            if (byteBuffer != null) {
                MemoryUtil.memFree(byteBuffer);
            }

            byteBuffer = MemoryUtil.memAlloc(var0);
        }

        return byteBuffer;
    }

    private static void priv_psr(ByteBuffer var0, List<GlassBlurRenderer.Data_kx> var1, long var2, Consumer<GlassBlurRenderer.Data_kx> var4) {
        int i = 0;

        for (long j = var2; j != 0L; j &= j - 1L) {
            var4.accept(var1.get(Long.numberOfTrailingZeros(j)));
            i++;
        }

        while (i < 64) {
            priv_wsr(var0, 0.0F, 0.0F, 0.0F, 0.0F);
            i++;
        }
    }

    private GlassBlurRenderer() {
    }

    private static float priv_guiScale() {
        return Math.max(1.0F, (float)MinecraftClient.getInstance().getWindow().getScaleFactor());
    }

    private static float priv_overlayToGui() {
        return 2.0F / priv_guiScale();
    }

    public static void requestOverlayGlass(
        float x, float y, float width, float height, float radius, float blur, float alpha, float smoothing, float red, float green, float blue, float tintAlpha
    ) {
        float f = priv_overlayToGui();
        requestGlass(x * f, y * f, width * f, height * f, radius * f, blur * f, alpha, smoothing * f, red, green, blue, tintAlpha);
    }

    public static void shutdown() {
        for (GpuBuffer gpubuffer : LIST) {
            gpubuffer.close();
        }

        LIST.clear();
        if (gpuBuffer != null) {
            gpuBuffer.close();
            gpuBuffer = null;
        }

        if (gpuBuffer2 != null) {
            gpuBuffer2.close();
            gpuBuffer2 = null;
        }

        if (gpuBuffer3 != null) {
            gpuBuffer3.close();
            gpuBuffer3 = null;
        }

        priv_nsr();
        if (byteBuffer != null) {
            MemoryUtil.memFree(byteBuffer);
            byteBuffer = null;
        }

        LIST_2.clear();
        intValue = 0;
        intValue2 = 0;
        intValue3 = 0;
        intValue4 = 0;
        flag = false;
    }

    public static void flush() {
        priv_usr(0, 0.0F);
    }

    public static boolean hasPending() {
        return !LIST_2.isEmpty();
    }

    public static void requestMultiplyGlass(
        float var0,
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
        float var12,
        float var13
    ) {
        if (!(var9 <= 0.001F) && !(var2 <= 0.0F) && !(var3 <= 0.0F)) {
            if (LIST_2.size() >= 64) {
                flush();
            }

            float f = Math.min(var2, var3) * 0.5F;
            LIST_2.add(
                new GlassBlurRenderer.Data_kx(
                    var0,
                    var1,
                    var2,
                    var3,
                    Math.min(var4, f),
                    Math.min(var5, f),
                    Math.min(var6, f),
                    Math.min(var7, f),
                    var8,
                    var9,
                    var10,
                    var11,
                    var12,
                    var13,
                    1.0F,
                    1.0F
                )
            );
        }
    }

    public static void markNewFrame() {
        SceneSnapshot.markNewFrame();
    }

    public static void requestGlass(
        float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11
    ) {
        if (!(var6 <= 0.001F) && !(var2 <= 0.0F) && !(var3 <= 0.0F)) {
            if (LIST_2.size() >= 64) {
                flush();
            }

            float f = Math.min(var4, Math.min(var2, var3) * 0.5F);
            LIST_2.add(new GlassBlurRenderer.Data_kx(var0, var1, var2, var3, f, f, f, f, var5, var6, var7, var8, var9, var10, var11, 0.0F));
        }
    }

    public static void requestGlass(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        requestGlass(var0, var1, var2, var3, var4, var5, var6, var7, 0.0F, 0.0F, 0.0F, var8);
    }

    public static void requestGlass(
        float var0,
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
        float var12,
        float var13,
        float var14
    ) {
        if (!(var9 <= 0.001F) && !(var2 <= 0.0F) && !(var3 <= 0.0F)) {
            if (LIST_2.size() >= 64) {
                flush();
            }

            LIST_2.add(new GlassBlurRenderer.Data_kx(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, 0.0F));
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_kx(
        float x,
        float y,
        float width,
        float height,
        float topLeft,
        float topRight,
        float bottomRight,
        float bottomLeft,
        float blurRadius,
        float alpha,
        float smoothing,
        float red,
        float green,
        float blue,
        float tintAlpha,
        float multiply
    ) {
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_jg {
        private long longValue;
        private float floatValue;
        private float floatValue2;
        private float floatValue3;
        private float floatValue4;

        private void priv_ysp(GlassBlurRenderer.Inner_jg var1) {
            this.longValue = this.longValue | var1.longValue;
            this.floatValue = Math.min(this.floatValue, var1.floatValue);
            this.floatValue2 = Math.min(this.floatValue2, var1.floatValue2);
            this.floatValue3 = Math.max(this.floatValue3, var1.floatValue3);
            this.floatValue4 = Math.max(this.floatValue4, var1.floatValue4);
        }

        private boolean priv_nsp(GlassBlurRenderer.Inner_jg var1, float var2) {
            return this.floatValue - var2 < var1.floatValue3
                && var1.floatValue - var2 < this.floatValue3
                && this.floatValue2 - var2 < var1.floatValue4
                && var1.floatValue2 - var2 < this.floatValue4;
        }

        private Inner_jg(int var1, GlassBlurRenderer.Data_kx var2) {
            this.longValue = 1L << var1;
            this.floatValue = var2.x();
            this.floatValue2 = var2.y();
            this.floatValue3 = var2.x() + var2.width();
            this.floatValue4 = var2.y() + var2.height();
        }
    }
}
