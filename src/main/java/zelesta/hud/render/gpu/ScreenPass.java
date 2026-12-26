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
    private static GpuBuffer buffer;

    private ScreenPass() {
    }

    public static BufferBuilder beginPhase(KawaseBlur kawaseBlur) {
        return Tessellator.getInstance().begin(kawaseBlur.mode(), kawaseBlur.vertexFormat());
    }

    public static boolean screen(KawaseBlur kawaseUp, BlendMode replace, GpuTextureView view, boolean var3) {
        if (kawaseUp.ready(replace) && hasAllTextures(kawaseUp)) {
            GpuBufferSlice gpuBufferSlice = kawaseUp.upload(kawaseUp.snapshotValues());
            ShapeIndexBuffer sequentialBuffer = RenderSystem.getSequentialBuffer(DrawMode.QUADS);
            GpuBuffer indexBuffer = sequentialBuffer.getIndexBuffer(6);
            RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(() -> "zelesta " + kawaseUp.name(), view, var3 ? OptionalInt.of(0) : OptionalInt.empty());

            try {
                renderPass.setPipeline(kawaseUp.pipeline(replace));
                if (gpuBufferSlice != null) {
                    renderPass.setUniform("MineeParams", gpuBufferSlice);
                }

                bindTextures(renderPass, kawaseUp);
                renderPass.setVertexBuffer(0, quadVertexBuffer());
                renderPass.setIndexBuffer(indexBuffer, sequentialBuffer.getIndexType());
                renderPass.drawIndexed(0, 0, 6, 1);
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

            return true;
        } else {
            return false;
        }
    }

    public static boolean renderPreparedDraws(
        KawaseBlur kawaseUp, BlendMode replace, KawaseBlur.Mode_be none, BuiltBuffer builtBuffer, GpuTextureView gpuTextureView, GpuTextureView gpuTextureView2, Matrix4fc matrix4fc
    ) {
        if (kawaseUp.ready(replace, none) && hasAllTextures(kawaseUp)) {
            DrawParameters drawParameters = builtBuffer.getDrawParameters();
            GpuBufferSlice gpuBufferSlice = kawaseUp.upload(kawaseUp.snapshotValues());
            GpuBufferSlice gpuBufferSlice2 = RenderSystem.getDynamicUniforms().write(matrix4fc, VECTOR4F, VECTOR3F, MATRIX4F);
            GpuBuffer gpuBuffer = drawParameters.format().uploadImmediateVertexBuffer(builtBuffer.getBuffer());
            ShapeIndexBuffer sequentialBuffer = RenderSystem.getSequentialBuffer(drawParameters.mode());
            GpuBuffer indexBuffer = sequentialBuffer.getIndexBuffer(drawParameters.indexCount());
            IndexType indexType = sequentialBuffer.getIndexType();
            RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(
                    () -> "zelesta " + kawaseUp.name(), gpuTextureView, OptionalInt.empty(), none == KawaseBlur.Mode_be.NONE ? null : gpuTextureView2, OptionalDouble.empty()
                );

            try {
                renderPass.setPipeline(kawaseUp.pipeline(replace, none));
                RenderSystem.bindDefaultUniforms(renderPass);
                renderPass.setUniform("DynamicTransforms", gpuBufferSlice2);
                if (gpuBufferSlice != null) {
                    renderPass.setUniform("MineeParams", gpuBufferSlice);
                }

                bindTextures(renderPass, kawaseUp);
                renderPass.setVertexBuffer(0, gpuBuffer);
                renderPass.setIndexBuffer(indexBuffer, indexType);
                renderPass.drawIndexed(0, 0, drawParameters.indexCount(), 1);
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

            return true;
        } else {
            return false;
        }
    }

    public static boolean renderPreparedDraws(
        KawaseBlur kawaseUp, BlendMode replace, KawaseBlur.Mode_be none, BufferBuilder bufferBuilder, GpuTextureView gpuTextureView, GpuTextureView gpuTextureView2, Matrix4fc matrix4fc
    ) {
        BuiltBuffer builtBuffer = bufferBuilder.endNullable();
        if (builtBuffer == null) {
            return false;
        } else {
            BuiltBuffer builtBuffer2 = builtBuffer;

            boolean flag;
            try {
                flag = renderPreparedDraws(kawaseUp, replace, none, builtBuffer, gpuTextureView, gpuTextureView2, matrix4fc);
            } catch (Throwable throwable) {
                if (builtBuffer != null) {
                    try {
                        builtBuffer2.close();
                    } catch (Throwable throwable2) {
                        throwable.addSuppressed(throwable2);
                    }
                }

                throw throwable;
            }

            if (builtBuffer != null) {
                builtBuffer.close();
            }

            return flag;
        }
    }

    public static VertexFormat screenFormat() {
        return VertexFormats.POSITION;
    }

    private static void bindTextures(RenderPass renderPass, KawaseBlur kawaseUp) {
        for (Entry entry : kawaseUp.currentTextures().entrySet()) {
            renderPass.bindTexture(
                (String)entry.getKey(), ((KawaseBlur.CurrentTexture)entry.getValue()).view(), ((KawaseBlur.CurrentTexture)entry.getValue()).sampler()
            );
        }
    }

    private static boolean hasAllTextures(KawaseBlur kawaseUp) {
        Map currentTextures = kawaseUp.currentTextures();

        for (String sampler : kawaseUp.getSamplers()) {
            if (!currentTextures.containsKey(sampler)) {
                return false;
            }
        }

        return true;
    }

    private static GpuBuffer quadVertexBuffer() {
        if (buffer == null || buffer.isClosed()) {
            MemoryStack memoryStack = MemoryStack.stackPush();

            try {
                ByteBuffer buffer2 = memoryStack.malloc(48);
                float[] afloat = new float[]{0.0F, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 0.0F, 1.0F};

                for (int i = 0; i < 4; i++) {
                    buffer2.putFloat(afloat[i * 2]).putFloat(afloat[i * 2 + 1]).putFloat(0.0F);
                }

                buffer2.flip();
                buffer = RenderSystem.getDevice().createBuffer(() -> "zelesta screen quad", 32, buffer2);
            } catch (Throwable throwable) {
                if (memoryStack != null) {
                    try {
                        memoryStack.close();
                    } catch (Throwable throwable2) {
                        throwable.addSuppressed(throwable2);
                    }
                }

                throw throwable;
            }

            if (memoryStack != null) {
                memoryStack.close();
            }
        }

        return buffer;
    }
}
