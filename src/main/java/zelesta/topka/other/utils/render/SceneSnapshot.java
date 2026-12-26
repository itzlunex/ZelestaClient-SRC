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
public final class SceneSnapshot {
    private static GpuTexture texture;
    private static GpuTextureView gpuTextureView;
    private static int intValue;
    private static int intValue2;
    private static long frameToken = 0L;
    private static long longValue = -1L;

    private SceneSnapshot() {
    }

    public static void close() {
        if (gpuTextureView != null) {
            if (!gpuTextureView.isClosed()) {
                gpuTextureView.close();
            }

            gpuTextureView = null;
        }

        if (texture != null) {
            if (!texture.isClosed()) {
                texture.close();
            }

            texture = null;
        }

        intValue = 0;
        intValue2 = 0;
        longValue = -1L;
    }

    public static long getFrameToken() {
        return frameToken;
    }

    public static GpuTextureView ensureSnapshot(MinecraftClient var0) {
        if (var0 == null) {
            return null;
        } else {
            Framebuffer framebuffer = var0.getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachment() != null) {
                int i = framebuffer.textureWidth;
                int j = framebuffer.textureHeight;
                if (i <= 0 || j <= 0) {
                    return null;
                } else if (gpuTextureView != null && !gpuTextureView.isClosed() && i == intValue && j == intValue2 && longValue == frameToken) {
                    return gpuTextureView;
                } else {
                    if (gpuTextureView != null && (i != intValue || j != intValue2)) {
                        close();
                    }

                    if (texture == null) {
                        texture = RenderSystem.getDevice().createTexture(() -> "client:global_scene_snapshot", 5, TextureFormat.RGBA8, i, j, 1, 1);
                        gpuTextureView = RenderSystem.getDevice().createTextureView(texture);
                        intValue = i;
                        intValue2 = j;
                    }

                    CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
                    commandencoder.copyTextureToTexture(framebuffer.getColorAttachment(), texture, 0, 0, 0, 0, 0, i, j);
                    longValue = frameToken;
                    return gpuTextureView;
                }
            } else {
                return null;
            }
        }
    }

    public static void markNewFrame() {
        frameToken++;
    }

    public static GpuTexture getTexture() {
        return texture;
    }
}
