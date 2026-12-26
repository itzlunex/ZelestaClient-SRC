package zelesta.hud.render.gpu;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.RenderSystem.ShapeIndexBuffer;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.IndexType;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.BuiltBuffer.DrawParameters;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;
import zelesta.topka.other.utils.render.KawaseBlur;

@Environment(EnvType.CLIENT)
public final class ScreenPass {
    private static final Vector4f VECTOR4F = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final Vector3f VECTOR3F = new Vector3f();
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static GpuBuffer gpuBuffer;

    private ScreenPass() {
    }

    public static BufferBuilder beginPhase(KawaseBlur var0) {
        return Tessellator.getInstance().begin(var0.mode(), var0.vertexFormat());
    }

    public static boolean screen(KawaseBlur var0, BlendMode var1, GpuTextureView var2, boolean var3) {
        if (var0.ready(var1) && priv_aaay(var0)) {
            GpuBufferSlice gpubufferslice = var0.upload(var0.snapshotValues());
            ShapeIndexBuffer shapeindexbuffer = RenderSystem.getSequentialBuffer(DrawMode.QUADS);
            GpuBuffer gpubuffer = shapeindexbuffer.getIndexBuffer(6);
            RenderPass renderpass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(() -> "zelesta " + var0.name(), var2, var3 ? OptionalInt.of(0) : OptionalInt.empty());

            try {
                renderpass.setPipeline(var0.pipeline(var1));
                if (gpubufferslice != null) {
                    renderpass.setUniform("MineeParams", gpubufferslice);
                }

                priv_bbay(renderpass, var0);
                renderpass.setVertexBuffer(0, priv_yay());
                renderpass.setIndexBuffer(gpubuffer, shapeindexbuffer.getIndexType());
                renderpass.drawIndexed(0, 0, 6, 1);
            } catch (Throwable var11) {
                if (renderpass != null) {
                    try {
                        renderpass.close();
                    } catch (Throwable var10) {
                        var11.addSuppressed(var10);
                    }
                }

                throw var11;
            }

            if (renderpass != null) {
                renderpass.close();
            }

            return true;
        } else {
            return false;
        }
    }

    public static boolean renderPreparedDraws(
        KawaseBlur var0, BlendMode var1, KawaseBlur.Mode_be var2, BuiltBuffer var3, GpuTextureView var4, GpuTextureView var5, Matrix4fc var6
    ) {
        if (var0.ready(var1, var2) && priv_aaay(var0)) {
            DrawParameters drawparameters = var3.getDrawParameters();
            GpuBufferSlice gpubufferslice = var0.upload(var0.snapshotValues());
            GpuBufferSlice gpubufferslice1 = RenderSystem.getDynamicUniforms().write(var6, VECTOR4F, VECTOR3F, MATRIX4F);
            GpuBuffer gpubuffer = drawparameters.format().uploadImmediateVertexBuffer(var3.getBuffer());
            ShapeIndexBuffer shapeindexbuffer = RenderSystem.getSequentialBuffer(drawparameters.mode());
            GpuBuffer gpubuffer1 = shapeindexbuffer.getIndexBuffer(drawparameters.indexCount());
            IndexType indextype = shapeindexbuffer.getIndexType();
            RenderPass renderpass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(
                    () -> "zelesta " + var0.name(), var4, OptionalInt.empty(), var2 == KawaseBlur.Mode_be.NONE ? null : var5, OptionalDouble.empty()
                );

            try {
                renderpass.setPipeline(var0.pipeline(var1, var2));
                RenderSystem.bindDefaultUniforms(renderpass);
                renderpass.setUniform("DynamicTransforms", gpubufferslice1);
                if (gpubufferslice != null) {
                    renderpass.setUniform("MineeParams", gpubufferslice);
                }

                priv_bbay(renderpass, var0);
                renderpass.setVertexBuffer(0, gpubuffer);
                renderpass.setIndexBuffer(gpubuffer1, indextype);
                renderpass.drawIndexed(0, 0, drawparameters.indexCount(), 1);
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

            return true;
        } else {
            return false;
        }
    }

    public static boolean renderPreparedDraws(
        KawaseBlur var0, BlendMode var1, KawaseBlur.Mode_be var2, BufferBuilder var3, GpuTextureView var4, GpuTextureView var5, Matrix4fc var6
    ) {
        BuiltBuffer builtbuffer = var3.endNullable();
        if (builtbuffer == null) {
            return false;
        } else {
            BuiltBuffer builtbuffer1 = builtbuffer;

            boolean flag;
            try {
                flag = renderPreparedDraws(var0, var1, var2, builtbuffer, var4, var5, var6);
            } catch (Throwable var13) {
                if (builtbuffer != null) {
                    try {
                        builtbuffer1.close();
                    } catch (Throwable var12) {
                        var13.addSuppressed(var12);
                    }
                }

                throw var13;
            }

            if (builtbuffer != null) {
                builtbuffer.close();
            }

            return flag;
        }
    }

    public static VertexFormat screenFormat() {
        return VertexFormats.POSITION;
    }

    private static void priv_bbay(RenderPass var0, KawaseBlur var1) {
        for (Entry entry : var1.currentTextures().entrySet()) {
            var0.bindTexture(
                (String)entry.getKey(), ((KawaseBlur.CurrentTexture)entry.getValue()).view(), ((KawaseBlur.CurrentTexture)entry.getValue()).sampler()
            );
        }
    }

    private static boolean priv_aaay(KawaseBlur var0) {
        Map map = var0.currentTextures();

        for (String s : var0.getSamplers()) {
            if (!map.containsKey(s)) {
                return false;
            }
        }

        return true;
    }

    private static GpuBuffer priv_yay() {
        if (gpuBuffer == null || gpuBuffer.isClosed()) {
            MemoryStack memorystack = MemoryStack.stackPush();

            try {
                ByteBuffer bytebuffer = memorystack.malloc(48);
                float[] afloat = new float[]{0.0F, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 0.0F, 1.0F};

                for (int i = 0; i < 4; i++) {
                    bytebuffer.putFloat(afloat[i * 2]).putFloat(afloat[i * 2 + 1]).putFloat(0.0F);
                }

                bytebuffer.flip();
                gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "zelesta screen quad", 32, bytebuffer);
            } catch (Throwable var5) {
                if (memorystack != null) {
                    try {
                        memorystack.close();
                    } catch (Throwable var4) {
                        var5.addSuppressed(var4);
                    }
                }

                throw var5;
            }

            if (memorystack != null) {
                memorystack.close();
            }
        }

        return gpuBuffer;
    }
}
