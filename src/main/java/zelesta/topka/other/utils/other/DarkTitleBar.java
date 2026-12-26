package zelesta.topka.other.utils.other;

import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.win32.StdCallLibrary;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.glfw.GLFWNativeWin32;

@Environment(EnvType.CLIENT)
public class DarkTitleBar {
    public static void enableImmersiveDarkMode(long handle) {
        if (Platform.isWindows() && handle != 0L) {
            try {
                long i = GLFWNativeWin32.glfwGetWin32Window(handle);
                if (i == 0L) {
                    return;
                }

                HWND hwnd = new HWND(new Pointer(i));
                byte b0 = 20;
                Memory memory = new Memory(4L);
                memory.setInt(0L, 1);
                int j = DarkTitleBar.Callback_dn.INSTANCE.DwmSetWindowAttribute(hwnd, b0, memory, 4);
                if (j != 0) {
                    byte b1 = 19;
                    DarkTitleBar.Callback_dn.INSTANCE.DwmSetWindowAttribute(hwnd, b1, memory, 4);
                }
            } catch (Throwable throwable) {
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public interface Callback_dn extends StdCallLibrary {
        DarkTitleBar.Callback_dn INSTANCE = (DarkTitleBar.Callback_dn)Native.loadLibrary("dwmapi", DarkTitleBar.Callback_dn.class);

        int DwmSetWindowAttribute(HWND hwnd, int var2, Pointer pointer, int var4);
    }
}
