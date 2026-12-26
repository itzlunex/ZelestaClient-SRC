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
    private static long longValue = -1L;
    private static int intValue = -1;
    private static float floatValue = -1.0F;

    public static void invalidate() {
        blurredView = null;
        longValue = -1L;
    }

    public static void close() {
        blurredView = null;
        longValue = -1L;
        KAWASE_BLUR_DOWN.close();
    }

    public static void capture() {
        priv_vsk(3, 2.0F);
    }

    public static void capture(int var0) {
        priv_vsk(var0, (float)var0);
    }

    public static void ensure() {
        if (!isReady()) {
            priv_vsk(3, 2.0F);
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

    private static void priv_vsk(int var0, float var1) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient != null) {
            Framebuffer framebuffer = minecraftclient.getFramebuffer();
            if (framebuffer != null) {
                int i = framebuffer.textureWidth;
                int j = framebuffer.textureHeight;
                if (i > 0 && j > 0) {
                    long k = SceneSnapshot.getFrameToken();
                    if (blurredView == null
                        || blurredView.isClosed()
                        || i != cachedWidth
                        || j != cachedHeight
                        || longValue != k
                        || var0 != intValue
                        || var1 != floatValue) {
                        Batch2D.flushPending();

                        try {
                            GpuTexture gputexture = framebuffer.getColorAttachment();
                            GpuTextureView gputextureview = framebuffer.getColorAttachmentView();
                            if (gputexture == null || gputextureview == null) {
                                blurredView = null;
                                return;
                            }

                            blurredView = KAWASE_BLUR_DOWN.blur(gputexture, gputextureview, i, j, var0, var1);
                            if (blurredView != null) {
                                cachedWidth = i;
                                cachedHeight = j;
                                longValue = k;
                                intValue = var0;
                                floatValue = var1;
                            }
                        } catch (Exception var10) {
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
