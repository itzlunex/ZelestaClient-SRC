package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public final class GpuInfo {
    private static final Logger LOGGER = LoggerFactory.getLogger("zelesta-GPU");
    private static final int INT_VALUE = 4096;
    private static volatile boolean flag;
    private static volatile boolean flag2;
    private static volatile GpuInfo.Vendor unknown = GpuInfo.Vendor.UNKNOWN;
    private static volatile String text = "";
    private static volatile String renderer = "";
    private static volatile String driverVersion = "";
    private static volatile String text2 = "";
    private static volatile int maxTextureSize = 4096;
    private static volatile int uniformOffsetAlignment = 256;
    private static volatile boolean flag3;

    private GpuInfo() {
    }

    public static boolean isAmd() {
        return vendor() == GpuInfo.Vendor.AMD;
    }

    public static boolean isIntel() {
        return vendor() == GpuInfo.Vendor.INTEL;
    }

    public static boolean isNvidia() {
        return vendor() == GpuInfo.Vendor.NVIDIA;
    }

    public static GpuInfo.Vendor vendor() {
        detect();
        return unknown;
    }

    public static String renderer() {
        detect();
        return renderer;
    }

    public static String driverVersion() {
        detect();
        return driverVersion;
    }

    public static int uniformOffsetAlignment() {
        detect();
        return Math.max(1, uniformOffsetAlignment);
    }

    public static GpuInfo.Vendor detectVendor(String text, String renderer) {
        String s = (emptyIfNull(text) + " " + emptyIfNull(renderer)).toLowerCase(Locale.ROOT);
        if (containsAny(s, "swiftshader", "llvmpipe", "softpipe", "lavapipe", "microsoft basic render", "gdi generic", "warp", "subzero")) {
            return GpuInfo.Vendor.SOFTWARE;
        } else if (containsAny(s, "nvidia", "geforce", "quadro", "rtx ", "gtx ", "tesla")) {
            return GpuInfo.Vendor.NVIDIA;
        } else if (containsAny(s, "amd", "ati ", "radeon", "radeonsi", "radv", "advanced micro devices", "firepro")) {
            return GpuInfo.Vendor.AMD;
        } else if (containsAny(s, "intel", "uhd graphics", "iris", "hd graphics", "arc(tm)")) {
            return GpuInfo.Vendor.INTEL;
        } else {
            return containsAny(s, "apple") ? GpuInfo.Vendor.APPLE : GpuInfo.Vendor.UNKNOWN;
        }
    }

    public static int safeUniformStride(int var0) {
        int uniformOffsetAlignment = uniformOffsetAlignment();
        return Math.ceilDiv(Math.max(0, var0), uniformOffsetAlignment) * uniformOffsetAlignment;
    }

    public static int maxTextureSize() {
        detect();
        return maxTextureSize;
    }

    public static int clampTextureSize(int textureWidth) {
        detect();
        return Math.max(1, Math.min(textureWidth, maxTextureSize));
    }

    public static void disableHdrTargets(String message) {
        if (!flag3) {
            flag3 = true;
            LOGGER.warn("Disabling RGBA16F HDR render targets and falling back to RGBA8 ({})", emptyIfNull(message));
        }
    }

    public static boolean supportsHdrTargets() {
        detect();
        return !flag3;
    }

    public static void logOnce() {
        detect();
        if (flag && !flag2) {
            synchronized (GpuInfo.class) {
                if (!flag2) {
                    flag2 = true;
                    LOGGER.info(
                        "GPU detected: vendor={} ({}), renderer={}, version={}, backend={}, maxTex={}, uboAlign={}, hdrTargets={}",
                        new Object[]{unknown, text, renderer, driverVersion, text2, maxTextureSize, uniformOffsetAlignment, supportsHdrTargets()}
                    );
                }
            }
        }
    }

    private static void detect() {
        if (!flag) {
            GpuDevice device;
            try {
                device = RenderSystem.getDevice();
            } catch (Throwable throwable) {
                return;
            }

            if (device != null) {
                synchronized (GpuInfo.class) {
                    if (!flag) {
                        text = emptyIfNull(device.getVendor());
                        renderer = emptyIfNull(device.getRenderer());
                        driverVersion = emptyIfNull(device.getVersion());
                        text2 = emptyIfNull(device.getBackendName());
                        int maxTextureSize2 = device.getMaxTextureSize();
                        maxTextureSize = maxTextureSize2 > 0 ? maxTextureSize2 : 4096;
                        int uniformOffsetAlignment2 = device.getUniformOffsetAlignment();
                        uniformOffsetAlignment = uniformOffsetAlignment2 > 0 ? uniformOffsetAlignment2 : 256;
                        unknown = detectVendor(text, renderer);
                        if (unknown == GpuInfo.Vendor.SOFTWARE) {
                            flag3 = true;
                        }

                        flag = true;
                    }
                }
            }
        }
    }

    private static String emptyIfNull(String text) {
        return text == null ? "" : text;
    }

    private static boolean containsAny(String text, String... texts) {
        for (String s : texts) {
            if (text.contains(s)) {
                return true;
            }
        }

        return false;
    }

    public static boolean isSoftware() {
        return vendor() == GpuInfo.Vendor.SOFTWARE;
    }

    @Environment(EnvType.CLIENT)
    public static enum Vendor {
        NVIDIA,
        AMD,
        INTEL,
        APPLE,
        SOFTWARE,
        UNKNOWN;
    }
}
