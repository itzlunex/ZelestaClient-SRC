package zelesta.topka.other.utils.other;

import com.sun.management.OperatingSystemMXBean;
import java.lang.management.ManagementFactory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public final class SystemUsage {
    private static final long LONG_VALUE = 1000L;
    private static final long LONG_VALUE_2 = 2000L;
    private static long longValue;
    private static int intValue;
    private static long longValue2;

    private SystemUsage() {
    }

    public static boolean gpuMeasurementWanted() {
        return System.currentTimeMillis() - longValue2 < 2000L;
    }

    public static long usedMemoryMb() {
        Runtime runtime = Runtime.getRuntime();
        return (runtime.totalMemory() - runtime.freeMemory()) / 1048576L;
    }

    public static int gpuPercent() {
        longValue2 = System.currentTimeMillis();
        return (int)Math.round(Math.clamp(MinecraftClient.getInstance().getGpuUtilizationPercentage(), 0.0, 100.0));
    }

    public static int cpuPercent() {
        long i = System.currentTimeMillis();
        if (i - longValue >= 1000L) {
            longValue = i;
            if (ManagementFactory.getOperatingSystemMXBean() instanceof OperatingSystemMXBean operatingsystemmxbean) {
                double d0 = operatingsystemmxbean.getCpuLoad();
                if (d0 >= 0.0) {
                    intValue = (int)Math.round(d0 * 100.0);
                }
            }
        }

        return intValue;
    }
}
