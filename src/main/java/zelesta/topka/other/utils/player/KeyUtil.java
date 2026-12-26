package zelesta.topka.other.utils.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.InputUtil.Key;
import net.minecraft.client.util.InputUtil.Type;
import org.lwjgl.glfw.GLFW;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public final class KeyUtil implements IMinecraft {
    private KeyUtil() {
    }

    public static boolean isDown(KeyBinding var0) {
        try {
            Key key = InputUtil.fromTranslationKey(var0.getBoundKeyTranslationKey());
            int i = key.getCode();
            if (i > 0) {
                if (key.getCategory() == Type.MOUSE) {
                    return GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), i) == 1;
                }

                return InputUtil.isKeyPressed(mc.getWindow(), i);
            }
        } catch (Exception var3) {
        }

        int j = var0.getDefaultKey().getCode();
        return j > 0 && InputUtil.isKeyPressed(mc.getWindow(), j);
    }

    public static void restore(KeyBinding var0) {
        var0.setPressed(mc.currentScreen == null && isDown(var0));
    }
}
