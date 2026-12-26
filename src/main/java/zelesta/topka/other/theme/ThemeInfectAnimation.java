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
    private static long longValue = 0L;
    private static float floatValue = 0.0F;
    private static float floatValue2 = 0.0F;
    private static int intValue = 0;
    private static boolean flag = true;
    private static long longValue2 = 2800L;
    private static float[] floatValues;
    private static float[] floatValues2;
    private static float floatValue3;
    private static float floatValue4;
    private static GpuBuffer gpuBuffer;
    private static GpuBuffer gpuBuffer2;
    private static ByteBuffer byteBuffer;
    private static GpuTexture gpuTexture;
    private static GpuTextureView gpuTextureView;
    private static GpuTexture gpuTexture2;
    private static GpuTextureView gpuTextureView2;
    private static int intValue2;
    private static int intValue3;

    private ThemeInfectAnimation() {
    }

    public static void start(float var0, float var1, int var2) {
        priv_aqo(var0, var1, var2, true);
    }

    public static boolean isActive() {
        return active;
    }

    private static GpuTexture priv_tqo(String var0, int var1, int var2) {
        return RenderSystem.getDevice().createTexture(() -> var0, 5, TextureFormat.RGBA8, var1, var2, 1, 1);
    }

    private static void priv_aqo(float var0, float var1, int var2, boolean var3) {
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        if (framebuffer != null && framebuffer.getColorAttachment() != null) {
            int i = framebuffer.textureWidth;
            int j = framebuffer.textureHeight;
            if (i > 0 && j > 0) {
                priv_bqo(i, j);
                RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(framebuffer.getColorAttachment(), gpuTexture, 0, 0, 0, 0, 0, i, j);
                floatValue = var0;
                floatValue2 = var1;
                intValue = var2;
                flag = var3;
                floatValues = null;
                longValue2 = 2800L;
                longValue = System.currentTimeMillis();
                active = true;
            }
        }
    }

    private static void priv_bqo(int var0, int var1) {
        if (gpuBuffer == null) {
            byteBuffer = MemoryUtil.memAlloc(64);
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
            bytebuffer.putInt(0).flip();
            gpuBuffer2 = RenderSystem.getDevice().createBuffer(() -> "client:theme_infect_dummy_vertex", 32, bytebuffer);
            MemoryUtil.memFree(bytebuffer);
            gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:theme_infect_uniform", 136, 64L);
        }

        if (gpuTexture == null || var0 != intValue2 || var1 != intValue3) {
            if (gpuTexture != null) {
                gpuTextureView.close();
                gpuTexture.close();
                gpuTextureView2.close();
                gpuTexture2.close();
            }

            gpuTexture = priv_tqo("client:theme_infect_old", var0, var1);
            gpuTextureView = RenderSystem.getDevice().createTextureView(gpuTexture);
            gpuTexture2 = priv_tqo("client:theme_infect_new", var0, var1);
            gpuTextureView2 = RenderSystem.getDevice().createTextureView(gpuTexture2);
            intValue2 = var0;
            intValue3 = var1;
        }
    }

    public static void startStyle() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        float[] afloat = floatValues2;
        floatValues2 = null;
        if (afloat != null) {
            priv_aqo(floatValue3, floatValue4, 0, false);
        } else {
            priv_aqo((float)minecraftclient.getWindow().getScaledWidth() / 2.0F, (float)minecraftclient.getWindow().getScaledHeight() / 2.0F, 0, false);
        }

        floatValues = afloat;
        longValue2 = 1500L;
    }

    public static void keepLive(float var0, float var1, float var2, float var3, float var4, float var5) {
        floatValues2 = new float[]{var0, var1, var2, var3};
        floatValue3 = var4;
        floatValue4 = var5;
    }

    public static void render() {
        if (active) {
            float f = (float)(System.currentTimeMillis() - longValue) / (float)longValue2;
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            Framebuffer framebuffer = minecraftclient.getFramebuffer();
            if (!(f >= 1.0F)
                && framebuffer != null
                && framebuffer.getColorAttachment() != null
                && framebuffer.textureWidth == intValue2
                && framebuffer.textureHeight == intValue3) {
                Client.get().render2D().flushAll();
                float f1 = (float)minecraftclient.getWindow().getScaleFactor();
                byteBuffer.clear();
                byteBuffer.putFloat((float)intValue2)
                    .putFloat((float)intValue3)
                    .putFloat(f)
                    .putFloat((float)(System.currentTimeMillis() - longValue) / 1000.0F);
                byteBuffer.putFloat(floatValue * f1)
                    .putFloat((float)intValue3 - floatValue2 * f1)
                    .putFloat((float)Math.hypot((double)intValue2, (double)intValue3))
                    .putFloat(f1);
                byteBuffer.putFloat((float)(intValue >> 16 & 0xFF) / 255.0F)
                    .putFloat((float)(intValue >> 8 & 0xFF) / 255.0F)
                    .putFloat((float)(intValue & 0xFF) / 255.0F)
                    .putFloat(flag ? 1.0F : 0.0F);
                if (floatValues != null) {
                    byteBuffer.putFloat(floatValues[0] * f1)
                        .putFloat((float)intValue3 - (floatValues[1] + floatValues[3]) * f1)
                        .putFloat((floatValues[0] + floatValues[2]) * f1)
                        .putFloat((float)intValue3 - floatValues[1] * f1);
                } else {
                    byteBuffer.putFloat(0.0F).putFloat(0.0F).putFloat(-1.0F).putFloat(-1.0F);
                }

                byteBuffer.flip();
                CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
                commandencoder.copyTextureToTexture(framebuffer.getColorAttachment(), gpuTexture2, 0, 0, 0, 0, 0, intValue2, intValue3);
                commandencoder.writeToBuffer(gpuBuffer.slice(), byteBuffer);
                GpuBufferSlice gpubufferslice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
                RenderPass renderpass = commandencoder.createRenderPass(
                    () -> "client:theme_infect_pass", framebuffer.getColorAttachmentView(), OptionalInt.empty(), framebuffer.getDepthAttachmentView(), OptionalDouble.empty()
                );

                try {
                    renderpass.setPipeline(RENDER_PIPELINE);
                    renderpass.setVertexBuffer(0, gpuBuffer2);
                    renderpass.bindTexture("Sampler0", gpuTextureView, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
                    renderpass.bindTexture("Sampler1", gpuTextureView2, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
                    RenderSystem.bindDefaultUniforms(renderpass);
                    renderpass.setUniform("DynamicTransforms", gpubufferslice);
                    renderpass.setUniform("InfectData", gpuBuffer);
                    renderpass.draw(0, 6);
                } catch (Throwable var10) {
                    if (renderpass != null) {
                        try {
                            renderpass.close();
                        } catch (Throwable var9) {
                            var10.addSuppressed(var9);
                        }
                    }

                    throw var10;
                }

                if (renderpass != null) {
                    renderpass.close();
                }
            } else {
                active = false;
            }
        }
    }
}
