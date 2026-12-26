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
    private void zelesta$initProxyButton(CallbackInfo var1) {
        if ((Object)this instanceof MultiplayerScreen multiplayerscreen) {
            this.addDrawableChild(
                ButtonWidget.builder(
                        Text.literal(zelesta$proxyLabel()), var1x -> MinecraftClient.getInstance().setScreen(new ProxyManagerScreen(multiplayerscreen))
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
    private void zelesta$initPresetButton(CallbackInfo var1) {
        if ((Object)this instanceof InventoryScreen) {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            if (minecraftclient != null) {
                HandledScreenAccessor HandledScreenAccessor = (HandledScreenAccessor)(Object)this;
                this.addDrawableChild(
                    ButtonWidget.builder(Text.empty(), var2x -> minecraftclient.setScreen(new InventoryPresetScreen((Screen)(Object)this)))
                        .dimensions(HandledScreenAccessor.getScreenX() + 151, HandledScreenAccessor.getScreenY() - 20, 18, 18)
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
            Proxy proxy = Client.get().proxyManager().getActive();
            if (proxy == null) {
                return "Proxy: none";
            } else {
                String s = proxy.label();
                return "Proxy: " + (s.length() > 16 ? s.substring(0, 15) + "…" : s);
            }
        }
    }
}
