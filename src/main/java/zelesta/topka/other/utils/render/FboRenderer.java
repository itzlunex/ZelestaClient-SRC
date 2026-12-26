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

    public void renderFromFbo(Framebuffer var1, int var2, int var3) {
        if (var1 != null) {
            this.priv_aasl();
            GpuTextureView gputextureview = var1.getColorAttachmentView();
            if (gputextureview != null) {
                Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
                if (framebuffer != null && framebuffer.getColorAttachmentView() != null) {
                    this.shaderEspOutlinePipeline.render(gputextureview, framebuffer.getColorAttachmentView(), var2, var3, this.params);
                    this.params.resetPattern();
                }
            }
        }
    }

    private void priv_aasl() {
        if (this.shaderEspOutlinePipeline == null) {
            this.shaderEspOutlinePipeline = new ShaderEspOutlinePipeline();
        }
    }
}
