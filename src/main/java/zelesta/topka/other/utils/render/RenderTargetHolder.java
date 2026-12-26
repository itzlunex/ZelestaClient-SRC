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

    private RenderTargetHolder(String var1, boolean var2, boolean var3) {
        this.text = var1;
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

    public static RenderTargetHolder ensure(RenderTargetHolder var0, String var1, int var2, int var3, boolean var4, boolean var5) {
        RenderTargetHolder rendertargetholder = var0 == null ? new RenderTargetHolder(var1, var4, var5) : var0;
        int i = Math.max(1, var2);
        int j = Math.max(1, var3);
        if (rendertargetholder.texture == null || rendertargetholder.width != i || rendertargetholder.height != j) {
            rendertargetholder.priv_pay(i, j);
        }

        return rendertargetholder;
    }

    public static RenderTargetHolder ensure(RenderTargetHolder var0, String var1, int var2, int var3, boolean var4) {
        return ensure(var0, var1, var2, var3, var4, false);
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

    private void priv_pay(int var1, int var2) {
        this.close();
        GpuInfo.logOnce();
        this.width = GpuInfo.clampTextureSize(var1);
        this.height = GpuInfo.clampTextureSize(var2);
        GpuDevice gpudevice = RenderSystem.getDevice();
        byte b0 = 15;
        boolean flagx = this.flag && GpuInfo.supportsHdrTargets();
        floatRequested = flagx;

        try {
            this.texture = gpudevice.createTexture(() -> "zelesta " + this.text, b0, TextureFormat.RGBA8, this.width, this.height, 1, 1);
            this.view = gpudevice.createTextureView(this.texture);
        } catch (RuntimeException var10) {
            if (!flagx) {
                throw var10;
            }

            this.close();
            this.width = GpuInfo.clampTextureSize(var1);
            this.height = GpuInfo.clampTextureSize(var2);
            GpuInfo.disableHdrTargets(var10.getMessage());
            floatRequested = false;
            this.texture = gpudevice.createTexture(() -> "zelesta " + this.text, b0, TextureFormat.RGBA8, this.width, this.height, 1, 1);
            this.view = gpudevice.createTextureView(this.texture);
        } finally {
            floatRequested = false;
        }

        if (this.flag2) {
            this.depthAttachment = gpudevice.createTexture(() -> "zelesta " + this.text + " depth", b0, TextureFormat.DEPTH32, this.width, this.height, 1, 1);
            this.depthView = gpudevice.createTextureView(this.depthAttachment);
        }
    }
}
