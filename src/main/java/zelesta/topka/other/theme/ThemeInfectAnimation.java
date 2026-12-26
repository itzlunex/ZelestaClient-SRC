package zelesta.topka.other.theme;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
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
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;
import zelesta.engine.Client;

@Environment(EnvType.CLIENT)
public final class ThemeInfectAnimation {
    private static final long LONG_VALUE = 2800L;
    private static final long LONG_VALUE_2 = 1500L;
    private static final int INT_VALUE = 64;
    private static final Vector3f VECTOR3F = new Vector3f();
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static final Vector4f VECTOR4F = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/theme_infect"))
            .withVertexShader(Identifier.of("client", "core/shockwave"))
            .withFragmentShader(Identifier.of("client", "core/theme_infect"))
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("InfectData", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withSampler("Sampler1")
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static boolean active = false;
    private static long lastTime = 0L;
    private static float halfScaledWidth = 0.0F;
    private static float halfScaledHeight = 0.0F;
    private static int client = 0;
    private static boolean flag = true;
    private static long longValue2 = 2800L;
    private static float[] floatValues;
    private static float[] floatValues2;
    private static float halfScaledWidth2;
    private static float halfScaledHeight2;
    private static GpuBuffer buffer;
    private static GpuBuffer buffer2;
    private static ByteBuffer byteBuffer;
    private static GpuTexture texture;
    private static GpuTextureView textureView;
    private static GpuTexture texture2;
    private static GpuTextureView textureView2;
    private static int textureWidth;
    private static int textureHeight;

    private ThemeInfectAnimation() {
    }

    public static void start(float halfScaledWidth, float halfScaledHeight, int client) {
        render(halfScaledWidth, halfScaledHeight, client, true);
    }

    public static boolean isActive() {
        return active;
    }

    private static GpuTexture createTexture(String text, int textureWidth, int textureHeight) {
        return RenderSystem.getDevice().createTexture(() -> text, 5, TextureFormat.RGBA8, textureWidth, textureHeight, 1, 1);
    }

    private static void render(float halfScaledWidth2, float halfScaledHeight2, int client2, boolean var3) {
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        if (framebuffer != null && framebuffer.getColorAttachment() != null) {
            int textureWidth = framebuffer.textureWidth;
            int textureHeight = framebuffer.textureHeight;
            if (textureWidth > 0 && textureHeight > 0) {
                ensureBuffers(textureWidth, textureHeight);
                RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(framebuffer.getColorAttachment(), texture, 0, 0, 0, 0, 0, textureWidth, textureHeight);
                halfScaledWidth = halfScaledWidth2;
                halfScaledHeight = halfScaledHeight2;
                client = client2;
                flag = var3;
                floatValues = null;
                longValue2 = 2800L;
                lastTime = System.currentTimeMillis();
                active = true;
            }
        }
    }

    private static void ensureBuffers(int textureWidth2, int textureHeight2) {
        if (buffer == null) {
            byteBuffer = MemoryUtil.memAlloc(64);
            ByteBuffer buffer3 = MemoryUtil.memAlloc(4);
            buffer3.putInt(0).flip();
            buffer2 = RenderSystem.getDevice().createBuffer(() -> "client:theme_infect_dummy_vertex", 32, buffer3);
            MemoryUtil.memFree(buffer3);
            buffer = RenderSystem.getDevice().createBuffer(() -> "client:theme_infect_uniform", 136, 64L);
        }

        if (texture == null || textureWidth2 != textureWidth || textureHeight2 != textureHeight) {
            if (texture != null) {
                textureView.close();
                texture.close();
                textureView2.close();
                texture2.close();
            }

            texture = createTexture("client:theme_infect_old", textureWidth2, textureHeight2);
            textureView = RenderSystem.getDevice().createTextureView(texture);
            texture2 = createTexture("client:theme_infect_new", textureWidth2, textureHeight2);
            textureView2 = RenderSystem.getDevice().createTextureView(texture2);
            textureWidth = textureWidth2;
            textureHeight = textureHeight2;
        }
    }

    public static void startStyle() {
        MinecraftClient client = MinecraftClient.getInstance();
        float[] afloat = floatValues2;
        floatValues2 = null;
        if (afloat != null) {
            render(halfScaledWidth2, halfScaledHeight2, 0, false);
        } else {
            render((float)client.getWindow().getScaledWidth() / 2.0F, (float)client.getWindow().getScaledHeight() / 2.0F, 0, false);
        }

        floatValues = afloat;
        longValue2 = 1500L;
    }

    public static void keepLive(float var0, float var1, float var2, float var3, float halfScaledWidth, float halfScaledHeight) {
        floatValues2 = new float[]{var0, var1, var2, var3};
        halfScaledWidth2 = halfScaledWidth;
        halfScaledHeight2 = halfScaledHeight;
    }

    public static void render() {
        if (active) {
            float f = (float)(System.currentTimeMillis() - lastTime) / (float)longValue2;
            MinecraftClient client2 = MinecraftClient.getInstance();
            Framebuffer framebuffer = client2.getFramebuffer();
            if (!(f >= 1.0F)
                && framebuffer != null
                && framebuffer.getColorAttachment() != null
                && framebuffer.textureWidth == textureWidth
                && framebuffer.textureHeight == textureHeight) {
                Client.get().render2D().flushAll();
                float scaleFactor = (float)client2.getWindow().getScaleFactor();
                byteBuffer.clear();
                byteBuffer.putFloat((float)textureWidth)
                    .putFloat((float)textureHeight)
                    .putFloat(f)
                    .putFloat((float)(System.currentTimeMillis() - lastTime) / 1000.0F);
                byteBuffer.putFloat(halfScaledWidth * scaleFactor)
                    .putFloat((float)textureHeight - halfScaledHeight * scaleFactor)
                    .putFloat((float)Math.hypot((double)textureWidth, (double)textureHeight))
                    .putFloat(scaleFactor);
                byteBuffer.putFloat((float)(client >> 16 & 0xFF) / 255.0F)
                    .putFloat((float)(client >> 8 & 0xFF) / 255.0F)
                    .putFloat((float)(client & 0xFF) / 255.0F)
                    .putFloat(flag ? 1.0F : 0.0F);
                if (floatValues != null) {
                    byteBuffer.putFloat(floatValues[0] * scaleFactor)
                        .putFloat((float)textureHeight - (floatValues[1] + floatValues[3]) * scaleFactor)
                        .putFloat((floatValues[0] + floatValues[2]) * scaleFactor)
                        .putFloat((float)textureHeight - floatValues[1] * scaleFactor);
                } else {
                    byteBuffer.putFloat(0.0F).putFloat(0.0F).putFloat(-1.0F).putFloat(-1.0F);
                }

                byteBuffer.flip();
                CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                commandEncoder.copyTextureToTexture(framebuffer.getColorAttachment(), texture2, 0, 0, 0, 0, 0, textureWidth, textureHeight);
                commandEncoder.writeToBuffer(buffer.slice(), byteBuffer);
                GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
                RenderPass renderPass = commandEncoder.createRenderPass(
                    () -> "client:theme_infect_pass", framebuffer.getColorAttachmentView(), OptionalInt.empty(), framebuffer.getDepthAttachmentView(), OptionalDouble.empty()
                );

                try {
                    renderPass.setPipeline(RENDER_PIPELINE);
                    renderPass.setVertexBuffer(0, buffer2);
                    renderPass.bindTexture("Sampler0", textureView, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
                    renderPass.bindTexture("Sampler1", textureView2, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
                    RenderSystem.bindDefaultUniforms(renderPass);
                    renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
                    renderPass.setUniform("InfectData", buffer);
                    renderPass.draw(0, 6);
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
            } else {
                active = false;
            }
        }
    }
}
