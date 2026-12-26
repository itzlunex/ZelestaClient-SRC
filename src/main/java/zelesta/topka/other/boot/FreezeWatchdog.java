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
            Thread thread = new Thread(FreezeWatchdog::priv_cob, "zelesta-freeze-watchdog");
            thread.setDaemon(true);
            thread.setPriority(1);
            thread.start();
        }
    }

    private static Thread priv_hob() {
        for (Entry entry : Thread.getAllStackTraces().entrySet()) {
            if (((Thread)entry.getKey()).getName().equals("Render thread")) {
                return (Thread)entry.getKey();
            }
        }

        return null;
    }

    private static void priv_cob() {
        Thread thread = null;
        String s = null;
        long i = 0L;
        boolean flagx = false;
        HashMap<String, int[]> hashmap = new HashMap<>();
        int j = 0;
        long k = System.currentTimeMillis();

        while (true) {
            try {
                Thread.sleep(25L);
            } catch (InterruptedException var15) {
                return;
            }

            if (thread == null || !thread.isAlive()) {
                thread = priv_hob();
            }

            StackTraceElement[] astacktraceelement = thread == null ? null : thread.getStackTrace();
            long l = System.currentTimeMillis();
            if (astacktraceelement != null && astacktraceelement.length != 0 && !priv_kob(astacktraceelement)) {
                j++;
                hashmap.computeIfAbsent(priv_qob(astacktraceelement), var0x -> new int[1])[0]++;
                String s1 = priv_dob(astacktraceelement);
                if (!s1.equals(s)) {
                    s = s1;
                    i = l;
                    flagx = false;
                } else {
                    long i1 = l - i;
                    if (i1 >= 400L && !flagx) {
                        flagx = true;
                        LOGGER.warn("[zelesta] render thread stuck {} ms at:{}", i1, priv_zob(astacktraceelement));
                    }
                }
            } else {
                s = null;
                flagx = false;
            }

            if (l - k >= 5000L) {
                priv_job(hashmap, j);
                hashmap.clear();
                j = 0;
                k = l;
            }
        }
    }

    private static String priv_rob(StackTraceElement var0) {
        String s = var0.getClassName();
        int i = s.lastIndexOf(46);
        String s3 = i < 0 ? s : s.substring(i + 1);
        String s2 = var0.getMethodName();
        return s3 + "." + s2;
    }

    private static String priv_zob(StackTraceElement[] var0) {
        int i = Math.min(var0.length, 25);
        StringBuilder stringbuilder = new StringBuilder();

        for (int j = 0; j < i; j++) {
            stringbuilder.append("\n    at ").append(var0[j]);
        }

        return stringbuilder.toString();
    }

    private static boolean priv_kob(StackTraceElement[] var0) {
        int i = Math.min(var0.length, 3);

        for (int j = 0; j < i; j++) {
            String s = var0[j].getMethodName();
            if (s.startsWith("glfwWaitEvents") || s.startsWith("glfwPollEvents")) {
                return true;
            }
        }

        return false;
    }

    private static String priv_qob(StackTraceElement[] var0) {
        int i = Math.min(var0.length, 7);
        StringBuilder stringbuilder = new StringBuilder();

        for (int j = 0; j < i; j++) {
            if (j > 0) {
                stringbuilder.append(" < ");
            }

            stringbuilder.append(priv_rob(var0[j]));
        }

        return stringbuilder.toString();
    }

    private static String priv_dob(StackTraceElement[] var0) {
        int i = Math.min(var0.length, 4);
        StringBuilder stringbuilder = new StringBuilder();

        for (int j = 0; j < i; j++) {
            stringbuilder.append(var0[j]).append('|');
        }

        return stringbuilder.toString();
    }

    private static void priv_job(Map<String, int[]> var0, int var1) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient != null && minecraftclient.world != null && var1 >= 20) {
            int i = minecraftclient.getCurrentFps();
            if (i > 0 && i < 30) {
                ArrayList<Entry<String, int[]>> arraylist = new ArrayList<>(var0.entrySet());
                arraylist.sort((var0x, var1x) -> Integer.compare(var1x.getValue()[0], var0x.getValue()[0]));
                StringBuilder stringbuilder = new StringBuilder();

                for (int j = 0; j < Math.min(4, arraylist.size()); j++) {
                    Entry entry = arraylist.get(j);
                    stringbuilder.append("\n  ").append(((int[])entry.getValue())[0] * 100 / var1).append("% ").append((String)entry.getKey());
                }

                LOGGER.warn("[zelesta] low fps {} over {} busy samples, hot render-thread paths:{}", new Object[]{i, var1, stringbuilder});
            }
        }
    }
}
