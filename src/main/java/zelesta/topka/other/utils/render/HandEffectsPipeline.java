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
    private static GpuBuffer buffer;
    private static ByteBuffer byteBuffer;
    private static long lastTime;
    private static float floatValue;
    private static SimpleFramebuffer simpleFramebuffer3;
    private static SimpleFramebuffer simpleFramebuffer4;
    private static SimpleFramebuffer simpleFramebuffer5;
    private static GpuBuffer buffer2;
    private static GpuBuffer buffer3;
    private static ByteBuffer byteBuffer2;
    private static boolean renderingMask;
    private static boolean flag;

    private HandEffectsPipeline() {
    }

    public static void draw(int color, float fillAlpha, boolean glowOutline, float outlineWidth, float glowStrength) {
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        Framebuffer outputFramebuffer = outputFramebuffer();
        if (outputFramebuffer != null && outputFramebuffer.getColorAttachmentView() != null) {
            ensureBuffers();
            float outlineWidth2 = Math.clamp(outlineWidth, 0.0F, 16.0F);
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
            GpuTextureView gpuTextureView = glowOutline ? renderMask(commandEncoder, outputFramebuffer, gpuSampler, outlineWidth2) : outputFramebuffer.getColorAttachmentView();
            writeUniforms(
                commandEncoder,
                (float)framebuffer.textureWidth,
                (float)framebuffer.textureHeight,
                0.0F,
                0.0F,
                (float)(color >> 16 & 0xFF) / 255.0F,
                (float)(color >> 8 & 0xFF) / 255.0F,
                (float)(color & 0xFF) / 255.0F,
                1.0F,
                Math.clamp(fillAlpha, 0.0F, 1.0F),
                glowOutline ? 1.0F : 0.0F,
                outlineWidth2,
                Math.clamp(glowStrength, 0.0F, 4.0F)
            );
            RenderPass renderPass = commandEncoder.createRenderPass(
                () -> "client:hand_effects_post", framebuffer.getColorAttachmentView(), OptionalInt.empty(), framebuffer.getDepthAttachmentView(), OptionalDouble.empty()
            );

            try {
                RenderStateGuard.apply(renderPass);
                renderPass.setPipeline(RENDER_PIPELINE);
                renderPass.setVertexBuffer(0, buffer3);
                renderPass.setUniform("Uniforms", buffer2);
                renderPass.bindTexture("Sampler0", outputFramebuffer.getColorAttachmentView(), gpuSampler);
                renderPass.bindTexture("Sampler1", gpuTextureView, gpuSampler);
                renderPass.draw(0, 3);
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

    public static boolean consumeMask() {
        boolean flagx = flag;
        flag = false;
        return flagx;
    }

    public static boolean isRenderingMask() {
        return renderingMask;
    }

    public static void drawEcho(
        int currentColor, float strength, float duration, float blur, float speed, float scale, float swirl, float density, float var8, float var9, float outline, float outlineWidth
    ) {
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        Framebuffer outputFramebuffer = outputFramebuffer();
        if (outputFramebuffer != null && outputFramebuffer.getColorAttachmentView() != null) {
            ensureBuffers();
            ensureFramebuffers(framebuffer.textureWidth, framebuffer.textureHeight);
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            long now = System.nanoTime();
            float clamped = Math.clamp((float)(now - lastTime) / 1.0E9F, 0.0F, 0.1F);
            if (now - lastTime > 250000000L) {
                commandEncoder.clearColorTexture(simpleFramebuffer.getColorAttachment(), 0);
                clamped = 0.016666668F;
            }

            lastTime = now;
            floatValue = (floatValue + clamped) % 1000.0F;
            byteBuffer.clear();
            byteBuffer.putFloat((float)framebuffer.textureWidth).putFloat((float)framebuffer.textureHeight).putFloat(clamped).putFloat(floatValue);
            byteBuffer.putFloat((float)(currentColor >> 16 & 0xFF) / 255.0F)
                .putFloat((float)(currentColor >> 8 & 0xFF) / 255.0F)
                .putFloat((float)(currentColor & 0xFF) / 255.0F)
                .putFloat((float)(currentColor >>> 24 & 0xFF) / 255.0F);
            byteBuffer.putFloat((float)Math.pow(0.02, (double)(clamped / Math.max(0.01F, duration)))).putFloat(strength).putFloat(blur * 0.5F).putFloat(0.0F);
            byteBuffer.putFloat(speed).putFloat(scale).putFloat(swirl).putFloat(density);
            byteBuffer.putFloat(var8).putFloat(var9).putFloat(outline).putFloat(outlineWidth);
            byteBuffer.flip();
            commandEncoder.writeToBuffer(buffer.slice(), byteBuffer);
            GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
            RenderPass renderPass = commandEncoder.createRenderPass(() -> "client:echo_hand_history", simpleFramebuffer2.getColorAttachmentView(), OptionalInt.empty());

            try {
                renderPass.setPipeline(RENDER_PIPELINE_3);
                renderPass.setVertexBuffer(0, buffer3);
                renderPass.setUniform("EchoHand", buffer);
                renderPass.bindTexture("Sampler0", simpleFramebuffer.getColorAttachmentView(), gpuSampler);
                renderPass.bindTexture("Sampler1", outputFramebuffer.getColorAttachmentView(), gpuSampler);
                renderPass.draw(0, 3);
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

            renderPass = commandEncoder.createRenderPass(
                () -> "client:echo_hand_composite", framebuffer.getColorAttachmentView(), OptionalInt.empty(), framebuffer.getDepthAttachmentView(), OptionalDouble.empty()
            );

            try {
                renderPass.setPipeline(RENDER_PIPELINE_4);
                renderPass.setVertexBuffer(0, buffer3);
                renderPass.setUniform("EchoHand", buffer);
                renderPass.bindTexture("Sampler0", simpleFramebuffer2.getColorAttachmentView(), gpuSampler);
                renderPass.bindTexture("Sampler1", outputFramebuffer.getColorAttachmentView(), gpuSampler);
                renderPass.draw(0, 3);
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

            SimpleFramebuffer simpleFramebuffer3 = simpleFramebuffer;
            simpleFramebuffer = simpleFramebuffer2;
            simpleFramebuffer2 = simpleFramebuffer3;
        }
    }

    private static void ensureBuffers() {
        if (buffer2 == null) {
            buffer2 = RenderSystem.getDevice().createBuffer(() -> "client:hand_effects_uniforms", 136, 48L);
            byteBuffer2 = MemoryUtil.memAlloc(48);
        }

        if (buffer3 == null) {
            ByteBuffer buffer = MemoryUtil.memAlloc(4);
            buffer.putInt(0);
            buffer.flip();
            buffer3 = RenderSystem.getDevice().createBuffer(() -> "client:hand_effects_dummy_vertex", 32, buffer);
            MemoryUtil.memFree(buffer);
        }
    }

    private static void ensureFramebuffers(int textureWidth, int textureHeight) {
        if (simpleFramebuffer == null) {
            simpleFramebuffer = new SimpleFramebuffer("client_echo_hand_history_a", textureWidth, textureHeight, false);
            simpleFramebuffer2 = new SimpleFramebuffer("client_echo_hand_history_b", textureWidth, textureHeight, false);
            lastTime = 0L;
        }

        if (simpleFramebuffer.textureWidth != textureWidth || simpleFramebuffer.textureHeight != textureHeight) {
            simpleFramebuffer.resize(textureWidth, textureHeight);
            simpleFramebuffer2.resize(textureWidth, textureHeight);
            lastTime = 0L;
        }

        if (buffer == null) {
            buffer = RenderSystem.getDevice().createBuffer(() -> "client:echo_hand_uniforms", 136, 80L);
            byteBuffer = MemoryUtil.memAlloc(80);
        }
    }

    private static GpuTextureView renderMask(CommandEncoder commandEncoder, Framebuffer outputFramebuffer, GpuSampler gpuSampler, float outlineWidth) {
        int i = Math.max(1, (outputFramebuffer.textureWidth + 8 - 1) / 8);
        int j = Math.max(1, (outputFramebuffer.textureHeight + 8 - 1) / 8);
        simpleFramebuffer4 = resizeFramebuffer(simpleFramebuffer4, "client_hand_effects_coverage", i, j);
        simpleFramebuffer5 = resizeFramebuffer(simpleFramebuffer5, "client_hand_effects_reach", i, j);
        float f = Math.max(outlineWidth * 6.5F, 8.0F) + 1.5F;
        float f1 = Math.min((float)outputFramebuffer.textureWidth / (float)i, (float)outputFramebuffer.textureHeight / (float)j);
        int k = (int)Math.ceil((double)(f / f1)) + 1;
        renderComposite(commandEncoder, outputFramebuffer.getColorAttachmentView(), simpleFramebuffer4, gpuSampler, 1.0F / (float)outputFramebuffer.textureWidth, 1.0F / (float)outputFramebuffer.textureHeight, 1.6F, 5, -3.2F);
        renderComposite(commandEncoder, simpleFramebuffer4.getColorAttachmentView(), simpleFramebuffer5, gpuSampler, 1.0F / (float)i, 1.0F / (float)j, 2.0F, k + 1, 0.5F - (float)k);
        return simpleFramebuffer5.getColorAttachmentView();
    }

    private static void writeUniforms(CommandEncoder commandEncoder, float... var1) {
        byteBuffer2.clear();

        for (float f : var1) {
            byteBuffer2.putFloat(f);
        }

        byteBuffer2.flip();
        commandEncoder.writeToBuffer(buffer2.slice(), byteBuffer2);
    }

    private static SimpleFramebuffer resizeFramebuffer(SimpleFramebuffer simpleFramebuffer, String text, int var2, int var3) {
        if (simpleFramebuffer == null) {
            return new SimpleFramebuffer(text, var2, var3, false);
        } else {
            if (simpleFramebuffer.textureWidth != var2 || simpleFramebuffer.textureHeight != var3) {
                simpleFramebuffer.resize(var2, var3);
            }

            return simpleFramebuffer;
        }
    }

    private static void renderComposite(
        CommandEncoder commandEncoder, GpuTextureView colorAttachmentView, Framebuffer framebuffer, GpuSampler gpuSampler, float var4, float var5, float var6, int var7, float var8
    ) {
        writeUniforms(commandEncoder, var4, var5, var6, (float)var7, var8, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
        RenderPass renderPass = commandEncoder.createRenderPass(() -> "client:hand_effects_gate", framebuffer.getColorAttachmentView(), OptionalInt.of(0));

        try {
            renderPass.setPipeline(RENDER_PIPELINE_2);
            renderPass.setVertexBuffer(0, buffer3);
            renderPass.setUniform("Uniforms", buffer2);
            renderPass.bindTexture("Sampler0", colorAttachmentView, gpuSampler);
            renderPass.draw(0, 3);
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

    public static void renderMask(Runnable action) {
        Framebuffer outputFramebuffer = outputFramebuffer();
        if (outputFramebuffer != null && outputFramebuffer.getColorAttachmentView() != null) {
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            commandEncoder.clearColorTexture(outputFramebuffer.getColorAttachment(), 0);
            if (outputFramebuffer.getDepthAttachment() != null) {
                commandEncoder.clearDepthTexture(outputFramebuffer.getDepthAttachment(), 1.0);
            }

            GpuTextureView outputColorTextureOverride = RenderSystem.outputColorTextureOverride;
            GpuTextureView outputDepthTextureOverride = RenderSystem.outputDepthTextureOverride;

            try {
                renderingMask = true;
                RenderSystem.outputColorTextureOverride = outputFramebuffer.getColorAttachmentView();
                RenderSystem.outputDepthTextureOverride = outputFramebuffer.getDepthAttachmentView();
                action.run();
                flag = true;
            } finally {
                RenderSystem.outputColorTextureOverride = outputColorTextureOverride;
                RenderSystem.outputDepthTextureOverride = outputDepthTextureOverride;
                renderingMask = false;
            }
        }
    }

    private static Framebuffer outputFramebuffer() {
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        if (framebuffer != null && framebuffer.getColorAttachmentView() != null) {
            int textureWidth = framebuffer.textureWidth;
            int textureHeight = framebuffer.textureHeight;
            if (simpleFramebuffer3 == null) {
                simpleFramebuffer3 = new SimpleFramebuffer("client_hand_effects_mask", textureWidth, textureHeight, true);
            }

            if (simpleFramebuffer3.textureWidth != textureWidth || simpleFramebuffer3.textureHeight != textureHeight) {
                simpleFramebuffer3.resize(textureWidth, textureHeight);
            }

            return simpleFramebuffer3;
        } else {
            return null;
        }
    }
}
