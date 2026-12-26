package zelesta.topka.other.utils.render;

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
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class LiquidGlassPipeline {
    private static final Identifier IDENTIFIER = Identifier.of("client", "pipeline/liquid_glass");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "core/liquid_glass");
    private static final Identifier IDENTIFIER_3 = Identifier.of("client", "core/liquid_glass");
    private static final Vector3f VECTOR3F = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static final Vector4f VECTOR4F = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final int INT_VALUE = 160;
    private static final int INT_VALUE_2 = 16;
    private static final long LONG_VALUE = 10L;
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(IDENTIFIER)
            .withVertexShader(IDENTIFIER_2)
            .withFragmentShader(IDENTIFIER_3)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("LiquidGlassData", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static GpuBuffer[] gpuBuffers;
    private static int intValue = 0;
    private static GpuBuffer gpuBuffer;
    private static ByteBuffer byteBuffer;
    private static boolean flag;

    public static void drawMerged(
        float var0,
        float var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        int var9,
        float var10,
        float var11,
        float var12,
        float var13,
        float var14,
        float var15,
        float var16
    ) {
        float f = Math.max(0.0F, var16);
        float f1 = Math.min(var0, var4) - f;
        float f2 = Math.min(var1, var5) - f;
        float f3 = Math.max(var0 + var2, var4 + var6) + f;
        float f4 = Math.max(var1 + var3, var5 + var7) + f;
        priv_usd(
            f1,
            f2,
            f3 - f1,
            f4 - f2,
            var0,
            var1,
            var2,
            var3,
            var4,
            var5,
            var6,
            var7,
            new float[]{var8, var8, var8, var8},
            var9,
            var10,
            var11,
            var12,
            var13,
            var14,
            var15,
            var16,
            2
        );
    }

    private static void priv_esd() {
        if (!flag) {
            byteBuffer = MemoryUtil.memAlloc(160);
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
            bytebuffer.putInt(0);
            bytebuffer.flip();
            gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:liquid_glass_dummy_vertex", 32, bytebuffer);
            MemoryUtil.memFree(bytebuffer);
            gpuBuffers = new GpuBuffer[16];
            flag = true;
        }
    }

    private static GpuBuffer priv_isd() {
        GpuBuffer gpubuffer = gpuBuffers[intValue];
        if (gpubuffer == null) {
            int i = intValue;
            gpubuffer = RenderSystem.getDevice().createBuffer(() -> "client:liquid_glass_uniform_" + i, 136, 160L);
            gpuBuffers[intValue] = gpubuffer;
        }

        intValue = (intValue + 1) % 16;
        return gpubuffer;
    }

    private static void priv_usd(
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
        float[] var12,
        int var13,
        float var14,
        float var15,
        float var16,
        float var17,
        float var18,
        float var19,
        float var20,
        int var21
    ) {
        if (!(var2 <= 0.0F) && !(var3 <= 0.0F) && !(var14 <= 0.01F)) {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            if (minecraftclient.getFramebuffer() != null) {
                GpuTextureView gputextureview = SceneSnapshot.ensureSnapshot(minecraftclient);
                if (gputextureview != null) {
                    priv_esd();
                    float f = (float)minecraftclient.getFramebuffer().textureWidth;
                    float f1 = (float)minecraftclient.getFramebuffer().textureHeight;
                    boolean flagx = Render2D.inOverlayMode;
                    float f2 = flagx ? f / 2.0F : (float)minecraftclient.getWindow().getScaledWidth();
                    float f3 = flagx ? f1 / 2.0F : (float)minecraftclient.getWindow().getScaledHeight();
                    float f4 = flagx ? 2.0F : (f2 > 0.0F ? f / f2 : 1.0F);
                    byteBuffer.clear();
                    byteBuffer.putFloat(var0);
                    byteBuffer.putFloat(var1);
                    byteBuffer.putFloat(var2);
                    byteBuffer.putFloat(var3);
                    byteBuffer.putFloat(f2);
                    byteBuffer.putFloat(f3);
                    byteBuffer.putFloat(f4);
                    byteBuffer.putFloat(var14);
                    byteBuffer.putFloat(f);
                    byteBuffer.putFloat(f1);
                    byteBuffer.putFloat(0.0F);
                    byteBuffer.putFloat(0.0F);
                    byteBuffer.putFloat(Math.max(0.0F, var12[0]));
                    byteBuffer.putFloat(Math.max(0.0F, var12[1]));
                    byteBuffer.putFloat(Math.max(0.0F, var12[2]));
                    byteBuffer.putFloat(Math.max(0.0F, var12[3]));
                    byteBuffer.putFloat(0.0F);
                    byteBuffer.putFloat(0.0F);
                    byteBuffer.putFloat(0.0F);
                    byteBuffer.putFloat(0.0F);
                    float f5 = (float)(var13 >> 24 & 0xFF) / 255.0F;
                    float f6 = (float)(var13 >> 16 & 0xFF) / 255.0F;
                    float f7 = (float)(var13 >> 8 & 0xFF) / 255.0F;
                    float f8 = (float)(var13 & 0xFF) / 255.0F;
                    byteBuffer.putFloat(f6);
                    byteBuffer.putFloat(f7);
                    byteBuffer.putFloat(f8);
                    byteBuffer.putFloat(f5);
                    byteBuffer.putFloat(Math.max(0.0F, var15));
                    byteBuffer.putFloat(Math.max(0.0F, var16));
                    byteBuffer.putFloat(Math.max(0.0F, var17));
                    byteBuffer.putFloat(Math.max(0.0F, var18));
                    byteBuffer.putFloat(var4);
                    byteBuffer.putFloat(var5);
                    byteBuffer.putFloat(var6);
                    byteBuffer.putFloat(var7);
                    byteBuffer.putFloat(var21 > 1 ? var8 : var4);
                    byteBuffer.putFloat(var21 > 1 ? var9 : var5);
                    byteBuffer.putFloat(var21 > 1 ? var10 : var6);
                    byteBuffer.putFloat(var21 > 1 ? var11 : var7);
                    byteBuffer.putFloat(var21 >= 2 ? 2.0F : 1.0F);
                    byteBuffer.putFloat(Math.max(0.0F, var20));
                    byteBuffer.putFloat(Math.max(0.0F, var19));
                    byteBuffer.putFloat((float)(System.currentTimeMillis() % 1000000L) / 1000.0F);
                    byteBuffer.flip();
                    GpuBuffer gpubuffer = priv_isd();
                    CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
                    commandencoder.writeToBuffer(gpubuffer.slice(0L, (long)byteBuffer.remaining()), byteBuffer);
                    GpuBufferSlice gpubufferslice = RenderSystem.getDynamicUniforms()
                        .write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
                    GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
                    RenderPass renderpass = commandencoder.createRenderPass(
                        () -> "client:liquid_glass_pass",
                        minecraftclient.getFramebuffer().getColorAttachmentView(),
                        OptionalInt.empty(),
                        minecraftclient.getFramebuffer().getDepthAttachmentView(),
                        OptionalDouble.empty()
                    );

                    try {
                        RenderStateGuard.apply(renderpass);
                        renderpass.setPipeline(RENDER_PIPELINE);
                        renderpass.setVertexBuffer(0, gpuBuffer);
                        renderpass.bindTexture("Sampler0", gputextureview, gpusampler);
                        RenderSystem.bindDefaultUniforms(renderpass);
                        renderpass.setUniform("DynamicTransforms", gpubufferslice);
                        renderpass.setUniform("LiquidGlassData", gpubuffer);
                        renderpass.draw(0, 6);
                    } catch (Throwable var42) {
                        if (renderpass != null) {
                            try {
                                renderpass.close();
                            } catch (Throwable var41) {
                                var42.addSuppressed(var41);
                            }
                        }

                        throw var42;
                    }

                    if (renderpass != null) {
                        renderpass.close();
                    }
                }
            }
        }
    }

    public void close() {
        if (gpuBuffers != null) {
            for (GpuBuffer gpubuffer : gpuBuffers) {
                if (gpubuffer != null) {
                    gpubuffer.close();
                }
            }

            gpuBuffers = null;
        }

        intValue = 0;
        if (gpuBuffer != null) {
            gpuBuffer.close();
            gpuBuffer = null;
        }

        if (byteBuffer != null) {
            MemoryUtil.memFree(byteBuffer);
            byteBuffer = null;
        }

        flag = false;
    }

    public static void draw(
        float var0, float var1, float var2, float var3, float[] var4, int var5, float var6, float var7, float var8, float var9, float var10, float var11
    ) {
        float f = Math.max(var9, 4.0F);
        priv_usd(
            var0 - f,
            var1 - f,
            var2 + f * 2.0F,
            var3 + f * 2.0F,
            var0,
            var1,
            var2,
            var3,
            var0,
            var1,
            var2,
            var3,
            var4,
            var5,
            var6,
            var7,
            var8,
            var9,
            var10,
            var11,
            0.0F,
            1
        );
    }

    public static void draw(float var0, float var1, float var2, float var3, float var4, int var5, float var6) {
        draw(var0, var1, var2, var3, new float[]{var4, var4, var4, var4}, var5, var6, 12.0F, 3.0F, 4.0F, 3.0F, 2.5F);
    }

    public static void markNewFrame() {
        SceneSnapshot.markNewFrame();
    }
}
