package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.engine.Client;
import zelesta.hud.module.HudModules;
import zelesta.topka.features.module.impl.render.ClickGui;
import zelesta.topka.features.module.impl.utils.AntiKostka;
import zelesta.topka.features.module.impl.utils.InventoryTweaks;
import zelesta.topka.other.manager.event_impl.KeyEvent;

@Environment(EnvType.CLIENT)
@Mixin({Keyboard.class})
public class KeyboardMixin {
    @Shadow
    @Final
    private MinecraftClient client;

    @Inject(
        method = {"onKey"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onKey(long var1, int var3, KeyInput keyInput, CallbackInfo ci) {
        Screen currentScreen = this.client.currentScreen;
        int i = keyInput.key();
        if (i != -1 && i != 0 && (i < 0 || i > 7) && var3 == 1) {
            if (currentScreen != null) {
                if (currentScreen instanceof HandledScreen) {
                    InventoryTweaks.handleContainerKey(i);
                    AntiKostka.handleContainerKey(i);
                }
            } else {
                ClickGui clickGui = Client.get() != null && Client.get().moduleManager() != null ? Client.get().moduleManager().get(ClickGui.class) : null;
                int j = clickGui != null ? clickGui.getKey() : 344;
                if (i == j || i == 344) {
                    if (Client.get != null) {
                        this.client.setScreen(Client.get.clickGuiScreen());
                    }

                    ci.cancel();
                    return;
                }

                KeyEvent keyEvent = new KeyEvent(i);
                keyEvent.hook();
                HudModules.onKeyPressed(i);
            }
        }
    }
}
