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
        Screen currentScreen = MinecraftClient.getInstance().currentScreen;
        return currentScreen == null || vanillaOrSodium(currentScreen);
    }

    public static boolean vanillaOrSodium(Screen currentScreen) {
        String name = currentScreen.getClass().getName();
        return currentScreen instanceof GameOptionsScreen || name.startsWith("net.minecraft.") || name.startsWith("net.caffeinemc.mods.sodium.");
    }
}
