package zelesta.topka.features.module.impl.utils;

import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.Icons;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;

@ModuleInfo(
    name = "Panic",
    desc = "Hides client instantly",
    category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class Panic extends Module {
    private static boolean panicActive = false;
    private final List<Module> list57 = new ArrayList<>();

    private void restoreWindow() {
        mc.updateWindowTitle();

        try {
            mc.getWindow().setIcon(mc.getDefaultResourcePack(), Icons.RELEASE);
        } catch (IOException ioException) {
            PrintStream err = System.err;
            String message = ioException.getMessage();
            err.println("[Zelesta] window icon refresh failed: " + message);
        }
    }

    public static boolean isPanicActive() {
        return panicActive;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        panicActive = false;
        Client.get().commandManager().setCommandsEnabled(true);

        for (Module module : this.list57) {
            if (!module.isEnabled()) {
                module.setEnabled(true, false);
            }
        }

        this.list57.clear();
        this.restoreWindow();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        panicActive = true;
        Client.get().commandManager().setCommandsEnabled(false);
        this.list57.clear();

        for (Module module : Client.get().moduleManager().values()) {
            if (module != this && module.isEnabled()) {
                this.list57.add(module);
                module.setEnabled(false, false);
            }
        }

        KeyBinding.unpressAll();
        if (mc.currentScreen != null) {
            mc.setScreen(null);
        }

        this.restoreWindow();
    }
}
