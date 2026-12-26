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
public class GlassBlockScene {
    private static GlassBlockScene glassBlockScene;
    private final MinecraftClient minecraftClient;
    private KawaseBlurDown kawaseBlurDown;
    private GlassCompositePipeline glassCompositePipeline;
    private MaskPipeline maskPipeline;
    private GlassOutlinePipeline glassOutlinePipeline;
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
    private boolean enabled = false;
    private boolean flag2 = false;
    private boolean blurEnabled = true;
    private float blurRadius = 2.5F;
    private int blurIterations = 3;
    private float saturation = 0.0F;
    private boolean reflect = true;
    private int tintColor = 0;
    private float tintIntensity = 0.0F;
    private boolean outlineEnabled = true;
    private float outlineGlowStrength = 4.0F;
    private int intValue3 = -1;
    private int intValue4 = -1;
    private int outlineWidth = 1;
    private int outlineGlowMode = 2;

    public void invalidate() {
        this.priv_vrm();
        if (this.kawaseBlurDown != null) {
            this.kawaseBlurDown.close();
        }

        if (this.glassCompositePipeline != null) {
            this.glassCompositePipeline.close();
        }

        if (this.maskPipeline != null) {
            this.maskPipeline.close();
        }

        if (this.glassOutlinePipeline != null) {
            this.glassOutlinePipeline.close();
        }

        this.kawaseBlurDown = null;
        this.glassCompositePipeline = null;
        this.maskPipeline = null;
        this.glassOutlinePipeline = null;
        this.intValue = 0;
        this.intValue2 = 0;
        this.flag2 = false;
        this.flag = false;
    }

    public GlassBlockScene() {
        this.minecraftClient = MinecraftClient.getInstance();
        glassBlockScene = this;
    }

    public static GlassBlockScene getInstance() {
        if (glassBlockScene == null) {
            glassBlockScene = new GlassBlockScene();
        }

        return glassBlockScene;
    }

    public void close() {
        this.priv_vrm();
        if (this.kawaseBlurDown != null) {
            this.kawaseBlurDown.close();
            this.kawaseBlurDown = null;
        }

        if (this.glassCompositePipeline != null) {
            this.glassCompositePipeline.close();
            this.glassCompositePipeline = null;
        }

        if (this.maskPipeline != null) {
            this.maskPipeline.close();
            this.maskPipeline = null;
        }

        if (this.glassOutlinePipeline != null) {
            this.glassOutlinePipeline.close();
            this.glassOutlinePipeline = null;
        }

        this.intValue = 0;
        this.intValue2 = 0;
        this.flag2 = false;
        this.flag = false;
    }

    public boolean captureSceneBeforeBlock() {
        if (!this.enabled) {
            return false;
        } else {
            this.priv_irm();
            Framebuffer framebuffer = this.minecraftClient.getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachment() != null) {
                int i = framebuffer.textureWidth;
                int j = framebuffer.textureHeight;
                this.priv_urm(i, j);
                CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
                commandencoder.copyTextureToTexture(framebuffer.getColorAttachment(), this.gpuTexture, 0, 0, 0, 0, 0, i, j);
                if (framebuffer.getDepthAttachment() != null) {
                    commandencoder.copyTextureToTexture(framebuffer.getDepthAttachment(), this.gpuTexture3, 0, 0, 0, 0, 0, i, j);
                }

                this.flag = true;
                return true;
            } else {
                return false;
            }
        }
    }

    public void setEnabled(boolean var1) {
        this.enabled = var1;
        if (var1) {
            this.priv_irm();
        }
    }

    public void setReflect(boolean var1) {
        this.reflect = var1;
    }

    private void priv_irm() {
        if (!this.flag2) {
            if (this.kawaseBlurDown != null) {
                this.kawaseBlurDown.close();
            }

            if (this.glassCompositePipeline != null) {
                this.glassCompositePipeline.close();
            }

            if (this.maskPipeline != null) {
                this.maskPipeline.close();
            }

            if (this.glassOutlinePipeline != null) {
                this.glassOutlinePipeline.close();
            }

            this.kawaseBlurDown = new KawaseBlurDown();
            this.glassCompositePipeline = new GlassCompositePipeline();
            this.maskPipeline = new MaskPipeline();
            this.glassOutlinePipeline = new GlassOutlinePipeline();
            this.intValue = 0;
            this.intValue2 = 0;
            this.flag2 = true;
        }
    }

    private void priv_vrm() {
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
    }

    private void priv_urm(int var1, int var2) {
        if (var1 != this.intValue || var2 != this.intValue2 || this.gpuTexture == null) {
            this.priv_vrm();
            this.gpuTexture = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_block_scene_before", 13, TextureFormat.RGBA8, var1, var2, 1, 1);
            this.gpuTextureView = RenderSystem.getDevice().createTextureView(this.gpuTexture);
            this.gpuTexture2 = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_block_scene_after", 13, TextureFormat.RGBA8, var1, var2, 1, 1);
            this.gpuTextureView2 = RenderSystem.getDevice().createTextureView(this.gpuTexture2);
            this.gpuTexture3 = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_block_depth_before", 13, TextureFormat.DEPTH32, var1, var2, 1, 1);
            this.gpuTextureView3 = RenderSystem.getDevice().createTextureView(this.gpuTexture3);
            this.gpuTexture4 = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_block_depth_after", 13, TextureFormat.DEPTH32, var1, var2, 1, 1);
            this.gpuTextureView4 = RenderSystem.getDevice().createTextureView(this.gpuTexture4);
            this.gpuTexture5 = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_block_mask", 13, TextureFormat.RGBA8, var1, var2, 1, 1);
            this.gpuTextureView5 = RenderSystem.getDevice().createTextureView(this.gpuTexture5);
            this.intValue = var1;
            this.intValue2 = var2;
        }
    }

    public void captureSceneAfterBlock() {
        if (this.enabled && this.flag) {
            Framebuffer framebuffer = this.minecraftClient.getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachment() != null) {
                CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
                commandencoder.copyTextureToTexture(framebuffer.getColorAttachment(), this.gpuTexture2, 0, 0, 0, 0, 0, this.intValue, this.intValue2);
                if (framebuffer.getDepthAttachment() != null) {
                    commandencoder.copyTextureToTexture(framebuffer.getDepthAttachment(), this.gpuTexture4, 0, 0, 0, 0, 0, this.intValue, this.intValue2);
                }
            }
        }
    }

    public void setOutlineGlowStrength(float var1) {
        this.outlineGlowStrength = var1;
    }

    public void setShimmerPeriodSec(float var1) {
        if (this.glassOutlinePipeline != null) {
            this.glassOutlinePipeline.setShimmerPeriodSec(var1);
        }
    }

    public void setTintColor(int var1) {
        this.tintColor = var1;
    }

    public void setTintIntensity(float var1) {
        this.tintIntensity = var1;
    }

    public void setOutlineEnabled(boolean var1) {
        this.outlineEnabled = var1;
    }

    public void setOutlineColor(int var1) {
        this.intValue3 = var1;
        this.intValue4 = var1;
    }

    public void renderGlassEffect() {
        if (this.enabled && this.flag) {
            Framebuffer framebuffer = this.minecraftClient.getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachment() != null) {
                this.maskPipeline
                    .createMask(
                        this.gpuTextureView5,
                        this.gpuTextureView,
                        this.gpuTextureView2,
                        this.gpuTextureView3,
                        this.gpuTextureView4,
                        this.intValue,
                        this.intValue2
                    );
                GpuTextureView gputextureview = this.gpuTextureView;
                if (this.blurEnabled) {
                    gputextureview = this.kawaseBlurDown
                        .blur(this.gpuTexture, this.gpuTextureView, this.intValue, this.intValue2, this.blurIterations, this.blurRadius);
                    if (gputextureview == null) {
                        this.flag = false;
                        return;
                    }
                }

                this.glassCompositePipeline
                    .composite(
                        framebuffer.getColorAttachmentView(),
                        this.gpuTextureView,
                        gputextureview,
                        this.gpuTextureView5,
                        this.intValue,
                        this.intValue2,
                        this.saturation,
                        this.reflect,
                        this.tintColor,
                        this.tintIntensity,
                        0.0F,
                        12.0F,
                        0.0F,
                        18.0F,
                        0.0F,
                        0.0F,
                        6.0F,
                        0.25F,
                        40.0F
                    );
                if (this.outlineEnabled) {
                    this.glassOutlinePipeline
                        .renderOutline(
                            this.gpuTextureView5,
                            framebuffer.getColorAttachmentView(),
                            this.intValue,
                            this.intValue2,
                            this.outlineGlowStrength,
                            this.outlineWidth,
                            this.outlineGlowMode,
                            this.intValue4,
                            this.intValue3
                        );
                }

                this.flag = false;
            } else {
                this.flag = false;
            }
        }
    }

    public void setShimmerEnabled(boolean var1) {
        if (this.glassOutlinePipeline != null) {
            this.glassOutlinePipeline.setShimmerEnabled(var1);
        }
    }

    public void setShimmerWidth(float var1) {
        if (this.glassOutlinePipeline != null) {
            this.glassOutlinePipeline.setShimmerWidth(var1);
        }
    }

    public void setOutlineGlowMode(int var1) {
        this.outlineGlowMode = var1;
    }

    public void setOutlineWidth(int var1) {
        this.outlineWidth = var1;
    }

    public void setSaturation(float var1) {
        this.saturation = var1;
    }

    public void setBlurEnabled(boolean var1) {
        this.blurEnabled = var1;
    }

    public void setBlurRadius(float var1) {
        this.blurRadius = var1;
    }

    public void setBlurIterations(int var1) {
        this.blurIterations = Math.max(1, Math.min(8, var1));
    }
}
