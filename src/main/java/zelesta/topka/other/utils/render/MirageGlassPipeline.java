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
    private static final Identifier MIRAGE_GLASS = Identifier.of("client", "pipeline/mirage_glass");
    private static final Identifier MIRAGE_GLASS_2 = Identifier.of("client", "core/mirage_glass");
    private static final Identifier MIRAGE_GLASS_3 = Identifier.of("client", "core/mirage_glass");
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(MIRAGE_GLASS)
            .withVertexShader(MIRAGE_GLASS_2)
            .withFragmentShader(MIRAGE_GLASS_3)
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
    private static GpuBuffer buffer;
    private static ByteBuffer byteBuffer;
    private static boolean flag;
    public static final float PANEL_BLUR = 14.0F;
    public static final float PANEL_DISTORTION = 8.0F;
    public static final int PANEL_TINT = 1250857904;

    private static GpuBuffer nextUniformBuffer() {
        GpuBuffer gpuBuffer = gpuBuffers[intValue2];
        if (gpuBuffer == null) {
            int i = intValue2;
            gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:mirage_glass_uniform_" + i, 136, 80L);
            gpuBuffers[intValue2] = gpuBuffer;
        }

        intValue2 = (intValue2 + 1) % gpuBuffers.length;
        return gpuBuffer;
    }

    public static void drawPanel(float x, float y, float width, float height, float radius, float alpha) {
        draw(x, y, width, height, radius, 14.0F, 8.0F, 0.0F, 1250857904, alpha);
    }

    private static void ensureInitialized() {
        if (!flag) {
            byteBuffer = MemoryUtil.memAlloc(80);
            ByteBuffer buffer2 = MemoryUtil.memAlloc(4);
            buffer2.putInt(0);
            buffer2.flip();
            buffer = RenderSystem.getDevice().createBuffer(() -> "client:mirage_glass_dummy_vertex", 32, buffer2);
            MemoryUtil.memFree(buffer2);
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
            MinecraftClient client = MinecraftClient.getInstance();
            if (client != null && client.getFramebuffer() != null && client.getFramebuffer().getColorAttachment() != null) {
                GpuTextureView gpuTextureView = SceneSnapshot.ensureSnapshot(client);
                if (gpuTextureView == null) {
                    intValue = 0;
                } else {
                    ensureInitialized();
                    int textureWidth = client.getFramebuffer().textureWidth;
                    int textureHeight = client.getFramebuffer().textureHeight;
                    float halfTextureWidth = (float)textureWidth / 2.0F;
                    float halfTextureHeight = (float)textureHeight / 2.0F;
                    float f2 = (float)(System.currentTimeMillis() % 1000000L) / 1000.0F;
                    CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();

                    for (int k = 0; k < intValue; k++) {
                        MirageGlassPipeline.Inner_on innerOn = INNER_ONS[k];
                        float f3 = (float)(innerOn.tintColor >> 24 & 0xFF) / 255.0F;
                        float f4 = (float)(innerOn.tintColor >> 16 & 0xFF) / 255.0F;
                        float f5 = (float)(innerOn.tintColor >> 8 & 0xFF) / 255.0F;
                        float f6 = (float)(innerOn.tintColor & 0xFF) / 255.0F;
                        byteBuffer.clear();
                        byteBuffer.putFloat(innerOn.x)
                            .putFloat(innerOn.y)
                            .putFloat(innerOn.width)
                            .putFloat(innerOn.height);
                        byteBuffer.putFloat(halfTextureWidth).putFloat(halfTextureHeight).putFloat((float)textureWidth).putFloat((float)textureHeight);
                        byteBuffer.putFloat(innerOn.radius)
                            .putFloat(innerOn.blur)
                            .putFloat(innerOn.distortion)
                            .putFloat(innerOn.shine);
                        byteBuffer.putFloat(f4).putFloat(f5).putFloat(f6).putFloat(f3);
                        byteBuffer.putFloat(innerOn.alpha).putFloat(0.0F).putFloat(f2).putFloat(0.0F);
                        byteBuffer.flip();
                        GpuBuffer gpuBuffer = nextUniformBuffer();
                        commandEncoder.writeToBuffer(gpuBuffer.slice(0L, (long)byteBuffer.remaining()), byteBuffer);
                        GPU_BUFFERS[k] = gpuBuffer;
                    }

                    GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms()
                        .write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
                    GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);

                    try {
                        RenderPass renderPass = commandEncoder.createRenderPass(
                            () -> "client:mirage_glass_pass",
                            client.getFramebuffer().getColorAttachmentView(),
                            OptionalInt.empty(),
                            client.getFramebuffer().getDepthAttachmentView(),
                            OptionalDouble.empty()
                        );

                        try {
                            RenderStateGuard.apply(renderPass);
                            renderPass.setPipeline(RENDER_PIPELINE);
                            renderPass.setVertexBuffer(0, buffer);
                            renderPass.bindTexture("Sampler0", gpuTextureView, gpuSampler);
                            RenderSystem.bindDefaultUniforms(renderPass);
                            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);

                            for (int l = 0; l < intValue; l++) {
                                renderPass.setUniform("MirageGlassData", GPU_BUFFERS[l]);
                                renderPass.draw(0, 6);
                                GPU_BUFFERS[l] = null;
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
            for (GpuBuffer gpuBuffer : gpuBuffers) {
                if (gpuBuffer != null) {
                    gpuBuffer.close();
                }
            }

            gpuBuffers = null;
        }

        intValue2 = 0;
        if (buffer != null) {
            buffer.close();
            buffer = null;
        }

        if (byteBuffer != null) {
            MemoryUtil.memFree(byteBuffer);
            byteBuffer = null;
        }

        flag = false;
    }

    public static void requestPanel(float x, float y, float width, float height, float radius, float getAlpha) {
        requestGlass(x, y, width, height, radius, 14.0F, 8.0F, 0.0F, 1250857904, getAlpha);
    }

    public static boolean hasPending() {
        return intValue > 0;
    }

    public static void draw(float x, float y, float width, float height, float radius, float blur, float distortion, float shine, int tintColor, float alpha) {
        Batch2D.flushPending();
        requestGlass(x, y, width, height, radius, blur, distortion, shine, tintColor, alpha);
        flush();
    }

    public static void markNewFrame() {
        SceneSnapshot.markNewFrame();
    }

    public static void requestGlass(float x, float y, float width, float height, float radius, float blur, float distortion, float shine, int tintColor, float alpha) {
        if (!(alpha <= 0.01F) && !(width <= 0.5F) && !(height <= 0.5F)) {
            ensureInitialized();
            if (intValue >= 64) {
                flush();
            }

            MirageGlassPipeline.Inner_on innerOn = INNER_ONS[intValue++];
            innerOn.x = x;
            innerOn.y = y;
            innerOn.width = width;
            innerOn.height = height;
            innerOn.radius = radius;
            innerOn.blur = blur;
            innerOn.distortion = distortion;
            innerOn.shine = shine;
            innerOn.tintColor = tintColor;
            innerOn.alpha = alpha;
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
