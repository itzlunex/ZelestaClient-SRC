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
    private static final int INT_VALUE = VertexFormats.POSITION_TEXTURE_COLOR_NORMAL.getVertexSize();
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
    private static GpuBuffer gpuBuffer;
    private static GpuBuffer gpuBuffer2;
    private static ByteBuffer byteBuffer;
    private static ByteBuffer byteBuffer2;

    private CarSurfacePipeline() {
    }

    public static void close() {
        if (gpuBuffer != null) {
            gpuBuffer.close();
        }

        if (gpuBuffer2 != null) {
            gpuBuffer2.close();
        }

        if (byteBuffer != null) {
            MemoryUtil.memFree(byteBuffer);
        }

        if (byteBuffer2 != null) {
            MemoryUtil.memFree(byteBuffer2);
        }

        gpuBuffer = null;
        gpuBuffer2 = null;
        byteBuffer = null;
        byteBuffer2 = null;
    }

    public static void draw(
        WorldRenderContext var0, GpuTextureView var1, GpuSampler var2, Matrix4f var3, float[] var4, float[] var5, float var6, float var7, float var8
    ) {
        if (var4.length == 12 && var5.length == 8) {
            float[] afloat = new float[18];
            float[] afloat1 = new float[12];
            int[] aint = new int[]{0, 1, 2, 0, 2, 3};

            for (int i = 0; i < 6; i++) {
                System.arraycopy(var4, aint[i] * 3, afloat, i * 3, 3);
                System.arraycopy(var5, aint[i] * 2, afloat1, i * 2, 2);
            }

            float f1 = new Vector3f(var4[3] - var4[0], var4[4] - var4[1], var4[5] - var4[2]).length();
            float f = new Vector3f(var4[9] - var4[0], var4[10] - var4[1], var4[11] - var4[2]).length();
            priv_pkt(var1, var2, var3, afloat, afloat1, var6, var7, var8, f1 / Math.max(0.001F, f));
        } else {
            throw new IllegalArgumentException("Surface needs four corners");
        }
    }

    public static void drawTriangles(WorldRenderContext var0, GpuTextureView var1, GpuSampler var2, Matrix4f var3, float[] var4, float[] var5, float var6) {
        priv_pkt(var1, var2, var3, var4, var5, 0.0F, var6, 0.0F, 1.0F);
    }

    private static void priv_wkt(int var0) {
        GpuDevice gpudevice = RenderSystem.getDevice();
        if (gpuBuffer2 == null) {
            gpuBuffer2 = gpudevice.createBuffer(() -> "Porsche surface material", 136, 80L);
            byteBuffer2 = MemoryUtil.memAlloc(80);
        }

        if (byteBuffer == null || byteBuffer.capacity() < var0) {
            int i = Math.max(4096, Integer.highestOneBit(Math.max(1, var0 - 1)) << 1);
            byteBuffer = byteBuffer == null ? MemoryUtil.memAlloc(i) : MemoryUtil.memRealloc(byteBuffer, i);
            if (gpuBuffer != null) {
                gpuBuffer.close();
            }

            gpuBuffer = gpudevice.createBuffer(() -> "Porsche surface triangles", 40, (long)i);
        }
    }

    private static void priv_pkt(
        GpuTextureView var0, GpuSampler var1, Matrix4f var2, float[] var3, float[] var4, float var5, float var6, float var7, float var8
    ) {
        if (var0 != null && var3.length != 0) {
            int i = var3.length / 3;
            if (var3.length % 9 != 0 || var4.length != i * 2) {
                throw new IllegalArgumentException("Invalid surface triangles");
            }

            GpuDevice gpudevice = RenderSystem.getDevice();
            if (!gpudevice.precompilePipeline(RENDER_PIPELINE).isValid()) {
                throw new IllegalStateException("Porsche surface shader failed");
            }

            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            if (framebuffer.getColorAttachmentView() != null && framebuffer.getDepthAttachmentView() != null) {
                priv_wkt(i * INT_VALUE);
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
                CommandEncoder commandencoder = gpudevice.createCommandEncoder();
                commandencoder.writeToBuffer(gpuBuffer.slice(0L, (long)byteBuffer.remaining()), byteBuffer);
                commandencoder.writeToBuffer(
                    gpuBuffer2.slice(), Std140Builder.intoBuffer(byteBuffer2.clear()).putMat4f(var2).putVec4(var5, var6, var7, var8).get()
                );
                GpuBufferSlice gpubufferslice = RenderSystem.getDynamicUniforms()
                    .write(CarRenderer.modelView(), new Vector4f(1.0F), new Vector3f(), new Matrix4f());
                RenderPass renderpass = commandencoder.createRenderPass(
                    () -> "Porsche cabin surface", framebuffer.getColorAttachmentView(), OptionalInt.empty(), framebuffer.getDepthAttachmentView(), OptionalDouble.empty()
                );

                try {
                    renderpass.setPipeline(RENDER_PIPELINE);
                    RenderSystem.bindDefaultUniforms(renderpass);
                    renderpass.setUniform("DynamicTransforms", gpubufferslice);
                    renderpass.setUniform("PorscheSurface", gpuBuffer2);
                    renderpass.bindTexture("SurfaceSampler", var0, var1);
                    renderpass.setVertexBuffer(0, gpuBuffer);
                    renderpass.draw(0, i);
                } catch (Throwable var18) {
                    if (renderpass != null) {
                        try {
                            renderpass.close();
                        } catch (Throwable var17) {
                            var18.addSuppressed(var17);
                        }
                    }

                    throw var18;
                }

                if (renderpass != null) {
                    renderpass.close();
                }
            }
        }
    }
}
