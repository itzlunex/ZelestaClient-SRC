package zelesta.hud.hud;

import java.util.ArrayDeque;
import java.util.Deque;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ClickCounter {
    private static final long LONG_VALUE = 1000L;
    private static final Deque<Long> DEQUE = new ArrayDeque<>();
    private static final Deque<Long> DEQUE_2 = new ArrayDeque<>();
    private static long longValue = -1L;

    private ClickCounter() {
    }

    public static void sessionEnded() {
        longValue = -1L;
    }

    public static long sessionMillis() {
        return longValue < 0L ? 0L : System.currentTimeMillis() - longValue;
    }

    public static void mousePressed(int var0) {
        long i = System.currentTimeMillis();
        if (var0 == 0) {
            DEQUE.addLast(i);
        } else if (var0 == 1) {
            DEQUE_2.addLast(i);
        }
    }

    public static void sessionStarted() {
        longValue = System.currentTimeMillis();
    }

    public static int cps(boolean var0) {
        Deque<Long> deque = var0 ? DEQUE : DEQUE_2;
        long i = System.currentTimeMillis() - 1000L;

        while (!deque.isEmpty() && deque.peekFirst() < i) {
            deque.pollFirst();
        }

        return deque.size();
    }
}
