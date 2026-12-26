package zelesta.topka.other.utils.render;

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
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class SaturationPipeline {
    private static final Identifier SATURATION = Identifier.of("client", "pipeline/saturation");
    private static final Identifier SATURATION_2 = Identifier.of("client", "core/saturation");
    private static final Identifier SATURATION_3 = Identifier.of("client", "core/saturation");
    private static final Vector3f VECTOR3F = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static final Vector4f VECTOR4F = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final int INT_VALUE = 32;
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(SATURATION)
            .withVertexShader(SATURATION_2)
            .withFragmentShader(SATURATION_3)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("SaturationData", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private GpuBuffer buffer;
    private GpuBuffer buffer2;
    private GpuTexture texture;
    private GpuTextureView textureView;
    private ByteBuffer byteBuffer;
    private int textureWidth;
    private int textureHeight;
    private boolean flag;

    public void close() {
        if (this.textureView != null) {
            this.textureView.close();
            this.textureView = null;
        }

        if (this.texture != null) {
            this.texture.close();
            this.texture = null;
        }

        if (this.buffer != null) {
            this.buffer.close();
            this.buffer = null;
        }

        if (this.buffer2 != null) {
            this.buffer2.close();
            this.buffer2 = null;
        }

        if (this.byteBuffer != null) {
            MemoryUtil.memFree(this.byteBuffer);
            this.byteBuffer = null;
        }

        this.textureWidth = 0;
        this.textureHeight = 0;
        this.flag = false;
    }

    public void draw(float saturation, float brightness, float contrast, float redTint, float greenTint, float blueTint) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.getFramebuffer() != null && client.getFramebuffer().getColorAttachment() != null) {
            this.ensureInitialized();
            int textureWidth = client.getFramebuffer().textureWidth;
            int textureHeight = client.getFramebuffer().textureHeight;
            if (textureWidth > 0 && textureHeight > 0) {
                this.ensureTexture(textureWidth, textureHeight);
                Batch2D.flushPending();
                this.byteBuffer.clear();
                this.byteBuffer.putFloat(clamp(saturation, 0.0F, 3.0F));
                this.byteBuffer.putFloat(clamp(brightness, -0.5F, 0.5F));
                this.byteBuffer.putFloat(clamp(contrast, 0.0F, 2.0F));
                this.byteBuffer.putFloat(0.0F);
                this.byteBuffer.putFloat(clamp(redTint, 0.0F, 2.0F));
                this.byteBuffer.putFloat(clamp(greenTint, 0.0F, 2.0F));
                this.byteBuffer.putFloat(clamp(blueTint, 0.0F, 2.0F));
                this.byteBuffer.putFloat(0.0F);
                this.byteBuffer.flip();
                CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                commandEncoder.copyTextureToTexture(client.getFramebuffer().getColorAttachment(), this.texture, 0, 0, 0, 0, 0, textureWidth, textureHeight);
                commandEncoder.writeToBuffer(this.buffer.slice(), this.byteBuffer);
                GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
                GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
                RenderPass renderPass = commandEncoder.createRenderPass(
                    () -> "client:saturation_pass",
                    client.getFramebuffer().getColorAttachmentView(),
                    OptionalInt.empty(),
                    client.getFramebuffer().getDepthAttachmentView(),
                    OptionalDouble.empty()
                );

                try {
                    RenderStateGuard.apply(renderPass);
                    renderPass.setPipeline(RENDER_PIPELINE);
                    renderPass.setVertexBuffer(0, this.buffer2);
                    renderPass.bindTexture("Sampler0", this.textureView, gpuSampler);
                    RenderSystem.bindDefaultUniforms(renderPass);
                    renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
                    renderPass.setUniform("SaturationData", this.buffer);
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
            }
        }
    }

    private static float clamp(float var0, float var1, float var2) {
        return Math.max(var1, Math.min(var2, var0));
    }

    private void ensureInitialized() {
        if (!this.flag) {
            this.byteBuffer = MemoryUtil.memAlloc(32);
            ByteBuffer buffer = MemoryUtil.memAlloc(4);
            buffer.putInt(0);
            buffer.flip();
            this.buffer2 = RenderSystem.getDevice().createBuffer(() -> "client:saturation_dummy_vertex", 32, buffer);
            MemoryUtil.memFree(buffer);
            this.buffer = RenderSystem.getDevice().createBuffer(() -> "client:saturation_uniform", 136, 32L);
            this.flag = true;
        }
    }

    private void ensureTexture(int textureWidth, int textureHeight) {
        if (this.texture == null || textureWidth != this.textureWidth || textureHeight != this.textureHeight) {
            if (this.textureView != null) {
                this.textureView.close();
                this.textureView = null;
            }

            if (this.texture != null) {
                this.texture.close();
                this.texture = null;
            }

            this.texture = RenderSystem.getDevice().createTexture(() -> "client:saturation_scene", 5, TextureFormat.RGBA8, textureWidth, textureHeight, 1, 1);
            this.textureView = RenderSystem.getDevice().createTextureView(this.texture);
            this.textureWidth = textureWidth;
            this.textureHeight = textureHeight;
        }
    }
}
