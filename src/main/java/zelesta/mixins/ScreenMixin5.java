package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.Selectable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.engine.Client;
import zelesta.topka.other.inventorypreset.InventoryPresetScreen;
import zelesta.topka.other.proxy.Proxy;
import zelesta.topka.other.proxy.ProxyManagerScreen;

@Environment(EnvType.CLIENT)
@Mixin({Screen.class})
public abstract class ScreenMixin5 {
    @Unique
    private static final int PRESET_BUTTON_SIZE = 18;

    @Shadow
    protected abstract <T extends Element & Drawable & Selectable> T addDrawableChild(T var1);

    @Inject(
        method = {"init()V"},
        at = {@At("TAIL")}
    )
    private void zelesta$initProxyButton(CallbackInfo ci) {
        if ((Object)this instanceof MultiplayerScreen multiplayerScreen) {
            this.addDrawableChild(
                ButtonWidget.builder(
                        Text.literal(zelesta$proxyLabel()), buttonWidget -> MinecraftClient.getInstance().setScreen(new ProxyManagerScreen(multiplayerScreen))
                    )
                    .dimensions(5, 5, 130, 20)
                    .build()
            );
        }
    }

    @Inject(
        method = {"init()V"},
        at = {@At("TAIL")}
    )
    private void zelesta$initPresetButton(CallbackInfo ci) {
        if ((Object)this instanceof InventoryScreen) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client != null) {
                HandledScreenAccessor handledScreenAccessor = (HandledScreenAccessor)(Object)this;
                this.addDrawableChild(
                    ButtonWidget.builder(Text.empty(), buttonWidget -> client.setScreen(new InventoryPresetScreen((Screen)(Object)this)))
                        .dimensions(handledScreenAccessor.getScreenX() + 151, handledScreenAccessor.getScreenY() - 20, 18, 18)
                        .build()
                );
            }
        }
    }

    @Unique
    private static String zelesta$proxyLabel() {
        if (Client.get() == null) {
            return "Proxy: none";
        } else {
            Proxy active = Client.get().proxyManager().getActive();
            if (active == null) {
                return "Proxy: none";
            } else {
                String label = active.label();
                return "Proxy: " + (label.length() > 16 ? label.substring(0, 15) + "…" : label);
            }
        }
    }
}
