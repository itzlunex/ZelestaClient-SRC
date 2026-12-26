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
    private GpuTexture texture;
    private GpuTextureView textureView;
    private GpuTexture texture2;
    private GpuTextureView textureView2;
    private GpuTexture texture3;
    private GpuTextureView textureView3;
    private GpuTexture texture4;
    private GpuTextureView textureView4;
    private GpuTexture texture5;
    private GpuTextureView textureView5;
    private int textureWidth = 0;
    private int textureHeight = 0;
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
    private int outlineFillColor = -1;
    private int outlineColor = -1;
    private int outlineWidth = 1;
    private int outlineGlowMode = 2;

    public void invalidate() {
        this.closeTextures();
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
        this.textureWidth = 0;
        this.textureHeight = 0;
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
        this.closeTextures();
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

        this.textureWidth = 0;
        this.textureHeight = 0;
        this.flag2 = false;
        this.flag = false;
    }

    public boolean captureSceneBeforeBlock() {
        if (!this.enabled) {
            return false;
        } else {
            this.closePipelines();
            Framebuffer framebuffer = this.minecraftClient.getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachment() != null) {
                int textureWidth = framebuffer.textureWidth;
                int textureHeight = framebuffer.textureHeight;
                this.ensureTextures(textureWidth, textureHeight);
                CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                commandEncoder.copyTextureToTexture(framebuffer.getColorAttachment(), this.texture, 0, 0, 0, 0, 0, textureWidth, textureHeight);
                if (framebuffer.getDepthAttachment() != null) {
                    commandEncoder.copyTextureToTexture(framebuffer.getDepthAttachment(), this.texture3, 0, 0, 0, 0, 0, textureWidth, textureHeight);
                }

                this.flag = true;
                return true;
            } else {
                return false;
            }
        }
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (enabled) {
            this.closePipelines();
        }
    }

    public void setReflect(boolean reflect) {
        this.reflect = reflect;
    }

    private void closePipelines() {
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
            this.textureWidth = 0;
            this.textureHeight = 0;
            this.flag2 = true;
        }
    }

    private void closeTextures() {
        if (this.textureView != null) {
            this.textureView.close();
            this.textureView = null;
        }

        if (this.texture != null) {
            this.texture.close();
            this.texture = null;
        }

        if (this.textureView2 != null) {
            this.textureView2.close();
            this.textureView2 = null;
        }

        if (this.texture2 != null) {
            this.texture2.close();
            this.texture2 = null;
        }

        if (this.textureView3 != null) {
            this.textureView3.close();
            this.textureView3 = null;
        }

        if (this.texture3 != null) {
            this.texture3.close();
            this.texture3 = null;
        }

        if (this.textureView4 != null) {
            this.textureView4.close();
            this.textureView4 = null;
        }

        if (this.texture4 != null) {
            this.texture4.close();
            this.texture4 = null;
        }

        if (this.textureView5 != null) {
            this.textureView5.close();
            this.textureView5 = null;
        }

        if (this.texture5 != null) {
            this.texture5.close();
            this.texture5 = null;
        }
    }

    private void ensureTextures(int textureWidth, int textureHeight) {
        if (textureWidth != this.textureWidth || textureHeight != this.textureHeight || this.texture == null) {
            this.closeTextures();
            this.texture = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_block_scene_before", 13, TextureFormat.RGBA8, textureWidth, textureHeight, 1, 1);
            this.textureView = RenderSystem.getDevice().createTextureView(this.texture);
            this.texture2 = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_block_scene_after", 13, TextureFormat.RGBA8, textureWidth, textureHeight, 1, 1);
            this.textureView2 = RenderSystem.getDevice().createTextureView(this.texture2);
            this.texture3 = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_block_depth_before", 13, TextureFormat.DEPTH32, textureWidth, textureHeight, 1, 1);
            this.textureView3 = RenderSystem.getDevice().createTextureView(this.texture3);
            this.texture4 = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_block_depth_after", 13, TextureFormat.DEPTH32, textureWidth, textureHeight, 1, 1);
            this.textureView4 = RenderSystem.getDevice().createTextureView(this.texture4);
            this.texture5 = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_block_mask", 13, TextureFormat.RGBA8, textureWidth, textureHeight, 1, 1);
            this.textureView5 = RenderSystem.getDevice().createTextureView(this.texture5);
            this.textureWidth = textureWidth;
            this.textureHeight = textureHeight;
        }
    }

    public void captureSceneAfterBlock() {
        if (this.enabled && this.flag) {
            Framebuffer framebuffer = this.minecraftClient.getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachment() != null) {
                CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                commandEncoder.copyTextureToTexture(framebuffer.getColorAttachment(), this.texture2, 0, 0, 0, 0, 0, this.textureWidth, this.textureHeight);
                if (framebuffer.getDepthAttachment() != null) {
                    commandEncoder.copyTextureToTexture(framebuffer.getDepthAttachment(), this.texture4, 0, 0, 0, 0, 0, this.textureWidth, this.textureHeight);
                }
            }
        }
    }

    public void setOutlineGlowStrength(float outlineGlowStrength) {
        this.outlineGlowStrength = outlineGlowStrength;
    }

    public void setShimmerPeriodSec(float shimmerPeriodSec) {
        if (this.glassOutlinePipeline != null) {
            this.glassOutlinePipeline.setShimmerPeriodSec(shimmerPeriodSec);
        }
    }

    public void setTintColor(int tintColor) {
        this.tintColor = tintColor;
    }

    public void setTintIntensity(float tintIntensity) {
        this.tintIntensity = tintIntensity;
    }

    public void setOutlineEnabled(boolean outlineEnabled) {
        this.outlineEnabled = outlineEnabled;
    }

    public void setOutlineColor(int outlineColor) {
        this.outlineFillColor = outlineColor;
        this.outlineColor = outlineColor;
    }

    public void renderGlassEffect() {
        if (this.enabled && this.flag) {
            Framebuffer framebuffer = this.minecraftClient.getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachment() != null) {
                this.maskPipeline
                    .createMask(
                        this.textureView5,
                        this.textureView,
                        this.textureView2,
                        this.textureView3,
                        this.textureView4,
                        this.textureWidth,
                        this.textureHeight
                    );
                GpuTextureView textureView = this.textureView;
                if (this.blurEnabled) {
                    textureView = this.kawaseBlurDown
                        .blur(this.texture, this.textureView, this.textureWidth, this.textureHeight, this.blurIterations, this.blurRadius);
                    if (textureView == null) {
                        this.flag = false;
                        return;
                    }
                }

                this.glassCompositePipeline
                    .composite(
                        framebuffer.getColorAttachmentView(),
                        this.textureView,
                        textureView,
                        this.textureView5,
                        this.textureWidth,
                        this.textureHeight,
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
                            this.textureView5,
                            framebuffer.getColorAttachmentView(),
                            this.textureWidth,
                            this.textureHeight,
                            this.outlineGlowStrength,
                            this.outlineWidth,
                            this.outlineGlowMode,
                            this.outlineColor,
                            this.outlineFillColor
                        );
                }

                this.flag = false;
            } else {
                this.flag = false;
            }
        }
    }

    public void setShimmerEnabled(boolean shimmerEnabled) {
        if (this.glassOutlinePipeline != null) {
            this.glassOutlinePipeline.setShimmerEnabled(shimmerEnabled);
        }
    }

    public void setShimmerWidth(float shimmerWidth) {
        if (this.glassOutlinePipeline != null) {
            this.glassOutlinePipeline.setShimmerWidth(shimmerWidth);
        }
    }

    public void setOutlineGlowMode(int outlineGlowMode) {
        this.outlineGlowMode = outlineGlowMode;
    }

    public void setOutlineWidth(int outlineWidth) {
        this.outlineWidth = outlineWidth;
    }

    public void setSaturation(float saturation) {
        this.saturation = saturation;
    }

    public void setBlurEnabled(boolean blurEnabled) {
        this.blurEnabled = blurEnabled;
    }

    public void setBlurRadius(float blurRadius) {
        this.blurRadius = blurRadius;
    }

    public void setBlurIterations(int blurIterations) {
        this.blurIterations = Math.max(1, Math.min(8, blurIterations));
    }
}
