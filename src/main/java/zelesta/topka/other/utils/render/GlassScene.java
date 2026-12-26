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
    private GpuTexture gpuTexture6;
    private GpuTextureView gpuTextureView6;
    private final GpuTexture[] gpuTextures = new GpuTexture[2];
    private final GpuTextureView[] gpuTextureViews = new GpuTextureView[2];
    private int intValue = 0;
    private int intValue2 = 0;
    private int intValue3 = 0;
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
    private int intValue4 = -1;
    private int outlineFillColor = -1;
    private int outlineWidth = 1;
    private int outlineGlowMode = 2;
    private boolean outlineUseItemColor = false;

    public void invalidate() {
        this.priv_xrp();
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
        this.intValue2 = 0;
        this.intValue3 = 0;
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
        this.priv_xrp();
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

        this.intValue2 = 0;
        this.intValue3 = 0;
        this.flag2 = false;
    }

    public void setEnabled(boolean var1) {
        this.enabled = var1;
        if (var1) {
            this.priv_zrp();
        }
    }

    public void setReflect(boolean var1) {
        this.reflect = var1;
    }

    public void setEdgeGlowIntensity(float var1) {
        this.edgeGlowIntensity = var1;
    }

    public void setOutlineUseItemColor(boolean var1) {
        this.outlineUseItemColor = var1;
    }

    public void captureSceneAfterHands() {
        if (this.enabled && this.capturing) {
            Framebuffer framebuffer = this.minecraftClient.getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachment() != null) {
                CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
                commandencoder.copyTextureToTexture(framebuffer.getColorAttachment(), this.gpuTexture2, 0, 0, 0, 0, 0, this.intValue2, this.intValue3);
                if (framebuffer.getDepthAttachment() != null) {
                    commandencoder.copyTextureToTexture(framebuffer.getDepthAttachment(), this.gpuTexture4, 0, 0, 0, 0, 0, this.intValue2, this.intValue3);
                }
            }
        }
    }

    public void captureSceneBeforeHands() {
        if (this.enabled) {
            this.priv_zrp();
            Framebuffer framebuffer = this.minecraftClient.getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachment() != null) {
                int i = framebuffer.textureWidth;
                int j = framebuffer.textureHeight;
                this.priv_srp(i, j);
                CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
                commandencoder.copyTextureToTexture(framebuffer.getColorAttachment(), this.gpuTexture, 0, 0, 0, 0, 0, i, j);
                if (framebuffer.getDepthAttachment() != null) {
                    commandencoder.copyTextureToTexture(framebuffer.getDepthAttachment(), this.gpuTexture3, 0, 0, 0, 0, 0, i, j);
                }

                this.capturing = true;
            }
        }
    }

    public void setFireTrailStrength(float var1) {
        this.fireTrailStrength = var1;
    }

    public void setOutlineFillColor(int var1) {
        this.outlineFillColor = var1;
    }

    public void restoreHandsAfterOverlay() {
        if (this.enabled
            && this.flag
            && this.gpuTexture != null
            && this.gpuTextureView2 != null
            && this.gpuTextureView5 != null
            && this.glassCompositePipeline != null) {
            Framebuffer framebuffer = this.minecraftClient.getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachment() != null && framebuffer.getColorAttachmentView() != null) {
                Batch2D.flushPending();
                CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
                commandencoder.copyTextureToTexture(framebuffer.getColorAttachment(), this.gpuTexture, 0, 0, 0, 0, 0, this.intValue2, this.intValue3);
                this.glassCompositePipeline
                    .composite(
                        framebuffer.getColorAttachmentView(),
                        this.gpuTextureView,
                        this.gpuTextureView2,
                        this.gpuTextureView5,
                        this.intValue2,
                        this.intValue3,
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
                            this.gpuTextureView5,
                            framebuffer.getColorAttachmentView(),
                            this.intValue2,
                            this.intValue3,
                            this.outlineGlowStrength,
                            this.outlineWidth,
                            this.outlineGlowMode,
                            this.intValue4,
                            this.outlineFillColor,
                            this.gpuTextureView2,
                            this.outlineUseItemColor
                        );
                }

                this.flag = false;
            } else {
                this.flag = false;
            }
        }
    }

    public void setIceIntensity(float var1) {
        this.iceIntensity = var1;
    }

    public void setFireColorMix(float var1) {
        this.fireColorMix = var1;
    }

    public void setFireRadius(float var1) {
        this.fireRadius = var1;
    }

    public void setEdgeSoftness(float var1) {
        this.edgeSoftness = Math.max(0.0F, var1);
    }

    public void setSmokeReach(float var1) {
        this.smokeReach = var1;
    }

    public void setFireFillMode(boolean var1) {
        this.fireFillMode = var1;
    }

    public boolean isCapturing() {
        return this.capturing;
    }

    public void setSmokeScale(float var1) {
        this.smokeScale = var1;
    }

    public void setSmokeAmount(float var1) {
        this.smokeAmount = var1;
    }

    public void setKeepHandsResult(boolean var1) {
        this.keepHandsResult = var1;
    }

    public void setFireHeight(float var1) {
        this.fireHeight = var1;
    }

    public void setFireStrength(float var1) {
        this.fireStrength = var1;
    }

    public void setFireColor(int var1) {
        this.fireColor = var1;
    }

    public void setSmokeSpeed(float var1) {
        this.smokeSpeed = var1;
    }

    public void setFireEnabled(boolean var1) {
        this.fireEnabled = var1;
    }

    public void setFrostScale(float var1) {
        this.frostScale = var1;
    }

    public void setFireSpeed(float var1) {
        this.fireSpeed = var1;
    }

    public static void resetInstance() {
        if (glassScene != null) {
            glassScene.close();
            glassScene.flag2 = false;
        }
    }

    public void setCrackIntensity(float var1) {
        this.crackIntensity = var1;
    }

    public void setOutlineGlowStrength(float var1) {
        this.outlineGlowStrength = var1;
    }

    public void setShimmerPeriodSec(float var1) {
        if (this.glassOutlinePipeline != null) {
            this.glassOutlinePipeline.setShimmerPeriodSec(var1);
        }
    }

    private void priv_srp(int var1, int var2) {
        if (var1 != this.intValue2 || var2 != this.intValue3 || this.gpuTexture == null) {
            this.priv_xrp();
            this.gpuTexture = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_scene_before", 13, TextureFormat.RGBA8, var1, var2, 1, 1);
            this.gpuTextureView = RenderSystem.getDevice().createTextureView(this.gpuTexture);
            this.gpuTexture2 = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_scene_after", 13, TextureFormat.RGBA8, var1, var2, 1, 1);
            this.gpuTextureView2 = RenderSystem.getDevice().createTextureView(this.gpuTexture2);
            this.gpuTexture3 = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_depth_before", 13, TextureFormat.DEPTH32, var1, var2, 1, 1);
            this.gpuTextureView3 = RenderSystem.getDevice().createTextureView(this.gpuTexture3);
            this.gpuTexture4 = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_depth_after", 13, TextureFormat.DEPTH32, var1, var2, 1, 1);
            this.gpuTextureView4 = RenderSystem.getDevice().createTextureView(this.gpuTexture4);
            this.gpuTexture5 = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_mask", 13, TextureFormat.RGBA8, var1, var2, 1, 1);
            this.gpuTextureView5 = RenderSystem.getDevice().createTextureView(this.gpuTexture5);
            this.gpuTexture6 = RenderSystem.getDevice().createTexture(() -> "minecraft:burn_glow", 13, TextureFormat.RGBA8, var1, var2, 1, 1);
            this.gpuTextureView6 = RenderSystem.getDevice().createTextureView(this.gpuTexture6);

            for (int i = 0; i < 2; i++) {
                int j = i;
                this.gpuTextures[i] = RenderSystem.getDevice().createTexture(() -> "minecraft:burn_trail_" + j, 13, TextureFormat.RGBA8, var1, var2, 1, 1);
                this.gpuTextureViews[i] = RenderSystem.getDevice().createTextureView(this.gpuTextures[i]);
                CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
                RenderPass renderpass = commandencoder.createRenderPass(() -> "minecraft:burn_trail_clear", this.gpuTextureViews[i], OptionalInt.of(0));
                if (renderpass != null) {
                    renderpass.close();
                }
            }

            this.intValue = 0;
            this.intValue2 = var1;
            this.intValue3 = var2;
        }
    }

    private void priv_xrp() {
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

        if (this.gpuTextureView6 != null) {
            this.gpuTextureView6.close();
            this.gpuTextureView6 = null;
        }

        if (this.gpuTexture6 != null) {
            this.gpuTexture6.close();
            this.gpuTexture6 = null;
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

    private void priv_zrp() {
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
            this.intValue2 = 0;
            this.intValue3 = 0;
            this.flag2 = true;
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
        this.intValue4 = var1;
        this.outlineFillColor = var1;
    }

    public void renderGlassEffect() {
        if (this.enabled && this.capturing) {
            Framebuffer framebuffer = this.minecraftClient.getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachment() != null) {
                this.maskPipeline
                    .createMask(
                        this.gpuTextureView5,
                        this.gpuTextureView,
                        this.gpuTextureView2,
                        this.gpuTextureView3,
                        this.gpuTextureView4,
                        this.intValue2,
                        this.intValue3
                    );
                this.flag = true;
                boolean flagx = this.iceIntensity > 0.001F;
                boolean flag1 = this.smokeAmount > 0.001F;
                if (this.blurEnabled || flagx || flag1) {
                    GpuTextureView gputextureview;
                    if (this.blurEnabled) {
                        gputextureview = this.kawaseBlurDown
                            .blur(this.gpuTexture, this.gpuTextureView, this.intValue2, this.intValue3, this.blurIterations, this.blurRadius);
                    } else {
                        gputextureview = this.gpuTextureView;
                    }

                    if (gputextureview == null) {
                        this.capturing = false;
                        return;
                    }

                    float f = this.blurEnabled ? this.saturation : 1.0F;
                    int i = this.blurEnabled ? this.tintColor : 0;
                    float f1 = this.blurEnabled ? this.tintIntensity : 0.0F;
                    this.glassCompositePipeline
                        .composite(
                            framebuffer.getColorAttachmentView(),
                            this.gpuTextureView,
                            gputextureview,
                            this.gpuTextureView5,
                            this.intValue2,
                            this.intValue3,
                            f,
                            this.reflect,
                            i,
                            f1,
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
                            this.gpuTextureView5,
                            framebuffer.getColorAttachmentView(),
                            this.intValue2,
                            this.intValue3,
                            this.outlineGlowStrength,
                            this.outlineWidth,
                            this.outlineGlowMode,
                            this.intValue4,
                            this.outlineFillColor,
                            this.gpuTextureView2,
                            this.outlineUseItemColor
                        );
                }

                if (this.fireEnabled) {
                    this.burnGlowPipeline
                        .updateUniforms(
                            this.intValue2,
                            this.intValue3,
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
                    this.burnGlowPipeline.renderGlow(this.gpuTextureView6, this.gpuTextureView2, this.gpuTextureView5);
                    int j = this.intValue;
                    int k = 1 - this.intValue;
                    this.burnGlowPipeline
                        .renderTrail(this.gpuTextureViews[k], this.gpuTextureViews[j], this.gpuTextureView6, this.gpuTextureView2, this.gpuTextureView5);
                    this.intValue = k;
                    this.burnGlowPipeline.composite(framebuffer.getColorAttachmentView(), this.gpuTextureView5, this.gpuTextureView6, this.gpuTextureViews[k]);
                }

                if (this.keepHandsResult && this.gpuTexture2 != null) {
                    RenderSystem.getDevice()
                        .createCommandEncoder()
                        .copyTextureToTexture(framebuffer.getColorAttachment(), this.gpuTexture2, 0, 0, 0, 0, 0, this.intValue2, this.intValue3);
                }

                this.capturing = false;
            } else {
                this.capturing = false;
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
