package zelesta.topka.features.module.impl.render.cars;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.MinecraftClient;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public final class CarSurfacePipeline {
    private static final int VERTEX_SIZE = VertexFormats.POSITION_TEXTURE_COLOR_NORMAL.getVertexSize();
    private static final RenderPipeline RENDER_PIPELINE = RenderPipeline.builder(new Snippet[0])
        .withLocation(CarModels.id("pipeline/porsche_surface"))
        .withVertexShader(CarModels.id("core/porsche_surface"))
        .withFragmentShader(CarModels.id("core/porsche_surface"))
        .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
        .withUniform("Projection", UniformType.UNIFORM_BUFFER)
        .withUniform("PorscheSurface", UniformType.UNIFORM_BUFFER)
        .withSampler("SurfaceSampler")
        .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
        .withDepthWrite(true)
        .withCull(false)
        .withoutBlend()
        .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR_NORMAL, DrawMode.TRIANGLES)
        .build();
    private static GpuBuffer buffer;
    private static GpuBuffer buffer2;
    private static ByteBuffer byteBuffer;
    private static ByteBuffer byteBuffer2;

    private CarSurfacePipeline() {
    }

    public static void close() {
        if (buffer != null) {
            buffer.close();
        }

        if (buffer2 != null) {
            buffer2.close();
        }

        if (byteBuffer != null) {
            MemoryUtil.memFree(byteBuffer);
        }

        if (byteBuffer2 != null) {
            MemoryUtil.memFree(byteBuffer2);
        }

        buffer = null;
        buffer2 = null;
        byteBuffer = null;
        byteBuffer2 = null;
    }

    public static void draw(
        WorldRenderContext worldRenderContext, GpuTextureView glTextureView, GpuSampler gpuSampler, Matrix4f body, float[] var4, float[] var5, float var6, float var7, float var8
    ) {
        if (var4.length == 12 && var5.length == 8) {
            float[] afloat = new float[18];
            float[] afloat1 = new float[12];
            int[] aint = new int[]{0, 1, 2, 0, 2, 3};

            for (int i = 0; i < 6; i++) {
                System.arraycopy(var4, aint[i] * 3, afloat, i * 3, 3);
                System.arraycopy(var5, aint[i] * 2, afloat1, i * 2, 2);
            }

            float length = new Vector3f(var4[3] - var4[0], var4[4] - var4[1], var4[5] - var4[2]).length();
            float length2 = new Vector3f(var4[9] - var4[0], var4[10] - var4[1], var4[11] - var4[2]).length();
            drawSurface(glTextureView, gpuSampler, body, afloat, afloat1, var6, var7, var8, length / Math.max(0.001F, length2));
        } else {
            throw new IllegalArgumentException("Surface needs four corners");
        }
    }

    public static void drawTriangles(WorldRenderContext worldRenderContext, GpuTextureView glTextureView, GpuSampler gpuSampler, Matrix4f body, float[] var4, float[] var5, float var6) {
        drawSurface(glTextureView, gpuSampler, body, var4, var5, 0.0F, var6, 0.0F, 1.0F);
    }

    private static void ensureBuffers(int var0) {
        GpuDevice device = RenderSystem.getDevice();
        if (buffer2 == null) {
            buffer2 = device.createBuffer(() -> "Porsche surface material", 136, 80L);
            byteBuffer2 = MemoryUtil.memAlloc(80);
        }

        if (byteBuffer == null || byteBuffer.capacity() < var0) {
            int i = Math.max(4096, Integer.highestOneBit(Math.max(1, var0 - 1)) << 1);
            byteBuffer = byteBuffer == null ? MemoryUtil.memAlloc(i) : MemoryUtil.memRealloc(byteBuffer, i);
            if (buffer != null) {
                buffer.close();
            }

            buffer = device.createBuffer(() -> "Porsche surface triangles", 40, (long)i);
        }
    }

    private static void drawSurface(
        GpuTextureView glTextureView, GpuSampler gpuSampler, Matrix4f body, float[] var3, float[] var4, float var5, float var6, float var7, float var8
    ) {
        if (glTextureView != null && var3.length != 0) {
            int i = var3.length / 3;
            if (var3.length % 9 != 0 || var4.length != i * 2) {
                throw new IllegalArgumentException("Invalid surface triangles");
            }

            GpuDevice device = RenderSystem.getDevice();
            if (!device.precompilePipeline(RENDER_PIPELINE).isValid()) {
                throw new IllegalStateException("Porsche surface shader failed");
            }

            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            if (framebuffer.getColorAttachmentView() != null && framebuffer.getDepthAttachmentView() != null) {
                ensureBuffers(i * VERTEX_SIZE);
                byteBuffer.clear();

                for (int b0 = 0; b0 < i; b0 = (byte)(b0 + 3)) {
                    int j = b0 * 3;
                    Vector3f vector3f = new Vector3f(var3[j + 3] - var3[j], var3[j + 4] - var3[j + 1], var3[j + 5] - var3[j + 2])
                        .cross(var3[j + 6] - var3[j], var3[j + 7] - var3[j + 1], var3[j + 8] - var3[j + 2]);
                    if (vector3f.lengthSquared() < 1.0E-14F) {
                        vector3f.set(0.0F, 0.0F, -1.0F);
                    } else {
                        vector3f.normalize();
                    }

                    for (int k = b0; k < b0 + 3; k++) {
                        byteBuffer.putFloat(var3[k * 3]).putFloat(var3[k * 3 + 1]).putFloat(var3[k * 3 + 2]);
                        byteBuffer.putFloat(var4[k * 2]).putFloat(var4[k * 2 + 1]).putInt(-1);
                        byteBuffer.put((byte)Math.round(vector3f.x * 127.0F))
                            .put((byte)Math.round(vector3f.y * 127.0F))
                            .put((byte)Math.round(vector3f.z * 127.0F))
                            .put((byte)0);
                    }
                }

                byteBuffer.flip();
                CommandEncoder commandEncoder = device.createCommandEncoder();
                commandEncoder.writeToBuffer(buffer.slice(0L, (long)byteBuffer.remaining()), byteBuffer);
                commandEncoder.writeToBuffer(
                    buffer2.slice(), Std140Builder.intoBuffer(byteBuffer2.clear()).putMat4f(body).putVec4(var5, var6, var7, var8).get()
                );
                GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms()
                    .write(CarRenderer.modelView(), new Vector4f(1.0F), new Vector3f(), new Matrix4f());
                RenderPass renderPass = commandEncoder.createRenderPass(
                    () -> "Porsche cabin surface", framebuffer.getColorAttachmentView(), OptionalInt.empty(), framebuffer.getDepthAttachmentView(), OptionalDouble.empty()
                );

                try {
                    renderPass.setPipeline(RENDER_PIPELINE);
                    RenderSystem.bindDefaultUniforms(renderPass);
                    renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
                    renderPass.setUniform("PorscheSurface", buffer2);
                    renderPass.bindTexture("SurfaceSampler", glTextureView, gpuSampler);
                    renderPass.setVertexBuffer(0, buffer);
                    renderPass.draw(0, i);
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
    }
}
