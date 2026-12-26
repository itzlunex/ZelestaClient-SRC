package zelesta.topka.other.boot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public final class FreezeWatchdog {
    private static final Logger LOGGER = LoggerFactory.getLogger("client/FreezeWatchdog");
    private static final long LONG_VALUE = 25L;
    private static final long LONG_VALUE_2 = 400L;
    private static final long LONG_VALUE_3 = 5000L;
    private static final int INT_VALUE = 30;
    private static final int INT_VALUE_2 = 7;
    private static volatile boolean flag;

    private FreezeWatchdog() {
    }

    public static synchronized void start() {
        if (!flag) {
            flag = true;
            Thread thread = new Thread(FreezeWatchdog::watchLoop, "zelesta-freeze-watchdog");
            thread.setDaemon(true);
            thread.setPriority(1);
            thread.start();
        }
    }

    private static Thread findRenderThread() {
        for (Entry entry : Thread.getAllStackTraces().entrySet()) {
            if (((Thread)entry.getKey()).getName().equals("Render thread")) {
                return (Thread)entry.getKey();
            }
        }

        return null;
    }

    private static void watchLoop() {
        Thread renderThread = null;
        String s = null;
        long now = 0L;
        boolean flagx = false;
        HashMap<String, int[]> map = new HashMap<>();
        int j = 0;
        long now2 = System.currentTimeMillis();

        while (true) {
            try {
                Thread.sleep(25L);
            } catch (InterruptedException interruptedException) {
                return;
            }

            if (renderThread == null || !renderThread.isAlive()) {
                renderThread = findRenderThread();
            }

            StackTraceElement[] stackTrace = renderThread == null ? null : renderThread.getStackTrace();
            long now3 = System.currentTimeMillis();
            if (stackTrace != null && stackTrace.length != 0 && !isIdle(stackTrace)) {
                j++;
                map.computeIfAbsent(shortStack(stackTrace), text -> new int[1])[0]++;
                String s1 = stackKey(stackTrace);
                if (!s1.equals(s)) {
                    s = s1;
                    now = now3;
                    flagx = false;
                } else {
                    long deltaNow = now3 - now;
                    if (deltaNow >= 400L && !flagx) {
                        flagx = true;
                        LOGGER.warn("[zelesta] render thread stuck {} ms at:{}", deltaNow, formatStack(stackTrace));
                    }
                }
            } else {
                s = null;
                flagx = false;
            }

            if (now3 - now2 >= 5000L) {
                reportSamples(map, j);
                map.clear();
                j = 0;
                now2 = now3;
            }
        }
    }

    private static String simplifyFrame(StackTraceElement stackTraceElement) {
        String className = stackTraceElement.getClassName();
        int index = className.lastIndexOf(46);
        String s3 = index < 0 ? className : className.substring(index + 1);
        String methodName = stackTraceElement.getMethodName();
        return s3 + "." + methodName;
    }

    private static String formatStack(StackTraceElement[] stackTrace) {
        int stackTraceLength = Math.min(stackTrace.length, 25);
        StringBuilder builder = new StringBuilder();

        for (int j = 0; j < stackTraceLength; j++) {
            builder.append("\n    at ").append(stackTrace[j]);
        }

        return builder.toString();
    }

    private static boolean isIdle(StackTraceElement[] stackTrace) {
        int stackTraceLength = Math.min(stackTrace.length, 3);

        for (int j = 0; j < stackTraceLength; j++) {
            String methodName = stackTrace[j].getMethodName();
            if (methodName.startsWith("glfwWaitEvents") || methodName.startsWith("glfwPollEvents")) {
                return true;
            }
        }

        return false;
    }

    private static String shortStack(StackTraceElement[] stackTrace) {
        int stackTraceLength = Math.min(stackTrace.length, 7);
        StringBuilder builder = new StringBuilder();

        for (int j = 0; j < stackTraceLength; j++) {
            if (j > 0) {
                builder.append(" < ");
            }

            builder.append(simplifyFrame(stackTrace[j]));
        }

        return builder.toString();
    }

    private static String stackKey(StackTraceElement[] stackTrace) {
        int stackTraceLength = Math.min(stackTrace.length, 4);
        StringBuilder builder = new StringBuilder();

        for (int j = 0; j < stackTraceLength; j++) {
            builder.append(stackTrace[j]).append('|');
        }

        return builder.toString();
    }

    private static void reportSamples(Map<String, int[]> map, int var1) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.world != null && var1 >= 20) {
            int currentFps = client.getCurrentFps();
            if (currentFps > 0 && currentFps < 30) {
                ArrayList<Entry<String, int[]>> list = new ArrayList<>(map.entrySet());
                list.sort((entry, entry2) -> Integer.compare(entry2.getValue()[0], entry.getValue()[0]));
                StringBuilder builder = new StringBuilder();

                for (int j = 0; j < Math.min(4, list.size()); j++) {
                    Entry entry = list.get(j);
                    builder.append("\n  ").append(((int[])entry.getValue())[0] * 100 / var1).append("% ").append((String)entry.getKey());
                }

                LOGGER.warn("[zelesta] low fps {} over {} busy samples, hot render-thread paths:{}", new Object[]{currentFps, var1, builder});
            }
        }
    }
}
