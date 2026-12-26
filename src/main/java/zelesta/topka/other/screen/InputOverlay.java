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

    public static boolean onMouseButton(int var0, int var1) {
        ConfirmDialog confirmdialog = QUEUE.peek();
        if (confirmdialog == null) {
            return false;
        } else {
            if (var1 == 1 && var0 == 0) {
                float[] afloat = priv_arb();
                confirmdialog.press(afloat[2], afloat[3]);
            }

            return true;
        }
    }

    private static void priv_aara() {
        if (!flag) {
            flag = true;
            Client.eventHandler().subscribe(INPUT_OVERLAY);
        }
    }

    private static void priv_bbra(ConfirmDialog var0) {
        priv_aara();

        for (ConfirmDialog confirmdialog : QUEUE) {
            if (confirmdialog.sameAs(var0)) {
                return;
            }
        }

        QUEUE.add(var0);
    }

    private static float[] priv_arb() {
        Window window = mc.getWindow();
        float f = 2.0F / (float)window.getScaleFactor();
        return new float[]{
            (float)window.getScaledWidth() / f,
            (float)window.getScaledHeight() / f,
            (float)(mc.mouse.getScaledX(window) / (double)f),
            (float)(mc.mouse.getScaledY(window) / (double)f)
        };
    }

    public static void showInfo(String var0, String var1) {
        priv_bbra(new ConfirmDialog(var0, var1, null, null, null, true));
    }

    public static void renderOverlay() {
        ConfirmDialog confirmdialog = QUEUE.peek();
        if (confirmdialog != null && mc != null && mc.getWindow() != null && Client.get() != null && Client.get().render2D() != null) {
            Render2D.beginOverlay();

            try {
                float[] afloat = priv_arb();
                confirmdialog.render(afloat[0], afloat[1], afloat[2], afloat[3], mc.currentScreen instanceof ClickGuiScreen ? ClickGuiScreen.S : 1.0F);
            } finally {
                Client.get().render2D().flushAll();
                Render2D.endOverlay();
            }

            if (confirmdialog.isDead()) {
                QUEUE.poll();
                confirmdialog.finish();
            }
        }
    }

    public static boolean onEsc() {
        ConfirmDialog confirmdialog = QUEUE.peek();
        if (confirmdialog == null) {
            return false;
        } else {
            confirmdialog.close(false);
            return true;
        }
    }

    @Subscribe
    public void onKey(KeyEvent var1) {
        if (var1.getKey() == 256) {
            onEsc();
        }
    }

    public static void show(String var0, String var1, String var2, Runnable var3, Runnable var4) {
        priv_bbra(new ConfirmDialog(var0, var1, var2, var3, var4, false));
    }

    public static void show(String var0, String var1, String var2, Runnable var3) {
        priv_bbra(new ConfirmDialog(var0, var1, null, var2, "Cancel", var3, null, false));
    }

    public static void show(String var0, String var1, Runnable var2) {
        show(var0, var1, null, var2, null);
    }
}
