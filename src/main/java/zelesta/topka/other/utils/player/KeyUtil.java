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

    public static boolean isDown(KeyBinding sneakKey) {
        try {
            Key key = InputUtil.fromTranslationKey(sneakKey.getBoundKeyTranslationKey());
            int code = key.getCode();
            if (code > 0) {
                if (key.getCategory() == Type.MOUSE) {
                    return GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), code) == 1;
                }

                return InputUtil.isKeyPressed(mc.getWindow(), code);
            }
        } catch (Exception exception) {
        }

        int code = sneakKey.getDefaultKey().getCode();
        return code > 0 && InputUtil.isKeyPressed(mc.getWindow(), code);
    }

    public static void restore(KeyBinding sprintKey) {
        sprintKey.setPressed(mc.currentScreen == null && isDown(sprintKey));
    }
}
