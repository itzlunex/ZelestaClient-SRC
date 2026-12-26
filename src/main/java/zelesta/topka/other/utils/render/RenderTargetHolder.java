package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.GpuSampler;

@Environment(EnvType.CLIENT)
public final class RenderTargetHolder implements AutoCloseable {
    public static boolean floatRequested;
    private final String text;
    private final boolean flag;
    private final boolean flag2;
    private GpuTexture texture;
    private GpuTextureView view;
    private GpuTexture depthAttachment;
    private GpuTextureView depthView;
    private int width;
    private int height;

    private RenderTargetHolder(String text, boolean var2, boolean var3) {
        this.text = text;
        this.flag = var2;
        this.flag2 = var3;
    }

    public void clear() {
        RenderSystem.getDevice().createCommandEncoder().clearColorTexture(this.texture, 0);
    }

    @Override
    public void close() {
        if (this.view != null) {
            this.view.close();
        }

        if (this.texture != null) {
            this.texture.close();
        }

        if (this.depthView != null) {
            this.depthView.close();
        }

        if (this.depthAttachment != null) {
            this.depthAttachment.close();
        }

        this.view = null;
        this.texture = null;
        this.depthView = null;
        this.depthAttachment = null;
    }

    public GpuTextureView view() {
        return this.view;
    }

    public static RenderTargetHolder ensure(RenderTargetHolder renderTargetHolder, String text, int textureWidth, int textureHeight, boolean var4, boolean var5) {
        RenderTargetHolder renderTargetHolder2 = renderTargetHolder == null ? new RenderTargetHolder(text, var4, var5) : renderTargetHolder;
        int textureWidth2 = Math.max(1, textureWidth);
        int textureHeight2 = Math.max(1, textureHeight);
        if (renderTargetHolder2.texture == null || renderTargetHolder2.width != textureWidth2 || renderTargetHolder2.height != textureHeight2) {
            renderTargetHolder2.resize(textureWidth2, textureHeight2);
        }

        return renderTargetHolder2;
    }

    public static RenderTargetHolder ensure(RenderTargetHolder renderTargetHolder, String text, int textureWidth, int textureHeight, boolean var4) {
        return ensure(renderTargetHolder, text, textureWidth, textureHeight, var4, false);
    }

    public static GpuSampler linear() {
        return RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
    }

    public int getHeight() {
        return this.height;
    }

    public int getWidth() {
        return this.width;
    }

    public GpuTexture texture() {
        return this.texture;
    }

    public GpuTextureView depthView() {
        return this.depthView;
    }

    public void clearWithDepth() {
        if (this.depthAttachment == null) {
            this.clear();
        } else {
            RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(this.texture, 0, this.depthAttachment, 1.0);
        }
    }

    public GpuTexture depthAttachment() {
        return this.depthAttachment;
    }

    private void resize(int textureWidth, int textureWidth2) {
        this.close();
        GpuInfo.logOnce();
        this.width = GpuInfo.clampTextureSize(textureWidth);
        this.height = GpuInfo.clampTextureSize(textureWidth2);
        GpuDevice device = RenderSystem.getDevice();
        byte b0 = 15;
        boolean floatRequested2 = this.flag && GpuInfo.supportsHdrTargets();
        floatRequested = floatRequested2;

        try {
            this.texture = device.createTexture(() -> "zelesta " + this.text, b0, TextureFormat.RGBA8, this.width, this.height, 1, 1);
            this.view = device.createTextureView(this.texture);
        } catch (RuntimeException runtimeException) {
            if (!floatRequested2) {
                throw runtimeException;
            }

            this.close();
            this.width = GpuInfo.clampTextureSize(textureWidth);
            this.height = GpuInfo.clampTextureSize(textureWidth2);
            GpuInfo.disableHdrTargets(runtimeException.getMessage());
            floatRequested = false;
            this.texture = device.createTexture(() -> "zelesta " + this.text, b0, TextureFormat.RGBA8, this.width, this.height, 1, 1);
            this.view = device.createTextureView(this.texture);
        } finally {
            floatRequested = false;
        }

        if (this.flag2) {
            this.depthAttachment = device.createTexture(() -> "zelesta " + this.text + " depth", b0, TextureFormat.DEPTH32, this.width, this.height, 1, 1);
            this.depthView = device.createTextureView(this.depthAttachment);
        }
    }
}
