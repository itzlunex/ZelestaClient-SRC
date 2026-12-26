package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.engine.Client;
import zelesta.topka.features.module.impl.utils.Panic;
import zelesta.topka.other.screen.MainMenuScreen;
import zelesta.topka.other.utils.other.DarkTitleBar;

@Environment(EnvType.CLIENT)
@Mixin({TitleScreen.class})
public class TitleScreenMixin {
    @Inject(
        method = {"init"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onInit(CallbackInfo var1) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.getWindow() != null) {
            long i = minecraftclient.getWindow().getHandle();
            if (i != 0L) {
                GLFW.glfwShowWindow(i);
                GLFW.glfwFocusWindow(i);
                DarkTitleBar.enableImmersiveDarkMode(i);
            }
        }

        if (MainMenuScreen.shouldAllowVanillaTitleScreen()) {
            MainMenuScreen.finishVanillaTitleScreenOpen();
        } else if (Client.get() == null
            || Client.get().moduleManager() == null
            || Client.get().moduleManager().get(Panic.class) == null
            || !Client.get().moduleManager().get(Panic.class).isEnabled()) {
            var1.cancel();
            minecraftclient.setScreen(new MainMenuScreen());
        }
    }

    @Inject(
        method = {"render"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onRender(DrawContext var1, int var2, int var3, float var4, CallbackInfo var5) {
        if (!MainMenuScreen.shouldAllowVanillaTitleScreen()
            && (
                Client.get() == null
                    || Client.get().moduleManager() == null
                    || Client.get().moduleManager().get(Panic.class) == null
                    || !Client.get().moduleManager().get(Panic.class).isEnabled()
            )) {
            var5.cancel();
            MinecraftClient.getInstance().setScreen(new MainMenuScreen());
        }
    }

    @Inject(
        method = {"removed"},
        at = {@At("HEAD")}
    )
    private void onRemoved(CallbackInfo var1) {
        MainMenuScreen.deactivateVanillaTitleScreen();
    }
}
