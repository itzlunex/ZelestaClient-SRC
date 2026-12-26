package zelesta.topka.other.utils.render.shader;

import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import java.awt.Color;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.MinecraftClient;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public final class ScanWorldEffect {
    private static ScanWorldEffect scanWorldEffect;
    private final MinecraftClient minecraftClient = MinecraftClient.getInstance();
    private final ScanWorldRenderer scanWorldRenderer = new ScanWorldRenderer();
    private GpuTexture texture;
    private GpuTextureView textureView;
    private int textureWidth;
    private int textureHeight;
    private static final int INT_VALUE = 12;
    private final List<ScanWorldEffect.Data_mv> list = new CopyOnWriteArrayList<>();
    private float duration = 2.5F;
    private float width = 10.0F;
    private float maxRadius = 80.0F;
    private float fadeOutPortion = 0.25F;
    private Color outerColor = new Color(0, 0, 0, 255);
    private Color midColor = new Color(0, 0, 0, 255);
    private Color innerColor = new Color(80, 220, 255, 180);
    private Color scanlineColor = new Color(120, 255, 255, 120);

    private ScanWorldEffect() {
    }

    public static ScanWorldEffect getInstance() {
        if (scanWorldEffect == null) {
            scanWorldEffect = new ScanWorldEffect();
        }

        return scanWorldEffect;
    }

    public void close() {
        this.closeTexture();
        this.scanWorldRenderer.close();
        this.list.clear();
    }

    public void render(Matrix4f positionMatrix, Matrix4f projectionMatrix) {
        if (!this.list.isEmpty()) {
            long now = System.currentTimeMillis();
            float duration = Math.max(this.duration, 0.001F);
            this.list.removeIf(data -> (float)(now - data.startTime()) / 1000.0F > duration);
            if (!this.list.isEmpty()) {
                Framebuffer framebuffer = this.minecraftClient.getFramebuffer();
                if (framebuffer != null && framebuffer.getDepthAttachment() != null && framebuffer.getColorAttachmentView() != null) {
                    int textureWidth = framebuffer.textureWidth;
                    int textureHeight = framebuffer.textureHeight;
                    this.ensureTexture(textureWidth, textureHeight);
                    CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                    commandEncoder.copyTextureToTexture(framebuffer.getDepthAttachment(), this.texture, 0, 0, 0, 0, 0, textureWidth, textureHeight);
                    Matrix4f matrix = new Matrix4f(positionMatrix).invert();
                    Matrix4f matrix2 = new Matrix4f(projectionMatrix).invert();
                    Vec3d cameraPos = this.minecraftClient.gameRenderer.getCamera().getCameraPos();
                    float inverseFadeOutPortion = 1.0F - Math.max(0.01F, Math.min(this.fadeOutPortion, 0.95F));

                    for (ScanWorldEffect.Data_mv data : this.list) {
                        float f2 = (float)(now - data.startTime()) / 1000.0F;
                        float f3 = f2 / duration;
                        float f4 = f3 * this.maxRadius;
                        float f5 = 1.0F;
                        if (f3 >= inverseFadeOutPortion) {
                            float f6 = (f3 - inverseFadeOutPortion) / (1.0F - inverseFadeOutPortion);
                            f6 = Math.max(0.0F, Math.min(f6, 1.0F));
                            f5 = 1.0F - f6;
                            f5 *= f5;
                        }

                        this.scanWorldRenderer
                            .render(
                                framebuffer.getColorAttachmentView(),
                                this.textureView,
                                textureWidth,
                                textureHeight,
                                cameraPos,
                                data.center(),
                                matrix,
                                matrix2,
                                f4,
                                this.width,
                                f5,
                                this.outerColor,
                                this.midColor,
                                this.innerColor,
                                this.scanlineColor
                            );
                    }
                }
            }
        }
    }

    public void setFadeOutPortion(float fadeOutPortion) {
        this.fadeOutPortion = fadeOutPortion;
    }

    public void setMaxRadius(float maxRadius) {
        this.maxRadius = maxRadius;
    }

    public void setOuterColor(Color outerColor) {
        this.outerColor = outerColor;
    }

    public void setMidColor(Color midColor) {
        this.midColor = midColor;
    }

    public void setInnerColor(Color innerColor) {
        this.innerColor = innerColor;
    }

    public void setScanlineColor(Color scanlineColor) {
        this.scanlineColor = scanlineColor;
    }

    public void stopScan() {
        this.list.clear();
    }

    public void setWidth(float width) {
        this.width = width;
    }

    private void ensureTexture(int textureWidth, int textureHeight) {
        if (this.texture == null || textureWidth != this.textureWidth || textureHeight != this.textureHeight) {
            this.closeTexture();
            this.texture = RenderSystem.getDevice().createTexture(() -> "client:scanworld_depth_copy", 5, TextureFormat.DEPTH32, textureWidth, textureHeight, 1, 1);
            this.textureView = RenderSystem.getDevice().createTextureView(this.texture);
            this.textureWidth = textureWidth;
            this.textureHeight = textureHeight;
        }
    }

    private void closeTexture() {
        if (this.textureView != null) {
            this.textureView.close();
            this.textureView = null;
        }

        if (this.texture != null) {
            this.texture.close();
            this.texture = null;
        }
    }

    public void startScan(Vec3d center) {
        if (this.list.size() >= 12) {
            this.list.remove(0);
        }

        this.list.add(new ScanWorldEffect.Data_mv(center, System.currentTimeMillis()));
    }

    public void setDuration(float duration) {
        this.duration = duration;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_mv(Vec3d center, long startTime) {
    }
}
