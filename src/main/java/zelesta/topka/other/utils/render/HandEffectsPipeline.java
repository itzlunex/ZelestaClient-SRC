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
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.OptionalDouble;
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
import net.minecraft.client.gl.SimpleFramebuffer;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public final class HandEffectsPipeline {
    private static final int INT_VALUE = 48;
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[0])
            .withLocation(Identifier.of("client", "hand_effects_post"))
            .withVertexShader(Identifier.of("client", "core/hand_effects_vertex"))
            .withFragmentShader(Identifier.of("client", "core/hand_effects_fragment"))
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("Uniforms", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withSampler("Sampler1")
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[0])
            .withLocation(Identifier.of("client", "hand_effects_gate"))
            .withVertexShader(Identifier.of("client", "core/hand_effects_vertex"))
            .withFragmentShader(Identifier.of("client", "core/hand_effects_gate"))
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("Uniforms", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final int INT_VALUE_2 = 8;
    private static final int INT_VALUE_3 = 5;
    private static final float FLOAT_VALUE = 1.6F;
    private static final float FLOAT_VALUE_2 = 6.5F;
    private static final float FLOAT_VALUE_3 = 8.0F;
    private static final float FLOAT_VALUE_4 = 1.5F;
    private static final int INT_VALUE_4 = 80;
    private static final long LONG_VALUE = 250000000L;
    private static final RenderPipeline RENDER_PIPELINE_3 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[0])
            .withLocation(Identifier.of("client", "echo_hand_history"))
            .withVertexShader(Identifier.of("client", "core/hand_effects_vertex"))
            .withFragmentShader(Identifier.of("client", "core/echo_hand_history"))
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("EchoHand", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withSampler("Sampler1")
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_4 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[0])
            .withLocation(Identifier.of("client", "echo_hand_composite"))
            .withVertexShader(Identifier.of("client", "core/hand_effects_vertex"))
            .withFragmentShader(Identifier.of("client", "core/echo_hand_composite"))
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("EchoHand", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withSampler("Sampler1")
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static SimpleFramebuffer simpleFramebuffer;
    private static SimpleFramebuffer simpleFramebuffer2;
    private static GpuBuffer gpuBuffer;
    private static ByteBuffer byteBuffer;
    private static long longValue;
    private static float floatValue;
    private static SimpleFramebuffer simpleFramebuffer3;
    private static SimpleFramebuffer simpleFramebuffer4;
    private static SimpleFramebuffer simpleFramebuffer5;
    private static GpuBuffer gpuBuffer2;
    private static GpuBuffer gpuBuffer3;
    private static ByteBuffer byteBuffer2;
    private static boolean renderingMask;
    private static boolean flag;

    private HandEffectsPipeline() {
    }

    public static void draw(int var0, float var1, boolean var2, float var3, float var4) {
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        Framebuffer framebuffer1 = priv_trz();
        if (framebuffer1 != null && framebuffer1.getColorAttachmentView() != null) {
            priv_jrz();
            float f = Math.clamp(var3, 0.0F, 16.0F);
            CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
            GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
            GpuTextureView gputextureview = var2 ? priv_aary(commandencoder, framebuffer1, gpusampler, f) : framebuffer1.getColorAttachmentView();
            priv_arz(
                commandencoder,
                (float)framebuffer.textureWidth,
                (float)framebuffer.textureHeight,
                0.0F,
                0.0F,
                (float)(var0 >> 16 & 0xFF) / 255.0F,
                (float)(var0 >> 8 & 0xFF) / 255.0F,
                (float)(var0 & 0xFF) / 255.0F,
                1.0F,
                Math.clamp(var1, 0.0F, 1.0F),
                var2 ? 1.0F : 0.0F,
                f,
                Math.clamp(var4, 0.0F, 4.0F)
            );
            RenderPass renderpass = commandencoder.createRenderPass(
                () -> "client:hand_effects_post", framebuffer.getColorAttachmentView(), OptionalInt.empty(), framebuffer.getDepthAttachmentView(), OptionalDouble.empty()
            );

            try {
                RenderStateGuard.apply(renderpass);
                renderpass.setPipeline(RENDER_PIPELINE);
                renderpass.setVertexBuffer(0, gpuBuffer3);
                renderpass.setUniform("Uniforms", gpuBuffer2);
                renderpass.bindTexture("Sampler0", framebuffer1.getColorAttachmentView(), gpusampler);
                renderpass.bindTexture("Sampler1", gputextureview, gpusampler);
                renderpass.draw(0, 3);
            } catch (Throwable var15) {
                if (renderpass != null) {
                    try {
                        renderpass.close();
                    } catch (Throwable var14) {
                        var15.addSuppressed(var14);
                    }
                }

                throw var15;
            }

            if (renderpass != null) {
                renderpass.close();
            }
        }
    }

    public static boolean consumeMask() {
        boolean flagx = flag;
        flag = false;
        return flagx;
    }

    public static boolean isRenderingMask() {
        return renderingMask;
    }

    public static void drawEcho(
        int var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11
    ) {
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        Framebuffer framebuffer1 = priv_trz();
        if (framebuffer1 != null && framebuffer1.getColorAttachmentView() != null) {
            priv_jrz();
            priv_crz(framebuffer.textureWidth, framebuffer.textureHeight);
            CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
            long i = System.nanoTime();
            float f = Math.clamp((float)(i - longValue) / 1.0E9F, 0.0F, 0.1F);
            if (i - longValue > 250000000L) {
                commandencoder.clearColorTexture(simpleFramebuffer.getColorAttachment(), 0);
                f = 0.016666668F;
            }

            longValue = i;
            floatValue = (floatValue + f) % 1000.0F;
            byteBuffer.clear();
            byteBuffer.putFloat((float)framebuffer.textureWidth).putFloat((float)framebuffer.textureHeight).putFloat(f).putFloat(floatValue);
            byteBuffer.putFloat((float)(var0 >> 16 & 0xFF) / 255.0F)
                .putFloat((float)(var0 >> 8 & 0xFF) / 255.0F)
                .putFloat((float)(var0 & 0xFF) / 255.0F)
                .putFloat((float)(var0 >>> 24 & 0xFF) / 255.0F);
            byteBuffer.putFloat((float)Math.pow(0.02, (double)(f / Math.max(0.01F, var2)))).putFloat(var1).putFloat(var3 * 0.5F).putFloat(0.0F);
            byteBuffer.putFloat(var4).putFloat(var5).putFloat(var6).putFloat(var7);
            byteBuffer.putFloat(var8).putFloat(var9).putFloat(var10).putFloat(var11);
            byteBuffer.flip();
            commandencoder.writeToBuffer(gpuBuffer.slice(), byteBuffer);
            GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
            RenderPass renderpass = commandencoder.createRenderPass(() -> "client:echo_hand_history", simpleFramebuffer2.getColorAttachmentView(), OptionalInt.empty());

            try {
                renderpass.setPipeline(RENDER_PIPELINE_3);
                renderpass.setVertexBuffer(0, gpuBuffer3);
                renderpass.setUniform("EchoHand", gpuBuffer);
                renderpass.bindTexture("Sampler0", simpleFramebuffer.getColorAttachmentView(), gpusampler);
                renderpass.bindTexture("Sampler1", framebuffer1.getColorAttachmentView(), gpusampler);
                renderpass.draw(0, 3);
            } catch (Throwable var25) {
                if (renderpass != null) {
                    try {
                        renderpass.close();
                    } catch (Throwable var23) {
                        var25.addSuppressed(var23);
                    }
                }

                throw var25;
            }

            if (renderpass != null) {
                renderpass.close();
            }

            renderpass = commandencoder.createRenderPass(
                () -> "client:echo_hand_composite", framebuffer.getColorAttachmentView(), OptionalInt.empty(), framebuffer.getDepthAttachmentView(), OptionalDouble.empty()
            );

            try {
                renderpass.setPipeline(RENDER_PIPELINE_4);
                renderpass.setVertexBuffer(0, gpuBuffer3);
                renderpass.setUniform("EchoHand", gpuBuffer);
                renderpass.bindTexture("Sampler0", simpleFramebuffer2.getColorAttachmentView(), gpusampler);
                renderpass.bindTexture("Sampler1", framebuffer1.getColorAttachmentView(), gpusampler);
                renderpass.draw(0, 3);
            } catch (Throwable var24) {
                if (renderpass != null) {
                    try {
                        renderpass.close();
                    } catch (Throwable var22) {
                        var24.addSuppressed(var22);
                    }
                }

                throw var24;
            }

            if (renderpass != null) {
                renderpass.close();
            }

            SimpleFramebuffer simpleframebuffer = simpleFramebuffer;
            simpleFramebuffer = simpleFramebuffer2;
            simpleFramebuffer2 = simpleframebuffer;
        }
    }

    private static void priv_jrz() {
        if (gpuBuffer2 == null) {
            gpuBuffer2 = RenderSystem.getDevice().createBuffer(() -> "client:hand_effects_uniforms", 136, 48L);
            byteBuffer2 = MemoryUtil.memAlloc(48);
        }

        if (gpuBuffer3 == null) {
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
            bytebuffer.putInt(0);
            bytebuffer.flip();
            gpuBuffer3 = RenderSystem.getDevice().createBuffer(() -> "client:hand_effects_dummy_vertex", 32, bytebuffer);
            MemoryUtil.memFree(bytebuffer);
        }
    }

    private static void priv_crz(int var0, int var1) {
        if (simpleFramebuffer == null) {
            simpleFramebuffer = new SimpleFramebuffer("client_echo_hand_history_a", var0, var1, false);
            simpleFramebuffer2 = new SimpleFramebuffer("client_echo_hand_history_b", var0, var1, false);
            longValue = 0L;
        }

        if (simpleFramebuffer.textureWidth != var0 || simpleFramebuffer.textureHeight != var1) {
            simpleFramebuffer.resize(var0, var1);
            simpleFramebuffer2.resize(var0, var1);
            longValue = 0L;
        }

        if (gpuBuffer == null) {
            gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:echo_hand_uniforms", 136, 80L);
            byteBuffer = MemoryUtil.memAlloc(80);
        }
    }

    private static GpuTextureView priv_aary(CommandEncoder var0, Framebuffer var1, GpuSampler var2, float var3) {
        int i = Math.max(1, (var1.textureWidth + 8 - 1) / 8);
        int j = Math.max(1, (var1.textureHeight + 8 - 1) / 8);
        simpleFramebuffer4 = priv_brz(simpleFramebuffer4, "client_hand_effects_coverage", i, j);
        simpleFramebuffer5 = priv_brz(simpleFramebuffer5, "client_hand_effects_reach", i, j);
        float f = Math.max(var3 * 6.5F, 8.0F) + 1.5F;
        float f1 = Math.min((float)var1.textureWidth / (float)i, (float)var1.textureHeight / (float)j);
        int k = (int)Math.ceil((double)(f / f1)) + 1;
        priv_bbry(var0, var1.getColorAttachmentView(), simpleFramebuffer4, var2, 1.0F / (float)var1.textureWidth, 1.0F / (float)var1.textureHeight, 1.6F, 5, -3.2F);
        priv_bbry(var0, simpleFramebuffer4.getColorAttachmentView(), simpleFramebuffer5, var2, 1.0F / (float)i, 1.0F / (float)j, 2.0F, k + 1, 0.5F - (float)k);
        return simpleFramebuffer5.getColorAttachmentView();
    }

    private static void priv_arz(CommandEncoder var0, float... var1) {
        byteBuffer2.clear();

        for (float f : var1) {
            byteBuffer2.putFloat(f);
        }

        byteBuffer2.flip();
        var0.writeToBuffer(gpuBuffer2.slice(), byteBuffer2);
    }

    private static SimpleFramebuffer priv_brz(SimpleFramebuffer var0, String var1, int var2, int var3) {
        if (var0 == null) {
            return new SimpleFramebuffer(var1, var2, var3, false);
        } else {
            if (var0.textureWidth != var2 || var0.textureHeight != var3) {
                var0.resize(var2, var3);
            }

            return var0;
        }
    }

    private static void priv_bbry(
        CommandEncoder var0, GpuTextureView var1, Framebuffer var2, GpuSampler var3, float var4, float var5, float var6, int var7, float var8
    ) {
        priv_arz(var0, var4, var5, var6, (float)var7, var8, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
        RenderPass renderpass = var0.createRenderPass(() -> "client:hand_effects_gate", var2.getColorAttachmentView(), OptionalInt.of(0));

        try {
            renderpass.setPipeline(RENDER_PIPELINE_2);
            renderpass.setVertexBuffer(0, gpuBuffer3);
            renderpass.setUniform("Uniforms", gpuBuffer2);
            renderpass.bindTexture("Sampler0", var1, var3);
            renderpass.draw(0, 3);
        } catch (Throwable var13) {
            if (renderpass != null) {
                try {
                    renderpass.close();
                } catch (Throwable var12) {
                    var13.addSuppressed(var12);
                }
            }

            throw var13;
        }

        if (renderpass != null) {
            renderpass.close();
        }
    }

    public static void renderMask(Runnable var0) {
        Framebuffer framebuffer = priv_trz();
        if (framebuffer != null && framebuffer.getColorAttachmentView() != null) {
            CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
            commandencoder.clearColorTexture(framebuffer.getColorAttachment(), 0);
            if (framebuffer.getDepthAttachment() != null) {
                commandencoder.clearDepthTexture(framebuffer.getDepthAttachment(), 1.0);
            }

            GpuTextureView gputextureview = RenderSystem.outputColorTextureOverride;
            GpuTextureView gputextureview1 = RenderSystem.outputDepthTextureOverride;

            try {
                renderingMask = true;
                RenderSystem.outputColorTextureOverride = framebuffer.getColorAttachmentView();
                RenderSystem.outputDepthTextureOverride = framebuffer.getDepthAttachmentView();
                var0.run();
                flag = true;
            } finally {
                RenderSystem.outputColorTextureOverride = gputextureview;
                RenderSystem.outputDepthTextureOverride = gputextureview1;
                renderingMask = false;
            }
        }
    }

    private static Framebuffer priv_trz() {
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        if (framebuffer != null && framebuffer.getColorAttachmentView() != null) {
            int i = framebuffer.textureWidth;
            int j = framebuffer.textureHeight;
            if (simpleFramebuffer3 == null) {
                simpleFramebuffer3 = new SimpleFramebuffer("client_hand_effects_mask", i, j, true);
            }

            if (simpleFramebuffer3.textureWidth != i || simpleFramebuffer3.textureHeight != j) {
                simpleFramebuffer3.resize(i, j);
            }

            return simpleFramebuffer3;
        } else {
            return null;
        }
    }
}
