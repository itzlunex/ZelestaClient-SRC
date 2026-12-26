package zelesta.topka.other.screen;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.Window;
import zelesta.engine.Client;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.KeyEvent;
import zelesta.topka.other.screen.clickgui.ClickGuiScreen;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.render.Render2D;

@Environment(EnvType.CLIENT)
public final class InputOverlay implements IMinecraft {
    private static final Queue<ConfirmDialog> QUEUE = new ConcurrentLinkedQueue<>();
    private static final InputOverlay INPUT_OVERLAY = new InputOverlay();
    private static boolean flag = false;

    private InputOverlay() {
    }

    public static boolean isActive() {
        return !QUEUE.isEmpty();
    }

    public static boolean onMouseButton(int var0, int action) {
        ConfirmDialog confirmDialog = QUEUE.peek();
        if (confirmDialog == null) {
            return false;
        } else {
            if (action == 1 && var0 == 0) {
                float[] screenMetrics = screenMetrics();
                confirmDialog.press(screenMetrics[2], screenMetrics[3]);
            }

            return true;
        }
    }

    private static void ensureSubscribed() {
        if (!flag) {
            flag = true;
            Client.eventHandler().subscribe(INPUT_OVERLAY);
        }
    }

    private static void enqueue(ConfirmDialog confirmDialog) {
        ensureSubscribed();

        for (ConfirmDialog confirmDialog2 : QUEUE) {
            if (confirmDialog2.sameAs(confirmDialog)) {
                return;
            }
        }

        QUEUE.add(confirmDialog);
    }

    private static float[] screenMetrics() {
        Window window = mc.getWindow();
        float f = 2.0F / (float)window.getScaleFactor();
        return new float[]{
            (float)window.getScaledWidth() / f,
            (float)window.getScaledHeight() / f,
            (float)(mc.mouse.getScaledX(window) / (double)f),
            (float)(mc.mouse.getScaledY(window) / (double)f)
        };
    }

    public static void showInfo(String text, String text2) {
        enqueue(new ConfirmDialog(text, text2, null, null, null, true));
    }

    public static void renderOverlay() {
        ConfirmDialog confirmDialog = QUEUE.peek();
        if (confirmDialog != null && mc != null && mc.getWindow() != null && Client.get() != null && Client.get().render2D() != null) {
            Render2D.beginOverlay();

            try {
                float[] screenMetrics = screenMetrics();
                confirmDialog.render(screenMetrics[0], screenMetrics[1], screenMetrics[2], screenMetrics[3], mc.currentScreen instanceof ClickGuiScreen ? ClickGuiScreen.S : 1.0F);
            } finally {
                Client.get().render2D().flushAll();
                Render2D.endOverlay();
            }

            if (confirmDialog.isDead()) {
                QUEUE.poll();
                confirmDialog.finish();
            }
        }
    }

    public static boolean onEsc() {
        ConfirmDialog confirmDialog = QUEUE.peek();
        if (confirmDialog == null) {
            return false;
        } else {
            confirmDialog.close(false);
            return true;
        }
    }

    @Subscribe
    public void onKey(KeyEvent keyEvent) {
        if (keyEvent.getKey() == 256) {
            onEsc();
        }
    }

    public static void show(String text, String text2, String text3, Runnable action, Runnable action2) {
        enqueue(new ConfirmDialog(text, text2, text3, action, action2, false));
    }

    public static void show(String text, String text2, String text3, Runnable action) {
        enqueue(new ConfirmDialog(text, text2, null, text3, "Cancel", action, null, false));
    }

    public static void show(String text, String text2, Runnable action) {
        show(text, text2, null, action, null);
    }
}
