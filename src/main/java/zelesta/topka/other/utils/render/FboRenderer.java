package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.textures.GpuTextureView;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public class FboRenderer {
    private ShaderEspOutlinePipeline shaderEspOutlinePipeline;
    public final ShaderEspOutlinePipeline.Params params = new ShaderEspOutlinePipeline.Params();
    private static FboRenderer fboRenderer;

    public void invalidate() {
        if (this.shaderEspOutlinePipeline != null) {
            this.shaderEspOutlinePipeline.close();
            this.shaderEspOutlinePipeline = null;
        }
    }

    public FboRenderer() {
        fboRenderer = this;
    }

    public static FboRenderer getInstance() {
        if (fboRenderer == null) {
            fboRenderer = new FboRenderer();
        }

        return fboRenderer;
    }

    public void close() {
        this.invalidate();
    }

    public void renderFromFbo(Framebuffer customFboReference, int textureWidth, int textureHeight) {
        if (customFboReference != null) {
            this.ensureOutlinePipeline();
            GpuTextureView colorAttachmentView = customFboReference.getColorAttachmentView();
            if (colorAttachmentView != null) {
                Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
                if (framebuffer != null && framebuffer.getColorAttachmentView() != null) {
                    this.shaderEspOutlinePipeline.render(colorAttachmentView, framebuffer.getColorAttachmentView(), textureWidth, textureHeight, this.params);
                    this.params.resetPattern();
                }
            }
        }
    }

    private void ensureOutlinePipeline() {
        if (this.shaderEspOutlinePipeline == null) {
            this.shaderEspOutlinePipeline = new ShaderEspOutlinePipeline();
        }
    }
}
