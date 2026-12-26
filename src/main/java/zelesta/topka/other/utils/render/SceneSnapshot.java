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
    private static GpuTextureView textureView;
    private static int textureWidth;
    private static int textureHeight;
    private static long frameToken = 0L;
    private static long frameToken2 = -1L;

    private SceneSnapshot() {
    }

    public static void close() {
        if (textureView != null) {
            if (!textureView.isClosed()) {
                textureView.close();
            }

            textureView = null;
        }

        if (texture != null) {
            if (!texture.isClosed()) {
                texture.close();
            }

            texture = null;
        }

        textureWidth = 0;
        textureHeight = 0;
        frameToken2 = -1L;
    }

    public static long getFrameToken() {
        return frameToken;
    }

    public static GpuTextureView ensureSnapshot(MinecraftClient client) {
        if (client == null) {
            return null;
        } else {
            Framebuffer framebuffer = client.getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachment() != null) {
                int textureWidth2 = framebuffer.textureWidth;
                int textureHeight2 = framebuffer.textureHeight;
                if (textureWidth2 <= 0 || textureHeight2 <= 0) {
                    return null;
                } else if (textureView != null && !textureView.isClosed() && textureWidth2 == textureWidth && textureHeight2 == textureHeight && frameToken2 == frameToken) {
                    return textureView;
                } else {
                    if (textureView != null && (textureWidth2 != textureWidth || textureHeight2 != textureHeight)) {
                        close();
                    }

                    if (texture == null) {
                        texture = RenderSystem.getDevice().createTexture(() -> "client:global_scene_snapshot", 5, TextureFormat.RGBA8, textureWidth2, textureHeight2, 1, 1);
                        textureView = RenderSystem.getDevice().createTextureView(texture);
                        textureWidth = textureWidth2;
                        textureHeight = textureHeight2;
                    }

                    CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                    commandEncoder.copyTextureToTexture(framebuffer.getColorAttachment(), texture, 0, 0, 0, 0, 0, textureWidth2, textureHeight2);
                    frameToken2 = frameToken;
                    return textureView;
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
