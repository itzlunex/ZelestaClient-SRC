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
    private static GpuBuffer buffer;
    private static GpuBuffer buffer2;
    private static GpuBuffer buffer3;
    private static ByteBuffer byteBuffer;
    private static GpuTexture texture;
    private static GpuTextureView textureView;
    private static GpuTexture texture2;
    private static GpuTextureView textureView2;
    private static int intValue;
    private static int intValue2;
    private static int halfTextureWidth;
    private static int halfTextureHeight;
    private static boolean flag;
    private static long frameToken = -1L;
    private static float floatValue;
    private static final List<GlassBlurRenderer.Data_kx> LIST_2 = new ArrayList<>();

    private static GpuBuffer uniformBuffer(int var0) {
        while (LIST.size() <= var0) {
            int i = LIST.size();
            LIST.add(RenderSystem.getDevice().createBuffer(() -> "client:tint_glass_uniforms_" + i, 136, 4256L));
        }

        return LIST.get(var0);
    }

    private static void drawBlurPass(
        CommandEncoder commandEncoder, GpuTextureView textureView3, GpuSampler gpuSampler, int halfTextureWidth, int halfTextureHeight, float var5, List<GlassBlurRenderer.Inner_jg> list, float var7
    ) {
        if (renderPipeline2 != null && buffer != null && buffer2 != null && textureView != null && textureView2 != null) {
            float f = Math.max(var5, 0.0F) / 2.0F * (guiScale() / 2.0F);
            if (f < 0.5F) {
                f = 0.5F;
            }

            int i = (int)Math.ceil((double)f) + 1;
            drawCopyPass(commandEncoder, textureView3, textureView, gpuSampler, halfTextureWidth, halfTextureHeight, f, 1.0F, 0.0F, buffer, list, var7, i);
            drawCopyPass(commandEncoder, textureView, textureView2, gpuSampler, halfTextureWidth, halfTextureHeight, f, 0.0F, 1.0F, buffer2, list, var7, 0);
        }
    }

    private static List<GlassBlurRenderer.Inner_jg> mergeRegions(List<GlassBlurRenderer.Data_kx> list, float var1) {
        ArrayList list2 = new ArrayList();

        for (int i = 0; i < list.size(); i++) {
            GlassBlurRenderer.Inner_jg inner = new GlassBlurRenderer.Inner_jg(i, list.get(i));
            boolean flagx = true;

            while (flagx) {
                flagx = false;

                for (int j = list2.size() - 1; j >= 0; j--) {
                    if (inner.overlaps((GlassBlurRenderer.Inner_jg)list2.get(j), var1)) {
                        inner.merge((GlassBlurRenderer.Inner_jg)list2.remove(j));
                        flagx = true;
                    }
                }
            }

            list2.add(inner);
        }

        return list2;
    }

    private static void renderPanels(int to, float var1) {
        if (!LIST_2.isEmpty()) {
            Batch2D.flushPending();
            ensurePipelines();
            if (renderPipeline != null && renderPipeline2 != null && buffer != null && buffer2 != null && buffer3 != null) {
                MinecraftClient client = MinecraftClient.getInstance();
                Framebuffer framebuffer = client.getFramebuffer();
                if (framebuffer != null && framebuffer.getColorAttachment() != null) {
                    int textureWidth = framebuffer.textureWidth;
                    int textureHeight = framebuffer.textureHeight;
                    if (textureWidth > 0 && textureHeight > 0) {
                        GpuTextureView textureView = SceneSnapshot.ensureSnapshot(client);
                        if (textureView == null) {
                            LIST_2.clear();
                        } else {
                            int halfTextureWidth = Math.max(1, textureWidth / 2);
                            int halfTextureHeight = Math.max(1, textureHeight / 2);
                            ensureTextures(halfTextureWidth, halfTextureHeight);
                            float guiScale = guiScale();
                            float i1 = (float)textureWidth / guiScale;
                            float j1 = (float)textureHeight / guiScale;
                            Matrix4f matrix = new Matrix4f().setOrtho(0.0F, i1, j1, 0.0F, -1000.0F, 1000.0F);
                            GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
                            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();

                            try {
                                float f = 0.0F;
                                float f1 = 0.0F;

                                for (int k1 = 0; k1 < LIST_2.size(); k1++) {
                                    f = Math.max(f, LIST_2.get(k1).blurRadius());
                                    f1 = Math.max(f1, Math.abs(LIST_2.get(k1).smoothing()));
                                }

                                float f2 = f + 4.0F;
                                List<GlassBlurRenderer.Inner_jg> list = mergeRegions(LIST_2, 2.0F * (f2 + f1));
                                GpuTextureView textureView3 = textureView;
                                if (f > 0.5F) {
                                    if (frameToken != SceneSnapshot.getFrameToken()) {
                                        floatValue = f;
                                        frameToken = SceneSnapshot.getFrameToken();
                                    }

                                    drawBlurPass(commandEncoder, textureView, gpuSampler, halfTextureWidth, halfTextureHeight, floatValue, list, f2 + 32.0F);
                                    if (textureView2 != null) {
                                        textureView3 = textureView2;
                                    }
                                }

                                int l1 = 0;

                                for (GlassBlurRenderer.Inner_jg inner : list) {
                                    if (drawPanels(commandEncoder, uniformBuffer(l1), matrix, i1, j1, LIST_2, inner, f2, f1, to, var1)) {
                                        l1++;
                                    }
                                }

                                drawFullscreen(commandEncoder, framebuffer, textureView3, gpuSampler, l1);
                            } catch (Exception exception) {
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

    private static void putVector(ByteBuffer buffer, float var1, float var2, float var3, float var4) {
        buffer.putFloat(var1).putFloat(var2).putFloat(var3).putFloat(var4);
    }

    public static void drawWindow(
        float x, float y, float width, float height, float radius, float blur, float alpha, int surface, int to, float tintAlpha, float var10
    ) {
        flush();
        requestOverlayGlass(
            x,
            y,
            width,
            height,
            radius,
            blur,
            alpha,
            0.0F,
            (float)(surface >> 16 & 0xFF) / 255.0F,
            (float)(surface >> 8 & 0xFF) / 255.0F,
            (float)(surface & 0xFF) / 255.0F,
            tintAlpha
        );
        renderPanels(to, var10 * guiUnit());
    }

    private static void ensureTextures(int halfTextureWidth2, int halfTextureHeight2) {
        if (texture == null || texture2 == null || halfTextureWidth2 != halfTextureWidth || halfTextureHeight2 != halfTextureHeight) {
            closeTextures();
            byte b0 = 12;
            texture = RenderSystem.getDevice().createTexture(() -> "client:tint_blur_sep_a", b0, TextureFormat.RGBA8, halfTextureWidth2, halfTextureHeight2, 1, 1);
            textureView = RenderSystem.getDevice().createTextureView(texture);
            texture2 = RenderSystem.getDevice().createTexture(() -> "client:tint_blur_sep_b", b0, TextureFormat.RGBA8, halfTextureWidth2, halfTextureHeight2, 1, 1);
            textureView2 = RenderSystem.getDevice().createTextureView(texture2);
            halfTextureWidth = halfTextureWidth2;
            halfTextureHeight = halfTextureHeight2;
        }
    }

    private static boolean drawPanels(
        CommandEncoder commandEncoder,
        GpuBuffer gpuBuffer,
        Matrix4f matrix,
        float var3,
        float var4,
        List<GlassBlurRenderer.Data_kx> list,
        GlassBlurRenderer.Inner_jg inner,
        float var7,
        float var8,
        int to,
        float var10
    ) {
        float f = Math.max(0.0F, inner.floatValue2 - var7);
        float f1 = Math.max(0.0F, inner.floatValue3 - var7);
        float f2 = Math.min(var3, inner.floatValue4 + var7) - f;
        float f3 = Math.min(var4, inner.floatValue5 + var7) - f1;
        if (!(f2 <= 0.0F) && !(f3 <= 0.0F)) {
            ByteBuffer buffer = uniformData(4256);
            buffer.clear();
            matrix.get(buffer);
            buffer.position(64);
            buffer.putFloat(f).putFloat(f1).putFloat(f2).putFloat(f3);
            buffer.putFloat(var3).putFloat(var4).putFloat(1.0F / var3).putFloat(1.0F / var4);
            boolean isSmokeGlass = GlassUi.isSmokeGlass();
            boolean flag1 = !isSmokeGlass && GlassUi.hasGlassOutline();
            buffer.putFloat(isSmokeGlass ? 0.35F : 1.0F).putFloat(var8).putFloat(0.0F).putFloat(9.0F);
            buffer.putFloat((float)Long.bitCount(inner.longValue)).putFloat(1.0F).putFloat(0.0F).putFloat(flag1 ? 1.0F : 0.0F);
            buffer.putFloat(1.0F).putFloat(1.0F).putFloat(isSmokeGlass ? 0.0F : 0.35F).putFloat(isSmokeGlass ? 1.5F : 0.0F);
            putVector(buffer, (float)(to >> 16 & 0xFF) / 255.0F, (float)(to >> 8 & 0xFF) / 255.0F, (float)(to & 0xFF) / 255.0F, var10);
            long i = inner.longValue;
            forEachSelected(buffer, list, i, data -> putVector(buffer, data.x(), data.y(), data.width(), data.height()));
            forEachSelected(buffer, list, i, data -> putVector(buffer, data.multiply(), data.blurRadius(), data.alpha(), data.smoothing()));
            forEachSelected(buffer, list, i, data -> putVector(buffer, data.red(), data.green(), data.blue(), data.tintAlpha()));
            forEachSelected(buffer, list, i, data -> putVector(buffer, data.topLeft(), data.topRight(), data.bottomRight(), data.bottomLeft()));
            buffer.flip();
            commandEncoder.writeToBuffer(gpuBuffer.slice(0L, (long)buffer.remaining()), buffer);
            return true;
        } else {
            return false;
        }
    }

    private static void drawFullscreen(CommandEncoder commandEncoder, Framebuffer framebuffer, GpuTextureView textureView, GpuSampler gpuSampler, int var4) {
        if (var4 != 0) {
            RenderPass renderPass = commandEncoder.createRenderPass(
                () -> "client:tint_glass_pass", framebuffer.getColorAttachmentView(), OptionalInt.empty(), framebuffer.getDepthAttachmentView(), OptionalDouble.empty()
            );

            try {
                RenderStateGuard.apply(renderPass);
                renderPass.setPipeline(renderPipeline);
                renderPass.setVertexBuffer(0, buffer3);
                renderPass.bindTexture("Sampler0", textureView, gpuSampler);

                for (int i = 0; i < var4; i++) {
                    renderPass.setUniform("Uniforms", LIST.get(i));
                    renderPass.draw(0, 6);
                }
            } catch (Throwable throwable) {
                if (renderPass != null) {
                    try {
                        renderPass.close();
                    } catch (Throwable throwable2) {
                        throwable.addSuppressed(throwable2);
                    }
                }

                throw throwable;
            }

            if (renderPass != null) {
                renderPass.close();
            }
        }
    }

    private static void closeTextures() {
        if (textureView != null) {
            textureView.close();
            textureView = null;
        }

        if (textureView2 != null) {
            textureView2.close();
            textureView2 = null;
        }

        if (texture != null) {
            texture.close();
            texture = null;
        }

        if (texture2 != null) {
            texture2.close();
            texture2 = null;
        }
    }

    private static void drawCopyPass(
        CommandEncoder commandEncoder,
        GpuTextureView textureView,
        GpuTextureView textureView2,
        GpuSampler gpuSampler,
        int halfTextureWidth,
        int halfTextureHeight,
        float var6,
        float var7,
        float var8,
        GpuBuffer buffer,
        List<GlassBlurRenderer.Inner_jg> list,
        float var11,
        int var12
    ) {
        ByteBuffer buffer2 = uniformData(256);
        buffer2.clear();
        buffer2.putFloat(1.0F / (float)halfTextureWidth).putFloat(1.0F / (float)halfTextureHeight).putFloat(var7).putFloat(var8);
        buffer2.putFloat(var6).putFloat(0.0F).putFloat(0.0F).putFloat(0.0F);
        buffer2.flip();
        commandEncoder.writeToBuffer(buffer.slice(0L, (long)buffer2.remaining()), buffer2);
        RenderPass renderPass = commandEncoder.createRenderPass(() -> "client:tint_separable_blur", textureView2, OptionalInt.empty());

        try {
            renderPass.setPipeline(renderPipeline2);
            renderPass.setVertexBuffer(0, buffer3);
            renderPass.setUniform("Uniforms", buffer);
            renderPass.bindTexture("Sampler0", textureView, gpuSampler);

            float scale = guiScale() / 2.0F;

            for (GlassBlurRenderer.Inner_jg inner : list) {
                int clamped = Math.clamp((long)((int)Math.floor((double)((inner.floatValue2 - var11) * scale))), 0, halfTextureWidth);
                int clamped2 = Math.clamp((long)((int)Math.ceil((double)((inner.floatValue4 + var11) * scale))), 0, halfTextureWidth);
                int clamped3 = Math.clamp((long)((int)Math.floor((double)((inner.floatValue3 - var11) * scale)) - var12), 0, halfTextureHeight);
                int clamped4 = Math.clamp((long)((int)Math.ceil((double)((inner.floatValue5 + var11) * scale)) + var12), 0, halfTextureHeight);
                if (clamped2 > clamped && clamped4 > clamped3) {
                    renderPass.enableScissor(clamped, halfTextureHeight - clamped4, clamped2 - clamped, clamped4 - clamped3);
                    renderPass.draw(0, 6);
                }
            }
        } catch (Throwable throwable) {
            if (renderPass != null) {
                try {
                    renderPass.close();
                } catch (Throwable throwable2) {
                    throwable.addSuppressed(throwable2);
                }
            }

            throw throwable;
        }

        if (renderPass != null) {
            renderPass.close();
        }
    }

    private static void ensurePipelines() {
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
                buffer = RenderSystem.getDevice().createBuffer(() -> "client:tint_separable_blur_h", 136, 256L);
                buffer2 = RenderSystem.getDevice().createBuffer(() -> "client:tint_separable_blur_v", 136, 256L);
                ByteBuffer buffer = MemoryUtil.memAlloc(4);
                buffer.putInt(0);
                buffer.flip();
                buffer3 = RenderSystem.getDevice().createBuffer(() -> "client:tint_dummy_vertex", 32, buffer);
                MemoryUtil.memFree(buffer);
                uniformData(4256);
                flag = true;
            } catch (Exception exception) {
            }
        }
    }

    private static ByteBuffer uniformData(int var0) {
        if (byteBuffer == null || byteBuffer.capacity() < var0) {
            if (byteBuffer != null) {
                MemoryUtil.memFree(byteBuffer);
            }

            byteBuffer = MemoryUtil.memAlloc(var0);
        }

        return byteBuffer;
    }

    private static void forEachSelected(ByteBuffer buffer, List<GlassBlurRenderer.Data_kx> list, long var2, Consumer<GlassBlurRenderer.Data_kx> consumer) {
        int i = 0;

        for (long j = var2; j != 0L; j &= j - 1L) {
            consumer.accept(list.get(Long.numberOfTrailingZeros(j)));
            i++;
        }

        while (i < 64) {
            putVector(buffer, 0.0F, 0.0F, 0.0F, 0.0F);
            i++;
        }
    }

    private GlassBlurRenderer() {
    }

    private static float guiScale() {
        return Math.max(1.0F, (float)MinecraftClient.getInstance().getWindow().getScaleFactor());
    }

    private static float guiUnit() {
        return 2.0F / guiScale();
    }

    public static void requestOverlayGlass(
        float x, float y, float width, float height, float radius, float blur, float alpha, float smoothing, float red, float green, float blue, float tintAlpha
    ) {
        float guiUnit = guiUnit();
        requestGlass(x * guiUnit, y * guiUnit, width * guiUnit, height * guiUnit, radius * guiUnit, blur * guiUnit, alpha, smoothing * guiUnit, red, green, blue, tintAlpha);
    }

    public static void shutdown() {
        for (GpuBuffer gpuBuffer : LIST) {
            gpuBuffer.close();
        }

        LIST.clear();
        if (buffer != null) {
            buffer.close();
            buffer = null;
        }

        if (buffer2 != null) {
            buffer2.close();
            buffer2 = null;
        }

        if (buffer3 != null) {
            buffer3.close();
            buffer3 = null;
        }

        closeTextures();
        if (byteBuffer != null) {
            MemoryUtil.memFree(byteBuffer);
            byteBuffer = null;
        }

        LIST_2.clear();
        intValue = 0;
        intValue2 = 0;
        halfTextureWidth = 0;
        halfTextureHeight = 0;
        flag = false;
    }

    public static void flush() {
        renderPanels(0, 0.0F);
    }

    public static boolean hasPending() {
        return !LIST_2.isEmpty();
    }

    public static void requestMultiplyGlass(
        float x,
        float y,
        float width,
        float height,
        float var4,
        float var5,
        float var6,
        float var7,
        float blurRadius,
        float alpha,
        float smoothing,
        float red,
        float green,
        float blue
    ) {
        if (!(alpha <= 0.001F) && !(width <= 0.0F) && !(height <= 0.0F)) {
            if (LIST_2.size() >= 64) {
                flush();
            }

            float f = Math.min(width, height) * 0.5F;
            LIST_2.add(
                new GlassBlurRenderer.Data_kx(
                    x,
                    y,
                    width,
                    height,
                    Math.min(var4, f),
                    Math.min(var5, f),
                    Math.min(var6, f),
                    Math.min(var7, f),
                    blurRadius,
                    alpha,
                    smoothing,
                    red,
                    green,
                    blue,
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
        float x, float y, float width, float height, float radius, float blurRadius, float alpha, float smoothing, float red, float green, float blue, float tintAlpha
    ) {
        if (!(alpha <= 0.001F) && !(width <= 0.0F) && !(height <= 0.0F)) {
            if (LIST_2.size() >= 64) {
                flush();
            }

            float f = Math.min(radius, Math.min(width, height) * 0.5F);
            LIST_2.add(new GlassBlurRenderer.Data_kx(x, y, width, height, f, f, f, f, blurRadius, alpha, smoothing, red, green, blue, tintAlpha, 0.0F));
        }
    }

    public static void requestGlass(float x, float y, float width, float height, float radius, float blurRadius, float getAlpha, float smoothing, float tintAlpha) {
        requestGlass(x, y, width, height, radius, blurRadius, getAlpha, smoothing, 0.0F, 0.0F, 0.0F, tintAlpha);
    }

    public static void requestGlass(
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
        float tintAlpha
    ) {
        if (!(alpha <= 0.001F) && !(width <= 0.0F) && !(height <= 0.0F)) {
            if (LIST_2.size() >= 64) {
                flush();
            }

            LIST_2.add(new GlassBlurRenderer.Data_kx(x, y, width, height, topLeft, topRight, bottomRight, bottomLeft, blurRadius, alpha, smoothing, red, green, blue, tintAlpha, 0.0F));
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
        private float floatValue2;
        private float floatValue3;
        private float floatValue4;
        private float floatValue5;

        private void merge(GlassBlurRenderer.Inner_jg inner) {
            this.longValue = this.longValue | inner.longValue;
            this.floatValue2 = Math.min(this.floatValue2, inner.floatValue2);
            this.floatValue3 = Math.min(this.floatValue3, inner.floatValue3);
            this.floatValue4 = Math.max(this.floatValue4, inner.floatValue4);
            this.floatValue5 = Math.max(this.floatValue5, inner.floatValue5);
        }

        private boolean overlaps(GlassBlurRenderer.Inner_jg inner, float var2) {
            return this.floatValue2 - var2 < inner.floatValue4
                && inner.floatValue2 - var2 < this.floatValue4
                && this.floatValue3 - var2 < inner.floatValue5
                && inner.floatValue3 - var2 < this.floatValue5;
        }

        private Inner_jg(int var1, GlassBlurRenderer.Data_kx data) {
            this.longValue = 1L << var1;
            this.floatValue2 = data.x();
            this.floatValue3 = data.y();
            this.floatValue4 = data.x() + data.width();
            this.floatValue5 = data.y() + data.height();
        }
    }
}
