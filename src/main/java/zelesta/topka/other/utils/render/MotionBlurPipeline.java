package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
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
import org.lwjgl.system.MemoryStack;

@Environment(EnvType.CLIENT)
public class MotionBlurPipeline {
    private static final int INT_VALUE = 80;
    private static final RenderPipeline PIPELINE = createPipeline("motion_blur_camera", "DepthSampler");
    private static final RenderPipeline PIPELINE_2 = createPipeline("motion_blur_blend", "HistorySampler");
    private GpuBuffer buffer;
    private GpuBuffer buffer2;
    private GpuTexture texture;
    private GpuTextureView textureView;
    private GpuTexture texture2;
    private GpuTextureView textureView2;
    private int textureWidth;
    private int textureHeight;
    private boolean flag;

    public void drawCamera(Matrix4f matrix, float var2) {
        Framebuffer outputFramebuffer = this.outputFramebuffer();
        if (outputFramebuffer != null && outputFramebuffer.getDepthAttachmentView() != null) {
            this.flag = false;
            this.drawPass(outputFramebuffer, PIPELINE, "DepthSampler", outputFramebuffer.getDepthAttachmentView(), FilterMode.NEAREST, matrix, var2);
        }
    }

    private void drawPass(Framebuffer outputFramebuffer, RenderPipeline pipeline, String text, GpuTextureView textureView, FilterMode nearest, Matrix4f matrix, float var7) {
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        commandEncoder.copyTextureToTexture(outputFramebuffer.getColorAttachment(), this.texture, 0, 0, 0, 0, 0, this.textureWidth, this.textureHeight);
        MemoryStack memoryStack = MemoryStack.stackPush();

        try {
            ByteBuffer buffer = Std140Builder.onStack(memoryStack, 80).putMat4f(matrix).putVec4(var7, 0.0F, 0.0F, 0.0F).get();
            commandEncoder.writeToBuffer(this.buffer.slice(), buffer);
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

        RenderPass renderPass = commandEncoder.createRenderPass(() -> "client:motion_blur_pass", outputFramebuffer.getColorAttachmentView(), OptionalInt.empty());

        try {
            renderPass.setPipeline(pipeline);
            renderPass.setVertexBuffer(0, this.buffer2);
            renderPass.bindTexture("SceneSampler", this.textureView, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
            renderPass.bindTexture(text, textureView, RenderSystem.getSamplerCache().get(nearest));
            renderPass.setUniform("MotionBlurData", this.buffer);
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

    public void drawBlend(float var1) {
        Framebuffer outputFramebuffer = this.outputFramebuffer();
        if (outputFramebuffer != null) {
            this.ensureTextures();
            if (this.flag && var1 > 0.0F) {
                this.drawPass(outputFramebuffer, PIPELINE_2, "HistorySampler", this.textureView2, FilterMode.NEAREST, new Matrix4f(), var1);
            }

            RenderSystem.getDevice()
                .createCommandEncoder()
                .copyTextureToTexture(outputFramebuffer.getColorAttachment(), this.texture2, 0, 0, 0, 0, 0, this.textureWidth, this.textureHeight);
            this.flag = true;
        }
    }

    private void ensureTextures() {
        if (this.texture2 == null) {
            this.texture2 = this.createTexture("client:motion_blur_history");
            this.textureView2 = RenderSystem.getDevice().createTextureView(this.texture2);
            this.flag = false;
        }
    }

    private void closeTextures() {
        if (this.textureView != null) {
            this.textureView.close();
        }

        if (this.texture != null) {
            this.texture.close();
        }

        if (this.textureView2 != null) {
            this.textureView2.close();
        }

        if (this.texture2 != null) {
            this.texture2.close();
        }

        this.textureView = null;
        this.texture = null;
        this.textureView2 = null;
        this.texture2 = null;
        this.flag = false;
    }

    private static RenderPipeline createPipeline(String text, String text2) {
        return RenderPipelines.register(
            RenderPipeline.builder(new Snippet[0])
                .withLocation(Identifier.of("client", "pipeline/" + text))
                .withVertexShader(Identifier.of("client", "core/motion_blur"))
                .withFragmentShader(Identifier.of("client", "core/" + text))
                .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
                .withUniform("MotionBlurData", UniformType.UNIFORM_BUFFER)
                .withSampler("SceneSampler")
                .withSampler(text2)
                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                .withDepthWrite(false)
                .withCull(false)
                .build()
        );
    }

    private Framebuffer outputFramebuffer() {
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        if (framebuffer != null && framebuffer.getColorAttachment() != null && framebuffer.textureWidth > 0 && framebuffer.textureHeight > 0) {
            if (framebuffer.textureWidth != this.textureWidth || framebuffer.textureHeight != this.textureHeight) {
                this.closeTextures();
                this.textureWidth = framebuffer.textureWidth;
                this.textureHeight = framebuffer.textureHeight;
            }

            if (this.buffer == null) {
                this.buffer = RenderSystem.getDevice().createBuffer(() -> "client:motion_blur_uniform", 136, 80L);
            }

            if (this.buffer2 == null) {
                MemoryStack memoryStack = MemoryStack.stackPush();

                try {
                    this.buffer2 = RenderSystem.getDevice().createBuffer(() -> "client:motion_blur_vertex", 32, memoryStack.calloc(4));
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

            if (this.texture == null) {
                this.texture = this.createTexture("client:motion_blur_scene");
                this.textureView = RenderSystem.getDevice().createTextureView(this.texture);
            }

            Batch2D.flushPending();
            return framebuffer;
        } else {
            return null;
        }
    }

    private GpuTexture createTexture(String text) {
        return RenderSystem.getDevice().createTexture(() -> text, 5, TextureFormat.RGBA8, this.textureWidth, this.textureHeight, 1, 1);
    }

    public void close() {
        this.closeTextures();
        if (this.buffer != null) {
            this.buffer.close();
        }

        if (this.buffer2 != null) {
            this.buffer2.close();
        }

        this.buffer = null;
        this.buffer2 = null;
        this.textureWidth = 0;
        this.textureHeight = 0;
    }
}
