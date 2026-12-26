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
    private final List<Module> list = new ArrayList<>();

    private void priv_tmx() {
        mc.updateWindowTitle();

        try {
            mc.getWindow().setIcon(mc.getDefaultResourcePack(), Icons.RELEASE);
        } catch (IOException var4) {
            PrintStream printstream = System.err;
            String s = var4.getMessage();
            printstream.println("[Zelesta] window icon refresh failed: " + s);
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

        for (Module module : this.list) {
            if (!module.isEnabled()) {
                module.setEnabled(true, false);
            }
        }

        this.list.clear();
        this.priv_tmx();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        panicActive = true;
        Client.get().commandManager().setCommandsEnabled(false);
        this.list.clear();

        for (Module module : Client.get().moduleManager().values()) {
            if (module != this && module.isEnabled()) {
                this.list.add(module);
                module.setEnabled(false, false);
            }
        }

        KeyBinding.unpressAll();
        if (mc.currentScreen != null) {
            mc.setScreen(null);
        }

        this.priv_tmx();
    }
}
