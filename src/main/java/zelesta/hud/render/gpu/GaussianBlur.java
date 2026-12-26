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
    private static GpuBuffer buffer;
    private static KawaseBlur kawaseUp;
    private static long frameToken = -1L;
    private static GpuTextureView view;
    private static boolean flag;
    private static boolean flag2;
    private static boolean flag3;

    public static void request(float x, float y, float width, float height, float radius, float getAlpha, float smoothing) {
        request(x, y, width, height, radius, radius, radius, radius, getAlpha, smoothing);
    }

    public static void request(DrawContext context, float x, float y, float width, float height, Corners corners) {
        Matrix3x2fStack matrices = context.getMatrices();
        float f = matrices.m00();
        float f1 = matrices.m11();
        float f2 = f1 * PieceStyle.glassRadius(width, height) / 8.0F;
        request(
            matrices.m20() + x * f,
            matrices.m21() + y * f1,
            width * f,
            height * f1,
            corners.topLeft().radius() * f2,
            corners.topRight().radius() * f2,
            corners.bottomRight().radius() * f2,
            corners.bottomLeft().radius() * f2,
            1.0F,
            0.0F
        );
    }

    public static void request(float x, float y, float width, float height, float radius, float radius2, float radius3, float radius4, float getAlpha, float smoothing) {
        if (!(getAlpha <= 0.004F) && !(width <= 0.5F) && !(height <= 0.5F)) {
            if (intValue >= 64) {
                flush();
            }

            int i = intValue++;
            int j = i * 4;
            FLOAT_VALUES[j] = x;
            FLOAT_VALUES[j + 1] = y;
            FLOAT_VALUES[j + 2] = width;
            FLOAT_VALUES[j + 3] = height;
            float f = Math.min(width, height) * 0.5F;
            FLOAT_VALUES_2[j] = Math.clamp(radius, 0.0F, f);
            FLOAT_VALUES_2[j + 1] = Math.clamp(radius2, 0.0F, f);
            FLOAT_VALUES_2[j + 2] = Math.clamp(radius3, 0.0F, f);
            FLOAT_VALUES_2[j + 3] = Math.clamp(radius4, 0.0F, f);
            FLOAT_VALUES_3[i] = Math.min(getAlpha, 1.0F);
            FLOAT_VALUES_4[i] = Math.max(smoothing, 0.0F);
        }
    }

    private static void clearRemainingRects(ByteBuffer buffer, int var1) {
        for (int i = var1; i < 64; i++) {
            putVec4(buffer, 0.0F, 0.0F, 0.0F, 0.0F);
        }
    }

    private static void putRects(ByteBuffer buffer, long var1) {
        int i = 0;

        for (long j = var1; j != 0L; j &= j - 1L) {
            int k = Long.numberOfTrailingZeros(j);
            putVec4(buffer, FLOAT_VALUES_4[k], FLOAT_VALUES_3[k], 0.0F, 0.0F);
            i++;
        }

        clearRemainingRects(buffer, i);
    }

    private static void putVec4(ByteBuffer buffer, float var1, float var2, float var3, float var4) {
        buffer.putFloat(var1).putFloat(var2).putFloat(var3).putFloat(var4);
    }

    private static GpuBufferSlice blurUniformSlice(GpuBuffer gpuBuffer) {
        return gpuBuffer.slice(0L, 16L);
    }

    private static void putBounds(ByteBuffer buffer, long var1) {
        int i = 0;

        for (long j = var1; j != 0L; j &= j - 1L) {
            int k = Long.numberOfTrailingZeros(j) * 4;
            putVec4(buffer, FLOAT_VALUES_2[k], FLOAT_VALUES_2[k + 1], FLOAT_VALUES_2[k + 2], FLOAT_VALUES_2[k + 3]);
            i++;
        }

        clearRemainingRects(buffer, i);
    }

    private static void putRadii(ByteBuffer buffer, long var1) {
        int i = 0;

        for (long j = var1; j != 0L; j &= j - 1L) {
            int k = Long.numberOfTrailingZeros(j) * 4;
            putVec4(buffer, FLOAT_VALUES[k], FLOAT_VALUES[k + 1], FLOAT_VALUES[k + 2], FLOAT_VALUES[k + 3]);
            i++;
        }

        clearRemainingRects(buffer, i);
    }

    private static GpuBufferSlice glassUniformSlice(GpuBuffer gpuBuffer) {
        return gpuBuffer.slice((long)intValue2, 3088L);
    }

    private static GpuBuffer uniformBufferAt(int var0) {
        while (LIST.size() <= var0) {
            int i = LIST.size();
            LIST.add(RenderSystem.getDevice().createBuffer(() -> "client:hud_glass_uniforms_" + i, 136, (long)(intValue2 + 3088)));
        }

        return LIST.get(var0);
    }

    private static boolean updateBlurredScene(GpuTextureView view2, int textureWidth, int textureHeight) {
        long frameToken2 = SceneSnapshot.getFrameToken();
        if (frameToken == frameToken2 && view == view2) {
            return flag;
        } else {
            frameToken = frameToken2;
            view = view2;
            flag = false;

            for (int j = 0; j < 5; j++) {
                RENDER_TARGET_HOLDERS[j] = RenderTargetHolder.ensure(RENDER_TARGET_HOLDERS[j], "hud glass blur " + j, textureWidth >> j, textureHeight >> j, false);
            }

            boolean flag1;
            try {
                boolean flagx = drawBlurPass(view2, RENDER_TARGET_HOLDERS[1], false);

                for (int k = 2; flagx && k < 5; k++) {
                    flagx = drawBlurPass(RENDER_TARGET_HOLDERS[k - 1].view(), RENDER_TARGET_HOLDERS[k], false);
                }

                for (int l = 3; flagx && l >= 0; l--) {
                    flagx = drawBlurPass(RENDER_TARGET_HOLDERS[l + 1].view(), RENDER_TARGET_HOLDERS[l], true);
                }

                flag = flagx;
                flag1 = flag;
            } finally {
                kawaseUp.clearSamplers();
            }

            return flag1;
        }
    }

    private static boolean drawBlurPass(GpuTextureView view, RenderTargetHolder renderTargetHolder, boolean var2) {
        kawaseUp.setSampler("DiffuseSampler", view, linearSampler());
        kawaseUp.safeGetUniform("Kernel").setter(1.25F / (float)renderTargetHolder.getWidth(), 1.25F / (float)renderTargetHolder.getHeight(), var2 ? 1.0F : 0.0F);
        return ScreenPass.screen(kawaseUp, BlendMode.REPLACE, renderTargetHolder.view(), false);
    }

    private static GpuSampler linearSampler() {
        return RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
    }

    private static boolean ensurePipelines() {
        if (renderPipeline != null) {
            return RenderSystem.getDevice().precompilePipeline(renderPipeline).isValid();
        } else if (flag2) {
            return false;
        } else {
            try {
                kawaseUp = KawaseBlur.create("glass_blur", VertexFormats.POSITION, DrawMode.QUADS);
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
                MemoryStack memoryStack = MemoryStack.stackPush();

                try {
                    ByteBuffer buffer2 = memoryStack.malloc(4).putInt(0).flip();
                    buffer = RenderSystem.getDevice().createBuffer(() -> "client:hud_glass_vertex", 32, buffer2);
                } catch (Throwable throwable) {
                    if (memoryStack != null) {
                        try {
                            memoryStack.close();
                        } catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }

                    throw throwable;
                }

                if (memoryStack != null) {
                    memoryStack.close();
                }

                return RenderSystem.getDevice().precompilePipeline(renderPipeline).isValid();
            } catch (RuntimeException runtimeException) {
                flag2 = true;
                ZelestaHud.LOGGER.error("[zelesta] hud glass disabled", runtimeException);
                return false;
            }
        }
    }

    private static void drawGlassPass(CommandEncoder commandEncoder, Framebuffer framebuffer, int var2) {
        RenderPass renderPass = commandEncoder.createRenderPass(() -> "client:hud_glass", framebuffer.getColorAttachmentView(), OptionalInt.empty());

        try {
            RenderStateGuard.apply(renderPass);
            renderPass.setPipeline(renderPipeline);
            renderPass.setVertexBuffer(0, buffer);
            renderPass.bindTexture("Sampler0", RENDER_TARGET_HOLDERS[0].view(), linearSampler());

            for (int i = 0; i < var2; i++) {
                GpuBuffer gpuBuffer = LIST.get(i);
                renderPass.setUniform("GlassRegion", blurUniformSlice(gpuBuffer));
                renderPass.setUniform("GlassPanels", glassUniformSlice(gpuBuffer));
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

    private static void resetGroups(int var0) {
        for (int i = 0; i < var0; i++) {
            int j = i * 4;
            requestFallbackGlass(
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

    private static boolean drawGroup(CommandEncoder commandEncoder, GaussianBlur.Inner_m inner, int var2, float var3, float var4) {
        float f = 4.0F + inner.floatValue5;
        float f1 = Math.max(0.0F, inner.floatValue - f);
        float f2 = Math.max(0.0F, inner.floatValue2 - f);
        float f3 = Math.min(var3, inner.floatValue3 + f);
        float f4 = Math.min(var4, inner.floatValue4 + f);
        if (!(f3 <= f1) && !(f4 <= f2)) {
            GpuBuffer gpuBuffer = uniformBufferAt(var2);
            BYTE_BUFFER.clear();
            putVec4(BYTE_BUFFER, f1 / var3, 1.0F - f2 / var4, f3 / var3, 1.0F - f4 / var4);
            BYTE_BUFFER.flip();
            commandEncoder.writeToBuffer(blurUniformSlice(gpuBuffer), BYTE_BUFFER);
            BYTE_BUFFER.clear();
            putVec4(BYTE_BUFFER, var3, var4, (float)Long.bitCount(inner.longValue), 0.0F);
            putRadii(BYTE_BUFFER, inner.longValue);
            putBounds(BYTE_BUFFER, inner.longValue);
            putRects(BYTE_BUFFER, inner.longValue);
            BYTE_BUFFER.flip();
            commandEncoder.writeToBuffer(glassUniformSlice(gpuBuffer), BYTE_BUFFER);
            return true;
        } else {
            return false;
        }
    }

    private static void buildGroups(int var0) {
        LIST_2.clear();

        for (int i = 0; i < var0; i++) {
            GaussianBlur.Inner_m inner = new GaussianBlur.Inner_m(i);
            boolean flagx = true;

            while (flagx) {
                flagx = false;

                for (int j = LIST_2.size() - 1; j >= 0; j--) {
                    if (inner.overlaps(LIST_2.get(j), 8.0F)) {
                        inner.mergeWith(LIST_2.remove(j));
                        flagx = true;
                    }
                }
            }

            LIST_2.add(inner);
        }
    }

    private static void requestFallbackGlass(float x, float y, float width, float height, float var4, float var5, float var6, float var7, float getAlpha, float smoothing) {
        float radius = Math.min(Math.min(var4, var5), Math.min(var6, var7));
        GlassBlurRenderer.requestGlass(x, y, width, height, radius, 40.0F, getAlpha, smoothing, 0.098F, 0.098F, 0.11F, 0.86F);
    }

    private static boolean flushBatch(int var0) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && ensurePipelines()) {
            Framebuffer framebuffer = client.getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachmentView() != null) {
                int textureWidth = framebuffer.textureWidth;
                int textureHeight = framebuffer.textureHeight;
                float scaleFactor = (float)client.getWindow().getScaleFactor();
                float f1 = (float)textureWidth / scaleFactor;
                float f2 = (float)textureHeight / scaleFactor;
                if (textureWidth > 0 && textureHeight > 0 && !(f1 <= 0.0F) && !(f2 <= 0.0F)) {
                    GpuTextureView view = SceneSnapshot.ensureSnapshot(client);
                    if (view == null) {
                        return false;
                    } else if (!updateBlurredScene(view, textureWidth, textureHeight)) {
                        return false;
                    } else {
                        buildGroups(var0);
                        if (LIST_2.isEmpty()) {
                            return false;
                        } else {
                            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                            int k = 0;

                            for (GaussianBlur.Inner_m inner : LIST_2) {
                                if (drawGroup(commandEncoder, inner, k, f1, f2)) {
                                    k++;
                                }
                            }

                            if (k == 0) {
                                return false;
                            } else {
                                drawGlassPass(commandEncoder, framebuffer, k);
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
                flagx = !flag2 && flushBatch(i);
            } catch (RuntimeException runtimeException) {
                flag2 = true;
                ZelestaHud.LOGGER.error("[zelesta] hud glass disabled", runtimeException);
            }

            if (!flagx) {
                if (!flag3) {
                    flag3 = true;
                    ZelestaHud.LOGGER.warn("[zelesta] hud glass pipeline unavailable, panels use the smoke fallback");
                }

                resetGroups(i);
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
        if (buffer != null) {
            buffer.close();
            buffer = null;
        }

        view = null;
        frameToken = -1L;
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

        private void mergeWith(GaussianBlur.Inner_m inner) {
            this.longValue = this.longValue | inner.longValue;
            this.floatValue = Math.min(this.floatValue, inner.floatValue);
            this.floatValue2 = Math.min(this.floatValue2, inner.floatValue2);
            this.floatValue3 = Math.max(this.floatValue3, inner.floatValue3);
            this.floatValue4 = Math.max(this.floatValue4, inner.floatValue4);
            this.floatValue5 = Math.max(this.floatValue5, inner.floatValue5);
        }

        private boolean overlaps(GaussianBlur.Inner_m inner, float var2) {
            var2 += Math.max(this.floatValue5, inner.floatValue5);
            return this.floatValue - var2 < inner.floatValue3
                && inner.floatValue - var2 < this.floatValue3
                && this.floatValue2 - var2 < inner.floatValue4
                && inner.floatValue2 - var2 < this.floatValue4;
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
