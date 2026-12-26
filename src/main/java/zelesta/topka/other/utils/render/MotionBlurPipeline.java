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
    private static final RenderPipeline RENDER_PIPELINE = priv_bsh("motion_blur_camera", "DepthSampler");
    private static final RenderPipeline RENDER_PIPELINE_2 = priv_bsh("motion_blur_blend", "HistorySampler");
    private GpuBuffer gpuBuffer;
    private GpuBuffer gpuBuffer2;
    private GpuTexture gpuTexture;
    private GpuTextureView gpuTextureView;
    private GpuTexture gpuTexture2;
    private GpuTextureView gpuTextureView2;
    private int intValue;
    private int intValue2;
    private boolean flag;

    public void drawCamera(Matrix4f var1, float var2) {
        Framebuffer framebuffer = this.priv_tsh();
        if (framebuffer != null && framebuffer.getDepthAttachmentView() != null) {
            this.flag = false;
            this.priv_hsh(framebuffer, RENDER_PIPELINE, "DepthSampler", framebuffer.getDepthAttachmentView(), FilterMode.NEAREST, var1, var2);
        }
    }

    private void priv_hsh(Framebuffer var1, RenderPipeline var2, String var3, GpuTextureView var4, FilterMode var5, Matrix4f var6, float var7) {
        CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
        commandencoder.copyTextureToTexture(var1.getColorAttachment(), this.gpuTexture, 0, 0, 0, 0, 0, this.intValue, this.intValue2);
        MemoryStack memorystack = MemoryStack.stackPush();

        try {
            ByteBuffer bytebuffer = Std140Builder.onStack(memorystack, 80).putMat4f(var6).putVec4(var7, 0.0F, 0.0F, 0.0F).get();
            commandencoder.writeToBuffer(this.gpuBuffer.slice(), bytebuffer);
        } catch (Throwable var15) {
            if (memorystack != null) {
                try {
                    memorystack.close();
                } catch (Throwable var13) {
                    var15.addSuppressed(var13);
                }
            }

            throw var15;
        }

        if (memorystack != null) {
            memorystack.close();
        }

        RenderPass renderpass = commandencoder.createRenderPass(() -> "client:motion_blur_pass", var1.getColorAttachmentView(), OptionalInt.empty());

        try {
            renderpass.setPipeline(var2);
            renderpass.setVertexBuffer(0, this.gpuBuffer2);
            renderpass.bindTexture("SceneSampler", this.gpuTextureView, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
            renderpass.bindTexture(var3, var4, RenderSystem.getSamplerCache().get(var5));
            renderpass.setUniform("MotionBlurData", this.gpuBuffer);
            renderpass.draw(0, 6);
        } catch (Throwable var14) {
            if (renderpass != null) {
                try {
                    renderpass.close();
                } catch (Throwable var12) {
                    var14.addSuppressed(var12);
                }
            }

            throw var14;
        }

        if (renderpass != null) {
            renderpass.close();
        }
    }

    public void drawBlend(float var1) {
        Framebuffer framebuffer = this.priv_tsh();
        if (framebuffer != null) {
            this.priv_csh();
            if (this.flag && var1 > 0.0F) {
                this.priv_hsh(framebuffer, RENDER_PIPELINE_2, "HistorySampler", this.gpuTextureView2, FilterMode.NEAREST, new Matrix4f(), var1);
            }

            RenderSystem.getDevice()
                .createCommandEncoder()
                .copyTextureToTexture(framebuffer.getColorAttachment(), this.gpuTexture2, 0, 0, 0, 0, 0, this.intValue, this.intValue2);
            this.flag = true;
        }
    }

    private void priv_csh() {
        if (this.gpuTexture2 == null) {
            this.gpuTexture2 = this.priv_jsh("client:motion_blur_history");
            this.gpuTextureView2 = RenderSystem.getDevice().createTextureView(this.gpuTexture2);
            this.flag = false;
        }
    }

    private void priv_ksh() {
        if (this.gpuTextureView != null) {
            this.gpuTextureView.close();
        }

        if (this.gpuTexture != null) {
            this.gpuTexture.close();
        }

        if (this.gpuTextureView2 != null) {
            this.gpuTextureView2.close();
        }

        if (this.gpuTexture2 != null) {
            this.gpuTexture2.close();
        }

        this.gpuTextureView = null;
        this.gpuTexture = null;
        this.gpuTextureView2 = null;
        this.gpuTexture2 = null;
        this.flag = false;
    }

    private static RenderPipeline priv_bsh(String var0, String var1) {
        return RenderPipelines.register(
            RenderPipeline.builder(new Snippet[0])
                .withLocation(Identifier.of("client", "pipeline/" + var0))
                .withVertexShader(Identifier.of("client", "core/motion_blur"))
                .withFragmentShader(Identifier.of("client", "core/" + var0))
                .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
                .withUniform("MotionBlurData", UniformType.UNIFORM_BUFFER)
                .withSampler("SceneSampler")
                .withSampler(var1)
                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                .withDepthWrite(false)
                .withCull(false)
                .build()
        );
    }

    private Framebuffer priv_tsh() {
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        if (framebuffer != null && framebuffer.getColorAttachment() != null && framebuffer.textureWidth > 0 && framebuffer.textureHeight > 0) {
            if (framebuffer.textureWidth != this.intValue || framebuffer.textureHeight != this.intValue2) {
                this.priv_ksh();
                this.intValue = framebuffer.textureWidth;
                this.intValue2 = framebuffer.textureHeight;
            }

            if (this.gpuBuffer == null) {
                this.gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:motion_blur_uniform", 136, 80L);
            }

            if (this.gpuBuffer2 == null) {
                MemoryStack memorystack = MemoryStack.stackPush();

                try {
                    this.gpuBuffer2 = RenderSystem.getDevice().createBuffer(() -> "client:motion_blur_vertex", 32, memorystack.calloc(4));
                } catch (Throwable var6) {
                    if (memorystack != null) {
                        try {
                            memorystack.close();
                        } catch (Throwable var5) {
                            var6.addSuppressed(var5);
                        }
                    }

                    throw var6;
                }

                if (memorystack != null) {
                    memorystack.close();
                }
            }

            if (this.gpuTexture == null) {
                this.gpuTexture = this.priv_jsh("client:motion_blur_scene");
                this.gpuTextureView = RenderSystem.getDevice().createTextureView(this.gpuTexture);
            }

            Batch2D.flushPending();
            return framebuffer;
        } else {
            return null;
        }
    }

    private GpuTexture priv_jsh(String var1) {
        return RenderSystem.getDevice().createTexture(() -> var1, 5, TextureFormat.RGBA8, this.intValue, this.intValue2, 1, 1);
    }

    public void close() {
        this.priv_ksh();
        if (this.gpuBuffer != null) {
            this.gpuBuffer.close();
        }

        if (this.gpuBuffer2 != null) {
            this.gpuBuffer2.close();
        }

        this.gpuBuffer = null;
        this.gpuBuffer2 = null;
        this.intValue = 0;
        this.intValue2 = 0;
    }
}
