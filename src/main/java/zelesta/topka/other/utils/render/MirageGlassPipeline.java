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
public final class MirageGlassPipeline {
    private static final int INT_VALUE = 80;
    private static final Identifier IDENTIFIER = Identifier.of("client", "pipeline/mirage_glass");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "core/mirage_glass");
    private static final Identifier IDENTIFIER_3 = Identifier.of("client", "core/mirage_glass");
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(IDENTIFIER)
            .withVertexShader(IDENTIFIER_2)
            .withFragmentShader(IDENTIFIER_3)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("MirageGlassData", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final Vector4f VECTOR4F = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final Vector3f VECTOR3F = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static final int INT_VALUE_2 = 64;
    private static final MirageGlassPipeline.Inner_on[] INNER_ONS = new MirageGlassPipeline.Inner_on[64];
    private static final GpuBuffer[] GPU_BUFFERS = new GpuBuffer[64];
    private static int intValue = 0;
    private static GpuBuffer[] gpuBuffers;
    private static int intValue2;
    private static GpuBuffer gpuBuffer;
    private static ByteBuffer byteBuffer;
    private static boolean flag;
    public static final float PANEL_BLUR = 14.0F;
    public static final float PANEL_DISTORTION = 8.0F;
    public static final int PANEL_TINT = 1250857904;

    private static GpuBuffer priv_wsf() {
        GpuBuffer gpubuffer = gpuBuffers[intValue2];
        if (gpubuffer == null) {
            int i = intValue2;
            gpubuffer = RenderSystem.getDevice().createBuffer(() -> "client:mirage_glass_uniform_" + i, 136, 80L);
            gpuBuffers[intValue2] = gpubuffer;
        }

        intValue2 = (intValue2 + 1) % gpuBuffers.length;
        return gpubuffer;
    }

    public static void drawPanel(float var0, float var1, float var2, float var3, float var4, float var5) {
        draw(var0, var1, var2, var3, var4, 14.0F, 8.0F, 0.0F, 1250857904, var5);
    }

    private static void priv_psf() {
        if (!flag) {
            byteBuffer = MemoryUtil.memAlloc(80);
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
            bytebuffer.putInt(0);
            bytebuffer.flip();
            gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:mirage_glass_dummy_vertex", 32, bytebuffer);
            MemoryUtil.memFree(bytebuffer);
            gpuBuffers = new GpuBuffer[64];

            for (int i = 0; i < 64; i++) {
                INNER_ONS[i] = new MirageGlassPipeline.Inner_on();
            }

            flag = true;
        }
    }

    private MirageGlassPipeline() {
    }

    public static void flush() {
        if (intValue != 0) {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            if (minecraftclient != null && minecraftclient.getFramebuffer() != null && minecraftclient.getFramebuffer().getColorAttachment() != null) {
                GpuTextureView gputextureview = SceneSnapshot.ensureSnapshot(minecraftclient);
                if (gputextureview == null) {
                    intValue = 0;
                } else {
                    priv_psf();
                    int i = minecraftclient.getFramebuffer().textureWidth;
                    int j = minecraftclient.getFramebuffer().textureHeight;
                    float f = (float)i / 2.0F;
                    float f1 = (float)j / 2.0F;
                    float f2 = (float)(System.currentTimeMillis() % 1000000L) / 1000.0F;
                    CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();

                    for (int k = 0; k < intValue; k++) {
                        MirageGlassPipeline.Inner_on mirageglasspipeline$inner_on = INNER_ONS[k];
                        float f3 = (float)(mirageglasspipeline$inner_on.tintColor >> 24 & 0xFF) / 255.0F;
                        float f4 = (float)(mirageglasspipeline$inner_on.tintColor >> 16 & 0xFF) / 255.0F;
                        float f5 = (float)(mirageglasspipeline$inner_on.tintColor >> 8 & 0xFF) / 255.0F;
                        float f6 = (float)(mirageglasspipeline$inner_on.tintColor & 0xFF) / 255.0F;
                        byteBuffer.clear();
                        byteBuffer.putFloat(mirageglasspipeline$inner_on.x)
                            .putFloat(mirageglasspipeline$inner_on.y)
                            .putFloat(mirageglasspipeline$inner_on.width)
                            .putFloat(mirageglasspipeline$inner_on.height);
                        byteBuffer.putFloat(f).putFloat(f1).putFloat((float)i).putFloat((float)j);
                        byteBuffer.putFloat(mirageglasspipeline$inner_on.radius)
                            .putFloat(mirageglasspipeline$inner_on.blur)
                            .putFloat(mirageglasspipeline$inner_on.distortion)
                            .putFloat(mirageglasspipeline$inner_on.shine);
                        byteBuffer.putFloat(f4).putFloat(f5).putFloat(f6).putFloat(f3);
                        byteBuffer.putFloat(mirageglasspipeline$inner_on.alpha).putFloat(0.0F).putFloat(f2).putFloat(0.0F);
                        byteBuffer.flip();
                        GpuBuffer gpubuffer = priv_wsf();
                        commandencoder.writeToBuffer(gpubuffer.slice(0L, (long)byteBuffer.remaining()), byteBuffer);
                        GPU_BUFFERS[k] = gpubuffer;
                    }

                    GpuBufferSlice gpubufferslice = RenderSystem.getDynamicUniforms()
                        .write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
                    GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);

                    try {
                        RenderPass renderpass = commandencoder.createRenderPass(
                            () -> "client:mirage_glass_pass",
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

                            for (int l = 0; l < intValue; l++) {
                                renderpass.setUniform("MirageGlassData", GPU_BUFFERS[l]);
                                renderpass.draw(0, 6);
                                GPU_BUFFERS[l] = null;
                            }
                        } catch (Throwable var20) {
                            if (renderpass != null) {
                                try {
                                    renderpass.close();
                                } catch (Throwable var19) {
                                    var20.addSuppressed(var19);
                                }
                            }

                            throw var20;
                        }

                        if (renderpass != null) {
                            renderpass.close();
                        }
                    } finally {
                        intValue = 0;
                    }
                }
            } else {
                intValue = 0;
            }
        }
    }

    public static void close() {
        intValue = 0;

        for (int i = 0; i < 64; i++) {
            GPU_BUFFERS[i] = null;
        }

        if (gpuBuffers != null) {
            for (GpuBuffer gpubuffer : gpuBuffers) {
                if (gpubuffer != null) {
                    gpubuffer.close();
                }
            }

            gpuBuffers = null;
        }

        intValue2 = 0;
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

    public static void requestPanel(float var0, float var1, float var2, float var3, float var4, float var5) {
        requestGlass(var0, var1, var2, var3, var4, 14.0F, 8.0F, 0.0F, 1250857904, var5);
    }

    public static boolean hasPending() {
        return intValue > 0;
    }

    public static void draw(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8, float var9) {
        Batch2D.flushPending();
        requestGlass(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9);
        flush();
    }

    public static void markNewFrame() {
        SceneSnapshot.markNewFrame();
    }

    public static void requestGlass(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8, float var9) {
        if (!(var9 <= 0.01F) && !(var2 <= 0.5F) && !(var3 <= 0.5F)) {
            priv_psf();
            if (intValue >= 64) {
                flush();
            }

            MirageGlassPipeline.Inner_on mirageglasspipeline$inner_on = INNER_ONS[intValue++];
            mirageglasspipeline$inner_on.x = var0;
            mirageglasspipeline$inner_on.y = var1;
            mirageglasspipeline$inner_on.width = var2;
            mirageglasspipeline$inner_on.height = var3;
            mirageglasspipeline$inner_on.radius = var4;
            mirageglasspipeline$inner_on.blur = var5;
            mirageglasspipeline$inner_on.distortion = var6;
            mirageglasspipeline$inner_on.shine = var7;
            mirageglasspipeline$inner_on.tintColor = var8;
            mirageglasspipeline$inner_on.alpha = var9;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_on {
        public float x;
        public float y;
        public float width;
        public float height;
        public float radius;
        public float blur;
        public float distortion;
        public float shine;
        public int tintColor;
        public float alpha;
    }
}
