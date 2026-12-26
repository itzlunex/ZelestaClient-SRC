package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public class BlurredViewCache {
    private static final KawaseBlurDown KAWASE_BLUR_DOWN = new KawaseBlurDown();
    private static GpuTextureView blurredView = null;
    private static int cachedWidth = 0;
    private static int cachedHeight = 0;
    private static long frameToken = -1L;
    private static int blurIterations = -1;
    private static float blurRadius = -1.0F;

    public static void invalidate() {
        blurredView = null;
        frameToken = -1L;
    }

    public static void close() {
        blurredView = null;
        frameToken = -1L;
        KAWASE_BLUR_DOWN.close();
    }

    public static void capture() {
        update(3, 2.0F);
    }

    public static void capture(int blurRadius) {
        update(blurRadius, (float)blurRadius);
    }

    public static void ensure() {
        if (!isReady()) {
            update(3, 2.0F);
        }
    }

    public static GpuTextureView getBlurredView() {
        return blurredView;
    }

    public static int getCachedHeight() {
        return cachedHeight;
    }

    public static int getCachedWidth() {
        return cachedWidth;
    }

    public static boolean isReady() {
        return blurredView != null;
    }

    private static void update(int blurIterations2, float blurRadius2) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            Framebuffer framebuffer = client.getFramebuffer();
            if (framebuffer != null) {
                int textureWidth = framebuffer.textureWidth;
                int textureHeight = framebuffer.textureHeight;
                if (textureWidth > 0 && textureHeight > 0) {
                    long frameToken2 = SceneSnapshot.getFrameToken();
                    if (blurredView == null
                        || blurredView.isClosed()
                        || textureWidth != cachedWidth
                        || textureHeight != cachedHeight
                        || frameToken != frameToken2
                        || blurIterations2 != blurIterations
                        || blurRadius2 != blurRadius) {
                        Batch2D.flushPending();

                        try {
                            GpuTexture colorAttachment = framebuffer.getColorAttachment();
                            GpuTextureView colorAttachmentView = framebuffer.getColorAttachmentView();
                            if (colorAttachment == null || colorAttachmentView == null) {
                                blurredView = null;
                                return;
                            }

                            blurredView = KAWASE_BLUR_DOWN.blur(colorAttachment, colorAttachmentView, textureWidth, textureHeight, blurIterations2, blurRadius2);
                            if (blurredView != null) {
                                cachedWidth = textureWidth;
                                cachedHeight = textureHeight;
                                frameToken = frameToken2;
                                blurIterations = blurIterations2;
                                blurRadius = blurRadius2;
                            }
                        } catch (Exception exception) {
                            blurredView = null;
                        }
                    }
                } else {
                    blurredView = null;
                }
            }
        }
    }
}
