package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public final class GlowScene {
    public static final float DEFAULT_INSIDE_FADE = 0.55F;
    private static GlowScene glowScene;
    private final MaskPipeline maskPipeline = new MaskPipeline(true);
    private final ShaderEspOutlinePipeline shaderEspOutlinePipeline = new ShaderEspOutlinePipeline();
    private final ShaderEspOutlinePipeline.Params params = new ShaderEspOutlinePipeline.Params();
    private GpuTexture gpuTexture;
    private GpuTextureView gpuTextureView;
    private GpuTexture gpuTexture2;
    private GpuTextureView gpuTextureView2;
    private GpuTexture gpuTexture3;
    private GpuTextureView gpuTextureView3;
    private GpuTexture gpuTexture4;
    private GpuTextureView gpuTextureView4;
    private GpuTexture gpuTexture5;
    private GpuTextureView gpuTextureView5;
    private int intValue = 0;
    private int intValue2 = 0;
    private boolean flag = false;

    public void invalidate() {
        this.flag = false;
        this.priv_erv();
        this.maskPipeline.close();
        this.shaderEspOutlinePipeline.close();
    }

    private GlowScene() {
    }

    public static GlowScene getInstance() {
        if (glowScene == null) {
            glowScene = new GlowScene();
        }

        return glowScene;
    }

    public void finish(int var1, float var2, float var3, float var4, float var5) {
        this.priv_zrv(var1, var2, var3, var4, var5, 0.55F, false, 1.0F);
    }

    public void finishMixed(float var1, float var2, float var3, float var4, float var5) {
        this.priv_zrv(0, var1, var2, var3, var4, var5, false, 0.0F);
    }

    public boolean captureBefore() {
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        if (framebuffer == null || framebuffer.getColorAttachment() == null) {
            return false;
        } else if (framebuffer.textureWidth > 0 && framebuffer.textureHeight > 0) {
            this.priv_srv(framebuffer.textureWidth, framebuffer.textureHeight);
            if (framebuffer.getDepthAttachment() == null) {
                return false;
            } else {
                CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
                commandencoder.copyTextureToTexture(framebuffer.getColorAttachment(), this.gpuTexture, 0, 0, 0, 0, 0, this.intValue, this.intValue2);
                commandencoder.copyTextureToTexture(framebuffer.getDepthAttachment(), this.gpuTexture3, 0, 0, 0, 0, 0, this.intValue, this.intValue2);
                this.flag = true;
                return true;
            }
        } else {
            return false;
        }
    }

    public void finishSolid(int var1, float var2, float var3, float var4, float var5, float var6) {
        this.priv_zrv(var1, var2, var3, var4, var5, var6, true, 1.0F);
    }

    public void finishSolid(int var1, float var2, float var3, float var4, float var5) {
        this.finishSolid(var1, var2, var3, var4, var5, 0.55F);
    }

    private void priv_zrv(int var1, float var2, float var3, float var4, float var5, float var6, boolean var7, float var8) {
        if (this.flag) {
            this.flag = false;
            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachment() != null && framebuffer.getColorAttachmentView() != null) {
                CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
                commandencoder.copyTextureToTexture(framebuffer.getColorAttachment(), this.gpuTexture2, 0, 0, 0, 0, 0, this.intValue, this.intValue2);
                if (framebuffer.getDepthAttachment() != null) {
                    commandencoder.copyTextureToTexture(framebuffer.getDepthAttachment(), this.gpuTexture4, 0, 0, 0, 0, 0, this.intValue, this.intValue2);
                }

                this.maskPipeline
                    .createMask(
                        this.gpuTextureView5,
                        this.gpuTextureView,
                        this.gpuTextureView2,
                        this.gpuTextureView3,
                        this.gpuTextureView4,
                        this.intValue,
                        this.intValue2,
                        var1,
                        var7,
                        var8
                    );
                this.params.color = GlowSprites.vivid(var1);
                this.params.friendEnabled = false;
                this.params.sourceColor = true;
                this.params.solidColor = var7;
                this.params.insideFade = var6;
                this.params.opacity = var5;
                this.params.saturation = 1.0F;
                this.params.glowEnabled = true;
                this.params.glowRadius = var2;
                this.params.glowStrength = var3;
                this.params.glowFalloff = var4;
                this.params.fillEnabled = false;
                this.params.fillOpacity = 0.0F;
                this.params.innerGlow = 0.0F;
                this.params.outlineEnabled = false;
                this.params.outlineWidth = 1;
                this.params.outlineMode = 0;
                this.params.outlineStrength = 0.0F;
                this.params.outlineWhite = 0.0F;
                this.params.pulseEnabled = false;
                this.params.pulseSpeed = 1.0F;
                this.params.pulseAmount = 0.0F;
                this.params.shimmerEnabled = false;
                this.params.shimmerWidth = 0.04F;
                this.params.shimmerPeriodSec = 5.0F;
                this.params.shimmerBrightness = 0.0F;
                this.shaderEspOutlinePipeline.render(this.gpuTextureView5, framebuffer.getColorAttachmentView(), this.intValue, this.intValue2, this.params);
            }
        }
    }

    private void priv_srv(int var1, int var2) {
        if (var1 != this.intValue || var2 != this.intValue2 || this.gpuTexture == null) {
            this.priv_erv();
            this.gpuTexture = priv_xrv("glow_scene_before", TextureFormat.RGBA8, var1, var2);
            this.gpuTextureView = RenderSystem.getDevice().createTextureView(this.gpuTexture);
            this.gpuTexture2 = priv_xrv("glow_scene_after", TextureFormat.RGBA8, var1, var2);
            this.gpuTextureView2 = RenderSystem.getDevice().createTextureView(this.gpuTexture2);
            this.gpuTexture3 = priv_xrv("glow_depth_before", TextureFormat.DEPTH32, var1, var2);
            this.gpuTextureView3 = RenderSystem.getDevice().createTextureView(this.gpuTexture3);
            this.gpuTexture4 = priv_xrv("glow_depth_after", TextureFormat.DEPTH32, var1, var2);
            this.gpuTextureView4 = RenderSystem.getDevice().createTextureView(this.gpuTexture4);
            this.gpuTexture5 = priv_xrv("glow_mask", TextureFormat.RGBA8, var1, var2);
            this.gpuTextureView5 = RenderSystem.getDevice().createTextureView(this.gpuTexture5);
            this.intValue = var1;
            this.intValue2 = var2;
        }
    }

    private static GpuTexture priv_xrv(String var0, TextureFormat var1, int var2, int var3) {
        return RenderSystem.getDevice().createTexture(() -> "minecraft:" + var0, 13, var1, var2, var3, 1, 1);
    }

    private void priv_erv() {
        if (this.gpuTextureView != null) {
            this.gpuTextureView.close();
            this.gpuTextureView = null;
        }

        if (this.gpuTexture != null) {
            this.gpuTexture.close();
            this.gpuTexture = null;
        }

        if (this.gpuTextureView2 != null) {
            this.gpuTextureView2.close();
            this.gpuTextureView2 = null;
        }

        if (this.gpuTexture2 != null) {
            this.gpuTexture2.close();
            this.gpuTexture2 = null;
        }

        if (this.gpuTextureView3 != null) {
            this.gpuTextureView3.close();
            this.gpuTextureView3 = null;
        }

        if (this.gpuTexture3 != null) {
            this.gpuTexture3.close();
            this.gpuTexture3 = null;
        }

        if (this.gpuTextureView4 != null) {
            this.gpuTextureView4.close();
            this.gpuTextureView4 = null;
        }

        if (this.gpuTexture4 != null) {
            this.gpuTexture4.close();
            this.gpuTexture4 = null;
        }

        if (this.gpuTextureView5 != null) {
            this.gpuTextureView5.close();
            this.gpuTextureView5 = null;
        }

        if (this.gpuTexture5 != null) {
            this.gpuTexture5.close();
            this.gpuTexture5 = null;
        }

        this.intValue = 0;
        this.intValue2 = 0;
    }
}
