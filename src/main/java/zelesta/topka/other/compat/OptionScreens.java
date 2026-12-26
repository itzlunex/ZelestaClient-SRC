package zelesta.topka.other.compat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.GameOptionsScreen;

@Environment(EnvType.CLIENT)
public final class OptionScreens {
    private static final String NET_MINECRAFT = "net.minecraft.";
    private static final String NET_CAFFEINEMC_MODS_SODIUM = "net.caffeinemc.mods.sodium.";

    private OptionScreens() {
    }

    public static boolean active() {
        Screen screen = MinecraftClient.getInstance().currentScreen;
        return screen == null || vanillaOrSodium(screen);
    }

    public static boolean vanillaOrSodium(Screen var0) {
        String s = var0.getClass().getName();
        return var0 instanceof GameOptionsScreen || s.startsWith("net.minecraft.") || s.startsWith("net.caffeinemc.mods.sodium.");
    }
}
