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
    private GpuTexture gpuTexture;
    private GpuTextureView gpuTextureView;
    private int intValue;
    private int intValue2;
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
        this.priv_tsy();
        this.scanWorldRenderer.close();
        this.list.clear();
    }

    public void render(Matrix4f var1, Matrix4f var2) {
        if (!this.list.isEmpty()) {
            long i = System.currentTimeMillis();
            float f = Math.max(this.duration, 0.001F);
            this.list.removeIf(var3x -> (float)(i - var3x.startTime()) / 1000.0F > f);
            if (!this.list.isEmpty()) {
                Framebuffer framebuffer = this.minecraftClient.getFramebuffer();
                if (framebuffer != null && framebuffer.getDepthAttachment() != null && framebuffer.getColorAttachmentView() != null) {
                    int j = framebuffer.textureWidth;
                    int k = framebuffer.textureHeight;
                    this.priv_bsy(j, k);
                    CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
                    commandencoder.copyTextureToTexture(framebuffer.getDepthAttachment(), this.gpuTexture, 0, 0, 0, 0, 0, j, k);
                    Matrix4f matrix4f = new Matrix4f(var1).invert();
                    Matrix4f matrix4f1 = new Matrix4f(var2).invert();
                    Vec3d vec3d = this.minecraftClient.gameRenderer.getCamera().getCameraPos();
                    float f1 = 1.0F - Math.max(0.01F, Math.min(this.fadeOutPortion, 0.95F));

                    for (ScanWorldEffect.Data_mv scanworldeffect$data_mv : this.list) {
                        float f2 = (float)(i - scanworldeffect$data_mv.startTime()) / 1000.0F;
                        float f3 = f2 / f;
                        float f4 = f3 * this.maxRadius;
                        float f5 = 1.0F;
                        if (f3 >= f1) {
                            float f6 = (f3 - f1) / (1.0F - f1);
                            f6 = Math.max(0.0F, Math.min(f6, 1.0F));
                            f5 = 1.0F - f6;
                            f5 *= f5;
                        }

                        this.scanWorldRenderer
                            .render(
                                framebuffer.getColorAttachmentView(),
                                this.gpuTextureView,
                                j,
                                k,
                                vec3d,
                                scanworldeffect$data_mv.center(),
                                matrix4f,
                                matrix4f1,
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

    public void setFadeOutPortion(float var1) {
        this.fadeOutPortion = var1;
    }

    public void setMaxRadius(float var1) {
        this.maxRadius = var1;
    }

    public void setOuterColor(Color var1) {
        this.outerColor = var1;
    }

    public void setMidColor(Color var1) {
        this.midColor = var1;
    }

    public void setInnerColor(Color var1) {
        this.innerColor = var1;
    }

    public void setScanlineColor(Color var1) {
        this.scanlineColor = var1;
    }

    public void stopScan() {
        this.list.clear();
    }

    public void setWidth(float var1) {
        this.width = var1;
    }

    private void priv_bsy(int var1, int var2) {
        if (this.gpuTexture == null || var1 != this.intValue || var2 != this.intValue2) {
            this.priv_tsy();
            this.gpuTexture = RenderSystem.getDevice().createTexture(() -> "client:scanworld_depth_copy", 5, TextureFormat.DEPTH32, var1, var2, 1, 1);
            this.gpuTextureView = RenderSystem.getDevice().createTextureView(this.gpuTexture);
            this.intValue = var1;
            this.intValue2 = var2;
        }
    }

    private void priv_tsy() {
        if (this.gpuTextureView != null) {
            this.gpuTextureView.close();
            this.gpuTextureView = null;
        }

        if (this.gpuTexture != null) {
            this.gpuTexture.close();
            this.gpuTexture = null;
        }
    }

    public void startScan(Vec3d var1) {
        if (this.list.size() >= 12) {
            this.list.remove(0);
        }

        this.list.add(new ScanWorldEffect.Data_mv(var1, System.currentTimeMillis()));
    }

    public void setDuration(float var1) {
        this.duration = var1;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_mv(Vec3d center, long startTime) {
    }
}
