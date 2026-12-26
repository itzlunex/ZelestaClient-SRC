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
    private static volatile GpuInfo.Vendor vendor = GpuInfo.Vendor.UNKNOWN;
    private static volatile String text = "";
    private static volatile String renderer = "";
    private static volatile String driverVersion = "";
    private static volatile String text2 = "";
    private static volatile int maxTextureSize = 4096;
    private static volatile int intValue = 256;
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
        priv_hrx();
        return vendor;
    }

    public static String renderer() {
        priv_hrx();
        return renderer;
    }

    public static String driverVersion() {
        priv_hrx();
        return driverVersion;
    }

    public static int uniformOffsetAlignment() {
        priv_hrx();
        return Math.max(1, intValue);
    }

    public static GpuInfo.Vendor detectVendor(String var0, String var1) {
        String s = (priv_drx(var0) + " " + priv_drx(var1)).toLowerCase(Locale.ROOT);
        if (priv_krx(s, "swiftshader", "llvmpipe", "softpipe", "lavapipe", "microsoft basic render", "gdi generic", "warp", "subzero")) {
            return GpuInfo.Vendor.SOFTWARE;
        } else if (priv_krx(s, "nvidia", "geforce", "quadro", "rtx ", "gtx ", "tesla")) {
            return GpuInfo.Vendor.NVIDIA;
        } else if (priv_krx(s, "amd", "ati ", "radeon", "radeonsi", "radv", "advanced micro devices", "firepro")) {
            return GpuInfo.Vendor.AMD;
        } else if (priv_krx(s, "intel", "uhd graphics", "iris", "hd graphics", "arc(tm)")) {
            return GpuInfo.Vendor.INTEL;
        } else {
            return priv_krx(s, "apple") ? GpuInfo.Vendor.APPLE : GpuInfo.Vendor.UNKNOWN;
        }
    }

    public static int safeUniformStride(int var0) {
        int i = uniformOffsetAlignment();
        return Math.ceilDiv(Math.max(0, var0), i) * i;
    }

    public static int maxTextureSize() {
        priv_hrx();
        return maxTextureSize;
    }

    public static int clampTextureSize(int var0) {
        priv_hrx();
        return Math.max(1, Math.min(var0, maxTextureSize));
    }

    public static void disableHdrTargets(String var0) {
        if (!flag3) {
            flag3 = true;
            LOGGER.warn("Disabling RGBA16F HDR render targets and falling back to RGBA8 ({})", priv_drx(var0));
        }
    }

    public static boolean supportsHdrTargets() {
        priv_hrx();
        return !flag3;
    }

    public static void logOnce() {
        priv_hrx();
        if (flag && !flag2) {
            synchronized (GpuInfo.class) {
                if (!flag2) {
                    flag2 = true;
                    LOGGER.info(
                        "GPU detected: vendor={} ({}), renderer={}, version={}, backend={}, maxTex={}, uboAlign={}, hdrTargets={}",
                        new Object[]{vendor, text, renderer, driverVersion, text2, maxTextureSize, intValue, supportsHdrTargets()}
                    );
                }
            }
        }
    }

    private static void priv_hrx() {
        if (!flag) {
            GpuDevice gpudevice;
            try {
                gpudevice = RenderSystem.getDevice();
            } catch (Throwable var6) {
                return;
            }

            if (gpudevice != null) {
                synchronized (GpuInfo.class) {
                    if (!flag) {
                        text = priv_drx(gpudevice.getVendor());
                        renderer = priv_drx(gpudevice.getRenderer());
                        driverVersion = priv_drx(gpudevice.getVersion());
                        text2 = priv_drx(gpudevice.getBackendName());
                        int i = gpudevice.getMaxTextureSize();
                        maxTextureSize = i > 0 ? i : 4096;
                        int j = gpudevice.getUniformOffsetAlignment();
                        intValue = j > 0 ? j : 256;
                        vendor = detectVendor(text, renderer);
                        if (vendor == GpuInfo.Vendor.SOFTWARE) {
                            flag3 = true;
                        }

                        flag = true;
                    }
                }
            }
        }
    }

    private static String priv_drx(String var0) {
        return var0 == null ? "" : var0;
    }

    private static boolean priv_krx(String var0, String... var1) {
        for (String s : var1) {
            if (var0.contains(s)) {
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
