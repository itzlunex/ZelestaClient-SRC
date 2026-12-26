package zelesta.topka.other.compat;

import java.lang.reflect.Method;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import zelesta.hud.ZelestaHud;

@Environment(EnvType.CLIENT)
public final class ModCompat {
    private static final boolean SODIUM = isLoaded("sodium");
    private static final boolean IRIS = isLoaded("iris");
    private static final boolean IMMEDIATELY_FAST = isLoaded("immediatelyfast");
    private static final boolean MOD_MENU = isLoaded("modmenu");
    private static Method method;
    private static Method method2;
    private static boolean flag;

    private ModCompat() {
    }

    public static boolean iris() {
        return IRIS;
    }

    public static boolean immediatelyFast() {
        return IMMEDIATELY_FAST;
    }

    public static boolean shaderPackActive() {
        if (IRIS && !flag) {
            try {
                if (method == null) {
                    Class oclass = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                    method = oclass.getMethod("getInstance");
                    method2 = oclass.getMethod("isShaderPackInUse");
                }

                return (Boolean)method2.invoke(method.invoke(null));
            } catch (ReflectiveOperationException | RuntimeException exception) {
                flag = true;
                ZelestaHud.LOGGER.warn("[zelesta] cannot ask Iris about shader packs", exception);
                return false;
            }
        } else {
            return false;
        }
    }

    public static boolean modMenu() {
        return MOD_MENU;
    }

    private static boolean isLoaded(String text) {
        return FabricLoader.getInstance().isModLoaded(text);
    }

    public static boolean sodium() {
        return SODIUM;
    }
}
