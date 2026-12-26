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

    public void invalidate() {
        this.flag = false;
        this.closeTextures();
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

    public void finish(int var1, float glowRadius, float glowStrength, float glowFalloff, float opacity) {
        this.renderGlow(var1, glowRadius, glowStrength, glowFalloff, opacity, 0.55F, false, 1.0F);
    }

    public void finishMixed(float glowRadius, float glowStrength, float glowFalloff, float opacity, float insideFade) {
        this.renderGlow(0, glowRadius, glowStrength, glowFalloff, opacity, insideFade, false, 0.0F);
    }

    public boolean captureBefore() {
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        if (framebuffer == null || framebuffer.getColorAttachment() == null) {
            return false;
        } else if (framebuffer.textureWidth > 0 && framebuffer.textureHeight > 0) {
            this.ensureTextures(framebuffer.textureWidth, framebuffer.textureHeight);
            if (framebuffer.getDepthAttachment() == null) {
                return false;
            } else {
                CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                commandEncoder.copyTextureToTexture(framebuffer.getColorAttachment(), this.texture, 0, 0, 0, 0, 0, this.textureWidth, this.textureHeight);
                commandEncoder.copyTextureToTexture(framebuffer.getDepthAttachment(), this.texture3, 0, 0, 0, 0, 0, this.textureWidth, this.textureHeight);
                this.flag = true;
                return true;
            }
        } else {
            return false;
        }
    }

    public void finishSolid(int color, float glowRadius, float glowStrength, float glowFalloff, float opacity, float insideFade) {
        this.renderGlow(color, glowRadius, glowStrength, glowFalloff, opacity, insideFade, true, 1.0F);
    }

    public void finishSolid(int color, float glowRadius, float glowStrength, float glowFalloff, float opacity) {
        this.finishSolid(color, glowRadius, glowStrength, glowFalloff, opacity, 0.55F);
    }

    private void renderGlow(int color, float glowRadius, float glowStrength, float glowFalloff, float opacity, float insideFade, boolean solidColor, float var8) {
        if (this.flag) {
            this.flag = false;
            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachment() != null && framebuffer.getColorAttachmentView() != null) {
                CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                commandEncoder.copyTextureToTexture(framebuffer.getColorAttachment(), this.texture2, 0, 0, 0, 0, 0, this.textureWidth, this.textureHeight);
                if (framebuffer.getDepthAttachment() != null) {
                    commandEncoder.copyTextureToTexture(framebuffer.getDepthAttachment(), this.texture4, 0, 0, 0, 0, 0, this.textureWidth, this.textureHeight);
                }

                this.maskPipeline
                    .createMask(
                        this.textureView5,
                        this.textureView,
                        this.textureView2,
                        this.textureView3,
                        this.textureView4,
                        this.textureWidth,
                        this.textureHeight,
                        color,
                        solidColor,
                        var8
                    );
                this.params.color = GlowSprites.vivid(color);
                this.params.friendEnabled = false;
                this.params.sourceColor = true;
                this.params.solidColor = solidColor;
                this.params.insideFade = insideFade;
                this.params.opacity = opacity;
                this.params.saturation = 1.0F;
                this.params.glowEnabled = true;
                this.params.glowRadius = glowRadius;
                this.params.glowStrength = glowStrength;
                this.params.glowFalloff = glowFalloff;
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
                this.shaderEspOutlinePipeline.render(this.textureView5, framebuffer.getColorAttachmentView(), this.textureWidth, this.textureHeight, this.params);
            }
        }
    }

    private void ensureTextures(int textureWidth, int textureHeight) {
        if (textureWidth != this.textureWidth || textureHeight != this.textureHeight || this.texture == null) {
            this.closeTextures();
            this.texture = createTexture("glow_scene_before", TextureFormat.RGBA8, textureWidth, textureHeight);
            this.textureView = RenderSystem.getDevice().createTextureView(this.texture);
            this.texture2 = createTexture("glow_scene_after", TextureFormat.RGBA8, textureWidth, textureHeight);
            this.textureView2 = RenderSystem.getDevice().createTextureView(this.texture2);
            this.texture3 = createTexture("glow_depth_before", TextureFormat.DEPTH32, textureWidth, textureHeight);
            this.textureView3 = RenderSystem.getDevice().createTextureView(this.texture3);
            this.texture4 = createTexture("glow_depth_after", TextureFormat.DEPTH32, textureWidth, textureHeight);
            this.textureView4 = RenderSystem.getDevice().createTextureView(this.texture4);
            this.texture5 = createTexture("glow_mask", TextureFormat.RGBA8, textureWidth, textureHeight);
            this.textureView5 = RenderSystem.getDevice().createTextureView(this.texture5);
            this.textureWidth = textureWidth;
            this.textureHeight = textureHeight;
        }
    }

    private static GpuTexture createTexture(String text, TextureFormat rgba8, int textureWidth, int textureHeight) {
        return RenderSystem.getDevice().createTexture(() -> "minecraft:" + text, 13, rgba8, textureWidth, textureHeight, 1, 1);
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

        this.textureWidth = 0;
        this.textureHeight = 0;
    }
}
