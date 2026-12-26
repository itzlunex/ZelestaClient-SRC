package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public class GlassScene {
    private static GlassScene glassScene;
    private final MinecraftClient minecraftClient;
    private KawaseBlurDown kawaseBlurDown;
    private GlassCompositePipeline glassCompositePipeline;
    private MaskPipeline maskPipeline;
    private GlassOutlinePipeline glassOutlinePipeline;
    private BurnGlowPipeline burnGlowPipeline;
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
    private GpuTexture texture6;
    private GpuTextureView textureView6;
    private final GpuTexture[] gpuTextures = new GpuTexture[2];
    private final GpuTextureView[] gpuTextureViews = new GpuTextureView[2];
    private int intValue = 0;
    private int textureWidth = 0;
    private int textureHeight = 0;
    private boolean capturing = false;
    private boolean flag = false;
    private boolean keepHandsResult = false;
    private boolean enabled = false;
    private boolean flag2 = false;
    private boolean blurEnabled = true;
    private float blurRadius = 6.0F;
    private int blurIterations = 4;
    private float saturation = 1.0F;
    private boolean reflect = true;
    private int tintColor = 0;
    private float tintIntensity = 0.1F;
    private float edgeGlowIntensity = 0.3F;
    private float edgeSoftness = 0.0F;
    private float iceIntensity = 0.0F;
    private float frostScale = 18.0F;
    private float crackIntensity = 0.5F;
    private float smokeAmount = 0.0F;
    private float smokeScale = 6.0F;
    private float smokeSpeed = 0.25F;
    private float smokeReach = 40.0F;
    private boolean fireEnabled = false;
    private float fireRadius = 15.0F;
    private float fireStrength = 1.18F;
    private float fireSpeed = 1.1F;
    private float fireHeight = 28.0F;
    private float floatValue = 0.94F;
    private float fireTrailStrength = 1.16F;
    private int fireColor = 16744486;
    private float fireColorMix = 0.0F;
    private boolean fireFillMode = false;
    private boolean outlineEnabled = true;
    private float outlineGlowStrength = 20.0F;
    private int outlineColor = -1;
    private int outlineFillColor = -1;
    private int outlineWidth = 1;
    private int outlineGlowMode = 2;
    private boolean outlineUseItemColor = false;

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

        if (this.burnGlowPipeline != null) {
            this.burnGlowPipeline.close();
        }

        this.kawaseBlurDown = null;
        this.glassCompositePipeline = null;
        this.maskPipeline = null;
        this.glassOutlinePipeline = null;
        this.burnGlowPipeline = null;
        this.textureWidth = 0;
        this.textureHeight = 0;
        this.flag2 = false;
        this.capturing = false;
    }

    public GlassScene() {
        this.minecraftClient = MinecraftClient.getInstance();
        glassScene = this;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public static GlassScene getInstance() {
        if (glassScene == null) {
            glassScene = new GlassScene();
        }

        return glassScene;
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

        if (this.burnGlowPipeline != null) {
            this.burnGlowPipeline.close();
            this.burnGlowPipeline = null;
        }

        this.textureWidth = 0;
        this.textureHeight = 0;
        this.flag2 = false;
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

    public void setEdgeGlowIntensity(float edgeGlowIntensity) {
        this.edgeGlowIntensity = edgeGlowIntensity;
    }

    public void setOutlineUseItemColor(boolean outlineUseItemColor) {
        this.outlineUseItemColor = outlineUseItemColor;
    }

    public void captureSceneAfterHands() {
        if (this.enabled && this.capturing) {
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

    public void captureSceneBeforeHands() {
        if (this.enabled) {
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

                this.capturing = true;
            }
        }
    }

    public void setFireTrailStrength(float fireTrailStrength) {
        this.fireTrailStrength = fireTrailStrength;
    }

    public void setOutlineFillColor(int outlineFillColor) {
        this.outlineFillColor = outlineFillColor;
    }

    public void restoreHandsAfterOverlay() {
        if (this.enabled
            && this.flag
            && this.texture != null
            && this.textureView2 != null
            && this.textureView5 != null
            && this.glassCompositePipeline != null) {
            Framebuffer framebuffer = this.minecraftClient.getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachment() != null && framebuffer.getColorAttachmentView() != null) {
                Batch2D.flushPending();
                CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                commandEncoder.copyTextureToTexture(framebuffer.getColorAttachment(), this.texture, 0, 0, 0, 0, 0, this.textureWidth, this.textureHeight);
                this.glassCompositePipeline
                    .composite(
                        framebuffer.getColorAttachmentView(),
                        this.textureView,
                        this.textureView2,
                        this.textureView5,
                        this.textureWidth,
                        this.textureHeight,
                        1.0F,
                        false,
                        0,
                        0.0F,
                        0.0F,
                        this.edgeSoftness,
                        0.0F,
                        this.frostScale,
                        0.0F,
                        0.0F,
                        this.smokeScale,
                        this.smokeSpeed,
                        this.smokeReach
                    );
                if (this.outlineEnabled && this.glassOutlinePipeline != null) {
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
                            this.outlineFillColor,
                            this.textureView2,
                            this.outlineUseItemColor
                        );
                }

                this.flag = false;
            } else {
                this.flag = false;
            }
        }
    }

    public void setIceIntensity(float iceIntensity) {
        this.iceIntensity = iceIntensity;
    }

    public void setFireColorMix(float fireColorMix) {
        this.fireColorMix = fireColorMix;
    }

    public void setFireRadius(float fireRadius) {
        this.fireRadius = fireRadius;
    }

    public void setEdgeSoftness(float edgeSoftness) {
        this.edgeSoftness = Math.max(0.0F, edgeSoftness);
    }

    public void setSmokeReach(float smokeReach) {
        this.smokeReach = smokeReach;
    }

    public void setFireFillMode(boolean fireFillMode) {
        this.fireFillMode = fireFillMode;
    }

    public boolean isCapturing() {
        return this.capturing;
    }

    public void setSmokeScale(float smokeScale) {
        this.smokeScale = smokeScale;
    }

    public void setSmokeAmount(float smokeAmount) {
        this.smokeAmount = smokeAmount;
    }

    public void setKeepHandsResult(boolean keepHandsResult) {
        this.keepHandsResult = keepHandsResult;
    }

    public void setFireHeight(float fireHeight) {
        this.fireHeight = fireHeight;
    }

    public void setFireStrength(float fireStrength) {
        this.fireStrength = fireStrength;
    }

    public void setFireColor(int fireColor) {
        this.fireColor = fireColor;
    }

    public void setSmokeSpeed(float smokeSpeed) {
        this.smokeSpeed = smokeSpeed;
    }

    public void setFireEnabled(boolean fireEnabled) {
        this.fireEnabled = fireEnabled;
    }

    public void setFrostScale(float frostScale) {
        this.frostScale = frostScale;
    }

    public void setFireSpeed(float fireSpeed) {
        this.fireSpeed = fireSpeed;
    }

    public static void resetInstance() {
        if (glassScene != null) {
            glassScene.close();
            glassScene.flag2 = false;
        }
    }

    public void setCrackIntensity(float crackIntensity) {
        this.crackIntensity = crackIntensity;
    }

    public void setOutlineGlowStrength(float outlineGlowStrength) {
        this.outlineGlowStrength = outlineGlowStrength;
    }

    public void setShimmerPeriodSec(float shimmerPeriodSec) {
        if (this.glassOutlinePipeline != null) {
            this.glassOutlinePipeline.setShimmerPeriodSec(shimmerPeriodSec);
        }
    }

    private void ensureTextures(int textureWidth, int textureHeight) {
        if (textureWidth != this.textureWidth || textureHeight != this.textureHeight || this.texture == null) {
            this.closeTextures();
            this.texture = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_scene_before", 13, TextureFormat.RGBA8, textureWidth, textureHeight, 1, 1);
            this.textureView = RenderSystem.getDevice().createTextureView(this.texture);
            this.texture2 = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_scene_after", 13, TextureFormat.RGBA8, textureWidth, textureHeight, 1, 1);
            this.textureView2 = RenderSystem.getDevice().createTextureView(this.texture2);
            this.texture3 = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_depth_before", 13, TextureFormat.DEPTH32, textureWidth, textureHeight, 1, 1);
            this.textureView3 = RenderSystem.getDevice().createTextureView(this.texture3);
            this.texture4 = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_depth_after", 13, TextureFormat.DEPTH32, textureWidth, textureHeight, 1, 1);
            this.textureView4 = RenderSystem.getDevice().createTextureView(this.texture4);
            this.texture5 = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_mask", 13, TextureFormat.RGBA8, textureWidth, textureHeight, 1, 1);
            this.textureView5 = RenderSystem.getDevice().createTextureView(this.texture5);
            this.texture6 = RenderSystem.getDevice().createTexture(() -> "minecraft:burn_glow", 13, TextureFormat.RGBA8, textureWidth, textureHeight, 1, 1);
            this.textureView6 = RenderSystem.getDevice().createTextureView(this.texture6);

            for (int i = 0; i < 2; i++) {
                int j = i;
                this.gpuTextures[i] = RenderSystem.getDevice().createTexture(() -> "minecraft:burn_trail_" + j, 13, TextureFormat.RGBA8, textureWidth, textureHeight, 1, 1);
                this.gpuTextureViews[i] = RenderSystem.getDevice().createTextureView(this.gpuTextures[i]);
                CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                RenderPass renderPass = commandEncoder.createRenderPass(() -> "minecraft:burn_trail_clear", this.gpuTextureViews[i], OptionalInt.of(0));
                if (renderPass != null) {
                    renderPass.close();
                }
            }

            this.intValue = 0;
            this.textureWidth = textureWidth;
            this.textureHeight = textureHeight;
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

        if (this.textureView6 != null) {
            this.textureView6.close();
            this.textureView6 = null;
        }

        if (this.texture6 != null) {
            this.texture6.close();
            this.texture6 = null;
        }

        for (int i = 0; i < 2; i++) {
            if (this.gpuTextureViews[i] != null) {
                this.gpuTextureViews[i].close();
                this.gpuTextureViews[i] = null;
            }

            if (this.gpuTextures[i] != null) {
                this.gpuTextures[i].close();
                this.gpuTextures[i] = null;
            }
        }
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

            if (this.burnGlowPipeline != null) {
                this.burnGlowPipeline.close();
            }

            this.kawaseBlurDown = new KawaseBlurDown();
            this.glassCompositePipeline = new GlassCompositePipeline();
            this.maskPipeline = new MaskPipeline();
            this.glassOutlinePipeline = new GlassOutlinePipeline();
            this.burnGlowPipeline = new BurnGlowPipeline();
            this.textureWidth = 0;
            this.textureHeight = 0;
            this.flag2 = true;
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
        this.outlineColor = outlineColor;
        this.outlineFillColor = outlineColor;
    }

    public void renderGlassEffect() {
        if (this.enabled && this.capturing) {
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
                this.flag = true;
                boolean flagx = this.iceIntensity > 0.001F;
                boolean flag1 = this.smokeAmount > 0.001F;
                if (this.blurEnabled || flagx || flag1) {
                    GpuTextureView textureView;
                    if (this.blurEnabled) {
                        textureView = this.kawaseBlurDown
                            .blur(this.texture, this.textureView, this.textureWidth, this.textureHeight, this.blurIterations, this.blurRadius);
                    } else {
                        textureView = this.textureView;
                    }

                    if (textureView == null) {
                        this.capturing = false;
                        return;
                    }

                    float saturation = this.blurEnabled ? this.saturation : 1.0F;
                    int tintColor = this.blurEnabled ? this.tintColor : 0;
                    float tintIntensity = this.blurEnabled ? this.tintIntensity : 0.0F;
                    this.glassCompositePipeline
                        .composite(
                            framebuffer.getColorAttachmentView(),
                            this.textureView,
                            textureView,
                            this.textureView5,
                            this.textureWidth,
                            this.textureHeight,
                            saturation,
                            this.reflect,
                            tintColor,
                            tintIntensity,
                            0.0F,
                            this.edgeSoftness,
                            this.iceIntensity,
                            this.frostScale,
                            this.crackIntensity,
                            this.smokeAmount,
                            this.smokeScale,
                            this.smokeSpeed,
                            this.smokeReach
                        );
                }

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
                            this.outlineFillColor,
                            this.textureView2,
                            this.outlineUseItemColor
                        );
                }

                if (this.fireEnabled) {
                    this.burnGlowPipeline
                        .updateUniforms(
                            this.textureWidth,
                            this.textureHeight,
                            this.fireFillMode,
                            this.fireRadius,
                            this.fireStrength,
                            this.fireSpeed,
                            this.fireColorMix,
                            this.floatValue,
                            this.fireHeight,
                            this.fireSpeed,
                            this.fireTrailStrength,
                            this.fireColor,
                            this.fireStrength
                        );
                    this.burnGlowPipeline.renderGlow(this.textureView6, this.textureView2, this.textureView5);
                    int j = this.intValue;
                    int k = 1 - this.intValue;
                    this.burnGlowPipeline
                        .renderTrail(this.gpuTextureViews[k], this.gpuTextureViews[j], this.textureView6, this.textureView2, this.textureView5);
                    this.intValue = k;
                    this.burnGlowPipeline.composite(framebuffer.getColorAttachmentView(), this.textureView5, this.textureView6, this.gpuTextureViews[k]);
                }

                if (this.keepHandsResult && this.texture2 != null) {
                    RenderSystem.getDevice()
                        .createCommandEncoder()
                        .copyTextureToTexture(framebuffer.getColorAttachment(), this.texture2, 0, 0, 0, 0, 0, this.textureWidth, this.textureHeight);
                }

                this.capturing = false;
            } else {
                this.capturing = false;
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
